# PiedPiper Authorization Service

## Overview

PiedPiper Authorization is a microservice responsible for user authentication and authorization within the PiedPiper ecosystem. This service handles user registration, authentication, JWT token management, and token validation.

## Features

- **User Registration**: Secure user sign-up with data validation
- **User Authentication**: Sign-in functionality with password verification
- **JWT Token Management**: Generation and management of access and refresh tokens
- **Token Validation**: Access token validation endpoint
- **Token Refresh**: Refresh token mechanism for maintaining user sessions
- **Password Security**: Salted hash password storage using secure hashing algorithms
- **Role-Based Access**: Support for different user roles (USER, ADMIN)

## Technology Stack

- **Framework**: Ktor (Kotlin web framework)
- **Language**: Kotlin
- **Database**: MongoDB (for refresh token storage)
- **Authentication**: JWT (JSON Web Tokens)
- **Dependency Injection**: Koin
- **Serialization**: Kotlinx Serialization (JSON)
- **HTTP Client**: Ktor Client (for communication with user data service)

## Architecture

The service follows a modular architecture with clear separation of concerns:

- **Features**: Core business logic organized by feature (user, security, database)
- **Data Layer**: User data models and repository interfaces
- **Security Layer**: Authentication, authorization, token management, and password hashing
- **Common Layer**: Shared request/response models and utilities

## Data Directory Structure

The `src/main/kotlin/features/user/data/` directory contains:

- **models/**: User data models (`User.kt`, `UserRole.kt`)
- **repository/**: Repository interface for user data operations (`UserDataRepository.kt`)
- **services/**: Service implementation that communicates with the user data microservice (`UserService.kt`)

### User Model

The `User` model contains:
- `id`: Unique user identifier
- `username`: User's unique username
- `email`: User's email address
- `password`: Hashed password
- `salt`: Salt used for password hashing
- `fullName`: User's full name
- `role`: User role (USER or ADMIN)

## Configuration

The service can be configured via environment variables:

- `DATABASE`: MongoDB database name (default: "PiedPiperBase")
- `JWT_SECRET`: Secret key for JWT token signing (default: "nikita0504")

### Application Configuration

The service runs on port `8080` by default (configurable in `application.yaml`).

JWT configuration:
- **Issuer**: `http://0.0.0.0:8080`
- **Domain**: `http://0.0.0.0:8080`
- **Audience**: `users`
- **Realm**: `ktor sample app`

## API Documentation

For detailed API documentation including all available endpoints, request/response formats, and examples, please refer to [API_DOCUMENTATION.md](docs/API_DOCUMENTATION.md).

## Getting Started

### Prerequisites

- JDK 11 or higher
- MongoDB instance running (default: `localhost:27017`)
- Gradle (or use the included Gradle wrapper)

### Building the Project

```bash
./gradlew build
```

### Running the Service

```bash
./gradlew run
```

Or using the generated JAR:

```bash
java -jar build/libs/api-all.jar
```

### Running Tests

```bash
./gradlew test
```

## Security Features

### Password Hashing

Passwords are stored using salted hash algorithms. Each user has a unique salt, ensuring that even identical passwords result in different hash values.

### Token Security

- **Access Tokens**: Short-lived tokens for API authentication
- **Refresh Tokens**: Long-lived tokens stored in MongoDB for session management
- **Token Validation**: Built-in validation to ensure token integrity and expiration

### Input Validation

The service includes comprehensive input validation:
- Username: 4-20 characters, Latin letters and numbers only
- Password: 8-30 characters, Latin letters, numbers, and special characters
- Email: Standard email format validation
- Full Name: 2-50 characters, letters, spaces, and hyphens

## Integration

This service integrates with the PiedPiper User Data Service for user data operations. The service communicates with the user data service via HTTP requests to perform:
- User creation
- User retrieval
- User updates
- User deletion

## Error Handling

The service uses standardized error responses with HTTP status codes:
- `200 OK`: Successful operation
- `400 Bad Request`: Invalid request format
- `401 Unauthorized`: Authentication failure
- `404 Not Found`: Resource not found
- `409 Conflict`: Validation error or conflict
- `500 Internal Server Error`: Server-side error

## Logging

The service uses Logback for logging with configurable log levels via `logback.xml`.

