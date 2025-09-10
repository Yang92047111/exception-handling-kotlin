package com.example.util

import kotlinx.coroutines.delay
import kotlin.math.pow

/**
 * Utility functions and extensions for Result<T> operations
 */

/**
 * Combine two results into a single result containing a Pair
 */
fun <T, U> combineResults(
    result1: Result<T>,
    result2: Result<U>
): Result<Pair<T, U>> {
    return if (result1.isSuccess && result2.isSuccess) {
        Result.success(result1.getOrThrow() to result2.getOrThrow())
    } else {
        Result.failure(result1.exceptionOrNull() ?: result2.exceptionOrNull()!!)
    }
}

/**
 * Combine multiple results using a transformation function
 */
fun <T, U, V> combineResults(
    result1: Result<T>,
    result2: Result<U>,
    transform: (T, U) -> V
): Result<V> {
    return if (result1.isSuccess && result2.isSuccess) {
        Result.success(transform(result1.getOrThrow(), result2.getOrThrow()))
    } else {
        Result.failure(result1.exceptionOrNull() ?: result2.exceptionOrNull()!!)
    }
}

/**
 * Extension function to check if Result is success and get value
 */
fun <T> Result<T>.shouldBeSuccess(): T {
    if (isFailure) {
        throw AssertionError("Expected success but was failure: ${exceptionOrNull()}")
    }
    return getOrThrow()
}

/**
 * Extension function to check if Result is failure and get exception
 */
fun <T> Result<T>.shouldBeFailure(): Throwable {
    if (isSuccess) {
        throw AssertionError("Expected failure but was success: ${getOrNull()}")
    }
    return exceptionOrNull()!!
}

/**
 * Extension function for Result.fold with more descriptive names
 */
inline fun <T, R> Result<T>.handle(
    onSuccess: (value: T) -> R,
    onFailure: (exception: Throwable) -> R
): R = fold(onSuccess, onFailure)

/**
 * Extension function to convert Result to nullable value
 */
fun <T> Result<T>.toNullable(): T? = getOrNull()

/**
 * Extension function to convert Result to value with default
 */
fun <T> Result<T>.orDefault(default: T): T = getOrDefault(default)

/**
 * Extension function to log errors and continue
 */
inline fun <T> Result<T>.logErrors(
    logger: (String) -> Unit = ::println
): Result<T> {
    onFailure { exception ->
        logger("Error occurred: ${exception.message}")
    }
    return this
}

/**
 * Execute a list of operations and collect results
 */
fun <T> executeAll(operations: List<() -> Result<T>>): List<Result<T>> {
    return operations.map { operation ->
        operation()
    }
}

/**
 * Execute operations until the first success
 */
fun <T> executeUntilSuccess(operations: List<() -> Result<T>>): Result<T> {
    for (operation in operations) {
        val result = operation()
        if (result.isSuccess) {
            return result
        }
    }
    return Result.failure(RuntimeException("All operations failed"))
}

/**
 * Retry an operation with exponential backoff
 */
suspend fun <T> retryWithBackoff(
    maxRetries: Int = 3,
    initialDelay: Long = 1000,
    maxDelay: Long = 10000,
    factor: Double = 2.0,
    operation: suspend () -> T
): Result<T> {
    repeat(maxRetries) { attempt ->
        val result = runCatching { operation() }
        
        if (result.isSuccess) {
            return result
        }
        
        if (attempt < maxRetries - 1) {
            val delayTime = (initialDelay * factor.pow(attempt)).toLong().coerceAtMost(maxDelay)
            delay(delayTime)
        }
    }
    
    return runCatching { operation() }
}

/**
 * Parallel execution of operations
 */
suspend fun <T> executeInParallel(
    operations: List<suspend () -> T>
): List<Result<T>> {
    return operations.map { operation ->
        runCatching { operation() }
    }
}

/**
 * Sequential execution with early termination on failure
 */
fun <T> executeSequentially(operations: List<() -> Result<T>>): Result<List<T>> {
    return runCatching {
        operations.map { operation ->
            operation().getOrThrow()
        }
    }
}

/**
 * Transform a list of Results into a Result of list
 */
fun <T> List<Result<T>>.sequence(): Result<List<T>> {
    return runCatching {
        this.map { it.getOrThrow() }
    }
}

/**
 * Filter successful results from a list
 */
fun <T> List<Result<T>>.filterSuccessful(): List<T> {
    return this.mapNotNull { it.getOrNull() }
}

/**
 * Filter failed results from a list
 */
fun <T> List<Result<T>>.filterFailed(): List<Throwable> {
    return this.mapNotNull { it.exceptionOrNull() }
}

/**
 * Performance comparison utilities
 */
object PerformanceComparison {
    
    /**
     * Compare exception-based vs Result-based parsing performance
     */
    fun compareParsingPerformance(invalidInputs: List<String>) {
        // Exception approach
        val startException = System.currentTimeMillis()
        invalidInputs.forEach { parseIntWithException(it) }
        val endException = System.currentTimeMillis()
        
        // Result approach
        val startResult = System.currentTimeMillis()
        invalidInputs.forEach { parseIntWithResult(it) }
        val endResult = System.currentTimeMillis()
        
        println("Exception approach: ${endException - startException}ms")
        println("Result approach: ${endResult - startResult}ms")
        println("Performance improvement: ${((endException - startException).toDouble() / (endResult - startResult) * 100).toInt()}%")
    }
    
    private fun parseIntWithException(input: String): Int? {
        return try {
            input.toInt()
        } catch (e: NumberFormatException) {
            null
        }
    }
    
    private fun parseIntWithResult(input: String): Result<Int> {
        return runCatching { input.toInt() }
    }
}
