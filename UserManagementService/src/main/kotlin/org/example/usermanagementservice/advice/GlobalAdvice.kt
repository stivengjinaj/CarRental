package org.example.usermanagementservice.advice

import org.example.usermanagementservice.exceptions.DuplicateUserException
import org.example.usermanagementservice.exceptions.UserAlreadyExistsException
import org.example.usermanagementservice.exceptions.UserNotAuthorizedException
import org.example.usermanagementservice.exceptions.UserNotEligible
import org.example.usermanagementservice.exceptions.UserNotFoundException
import org.example.usermanagementservice.exceptions.UserNotValidException
import org.springframework.http.HttpStatus
import org.springframework.http.ProblemDetail
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler

@RestControllerAdvice
class GlobalAdvice: ResponseEntityExceptionHandler() {
    @ExceptionHandler(UserNotFoundException::class)
    fun handleUserNotFound(e: UserNotFoundException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.message!!)

    @ExceptionHandler(DuplicateUserException::class)
    fun handleDuplicateUser(e: DuplicateUserException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message!!)

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleIllegalArgumentException(ex: IllegalArgumentException): ProblemDetail {
        return ProblemDetail.forStatus(HttpStatus.BAD_REQUEST).apply {
            title = "validation error"
            detail = ex.message
        }
    }

    @ExceptionHandler(UserAlreadyExistsException::class)
    fun handleUserAlreadyExists(e: UserAlreadyExistsException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.message!!)

    @ExceptionHandler(UserNotAuthorizedException::class)
    fun handleUserNotAuthorized(e: UserNotAuthorizedException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, e.message!!)

    @ExceptionHandler(UserNotValidException::class)
    fun handleUserNotValid(e: UserNotValidException) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message!!)

    @ExceptionHandler(UserNotEligible::class)
    fun handleUserNotEligible(e: UserNotEligible) =
        ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.message!!)
}