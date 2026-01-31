package com.hexagonal.data.adapter

import com.hexagonal.data.entity.UserEntity
import com.hexagonal.data.repository.UserRepository
import com.hexagonal.domain.model.User
import com.hexagonal.domain.port.output.UserOutputPort
import io.quarkus.hibernate.reactive.panache.Panache
import io.smallrye.mutiny.coroutines.awaitSuspending
import jakarta.enterprise.context.ApplicationScoped
import org.slf4j.LoggerFactory
import java.util.UUID

@ApplicationScoped
class UserDataAdapter(
    private val userRepository: UserRepository
) : UserOutputPort {

    private val log = LoggerFactory.getLogger(UserDataAdapter::class.java)

    override suspend fun save(user: User): User {
        log.info("Saving user to database (reactive) - id: {}, email: {}", user.id, user.email)

        val entity = UserEntity.create(
            id = user.id,
            name = user.name,
            email = user.email
        )

        Panache.withTransaction {
            userRepository.persist(entity)
        }.awaitSuspending()

        log.info("User saved successfully (reactive) - id: {}", entity.id)

        return User(
            id = entity.id,
            name = entity.name,
            email = entity.email
        )
    }

    override suspend fun findById(id: UUID): User? {
        log.info("Querying database for user (reactive) - id: {}", id)

        val entity = Panache.withSession {
            userRepository.findById(id)
        }.awaitSuspending()

        return entity?.let {
            log.trace("User found in database - id: {}", it.id)
            User(
                id = it.id,
                name = it.name,
                email = it.email
            )
        }.also {
            if (it == null) {
                log.info("User not found in database - id: {}", id)
            }
        }
    }

    override suspend fun findAll(): List<User> {
        log.info("Querying database for all users (reactive)")

        val entities = Panache.withSession {
            userRepository.listAll()
        }.awaitSuspending()

        log.info("Found {} users in database", entities.size)

        return entities.map { entity ->
            User(
                id = entity.id,
                name = entity.name,
                email = entity.email
            )
        }
    }

    override suspend fun delete(id: UUID): Boolean {
        log.info("Deleting user from database (reactive) - id: {}", id)

        val deleted = Panache.withTransaction {
            userRepository.deleteById(id)
        }.awaitSuspending()

        log.info("User delete operation completed - id: {}, deleted: {}", id, deleted)

        return deleted
    }

    override suspend fun existsById(id: UUID): Boolean {
        log.trace("Checking if user exists (reactive) - id: {}", id)

        val entity = Panache.withSession {
            userRepository.findById(id)
        }.awaitSuspending()

        val exists = entity != null
        log.trace("User exists check result - id: {}, exists: {}", id, exists)

        return exists
    }
}