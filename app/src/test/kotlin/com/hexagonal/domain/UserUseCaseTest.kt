package com.hexagonal.domain

import com.hexagonal.domain.model.User
import com.hexagonal.domain.port.output.UserOutputPort
import com.hexagonal.domain.usecase.UserUseCase
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

@DisplayName("UserUseCase Unit Tests")
class UserUseCaseTest {

    private lateinit var userOutputPort: FakeUserOutputPort
    private lateinit var userUseCase: UserUseCase

    @BeforeEach
    fun setUp() {
        userOutputPort = FakeUserOutputPort()
        userUseCase = UserUseCase(userOutputPort)
    }

    @Nested
    @DisplayName("createUser")
    inner class CreateUserTests {

        @Test
        fun `should create user with generated id`() = runBlocking {
            val user = userUseCase.createUser("John Doe", "john@example.com")

            assertNotNull(user.id)
            assertEquals("John Doe", user.name)
            assertEquals("john@example.com", user.email)
        }

        @Test
        fun `should persist user via output port`() = runBlocking {
            val user = userUseCase.createUser("Jane Doe", "jane@example.com")

            val savedUser = userOutputPort.findById(user.id)
            assertNotNull(savedUser)
            assertEquals(user.id, savedUser?.id)
        }

        @Test
        fun `should create users with unique ids`() = runBlocking {
            val user1 = userUseCase.createUser("User 1", "user1@example.com")
            val user2 = userUseCase.createUser("User 2", "user2@example.com")

            assertNotEquals(user1.id, user2.id)
        }
    }

    @Nested
    @DisplayName("getUser")
    inner class GetUserTests {

        @Test
        fun `should return user when exists`() = runBlocking {
            val createdUser = userUseCase.createUser("Test User", "test@example.com")

            val foundUser = userUseCase.getUser(createdUser.id)

            assertNotNull(foundUser)
            assertEquals(createdUser.id, foundUser?.id)
            assertEquals(createdUser.name, foundUser?.name)
        }

        @Test
        fun `should return null when user does not exist`() = runBlocking {
            val nonExistentId = UUID.randomUUID()

            val foundUser = userUseCase.getUser(nonExistentId)

            assertNull(foundUser)
        }
    }

    @Nested
    @DisplayName("getAllUsers")
    inner class GetAllUsersTests {

        @Test
        fun `should return empty list when no users`() = runBlocking {
            val users = userUseCase.getAllUsers()

            assertTrue(users.isEmpty())
        }

        @Test
        fun `should return all created users`() = runBlocking {
            userUseCase.createUser("User 1", "user1@example.com")
            userUseCase.createUser("User 2", "user2@example.com")
            userUseCase.createUser("User 3", "user3@example.com")

            val users = userUseCase.getAllUsers()

            assertEquals(3, users.size)
        }
    }

    @Nested
    @DisplayName("deleteUser")
    inner class DeleteUserTests {

        @Test
        fun `should return true when user deleted successfully`() = runBlocking {
            val user = userUseCase.createUser("To Delete", "delete@example.com")

            val result = userUseCase.deleteUser(user.id)

            assertTrue(result)
        }

        @Test
        fun `should remove user from storage after delete`() = runBlocking {
            val user = userUseCase.createUser("To Delete", "delete@example.com")

            userUseCase.deleteUser(user.id)

            val foundUser = userUseCase.getUser(user.id)
            assertNull(foundUser)
        }

        @Test
        fun `should return false when user does not exist`() = runBlocking {
            val nonExistentId = UUID.randomUUID()

            val result = userUseCase.deleteUser(nonExistentId)

            assertFalse(result)
        }
    }

    /**
     * Fake implementation of UserOutputPort for testing
     */
    private class FakeUserOutputPort : UserOutputPort {
        private val users = ConcurrentHashMap<UUID, User>()

        override suspend fun save(user: User): User {
            users[user.id] = user
            return user
        }

        override suspend fun findById(id: UUID): User? {
            return users[id]
        }

        override suspend fun findAll(): List<User> {
            return users.values.toList()
        }

        override suspend fun delete(id: UUID): Boolean {
            return users.remove(id) != null
        }

        override suspend fun existsById(id: UUID): Boolean {
            return users.containsKey(id)
        }
    }
}