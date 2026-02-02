package com.playground.dhl.dto

import com.playground.dhl.entity.UserEntity
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

data class CreateUserRequest(
    @field:Email @field:NotBlank val email: String,
    @field:NotBlank @field:Size(min = 2, max = 50) val name: String
)

data class UpdateUserRequest(
    @field:Size(min = 2, max = 50) val name: String? = null,
    val active: Boolean? = null
)

data class UserResponse(
    val id: UUID,
    val email: String,
    val name: String,
    val active: Boolean
)

fun UserEntity.toResponse() = UserResponse(
    id = id,
    email = email,
    name = name,
    active = active
)

fun UpdateUserRequest.applyTo(entity: UserEntity) {
    name?.let { entity.name = it.trim() }
    active?.let { entity.active = it }
    entity.updatedAt = Instant.now()
}
