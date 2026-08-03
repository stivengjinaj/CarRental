package org.example.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.example.reservationservice.dtos.CreateVehicleDTO
import org.example.reservationservice.dtos.VehicleDTO
import org.example.reservationservice.services.VehicleService
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.web.bind.annotation.*

@RestController
class VehicleController(
    private val vehicleService: VehicleService
) {
    @Operation( summary = "Get all vehicles",
        description = "Returns a paginated list of all vehicles. it is possible to order and filter by multiple criteria")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "400", description = "Bad Request",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                    {
                        "type": "about:blank",
                        "title": "Bad Request",
                        "status": 400,
                        "detail": "Failed to convert 'minKilometers' with value: 'c'",
                        "instance": "/api/v1/models/"
                    }
                """
                )])])
    ])
    @GetMapping("/api/v1/vehicles/")
    fun getAllVehicles(
        @RequestParam(name = "page", defaultValue = "0") page: Int,
        @RequestParam(name = "limit", defaultValue = "10") limit: Int,
        @RequestParam(name = "sort", defaultValue = "id,asc") sort: String,
        @RequestParam(name = "status", required = false) status: String?,
        @RequestParam(name = "needsCleaning", required = false) needsCleaning: Boolean?,
        @RequestParam(name = "needsRepair", required = false) needsRepair: Boolean?,
        @RequestParam(name = "minKilometers", required = false) minKilometers: Int?,
        @RequestParam(name = "maxKilometers", required = false) maxKilometers: Int?,
        @RequestParam(name = "carModelId", required = false) carModelId: Long?,
    ) : Page<VehicleDTO> {
        return vehicleService.getAll(
            page = page,
            limit = limit,
            sort = sort,
            status = status,
            needsCleaning = needsCleaning,
            needsRepair = needsRepair,
            minKilometers = minKilometers,
            maxKilometers = maxKilometers,
            carModelId = carModelId
        )
    }

    @Operation( summary = "Get a vehicles by id",
        description = "Returns the vehicle with the specified id it if successes.")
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
    @GetMapping("api/v1/vehicles/{id}/")
    fun getById(@PathVariable id: Long,
                authentication: Authentication): ResponseEntity<VehicleDTO> {
        val vehicle = vehicleService.getById(id)
        return ResponseEntity.ok(vehicle)
    }

    @Operation( summary = "Add a new vehicle",
        description = "It creates the new vehicle defined in the body and returns it if successes.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "201", description = "CREATED"),
        ApiResponse(responseCode = "400", description = "Bad Request",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                    {
                        "type": "about:blank",
                        "title": "Bad Request",
                        "status": 400,
                        "detail": "Failed to convert 'minKilometers' with value: 'c'",
                        "instance": "/api/v1/models/"
                    }
                """
                )])]),
        ApiResponse(responseCode = "409", description = "Vehicle with specified license plate already exists",
            content = [io.swagger.v3.oas.annotations.media.Content(
                mediaType = "application/json",
                examples = [io.swagger.v3.oas.annotations.media.ExampleObject(
                    value = """
                            {
                                "type": "about:blank",
                                "title": "Conflict",
                                "status": 409,
                                "detail": "Vehicle with license plate 'AA1234BB' already exists",
                                "instance": "/api/v1/models/"
                            }
                    """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @PostMapping("/api/v1/vehicles/")
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody @Valid dto: CreateVehicleDTO,
               authentication: Authentication): VehicleDTO {
        return vehicleService.create(dto)
    }

    @Operation( summary = "Update a vehicle",
        description = "It updates the vehicle specified by the id with the values defined in the body and returns it if successes.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "400", description = "Bad Request",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                    {
                        "type": "about:blank",
                        "title": "Bad Request",
                        "status": 400,
                        "detail": "Failed to convert 'minKilometers' with value: 'c'",
                        "instance": "/api/v1/models/"
                    }
                """
                )])]),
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
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @PutMapping("/api/v1/vehicles/{id}/")
    fun update(
        @PathVariable id: Long,
        @RequestBody @Valid dto: CreateVehicleDTO,
        authentication: Authentication
    ): ResponseEntity<VehicleDTO> {
        val updated = vehicleService.update(id, dto)
        return ResponseEntity.ok(updated)
    }

    @Operation( summary = "Delete a vehicle",
        description = "It deletes the vehicle specified by the id.")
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
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @DeleteMapping("/api/v1/vehicles/{id}/")
    fun delete(@PathVariable id: Long,
               authentication: Authentication): ResponseEntity<Void> {
        vehicleService.delete(id)
        return ResponseEntity.noContent().build()
    }
}
