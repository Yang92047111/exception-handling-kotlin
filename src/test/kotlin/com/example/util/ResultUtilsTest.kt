package com.example.util

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Unit tests for ResultUtils
 */
class ResultUtilsTest {

    @Test
    fun `should combine two successful results`() {
        // Given
        val result1 = Result.success("Hello")
        val result2 = Result.success(42)

        // When
        val combined = combineResults(result1, result2)

        // Then
        assertTrue(combined.isSuccess)
        val (first, second) = combined.getOrNull()!!
        assertEquals("Hello", first)
        assertEquals(42, second)
    }

    @Test
    fun `should fail to combine when first result fails`() {
        // Given
        val result1 = Result.failure<String>(RuntimeException("First failed"))
        val result2 = Result.success(42)

        // When
        val combined = combineResults(result1, result2)

        // Then
        assertTrue(combined.isFailure)
        assertEquals("First failed", combined.exceptionOrNull()?.message)
    }

    @Test
    fun `should fail to combine when second result fails`() {
        // Given
        val result1 = Result.success("Hello")
        val result2 = Result.failure<Int>(RuntimeException("Second failed"))

        // When
        val combined = combineResults(result1, result2)

        // Then
        assertTrue(combined.isFailure)
        assertEquals("Second failed", combined.exceptionOrNull()?.message)
    }

    @Test
    fun `should combine results with transformation`() {
        // Given
        val result1 = Result.success("Hello")
        val result2 = Result.success(42)

        // When
        val combined = combineResults(result1, result2) { str, num -> "$str: $num" }

        // Then
        assertTrue(combined.isSuccess)
        assertEquals("Hello: 42", combined.getOrNull())
    }

    @Test
    fun `shouldBeSuccess should return value for successful result`() {
        // Given
        val result = Result.success("test")

        // When
        val value = result.shouldBeSuccess()

        // Then
        assertEquals("test", value)
    }

    @Test
    fun `shouldBeSuccess should throw for failed result`() {
        // Given
        val result = Result.failure<String>(RuntimeException("test error"))

        // When & Then
        assertThrows(AssertionError::class.java) {
            result.shouldBeSuccess()
        }
    }

    @Test
    fun `shouldBeFailure should return exception for failed result`() {
        // Given
        val exception = RuntimeException("test error")
        val result = Result.failure<String>(exception)

        // When
        val returnedException = result.shouldBeFailure()

        // Then
        assertEquals(exception, returnedException)
    }

    @Test
    fun `shouldBeFailure should throw for successful result`() {
        // Given
        val result = Result.success("test")

        // When & Then
        assertThrows(AssertionError::class.java) {
            result.shouldBeFailure()
        }
    }

    @Test
    fun `handle should call onSuccess for successful result`() {
        // Given
        val result = Result.success("test")
        var successCalled = false
        var failureCalled = false

        // When
        result.handle(
            onSuccess = { successCalled = true; it },
            onFailure = { failureCalled = true; "error" }
        )

        // Then
        assertTrue(successCalled)
        assertFalse(failureCalled)
    }

    @Test
    fun `handle should call onFailure for failed result`() {
        // Given
        val result = Result.failure<String>(RuntimeException("test error"))
        var successCalled = false
        var failureCalled = false

        // When
        result.handle(
            onSuccess = { successCalled = true; it },
            onFailure = { failureCalled = true; "error" }
        )

        // Then
        assertFalse(successCalled)
        assertTrue(failureCalled)
    }

    @Test
    fun `toNullable should return value for success`() {
        // Given
        val result = Result.success("test")

        // When
        val value = result.toNullable()

        // Then
        assertEquals("test", value)
    }

    @Test
    fun `toNullable should return null for failure`() {
        // Given
        val result = Result.failure<String>(RuntimeException("test error"))

        // When
        val value = result.toNullable()

        // Then
        assertNull(value)
    }

    @Test
    fun `orDefault should return value for success`() {
        // Given
        val result = Result.success("test")

        // When
        val value = result.orDefault("default")

        // Then
        assertEquals("test", value)
    }

    @Test
    fun `orDefault should return default for failure`() {
        // Given
        val result = Result.failure<String>(RuntimeException("test error"))

        // When
        val value = result.orDefault("default")

        // Then
        assertEquals("default", value)
    }

    @Test
    fun `logErrors should log error message`() {
        // Given
        val result = Result.failure<String>(RuntimeException("test error"))
        var loggedMessage = ""

        // When
        result.logErrors { message -> loggedMessage = message }

        // Then
        assertEquals("Error occurred: test error", loggedMessage)
    }

    @Test
    fun `executeAll should execute all operations`() {
        // Given
        val operations = listOf(
            { Result.success("first") },
            { Result.failure<String>(RuntimeException("error")) },
            { Result.success("third") }
        )

        // When
        val results = executeAll(operations)

        // Then
        assertEquals(3, results.size)
        assertTrue(results[0].isSuccess)
        assertTrue(results[1].isFailure)
        assertTrue(results[2].isSuccess)
    }

    @Test
    fun `executeUntilSuccess should return first success`() {
        // Given
        val operations = listOf(
            { Result.failure<String>(RuntimeException("first error")) },
            { Result.success("second") },
            { Result.success("third") }
        )

        // When
        val result = executeUntilSuccess(operations)

        // Then
        assertTrue(result.isSuccess)
        assertEquals("second", result.getOrNull())
    }

    @Test
    fun `executeUntilSuccess should return failure when all fail`() {
        // Given
        val operations = listOf(
            { Result.failure<String>(RuntimeException("first error")) },
            { Result.failure<String>(RuntimeException("second error")) }
        )

        // When
        val result = executeUntilSuccess(operations)

        // Then
        assertTrue(result.isFailure)
        assertEquals("All operations failed", result.exceptionOrNull()?.message)
    }

    @Test
    fun `retryWithBackoff should succeed on retry`() = runTest {
        // Given
        var attempts = 0

        // When
        val result = retryWithBackoff(maxRetries = 3, initialDelay = 10) {
            attempts++
            if (attempts < 3) throw RuntimeException("Not yet")
            "Success"
        }

        // Then
        assertTrue(result.isSuccess)
        assertEquals("Success", result.getOrNull())
        assertEquals(3, attempts)
    }

    @Test
    fun `retryWithBackoff should fail after max retries`() = runTest {
        // Given
        var attempts = 0

        // When
        val result = retryWithBackoff(maxRetries = 2, initialDelay = 10) {
            attempts++
            throw RuntimeException("Always fails")
        }

        // Then
        assertTrue(result.isFailure)
        assertEquals("Always fails", result.exceptionOrNull()?.message)
        assertEquals(3, attempts) // Initial + 2 retries
    }

    @Test
    fun `sequence should convert list of successful results to successful result of list`() {
        // Given
        val results = listOf(
            Result.success("first"),
            Result.success("second"),
            Result.success("third")
        )

        // When
        val sequenced = results.sequence()

        // Then
        assertTrue(sequenced.isSuccess)
        assertEquals(listOf("first", "second", "third"), sequenced.getOrNull())
    }

    @Test
    fun `sequence should fail if any result fails`() {
        // Given
        val results = listOf(
            Result.success("first"),
            Result.failure<String>(RuntimeException("error")),
            Result.success("third")
        )

        // When
        val sequenced = results.sequence()

        // Then
        assertTrue(sequenced.isFailure)
        assertEquals("error", sequenced.exceptionOrNull()?.message)
    }

    @Test
    fun `filterSuccessful should return only successful values`() {
        // Given
        val results = listOf(
            Result.success("first"),
            Result.failure<String>(RuntimeException("error")),
            Result.success("third")
        )

        // When
        val successful = results.filterSuccessful()

        // Then
        assertEquals(listOf("first", "third"), successful)
    }

    @Test
    fun `filterFailed should return only failed exceptions`() {
        // Given
        val error1 = RuntimeException("error1")
        val error2 = RuntimeException("error2")
        val results = listOf(
            Result.success("first"),
            Result.failure<String>(error1),
            Result.success("second"),
            Result.failure<String>(error2)
        )

        // When
        val failed = results.filterFailed()

        // Then
        assertEquals(listOf(error1, error2), failed)
    }
}
