package org.example.usermanagementservice.exceptions

class UserNotFoundException(message: String) : RuntimeException(message)

class DuplicateUserException(message: String) : RuntimeException(message)

class UserAlreadyExistsException(message: String) : RuntimeException(message)

class UserNotAuthorizedException(message: String) : RuntimeException(message)

class UserNotValidException(message: String) : RuntimeException(message)

class UserNotEligible(message: String) : RuntimeException(message)