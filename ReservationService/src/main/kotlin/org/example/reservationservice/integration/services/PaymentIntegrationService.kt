package org.example.reservationservice.integration.services

import org.example.reservationservice.exceptions.PaymentException
import org.example.reservationservice.exceptions.PaymentNotFoundException
import org.example.reservationservice.integration.dtos.PaymentRequestDTO
import org.example.reservationservice.integration.dtos.PaymentResponseDTO
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.*
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate

@Service
class PaymentIntegrationService(
    private val restTemplate: RestTemplate,
    @Value("\${keycloak.client-id}") private val clientId: String,
    @Value("\${keycloak.client-secret}") private val clientSecret: String,
    @Value("\${keycloak.token-uri}") private val tokenUri: String
) {
    private val logger = LoggerFactory.getLogger(PaymentIntegrationService::class.java)

    fun getPayments(token: String): List<PaymentResponseDTO> {
        val url = "http://localhost:8082/api/v1/payments"
        logger.debug("Fetching all payments from payment service")

        val headers = HttpHeaders()
        headers.setBearerAuth(token)
        val entity = HttpEntity<String>(headers)

        return try {
            val response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                Array<PaymentResponseDTO>::class.java
            )
            response.body?.toList() ?: emptyList()
        } catch (e: RestClientException) {
            logger.error("Failed to fetch payments", e)
            emptyList()
        }
    }

    fun getPayment(paymentId: Long, token: String): PaymentResponseDTO {
        val url = "http://localhost:8082/api/v1/payments/$paymentId"
        logger.debug("Fetching payment details for paymentId: {}", paymentId)

        val headers = HttpHeaders()
        headers.setBearerAuth(token)
        val entity = HttpEntity<String>(headers)

        return try {
            val response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                PaymentResponseDTO::class.java
            )
            response.body ?: throw PaymentNotFoundException("Payment with id $paymentId not found")
        } catch (e: RestClientException) {
            logger.error("Failed to fetch payment details for paymentId: {}", paymentId, e)
            throw PaymentNotFoundException("Payment with id $paymentId not found")
        }
    }

    fun createPayment(paymentRequest: PaymentRequestDTO, token: String): PaymentResponseDTO {
        val url = "http://localhost:8082/api/v1/order"
        logger.debug("Creating payment for reservationId: {}, amount: {}", paymentRequest.reservationId, paymentRequest.amount)

        return try {
            val headers = HttpHeaders().apply {
                contentType = MediaType.APPLICATION_JSON
                setBearerAuth(token) // Use the passed token
            }

            val entity = HttpEntity(paymentRequest, headers)

            val response: ResponseEntity<PaymentResponseDTO> = restTemplate.exchange(
                url,
                HttpMethod.POST,
                entity,
                PaymentResponseDTO::class.java
            )

            val body = response.body ?: throw PaymentException("Null response from payment service")
            logger.info("Response received from payment service: {}", body)
            body
        } catch (e: RestClientException) {
            logger.error("Failed to create payment for reservationId: {}", paymentRequest.reservationId, e)
            throw PaymentException("Failed to create payment")
        }
    }
}