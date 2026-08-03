package org.example.paymentservice.exceptions

class ReservationNotFound(message: String) : RuntimeException(message)

class ReservationServiceNotAvailable(message: String) : RuntimeException(message)

class ReservationServiceCommunicationException(message: String) : RuntimeException(message)

class ReservationBadParameters(message: String) : RuntimeException(message)