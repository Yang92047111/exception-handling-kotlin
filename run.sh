#!/bin/bash
set -e

echo "🚀 Running Exception Handling with Kotlin..."

# Check if Maven is available
if command -v mvn &> /dev/null; then
    echo "📦 Running with Maven..."
    mvn exec:java -Dexec.mainClass="com.example.MainKt"
elif [ -f "target/exception-handling-kotlin-fat.jar" ]; then
    echo "☕ Running with Java..."
    java -jar target/exception-handling-kotlin-fat.jar
else
    echo "❌ No executable found. Please run build.sh first."
    exit 1
fi
