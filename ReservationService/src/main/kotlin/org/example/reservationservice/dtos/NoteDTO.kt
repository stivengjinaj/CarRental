package org.example.reservationservice.dtos

import java.time.LocalDateTime

data class NoteDTO(
    val id: Long?,
    val content: String,
    val author: String,
    val date: LocalDateTime,
    val vehicleId: Long
)
