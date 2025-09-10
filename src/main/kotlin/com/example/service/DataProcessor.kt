package com.example.service

import com.example.exception.ProcessingException
import com.example.model.*
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * Service for processing data with functional pipelines
 */
class DataProcessor {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Process user data through a functional pipeline
     */
    fun processUserData(rawData: String): Result<ProcessedUser> {
        return runCatching {
            val rawUser = parseUserData(rawData).getOrThrow()
            val validUser = validateUser(rawUser).getOrThrow()
            val enrichedUser = enrichUserData(validUser).getOrThrow()
            ProcessedUser(enrichedUser)
        }
    }

    /**
     * Parse raw JSON user data
     */
    private fun parseUserData(raw: String): Result<RawUser> {
        return runCatching {
            json.decodeFromString<RawUser>(raw)
        }.let { result ->
            result.map { user ->
                if (user.email.isBlank()) throw ProcessingException("Email is required", IllegalArgumentException())
                user
            }
        }
    }

    /**
     * Validate user data
     */
    private fun validateUser(user: RawUser): Result<ValidUser> {
        return runCatching {
            if (user.email.isBlank()) throw IllegalArgumentException("Email required")
            if (user.age < 0) throw IllegalArgumentException("Invalid age")
            if (user.age > 150) throw IllegalArgumentException("Age too high")
            if (user.name.isBlank()) throw IllegalArgumentException("Name required")
            
            ValidUser(user.email, user.age, user.name)
        }
    }

    /**
     * Enrich user data with additional information
     */
    private fun enrichUserData(user: ValidUser): Result<EnrichedUser> {
        return runCatching {
            // Simulate external service call
            val additionalInfo = fetchAdditionalInfo(user.email).getOrThrow()
            EnrichedUser(user.email, user.age, user.name, additionalInfo)
        }
    }

    /**
     * Simulate fetching additional information
     */
    private fun fetchAdditionalInfo(email: String): Result<String> {
        return runCatching {
            // Simulate different scenarios based on email
            when {
                email.contains("error") -> throw ProcessingException("Service unavailable", RuntimeException())
                email.contains("timeout") -> throw ProcessingException("Request timeout", RuntimeException())
                else -> "Additional info for $email"
            }
        }
    }

    /**
     * Process multiple users in batch
     */
    fun processBatch(userDataList: List<String>): List<Result<ProcessedUser>> {
        return userDataList.map { rawData ->
            processUserData(rawData)
        }
    }

    /**
     * Process batch and collect successful results
     */
    fun processBatchSuccessful(userDataList: List<String>): Result<List<ProcessedUser>> {
        return runCatching {
            userDataList.map { rawData ->
                processUserData(rawData).getOrThrow()
            }
        }
    }

    /**
     * Process with error recovery
     */
    fun processWithRecovery(rawData: String): Result<ProcessedUser> {
        return processUserData(rawData)
            .let { result ->
                if (result.isFailure) {
                    val exception = result.exceptionOrNull()!!
                    println("Processing failed (${exception.message}), using default processing")
                    
                    // Return default processed user
                    val defaultUser = RawUser("default@example.com", 25, "Default User")
                    val validUser = ValidUser(defaultUser.email, defaultUser.age, defaultUser.name)
                    val enrichedUser = EnrichedUser(validUser.email, validUser.age, validUser.name, "Default info")
                    Result.success(ProcessedUser(enrichedUser))
                } else {
                    result
                }
            }
    }

    /**
     * Transform and filter results
     */
    fun transformResults(results: List<Result<ProcessedUser>>): ProcessingResults {
        val successful = mutableListOf<ProcessedUser>()
        val failed = mutableListOf<ProcessingError>()
        
        results.forEachIndexed { index, result ->
            result.fold(
                onSuccess = { successful.add(it) },
                onFailure = { failed.add(ProcessingError(index, it.message ?: "Unknown error")) }
            )
        }
        
        return ProcessingResults(successful, failed)
    }

    /**
     * Demonstrate processing pipeline
     */
    fun demonstrateProcessing() {
        val testData = listOf(
            """{"email": "john@example.com", "age": 30, "name": "John Doe"}""",
            """{"email": "alice@company.org", "age": 25, "name": "Alice Johnson"}""",
            """{"email": "jane@example.com", "age": 28, "name": "Jane Smith"}""",
            """{"email": "bob@domain.net", "age": 35, "name": "Bob Wilson"}"""
        )
        
        println("Processing batch of ${testData.size} users...")
        
        val results = processBatch(testData)
        val summary = transformResults(results)
        
        println("Successful: ${summary.successful.size}")
        println("Failed: ${summary.failed.size}")
        
        summary.failed.forEach { error ->
            println("Error at index ${error.index}: ${error.message}")
        }
    }
}

/**
 * Data class for processing results summary
 */
data class ProcessingResults(
    val successful: List<ProcessedUser>,
    val failed: List<ProcessingError>
)

/**
 * Data class for processing errors
 */
data class ProcessingError(
    val index: Int,
    val message: String
)
