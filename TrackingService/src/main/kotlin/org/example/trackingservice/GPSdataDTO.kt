package org.example.trackingservice

data class GPSdataDTO(
    val id: Long?,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val vehicleId: Long,
    val reservationId: Long
)

fun GPSdataDTO.toEntity(): GPSdata {
    return GPSdata(
        id = this.id,
        latitude = this.latitude,
        longitude = this.longitude,
        timestamp = this.timestamp,
        vehicleId = this.vehicleId,
        reservationId = this.reservationId
    )
}
