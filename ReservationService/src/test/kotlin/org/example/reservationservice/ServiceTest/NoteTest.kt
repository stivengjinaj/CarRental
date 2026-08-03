package org.example.reservationservice.ServiceTest

import jakarta.validation.ConstraintViolationException
import org.example.reservationservice.IntegrationTest
import org.example.reservationservice.dtos.CreateNoteDTO
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.example.reservationservice.services.NoteServiceImpl
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import kotlin.test.assertNotNull

class NoteTest: IntegrationTest() {
    @Autowired
    private lateinit var noteServiceImpl: NoteServiceImpl
    @Nested
    @DisplayName("get notes")
    open inner class getNotes {
        @Test
        @Transactional
        @Rollback
        open fun getNotesOk() {
            val notes = noteServiceImpl.getNotesForVehicle(1L,null,null,null,null,null, null)
            assert(notes.content.size == 2)
        }
        @Test
        @Transactional
        @Rollback
        open fun filterByDate() {
            val notes = noteServiceImpl.getNotesForVehicle(1L,null, LocalDate.of(2024,12,2),LocalDate.of(2024,12,6),null,null, null)
            assert(notes.content.size == 1)
        }
    }
    @Nested
    @DisplayName("create notes")
    open inner class createNotes {
        @Test
        @Transactional
        @Rollback
        open fun createNoteOk() {
            val createNoteDTO = CreateNoteDTO("notes for a new car", "pippo")
            val note = noteServiceImpl.createNote(1L,createNoteDTO)
            assertNotNull(note)
            assert(noteServiceImpl.getNotesForVehicle(1L,"pippo",null,null,null,null, null).content.size == 1)
        }
        @Test
        @Transactional
        @Rollback
        open fun createNoteWithEmptyContentFails() {
            assertThrows<ConstraintViolationException> {
                noteServiceImpl.createNote(1L, CreateNoteDTO("", ""))
            }
        }
        @Test
        @Transactional
        @Rollback
        open fun checkDate() {
            val createNoteDTO = CreateNoteDTO("notes for a new car", "pippo")
            val note = noteServiceImpl.createNote(1L,createNoteDTO)
            val date = LocalDate.now()
            assert(note.date.toLocalDate() == date)
        }
        @Test
        @Transactional
        @Rollback
        open fun createNoteForNonexistentVehicleFails() {
            assertThrows<VehicleNotFoundException> {
                noteServiceImpl.createNote(999L, CreateNoteDTO("content", "pippo"))
            }
        }

    }
}