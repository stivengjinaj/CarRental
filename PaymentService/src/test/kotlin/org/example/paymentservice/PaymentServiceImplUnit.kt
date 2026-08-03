package org.example.paymentservice

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.controllers.OrdersController
import com.paypal.sdk.http.response.ApiResponse
import com.paypal.sdk.models.LinkDescription
import com.paypal.sdk.models.Order
import com.paypal.sdk.models.OrderStatus
import org.example.paymentservice.entities.Payment
import org.example.paymentservice.enums.PaymentStatus
import org.example.paymentservice.exceptions.PaymentAlreadyCompleted
import org.example.paymentservice.exceptions.PaymentNotFound
import org.example.paymentservice.exceptions.PaymentStatusError
import org.example.paymentservice.integration.PaymentRequest
import org.example.paymentservice.outbox.PayPalOutboxService
import org.example.paymentservice.repositories.PaymentRepository
import org.example.paymentservice.services.PaymentServiceImpl
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.any
import org.mockito.ArgumentMatchers.argThat
import org.mockito.Mock
import org.mockito.Mockito.mock
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.MockitoAnnotations
import org.springframework.test.util.ReflectionTestUtils
import java.time.LocalDateTime
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class PaymentServiceImplUnit {

    @Mock
    private lateinit var paymentRepository: PaymentRepository

    @Mock
    private lateinit var payPalClient: PaypalServerSdkClient

    @Mock
    private lateinit var payPalOutboxService: PayPalOutboxService

    @Mock
    private lateinit var ordersController: OrdersController

    private lateinit var paymentService: PaymentServiceImpl

    private val testCurrency = "EUR"
    private val testReturnUrl = "http://localhost:8080/success"
    private val testCancelUrl = "http://localhost:8080/cancel"

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)

        paymentService = PaymentServiceImpl(
            paymentRepository = paymentRepository,
            payPalClient = payPalClient,
            payPalOutboxService = payPalOutboxService,
            currency = testCurrency,
            returnUrl = testReturnUrl,
            cancelUrl = testCancelUrl
        )

        `when`(payPalClient.ordersController).thenReturn(ordersController)
    }

    @Test
    fun `getAllPayments should return list of payment DTOs`() {
        // Given
        val payment1 = createTestPayment(1L, "token1", PaymentStatus.PAID)
        val payment2 = createTestPayment(2L, "token2", PaymentStatus.PENDING)
        val payments = listOf(payment1, payment2)

        `when`(paymentRepository.findAll()).thenReturn(payments)

        // When
        val result = paymentService.getAllPayments()

        // Then
        assertEquals(2, result.size)
        verify(paymentRepository).findAll()
    }

    @Test
    fun `getPaymentOrder should return payment DTO when payment exists`() {
        // Given
        val paymentId = 1L
        val payment = createTestPayment(paymentId, "token1", PaymentStatus.PAID)

        `when`(paymentRepository.findById(paymentId)).thenReturn(Optional.of(payment))

        // When
        val result = paymentService.getPaymentOrder(paymentId)

        // Then
        assertNotNull(result)
        assertEquals(paymentId, result.id)
        verify(paymentRepository).findById(paymentId)
    }

    @Test
    fun `getPaymentOrder should throw PaymentNotFound when payment does not exist`() {
        // Given
        val paymentId = 1L
        `when`(paymentRepository.findById(paymentId)).thenReturn(Optional.empty())

        // When & Then
        assertThrows<PaymentNotFound> {
            paymentService.getPaymentOrder(paymentId)
        }
    }

    @Test
    fun `createPaymentOrder should create new payment when no existing payment`() {
        // Given
        val paymentRequest = PaymentRequest(
            reservationId = 123L,
            amount = 100.00
        )

        val mockOrder = Order().apply {
            id = "ORDER123"
            status = OrderStatus.CREATED
            links = listOf(
                LinkDescription().apply { href = "link1" },
                LinkDescription().apply { href = "checkout_url" }
            )
        }

        val mockResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockResponse.result).thenReturn(mockOrder)

        `when`(paymentRepository.findByReservationId(paymentRequest.reservationId))
            .thenReturn(emptyList())
        `when`(paymentRepository.save(any<Payment>())).thenAnswer { it.arguments[0] }
        `when`(ordersController.createOrder(any())).thenReturn(mockResponse)

        // When
        val result = paymentService.createPaymentOrder(paymentRequest)

        // Then
        assertNotNull(result)
        assertEquals("CREATED", result.status)
        assertEquals("ORDER123", result.paypalPaymentId)
        assertEquals("checkout_url", result.url)
        verify(paymentRepository, times(2)).save(any<Payment>())
        verify(ordersController).createOrder(any())
    }

    @Test
    fun `createPaymentOrder should throw PaymentAlreadyCompleted when payment already exists and is completed`() {
        // Given
        val paymentRequest = PaymentRequest(
            reservationId = 123L,
            amount = 100.00
        )

        val existingPayment = createTestPayment(1L, "token1", PaymentStatus.PAID)
        `when`(paymentRepository.findByReservationId(paymentRequest.reservationId))
            .thenReturn(listOf(existingPayment))

        // When & Then
        assertThrows<PaymentAlreadyCompleted> {
            paymentService.createPaymentOrder(paymentRequest)
        }
    }

    @Test
    fun `createPaymentOrder should throw PaymentStatusError when PayPal order status is not CREATED`() {
        // Given
        val paymentRequest = PaymentRequest(
            reservationId = 123L,
            amount = 100.00
        )

        val mockOrder = Order().apply {
            id = "ORDER123"
            status = OrderStatus.PAYER_ACTION_REQUIRED
        }

        val mockResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockResponse.result).thenReturn(mockOrder)

        `when`(paymentRepository.findByReservationId(paymentRequest.reservationId))
            .thenReturn(emptyList())
        `when`(paymentRepository.save(any<Payment>())).thenAnswer { it.arguments[0] }
        `when`(ordersController.createOrder(any())).thenReturn(mockResponse)

        // When & Then
        assertThrows<PaymentStatusError> {
            paymentService.createPaymentOrder(paymentRequest)
        }
    }

    @Test
    fun `processPayPalCapture should capture payment successfully when order is approved`() {
        // Given
        val token = "ORDER123"
        val payerID = "PAYER123"
        val reservationId = 456L

        val payment = createTestPayment(1L, token, PaymentStatus.PENDING, reservationId)

        val mockOrder = Order().apply {
            id = token
            status = OrderStatus.APPROVED
        }

        val mockResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockResponse.result).thenReturn(mockOrder)

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(payment)
        `when`(ordersController.getOrder(any())).thenReturn(mockResponse)
        `when`(paymentRepository.save(any<Payment>())).thenReturn(payment)

        // When
        paymentService.processPayPalCapture(token, payerID)

        // Then
        verify(ordersController).getOrder(any())
        verify(paymentRepository).save(any<Payment>())
        verify(payPalOutboxService).createPayPalCaptureEvent(token, payerID, reservationId)
    }

    @Test
    fun `processPayPalCapture should throw PaymentNotFound when payment does not exist`() {
        // Given
        val token = "ORDER123"
        val payerID = "PAYER123"

        val mockOrder = Order().apply {
            id = token
            status = OrderStatus.APPROVED
        }

        val mockResponse = mock(ApiResponse::class.java) as ApiResponse<Order>
        `when`(mockResponse.result).thenReturn(mockOrder)

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(null)
        `when`(ordersController.getOrder(any())).thenReturn(mockResponse)

        // When & Then
        assertThrows<PaymentNotFound> {
            paymentService.processPayPalCapture(token, payerID)
        }
    }

    @Test
    fun `setCancelled should update payment status to cancelled`() {
        // Given
        val token = "ORDER123"
        val payment = createTestPayment(1L, token, PaymentStatus.PENDING)

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(payment)
        `when`(paymentRepository.save(any<Payment>())).thenReturn(payment)

        // When
        paymentService.setCancelled(token)

        // Then
        verify(paymentRepository).save(argThat<Payment> { it.status == PaymentStatus.CANCELLED })
    }

    @Test
    fun `setPaid should update payment status to paid`() {
        // Given
        val token = "ORDER123"
        val payment = createTestPayment(1L, token, PaymentStatus.PENDING)

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(payment)
        `when`(paymentRepository.save(any<Payment>())).thenReturn(payment)

        // When
        paymentService.setPaid(token)

        // Then
        verify(paymentRepository).save(argThat<Payment> { it.status == PaymentStatus.PAID })
    }

    private fun createTestPayment(
        id: Long,
        paypalPaymentId: String,
        status: PaymentStatus,
        reservationId: Long = 123L
    ): Payment {
        return Payment(
            paypalPaymentId = paypalPaymentId,
            amount = 100.00,
            currency = testCurrency,
            status = status,
            createdAt = LocalDateTime.now(),
            reservationId = reservationId
        ).apply {
            ReflectionTestUtils.setField(this, "id", id)
        }
    }
}