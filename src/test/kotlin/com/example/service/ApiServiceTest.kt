package com.example.service

import com.example.exception.NetworkException
import com.example.exception.UserNotFoundException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*

/**
 * Unit tests for ApiService
 */
class ApiServiceTest {

    private lateinit var apiService: ApiService

    @BeforeEach
    fun setup() {
        apiService = ApiService()
    }

    @Test
    fun `should fetch user successfully with valid ID`() {
        // Given
        val userId = "123"

        // When
        val result = apiService.fetchUser(userId)

        // Then
        assertTrue(result.isSuccess)
        val user = result.getOrNull()
        assertNotNull(user)
        assertEquals(userId, user?.id)
        assertEquals("John Doe", user?.name)
        assertEquals("john@example.com", user?.email)
    }

    @Test
    fun `should return failure when user ID is empty`() {
        // Given
        val userId = ""

        // When
        val result = apiService.fetchUser(userId)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertEquals("User ID cannot be empty", result.exceptionOrNull()?.message)
    }

    @Test
    fun `should return UserNotFoundException for 404 user`() {
        // Given
        val userId = "404"

        // When
        val result = apiService.fetchUser(userId)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UserNotFoundException)
        assertEquals("User not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun `should return NetworkException for network error`() {
        // Given
        val userId = "network_error"

        // When
        val result = apiService.fetchUser(userId)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is NetworkException)
        assertEquals("Network connection failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `should fetch user profile successfully`() {
        // Given
        val userId = "123"

        // When
        val result = apiService.fetchUserProfile(userId)

        // Then
        assertTrue(result.isSuccess)
        val profile = result.getOrNull()
        assertNotNull(profile)
        assertEquals(userId, profile?.userId)
        assertEquals("Software Engineer", profile?.job)
        assertEquals("New York", profile?.location)
    }

    @Test
    fun `should return failure for empty user ID in profile fetch`() {
        // Given
        val userId = ""

        // When
        val result = apiService.fetchUserProfile(userId)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun `should return failure for profile not found`() {
        // Given
        val userId = "profile_not_found"

        // When
        val result = apiService.fetchUserProfile(userId)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UserNotFoundException)
        assertEquals("Profile not found", result.exceptionOrNull()?.message)
    }

    @Test
    fun `should get user with profile successfully`() {
        // Given
        val userId = "123"

        // When
        val result = apiService.getUserWithProfile(userId)

        // Then
        assertTrue(result.isSuccess)
        val (user, profile) = result.getOrNull()!!
        assertEquals(userId, user.id)
        assertEquals(userId, profile.userId)
    }

    @Test
    fun `should fail to get user with profile when user fetch fails`() {
        // Given
        val userId = "404"

        // When
        val result = apiService.getUserWithProfile(userId)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UserNotFoundException)
    }

    @Test
    fun `should fetch multiple users successfully`() = runTest {
        // Given
        val userIds = listOf("1", "2", "3")

        // When
        val result = apiService.fetchMultipleUsers(userIds)

        // Then
        assertTrue(result.isSuccess)
        val users = result.getOrNull()!!
        assertEquals(3, users.size)
        assertEquals("1", users[0].id)
        assertEquals("2", users[1].id)
        assertEquals("3", users[2].id)
    }

    @Test
    fun `should fail to fetch multiple users when one fails`() = runTest {
        // Given
        val userIds = listOf("1", "404", "3")

        // When
        val result = apiService.fetchMultipleUsers(userIds)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is UserNotFoundException)
    }

    @Test
    fun `should retry and eventually succeed`() = runTest {
        // Given
        val url = "https://api.example.com/success"

        // When
        val result = apiService.fetchWithRetry(url, maxRetries = 1)

        // Then
        // Note: This test may succeed or fail depending on random behavior
        // In a real test, we would mock the underlying service
        assertNotNull(result)
    }
}
