package org.example.paymentservice.services

import com.paypal.sdk.models.Order
import org.example.paymentservice.integration.PaymentRequest
import org.example.paymentservice.dtos.PaymentDTO
import org.example.paymentservice.integration.PaymentResponseDTO

interface PaymentService {
    fun getAllPayments(): List<PaymentDTO>
    fun getPaymentOrder(paymentId: Long): PaymentDTO
    fun createPaymentOrder(paymentRequest: PaymentRequest): PaymentResponseDTO?
}