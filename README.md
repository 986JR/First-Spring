# Family Member Property Management API

## Getting Started

### Prerequisites
- Java 24
- Maven

### Running Locally
1. Build the project:
   ```bash
   ./mvnw clean package 

   ## Database Setup (Non-Docker)

1. Install PostgreSQL 15+ manually
2. Create the database:
   ```bash
   psql -U postgres -c "CREATE DATABASE familydb;" 

   ## Database Migrations

Migrations are stored in `src/main/resources/db/migration` and run automatically on startup.