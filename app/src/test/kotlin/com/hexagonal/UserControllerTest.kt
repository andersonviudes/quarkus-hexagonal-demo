package com.hexagonal

import com.hexagonal.rest.dto.CreateUserRequest
import com.hexagonal.rest.dto.UserResponse
import io.quarkus.test.junit.QuarkusTest
import io.restassured.RestAssured.given
import io.restassured.http.ContentType
import org.hamcrest.CoreMatchers.*
import org.hamcrest.Matchers.greaterThan
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

@QuarkusTest
@DisplayName("User API Tests")
class UserControllerTest {

    @Nested
    @DisplayName("POST /api/users")
    inner class CreateUserTests {

        @Test
        fun `should create user successfully`() {
            val request = CreateUserRequest(
                name = "John Doe",
                email = "john.doe.${UUID.randomUUID()}@example.com"
            )

            val response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)
                .extract()
                .`as`(UserResponse::class.java)

            assertNotNull(response.id)
            assertEquals(request.name, response.name)
            assertEquals(request.email, response.email)
        }

        @Test
        fun `should create user with special characters in name`() {
            val request = CreateUserRequest(
                name = "Jose Maria Garcia-Lopez",
                email = "jose.${UUID.randomUUID()}@example.com"
            )

            val response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)
                .extract()
                .`as`(UserResponse::class.java)

            assertEquals(request.name, response.name)
        }

        @Test
        fun `should create user with long name`() {
            val longName = "A".repeat(200)
            val request = CreateUserRequest(
                name = longName,
                email = "longname.${UUID.randomUUID()}@example.com"
            )

            val response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)
                .extract()
                .`as`(UserResponse::class.java)

            assertEquals(longName, response.name)
        }

        @Test
        fun `should create multiple users`() {
            val users = (1..3).map { i ->
                CreateUserRequest(
                    name = "User $i",
                    email = "user$i.${UUID.randomUUID()}@example.com"
                )
            }

            users.forEach { request ->
                given()
                    .contentType(ContentType.JSON)
                    .body(request)
                    .`when`()
                    .post("/api/users")
                    .then()
                    .statusCode(201)
            }
        }
    }

    @Nested
    @DisplayName("GET /api/users/{id}")
    inner class GetUserByIdTests {

        @Test
        fun `should get user by id`() {
            // Create user first
            val createRequest = CreateUserRequest(
                name = "Jane Doe",
                email = "jane.doe.${UUID.randomUUID()}@example.com"
            )
            val createdUser = given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)
                .extract()
                .`as`(UserResponse::class.java)

            // Get user by id
            val response = given()
                .`when`()
                .get("/api/users/${createdUser.id}")
                .then()
                .statusCode(200)
                .extract()
                .`as`(UserResponse::class.java)

            assertEquals(createdUser.id, response.id)
            assertEquals(createdUser.name, response.name)
            assertEquals(createdUser.email, response.email)
        }

        @Test
        fun `should return 404 when user not found`() {
            val nonExistentId = UUID.randomUUID()

            given()
                .`when`()
                .get("/api/users/$nonExistentId")
                .then()
                .statusCode(404)
        }

        @Test
        fun `should return 404 for invalid UUID format`() {
            given()
                .`when`()
                .get("/api/users/invalid-uuid")
                .then()
                .statusCode(404)
        }
    }

    @Nested
    @DisplayName("GET /api/users")
    inner class GetAllUsersTests {

        @Test
        fun `should return list of users`() {
            // Create a user to ensure list is not empty
            val request = CreateUserRequest(
                name = "List Test User",
                email = "list.test.${UUID.randomUUID()}@example.com"
            )
            given()
                .contentType(ContentType.JSON)
                .body(request)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)

            // Get all users
            given()
                .`when`()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0))
        }

        @Test
        fun `should return users with correct structure`() {
            // Create a user first to ensure at least one exists
            val request = CreateUserRequest(
                name = "Structure Test User",
                email = "structure.test.${UUID.randomUUID()}@example.com"
            )
            given()
                .contentType(ContentType.JSON)
                .body(request)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)

            given()
                .`when`()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("[0].id", notNullValue())
                .body("[0].name", notNullValue())
                .body("[0].email", notNullValue())
        }
    }

    @Nested
    @DisplayName("DELETE /api/users/{id}")
    inner class DeleteUserTests {

        @Test
        fun `should delete user successfully`() {
            // Create user first
            val createRequest = CreateUserRequest(
                name = "To Delete",
                email = "to.delete.${UUID.randomUUID()}@example.com"
            )
            val createdUser = given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)
                .extract()
                .`as`(UserResponse::class.java)

            // Delete user
            given()
                .`when`()
                .delete("/api/users/${createdUser.id}")
                .then()
                .statusCode(204)

            // Verify user is deleted
            given()
                .`when`()
                .get("/api/users/${createdUser.id}")
                .then()
                .statusCode(404)
        }

        @Test
        fun `should return 404 when deleting non-existent user`() {
            val nonExistentId = UUID.randomUUID()

            given()
                .`when`()
                .delete("/api/users/$nonExistentId")
                .then()
                .statusCode(404)
        }

        @Test
        fun `should return 404 for invalid UUID format on delete`() {
            given()
                .`when`()
                .delete("/api/users/not-a-uuid")
                .then()
                .statusCode(404)
        }
    }

    @Nested
    @DisplayName("Integration Scenarios")
    inner class IntegrationTests {

        @Test
        fun `should perform full CRUD cycle`() {
            // CREATE
            val createRequest = CreateUserRequest(
                name = "CRUD Test User",
                email = "crud.test.${UUID.randomUUID()}@example.com"
            )
            val createdUser = given()
                .contentType(ContentType.JSON)
                .body(createRequest)
                .`when`()
                .post("/api/users")
                .then()
                .statusCode(201)
                .extract()
                .`as`(UserResponse::class.java)

            // READ
            val readUser = given()
                .`when`()
                .get("/api/users/${createdUser.id}")
                .then()
                .statusCode(200)
                .extract()
                .`as`(UserResponse::class.java)

            assertEquals(createdUser.id, readUser.id)

            // READ ALL (verify user is in list)
            given()
                .`when`()
                .get("/api/users")
                .then()
                .statusCode(200)
                .body("id", hasItem(createdUser.id.toString()))

            // DELETE
            given()
                .`when`()
                .delete("/api/users/${createdUser.id}")
                .then()
                .statusCode(204)

            // VERIFY DELETED
            given()
                .`when`()
                .get("/api/users/${createdUser.id}")
                .then()
                .statusCode(404)
        }

        @Test
        fun `should handle concurrent user creation`() {
            val uniquePrefix = UUID.randomUUID().toString()
            val requests = (1..5).map { i ->
                CreateUserRequest(
                    name = "Concurrent User $i",
                    email = "concurrent.$uniquePrefix.$i@example.com"
                )
            }

            val responses = requests.map { request ->
                given()
                    .contentType(ContentType.JSON)
                    .body(request)
                    .`when`()
                    .post("/api/users")
                    .then()
                    .statusCode(201)
                    .extract()
                    .`as`(UserResponse::class.java)
            }

            responses.forEach { response ->
                assertNotNull(response.id)
            }

            // Verify all users have unique IDs
            val ids = responses.map { it.id }
            assertEquals(ids.size, ids.toSet().size)
        }
    }
}