package org.example.trackingservice

import org.slf4j.LoggerFactory
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
class TrackingController(private val gpsProducer: GPSProducer) {

    private val logger = LoggerFactory.getLogger(this::class.java)

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping("/send-tracking-data")
    fun track(@RequestBody gpsData: GPSdataDTO) {
        logger.info("POST request for sending data : ${gpsData.latitude}, ${gpsData.longitude} per il veicolo ${gpsData.vehicleId}")
        gpsProducer.sendTrackingData(gpsData)
    }
}