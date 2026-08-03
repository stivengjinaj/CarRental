package org.example.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.example.reservationservice.dtos.CreateNoteDTO
import org.example.reservationservice.dtos.NoteDTO
import org.example.reservationservice.services.NoteService
import org.springframework.data.domain.Page
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
class NoteController(
    private val noteService: NoteService
) {

    @Operation( summary = "Get all notes",
        description = "Returns a paginated list of all notes. it is possible to order and filter by multiple criteria")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Vehicle with specified id not found",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Vehicle with ID 15 not found",
                            "instance": "/api/v1/models/15/"
                        }
                """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @GetMapping("/api/v1/vehicles/{vehicleId}/notes/")
    fun getNotes(
        @PathVariable vehicleId: Long,
        @RequestParam(required = false) author: String?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) startDate: LocalDate?,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) endDate: LocalDate?,
        @RequestParam(required = false) sort: String?,
        @RequestParam(required = false) page: Int?,
        @RequestParam(required = false) limit: Int?,
        authentication: Authentication
    ): ResponseEntity<Page<NoteDTO>> {
        val notes = noteService.getNotesForVehicle(vehicleId, author, startDate, endDate, sort, page, limit)
        return ResponseEntity.ok(notes)
    }

    @Operation( summary = "Update a note",
        description = "It updates the note specified by the id with the values defined in the body and returns it if successes.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "Vehicle with specified id not found",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Vehicle with ID 15 not found",
                            "instance": "/api/v1/models/15/"
                        }
                """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @PostMapping("/api/v1/vehicles/{vehicleId}/notes/")
    @ResponseStatus(HttpStatus.CREATED)
    fun createNote(
        @PathVariable vehicleId: Long,
        @RequestBody @Valid dto: CreateNoteDTO,
        authentication: Authentication
    ): ResponseEntity<NoteDTO> {
        val created = noteService.createNote(vehicleId, dto)
        return ResponseEntity.status(HttpStatus.CREATED).body(created)
    }
}
