package org.example.trackingservice

import jakarta.persistence.*

@Entity
@Table(name = "trip_start_point")
data class TripStartPoint(
    @Id
    val reservationId: Long,

    @Column(nullable = false)
    val latitude: Double,

    @Column(nullable = false)
    val longitude: Double
)
