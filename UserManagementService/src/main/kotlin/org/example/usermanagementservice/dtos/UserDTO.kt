package org.example.usermanagementservice.dtos

import org.example.usermanagementservice.enums.ROLE
import java.time.LocalDate

data class UserDTO(
    val id: Long?,
    val firstName: String,
    val lastName: String,
    val username: String,
    val email: String,
    val phoneNumber: String,
    val address: String,
    val role: ROLE,
    val preferences: Set<String> = emptySet(),
    val reliabilityScore: Int = 0,
    val driverLicenseExpiryDate: LocalDate,
    val dateOfBirth: LocalDate
)