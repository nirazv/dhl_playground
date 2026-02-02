package com.playground.dhl.service

import com.playground.dhl.dto.*
import com.playground.dhl.entity.UserEntity
import com.playground.dhl.exception.ApiException
import com.playground.dhl.respository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class UserService(private val repo: UserRepository) {

    @Transactional
    fun create(req: CreateUserRequest): UserResponse {
        val email = req.email.trim()
        if (repo.existsByEmail(email)) throw ApiException(409, "Email already exists")

        val saved = repo.save(
            UserEntity(
                email = email,
                name = req.name.trim()
            )
        )
        return saved.toResponse()
    }

    @Transactional(readOnly = true)
    fun getById(id: UUID): UserResponse =
        repo.findById(id).orElseThrow { ApiException(404, "User not found") }.toResponse()

    @Transactional(readOnly = true)
    fun list(): List<UserResponse> =
        repo.findAll().map { it.toResponse() }

    @Transactional
    fun update(id: UUID, req: UpdateUserRequest): UserResponse {
        val user = repo.findById(id).orElseThrow { ApiException(404, "User not found") }

        if (req.name == null && req.active == null) {
            throw ApiException(400, "No fields provided to update")
        }

        req.applyTo(user)
        repo.save(user)
        return user.toResponse()
    }

    @Transactional
    fun delete(id: UUID) {
        if (!repo.existsById(id)) throw ApiException(404, "User not found")
        repo.deleteById(id)
    }
}
