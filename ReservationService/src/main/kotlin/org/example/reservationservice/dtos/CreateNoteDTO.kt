package org.example.reservationservice.dtos

import jakarta.validation.constraints.NotBlank
import org.example.reservationservice.entities.Note
import org.example.reservationservice.entities.Vehicle
import java.time.LocalDateTime

data class CreateNoteDTO(
    @field:NotBlank val content: String,
    @field:NotBlank val author: String
) {
    fun toEntity(vehicle: Vehicle): Note = Note(
        content = this.content,
        author = this.author,
        date = LocalDateTime.now(),
        vehicle = vehicle
    )
}
