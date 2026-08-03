package org.example.usermanagementservice

import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import org.example.usermanagementservice.dtos.UserDTO
import org.example.usermanagementservice.enums.ROLE
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.*
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Transactional
@SpringBootTest
@AutoConfigureMockMvc
class MockUserIntegrationTest: IntegrationTest() {
    @Autowired
    private lateinit var mockMvc: MockMvc

    @Test
    fun getUserById() {
        val userId = 1L
        mockMvc.get("/api/v1/users/$userId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
                content { jsonPath("$.email") { value("john.doe@example.com") } }
                content {jsonPath("$.id") {
                    value(1)
                }
                }
            }
        }

    @Test
    fun getUserByIdNotFound() {
        val userId = 999L
        mockMvc.get("/api/v1/users/$userId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun createUser() {
        val user1 = UserDTO(
            id = 4L,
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
        val mapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val json = mapper.writeValueAsString(user1)
        mockMvc.post("/api/v1/users/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isCreated() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content { jsonPath("$.email") { value(user1.email) } }

            }
        }
    @Test
    fun createUserDuplicatedEmail() {
        val user1 = UserDTO(
            id = 0L,
            firstName = "Lorenzo",
            lastName = "Bianchi",
            email = "john.doe@example.com",
            phoneNumber = "+39 345 678 9012",
            address = "Via Roma 123, 00100 Roma, Italia",
            role = ROLE.CUSTOMER,
            preferences = setOf("automatica", "elettrica", "SUV"),
            reliabilityScore = 85,
            rentalHistory = listOf(),
            driverLicenseExpiryDate = LocalDate.of(2028, 6, 15),
            dateOfBirth = LocalDate.of(1990, 3, 25)
        )
        val mapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val json = mapper.writeValueAsString(user1)
        mockMvc.post("/api/v1/users/") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isConflict() }
        }
    }

    @Test
    fun updateUser() {
        val userId = 1L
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
        val mapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val json = mapper.writeValueAsString(user1)
        mockMvc.put("/api/v1/users/$userId") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content {
                content { contentType(MediaType.APPLICATION_JSON) }
                content { jsonPath("$.email") { value(user1.email) } }
            }
        }
    }
    @Test
    fun updateUserNotFound() {
        val userId = 999L
        val userDTO = UserDTO(
            id = 0L,
            firstName = "Test",
            lastName = "NonExistent",
            email = "not.found@example.com",
            phoneNumber = "+39 000 000 0000",
            address = "Nowhere 0",
            role = ROLE.CUSTOMER,
            preferences = setOf("manuale"),
            reliabilityScore = 50,
            rentalHistory = listOf(),
            driverLicenseExpiryDate = LocalDate.of(2026, 1, 1),
            dateOfBirth = LocalDate.of(1990, 1, 1)
        )
        val mapper = jacksonObjectMapper()
            .registerModule(JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)

        val json = mapper.writeValueAsString(userDTO)
        mockMvc.put("/api/v1/users/$userId") {
            accept = MediaType.APPLICATION_JSON
            contentType = MediaType.APPLICATION_JSON
            content = json
        }.andExpect {
            status { isNotFound() }
        }
    }


    @Test
    fun getAllUsers() {
        mockMvc.get("/api/v1/users/") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
            content {
                jsonPath("$.length()") {
                    value(3)
                }
            }
        }
    }

    @Test
    fun deleteUser() {
        val userId = 1L
        mockMvc.delete("/api/v1/users/$userId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
        }
    }
    @Test
    fun deleteUserNotFound() {
        val userId = 999L
        mockMvc.delete("/api/v1/users/$userId") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isNotFound() }
        }
    }

    @Test
    fun verifyEligibility() {
        val userId = 3L
        mockMvc.get("/api/v1/users/$userId/eligibility") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isOk() }
            content { contentType(MediaType.APPLICATION_JSON) }
        }
    }
    @Test
    fun verifyEligibilityNotOk() {
        val userId = 1L
        mockMvc.get("/api/v1/users/$userId/eligibility") {
            accept = MediaType.APPLICATION_JSON
        }.andExpect {
            status { isBadRequest() }
        }
    }

}