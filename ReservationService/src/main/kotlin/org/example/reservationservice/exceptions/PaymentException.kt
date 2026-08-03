package org.example.reservationservice.exceptions

class PaymentException(message: String) : RuntimeException(message)

class PaymentServiceUnavailable(message: String) : RuntimeException(message)

class PaymentNotFoundException(message: String) : RuntimeException(message)