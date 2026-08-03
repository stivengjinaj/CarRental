package org.example.reservationservice.integration.services

import org.example.reservationservice.dtos.UserDTO
import org.example.reservationservice.exceptions.UserNotEligible
import org.example.reservationservice.exceptions.UserNotFound
import org.slf4j.LoggerFactory
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.stereotype.Service
import org.springframework.web.client.RestClientException
import org.springframework.web.client.RestTemplate

@Service
class UserIntegrationService(
    private val restTemplate: RestTemplate,
) {
    private val logger = LoggerFactory.getLogger(UserIntegrationService::class.java)

    fun getUser(username: String, token: String): UserDTO {
        val url = "http://localhost:8080/api/v1/users/$username"
        logger.debug("Fetching user details for username: {}", username)

        val headers = HttpHeaders()
        headers.setBearerAuth(token)
        val entity = HttpEntity<String>(headers)

        try {
            val response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                UserDTO::class.java
            )
            return response.body ?: throw UserNotFound()
        } catch (e: RestClientException) {
            logger.error("Failed to fetch user details for username: {}", username, e)
            throw UserNotFound()
        }
    }


    fun verifyEligibility(username: String, token: String): Boolean {
        val url = "http://localhost:8080/api/v1/users/$username/eligibility"
        logger.debug("Verifying eligibility for userId: {}", username)

        val headers = HttpHeaders()
        headers.setBearerAuth(token)
        val entity = HttpEntity<String>(headers)

        return try {
            val response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                Boolean::class.java
            )
            response.body ?: throw UserNotEligible(username)
        } catch (e: RestClientException) {
            logger.error("Failed to verify eligibility for userId: {}", username, e)
            throw UserNotEligible(username)
        }
    }
}