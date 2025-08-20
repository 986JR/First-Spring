# Family Member Property Management API

This is a Spring Boot 3.x REST API for managing family members and their properties with comprehensive security, validation, and documentation.

## Getting Started

### Prerequisites

- Java 17
- Maven 3.8+
- Docker and Docker Compose (for local development)
- PostgreSQL (if running without Docker)

### Running with Docker Compose (Recommended)

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd family-api
   ```

2. Start the application with Docker Compose:
   ```bash
   docker-compose up --build
   ```

3. The API will be available at `http://localhost:8080`

### Running without Docker

1. Set up PostgreSQL database:
   ```bash
   psql -U postgres -c "CREATE DATABASE familydb;"
   ```

2. Update `src/main/resources/application.yml` with your database credentials

3. Build the project:
   ```bash
   ./mvnw clean package
   ```

4. Run the application:
   ```bash
   java -jar target/family-api-0.0.1-SNAPSHOT.jar
   ```

### Environment Variables

- `API_KEY`: API key for authentication (default: your-api-key-here)
- `SPRING_DATASOURCE_URL`: Database URL
- `SPRING_DATASOURCE_USERNAME`: Database username
- `SPRING_DATASOURCE_PASSWORD`: Database password

### API Endpoints

#### Members
- `POST /api/v1/members` - Create a new member
- `GET /api/v1/members/{id}` - Get member by ID
- `GET /api/v1/members` - Get all members with pagination
- `PUT /api/v1/members/{id}` - Update member
- `DELETE /api/v1/members/{id}` - Delete member

#### Properties
- `POST /api/v1/properties` - Create a new property
- `GET /api/v1/properties/{id}` - Get property by ID
- `GET /api/v1/properties` - Get all properties with filtering and pagination
- `PUT /api/v1/properties/{id}` - Update property
- `DELETE /api/v1/properties/{id}` - Delete property

### Authentication

All endpoints require an API key in the `X-API-Key` header:
```
X-API-Key: your-api-key-here
```

### Testing

Run tests with Maven:
```bash
./mvnw test
```

### API Documentation

Access the Swagger UI at:
```
http://localhost:8080/swagger-ui.html
```

### Database Migrations

Migrations are managed with Flyway and run automatically on startup. 
Migration files are located in `src/main/resources/db/migration/`.

### Health Checks

Health endpoints are available at:
- `http://localhost:8080/actuator/health`
- `http://localhost:8080/actuator/info`

## Project Structure

```
src/
├── main/
│   ├── java/com/famliy/family/api/
│   │   ├── config/          # Configuration classes
│   │   ├── security/        # Security configuration and filters
│   │   ├── members/         # Member entity, repository, service, controller
│   │   ├── properties/      # Property entity, repository, service, controller
│   │   ├── common/
│   │   │   ├── dto/         # Data Transfer Objects
│   │   │   └── error/       # Error handling
│   │   └── FamilyApiApplication.java # Main application class
│   └── resources/
│       ├── db/migration/    # Database migration scripts
│       └── application.yml  # Application configuration
└── test/                    # Test classes
```

## Technologies Used

- Spring Boot 3.2.x
- Java 17
- Spring Data JPA
- PostgreSQL
- Flyway for database migrations
- Spring Security with custom API Key authentication
- Springdoc OpenAPI (Swagger UI)
- Testcontainers for integration testing
- Lombok for boilerplate reduction
- SLF4J with Logback for logging
- JUnit 5 and Mockito for testing

## Development

To run in development mode:
```bash
./mvnw spring-boot:run
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a pull request

## License

This project is licensed under the MIT License.