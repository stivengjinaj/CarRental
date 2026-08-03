package org.example.paymentservice.outbox

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PayPalOutboxService(
    private val outboxRepository: PayPalOutboxRepository,
) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun createPayPalCaptureEvent(paypalToken: String, payerId: String, reservationId: Long) {
        val event = PayPalCaptureEvent(
            paypalToken = paypalToken,
            payerId = payerId,
            reservationId = reservationId,
        )
        logger.info("Creating PayPal capture event with token: $paypalToken, payerId: $payerId, reservationId: $reservationId")
        val cdcOptimization = outboxRepository.save(event)
        outboxRepository.delete(cdcOptimization)
        logger.info("PayPal capture event created and deleted. token: ${cdcOptimization.paypalToken}")
    }



}