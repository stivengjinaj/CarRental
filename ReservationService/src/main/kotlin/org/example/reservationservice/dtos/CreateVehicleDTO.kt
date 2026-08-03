package org.example.reservationservice.dtos

import jakarta.validation.constraints.*
import org.example.reservationservice.entities.CarModel
import org.example.reservationservice.entities.Vehicle
import org.example.reservationservice.enums.VehicleStatus

data class CreateVehicleDTO(
    @field:NotBlank(message = "License plate is required")
    val licensePlate: String,

    @field:NotBlank(message = "VIN is required")
    val vin: String,

    @field:NotNull(message = "Status is required")
    val status: VehicleStatus = VehicleStatus.AVAILABLE,

    @field:Min(value = 0, message = "Kilometers must be non-negative")
    val kilometers: Int = 0,

    val needsCleaning: Boolean = false,
    val needsRepair: Boolean = false,
    val notes: String? = null,

    @field:NotNull(message = "Model ID is required")
    val modelId: Long
) {
    fun toEntity(carModel: CarModel): Vehicle = Vehicle(
        licensePlate = this.licensePlate,
        vin = this.vin,
        status = this.status,
        kilometers = this.kilometers,
        needsCleaning = this.needsCleaning,
        needsRepair = this.needsRepair,
        notes = this.notes,
        carModel = carModel
    )
}
