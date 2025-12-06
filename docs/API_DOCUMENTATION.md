# PiedPiper Authorization Service - API Documentation

## Base URL

All endpoints are prefixed with: `/PiedPiper/api/v1/user`

## Authentication

Most endpoints require JWT authentication. Include the access token in the Authorization header:

```
Authorization: Bearer <access_token>
```

## Common Response Format

All endpoints return responses in the following format:

```json
{
  "status": 200,
  "message": "Success message",
  "data": { ... }
}
```

## Endpoints

### 1. User Registration (Sign Up)

Register a new user in the system.

**Endpoint:** `POST /sign-up`

**Request Body:**

```json
{
  "username": "string",
  "password": "string",
  "email": "string",
  "fullName": "string",
  "role": "USER" | "ADMIN"
}
```

**Field Validation:**
- `username`: Required, 4-20 characters, Latin letters and numbers only
- `password`: Required, 8-30 characters, Latin letters, numbers, and special characters
- `email`: Required, valid email format
- `fullName`: Required, 2-50 characters, letters, spaces, and hyphens
- `role`: Optional, defaults to "USER", must be either "USER" or "ADMIN"

**Success Response:**

- **Status Code:** `200 OK`
- **Response Body:**
```json
{
  "status": 200,
  "message": "User created successfully",
  "data": null
}
```

**Error Responses:**

- **Status Code:** `400 Bad Request`
  - Invalid request format
```json
{
  "status": 400,
  "message": "Invalid data format"
}
```

- **Status Code:** `409 Conflict`
  - Validation error
```json
{
  "status": 409,
  "message": "Username must contain only Latin letters and numbers, 4-20 characters long"
}
```

**Example Request:**

```bash
curl -X POST http://localhost:8080/PiedPiper/api/v1/user/sign-up \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "SecurePass123!",
    "email": "john.doe@example.com",
    "fullName": "John Doe",
    "role": "USER"
  }'
```

---

### 2. User Authentication (Sign In)

Authenticate a user and receive access and refresh tokens.

**Endpoint:** `POST /sign-in`

**Request Body:**

```json
{
  "username": "string",
  "password": "string"
}
```

**Field Requirements:**
- `username`: Required
- `password`: Required

**Success Response:**

- **Status Code:** `200 OK`
- **Response Body:**
```json
{
  "status": 200,
  "message": "Authentication successful",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

**Error Responses:**

- **Status Code:** `400 Bad Request`
  - Invalid request format
```json
{
  "status": 400,
  "message": "Invalid data format"
}
```

- **Status Code:** `401 Unauthorized`
  - Incorrect credentials
```json
{
  "status": 401,
  "message": "Incorrect username or password"
}
```

- **Status Code:** `404 Not Found`
  - User not found
```json
{
  "status": 404,
  "message": "User not found"
}
```

**Example Request:**

```bash
curl -X POST http://localhost:8080/PiedPiper/api/v1/user/sign-in \
  -H "Content-Type: application/json" \
  -d '{
    "username": "johndoe",
    "password": "SecurePass123!"
  }'
```

---

### 3. Refresh Access Token

Refresh an expired access token using a valid refresh token.

**Endpoint:** `POST /refresh-token`

**Request Body:**

```json
{
  "refreshToken": "string"
}
```

**Field Requirements:**
- `refreshToken`: Required, valid refresh token

**Success Response:**

- **Status Code:** `200 OK`
- **Response Body:**
```json
{
  "status": 200,
  "message": "Token refreshed successfully",
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }
}
```

**Error Responses:**

- **Status Code:** `400 Bad Request`
  - Invalid request format
```json
{
  "status": 400,
  "message": "Invalid data format"
}
```

- **Status Code:** `404 Not Found`
  - Refresh token not found or invalid
```json
{
  "status": 404,
  "message": "Refresh token not found"
}
```

- **Status Code:** `500 Internal Server Error`
  - Failed to update refresh token
```json
{
  "status": 500,
  "message": "Failed to update refresh token"
}
```

**Example Request:**

```bash
curl -X POST http://localhost:8080/PiedPiper/api/v1/user/refresh-token \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

---

### 4. Validate Access Token

Validate an access token to check if it's valid and not expired.

**Endpoint:** `POST /validate-access-token`

**Request Body:**

```json
{
  "accessToken": "string"
}
```

**Field Requirements:**
- `accessToken`: Required, JWT access token to validate

**Success Response:**

- **Status Code:** `200 OK`
- **Response Body:**
```json
{
  "status": 200,
  "message": "Token is valid",
  "data": {
    "userID": "507f1f77bcf86cd799439011"
  }
}
```

**Error Responses:**

- **Status Code:** `400 Bad Request`
  - Invalid request format
```json
{
  "status": 400,
  "message": "Invalid data format"
}
```

- **Status Code:** `404 Not Found`
  - Token is invalid or expired
```json
{
  "status": 404,
  "message": "Token is invalid or expired"
}
```

**Example Request:**

```bash
curl -X POST http://localhost:8080/PiedPiper/api/v1/user/validate-access-token \
  -H "Content-Type: application/json" \
  -d '{
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
  }'
```

---

### 5. Database Connection Test

Test the connection to the MongoDB database.

**Endpoint:** `GET /test/db-connection`

**Authentication:** Not required

**Success Response:**

- **Status Code:** `200 OK`
- **Response Body:**
```json
{
  "status": 200,
  "message": "Successfully connected to MongoDB. DB: PiedPiperBase",
  "data": ["users", "refreshTokens"]
}
```

**Error Response:**

- **Status Code:** `500 Internal Server Error`
  - Database connection failed
```json
{
  "status": 300,
  "message": "DB connection failed: Connection refused",
  "data": null
}
```

**Example Request:**

```bash
curl -X GET http://localhost:8080/PiedPiper/api/v1/user/test/db-connection
```

---

## Data Models

### User Model

```json
{
  "id": "string",
  "username": "string",
  "email": "string",
  "password": "string",
  "salt": "string",
  "fullName": "string",
  "role": "USER" | "ADMIN"
}
```

### AuthResponse

```json
{
  "accessToken": "string",
  "refreshToken": "string"
}
```

### AccessToken Request

```json
{
  "accessToken": "string"
}
```

### RefreshToken Request

```json
{
  "refreshToken": "string"
}
```

## HTTP Status Codes

| Status Code | Description |
|------------|-------------|
| 200 | OK - Request successful |
| 400 | Bad Request - Invalid request format |
| 401 | Unauthorized - Authentication failed |
| 404 | Not Found - Resource not found |
| 409 | Conflict - Validation error or conflict |
| 500 | Internal Server Error - Server-side error |

## Error Handling

All error responses follow a consistent format:

```json
{
  "status": <http_status_code>,
  "message": "<error_message>",
  "data": null
}
```

## Token Usage

### Access Token
- Short-lived token for API authentication
- Include in the `Authorization` header: `Authorization: Bearer <access_token>`
- Used to authenticate requests to protected endpoints

### Refresh Token
- Long-lived token stored in the database
- Used to obtain new access tokens when the current one expires
- Should be stored securely on the client side

## Best Practices

1. **Token Storage**: Store refresh tokens securely (e.g., HTTP-only cookies)
2. **Token Refresh**: Implement automatic token refresh before expiration
3. **Error Handling**: Always check the `status` field in responses
4. **Password Security**: Never send passwords in plain text after initial registration
5. **Input Validation**: Validate all inputs on the client side before sending requests

## Rate Limiting

Currently, the service does not implement rate limiting. Consider implementing rate limiting in production environments to prevent abuse.

## Security Considerations

1. **HTTPS**: Always use HTTPS in production to encrypt data in transit
2. **Token Expiration**: Access tokens should have short expiration times
3. **Password Policy**: Enforce strong password policies
4. **JWT Secret**: Use a strong, randomly generated JWT secret in production
5. **Database Security**: Secure MongoDB access and use authentication

