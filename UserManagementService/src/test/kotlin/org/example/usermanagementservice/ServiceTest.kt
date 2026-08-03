package org.example.usermanagementservice

import org.example.usermanagementservice.dtos.UserDTO
import org.example.usermanagementservice.enums.ROLE
import org.example.usermanagementservice.exceptions.UserAlreadyExistsException
import org.example.usermanagementservice.exceptions.UserNotEligible
import org.example.usermanagementservice.exceptions.UserNotFoundException
import org.example.usermanagementservice.services.UserService
import org.example.usermanagementservice.services.UserServiceImpl
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.annotation.Rollback
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import kotlin.test.assertNotNull

class ServiceTest: IntegrationTest() {
    @Autowired
    private lateinit var userServiceImpl: UserServiceImpl
    val user1 = UserDTO(
        id = 0L,
        firstName = "Lorenzo",
        lastName = "Bianchi",
        email = "lorenzo.bianchi@example.com",
        phoneNumber = "+39 345 678 9012",
        address = "Via Roma 123, 00100 Roma, Italia",
        role = ROLE.CUSTOMER,
        preferences = setOf("automatica", "elettrica", "SUV"),
        reliabilityScore = 85,
        rentalHistory = listOf(),
        driverLicenseExpiryDate = LocalDate.of(2028, 6, 15),
        dateOfBirth = LocalDate.of(1990, 3, 25)
    )
    val user2 = UserDTO(
        id = 0L,
        firstName = "Bob",
        lastName = "Smith",
        email = "lorenzo.bianchi@example.com",
        phoneNumber = "+39 345 678 9012",
        address = "Via Roma 123, 00100 Roma, Italia",
        role = ROLE.CUSTOMER,
        preferences = setOf("automatica", "elettrica", "SUV"),
        reliabilityScore = 85,
        rentalHistory = listOf(),
        driverLicenseExpiryDate = LocalDate.of(2028, 6, 15),
        dateOfBirth = LocalDate.of(1990, 3, 25)
    )

    @Nested
    @DisplayName("getAllUsers test")
    open inner class GetAllUsers {
        @Test
        @Transactional
        @Rollback
        open fun getAllUsersOK() {
            val users = userServiceImpl.getAllUsers(0,10,"id,asc")
            assert(users.size == 3)
            assert(users[0].firstName == "John")
        }
        @Test
        @Transactional
        @Rollback
        open fun getAllUsersPaginated() {
            val users = userServiceImpl.getAllUsers(0,2,"id,asc")
            assert(users.size == 2)
        }
        @Test
        @Transactional
        @Rollback
        open fun getAllUsersOrdered() {
            val users = userServiceImpl.getAllUsers(0,10,"id,desc")
            assert(users[0].id == 3L)
            assert(users[1].id == 2L)
            assert(users[2].id == 1L)
        }
    }
    @Nested
    @DisplayName("createUser test")
    open inner class CreateUser {
        @Test
        @Transactional
        @Rollback
        open fun createUserOK() {
            val createdUser = userServiceImpl.createUser(user1)
            assertNotNull(createdUser)
        }
        //email unique?
        @Test
        @Transactional
        @Rollback
        open fun duplicatedEmail() {
            val createdUser = userServiceImpl.createUser(user1)
            assertNotNull(createdUser)
            assertThrows<UserAlreadyExistsException> {
                userServiceImpl.createUser(user2)
            }
        }
        @Test
        @Transactional
        @Rollback
        open fun incorrectDates() {
            val user = UserDTO(
                id = 0L,
                firstName = "Lorenzo",
                lastName = "Bianchi",
                email = "lorenzo.bianchi@example.com",
                phoneNumber = "+39 345 678 9012",
                address = "Via Roma 123, 00100 Roma, Italia",
                role = ROLE.CUSTOMER,
                preferences = setOf("automatica", "elettrica", "SUV"),
                reliabilityScore = 85,
                rentalHistory = listOf(),
                driverLicenseExpiryDate = LocalDate.of(2020, 6, 15),
                dateOfBirth = LocalDate.of(2030, 3, 25)
            )
            userServiceImpl.createUser(user)


        }
    }
    @Nested
    @DisplayName("updateUser test")
    open inner class UpdateUser {
        @Test
        @Transactional
        @Rollback
        open fun updateUserOK() {
            val updateUser = userServiceImpl.updateUser(1L, user1)
            assert(updateUser.firstName == user1.firstName)
            assert(updateUser.lastName == user1.lastName)
        }

        @Test
        @Transactional
        @Rollback
        open fun userNotFound() {
            assertThrows<UserNotFoundException> {
                userServiceImpl.updateUser(1000L, user1)
            }
        }
    }
    @Nested
    @DisplayName("deleteUser test")
    open inner class DeleteUser {
        @Test
        @Transactional
        @Rollback
        open fun deleteUserOK() {
            assertNotNull(userServiceImpl.getUserById(1L))
            userServiceImpl.deleteUser(1L)
            assertThrows<UserNotFoundException> { (userServiceImpl.getUserById(1L)) }
        }

        //manca il controllo che user esista
        @Test
        @Transactional
        @Rollback
        open fun userNotFound() {
            assertThrows<UserNotFoundException> {
                userServiceImpl.deleteUser(1000L)
            }
        }
    }
    @Nested
    @DisplayName("getUserById test")
    open inner class GetUserById {
        @Test
        @Transactional
        @Rollback
        open fun getUserByIdOK() {
            val user = userServiceImpl.getUserById(1L)
            assertNotNull(user)
            assert(user.id == 1L)
        }
        @Test
        @Transactional
        @Rollback
        open fun userNotFound() {
            assertThrows<UserNotFoundException> {
                userServiceImpl.getUserById(1000L)
            }
        }
    }
    @Nested
    @DisplayName("verifyEligibility test")
    open inner class VerifyEligibility {
        @Test
        @Transactional
        @Rollback
        open fun verifyEligibilityOK() {
            val logger = LoggerFactory.getLogger(UserService::class.java)
            val user = UserDTO(
                id = 0L,
                firstName = "Lorenzo",
                lastName = "Bianchi",
                email = "lorenzo.bianchi@example.com",
                phoneNumber = "+39 345 678 9012",
                address = "Via Roma 123, 00100 Roma, Italia",
                role = ROLE.CUSTOMER,
                preferences = setOf("automatica", "elettrica", "SUV"),
                reliabilityScore = 110,
                rentalHistory = listOf(),
                driverLicenseExpiryDate = LocalDate.of(2028, 6, 15),
                dateOfBirth = LocalDate.of(1980, 3, 25)
            )
            val savedUser = userServiceImpl.createUser(user)
            logger.info("Birthday: ${savedUser.dateOfBirth} Expiry: ${savedUser.driverLicenseExpiryDate}")
            assert(userServiceImpl.verifyEligibility(savedUser.id!!))
        }
        @Test
        @Transactional
        @Rollback
        open fun userNotFound() {
            assertThrows<UserNotFoundException> {
                userServiceImpl.verifyEligibility(1000L)
            }
        }
        @Test
        @Transactional
        @Rollback
        open fun userNotOldEnough() {
            val user = UserDTO(
                id = 0L,
                firstName = "Lorenzo",
                lastName = "Bianchi",
                email = "lorenzo.bianchi@example.com",
                phoneNumber = "+39 345 678 9012",
                address = "Via Roma 123, 00100 Roma, Italia",
                role = ROLE.CUSTOMER,
                preferences = setOf("automatica", "elettrica", "SUV"),
                reliabilityScore = 110,
                rentalHistory = listOf(),
                driverLicenseExpiryDate = LocalDate.of(2028, 6, 15),
                dateOfBirth = LocalDate.of(2015, 3, 25)
            )
            val savedUser = userServiceImpl.createUser(user)
            assertThrows<UserNotEligible> {
                userServiceImpl.verifyEligibility(savedUser.id!!)
            }
        }
        @Test
        @Transactional
        @Rollback
        open fun licenseExpired() {
            val user = UserDTO(
                id = 0L,
                firstName = "Lorenzo",
                lastName = "Bianchi",
                email = "lorenzo.bianchi@example.com",
                phoneNumber = "+39 345 678 9012",
                address = "Via Roma 123, 00100 Roma, Italia",
                role = ROLE.CUSTOMER,
                preferences = setOf("automatica", "elettrica", "SUV"),
                reliabilityScore = 110,
                rentalHistory = listOf(),
                driverLicenseExpiryDate = LocalDate.of(2020, 6, 15),
                dateOfBirth = LocalDate.of(1990, 3, 25)
            )
            val savedUser = userServiceImpl.createUser(user)
            assertThrows<UserNotEligible> {
                userServiceImpl.verifyEligibility(savedUser.id!!)
            }
        }
        @Test
        @Transactional
        @Rollback
        open fun lowReliabilityScore() {
            val user = UserDTO(
                id = 0L,
                firstName = "Lorenzo",
                lastName = "Bianchi",
                email = "lorenzo.bianchi@example.com",
                phoneNumber = "+39 345 678 9012",
                address = "Via Roma 123, 00100 Roma, Italia",
                role = ROLE.CUSTOMER,
                preferences = setOf("automatica", "elettrica", "SUV"),
                reliabilityScore = 10,
                rentalHistory = listOf(),
                driverLicenseExpiryDate = LocalDate.of(2028, 6, 15),
                dateOfBirth = LocalDate.of(1990, 3, 25)
            )
            val savedUser = userServiceImpl.createUser(user)
            assertThrows<UserNotEligible> {
                userServiceImpl.verifyEligibility(savedUser.id!!)
            }
        }
    }
}