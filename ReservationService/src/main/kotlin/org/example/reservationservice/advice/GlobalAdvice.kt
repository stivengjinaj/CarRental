package org.example.reservationservice.advice

import jakarta.validation.ConstraintViolationException
import org.example.reservationservice.exceptions.CarModelNotFound
import org.example.reservationservice.exceptions.DuplicateCarModel
import org.example.reservationservice.exceptions.DuplicateVehicleException
import org.example.reservationservice.exceptions.IncorrectEngineType
import org.example.reservationservice.exceptions.IncorrectTransmissionType
import org.example.reservationservice.exceptions.IncorrectVehicleStatus
import org.example.reservationservice.exceptions.InvalidDateRange
import org.example.reservationservice.exceptions.InvalidPickupTimeException
import org.example.reservationservice.exceptions.NotFoundException
import org.example.reservationservice.exceptions.PaymentException
import org.example.reservationservice.exceptions.PaymentNotFoundException
import org.example.reservationservice.exceptions.PaymentServiceUnavailable
import org.example.reservationservice.exceptions.ReservationForUserNotFoundException
import org.example.reservationservice.exceptions.ReservationNotCreatedException
import org.example.reservationservice.exceptions.ReservationNotFoundException
import org.example.reservationservice.exceptions.UserNotEligible
import org.example.reservationservice.exceptions.UserNotFound
import org.example.reservationservice.exceptions.VehicleNotAvailableException
import org.example.reservationservice.exceptions.VehicleNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalAdvice: ResponseEntityExceptionHandler() {

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception): ResponseEntity<String> {
        ex.printStackTrace()
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ex.message)
    }

    @ExceptionHandler(CarModelNotFound::class)
    fun handleCarModelNotFound(e: CarModelNotFound) =
        ProblemDetail.forStatusAndDetail( HttpStatus.NOT_FOUND, e.message!! )

    @ExceptionHandler(DuplicateCarModel::class)
    fun handleDuplicateCarModel(e: DuplicateCarModel) =
        ProblemDetail.forStatusAndDetail( HttpStatus.CONFLICT, e.message!! )

    @ExceptionHandler(IncorrectEngineType::class)
    fun handleIncorrectEngineType(e: IncorrectEngineType) =
        ProblemDetail.forStatusAndDetail( HttpStatus.CONFLICT, e.message!! )

    @ExceptionHandler(IncorrectTransmissionType::class)
    fun handleIncorrectIncorrectTransmissionType(e: IncorrectTransmissionType) =
        ProblemDetail.forStatusAndDetail( HttpStatus.CONFLICT, e.message!! )

    @ExceptionHandler(ConstraintViolationException::class)
    fun handleValidationErrors(ex: ConstraintViolationException): ProblemDetail {
        val errors: MutableMap<String, String> = HashMap()
        ex.constraintViolations.forEach{ violation ->
            errors[violation.propertyPath.toString()] = violation.message
        }
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "validation error"
            this.properties = errors as Map<String, Any>
        }
    }

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFoundException(ex: NotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.message ?: "Not found")

    @ExceptionHandler(IllegalStateException::class)
    fun handleIllegalStateException(ex: IllegalStateException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.message ?: "Invalid request state")

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.message ?: "Invalid argument")

    @ExceptionHandler(VehicleNotFoundException::class)
    fun handleVehicleNotFound(e: VehicleNotFoundException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "Vehicle not found")

    @ExceptionHandler(VehicleNotAvailableException::class)
    fun handleVehicleNotAvailable(e: VehicleNotAvailableException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Vehicle not available")
    @ExceptionHandler(DuplicateVehicleException::class)
    fun handleDuplicateVehicle(e: DuplicateVehicleException): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message ?: "Duplicate vehicle")

    @ExceptionHandler(IncorrectVehicleStatus::class)
    fun handleIncorrectStatus(e: IncorrectVehicleStatus): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Invalid vehicle status")

    @ExceptionHandler(UserNotFound::class)
    fun handleUserNotFound(e: UserNotFound): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "User not found")

    @ExceptionHandler(UserNotEligible::class)
    fun handleUserNotEligible(e: UserNotEligible): ProblemDetail =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "User not eligible for reservation")

    @ExceptionHandler(InvalidDateRange::class)
    fun handleInvalidDateRange(e: InvalidDateRange) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Invalid date range")

    @ExceptionHandler(InvalidPickupTimeException::class)
    fun handleInvalidPickupTime(e: InvalidPickupTimeException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Invalid pickup time")

    @ExceptionHandler(ReservationNotFoundException::class)
    fun handleReservationNotFound(e: ReservationNotFoundException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "Reservation not found")

    @ExceptionHandler(ReservationNotCreatedException::class)
    fun handleReservationNotCreated(e: ReservationNotCreatedException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Reservation not created")

    @ExceptionHandler(ReservationForUserNotFoundException::class)
    fun handleReservationForUserNotFound(e: ReservationForUserNotFoundException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "No reservations found for user")

    @ExceptionHandler(PaymentException::class)
    fun handlePaymentException(e: PaymentException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message ?: "Payment failed")

    @ExceptionHandler(PaymentServiceUnavailable::class)
    fun handlePaymentServiceUnavailable(e: PaymentServiceUnavailable) =
        ProblemDetail.forStatusAndDetail(HttpStatus.SERVICE_UNAVAILABLE, e.message ?: "Payment service unavailable")

    @ExceptionHandler(PaymentNotFoundException::class)
    fun handlePaymentNotFound(e: PaymentNotFoundException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message ?: "Payment not found")
}