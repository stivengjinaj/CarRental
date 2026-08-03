package org.example.paymentservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.servlet.http.HttpServletResponse
import org.example.paymentservice.integration.PaymentRequest
import org.example.paymentservice.dtos.PaymentDTO
import org.example.paymentservice.enums.PaymentStatus
import org.example.paymentservice.exceptions.PaymentNotFound
import org.example.paymentservice.exceptions.ReservationNotFound
import org.example.paymentservice.integration.PaymentResponseDTO
import org.example.paymentservice.repositories.PaymentRepository
import org.example.paymentservice.services.PaymentServiceImpl
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.security.core.Authentication
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.*


@RestController
class PaymentController(
    private val paymentService: PaymentServiceImpl,
    private val paymentRepository: PaymentRepository,
) {

    private val logger = LoggerFactory.getLogger(PaymentController::class.java)

    @Operation( summary = "Get all payments",
        description = "Returns a list of all payments")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
    ])
    @GetMapping("/api/v1/payments")
    fun getAllPayments(): ResponseEntity<List<PaymentDTO>> {
        val payments = paymentService.getAllPayments()
        return ResponseEntity.ok(payments)
    }
    @Operation( summary = "Gets a specific payment",
        description = "Returns a payment with the given id")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Not Found",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                    {
                        "type": "about:blank",
                        "title": "Bad Request",
                        "status": 404,
                        "detail": "Payment with id 3 not found",
                        "instance": "/api/v1/models/"
                    }
                """
                )])])
    ])
    @GetMapping("/api/v1/payments/{paymentId}")
    fun getPayment(
        @PathVariable("paymentId") paymentId: Long
    ): ResponseEntity<PaymentDTO> {
        val payment = paymentService.getPaymentOrder(paymentId)
        return ResponseEntity.ok(payment)
    }

    @Operation(
        summary = "Create a payment",
        description = "Creates a new payment"
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "Created"),
            ApiResponse(responseCode = "400", description = "Bad Request")
        ]
    )
    @PostMapping("/api/v1/order")
    fun createPayment(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Payment request body",
            required = true,
            content = [
                Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        name = "ValidPayment",
                        summary = "Valid Payment",
                        value = """
                        {
                            "reservationId": 1,
                            "amount": 65
                        }
                    """
                    )]
                )
            ]
        )
        @Validated @RequestBody paymentRequest: PaymentRequest,
        authentication: Authentication
    ): ResponseEntity<PaymentResponseDTO> {
        logger.info("Creating payment for request: ${paymentRequest.reservationId}")
        val payment = paymentService.createPaymentOrder(paymentRequest)
        return ResponseEntity.ok(payment)
    }

    @Operation(
        summary = "Confirms a PayPal payment",
        description = "Captures a PayPal order using the provided token and payer ID. Redirects to a success page upon completion."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Payment captured successfully. Returns a path to the payment resource."
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservation not found for the given token",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        name = "ReservationNotFound",
                        summary = "Reservation missing for token",
                        value = """
                        {
                          "type": "about:blank",
                          "title": "Reservation Not Found",
                          "status": 404,
                          "detail": "Reservation not found for token: EXAMPLETOKEN123",
                          "instance": "/paypal/capture"
                        }
                    """
                    )]
                )]
            )
        ]
    )
    @GetMapping("/paypal/capture")
    fun capturePayPalOrder(
        @RequestParam("token") token: String,
        @RequestParam("PayerID") payerID: String,
        response: HttpServletResponse
    ): String {
        val reservationId = paymentRepository.findByPaypalPaymentId(token)?.reservationId
        if(reservationId == null) {
            logger.error("Reservation not found for token: $token")
            throw ReservationNotFound("Reservation not found for token: $token")
        }
        paymentService.processPayPalCapture(token, payerID)
        val payment = paymentRepository.findByPaypalPaymentId(token)
            ?: throw PaymentNotFound("Payment with token $token not found")
        response.sendRedirect("http://localhost:8081/ui/payment/success/${payment.reservationId}")
        return "api/v1/payments/${payment.id}"
    }

    @Operation(
        summary = "Cancels a PayPal payment",
        description = "Cancels a payment with the given token. Redirects to the cancellation page on the frontend."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Payment cancelled successfully. Returns a path to the payment resource."
            ),
            ApiResponse(
                responseCode = "404",
                description = "Payment not found for the given token",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        name = "PaymentNotFound",
                        summary = "Payment missing for token",
                        value = """
                        {
                          "type": "about:blank",
                          "title": "Payment Not Found",
                          "status": 404,
                          "detail": "Payment with token abc123 not found",
                          "instance": "/paypal/cancel"
                        }
                    """
                    )]
                )]
            )
        ]
    )
    @GetMapping("/paypal/cancel")
    fun handleCancel(
        @RequestParam token: String,
        response: HttpServletResponse
    ): String {
        val payment = paymentRepository.findByPaypalPaymentId(token)
        if (payment != null) {
            payment.status = PaymentStatus.CANCELLED
            paymentRepository.save(payment)
            logger.info("Canceled payment with token: $token")
        }
        response.sendRedirect("http://localhost:8081/ui/payment/cancelled/${payment?.reservationId}")
        return "api/v1/payments/${payment?.id}"
    }
}