package org.example.reservationservice.services

import org.example.reservationservice.dtos.CreateNoteDTO
import org.example.reservationservice.dtos.NoteDTO
import org.springframework.data.domain.Page
import java.time.LocalDate

interface NoteService {
    fun getNotesForVehicle(
        vehicleId: Long,
        author: String?,
        startDate: LocalDate?,
        endDate: LocalDate?,
        sort: String?,
        page: Int?,
        limit: Int?
    ): Page<NoteDTO>
    fun createNote(vehicleId: Long, dto: CreateNoteDTO): NoteDTO
}
