package org.example.usermanagementservice.entities

import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table
import org.example.usermanagementservice.dtos.UserDTO
import org.example.usermanagementservice.enums.ROLE
import org.springframework.validation.annotation.Validated
import java.time.LocalDate

@Entity
@Validated
@Table(name = "users")
class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null

    @Column(nullable = false)
    var firstName: String = ""

    @Column(nullable = false)
    var lastName: String = ""

    @Column(nullable = false)
    var username: String = ""

    @Column(nullable = false, unique = true)
    var email: String = ""

    @Column(nullable = false)
    var phoneNumber: String = ""

    @Column(nullable = false)
    var address: String = ""

    @Column(nullable = false)
    var dateOfBirth: LocalDate = LocalDate.now()

    @Column(nullable = false)
    var driverLicenseExpiryDate: LocalDate = LocalDate.now()

    @Column(nullable = false)
    var role: ROLE = ROLE.CUSTOMER

    @ElementCollection
    @CollectionTable(name = "customer_preferences", joinColumns = [JoinColumn(name = "customer_id")])
    @Column(name = "preference")
    var preferences: MutableSet<String> = mutableSetOf()

    @Column(nullable = false)
    var reliabilityScore: Int = 0


    constructor()

    constructor(
        firstName: String,
        lastName: String,
        username: String,
        email: String,
        phoneNumber: String,
        address: String,
        role: ROLE,
        preferences: MutableSet<String> = mutableSetOf(),
        reliabilityScore: Int = 0,
        driverLicenseExpiryDate: LocalDate = LocalDate.now(),
        dateOfBirth: LocalDate = LocalDate.now()
    ) {
        this.firstName = firstName
        this.lastName = lastName
        this.username = username
        this.email = email
        this.phoneNumber = phoneNumber
        this.address = address
        this.role = role
        this.preferences = preferences
        this.reliabilityScore = reliabilityScore
        this.driverLicenseExpiryDate = driverLicenseExpiryDate
        this.dateOfBirth = dateOfBirth
    }

    fun toDto(): UserDTO {
        return UserDTO(
            id = id,
            firstName = firstName,
            lastName = lastName,
            username = username,
            email = email,
            phoneNumber = phoneNumber,
            address = address,
            dateOfBirth = dateOfBirth,
            driverLicenseExpiryDate = driverLicenseExpiryDate,
            role = role,
            preferences = preferences.toSet(),
            reliabilityScore = reliabilityScore,
        )
    }
}
