package org.example.reservationservice.entities

import jakarta.persistence.*
import jakarta.validation.constraints.NotBlank
import org.example.reservationservice.dtos.NoteDTO
import java.time.LocalDateTime

@Entity
class Note(

    @field:NotBlank
    var content: String,

    @field:NotBlank
    var author: String,

    var date: LocalDateTime = LocalDateTime.now(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id")
    var vehicle: Vehicle
) {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long? = null

    fun toDTO(): NoteDTO = NoteDTO(
        id = this.id,
        content = this.content,
        author = this.author,
        date = this.date,
        vehicleId = this.vehicle.id!!,
    )
}
