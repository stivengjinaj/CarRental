package org.example.reservationservice.services

import org.example.reservationservice.dtos.CarModelDTO
import org.springframework.data.domain.Page

interface CarModelService {
    fun getAll(page: Int, limit: Int, sort: String, brand: String?, segment: String?, transmissionType: String?, engineType: String?, minPrice: Double?, maxPrice: Double?, year: Int?): Page<CarModelDTO>
    fun getById(id: Long): CarModelDTO
    fun create(carModel: CarModelDTO): CarModelDTO
    fun update(carModel: CarModelDTO, carModelId: Long): CarModelDTO
    fun delete(id: Long)
}