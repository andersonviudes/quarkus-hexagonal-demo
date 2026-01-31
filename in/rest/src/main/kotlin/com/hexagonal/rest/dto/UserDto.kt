package com.hexagonal.rest.dto

import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import io.quarkus.runtime.annotations.RegisterForReflection
import org.eclipse.microprofile.openapi.annotations.media.Schema
import java.util.UUID

@RegisterForReflection
@Schema(description = "Request payload for creating a new user")
data class CreateUserRequest @JsonCreator constructor(
    @field:Schema(
        description = "The user's full name",
        example = "John Doe",
        required = true
    )
    @JsonProperty("name")
    val name: String,

    @field:Schema(
        description = "The user's email address",
        example = "john.doe@example.com",
        required = true
    )
    @JsonProperty("email")
    val email: String
)

@RegisterForReflection
@Schema(description = "User response containing user details")
data class UserResponse @JsonCreator constructor(
    @field:Schema(
        description = "Unique identifier of the user",
        example = "550e8400-e29b-41d4-a716-446655440000"
    )
    @JsonProperty("id")
    val id: UUID,

    @field:Schema(
        description = "The user's full name",
        example = "John Doe"
    )
    @JsonProperty("name")
    val name: String,

    @field:Schema(
        description = "The user's email address",
        example = "john.doe@example.com"
    )
    @JsonProperty("email")
    val email: String
)