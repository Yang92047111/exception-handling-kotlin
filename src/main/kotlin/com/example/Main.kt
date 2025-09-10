package com.example

import com.example.model.UserInput
import com.example.service.*
import com.example.util.PerformanceComparison
import kotlinx.coroutines.runBlocking

/**
 * Main application demonstrating exception handling patterns with runCatching and Result<T>
 */
fun main() {
    println("🚀 Exception Handling with Kotlin: runCatching and Result<T> Demo")
    println("=" * 70)
    
    // Initialize services
    val fileService = FileService()
    val apiService = ApiService()
    val validationService = ValidationService()
    val configurationLoader = ConfigurationLoader()
    val dataProcessor = DataProcessor()
    
    // Demonstrate different patterns
    demonstrateFileOperations(fileService)
    demonstrateApiOperations(apiService)
    demonstrateValidation(validationService)
    demonstrateConfiguration(configurationLoader)
    demonstrateDataProcessing(dataProcessor)
    demonstratePerformanceComparison()
    demonstrateAsyncOperations(apiService)
    
    println("\n✅ Demo completed successfully!")
}

/**
 * Demonstrate file operations with Result patterns
 */
private fun demonstrateFileOperations(fileService: FileService) {
    println("\n📁 File Operations Demo")
    println("-" * 30)
    
    // Create a test file
    val testFileName = "test.txt"
    val testContent = "Hello, World!\nThis is a test file."
    
    fileService.writeFile(testFileName, testContent)
        .onSuccess { 
            println("✅ File written successfully")
            
            // Read the file back
            fileService.readFileModern(testFileName)
                .onSuccess { content ->
                    println("✅ File read successfully: ${content.length} characters")
                }
                .onFailure { error ->
                    println("❌ Failed to read file: ${error.message}")
                }
        }
        .onFailure { error ->
            println("❌ Failed to write file: ${error.message}")
        }

    // Demonstrate file processing with transformation
    fileService.processFileWithResources(testFileName)
        .onSuccess { _ ->
            println("✅ File processed successfully with transformations")
        }
        .onFailure { error ->
            println("❌ Failed to process file: ${error.message}")
        }
}

/**
 * Demonstrate API operations with chaining
 */
private fun demonstrateApiOperations(apiService: ApiService) {
    println("\n🌐 API Operations Demo")
    println("-" * 30)
    
    // Successful cases
    apiService.displayUserInfo("123")
    apiService.displayUserInfo("456") 
    apiService.displayUserInfo("789")
}

/**
 * Demonstrate validation patterns
 */
private fun demonstrateValidation(validationService: ValidationService) {
    println("\n✅ Validation Demo")
    println("-" * 30)
    
    val validInput1 = UserInput("john@example.com", "30", "John Doe")
    val validInput2 = UserInput("jane@company.org", "25", "Jane Smith")
    
    // Valid case 1
    validationService.validateUser(validInput1)
        .onSuccess { user ->
            println("✅ Valid user: ${user.name} (${user.age}) - ${user.email}")
        }
        .onFailure { error ->
            println("❌ Validation failed: ${error.message}")
        }
    
    // Valid case 2
    validationService.validateUser(validInput2)
        .onSuccess { user ->
            println("✅ Valid user: ${user.name} (${user.age}) - ${user.email}")
        }
        .onFailure { error ->
            println("❌ Validation failed: ${error.message}")
        }
    
    // Demonstrate builder pattern
    val validator = validationService.createUserValidator()
    validator(validInput1)
        .onSuccess { user ->
            println("✅ Builder validation successful: ${user.name}")
        }
        .onFailure { error ->
            println("❌ Builder validation failed: ${error.message}")
        }
}

/**
 * Demonstrate configuration loading
 */
private fun demonstrateConfiguration(configurationLoader: ConfigurationLoader) {
    println("\n⚙️ Configuration Demo")
    println("-" * 30)
    
    // Create a test configuration file
    val defaultConfig = configurationLoader.createDefaultConfig()
    configurationLoader.saveConfig(defaultConfig, "test-config.json")
        .onSuccess { 
            println("✅ Default configuration saved")
            
            // Load it back
            configurationLoader.loadConfig("test-config.json")
                .onSuccess { config ->
                    println("✅ Configuration loaded: ${config.host}:${config.port}")
                }
                .onFailure { error ->
                    println("❌ Failed to load configuration: ${error.message}")
                }
        }
        .onFailure { error ->
            println("❌ Failed to save configuration: ${error.message}")
        }
}

/**
 * Demonstrate data processing pipeline
 */
private fun demonstrateDataProcessing(dataProcessor: DataProcessor) {
    println("\n🔄 Data Processing Demo")
    println("-" * 30)
    
    dataProcessor.demonstrateProcessing()
}

/**
 * Demonstrate performance comparison
 */
private fun demonstratePerformanceComparison() {
    println("\n⚡ Performance Comparison Demo")
    println("-" * 30)
    
    val invalidInputs = List(1000) { "invalid$it" }
    PerformanceComparison.compareParsingPerformance(invalidInputs)
}

/**
 * Demonstrate async operations
 */
private fun demonstrateAsyncOperations(apiService: ApiService) {
    println("\n🔄 Async Operations Demo")
    println("-" * 30)
    
    runBlocking {
        // Demonstrate retry logic
        apiService.fetchWithRetry("https://api.example.com/data")
            .onSuccess { response ->
                println("✅ Async request successful: $response")
            }
            .onFailure { error ->
                println("❌ Async request failed after retries: ${error.message}")
            }
        
        // Demonstrate multiple user fetching
        val userIds = listOf("1", "2", "3")
        apiService.fetchMultipleUsers(userIds)
            .onSuccess { users ->
                println("✅ Fetched ${users.size} users successfully")
            }
            .onFailure { error ->
                println("❌ Failed to fetch multiple users: ${error.message}")
            }
    }
}

/**
 * Extension function for string repetition
 */
private operator fun String.times(n: Int): String = this.repeat(n)
