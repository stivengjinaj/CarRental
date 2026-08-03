package org.example.reservationservice.repositories

import org.example.reservationservice.entities.Reservation
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface ReservationRepository : JpaRepository<Reservation, Long> {
    fun getReservationByUsername(username: String): List<Reservation>
    @Query("SELECT r FROM Reservation r WHERE r.vehicle.id = :vehicleId " +
            "AND r.id != :excludeReservationId " +
            "AND r.status = 'COMPLETED' " +
            "AND ((r.startDate <= :endDate AND r.endDate >= :startDate))")
    fun findOverlappingReservations(
        @Param("vehicleId") vehicleId: Long,
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate,
        @Param("excludeReservationId") excludeReservationId: Long
    ): List<Reservation>
    fun findByUsernameAndVehicleId(username: String, vehicleId: Long): Reservation?
    fun getReservationsByVehicleId( vehicleId: Long): List<Reservation>
}