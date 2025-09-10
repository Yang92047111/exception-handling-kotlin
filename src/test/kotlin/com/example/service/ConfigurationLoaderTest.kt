package com.example.service

import com.example.exception.ConfigurationException
import com.example.model.AppConfig
import com.example.model.DatabaseConfig
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

/**
 * Unit tests for ConfigurationLoader
 */
class ConfigurationLoaderTest {

    private lateinit var configurationLoader: ConfigurationLoader
    
    @TempDir
    lateinit var tempDir: Path

    @BeforeEach
    fun setup() {
        configurationLoader = ConfigurationLoader()
    }

    @Test
    fun `should create default configuration`() {
        // When
        val config = configurationLoader.createDefaultConfig()

        // Then
        assertEquals("localhost", config.host)
        assertEquals(8080, config.port)
        assertEquals("jdbc:h2:mem:testdb", config.database.url)
        assertEquals("sa", config.database.username)
    }

    @Test
    fun `should save and load configuration successfully`() {
        // Given
        val config = AppConfig(
            host = "example.com",
            port = 9090,
            database = DatabaseConfig("jdbc:postgresql://localhost/test", "user")
        )
        val configFile = tempDir.resolve("test-config.json").toFile()

        // When
        val saveResult = configurationLoader.saveConfig(config, configFile.absolutePath)
        val loadResult = configurationLoader.loadConfig(configFile.absolutePath)

        // Then
        assertTrue(saveResult.isSuccess)
        assertTrue(loadResult.isSuccess)
        
        val loadedConfig = loadResult.getOrNull()!!
        assertEquals(config.host, loadedConfig.host)
        assertEquals(config.port, loadedConfig.port)
        assertEquals(config.database.url, loadedConfig.database.url)
        assertEquals(config.database.username, loadedConfig.database.username)
    }

    @Test
    fun `should fail to load non-existent configuration file`() {
        // Given
        val nonExistentFile = tempDir.resolve("non-existent.json").toFile()

        // When
        val result = configurationLoader.loadConfig(nonExistentFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should fail to load invalid JSON configuration`() {
        // Given
        val configFile = tempDir.resolve("invalid-config.json").toFile()
        configFile.writeText("{ invalid json }")

        // When
        val result = configurationLoader.loadConfig(configFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `should validate configuration and reject invalid port`() {
        // Given
        val configFile = tempDir.resolve("invalid-port-config.json").toFile()
        val invalidConfig = """
            {
                "host": "localhost",
                "port": 70000,
                "database": {
                    "url": "jdbc:h2:mem:testdb",
                    "username": "sa"
                }
            }
        """.trimIndent()
        configFile.writeText(invalidConfig)

        // When
        val result = configurationLoader.loadConfig(configFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ConfigurationException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Invalid port") == true)
    }

    @Test
    fun `should validate configuration and reject empty host`() {
        // Given
        val configFile = tempDir.resolve("empty-host-config.json").toFile()
        val invalidConfig = """
            {
                "host": "",
                "port": 8080,
                "database": {
                    "url": "jdbc:h2:mem:testdb",
                    "username": "sa"
                }
            }
        """.trimIndent()
        configFile.writeText(invalidConfig)

        // When
        val result = configurationLoader.loadConfig(configFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ConfigurationException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Host cannot be blank") == true)
    }

    @Test
    fun `should validate configuration and reject empty database URL`() {
        // Given
        val configFile = tempDir.resolve("empty-db-url-config.json").toFile()
        val invalidConfig = """
            {
                "host": "localhost",
                "port": 8080,
                "database": {
                    "url": "",
                    "username": "sa"
                }
            }
        """.trimIndent()
        configFile.writeText(invalidConfig)

        // When
        val result = configurationLoader.loadConfig(configFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ConfigurationException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Database URL cannot be blank") == true)
    }

    @Test
    fun `should validate configuration and reject empty database username`() {
        // Given
        val configFile = tempDir.resolve("empty-db-username-config.json").toFile()
        val invalidConfig = """
            {
                "host": "localhost",
                "port": 8080,
                "database": {
                    "url": "jdbc:h2:mem:testdb",
                    "username": ""
                }
            }
        """.trimIndent()
        configFile.writeText(invalidConfig)

        // When
        val result = configurationLoader.loadConfig(configFile.absolutePath)

        // Then
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is ConfigurationException)
        assertTrue(result.exceptionOrNull()?.message?.contains("Database username cannot be blank") == true)
    }

    @Test
    fun `should load configuration with fallback when primary fails`() {
        // Given
        val primaryFile = tempDir.resolve("primary-config.json").toFile()
        val fallbackFile = tempDir.resolve("fallback-config.json").toFile()
        
        // Primary file doesn't exist, fallback file has valid config
        val validConfig = """
            {
                "host": "fallback.com",
                "port": 8080,
                "database": {
                    "url": "jdbc:h2:mem:testdb",
                    "username": "fallback"
                }
            }
        """.trimIndent()
        fallbackFile.writeText(validConfig)

        // When
        val result = configurationLoader.loadConfigWithFallback(
            primaryFile.absolutePath,
            fallbackFile.absolutePath
        )

        // Then
        assertTrue(result.isSuccess)
        val config = result.getOrNull()!!
        assertEquals("fallback.com", config.host)
        assertEquals("fallback", config.database.username)
    }

    @Test
    fun `should fail when both primary and fallback configurations fail`() {
        // Given
        val primaryFile = tempDir.resolve("primary-config.json").toFile()
        val fallbackFile = tempDir.resolve("fallback-config.json").toFile()
        // Neither file exists

        // When
        val result = configurationLoader.loadConfigWithFallback(
            primaryFile.absolutePath,
            fallbackFile.absolutePath
        )

        // Then
        assertTrue(result.isFailure)
    }
}
