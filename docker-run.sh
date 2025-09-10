#!/bin/bash
set -e

echo "🐳 Running Exception Handling with Kotlin in Docker..."

# Build the Docker image if it doesn't exist
if [[ "$(docker images -q exception-handling-kotlin:latest 2> /dev/null)" == "" ]]; then
    echo "📦 Building Docker image..."
    docker build -t exception-handling-kotlin:latest .
fi

# Run with Docker Compose
echo "🚀 Starting services with Docker Compose..."
docker compose up --build -d

echo "✅ Services started successfully!"
echo ""
echo "📋 Service status:"
docker compose ps

echo ""
echo "📝 To view logs:"
echo "  - Application logs: docker compose logs -f exception-handling-app"
echo "  - All logs: docker compose logs -f"
echo ""
echo "🛑 To stop services:"
echo "  - docker compose down"
