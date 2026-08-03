package org.example.paymentservice.services

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.*
import org.example.paymentservice.integration.PaymentRequest
import org.example.paymentservice.dtos.PaymentDTO
import org.example.paymentservice.entities.Payment
import org.example.paymentservice.enums.PaymentStatus
import org.example.paymentservice.exceptions.PaymentAlreadyCompleted
import org.example.paymentservice.exceptions.PaymentNotFound
import org.example.paymentservice.exceptions.PaymentStatusError
import org.example.paymentservice.integration.PaymentResponseDTO
import org.example.paymentservice.outbox.PayPalOutboxService
import org.example.paymentservice.repositories.PaymentRepository
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.*

@Service
class PaymentServiceImpl(
    private val paymentRepository: PaymentRepository,
    private val payPalClient: PaypalServerSdkClient,
    private val payPalOutboxService: PayPalOutboxService,
    @Value("\${paypal.currency}") private val currency: String,
    @Value("\${paypal.return.url}") private val returnUrl :String,
    @Value("\${paypal.cancel.url}") private val cancelUrl : String,
): PaymentService {
    private val logger = LoggerFactory.getLogger(this::class.java)

    override fun getAllPayments(): List<PaymentDTO> {
        val payments = paymentRepository.findAll()
        return payments.map { it.toDto() }
    }

    override fun getPaymentOrder(paymentId: Long): PaymentDTO {
        return paymentRepository.findById(paymentId).orElseThrow {
            PaymentNotFound("Payment with id $paymentId not found")
        }.toDto()
    }

    @Transactional
    fun setCancelled(token: String) {
        val payment = paymentRepository.findByPaypalPaymentId(token)
        if (payment != null) {
            payment.status = PaymentStatus.CANCELLED
            paymentRepository.save(payment)
        } else {
            throw PaymentNotFound("Payment with token $token not found")
        }
    }

    @Transactional
    override fun createPaymentOrder(paymentRequest: PaymentRequest): PaymentResponseDTO? {

        val orderRequest = OrderRequest().apply {
            intent = CheckoutPaymentIntent.CAPTURE
        }

        val item = Item().apply {
            name = "Car Sharing Reservation"
            unitAmount = Money().apply {
                currencyCode = currency
                value = String.format(Locale.US, "%.2f", paymentRequest.amount)
            }
            quantity = "1"
        }


        val amount = AmountWithBreakdown().apply {
            currencyCode = currency
            value = String.format(Locale.US, "%.2f", paymentRequest.amount)
            breakdown = AmountBreakdown().apply {
                itemTotal = Money().apply {
                    currencyCode = currency
                    value = String.format(Locale.US, "%.2f", paymentRequest.amount)
                }
            }
        }



        val purchaseUnitRequest = PurchaseUnitRequest().apply {
            this.amount = amount
            this.items = MutableList<Item>(1) { item }
        }



        orderRequest.purchaseUnits = listOf(purchaseUnitRequest)

        val applicationContext = OrderApplicationContext()
        applicationContext.returnUrl = returnUrl
        applicationContext.cancelUrl = cancelUrl

        orderRequest.applicationContext = applicationContext

        val createOrderInput = CreateOrderInput()
        createOrderInput.body = orderRequest
        logger.info("Creating payment for request: ${createOrderInput.body}")

        val existingPayments = paymentRepository.findByReservationId(paymentRequest.reservationId)
        val lastPayment = existingPayments.lastOrNull()
        if (lastPayment == null || (lastPayment.status != PaymentStatus.PAID && lastPayment.status != PaymentStatus.COMPLETED)) {
            val payment = Payment(
                paypalPaymentId = "",
                amount = paymentRequest.amount,
                currency = currency,
                status = PaymentStatus.CREATED,
                createdAt = LocalDateTime.now(),
                reservationId = paymentRequest.reservationId
            )
            logger.info("Creating new payment for reservation: ${paymentRequest.reservationId}")
            paymentRepository.save(payment)

            try{
                val response = payPalClient.ordersController.createOrder(createOrderInput)
                val order = response.result
                logger.info("Order: ${order.status}")

                // Check if the order was created successfully
                if(order.status == OrderStatus.CREATED) {
                    payment.paypalPaymentId = order.id.toString()
                    payment.status = PaymentStatus.PENDING
                    paymentRepository.save(payment)
                } else {
                    throw PaymentStatusError("Error creating payment, status is ${order.status}, but should be CREATED")
                }

                val paymentResponse = PaymentResponseDTO(
                    status = order.status.toString(),
                    amount = paymentRequest.amount,
                    currency = currency,
                    reservationId = paymentRequest.reservationId,
                    createdAt = LocalDateTime.now(),
                    paypalPaymentId = order.id.toString(),
                    url = order.links!![1].href
                )
                logger.info("Payment result: ${paymentResponse}")

                return paymentResponse
            }catch (e: Exception){
                logger.error("Error creating payment: ${e.message}")
                throw e
            }
        } else {
            throw PaymentAlreadyCompleted("Payment with reservation id ${paymentRequest.reservationId} already completed")
        }
    }


    @Transactional(rollbackFor = [Exception::class])
    fun processPayPalCapture(token: String, payerID: String) {
        try {
            val getOrderInput = GetOrderInput().apply {
                this.id = token
            }
            val orderResponse = payPalClient.ordersController.getOrder(getOrderInput)
            val orderStatus = orderResponse.result.status

            if (orderStatus == OrderStatus.APPROVED) {
                logger.info("Order with token $token is approved")
            } else {
                setCancelled(token)
                throw PaymentStatusError("Error for payment with token $token, status is $orderStatus, but should be APPROVED")
            }

            val payment = paymentRepository.findByPaypalPaymentId(token)
                ?: throw PaymentNotFound("Payment with token $token not found")

            if (payment.status == PaymentStatus.PENDING) {
                setPaid(token)
                logger.info("Payment with token $token set to paid")
            } else {
                setCancelled(token)
                throw PaymentStatusError("Error for payment with token $token, status is ${payment.status}, but should be PENDING")
            }
            payPalOutboxService.createPayPalCaptureEvent(token, payerID, payment.reservationId)
        } catch (e: Exception) {
            logger.error("Error during the capture of payment with token: $token", e)
            setCancelled(token)
            throw e
        }
    }

    @Transactional
    fun setPaid(token: String) {
        val payment = paymentRepository.findByPaypalPaymentId(token)
        if (payment != null) {
            payment.status = PaymentStatus.PAID
            paymentRepository.save(payment)
        } else {
            throw PaymentNotFound("Payment with token $token not found")
        }
    }

}