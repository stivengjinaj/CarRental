package org.example.usermanagementservice.repositories

import org.example.usermanagementservice.entities.User
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.stereotype.Repository

@Repository
interface UserRepository: JpaRepository<User, Long>, JpaSpecificationExecutor<User>{
    fun findUserByEmail(email: String): User?
    fun findUserByUsername(username: String): User?
}