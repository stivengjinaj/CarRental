package org.example.reservationservice.dtos

import java.time.LocalDate

data class UserDTO(
    val id: Long?,
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val phoneNumber: String,
    val address: String,
    val role: String,
    val preferences: Set<String> = emptySet(),
    val reliabilityScore: Int = 0,
    val rentalHistory: List<ReservationDTO> = emptyList(),
    val driverLicenseExpiryDate: LocalDate,
    val dateOfBirth: LocalDate
)