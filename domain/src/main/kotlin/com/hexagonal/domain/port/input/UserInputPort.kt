package com.hexagonal.domain.port.input

import com.hexagonal.domain.model.User
import java.util.UUID

interface UserInputPort {
    suspend fun createUser(name: String, email: String): User
    suspend fun getUser(id: UUID): User?
    suspend fun getAllUsers(): List<User>
    suspend fun deleteUser(id: UUID): Boolean
}