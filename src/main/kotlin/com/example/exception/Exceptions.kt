package com.example.exception

/**
 * Custom exception for when a user is not found
 */
class UserNotFoundException(message: String) : Exception(message)

/**
 * Custom exception for processing errors
 */
class ProcessingException(message: String, cause: Throwable) : Exception(message, cause)

/**
 * Custom exception for validation errors
 */
class ValidationException(message: String) : Exception(message)

/**
 * Custom exception for network-related errors
 */
class NetworkException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * Custom exception for configuration errors
 */
class ConfigurationException(message: String, cause: Throwable? = null) : Exception(message, cause)
