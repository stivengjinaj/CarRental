package org.example.reservationservice.dtos

import org.example.reservationservice.enums.VehicleStatus

data class VehicleDTO(
    val id: Long?,
    val price: Double,
    val licensePlate: String,
    val vin: String,
    val status: VehicleStatus,
    val kilometers: Int,
    val needsCleaning: Boolean,
    val needsRepair: Boolean,
    val notes: String?,
    val modelId: Long?,
    val modelBrand: String,
    val modelName: String
)
