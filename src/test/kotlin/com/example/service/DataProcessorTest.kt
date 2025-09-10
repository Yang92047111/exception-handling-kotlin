package com.example.service

import com.example.exception.ProcessingException
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*

/**
 * Unit tests for DataProcessor
 */
class DataProcessorTest {

    private lateinit var dataProcessor: DataProcessor

    @BeforeEach
    fun setup() {
        dataProcessor = DataProcessor()
    }

    @Test
    fun `should process user data successfully`() {
        // Given
        val rawData = """{"email": "john@example.com", "age": 30, "name": "John Doe"}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isSuccess)
        val processedUser = result.getOrNull()!!
        assertEquals("john@example.com", processedUser.enrichedUser.email)
        assertEquals(30, processedUser.enrichedUser.age)
        assertEquals("John Doe", processedUser.enrichedUser.name)
        assertEquals("Additional info for john@example.com", processedUser.enrichedUser.additionalInfo)
    }

    @Test
    fun `should fail to process invalid JSON`() {
        // Given
        val rawData = "{ invalid json }"

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should fail to process user data with empty email`() {
        // Given
        val rawData = """{"email": "", "age": 30, "name": "John Doe"}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ProcessingException)
    }

    @Test
    fun `should fail to process user data with negative age`() {
        // Given
        val rawData = """{"email": "john@example.com", "age": -5, "name": "John Doe"}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Invalid age") == true)
    }

    @Test
    fun `should fail to process user data with age too high`() {
        // Given
        val rawData = """{"email": "john@example.com", "age": 200, "name": "John Doe"}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Age too high") == true)
    }

    @Test
    fun `should fail to process user data with empty name`() {
        // Given
        val rawData = """{"email": "john@example.com", "age": 30, "name": ""}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Name required") == true)
    }

    @Test
    fun `should fail when additional info service throws error`() {
        // Given
        val rawData = """{"email": "error@example.com", "age": 30, "name": "Error User"}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ProcessingException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Service unavailable") == true)
    }

    @Test
    fun `should fail when timeout occurs`() {
        // Given
        val rawData = """{"email": "timeout@example.com", "age": 30, "name": "Timeout User"}"""

        // When
        val result = dataProcessor.processUserData(rawData)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ProcessingException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Request timeout") == true)
    }

    @Test
    fun `should process batch with mixed results`() {
        // Given
        val userDataList = listOf(
            """{"email": "john@example.com", "age": 30, "name": "John Doe"}""",
            """{"email": "error@example.com", "age": 25, "name": "Error User"}""",
            """{"email": "jane@example.com", "age": 28, "name": "Jane Smith"}"""
        )

        // When
        val results = dataProcessor.processBatch(userDataList)

        // Then
        assertEquals(3, results.size)
        assertTrue(results[0].isSuccess)
        assertTrue(results[1].isFailure)
        assertTrue(results[2].isSuccess)
    }

    @Test
    fun `should process batch successfully when all valid`() {
        // Given
        val userDataList = listOf(
            """{"email": "john@example.com", "age": 30, "name": "John Doe"}""",
            """{"email": "jane@example.com", "age": 28, "name": "Jane Smith"}"""
        )

        // When
        val result = dataProcessor.processBatchSuccessful(userDataList)

        // Then
        assertTrue(result.isSuccess)
        val processedUsers = result.getOrNull()!!
        assertEquals(2, processedUsers.size)
        assertEquals("john@example.com", processedUsers[0].enrichedUser.email)
        assertEquals("jane@example.com", processedUsers[1].enrichedUser.email)
    }

    @Test
    fun `should fail batch processing when one item fails`() {
        // Given
        val userDataList = listOf(
            """{"email": "john@example.com", "age": 30, "name": "John Doe"}""",
            """{"email": "error@example.com", "age": 25, "name": "Error User"}"""
        )

        // When
        val result = dataProcessor.processBatchSuccessful(userDataList)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should process with recovery and use default on failure`() {
        // Given
        val rawData = """{"email": "error@example.com", "age": 25, "name": "Error User"}"""

        // When
        val result = dataProcessor.processWithRecovery(rawData)

        // Then
        assertTrue(result.isSuccess)
        val processedUser = result.getOrNull()!!
        assertEquals("default@example.com", processedUser.enrichedUser.email)
        assertEquals(25, processedUser.enrichedUser.age)
        assertEquals("Default User", processedUser.enrichedUser.name)
        assertEquals("Default info", processedUser.enrichedUser.additionalInfo)
    }

    @Test
    fun `should transform results correctly`() {
        // Given
        val results = listOf(
            Result.success(dataProcessor.processUserData("""{"email": "john@example.com", "age": 30, "name": "John"}""").getOrThrow()),
            Result.failure<com.example.model.ProcessedUser>(RuntimeException("Test error")),
            Result.success(dataProcessor.processUserData("""{"email": "jane@example.com", "age": 28, "name": "Jane"}""").getOrThrow())
        )

        // When
        val summary = dataProcessor.transformResults(results)

        // Then
        assertEquals(2, summary.successful.size)
        assertEquals(1, summary.failed.size)
        assertEquals(1, summary.failed[0].index)
        assertEquals("Test error", summary.failed[0].message)
    }
}
