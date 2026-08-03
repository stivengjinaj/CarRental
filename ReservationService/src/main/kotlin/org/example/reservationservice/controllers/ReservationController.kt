package org.example.reservationservice.controllers

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.example.reservationservice.dtos.ReservationDTO
import org.example.reservationservice.dtos.VehicleDTO
import org.example.reservationservice.enums.ReservationStatus
import org.example.reservationservice.exceptions.ReservationNotCreatedException
import org.example.reservationservice.integration.dtos.CreateReservationRequestDTO
import org.example.reservationservice.integration.services.PaymentIntegrationService
import org.example.reservationservice.integration.dtos.PaymentRequestDTO
import org.example.reservationservice.integration.dtos.PaymentResponseDTO
import org.example.reservationservice.integration.dtos.PickupRequestDTO
import org.example.reservationservice.integration.dtos.UpdateReservationRequestDTO
import org.example.reservationservice.services.ReservationServiceImpl
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken
import org.springframework.web.bind.annotation.*
import java.time.LocalDate


@RestController
class ReservationController(
    private val reservationService: ReservationServiceImpl,
    private val paymentIntegrationService: PaymentIntegrationService
) {

    @Operation(
        summary = "Add a new reservation",
        description = "It creates the new reservation defined in the body and returns it if successes."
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
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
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
                            "detail": "Vehicle with ID 1 is not available",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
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
                            "detail": "User with ID 1 is not eligible for a reservation",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @PostMapping("/api/v1/reservations")
    @ResponseStatus(HttpStatus.CREATED)
    fun createReservation(
        @RequestBody request: CreateReservationRequestDTO,
        authentication: Authentication
    ): ReservationDTO {
        val jwtAuth = authentication as JwtAuthenticationToken
        val username = jwtAuth.token.getClaimAsString("preferred_username")
        val token = jwtAuth.token.tokenValue

        val reservation = reservationService.createReservation(request, username, token)

        return reservation
    }

    @Operation(
        summary = "Get a reservation by id",
        description = "Returns the reservation with the specified id it if successes."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "Reservation with ID not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Reservation with ID 1 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/reservations/{id}")
    fun getReservation(
        @PathVariable id: Long,
        authentication: Authentication
    ): ResponseEntity<ReservationDTO> {
        val reservation = reservationService.getReservation(id)
        return ResponseEntity.ok(reservation)
    }

    @Operation(
        summary = "Get a reservation by user id",
        description = "Returns the list of reservations with the specified user id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK")
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/reservations/user/")
    fun getReservationByUsername(
        authentication: Authentication
    ): ResponseEntity<List<ReservationDTO>> {
        val jwtAuth = authentication as JwtAuthenticationToken
        val username = jwtAuth.token.getClaimAsString("preferred_username")

        val reservations = reservationService.getReservationByUsername(username)
        return ResponseEntity.ok(reservations)
    }

    @Operation(
        summary = "Update a reservation",
        description = "It updates the reservation specified by the id with the values defined in the body and returns it if successes."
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
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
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
                            "detail": "Vehicle with ID 1 is not available",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservation with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Reservation with ID 15 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @PutMapping("/api/v1/reservations/{id}")
    fun updateReservation(
        @PathVariable id: Long,
        @Valid @RequestBody request: UpdateReservationRequestDTO,
        authentication: Authentication
    ): ResponseEntity<ReservationDTO> {
        val updated = reservationService.updateReservation(id, request)
        return ResponseEntity.ok(updated)
    }

    @Operation(
        summary = "Delete a reservation",
        description = "It deletes the reservation specified by the id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "204", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "Vehicle with ID not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Reservation with ID 10 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @DeleteMapping("/api/v1/reservations/{id}")
    fun cancelReservation(@PathVariable id: Long,
                          authentication: Authentication): ResponseEntity<Unit> {
        reservationService.cancelReservation(id)
        return ResponseEntity.noContent().build()
    }

    @Operation(
        summary = "Delete a reservation by user id",
        description = "It deletes the reservation specified by the user id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "204", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "Vehicle with ID not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": ""Reservation with ID 10 not found"",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @DeleteMapping("/api/v1/reservations/{reservationId}/user/")
    fun cancelReservationByUsername(
        @PathVariable reservationId: Long,
        authentication: Authentication
    ): ResponseEntity<Unit> {
        val jwtAuth = authentication as JwtAuthenticationToken
        val username = jwtAuth.token.getClaimAsString("preferred_username")

        reservationService.deleteReservationById(reservationId)
        return ResponseEntity.noContent().build()
    }

    @Operation(
        summary = "Get available reservations",
        description = "Returns the available vehicles for the specified date range."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "400",
                description = "Invalid date range",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 400,
                            "detail": "Invalid date range",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/reservations/available")
    fun getAvailableVehicles(
        @RequestParam startDate: LocalDate,
        @RequestParam endDate: LocalDate,
        authentication: Authentication
    ) : ResponseEntity<List<VehicleDTO>?> {
        val availableVehicles = reservationService.getAvailableVehicles(startDate, endDate)
        return ResponseEntity.ok(availableVehicles)
    }

    @Operation(
        summary = "Pick up a car",
        description = "It picks up the car specified by the id."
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
                            "detail": "Invalid pickup time",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "User with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "User with ID 15 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Vehicle with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Vehicle with ID 15 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservation with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Reservation with ID 15 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @PutMapping("/api/v1/reservations/pickup/{reservationId}")
    fun pickUpCar(
        @PathVariable reservationId: Long,
        authentication: Authentication
    ) : ResponseEntity<Map<String, String>> {
        val jwtAuth = authentication as JwtAuthenticationToken
        val username = jwtAuth.token.getClaimAsString("preferred_username")
        val token = jwtAuth.token.tokenValue

        reservationService.pickupVehicle(username, reservationId, token)
        return ResponseEntity.ok(mapOf("message" to "Vehicle picked up"))
    }

    @Operation(
        summary = "Drop off a car",
        description = "It drops off the car specified by the id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "User with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "User with ID 15 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Reservation with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Reservation with ID 15 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @PutMapping("/api/v1/reservations/dropoff/{reservationId}")
    fun dropOffCar(
        @PathVariable reservationId: Long,
        authentication: Authentication
    ) : ResponseEntity<Map<String, String>> {
        val jwtAuth = authentication as JwtAuthenticationToken
        val username = jwtAuth.token.getClaimAsString("preferred_username")
        val token = jwtAuth.token.tokenValue

        reservationService.dropOffVehicle(username, reservationId, token)
        return ResponseEntity.ok(mapOf("message" to "Vehicle dropped off"))
    }

    @Operation(
        summary = "Get all payments",
        description = "Returns the list of all payments."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK")
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/payments")
    fun getPayments(
        authentication: Authentication
    ): ResponseEntity<List<PaymentResponseDTO>> {
        val jwtAuth = authentication as JwtAuthenticationToken
        val token = jwtAuth.token.tokenValue
        val payments = paymentIntegrationService.getPayments(token)
        return ResponseEntity.ok().body(payments)
    }

    @Operation(
        summary = "Get a payment by reservation id",
        description = "Returns the payment with the specified reservation id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "404",
                description = "Payment with specified reservation id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Payment with reservation ID 1 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF')")
    @GetMapping("/api/v1/payment/{reservationId}")
    fun getPayment(
        @PathVariable reservationId: Long,
        authentication: Authentication
    ): ResponseEntity<PaymentResponseDTO> {
        val jwtAuth = authentication as JwtAuthenticationToken
        val token = jwtAuth.token.tokenValue
        val paymentResponse = paymentIntegrationService.getPayment(reservationId, token)
        return ResponseEntity.ok().body(paymentResponse)
    }

    @Operation(
        summary = "Create a payment",
        description = "It creates the payment for the reservation specified by the id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "200", description = "OK"),
            ApiResponse(
                responseCode = "400",
                description = "Failed to create payment",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 400,
                            "detail": "Failed to create payment",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/reservations/payment/{reservationId}")
    fun createPayment(
        @PathVariable reservationId: Long,
        authentication: Authentication
    ): String {
        val jwtAuth = authentication as JwtAuthenticationToken
        val token = jwtAuth.token.tokenValue
        val reservation = reservationService.getReservation(reservationId)
        if (reservation.status != ReservationStatus.CREATED) {
            throw ReservationNotCreatedException(reservationId)
        }
        val payment = paymentIntegrationService.createPayment(
            PaymentRequestDTO(
                reservationId = reservation.id,
                amount = reservation.totalPrice
            ),
            token
        )
        if (payment.url != "")
            return payment.url
        else
            throw IllegalStateException("Payment URL is not available")

    }

    @Operation(
        summary = "Update reservation status",
        description = "It updates the reservation status specified by the id."
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "204", description = "No Content"),
            ApiResponse(
                responseCode = "404",
                description = "Reservation with specified id not found",
                content = [Content(
                    mediaType = "application/json",
                    examples = [ExampleObject(
                        value = """
                        {
                            "type": "about:blank",
                            "title": "Not Found",
                            "status": 404,
                            "detail": "Reservation with ID 1 not found",
                            "instance": "/api/v1/reservations"
                        }
                        """
                    )]
                )]
            )
        ]
    )
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_STAFF') or hasRole('ROLE_CUSTOMER')")
    @PutMapping("/api/v1/reservations/{reservationId}/status")
    fun updateReservationStatus(
        @PathVariable reservationId: Long,
        authentication: Authentication
    ): ResponseEntity<Void> {
        reservationService.updateReservationStatus(reservationId)
        return ResponseEntity.noContent().build()
    }
}
