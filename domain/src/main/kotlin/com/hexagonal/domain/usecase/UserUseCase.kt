package com.hexagonal.domain.usecase

import com.hexagonal.domain.model.User
import com.hexagonal.domain.port.input.UserInputPort
import com.hexagonal.domain.port.output.UserOutputPort
import org.slf4j.LoggerFactory
import java.util.UUID

class UserUseCase(
    private val userOutputPort: UserOutputPort
) : UserInputPort {

    private val log = LoggerFactory.getLogger(UserUseCase::class.java)

    override suspend fun createUser(name: String, email: String): User {
        log.debug("Creating new user - name: {}, email: {}", name, email)

        val user = User(name = name, email = email)
        log.trace("Generated user id: {}", user.id)

        val savedUser = userOutputPort.save(user)
        log.debug("User persisted successfully - id: {}", savedUser.id)

        return savedUser
    }

    override suspend fun getUser(id: UUID): User? {
        log.debug("Looking up user by id: {}", id)

        val user = userOutputPort.findById(id)

        if (user != null) {
            log.debug("User found - id: {}, name: {}", user.id, user.name)
        } else {
            log.debug("User not found - id: {}", id)
        }

        return user
    }

    override suspend fun getAllUsers(): List<User> {
        log.debug("Fetching all users from repository")

        val users = userOutputPort.findAll()
        log.debug("Retrieved {} users from repository", users.size)

        return users
    }

    override suspend fun deleteUser(id: UUID): Boolean {
        log.debug("Attempting to delete user - id: {}", id)

        val exists = userOutputPort.existsById(id)

        return if (exists) {
            userOutputPort.delete(id)
            log.debug("User deleted successfully - id: {}", id)
            true
        } else {
            log.debug("User does not exist, cannot delete - id: {}", id)
            false
        }
    }
}