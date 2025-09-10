#!/bin/bash
set -e

echo "🚀 Building Exception Handling with Kotlin project..."

# Clean and build with Maven
echo "📦 Building with Maven..."
mvn clean compile

echo "🧪 Running tests..."
mvn test

echo "📦 Packaging application..."
mvn package

echo "🐳 Building Docker image..."
docker build -t exception-handling-kotlin:latest .

echo "✅ Build completed successfully!"
echo ""
echo "Next steps:"
echo "  - Run locally: mvn exec:java"
echo "  - Run with Docker: docker run exception-handling-kotlin:latest"
echo "  - Run with Docker Compose: docker-compose up"
