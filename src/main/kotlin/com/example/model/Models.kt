package com.example.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val name: String,
    val email: String
)

@Serializable
data class UserProfile(
    val userId: String,
    val job: String,
    val location: String
)

@Serializable
data class UserInput(
    val email: String,
    val age: String,
    val name: String
)

data class ValidatedUser(
    val email: String,
    val age: Int,
    val name: String
)

@Serializable
data class AppConfig(
    val host: String,
    val port: Int,
    val database: DatabaseConfig
)

@Serializable
data class DatabaseConfig(
    val url: String,
    val username: String
)

@Serializable
data class RawUser(
    val email: String,
    val age: Int,
    val name: String
)

data class ValidUser(
    val email: String,
    val age: Int,
    val name: String
)

data class EnrichedUser(
    val email: String,
    val age: Int,
    val name: String,
    val additionalInfo: String
)

data class ProcessedUser(
    val enrichedUser: EnrichedUser
)
