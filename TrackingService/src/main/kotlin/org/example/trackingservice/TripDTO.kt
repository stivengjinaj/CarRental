package org.example.trackingservice

data class TripDTO(
    val id: Long?,
    val vehicleId: Long,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val durationMs: Long,
    val distanceMeters: Double,
    val reservationId: Long,
    val latitude: Double,
    val longitude: Double,
) {
    fun toEntity(): Trip {
        return Trip(
            id = this.id,
            vehicleId = this.vehicleId,
            startTimestamp = this.startTimestamp,
            endTimestamp = this.endTimestamp,
            durationMs = this.durationMs,
            distanceMeters = this.distanceMeters,
            reservationId = this.reservationId,
            latitude = this.latitude,
            longitude = this.longitude
        )
    }
}

