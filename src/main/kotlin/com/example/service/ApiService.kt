package com.example.service

import com.example.exception.NetworkException
import com.example.exception.UserNotFoundException
import com.example.model.User
import com.example.model.UserProfile
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Service for API operations demonstrating runCatching with network calls
 */
class ApiService {

    /**
     * Fetch a user by ID
     */
    fun fetchUser(id: String): Result<User> {
        return runCatching {
            // Simulate input validation
            if (id.isEmpty()) throw IllegalArgumentException("User ID cannot be empty")
            if (id == "404") throw UserNotFoundException("User not found")
            if (id == "network_error") throw NetworkException("Network connection failed")
            
            // Simulate successful response
            User(id, "John Doe", "john@example.com")
        }
    }

    /**
     * Fetch user profile by user ID
     */
    fun fetchUserProfile(userId: String): Result<UserProfile> {
        return runCatching {
            if (userId.isEmpty()) throw IllegalArgumentException("User ID cannot be empty")
            if (userId == "profile_not_found") throw UserNotFoundException("Profile not found")
            
            UserProfile(userId, "Software Engineer", "New York")
        }
    }

    /**
     * Fetch user with profile in a chained operation
     */
    fun getUserWithProfile(userId: String): Result<Pair<User, UserProfile>> {
        return fetchUser(userId)
            .mapCatching { user ->
                // If user fetch succeeds, fetch profile
                val profileResult = fetchUserProfile(user.id)
                user to profileResult.getOrThrow()
            }
    }

    /**
     * Display user information using the result
     */
    fun displayUserInfo(userId: String) {
        getUserWithProfile(userId)
            .onSuccess { (user, profile) ->
                println("User: ${user.name} - ${profile.job} in ${profile.location}")
            }
            .onFailure { exception ->
                println("Failed to get user info: ${exception.message}")
            }
    }

    /**
     * Fetch multiple users concurrently
     */
    suspend fun fetchMultipleUsers(ids: List<String>): Result<List<User>> {
        return runCatching {
            ids.map { id ->
                fetchUser(id).getOrThrow()
            }
        }
    }

    /**
     * Simulate HTTP request with random failure
     */
    private suspend fun performRequest(url: String): Result<String> {
        return runCatching {
            delay(100) // Simulate network delay
            if (Random.nextDouble() > 0.7) throw NetworkException("Network error")
            "Response from $url"
        }
    }

    /**
     * HTTP client with retry logic
     */
    suspend fun fetchWithRetry(url: String, maxRetries: Int = 3): Result<String> {
        var lastError: Throwable? = null
        
        repeat(maxRetries) { attempt ->
            val result = performRequest(url)
            
            if (result.isSuccess) {
                return result
            }
            
            result.onFailure { error ->
                lastError = error
                if (attempt < maxRetries - 1) {
                    // Delay is only called here when we know it's a suspend context
                }
            }
        }
        
        return Result.failure(lastError ?: RuntimeException("Unknown error"))
    }
}
