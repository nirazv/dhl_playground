package com.playground.dhl.service


import com.playground.dhl.dto.CreateUserRequest
import com.playground.dhl.dto.UpdateUserRequest
import com.playground.dhl.entity.UserEntity
import com.playground.dhl.exception.ApiException
import com.playground.dhl.respository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.util.*

class UserServiceTest {

    private lateinit var repo: UserRepository
    private lateinit var service: UserService

    @BeforeEach
    fun setup() {
        repo = mock()
        service = UserService(repo)
    }

    // ----------------------------
    // create()
    // ----------------------------

    @Test
    fun `create - success - trims input, saves and returns response`() {
        whenever(repo.existsByEmail("a@b.com")).thenReturn(false)
        whenever(repo.save(any())).thenAnswer { it.arguments[0] as UserEntity }

        val res = service.create(CreateUserRequest(email = "  a@b.com  ", name = "  Neeraj  "))

        assertEquals("a@b.com", res.email)
        assertEquals("Neeraj", res.name)
        assertTrue(res.active)

        verify(repo).existsByEmail("a@b.com")
        verify(repo).save(check {
            assertEquals("a@b.com", it.email)
            assertEquals("Neeraj", it.name)
        })
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `create - duplicate email - throws 409`() {
        whenever(repo.existsByEmail("a@b.com")).thenReturn(true)

        val ex = assertThrows(ApiException::class.java) {
            service.create(CreateUserRequest(email = "a@b.com", name = "X"))
        }

        assertEquals(409, ex.status)
        assertEquals("Email already exists", ex.message)

        verify(repo).existsByEmail("a@b.com")
        verify(repo, never()).save(any())
        verifyNoMoreInteractions(repo)
    }

    // ----------------------------
    // getById()
    // ----------------------------

    @Test
    fun `getById - found - returns response`() {
        val id = UUID.randomUUID()
        val entity = UserEntity(id = id, email = "u@x.com", name = "User", active = true)

        whenever(repo.findById(id)).thenReturn(Optional.of(entity))

        val res = service.getById(id)

        assertEquals(id, res.id)
        assertEquals("u@x.com", res.email)
        assertEquals("User", res.name)

        verify(repo).findById(id)
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `getById - not found - throws 404`() {
        val id = UUID.randomUUID()
        whenever(repo.findById(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ApiException::class.java) { service.getById(id) }

        assertEquals(404, ex.status)
        assertEquals("User not found", ex.message)

        verify(repo).findById(id)
        verifyNoMoreInteractions(repo)
    }

    // ----------------------------
    // list()
    // ----------------------------

    @Test
    fun `list - returns empty list`() {
        whenever(repo.findAll()).thenReturn(emptyList())

        val res = service.list()

        assertTrue(res.isEmpty())

        verify(repo).findAll()
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `list - returns mapped responses`() {
        val e1 = UserEntity(email = "u1@x.com", name = "U1", active = true)
        val e2 = UserEntity(email = "u2@x.com", name = "U2", active = false)

        whenever(repo.findAll()).thenReturn(listOf(e1, e2))

        val res = service.list()

        assertEquals(2, res.size)
        assertEquals("u1@x.com", res[0].email)
        assertEquals("U2", res[1].name)
        assertFalse(res[1].active)

        verify(repo).findAll()
        verifyNoMoreInteractions(repo)
    }

    // ----------------------------
    // update()
    // ----------------------------

    @Test
    fun `update - not found - throws 404`() {
        val id = UUID.randomUUID()
        whenever(repo.findById(id)).thenReturn(Optional.empty())

        val ex = assertThrows(ApiException::class.java) {
            service.update(id, UpdateUserRequest(name = "X"))
        }

        assertEquals(404, ex.status)
        assertEquals("User not found", ex.message)

        verify(repo).findById(id)
        verify(repo, never()).save(any())
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `update - empty patch - throws 400`() {
        val id = UUID.randomUUID()
        val entity = UserEntity(id = id, email = "u@x.com", name = "Old", active = true)
        whenever(repo.findById(id)).thenReturn(Optional.of(entity))

        val ex = assertThrows(ApiException::class.java) {
            service.update(id, UpdateUserRequest()) // no fields
        }

        assertEquals(400, ex.status)
        assertEquals("No fields provided to update", ex.message)

        verify(repo).findById(id)
        verify(repo, never()).save(any())
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `update - success - updates name only`() {
        val id = UUID.randomUUID()
        val entity = UserEntity(id = id, email = "u@x.com", name = "Old", active = true)

        whenever(repo.findById(id)).thenReturn(Optional.of(entity))
        whenever(repo.save(any())).thenAnswer { it.arguments[0] as UserEntity }

        val res = service.update(id, UpdateUserRequest(name = "  New  "))

        assertEquals("New", res.name)
        assertTrue(res.active)

        verify(repo).findById(id)
        verify(repo).save(check {
            assertEquals("New", it.name)
            assertTrue(it.active)
        })
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `update - success - updates active only`() {
        val id = UUID.randomUUID()
        val entity = UserEntity(id = id, email = "u@x.com", name = "Old", active = true)

        whenever(repo.findById(id)).thenReturn(Optional.of(entity))
        whenever(repo.save(any())).thenAnswer { it.arguments[0] as UserEntity }

        val res = service.update(id, UpdateUserRequest(active = false))

        assertEquals("Old", res.name)
        assertFalse(res.active)

        verify(repo).findById(id)
        verify(repo).save(check {
            assertFalse(it.active)
            assertEquals("Old", it.name)
        })
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `update - success - updates both`() {
        val id = UUID.randomUUID()
        val entity = UserEntity(id = id, email = "u@x.com", name = "Old", active = true)

        whenever(repo.findById(id)).thenReturn(Optional.of(entity))
        whenever(repo.save(any())).thenAnswer { it.arguments[0] as UserEntity }

        val res = service.update(id, UpdateUserRequest(name = "Final", active = false))

        assertEquals("Final", res.name)
        assertFalse(res.active)

        verify(repo).findById(id)
        verify(repo).save(check {
            assertEquals("Final", it.name)
            assertFalse(it.active)
        })
        verifyNoMoreInteractions(repo)
    }

    // ----------------------------
    // delete()
    // ----------------------------

    @Test
    fun `delete - success - deletes by id`() {
        val id = UUID.randomUUID()
        whenever(repo.existsById(id)).thenReturn(true)
        doNothing().`when`(repo).deleteById(id)

        service.delete(id)

        verify(repo).existsById(id)
        verify(repo).deleteById(id)
        verifyNoMoreInteractions(repo)
    }

    @Test
    fun `delete - not found - throws 404`() {
        val id = UUID.randomUUID()
        whenever(repo.existsById(id)).thenReturn(false)

        val ex = assertThrows(ApiException::class.java) { service.delete(id) }

        assertEquals(404, ex.status)
        assertEquals("User not found", ex.message)

        verify(repo).existsById(id)
        verify(repo, never()).deleteById(any())
        verifyNoMoreInteractions(repo)
    }
}
