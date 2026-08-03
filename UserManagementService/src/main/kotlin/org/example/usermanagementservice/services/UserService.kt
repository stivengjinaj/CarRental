package org.example.usermanagementservice.services

import org.example.usermanagementservice.dtos.UserDTO

interface UserService {
    fun getAllUsers(page: Int, limit: Int, sort: String): List<UserDTO>
    fun createUser(userDTO: UserDTO): UserDTO
    fun updateUser(userId: Long, userDTO: UserDTO): UserDTO
    fun deleteUser(userId: Long)
    fun verifyEligibility(username: String): Boolean
    fun getUserById(userId: Long): UserDTO
    fun getUserByUsername(username: String): UserDTO
}