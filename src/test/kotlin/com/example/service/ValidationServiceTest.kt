package com.example.service

import com.example.exception.ValidationException
import com.example.model.UserInput
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

/**
 * Unit tests for ValidationService
 */
class ValidationServiceTest {

    private lateinit var validationService: ValidationService

    @BeforeEach
    fun setup() {
        validationService = ValidationService()
    }

    @Test
    fun `should validate correct email`() {
        // Given
        val email = "test@example.com"

        // When
        val result = validationService.validateEmail(email)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(email, result.getOrNull())
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   ", "invalid", "test@", "@example.com", "test.example"])
    fun `should reject invalid emails`(email: String) {
        // When
        val result = validationService.validateEmail(email)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ValidationException)
    }

    @Test
    fun `should validate correct age`() {
        // Given
        val age = "25"

        // When
        val result = validationService.validateAge(age)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(25, result.getOrNull())
    }

    @ParameterizedTest
    @ValueSource(strings = ["abc", "-1", "151", "999", ""])
    fun `should reject invalid ages`(age: String) {
        // When
        val result = validationService.validateAge(age)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should validate correct name`() {
        // Given
        val name = "John Doe"

        // When
        val result = validationService.validateName(name)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(name, result.getOrNull())
    }

    @Test
    fun `should trim name whitespace`() {
        // Given
        val name = "  John Doe  "

        // When
        val result = validationService.validateName(name)

        // Then
        assertTrue(result.isSuccess)
        assertEquals("John Doe", result.getOrNull())
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "   ", "A"])
    fun `should reject invalid names`(name: String) {
        // When
        val result = validationService.validateName(name)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ValidationException)
    }

    @Test
    fun `should reject very long names`() {
        // Given
        val longName = "x".repeat(51)

        // When
        val result = validationService.validateName(longName)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ValidationException)
    }

    @Test
    fun `should validate complete user input successfully`() {
        // Given
        val userInput = UserInput("john@example.com", "30", "John Doe")

        // When
        val result = validationService.validateUser(userInput)

        // Then
        assertTrue(result.isSuccess)
        val validatedUser = result.getOrNull()!!
        assertEquals("john@example.com", validatedUser.email)
        assertEquals(30, validatedUser.age)
        assertEquals("John Doe", validatedUser.name)
    }

    @Test
    fun `should fail validation for invalid user input`() {
        // Given
        val userInput = UserInput("invalid-email", "999", "")

        // When
        val result = validationService.validateUser(userInput)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should validate positive number successfully`() {
        // Given
        val input = "42"

        // When
        val result = validationService.validatePositiveNumber(input)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(42, result.getOrNull())
    }

    @ParameterizedTest
    @ValueSource(strings = ["0", "-1", "-42", "abc"])
    fun `should reject non-positive numbers`(input: String) {
        // When
        val result = validationService.validatePositiveNumber(input)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should parse valid integer`() {
        // Given
        val input = "123"

        // When
        val result = validationService.parseInteger(input)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(123, result.getOrNull())
    }

    @Test
    fun `should handle negative integers`() {
        // Given
        val input = "-123"

        // When
        val result = validationService.parseInteger(input)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(-123, result.getOrNull())
    }

    @Test
    fun `should reject empty input for integer parsing`() {
        // Given
        val input = ""

        // When
        val result = validationService.parseInteger(input)

        // Then
        assertTrue(result.isFailure)
        assertEquals("Empty input", result.exceptionOrNull()?.message)
    }

    @Test
    fun `should reject invalid format for integer parsing`() {
        // Given
        val input = "abc123"

        // When
        val result = validationService.parseInteger(input)

        // Then
        assertTrue(result.isFailure)
        assertEquals("Invalid format: abc123", result.exceptionOrNull()?.message)
    }

    @Test
    fun `should create user validator with builder pattern`() {
        // Given
        val validator = validationService.createUserValidator()
        val validInput = UserInput("test@example.com", "25", "Test User")

        // When
        val result = validator(validInput)

        // Then
        assertTrue(result.isSuccess)
        val validatedUser = result.getOrNull()!!
        assertEquals("test@example.com", validatedUser.email)
        assertEquals(25, validatedUser.age)
        assertEquals("Test User", validatedUser.name)
    }

    @Test
    fun `should fail validation with builder pattern for invalid input`() {
        // Given
        val validator = validationService.createUserValidator()
        val invalidInput = UserInput("invalid", "999", "")

        // When
        val result = validator(invalidInput)

        // Then
        assertTrue(result.isFailure)
    }
}
