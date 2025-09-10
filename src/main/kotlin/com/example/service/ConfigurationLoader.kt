package com.example.service

import com.example.exception.ConfigurationException
import com.example.model.AppConfig
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Service for loading and validating configuration
 */
class ConfigurationLoader {

    private val json = Json { 
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    /**
     * Load configuration from file path
     */
    fun loadConfig(path: String): Result<AppConfig> {
        return runCatching { File(path).readText() }
            .mapCatching { content -> 
                json.decodeFromString<AppConfig>(content)
            }
            .mapCatching { config -> 
                validateConfig(config)
            }
    }

    /**
     * Validate configuration parameters
     */
    private fun validateConfig(config: AppConfig): AppConfig {
        if (config.host.isBlank()) {
            throw ConfigurationException("Host cannot be blank")
        }
        if (config.port !in 1..65535) {
            throw ConfigurationException("Invalid port: ${config.port}")
        }
        if (config.database.url.isBlank()) {
            throw ConfigurationException("Database URL cannot be blank")
        }
        if (config.database.username.isBlank()) {
            throw ConfigurationException("Database username cannot be blank")
        }
        return config
    }

    /**
     * Load configuration with fallback
     */
    fun loadConfigWithFallback(primaryPath: String, fallbackPath: String): Result<AppConfig> {
        return loadConfig(primaryPath)
            .recoverCatching { exception ->
                println("Primary config failed (${exception.message}), trying fallback")
                loadConfig(fallbackPath).getOrThrow()
            }
    }

    /**
     * Create default configuration
     */
    fun createDefaultConfig(): AppConfig {
        return AppConfig(
            host = "localhost",
            port = 8080,
            database = com.example.model.DatabaseConfig(
                url = "jdbc:h2:mem:testdb",
                username = "sa"
            )
        )
    }

    /**
     * Save configuration to file
     */
    fun saveConfig(config: AppConfig, path: String): Result<Unit> {
        return runCatching {
            val jsonString = json.encodeToString(AppConfig.serializer(), config)
            File(path).writeText(jsonString)
        }
    }

    /**
     * Demonstrate configuration loading with error handling
     */
    fun demonstrateConfigLoading() {
        val configPath = "config.json"
        
        loadConfig(configPath)
            .onSuccess { config ->
                println("Configuration loaded successfully:")
                println("Host: ${config.host}")
                println("Port: ${config.port}")
                println("Database URL: ${config.database.url}")
            }
            .onFailure { exception ->
                when (exception) {
                    is ConfigurationException -> {
                        println("Configuration error: ${exception.message}")
                        println("Using default configuration...")
                        val defaultConfig = createDefaultConfig()
                        saveConfig(defaultConfig, configPath)
                            .onSuccess { println("Default configuration saved to $configPath") }
                            .onFailure { println("Failed to save default configuration: ${it.message}") }
                    }
                    else -> println("Unexpected error loading configuration: ${exception.message}")
                }
            }
    }
}
