package org.example.reservationservice.controllers

import org.example.reservationservice.exceptions.DuplicateVehicleException
import org.example.reservationservice.exceptions.IncorrectVehicleStatus
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
class VehicleDetailsHandler : ResponseEntityExceptionHandler() {

    @ExceptionHandler(VehicleNotFoundException::class)
    fun handleVehicleNotFound(e: VehicleNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "Vehicle not found")

    @ExceptionHandler(DuplicateVehicleException::class)
    fun handleDuplicateVehicle(e: DuplicateVehicleException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message ?: "Duplicate vehicle")

    @ExceptionHandler(IncorrectVehicleStatus::class)
    fun handleIncorrectStatus(e: IncorrectVehicleStatus): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Invalid vehicle status")
}
