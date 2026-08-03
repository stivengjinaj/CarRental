package org.example.paymentservice.kafka

import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import com.fasterxml.jackson.databind.ObjectMapper
import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.CaptureOrderInput
import com.paypal.sdk.models.OrderStatus
import org.example.paymentservice.enums.PaymentStatus
import org.example.paymentservice.exceptions.PaymentNotFound
import org.example.paymentservice.exceptions.PaymentStatusError
import org.example.paymentservice.outbox.PayPalOutboxService
import org.example.paymentservice.repositories.PaymentRepository
import org.example.paymentservice.services.PaymentServiceImpl
import java.time.Duration
import org.slf4j.LoggerFactory
import com.paypal.sdk.exceptions.ApiException
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.*
import org.springframework.util.LinkedMultiValueMap
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.getForObject


@Component
class PayPalOrderListener(
    /*private val payPalService: PayPalService,
    private val cartService: CartService,*/
    private val objectMapper: ObjectMapper,
    private val payPalClient: PaypalServerSdkClient,
    private val paymentRepository: PaymentRepository,
    private val payPalOutboxService: PayPalOutboxService,
    private val paymentServiceImpl: PaymentServiceImpl,
    private val restTemplate: RestTemplate,
    @Value("\${keycloak.client-id}") private val clientId: String,
    @Value("\${keycloak.client-secret}") private val clientSecret: String,
    @Value("\${keycloak.token-uri}") private val tokenUri: String
) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    fun getAccessToken(): String {
        val headers = HttpHeaders().apply {
            contentType = MediaType.APPLICATION_FORM_URLENCODED
        }
        val body = LinkedMultiValueMap<String, String>().apply {
            add("grant_type", "client_credentials")
            add("client_id", clientId)
            add("client_secret", clientSecret)
        }
        val request = HttpEntity(body, headers)
        val response = restTemplate.postForEntity(tokenUri, request, Map::class.java)
        return response.body?.get("access_token") as String
    }
/*
    @KafkaListener(topics = ["paypal.public.paypal_outbox_events"], groupId = "paypal-order-listener")
    @Transactional
    fun processPayPalOrder(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {

        try {
            if (message.isEmpty()) {
                ack.acknowledge()
                return
            }
            // Parse the message from Kafka using the schema
            val eventData = objectMapper.readValue(message, PayPalEventMessage::class.java)
            logger.info("Received PayPalCapture event: ${eventData.paypalToken}")

            val token = eventData.paypalToken
            val payerID = eventData.payerId

            logger.info("Processing PayPalCapture event for token: $token, payerId: $payerID")

            try {
                val captureOrderInput = CaptureOrderInput().apply {
                    this.id = token
                }
                val captureResponse = payPalClient.ordersController.captureOrder(captureOrderInput)
                //Runtime.getRuntime().halt(1)
                val capturedOrder = captureResponse.result.status
                if (capturedOrder == OrderStatus.COMPLETED) {
                    val payment = paymentRepository.findByPaypalPaymentId(token)
                        ?: throw PaymentNotFound("Payment with token $token not found")
                    payment.status = PaymentStatus.COMPLETED
                    paymentRepository.save(payment)
                    logger.info("Payment with token $token has been captured successfully")

                    val reservationId = payment.reservationId

                    val url = "http://localhost:8081/api/v1/reservations/{reservationId}/status"
                    val params = mapOf("reservationId" to reservationId)

                    try {
                        restTemplate.put(url, null, params)
                        logger.info("Stato della prenotazione aggiornato con successo per reservationId: $reservationId")
                    } catch (e: RestClientException) {
                        logger.error("Errore durante l'aggiornamento dello stato della prenotazione per reservationId: $reservationId", e)
                        throw e
                    }

                    ack.acknowledge()

                } else {
                    paymentServiceImpl.setCancelled(token)
                    throw PaymentStatusError("Error for payment with token $token, status is $capturedOrder, but should be COMPLETED")
                }
            } catch (e: ApiException) {
                if (e.message?.contains("ORDER_ALREADY_CAPTURED") == true) {
                    logger.warn("Payment with token $token has already been captured")
                    paymentServiceImpl.setCancelled(token)
                } else {
                    logger.error("Error during PayPal capture: ${e.message}")
                    paymentServiceImpl.setCancelled(token)
                    throw e
                }
            }


        } catch (e: Exception) {
            ack.nack(Duration.ofSeconds(5))
            // Log the error and don't acknowledge the message, so it will be retried
            println("Error processing PayPal order: ${e.message}")
        }
    }*/
@KafkaListener(topics = ["paypal.public.paypal_outbox_events"], groupId = "paypal-order-listener")
@Transactional
fun processPayPalOrder(message: String, @Header(KafkaHeaders.ACKNOWLEDGMENT) ack: Acknowledgment) {

    try {
        if (message.isEmpty()) {
            ack.acknowledge()
            return
        }
        // Parse the message from Kafka using the schema
        val eventData = objectMapper.readValue(message, PayPalEventMessage::class.java)
        logger.info("Received PayPalCapture event: ${eventData.paypalToken}")

        val token = eventData.paypalToken
        val payerID = eventData.payerId

        logger.info("Processing PayPalCapture event for token: $token, payerId: $payerID")

        try {
            val captureOrderInput = CaptureOrderInput().apply {
                this.id = token
            }
            val captureResponse = payPalClient.ordersController.captureOrder(captureOrderInput)
            //Runtime.getRuntime().halt(1)
            val capturedOrder = captureResponse.result.status
            if (capturedOrder == OrderStatus.COMPLETED) {
                val payment = paymentRepository.findByPaypalPaymentId(token)
                    ?: throw PaymentNotFound("Payment with token $token not found")
                payment.status = PaymentStatus.COMPLETED
                paymentRepository.save(payment)
                logger.info("Payment with token $token has been captured successfully")

                val reservationId = payment.reservationId



                val url = "http://localhost:8081/api/v1/reservations/{reservationId}/status"
                val uriVariables = mapOf("reservationId" to reservationId)

                try {
                    val token = getAccessToken()
                    println(token)
                    val headers = HttpHeaders().apply {
                        contentType = MediaType.APPLICATION_JSON
                        setBearerAuth(token)
                    }

                    val entity = HttpEntity(null, headers)

                    restTemplate.exchange(
                        url,
                        HttpMethod.PUT,
                        entity,
                        Void::class.java,
                        uriVariables
                    )
                    logger.info("Stato della prenotazione aggiornato con successo per reservationId: $reservationId")
                } catch (e: RestClientException) {
                    logger.error("Errore durante l'aggiornamento dello stato della prenotazione per reservationId: $reservationId", e)
                    throw e
                }

                ack.acknowledge()

            } else {
                paymentServiceImpl.setCancelled(token)
                throw PaymentStatusError("Error for payment with token $token, status is $capturedOrder, but should be COMPLETED")
            }
        } catch (e: ApiException) {
            if (e.message?.contains("ORDER_ALREADY_CAPTURED") == true) {
                logger.warn("Payment with token $token has already been captured")
                paymentServiceImpl.setCancelled(token)
            } else {
                logger.error("Error during PayPal capture: ${e.message}")
                paymentServiceImpl.setCancelled(token)
                throw e
            }
        }


    } catch (e: Exception) {
        ack.nack(Duration.ofSeconds(5))
        // Log the error and don't acknowledge the message, so it will be retried
        println("Error processing PayPal order: ${e.message}")
    }
}

}