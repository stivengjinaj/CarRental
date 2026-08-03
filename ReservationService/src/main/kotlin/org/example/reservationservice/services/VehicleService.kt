package org.example.reservationservice.services

import org.example.reservationservice.dtos.CreateVehicleDTO
import org.example.reservationservice.dtos.VehicleDTO
import org.springframework.data.domain.Page

interface VehicleService {
    fun getAll(page: Int, limit: Int, sort: String, status: String?, needsCleaning: Boolean?, needsRepair: Boolean?, minKilometers: Int?, maxKilometers: Int?, carModelId: Long?): Page<VehicleDTO>
    fun getById(id: Long): VehicleDTO
    fun create(dto: CreateVehicleDTO): VehicleDTO
    fun update(id: Long, dto: CreateVehicleDTO): VehicleDTO
    fun delete(id: Long)
}
