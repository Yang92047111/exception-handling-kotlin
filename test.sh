#!/bin/bash
set -e

echo "🧪 Running tests for Exception Handling with Kotlin..."

# Run unit tests
echo "Running unit tests..."
mvn test

# Generate test report
echo "Generating test reports..."
mvn surefire-report:report

# Check if test results directory exists
if [ -d "target/surefire-reports" ]; then
    echo "✅ Tests completed!"
    echo "📊 Test reports available in target/surefire-reports/"
    
    # Count test results
    if command -v find &> /dev/null; then
        TEST_FILES=$(find target/surefire-reports -name "TEST-*.xml" | wc -l)
        echo "📋 Generated $TEST_FILES test report files"
    fi
else
    echo "⚠️  No test reports found"
fi

echo ""
echo "To view detailed test results:"
echo "  - Open target/surefire-reports/index.html in your browser"
echo "  - Or check individual XML files in target/surefire-reports/"
