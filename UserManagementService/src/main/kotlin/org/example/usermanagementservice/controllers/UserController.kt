package org.example.usermanagementservice.controllers

import jakarta.validation.Valid
import org.example.usermanagementservice.dtos.UserDTO
import org.example.usermanagementservice.services.UserServiceImpl
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.Authentication

@CrossOrigin(origins = ["*"])
@RestController
class UserController(private val userService: UserServiceImpl) {


    @GetMapping("/api/v1/users/me")
    fun me(authentication: Authentication?): Map<String, Any?> {
        if (authentication!=null) {
            return mapOf(
                "userservice" to "User Management Service",
                "name" to authentication,
                "role" to authentication.authorities.map { it.authority }
            )
        } else {
            return mapOf(
                "error" to "User not authenticated"
            )
        }
    }

    @GetMapping("/api/v1/users/token")
    fun debugToken(authentication: Authentication?): Map<String, Any?> {
        return mapOf(
            "authorizationHeader" to authentication
        )
    }

    @Operation(
        summary = "Get all users",
        description = "Returns a paginated list of all users. It is possible to order and filter by multiple criteria"
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(
            responseCode = "400",
            description = "Bad Request",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Bad Request",
    "status": 400,
    "detail": "Failed to convert 'page' with value: 'c'",
    "instance": "/api/v1/users/"
}"""
                )]
            )]
        )
    ])
    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/users/")
    fun getAllUsers(
        @RequestParam("page", defaultValue = "0") page: Int,
        @RequestParam("limit", defaultValue = "10") limit: Int,
        @RequestParam("sort", defaultValue = "id,asc") sort: String,
        authentication: Authentication
    ): List<UserDTO> {
        return userService.getAllUsers(page, limit, sort)
    }

    @Operation(
        summary = "Get a user by id",
        description = "Returns the user with the specified id if it exists."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(
            responseCode = "404",
            description = "User with specified id not found",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Not Found",
    "status": 404,
    "detail": "User with ID 15 not found",
    "instance": "/api/v1/users/15/"
}"""
                )]
            )]
        )
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/users/{username}")
    fun getUserByUsername(
        authentication: Authentication,
        @PathVariable("username") username: String
    ): UserDTO {
        if (authentication != null) {
            println(authentication)
        }
        return userService.getUserByUsername(username)
    }

    @Operation(
        summary = "Add a new user",
        description = "Creates a new user with the data provided in the request body and returns it if successful."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Created"),
        ApiResponse(
            responseCode = "400",
            description = "Bad Request",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Bad Request",
    "status": 400,
    "detail": "Failed to convert 'date of birth' with value: 'c'",
    "instance": "/api/v1/users/"
}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "409",
            description = "User with specified email already exists",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Conflict",
    "status": 409,
    "detail": "User with email: mario@gmail.com already exists",
    "instance": "/api/v1/users/"
}"""
                )]
            )]
        )
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER') or hasRole('ROLE_CUSTOMER')")
    @PostMapping("/api/v1/users/")
    @ResponseStatus(HttpStatus.CREATED)
    fun createUser(
        @Valid @RequestBody userDTO: UserDTO,
        authentication: Authentication
    ): UserDTO {
        return userService.createUser(userDTO)
    }

    @Operation(
        summary = "Update a user",
        description = "Updates the user specified by the id with the values provided in the request body and returns it if successful."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(
            responseCode = "400",
            description = "Bad Request",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Bad Request",
    "status": 400,
    "detail": "Failed to convert 'date of birth' with value: 'c'",
    "instance": "/api/v1/users/"
}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "404",
            description = "User with specified id not found",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Not Found",
    "status": 404,
    "detail": "User with ID 15 not found",
    "instance": "/api/v1/users/15/"
}"""
                )]
            )]
        )
    ])
    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @PutMapping("/api/v1/users/{userId}")
    fun updateUser(
        @PathVariable("userId") userId: Long,
        @RequestBody userDTO: UserDTO,
        authentication: Authentication
    ): UserDTO {
        return userService.updateUser(userId, userDTO)
    }

    @Operation(
        summary = "Delete a user",
        description = "Deletes the user specified by the id."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(
            responseCode = "404",
            description = "User with specified id not found",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Not Found",
    "status": 404,
    "detail": "User with ID 15 not found",
    "instance": "/api/v1/users/15/"
}"""
                )]
            )]
        )
    ])
    @PreAuthorize("hasRole('ROLE_CUSTOMER')")
    @DeleteMapping("/api/v1/users/{userId}")
    fun deleteUser(
        @PathVariable("userId") userId: Long,
        authentication: Authentication
    ) {
        userService.deleteUser(userId)
    }

    @Operation(
        summary = "Check if user is eligible for a reservation",
        description = "Checks if the user specified by the id is eligible for a reservation."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "OK"),
        ApiResponse(
            responseCode = "400",
            description = "User's driver license expired",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Bad Request",
    "status": 400,
    "detail": "User 15's driver license expired",
    "instance": "/api/v1/users/15/eligibility"
}"""
                )]
            )]
        ),
        ApiResponse(
            responseCode = "404",
            description = "User with specified id not found",
            content = [Content(
                mediaType = "application/json",
                examples = [ExampleObject(
                    value = """{
    "type": "about:blank",
    "title": "Not Found",
    "status": 404,
    "detail": "User with ID 15 not found",
    "instance": "/api/v1/users/15/eligibility"
}"""
                )]
            )]
        )
    ])
    @PreAuthorize("hasRole('ROLE_MANAGER') or hasRole('ROLE_FLEET_MANAGER') or hasRole('ROLE_CUSTOMER')")
    @GetMapping("/api/v1/users/{username}/eligibility")
    fun verifyEligibility(
        @PathVariable("username") username: String,
        authentication: Authentication
    ): Boolean {
        return userService.verifyEligibility(username)
    }
}