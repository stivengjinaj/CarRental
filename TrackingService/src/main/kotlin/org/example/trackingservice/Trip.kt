package org.example.trackingservice


import jakarta.persistence.*

@Entity
@Table(name = "trip")
class Trip (

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    var id: Long? = null,

    @Column(nullable = false)
    var vehicleId: Long,

    @Column(nullable = false)
    var startTimestamp: Long,

    @Column(nullable = false)
    var endTimestamp: Long,

    @Column(nullable = false)
    var durationMs: Long,

    @Column(nullable = false)
    var distanceMeters: Double,

    @Column(nullable = false, name = "reservation_id")
    var reservationId: Long,

    //latitude and longitude are used to store the last known position of the vehicle
    @Column(nullable = false)
    var latitude: Double,

    @Column(nullable = false)
    var longitude: Double,
    ) {
    fun toDto(): TripDTO {
        return TripDTO(
            id = id,
            vehicleId = vehicleId,
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            durationMs = durationMs,
            distanceMeters = distanceMeters,
            reservationId = reservationId,
            latitude = latitude,
            longitude = longitude
        )
    }
}