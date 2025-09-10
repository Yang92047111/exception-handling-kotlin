package com.example.service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class ValidationServiceDebugTest {
    
    private val validationService = ValidationService()
    
    @Test
    fun `debug test email validation`() {
        val emails = arrayOf("", "   ", "invalid", "test@", "@example.com", "test.example")
        
        emails.forEachIndexed { index, email ->
            val result = validationService.validateEmail(email)
            println("[$index] Email: '$email' -> isFailure: ${result.isFailure}, exception: ${result.exceptionOrNull()}")
            
            if (email == "test.example") {
                assertTrue(result.isFailure, "test.example should fail validation")
            }
        }
    }
}
