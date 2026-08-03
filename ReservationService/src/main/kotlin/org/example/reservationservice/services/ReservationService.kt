package org.example.reservationservice.services

import org.example.reservationservice.dtos.ReservationDTO
import org.example.reservationservice.dtos.VehicleDTO
import org.example.reservationservice.integration.dtos.CreateReservationRequestDTO
import org.example.reservationservice.integration.dtos.UpdateReservationRequestDTO
import java.time.LocalDate

interface ReservationService {
    fun createReservation(request: CreateReservationRequestDTO, username: String, token: String): ReservationDTO
    fun getReservation(id: Long): ReservationDTO
    fun getReservationByUsername(username: String): List<ReservationDTO>
    fun updateReservation(id: Long, request: UpdateReservationRequestDTO): ReservationDTO
    fun cancelReservation(id: Long)
    fun deleteReservationById(reservationId: Long)
    fun getAvailableVehicles(startDate: LocalDate, endDate: LocalDate): List<VehicleDTO>
    fun pickupVehicle(username: String, reservationId: Long, token: String)
    fun dropOffVehicle(username: String, reservationId: Long, token: String)
    fun getReservationsByVehicleId(vehicleId: Long): List<ReservationDTO>
}