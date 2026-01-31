package com.hexagonal.rest.adapter

import com.hexagonal.domain.port.input.UserInputPort
import com.hexagonal.rest.dto.CreateUserRequest
import com.hexagonal.rest.dto.UserResponse
import jakarta.ws.rs.*
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import kotlinx.coroutines.runBlocking
import org.eclipse.microprofile.openapi.annotations.Operation
import org.eclipse.microprofile.openapi.annotations.media.Content
import org.eclipse.microprofile.openapi.annotations.media.Schema
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses
import org.eclipse.microprofile.openapi.annotations.tags.Tag
import org.slf4j.LoggerFactory
import java.util.UUID

@Path("/api/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Users", description = "User management operations")
class UserController(
    private val userInputPort: UserInputPort
) {
    private val log = LoggerFactory.getLogger(UserController::class.java)

    @POST
    @Operation(
        summary = "Create a new user",
        description = "Creates a new user with the provided name and email address"
    )
    @APIResponses(
        APIResponse(
            responseCode = "201",
            description = "User created successfully",
            content = [Content(schema = Schema(implementation = UserResponse::class))]
        ),
        APIResponse(
            responseCode = "400",
            description = "Invalid request payload"
        )
    )
    fun createUser(request: CreateUserRequest): Response = runBlocking {
        log.info("Creating user with name: {} and email: {}", request.name, request.email)

        try {
            val user = userInputPort.createUser(request.name, request.email)
            log.info("User created successfully with id: {}", user.id)

            Response.status(Response.Status.CREATED)
                .entity(UserResponse(id = user.id, name = user.name, email = user.email))
                .build()
        } catch (e: Exception) {
            log.error("Error creating user: {}", e.message, e)
            throw e
        }
    }

    @GET
    @Path("/{id}")
    @Operation(
        summary = "Get user by ID",
        description = "Retrieves a user by their unique identifier"
    )
    @APIResponses(
        APIResponse(
            responseCode = "200",
            description = "User found",
            content = [Content(schema = Schema(implementation = UserResponse::class))]
        ),
        APIResponse(
            responseCode = "404",
            description = "User not found"
        ),
        APIResponse(
            responseCode = "400",
            description = "Invalid UUID format"
        )
    )
    fun getUser(
        @Parameter(description = "User's unique identifier", required = true)
        @PathParam("id") id: UUID
    ): Response = runBlocking {
        log.debug("Fetching user with id: {}", id)

        val user = userInputPort.getUser(id)

        if (user != null) {
            log.debug("User found: {}", user.id)
            Response.ok(UserResponse(id = user.id, name = user.name, email = user.email)).build()
        } else {
            log.warn("User not found with id: {}", id)
            Response.status(Response.Status.NOT_FOUND).build()
        }
    }

    @GET
    @Operation(
        summary = "Get all users",
        description = "Retrieves a list of all users in the system"
    )
    @APIResponses(
        APIResponse(
            responseCode = "200",
            description = "List of users retrieved successfully",
            content = [Content(schema = Schema(implementation = Array<UserResponse>::class))]
        )
    )
    fun getAllUsers(): Response = runBlocking {
        log.debug("Fetching all users")

        val users = userInputPort.getAllUsers().map { user ->
            UserResponse(id = user.id, name = user.name, email = user.email)
        }

        log.debug("Found {} users", users.size)
        Response.ok(users).build()
    }

    @DELETE
    @Path("/{id}")
    @Operation(
        summary = "Delete user",
        description = "Deletes a user by their unique identifier"
    )
    @APIResponses(
        APIResponse(
            responseCode = "204",
            description = "User deleted successfully"
        ),
        APIResponse(
            responseCode = "404",
            description = "User not found"
        ),
        APIResponse(
            responseCode = "400",
            description = "Invalid UUID format"
        )
    )
    fun deleteUser(
        @Parameter(description = "User's unique identifier", required = true)
        @PathParam("id") id: UUID
    ): Response = runBlocking {
        log.info("Deleting user with id: {}", id)

        val deleted = userInputPort.deleteUser(id)

        if (deleted) {
            log.info("User deleted successfully: {}", id)
            Response.noContent().build()
        } else {
            log.warn("User not found for deletion: {}", id)
            Response.status(Response.Status.NOT_FOUND).build()
        }
    }
}