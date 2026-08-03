package org.example.reservationservice.exceptions

class ReservationNotFoundException(id: Long) : RuntimeException("Reservation with id $id not found")

class ReservationForUserNotFoundException(username: String) : RuntimeException("No reservations found for user with username $username")

class ReservationNotCreatedException(id: Long) : RuntimeException("Reservation with ID $id not created")

class UserNotEligible(username: String) : RuntimeException("You are not eligible for a reservation")

class UserNotFound() : RuntimeException("User not found")

class InvalidDateRange() : RuntimeException("Invalid date range")

class InvalidPickupTimeException() : RuntimeException("Invalid pickup time")