package com.example.service

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.io.TempDir
import java.io.File
import java.nio.file.Path

/**
 * Unit tests for FileService
 */
class FileServiceTest {

    private lateinit var fileService: FileService
    
    @TempDir
    lateinit var tempDir: Path

    @BeforeEach
    fun setup() {
        fileService = FileService()
    }

    @Test
    fun `should read file successfully when file exists`() {
        // Given
        val testFile = tempDir.resolve("test.txt").toFile()
        val content = "Hello, World!"
        testFile.writeText(content)

        // When
        val result = fileService.readFileModern(testFile.absolutePath)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(content, result.getOrNull())
    }

    @Test
    fun `should return failure when file does not exist`() {
        // Given
        val nonExistentFile = tempDir.resolve("nonexistent.txt").toFile()

        // When
        val result = fileService.readFileModern(nonExistentFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull())
    }

    @Test
    fun `should write file successfully`() {
        // Given
        val testFile = tempDir.resolve("write-test.txt").toFile()
        val content = "Test content"

        // When
        val result = fileService.writeFile(testFile.absolutePath, content)

        // Then
        assertTrue(result.isSuccess)
        assertTrue(testFile.exists())
        assertEquals(content, testFile.readText())
    }

    @Test
    fun `should process file with uppercase transformation`() {
        // Given
        val testFile = tempDir.resolve("process-test.txt").toFile()
        val content = "hello\nworld"
        testFile.writeText(content)

        // When
        val result = fileService.processFileWithResources(testFile.absolutePath)

        // Then
        assertTrue(result.isSuccess)
        assertEquals("HELLO\nWORLD", result.getOrNull())
    }

    @Test
    fun `should validate existing readable file`() {
        // Given
        val testFile = tempDir.resolve("validate-test.txt").toFile()
        testFile.writeText("test")

        // When
        val result = fileService.validateFile(testFile.absolutePath)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(testFile, result.getOrNull())
    }

    @Test
    fun `should fail validation for non-existent file`() {
        // Given
        val nonExistentFile = tempDir.resolve("non-existent.txt").toFile()

        // When
        val result = fileService.validateFile(nonExistentFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("does not exist") == true)
    }

    @Test
    fun `traditional approach should return null on error`() {
        // Given
        val nonExistentFile = tempDir.resolve("nonexistent.txt").toFile()

        // When
        val result = fileService.readFileTraditional(nonExistentFile.absolutePath)

        // Then
        assertNull(result)
    }
}
