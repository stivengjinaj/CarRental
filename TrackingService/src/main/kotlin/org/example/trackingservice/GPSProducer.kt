package org.example.trackingservice

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service
import java.util.*

@Service
class GPSProducer (private val kafkaTemplate: KafkaTemplate<String, String>) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    fun sendTrackingData(gpsData: GPSdataDTO) {
        val message = ObjectMapper().writeValueAsString(gpsData)
        val key = gpsData.reservationId?.toString() ?: "unknown-${UUID.randomUUID()}"

        logger.info("📦 Inviando dati di tracciamento per il veicolo ${gpsData.vehicleId}: ${gpsData.latitude}, ${gpsData.longitude} con chiave $key")

        kafkaTemplate.send("tracking-data-store", key, message)
        kafkaTemplate.send("tracking-data-analytics", key, message)

    }


}