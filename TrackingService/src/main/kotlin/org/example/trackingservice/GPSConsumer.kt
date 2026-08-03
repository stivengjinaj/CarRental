package org.example.trackingservice

import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.stereotype.Component

@Component
class GpsConsumer(private val trackingRepository: TrackingRepository,
                  private val tripRepository: TripRepository) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @KafkaListener(topics = ["tracking-data-store"], groupId = "gps-tracker")
    fun listen(message: String) {
        logger.info("📥 Ricevuto messaggio: $message")
        val gpsData = ObjectMapper().readValue(message, GPSdata::class.java)

        trackingRepository.save(gpsData)
        logger.info("📥 Dati di tracciamento salvati per il veicolo ${gpsData.vehicleId}")

        val trip = tripRepository.findByReservationId(gpsData.reservationId)
        if(trip == null) {
            val newTrip = Trip(
                reservationId = gpsData.reservationId,
                vehicleId = gpsData.vehicleId,
                startTimestamp = gpsData.timestamp,
                endTimestamp = gpsData.timestamp,
                durationMs = 0L,
                distanceMeters = 0.0,
                latitude = gpsData.latitude,
                longitude = gpsData.longitude
            )
            tripRepository.save(newTrip)
            logger.info("📥 Nuovo viaggio creato per la prenotazione ${gpsData.reservationId}")
        }
        else {
            trip.durationMs = trip.endTimestamp - gpsData.timestamp
            trip.endTimestamp = gpsData.timestamp
            trip.distanceMeters += haversine(trip.latitude, trip.longitude,
                gpsData.latitude, gpsData.longitude
            )
            trip.latitude = gpsData.latitude
            trip.longitude = gpsData.longitude
            tripRepository.save(trip)

        }

    }
}

