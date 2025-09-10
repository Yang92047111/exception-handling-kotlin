package com.example.service

import com.example.exception.ValidationException
import com.example.model.UserInput
import com.example.model.ValidatedUser

/**
 * Service for validation operations demonstrating Result patterns
 */
class ValidationService {

    /**
     * Validate email format
     */
    fun validateEmail(email: String): Result<String> {
        return runCatching {
            if (email.isBlank()) throw ValidationException("Email cannot be blank")
            
            val trimmed = email.trim()
            val atIndex = trimmed.indexOf("@")
            
            // Must contain exactly one @ symbol
            if (atIndex == -1 || trimmed.indexOf("@", atIndex + 1) != -1) {
                throw ValidationException("Invalid email format")
            }
            
            // Must not start or end with @
            if (atIndex == 0 || atIndex == trimmed.length - 1) {
                throw ValidationException("Invalid email format")
            }
            
            // Must contain a dot after @
            val domainPart = trimmed.substring(atIndex + 1)
            if (!domainPart.contains(".") || domainPart.startsWith(".") || domainPart.endsWith(".")) {
                throw ValidationException("Invalid email format")
            }
            
            trimmed
        }
    }

    /**
     * Validate age string and convert to int
     */
    fun validateAge(age: String): Result<Int> {
        return runCatching { age.toInt() }
            .let { result ->
                if (result.isSuccess) {
                    val ageInt = result.getOrThrow()
                    if (ageInt in 0..150) result
                    else Result.failure(ValidationException("Age must be between 0 and 150"))
                } else {
                    result
                }
            }
    }

    /**
     * Validate name format
     */
    fun validateName(name: String): Result<String> {
        return runCatching {
            if (name.isBlank()) throw ValidationException("Name cannot be blank")
            if (name.length < 2) throw ValidationException("Name must be at least 2 characters")
            if (name.length > 50) throw ValidationException("Name must not exceed 50 characters")
            name.trim()
        }
    }

    /**
     * Validate user input using a pipeline approach
     */
    fun validateUser(input: UserInput): Result<ValidatedUser> {
        return runCatching {
            val validatedEmail = validateEmail(input.email).getOrThrow()
            val validatedAge = validateAge(input.age).getOrThrow()
            val validatedName = validateName(input.name).getOrThrow()
            
            ValidatedUser(validatedEmail, validatedAge, validatedName)
        }
    }

    /**
     * Validate positive number
     */
    fun validatePositiveNumber(input: String): Result<Int> {
        return runCatching { input.toInt() }
            .let { result ->
                if (result.isSuccess) {
                    val number = result.getOrThrow()
                    if (number > 0) result
                    else Result.failure(ValidationException("Expected positive number, got: $number"))
                } else {
                    result
                }
            }
    }

    /**
     * Parse integer with better error messages
     */
    fun parseInteger(input: String): Result<Int> {
        return when {
            input.isEmpty() -> Result.failure(ValidationException("Empty input"))
            !input.all { it.isDigit() || it == '-' } -> 
                Result.failure(ValidationException("Invalid format: $input"))
            else -> runCatching { input.toInt() }
                .mapCatching { value ->
                    if (value in Int.MIN_VALUE..Int.MAX_VALUE) value
                    else throw ValidationException("Out of range: $value")
                }
        }
    }

    /**
     * Validation builder pattern for complex validations
     */
    class ValidationBuilder<T> {
        private val validators = mutableListOf<(T) -> Result<T>>()
        
        fun validate(validator: (T) -> Result<T>) {
            validators.add(validator)
        }
        
        fun build(): (T) -> Result<T> = { input ->
            var result: Result<T> = Result.success(input)
            for (validator in validators) {
                if (result.isFailure) break
                result = validator(result.getOrThrow())
            }
            result
        }
    }

    /**
     * Create a user validator using the builder pattern
     */
    fun createUserValidator(): (UserInput) -> Result<ValidatedUser> {
        return { input ->
            runCatching {
                // Validate email
                if (!input.email.contains("@")) throw ValidationException("Invalid email")
                
                // Validate age
                val age = input.age.toInt()
                if (age !in 0..150) throw ValidationException("Invalid age")
                
                // Validate name
                if (input.name.isBlank()) throw ValidationException("Name cannot be blank")
                
                ValidatedUser(input.email, age, input.name)
            }
        }
    }
}
