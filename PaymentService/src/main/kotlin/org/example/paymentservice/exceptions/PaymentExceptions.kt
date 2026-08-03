package org.example.paymentservice.exceptions

class PaymentNotFound(message: String) : RuntimeException(message)

class PaymentMethodNotFound(message: String) : RuntimeException(message)

class PaymentCouldNotBeCreated(message: String) : RuntimeException(message)

class PaymentAlreadyCompleted(message: String) : RuntimeException(message)

class PaymentPending(message: String) : RuntimeException(message)

class PaymentReservationMissing(message: String) : RuntimeException(message)

class PaymentStatusError(message: String) : RuntimeException(message)