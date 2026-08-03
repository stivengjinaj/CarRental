package org.example.reservationservice.entities

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import org.example.reservationservice.dtos.MaintenanceRecordDTO
import java.time.LocalDate

@Entity
class MaintenanceRecord(
    @field:NotBlank(message = "Maintenance type is required")
    var type: String,

    @field:NotNull(message = "Date is required")
    var date: LocalDate = LocalDate.now(),

    var description: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    var vehicle: Vehicle
) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null

    fun toDTO(): MaintenanceRecordDTO = MaintenanceRecordDTO(
        id = this.id,
        type = this.type,
        date = this.date,
        description = this.description,
        vehicleId = this.vehicle.id!!
    )
}
