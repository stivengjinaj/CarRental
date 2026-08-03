package org.example.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.example.reservationservice.dtos.CarModelDTO
import org.example.reservationservice.services.CarModelService
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.http.HttpStatus
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.*

@RestController
class CarModelController(private val carModelService: CarModelService) {

    private val logger = LoggerFactory.getLogger(CarModelController::class.java)

    @Operation( summary = "Get all car models",
        description = "Returns a paginated list of all car models. it is possible to order and filter by multiple criteria")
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
                        "detail": "Failed to convert 'minPrice' with value: 'c'",
                        "instance": "/api/v1/models/"
                    }
                """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @GetMapping("/api/v1/models/")
    fun getAllCarModels(@RequestParam("page", defaultValue = "0") page: Int,
                        @RequestParam("limit", defaultValue = "10") limit: Int,
                        @RequestParam("sort", defaultValue = "id,desc") sort: String,
                        @RequestParam(value = "brand", required = false) brand: String?,
                        @RequestParam(value = "segment", required = false) segment: String?,
                        @RequestParam(value = "transmissionType", required = false) transmissionType: String?,
                        @RequestParam(value = "engineType", required = false) engineType: String?,
                        @RequestParam(value = "minPrice", required = false) minPrice: Double?,
                        @RequestParam(value = "maxPrice", required = false) maxPrice: Double?,
                        @RequestParam(value = "year", required = false) year: Int?,
                        authentication: Authentication
    ) : Page<CarModelDTO> {
        logger.info("GET /api/v1/models")
        return carModelService.getAll(page, limit, sort, brand, segment, transmissionType, engineType, minPrice, maxPrice, year)
    }

    @Operation( summary = "Get a car model by id",
        description = "Returns the car model with the specified id it if successes.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "CarModel with specified id not found",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "CarModel with ID 15 not found",
                            "instance": "/api/v1/models/15/"
                        }
                """
                )])])
             ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/models/{carModelId}/")
    fun getCarModelById(@PathVariable("carModelId") carModelId : String,
                        authentication: Authentication) : CarModelDTO{
        logger.info("GET /api/v1/models/$carModelId")
        return carModelService.getById(carModelId.toLong())
    }

    @Operation( summary = "Add a new car model",
        description = "It creates the new car model defined in the body and returns it if successes.")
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
                        "detail": "Failed to convert 'minPrice' with value: 'c'",
                        "instance": "/api/v1/models/"
                    }
                """
                )])]),
        ApiResponse(responseCode = "409", description = "CarModel with specified brand and model already exists",
                content = [io.swagger.v3.oas.annotations.media.Content(
                mediaType = "application/json",
                examples = [io.swagger.v3.oas.annotations.media.ExampleObject(
                    value = """
                            {
                                "type": "about:blank",
                                "title": "Conflict",
                                "status": 409,
                                "detail": "CarModel with 'fiat punto' already exists",
                                "instance": "/api/v1/models/"
                            }
                    """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @PostMapping("/api/v1/models/")
    @ResponseStatus(HttpStatus.CREATED)
    fun createCarModel(@Valid @RequestBody carModel: CarModelDTO,
                       authentication: Authentication) : CarModelDTO{
        logger.info("POST /api/v1/models")
        return carModelService.create(carModel)
    }

    @Operation( summary = "Update a car model",
        description = "It updates the car model specified by the id with the values defined in the body and returns it if successes.")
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
                        "detail": "Failed to convert 'minPrice' with value: 'c'",
                        "instance": "/api/v1/models/"
                    }
                """
                )])]),
        ApiResponse(responseCode = "404", description = "CarModel with specified id not found",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "CarModel with ID 15 not found",
                            "instance": "/api/v1/models/15/"
                        }
                """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @PutMapping("/api/v1/models/{carModelId}")
    fun updateCarModel(@Valid @RequestBody carModel: CarModelDTO,
                       @PathVariable("carModelId") carModelId : String,
                       authentication: Authentication) : CarModelDTO{
        logger.info("PUT /api/v1/models/$carModelId")
        return carModelService.update(carModel,carModelId.toLong())
    }

    @Operation( summary = "Delete a car model",
        description = "It deletes the car model specified by the id.")
    @ApiResponses( value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(responseCode = "404", description = "CarModel with specified id not found",
            content = [Content(mediaType = "application/json",
                examples = [ExampleObject(
                    value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "CarModel with ID 15 not found",
                            "instance": "/api/v1/models/15/"
                        }
                """
                )])])
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER')")
    @DeleteMapping("/api/v1/models/{carModelId}")
    fun deleteCarModelById(@PathVariable("carModelId") carModelId : Long,
                           authentication: Authentication) {
        logger.info("DELETE /api/v1/models/$carModelId")
        return carModelService.delete(carModelId)
    }
}