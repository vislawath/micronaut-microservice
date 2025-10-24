# Micronaut Microservice with OpenTelemetry

This project demonstrates a Micronaut-based microservice with comprehensive OpenTelemetry integration for logging, metrics, and distributed tracing.

## Features

- **Micronaut Framework**: Modern, lightweight Java framework
- **OpenTelemetry Integration**: Complete observability stack
- **Structured Logging**: JSON-formatted logs with trace correlation
- **Metrics Collection**: Custom and built-in metrics via Micrometer
- **Distributed Tracing**: Jaeger integration for request tracing
- **REST API**: Sample User management API with CRUD operations
- **Health Checks**: Built-in health monitoring endpoints
- **API Documentation**: Swagger/OpenAPI documentation

## Prerequisites

- Java 21 or higher
- Docker and Docker Compose (for observability stack - **optional**)
- Gradle 8.5+

## Quick Start

### 1. Start the Observability Stack (Optional)

**Note**: The metrics endpoints (`/metrics` and `/prometheus`) work independently without external services!

For full observability, start the required services using Docker Compose:

```bash
# Start Jaeger (for tracing) and Prometheus (for metrics)
docker-compose up -d
```

This will start:
- **Jaeger UI**: http://localhost:16686 (for viewing traces)
- **Prometheus**: http://localhost:9090 (for viewing metrics)
- **Grafana**: http://localhost:3000 (for metrics visualization)

### 2. Build and Run the Application

```bash
# Build the application
./gradlew build

# Run the application
./gradlew run
```

The application will start on http://localhost:8080

### 3. Access the Application

- **API Base URL**: http://localhost:8080/api/users
- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **Health Check**: http://localhost:8080/health
- **Metrics**: http://localhost:8080/metrics
- **Prometheus Metrics**: http://localhost:8080/prometheus

**Important**: The metrics endpoints work even without external observability services running!

## API Endpoints

### User Management API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users` | Get all users |
| GET | `/api/users/{id}` | Get user by ID |
| POST | `/api/users` | Create a new user |
| PUT | `/api/users/{id}` | Update an existing user |
| DELETE | `/api/users/{id}` | Delete a user |
| GET | `/api/users/health` | Health check |
| GET | `/health` | System health check |
| GET | `/metrics` | Micrometer metrics |
| GET | `/prometheus` | Prometheus metrics |

### Sample API Calls

```bash
# Get all users
curl http://localhost:8080/api/users

# Create a new user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "email": "alice.johnson@example.com",
    "department": "Engineering"
  }'

# Get a specific user (replace {id} with actual user ID)
curl http://localhost:8080/api/users/{id}

# Update a user
curl -X PUT http://localhost:8080/api/users/{id} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson Updated",
    "email": "alice.johnson.updated@example.com",
    "department": "Product"
  }'

# Delete a user
curl -X DELETE http://localhost:8080/api/users/{id}
```

## Observability Verification

### ⚠️ Important Note About Metrics Independence

**The metrics endpoints (`/metrics` and `/prometheus`) work completely independently of external services!**

- ✅ **`http://localhost:8080/metrics`** - Always works, returns Micrometer metrics in JSON format
- ✅ **`http://localhost:8080/prometheus`** - Always works, returns metrics in Prometheus format
- ❌ **`http://localhost:16686`** - Requires Jaeger service running
- ❌ **`http://localhost:9090`** - Requires Prometheus service running

This means you can monitor your application's metrics even without the full observability stack running.

### 1. Logs Verification

The application uses structured JSON logging with trace correlation. Logs are written to both console and file.

#### Console Logs
Logs are displayed in JSON format in the console with trace and span IDs:

```json
{
  "timestamp": "2024-01-15T10:30:45.123Z",
  "level": "INFO",
  "logger": "com.example.controller.UserController",
  "message": "Received request to get all users",
  "service": "micronaut-microservice",
  "trace_id": "abc123def456",
  "span_id": "789xyz012",
  "thread": "http-nio-8080-exec-1",
  "class": "com.example.controller.UserController"
}
```

#### File Logs
Logs are also written to `logs/microservice.log` with the same structured format.

#### Verification Steps:
1. Make API calls to generate logs
2. Check console output for structured JSON logs
3. Verify trace_id and span_id are present in logs
4. Check `logs/microservice.log` file for persistent logs

### 2. Metrics Verification

The application exposes metrics via Micrometer and Prometheus.

#### Built-in Metrics
- JVM metrics (memory, GC, threads)
- HTTP request metrics
- System metrics

#### Custom Metrics
- `users.created`: Counter for created users
- `users.deleted`: Counter for deleted users
- `users.operation.duration`: Timer for operation duration

#### Verification Steps:

1. **View Micrometer Metrics** (Always works):
   ```bash
   curl http://localhost:8080/metrics
   ```
   Returns JSON format with all available metrics.

2. **View Prometheus Metrics** (Always works):
   ```bash
   curl http://localhost:8080/prometheus
   ```
   Returns Prometheus format metrics. Look for:
   - `http_server_requests_seconds_count`
   - `jvm_memory_used_bytes`
   - `process_cpu_usage`

3. **View Specific Metric**:
   ```bash
   curl http://localhost:8080/metrics/http.server.requests
   ```

4. **Access Prometheus UI** (Requires external Prometheus):
   - Start: `docker-compose up -d`
   - Open http://localhost:9090
   - Query metrics like `http_server_requests_seconds_count`
   - Create graphs and alerts

### 3. Tracing Verification

The application uses OpenTelemetry with Jaeger for distributed tracing.

**Note**: Tracing requires Jaeger service to be running.

#### Verification Steps:

1. **Start Jaeger Service**:
   ```bash
   docker-compose up -d jaeger
   ```

2. **Make API Calls**:
   ```bash
   # Generate some traces
   curl http://localhost:8080/api/users
   curl -X POST http://localhost:8080/api/users \
     -H "Content-Type: application/json" \
     -d '{"name": "Test User", "email": "test@example.com", "department": "Test"}'
   ```

3. **View Traces in Jaeger**:
   - Open http://localhost:16686
   - Select service: `micronaut-microservice`
   - Click "Find Traces"
   - Click on a trace to see the span details

3. **Trace Structure**:
   Each API call creates a trace with spans for:
   - HTTP request handling
   - Controller method execution
   - Service method execution
   - Database operations (if applicable)

4. **Span Tags**:
   Spans include tags like:
   - `user.id`: User identifier
   - `user.name`: User name
   - `http.method`: HTTP method
   - `http.url`: Request URL

## Configuration

### Application Configuration (`application.yml`)

Key configuration options:

```yaml
micronaut:
  tracing:
    jaeger:
      enabled: true
      sampler:
        probability: 1.0  # Sample 100% of traces
  metrics:
    export:
      prometheus:
        enabled: true
    binders:
      jvm:
        enabled: true
      system:
        enabled: true
      web:
        enabled: true

endpoints:
  all:
    enabled: true
    sensitive: false
  health:
    enabled: true
    sensitive: false
  metrics:
    enabled: true
    sensitive: false
  prometheus:
    enabled: true
    sensitive: false

logging:
  level:
    com.example: INFO
    io.opentelemetry: DEBUG
```

### Environment Variables

You can override configuration using environment variables:

```bash
export JAEGER_ENDPOINT=http://localhost:14268/api/traces
export PROMETHEUS_ENABLED=true
export LOG_LEVEL=DEBUG
```

## Development

### Project Structure

```
src/
├── main/
│   ├── java/com/example/
│   │   ├── Application.java              # Main application class
│   │   ├── config/
│   │   │   └── OpenTelemetryConfig.java  # OpenTelemetry configuration
│   │   ├── controller/
│   │   │   └── UserController.java       # REST API controller
│   │   ├── model/
│   │   │   └── User.java                 # User entity
│   │   └── service/
│   │       ├── UserService.java          # Business logic
│   │       └── MetricsService.java       # Custom metrics
│   └── resources/
│       ├── application.yml               # Application configuration
│       └── logback.xml                   # Logging configuration
└── test/
    └── java/com/example/
        └── UserControllerTest.java       # Unit tests
```

### Running Tests

```bash
./gradlew test
```

### Building Docker Image

```bash
./gradlew dockerBuild
```

## Troubleshooting

### Common Issues

1. **Metrics Endpoints Not Working**:
   - Ensure `micronaut-management` dependency is in build.gradle
   - Check endpoints configuration in application.yml
   - Verify endpoints are enabled and not sensitive

2. **Jaeger Connection Issues**:
   - Ensure Jaeger is running: `docker ps | grep jaeger`
   - Check Jaeger endpoint: http://localhost:14268/api/traces
   - **Note**: Metrics work without Jaeger!

3. **Prometheus Metrics Not Visible**:
   - **Metrics endpoint always works**: http://localhost:8080/prometheus
   - External Prometheus UI requires: `docker ps | grep prometheus`

4. **Logs Not Structured**:
   - Verify logback.xml is in classpath
   - Check log level configuration

5. **Traces Not Appearing**:
   - Ensure sampling probability is > 0
   - Check OpenTelemetry configuration
   - Verify Jaeger exporter is properly configured
   - **Note**: Traces require Jaeger service running

6. **Port Already in Use**:
   ```bash
   # Kill process using port 8080
   lsof -ti:8080 | xargs kill -9
   ```

### Debug Mode

To enable debug logging:

```bash
export LOG_LEVEL=DEBUG
./gradlew run
```

## Monitoring Dashboard

For a complete monitoring setup, consider integrating with:

- **Grafana**: For metrics visualization
- **ELK Stack**: For log aggregation and analysis
- **Jaeger**: For distributed tracing (already configured)

## Quick Test Without External Services

You can test the application's metrics immediately without starting any external services:

```bash
# Build and run the application
./gradlew build
./gradlew run

# Test metrics endpoints (these always work!)
curl http://localhost:8080/health
curl http://localhost:8080/metrics
curl http://localhost:8080/prometheus

# Test API endpoints
curl http://localhost:8080/api/users
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name": "Test User", "email": "test@example.com", "department": "Engineering"}'
```

**Result**: You'll see metrics data immediately, proving that metrics collection works independently of external observability services!

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests
5. Submit a pull request

## License

This project is licensed under the MIT License.
