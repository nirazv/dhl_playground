package com.playground.dhl.controller

import com.playground.dhl.dto.UserResponse
import com.playground.dhl.exception.ApiException
import com.playground.dhl.exception.GlobalExceptionHandler
import com.playground.dhl.service.UserService
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.util.*

@WebMvcTest(UserController::class)
@Import(GlobalExceptionHandler::class)
class UserControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var service: UserService

    // ----------------------------
    // POST /api/users (create)
    // ----------------------------

    @Test
    fun `POST create - success - returns 201`() {
        val id = UUID.randomUUID()
        whenever(service.create(any()))
            .thenReturn(UserResponse(id, "a@b.com", "Neeraj", true))

        mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"a@b.com","name":"Neeraj"}""")
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.id").value(id.toString()))
            .andExpect(jsonPath("$.email").value("a@b.com"))
            .andExpect(jsonPath("$.name").value("Neeraj"))
            .andExpect(jsonPath("$.active").value(true))

        verify(service).create(any())
    }

    @Test
    fun `POST create - validation error - returns 400 and does not call service`() {
        mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"not-email","name":""}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("validation_failed"))
            .andExpect(jsonPath("$.fields.email").exists())
            .andExpect(jsonPath("$.fields.name").exists())

        verify(service, never()).create(any())
    }

    @Test
    fun `POST create - email already exists - returns 409`() {
        whenever(service.create(any()))
            .thenThrow(ApiException(409, "Email already exists"))

        mockMvc.perform(
            post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"email":"dup@b.com","name":"Dup"}""")
        )
            .andExpect(status().isConflict)
            .andExpect(jsonPath("$.error").value("Email already exists"))

        verify(service).create(any())
    }

    // ----------------------------
    // GET /api/users/{id} (get by id)
    // ----------------------------

    @Test
    fun `GET by id - success - returns 200`() {
        val id = UUID.randomUUID()
        whenever(service.getById(id))
            .thenReturn(UserResponse(id, "a@b.com", "Neeraj", true))

        mockMvc.perform(get("/api/users/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value(id.toString()))
            .andExpect(jsonPath("$.email").value("a@b.com"))

        verify(service).getById(id)
    }

    @Test
    fun `GET by id - invalid uuid - returns 400 and does not call service`() {

        mockMvc.perform(get("/api/users/abc"))
            .andExpect(status().isBadRequest)

        verify(service, never()).getById(any<UUID>())
    }


    @Test
    fun `GET by id - not found - returns 404`() {
        val id = UUID.randomUUID()
        whenever(service.getById(id))
            .thenThrow(ApiException(404, "User not found"))

        mockMvc.perform(get("/api/users/$id"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("User not found"))

        verify(service).getById(id)
    }

    // ----------------------------
    // GET /api/users (list)
    // ----------------------------

    @Test
    fun `GET all - success - returns 200`() {
        val u1 = UserResponse(UUID.randomUUID(), "u1@x.com", "U1", true)
        val u2 = UserResponse(UUID.randomUUID(), "u2@x.com", "U2", false)

        whenever(service.list()).thenReturn(listOf(u1, u2))

        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].email").value("u1@x.com"))
            .andExpect(jsonPath("$[1].active").value(false))

        verify(service).list()
    }

    @Test
    fun `GET all - empty list - returns 200 with empty array`() {
        whenever(service.list()).thenReturn(emptyList())

        mockMvc.perform(get("/api/users"))
            .andExpect(status().isOk)
            .andExpect(content().json("[]"))

        verify(service).list()
    }

    // ----------------------------
    // PATCH /api/users/{id} (update)
    // ----------------------------

    @Test
    fun `PATCH update - update name - returns 200`() {
        val id = UUID.randomUUID()
        whenever(service.update(eq(id), any()))
            .thenReturn(UserResponse(id, "a@b.com", "New Name", true))

        mockMvc.perform(
            patch("/api/users/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"New Name"}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("New Name"))
            .andExpect(jsonPath("$.active").value(true))

        verify(service).update(eq(id), any())
    }

    @Test
    fun `PATCH update - update active - returns 200`() {
        val id = UUID.randomUUID()
        whenever(service.update(eq(id), any()))
            .thenReturn(UserResponse(id, "a@b.com", "Neeraj", false))

        mockMvc.perform(
            patch("/api/users/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"active":false}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.active").value(false))

        verify(service).update(eq(id), any())
    }

    @Test
    fun `PATCH update - update both fields - returns 200`() {
        val id = UUID.randomUUID()
        whenever(service.update(eq(id), any()))
            .thenReturn(UserResponse(id, "a@b.com", "Final", false))

        mockMvc.perform(
            patch("/api/users/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"Final","active":false}""")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.name").value("Final"))
            .andExpect(jsonPath("$.active").value(false))

        verify(service).update(eq(id), any())
    }

    @Test
    fun `PATCH update - empty body - returns 400`() {
        val id = UUID.randomUUID()
        whenever(service.update(eq(id), any()))
            .thenThrow(ApiException(400, "No fields provided to update"))

        mockMvc.perform(
            patch("/api/users/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{}""")
        )
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.error").value("No fields provided to update"))

        verify(service).update(eq(id), any())
    }

    @Test
    fun `PATCH update - invalid uuid - returns 400 and does not call service`() {
        mockMvc.perform(
            patch("/api/users/abc")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"X"}""")
        )
            .andExpect(status().isBadRequest)

        verify(service, never()).update(any<UUID>(), any())
    }

    @Test
    fun `PATCH update - not found - returns 404`() {
        val id = UUID.randomUUID()
        whenever(service.update(eq(id), any()))
            .thenThrow(ApiException(404, "User not found"))

        mockMvc.perform(
            patch("/api/users/$id")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""{"name":"X"}""")
        )
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("User not found"))

        verify(service).update(eq(id), any())
    }

    // ----------------------------
    // DELETE /api/users/{id} (delete)
    // ----------------------------

    @Test
    fun `DELETE - success - returns 204`() {
        val id = UUID.randomUUID()
        doNothing().`when`(service).delete(id)

        mockMvc.perform(delete("/api/users/$id"))
            .andExpect(status().isNoContent)

        verify(service).delete(id)
    }

    @Test
    fun `DELETE - invalid uuid - returns 400 and does not call service`() {
        mockMvc.perform(delete("/api/users/abc"))
            .andExpect(status().isBadRequest)

        verify(service, never()).delete(any<UUID>())
    }

    @Test
    fun `DELETE - not found - returns 404`() {
        val id = UUID.randomUUID()
        whenever(service.delete(id))
            .thenThrow(ApiException(404, "User not found"))

        mockMvc.perform(delete("/api/users/$id"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.error").value("User not found"))
        verify(service).delete(id)
    }
}
