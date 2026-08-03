package org.example.trackingservice

import jakarta.persistence.*

@Entity
@Table(name = "gps_data")
class GPSdata (
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,

    @Column(nullable = false)
    var latitude: Double,

    @Column(nullable = false)
    var longitude: Double,

    @Column(nullable = false)
    var timestamp: Long,

    @Column(nullable = false, name = "vehicle_id")
    var vehicleId: Long,

    @Column(nullable = false, name = "reservation_id")
    var reservationId: Long

) {
    fun toDto(): GPSdataDTO {
        return GPSdataDTO(
            id = id,
            latitude = latitude,
            longitude = longitude,
            timestamp = timestamp,
            vehicleId = vehicleId,
            reservationId = reservationId
        )
    }
}