package org.example.paymentservice.advice

import org.example.paymentservice.exceptions.*
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalAdvice {

    @ExceptionHandler(PaymentNotFound::class)
    fun handlePaymentNotFound(e: PaymentNotFound) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message!!)

    @ExceptionHandler(PaymentMethodNotFound::class)
    fun handlePaymentMethodNotFound(e: PaymentMethodNotFound) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message!!)

    @ExceptionHandler(PaymentCouldNotBeCreated::class)
    fun handlePaymentCouldNotBeCreated(e: PaymentCouldNotBeCreated) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message!!)

    @ExceptionHandler(PaymentAlreadyCompleted::class)
    fun handlePaymentAlreadyCompleted(e: PaymentAlreadyCompleted) =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message!!)

    @ExceptionHandler(PaymentPending::class)
    fun handlePaymentPending(e: PaymentPending) =
        ProblemDetail.forStatusAndDetail(HttpStatus.valueOf(401), e.message!!)

    @ExceptionHandler(ReservationNotFound::class)
    fun handleReservationNotFound(e: ReservationNotFound) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message!!)

    @ExceptionHandler(ReservationServiceNotAvailable::class)
    fun handleReservationServiceNotAvailable(e: ReservationServiceNotAvailable) =
        ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.message!!)

    @ExceptionHandler(ReservationServiceCommunicationException::class)
    fun handleReservationServiceCommunicationException(e: ReservationServiceCommunicationException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, e.message!!)

    @ExceptionHandler(PaymentReservationMissing::class)
    fun handlePaymentReservationMissing(e: PaymentReservationMissing) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message!!)

    @ExceptionHandler(ReservationBadParameters::class)
    fun handleReservationBadParameters(e: ReservationBadParameters) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message!!)

    @ExceptionHandler(PaymentStatusError::class)
    fun handlePaymentStatusError(e: PaymentStatusError) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message!!)
}