package org.example.reservationservice.repositories

import org.example.reservationservice.entities.CarModel
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface CarModelRepository: JpaRepository<CarModel, Long>, JpaSpecificationExecutor<CarModel> {
    fun existsByBrandAndModel(brand: String, model: String): Boolean
}