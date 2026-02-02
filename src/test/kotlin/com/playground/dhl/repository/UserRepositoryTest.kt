package com.playground.dhl.repository

import com.playground.dhl.entity.UserEntity
import com.playground.dhl.respository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.beans.factory.annotation.Autowired

@DataJpaTest
class UserRepositoryTest {

    @Autowired lateinit var repo: UserRepository

    @Test
    fun `existsByEmail should return true for saved entity`() {
        repo.save(UserEntity(email = "repo@test.com", name = "Repo User"))

        assertTrue(repo.existsByEmail("repo@test.com"))
        assertFalse(repo.existsByEmail("missing@test.com"))
    }
}
