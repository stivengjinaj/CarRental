package org.example.usermanagementservice.services

import org.example.usermanagementservice.dtos.UserDTO
import org.example.usermanagementservice.entities.User
import org.example.usermanagementservice.exceptions.UserAlreadyExistsException
import org.example.usermanagementservice.exceptions.UserNotEligible
import org.example.usermanagementservice.exceptions.UserNotFoundException
import org.example.usermanagementservice.repositories.UserRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class UserServiceImpl(private val userRepository: UserRepository) : UserService {

    override fun getAllUsers(page: Int, limit: Int, sort: String): List<UserDTO> {
        val validProperties = listOf("id", "firstName", "lastName", "email", "phoneNumber", "address", "role", "reliabilityScore")

        val parts = sort.split(",")
        val sortBy = parts.getOrNull(0)?.takeIf { it in validProperties } ?: "id"
        val direction = parts.getOrNull(1)?.lowercase()?.takeIf { it == "asc" || it == "desc" } ?: "desc"

        val sortOrder = if (direction == "asc") Sort.by(sortBy).ascending()
        else Sort.by(sortBy).descending()

        val pageable = PageRequest.of(page, limit, sortOrder)
        val users = userRepository.findAll(pageable).content

        return users.map { user ->
            user.toDto()
        }
    }


    override fun createUser(userDTO: UserDTO): UserDTO {
        val existingUser = userRepository.findUserByEmail(userDTO.email)

        if(existingUser != null) throw UserAlreadyExistsException(userDTO.firstName + " " + userDTO.lastName+" user already exists")

        val user = User(
            firstName = userDTO.firstName,
            lastName = userDTO.lastName,
            username = userDTO.username,
            email = userDTO.email,
            phoneNumber = userDTO.phoneNumber,
            address = userDTO.address,
            role = userDTO.role,
            preferences = userDTO.preferences.toMutableSet(),
            reliabilityScore = userDTO.reliabilityScore,
            dateOfBirth = userDTO.dateOfBirth,
            driverLicenseExpiryDate = userDTO.driverLicenseExpiryDate
        )
        val savedUser = userRepository.save(user)
        return savedUser.toDto()
    }

    override fun updateUser(
        userId: Long,
        userDTO: UserDTO
    ): UserDTO {
        val existingUser = userRepository.findById(userId).orElseThrow {
            UserNotFoundException("User $userId not found")
        }

        existingUser.apply {
            firstName = userDTO.firstName
            lastName = userDTO.lastName
            username = userDTO.username
            email = userDTO.email
            phoneNumber = userDTO.phoneNumber
            address = userDTO.address
            role = userDTO.role
            preferences = userDTO.preferences.toMutableSet()
            reliabilityScore = userDTO.reliabilityScore
        }

        return userRepository.save(existingUser).toDto()
    }

    override fun deleteUser(userId: Long) {
        userRepository.findById(userId).orElseThrow {
            UserNotFoundException("User $userId not found")
        }
        return userRepository.deleteById(userId)
    }

    override fun verifyEligibility(username: String): Boolean {
        val user = userRepository.findUserByUsername(username) ?: throw UserNotFoundException("User with username $username not found")

        if((LocalDate.now().year - user.dateOfBirth.year) < 21){
            throw UserNotEligible("You are not old enough")
        }else if (user.driverLicenseExpiryDate.year < LocalDate.now().year){
            throw UserNotEligible("Your driver license expired")
        }else if(user.reliabilityScore < 100){
            throw UserNotEligible("You don't have enough reliability score")
        }

        return true
    }

    override fun getUserById(userId: Long): UserDTO {
        return userRepository.findById(userId).orElseThrow {
            UserNotFoundException("User $userId not found")
        }.toDto()
    }

    override fun getUserByUsername(username: String): UserDTO {
        return userRepository.findUserByUsername(username)?.toDto() ?: throw UserNotFoundException("User with username $username not found")
    }
}