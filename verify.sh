#!/bin/bash

# Micronaut Microservice Verification Script
# This script helps verify that the microservice is working correctly

echo "🚀 Micronaut Microservice Verification Script"
echo "=============================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "❌ Java is not installed. Please install Java 17 or higher."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "❌ Java version $JAVA_VERSION is too old. Please install Java 17 or higher."
    exit 1
fi

echo "✅ Java version check passed"

# Build the application
echo "🔨 Building the application..."
if ./gradlew build; then
    echo "✅ Application built successfully"
else
    echo "❌ Build failed"
    exit 1
fi

# Start the observability stack
echo "🐳 Starting observability stack..."
if docker-compose up -d; then
    echo "✅ Observability stack started"
    echo "   - Jaeger UI: http://localhost:16686"
    echo "   - Prometheus: http://localhost:9090"
    echo "   - Grafana: http://localhost:3000 (admin/admin)"
else
    echo "⚠️  Failed to start observability stack. Make sure Docker is running."
fi

# Wait a moment for services to start
echo "⏳ Waiting for services to start..."
sleep 5

# Start the application in background
echo "🚀 Starting the microservice..."
./gradlew run &
APP_PID=$!

# Wait for application to start
echo "⏳ Waiting for application to start..."
sleep 10

# Test the API endpoints
echo "🧪 Testing API endpoints..."

# Test health check
echo "Testing health check..."
if curl -s http://localhost:8080/api/users/health | grep -q "healthy"; then
    echo "✅ Health check passed"
else
    echo "❌ Health check failed"
fi

# Test get all users
echo "Testing get all users..."
if curl -s http://localhost:8080/api/users | grep -q "name"; then
    echo "✅ Get all users passed"
else
    echo "❌ Get all users failed"
fi

# Test create user
echo "Testing create user..."
CREATE_RESPONSE=$(curl -s -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Test User", "email": "test@example.com", "department": "Engineering"}')

if echo "$CREATE_RESPONSE" | grep -q "Test User"; then
    echo "✅ Create user passed"
else
    echo "❌ Create user failed"
fi

# Test metrics endpoint
echo "Testing metrics endpoint..."
if curl -s http://localhost:8080/metrics | grep -q "http_server_requests"; then
    echo "✅ Metrics endpoint accessible"
else
    echo "❌ Metrics endpoint not accessible"
fi

# Test Prometheus metrics
echo "Testing Prometheus metrics..."
if curl -s http://localhost:8080/prometheus | grep -q "http_server_requests"; then
    echo "✅ Prometheus metrics accessible"
else
    echo "❌ Prometheus metrics not accessible"
fi

echo ""
echo "🎉 Verification completed!"
echo ""
echo "📊 Access the following URLs:"
echo "   - API Base: http://localhost:8080/api/users"
echo "   - Swagger UI: http://localhost:8080/swagger-ui/index.html"
echo "   - Health Check: http://localhost:8080/api/users/health"
echo "   - Metrics: http://localhost:8080/metrics"
echo "   - Prometheus Metrics: http://localhost:8080/prometheus"
echo "   - Jaeger UI: http://localhost:16686"
echo "   - Prometheus: http://localhost:9090"
echo ""
echo "📝 To stop the application, press Ctrl+C or run: kill $APP_PID"
echo "📝 To stop observability stack, run: docker-compose down"

# Keep the script running
echo "Press Ctrl+C to stop the application and exit..."
wait $APP_PID
