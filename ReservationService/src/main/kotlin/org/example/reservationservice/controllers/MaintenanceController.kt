package org.example.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.example.reservationservice.services.MaintenanceRecordService
import jakarta.validation.Valid
import org.example.reservationservice.dtos.MaintenanceRecordDTO
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*
import java.time.LocalDate

@RestController
class MaintenanceController(private val maintenanceService: MaintenanceRecordService) {

    @Operation(
        summary = "Get maintenance records by vehicle",
        description = "Returns a paginated list of maintenance records for the specified vehicle with optional filters for type and date range."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "No maintenance records found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "No maintenance records found for vehicleId 1",
                            "instance": "/api/v1/vehicles/1/maintenances/"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @GetMapping("/api/v1/vehicles/{vehicleId}/maintenances/")
    fun getMaintenanceByVehicle(
        @PathVariable vehicleId: Long,
        @RequestParam(required = false) type: String?,
        @RequestParam(required = false) fromDate: LocalDate?,
        @RequestParam(required = false) toDate: LocalDate?,
        pageable: Pageable,
        authentication: Authentication
    ): Page<MaintenanceRecordDTO> {
        return maintenanceService.getMaintenanceByVehicleId(vehicleId, type, fromDate, toDate, pageable)
    }

    @Operation(
        summary = "Get a maintenance record by id",
        description = "Returns the maintenance record with the specified id for the given vehicle."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "Maintenance record not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Maintenance record with id 1 not found",
                            "instance": "/api/v1/vehicles/1/maintenances/1"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @GetMapping("/api/v1/vehicles/{vehicleId}/maintenances/{maintenanceId}")
    fun getMaintenanceById(@PathVariable vehicleId: Long,
                           @PathVariable maintenanceId: Long,
                           authentication: Authentication): MaintenanceRecordDTO =
        maintenanceService.getMaintenanceById(vehicleId, maintenanceId)

    @Operation(
        summary = "Add a new maintenance record",
        description = "Creates a new maintenance record for the specified vehicle and returns it if successful."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "201", description = "CREATED"),
            ApiResponse(
                responseCode = "400",
                description = "Bad Request",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Bad Request",
                            "status": 400,
                            "detail": "Failed to read request",
                            "instance": "/api/v1/vehicles/1/maintenances/"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Vehicle not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Vehicle with id 1 not found",
                            "instance": "/api/v1/vehicles/1/maintenances/"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @PostMapping("/api/v1/vehicles/{vehicleId}/maintenances/")
    @ResponseStatus(HttpStatus.CREATED)
    fun addMaintenance(
        @PathVariable vehicleId: Long,
        @RequestBody @Valid dto: MaintenanceRecordDTO,
        authentication: Authentication
    ): MaintenanceRecordDTO = maintenanceService.addMaintenance(vehicleId, dto)

    @Operation(
        summary = "Update a maintenance record",
        description = "Updates the maintenance record specified by the id with the values defined in the body and returns it if successful."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "400",
                description = "Bad Request",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Bad Request",
                            "status": 400,
                            "detail": "Failed to read request",
                            "instance": "/api/v1/vehicles/1/maintenances/1"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Vehicle not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Vehicle with id 1 not found",
                            "instance": "/api/v1/vehicles/1/maintenances/1"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Maintenance record not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Maintenance record with id 1 not found",
                            "instance": "/api/v1/vehicles/1/maintenances/1"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @PutMapping("/api/v1/vehicles/{vehicleId}/maintenances/{maintenanceId}")
    fun updateMaintenance(
        @PathVariable vehicleId: Long,
        @PathVariable maintenanceId: Long,
        @RequestBody @Valid dto: MaintenanceRecordDTO,
        authentication: Authentication
    ): MaintenanceRecordDTO = maintenanceService.updateMaintenance(vehicleId, maintenanceId, dto)

    @Operation(
        summary = "Delete a maintenance record",
        description = "Deletes the maintenance record specified by the id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "204", description = "No Content"),
            ApiResponse(
                responseCode = "404",
                description = "Maintenance record not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Maintenance record with id 1 not found",
                            "instance": "/api/v1/maintenances/1"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @DeleteMapping("/api/v1/maintenances/{maintenanceId}")
    fun deleteMaintenance(
        @PathVariable maintenanceId: Long,
        authentication: Authentication
    ): ResponseEntity<String> {
        maintenanceService.deleteMaintenance(maintenanceId)
        return ResponseEntity.noContent().build()
    }
}