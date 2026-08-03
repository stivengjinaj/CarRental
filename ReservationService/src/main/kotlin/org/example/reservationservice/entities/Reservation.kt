package org.example.reservationservice.entities


import jakarta.persistence.*
import org.example.reservationservice.dtos.ReservationDTO
import org.example.reservationservice.enums.ReservationStatus
import org.hibernate.proxy.HibernateProxy
import java.time.LocalDate

@Entity
@Table(name = "reservations")
data class Reservation(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    val vehicle: Vehicle,

    @Column(name = "username", nullable = false)
    val username: String,

    @Column(name = "start_date", nullable = false)
    var startDate: LocalDate,

    @Column(name = "end_date", nullable = false)
    var endDate: LocalDate,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    var status: ReservationStatus = ReservationStatus.CONFIRMED,

    @Column(name = "total_price")
    var totalPrice: Double,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: LocalDate = LocalDate.now()
) {
    fun toDTO(): ReservationDTO =
        ReservationDTO(
            id = this.id,
            vehicle = this.vehicle.toDTO(),
            username = this.username,
            startDate = this.startDate,
            endDate = this.endDate,
            status = this.status,
            totalPrice = this.totalPrice,
        )
}

