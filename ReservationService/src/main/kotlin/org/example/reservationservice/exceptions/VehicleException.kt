package org.example.reservationservice.exceptions

import org.example.reservationservice.enums.VehicleStatus

class VehicleNotFoundException(id: Long?) : RuntimeException("Vehicle with ID $id not found")

class DuplicateVehicleException(plate: String) : RuntimeException("Vehicle with license plate '$plate' already exists")

class IncorrectVehicleStatus(status: String) : RuntimeException(
    "Invalid vehicle status provided: $status. Must be one of ${VehicleStatus.entries.joinToString()}"
)

class VehicleNotAvailableException(id: Long) : RuntimeException("Vehicle with ID $id is not available")