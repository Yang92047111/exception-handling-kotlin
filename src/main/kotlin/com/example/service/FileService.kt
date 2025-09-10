package com.example.service

import java.io.File
import java.io.IOException

/**
 * Service for file operations demonstrating runCatching usage
 */
class FileService {

    /**
     * Read file content using traditional try-catch approach
     */
    fun readFileTraditional(filename: String): String? {
        return try {
            File(filename).readText()
        } catch (e: IOException) {
            println("Failed to read file: ${e.message}")
            null
        } catch (e: SecurityException) {
            println("Permission denied: ${e.message}")
            null
        }
    }

    /**
     * Read file content using modern runCatching approach
     */
    fun readFileModern(filename: String): Result<String> {
        return runCatching {
            File(filename).readText()
        }
    }

    /**
     * Process file with proper resource management
     */
    fun processFileWithResources(filename: String): Result<String> {
        return runCatching {
            File(filename).useLines { lines ->
                lines.map { it.uppercase() }.joinToString("\n")
            }
        }
    }

    /**
     * Write content to file safely
     */
    fun writeFile(filename: String, content: String): Result<Unit> {
        return runCatching {
            File(filename).writeText(content)
        }
    }

    /**
     * Check if file exists and is readable
     */
    fun validateFile(filename: String): Result<File> {
        return runCatching {
            val file = File(filename)
            when {
                !file.exists() -> throw IOException("File does not exist: $filename")
                !file.canRead() -> throw SecurityException("Cannot read file: $filename")
                else -> file
            }
        }
    }

    /**
     * Process file and demonstrate usage patterns
     */
    fun processFile(filename: String) {
        readFileModern(filename)
            .onSuccess { content ->
                println("File content: $content")
            }
            .onFailure { exception ->
                when (exception) {
                    is IOException -> println("IO Error: ${exception.message}")
                    is SecurityException -> println("Permission denied: ${exception.message}")
                    else -> println("Unexpected error: ${exception.message}")
                }
            }
    }
}
