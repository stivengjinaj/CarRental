package org.example.trackingservice

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface TripRepository: JpaRepository<Trip, Long>, JpaSpecificationExecutor<Trip> {
    fun findByReservationId(reservationId: Long): Trip?
}