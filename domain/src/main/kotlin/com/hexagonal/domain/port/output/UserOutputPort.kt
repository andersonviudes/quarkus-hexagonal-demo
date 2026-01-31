package com.hexagonal.domain.port.output

import com.hexagonal.domain.model.User
import java.util.UUID

interface UserOutputPort {
    suspend fun save(user: User): User
    suspend fun findById(id: UUID): User?
    suspend fun findAll(): List<User>
    suspend fun delete(id: UUID): Boolean
    suspend fun existsById(id: UUID): Boolean
}