package com.playground.dhl.controller

import com.playground.dhl.dto.CreateUserRequest
import com.playground.dhl.dto.UpdateUserRequest
import com.playground.dhl.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.*

@Tag(name = "Users")
@RestController
@RequestMapping("/api/users")
class UserController(private val service: UserService) {

    @Operation(
        summary = "Create a new user",
        description = "Creates a new user with unique email and returns the created user details."
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createUser(@Valid @RequestBody req: CreateUserRequest) = service.create(req)

    @Operation(
        summary = "Get user by id",
        description = "Fetches a single user using the user UUID."
    )
    @GetMapping("/{id}")
    fun getSingleUser(@PathVariable id: UUID) = service.getById(id)

    @Operation(
        summary = "Get all users",
        description = "Returns a list of all users available in the system."
    )
    @GetMapping
    fun getUsers() = service.list()

    @Operation(
        summary = "Update user details",
        description = "Partially updates user information such as name or active status."
    )
    @PatchMapping("/{id}")
    fun updateUser(@PathVariable id: UUID, @RequestBody req: UpdateUserRequest) = service.update(id, req)

    @Operation(
        summary = "Delete user",
        description = "Deletes a user permanently using the user UUID."
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteUser(@PathVariable id: UUID) =
        service.delete(id)
}