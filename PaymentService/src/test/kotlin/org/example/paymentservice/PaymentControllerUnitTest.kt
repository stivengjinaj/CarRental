package org.example.paymentservice

import jakarta.servlet.http.HttpServletResponse
import org.example.paymentservice.controllers.PaymentController
import org.example.paymentservice.dtos.PaymentDTO
import org.example.paymentservice.entities.Payment
import org.example.paymentservice.enums.PaymentStatus
import org.example.paymentservice.exceptions.ReservationNotFound
import org.example.paymentservice.integration.PaymentRequest
import org.example.paymentservice.integration.PaymentResponseDTO
import org.example.paymentservice.repositories.PaymentRepository
import org.example.paymentservice.services.PaymentServiceImpl
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.ArgumentMatchers.any
import org.mockito.Mock
import org.mockito.Mockito.*
import org.mockito.MockitoAnnotations
import org.springframework.http.HttpStatus
import org.springframework.test.util.ReflectionTestUtils
import java.time.LocalDateTime
import kotlin.test.assertEquals

class PaymentControllerUnitTest {

    @Mock
    private lateinit var paymentService: PaymentServiceImpl

    @Mock
    private lateinit var paymentRepository: PaymentRepository

    @Mock
    private lateinit var httpServletResponse: HttpServletResponse

    private lateinit var paymentController: PaymentController

    @BeforeEach
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        paymentController = PaymentController(paymentService, paymentRepository)
    }

    @Test
    fun `getAllPayments should return OK with list of payments`() {
        // Given
        val paymentDTOs = listOf(
            createTestPaymentDTO(1L, "token1"),
            createTestPaymentDTO(2L, "token2")
        )

        `when`(paymentService.getAllPayments()).thenReturn(paymentDTOs)

        // When
        val response = paymentController.getAllPayments()

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(2, response.body?.size)
        verify(paymentService).getAllPayments()
    }

    @Test
    fun `getPayment should return OK with payment DTO`() {
        // Given
        val paymentId = 1L
        val paymentDTO = createTestPaymentDTO(paymentId, "token1")

        `when`(paymentService.getPaymentOrder(paymentId)).thenReturn(paymentDTO)

        // When
        val response = paymentController.getPayment(paymentId)

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals(paymentId, response.body?.id)
        verify(paymentService).getPaymentOrder(paymentId)
    }

    @Test
    fun `createPayment should return OK with payment response DTO`() {
        // Given
        val paymentRequest = PaymentRequest(
            reservationId = 123L,
            amount = 100.00
        )

        val paymentResponseDTO = PaymentResponseDTO(
            status = "CREATED",
            amount = 100.00,
            currency = "USD",
            reservationId = 123L,
            createdAt = LocalDateTime.now(),
            paypalPaymentId = "ORDER123",
            url = "checkout_url"
        )

        `when`(paymentService.createPaymentOrder(paymentRequest)).thenReturn(paymentResponseDTO)

        // When
        val response = paymentController.createPayment(paymentRequest)

        // Then
        assertEquals(HttpStatus.OK, response.statusCode)
        assertEquals("ORDER123", response.body?.paypalPaymentId)
        verify(paymentService).createPaymentOrder(paymentRequest)
    }

    @Test
    fun `capturePayPalOrder should process capture and redirect`() {
        // Given
        val token = "ORDER123"
        val payerID = "PAYER123"
        val reservationId = 456L

        val payment = Payment(
            paypalPaymentId = token,
            amount = 100.00,
            currency = "USD",
            status = PaymentStatus.PAID,
            createdAt = LocalDateTime.now(),
            reservationId = reservationId
        ).apply {
            ReflectionTestUtils.setField(this, "id", 1L)
        }

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(payment)
        doNothing().`when`(paymentService).processPayPalCapture(token, payerID)
        doNothing().`when`(httpServletResponse).sendRedirect(any())

        // When
        val result = paymentController.capturePayPalOrder(token, payerID, httpServletResponse)

        // Then
        assertEquals("api/v1/payments/1", result)
        verify(paymentService).processPayPalCapture(token, payerID)
        verify(httpServletResponse).sendRedirect("http://localhost:8081/ui/payment/success/456")
    }

    @Test
    fun `capturePayPalOrder should throw ReservationNotFound when payment not found`() {
        // Given
        val token = "ORDER123"
        val payerID = "PAYER123"

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(null)

        // When & Then
        assertThrows<ReservationNotFound> {
            paymentController.capturePayPalOrder(token, payerID, httpServletResponse)
        }
    }

    @Test
    fun `handleCancel should cancel payment and redirect`() {
        // Given
        val token = "ORDER123"
        val reservationId = 123L
        val payment = Payment(
            paypalPaymentId = token,
            amount = 100.00,
            currency = "USD",
            status = PaymentStatus.PENDING,
            createdAt = LocalDateTime.now(),
            reservationId = reservationId
        )

        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(payment)
        `when`(paymentRepository.save(any())).thenReturn(payment)

        // Create a mock HttpServletResponse
        val mockResponse = mock<HttpServletResponse>()

        // When
        val result = paymentController.handleCancel(token, mockResponse)

        // Then
        assertEquals("api/v1/payments/${payment.id}", result)
        verify(paymentRepository).save(argThat { it.status == PaymentStatus.CANCELLED })
        verify(mockResponse).sendRedirect("http://localhost:8081/ui/payment/cancelled/$reservationId")
    }

    @Test
    fun `handleCancel should return default redirect URL when payment not found`() {
        // Given
        val token = "ORDER123"
        `when`(paymentRepository.findByPaypalPaymentId(token)).thenReturn(null)
        val mockResponse = mock<HttpServletResponse>()

        // When
        val result = paymentController.handleCancel(token, mockResponse)

        // Then
        assertEquals("api/v1/payments/null", result)
        verify(paymentRepository, never()).save(any())
        verify(mockResponse).sendRedirect("http://localhost:8081/ui/payment/cancelled/null")

    }

    private fun createTestPaymentDTO(id: Long, paypalPaymentId: String): PaymentDTO {
        return PaymentDTO(
            id = id,
            paypalPaymentId = paypalPaymentId,
            amount = 100.00,
            currency = "USD",
            status = PaymentStatus.PAID,
            createdAt = LocalDateTime.now(),
            reservationId = 123L
        )
    }
}