package org.example.trackingservice

class TrackingServiceImpl(private val trackingRepository: TrackingRepository) {
    fun track(gpsData: GPSdataDTO): GPSdataDTO {
        val gpsEntity = gpsData.toEntity()
        val savedEntity = trackingRepository.save(gpsEntity)
        return GPSdataDTO(
            id = savedEntity.id,
            latitude = savedEntity.latitude,
            longitude = savedEntity.longitude,
            timestamp = savedEntity.timestamp,
            vehicleId = savedEntity.vehicleId,
            reservationId = savedEntity.reservationId
        )
    }
}