package org.example.reservationservice.repositories

import org.example.reservationservice.entities.Vehicle
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface VehicleRepository : JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {
    fun findByLicensePlate(plate: String): Vehicle?

    @Query("""
    SELECT v
    FROM Vehicle v
    WHERE v.status = 'AVAILABLE'
    AND v.id NOT IN (
        SELECT r.vehicle.id
        FROM Reservation r
        WHERE (r.status = 'COMPLETED' OR r.status = 'CREATED')
        AND r.startDate <= :endDate AND r.endDate >= :startDate
    )
""")
    fun findAvailableVehicles(
        @Param("startDate") startDate: LocalDate,
        @Param("endDate") endDate: LocalDate
    ): List<Vehicle>
    fun findVehicleByCarModelId(
        @Param("carModelId") carModelId: Long
    ): List<Vehicle>
}
