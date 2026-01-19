# Key Files Overview - Enterprise Authentication System

## Core Entity Classes

### 1. User.java (Entity)
- Represents application user
- Fields: id, email, password, roles
- Relationships: ManyToMany with Role
- Lombok: Generates getters, setters, constructors, builder

### 2. Role.java (Entity)
- Represents user role
- Fields: id, name (RoleName enum)
- Relationships: ManyToMany with User
- Lombok: Generates getters, setters, constructors, builder

### 3. RoleName.java (Enum)
- Defines available roles: ROLE_GUEST, ROLE_MEMBER, ROLE_ADMIN
- Used for role-based access control

## Data Access Layer

### UserRepository.java (JpaRepository)
- Interface for User database operations
- Custom method: findByEmail(String email) - for authentication lookup

## Service Layer

### authService.java (Service)
Handles authentication business logic:
- **signup()** - Registers new users with role assignment and password encoding
- **login()** - Authenticates users and generates JWT tokens

## Controller Layer

### authController.java (RestController)
REST endpoints for authentication:
- **POST /api/auth/signup** - User registration
- **POST /api/auth/login** - User login and token generation
- Validates input with @Valid
- Returns ResponseEntity for proper HTTP responses

## Data Transfer Objects (DTOs)

### signupRequest.java (Record)
- Fields: email, password, role
- Validations:
  - @Email - Valid email format
  - @Size(min=8, max=100) - Password length
  - @Pattern(GUEST|MEMBER|ADMIN) - Valid role

### loginRequest.java (Record)
- Fields: email, password
- Validations:
  - @Email - Valid email format
  - @Size(min=6, max=100) - Password length

### authResponse.java (Record)
- Fields: accessToken
- Response payload for successful login

## Security Layer

### SecurityConfig.java (Configuration)
Spring Security configuration:
- PasswordEncoder: BCrypt
- AuthenticationManager: Standard configuration
- SecurityFilterChain:
  - CSRF disabled (for stateless API)
  - Session policy: STATELESS
  - Public endpoints: /api/auth/**
  - Admin endpoints: /api/admin/** (requires ADMIN role)
  - JWT filter: Validates tokens on all requests

### JwtUtil.java (Component)
JWT token operations:
- generateToken() - Creates signed JWT with email and roles
- extractClaims() - Parses and validates tokens
- validateToken() - Checks token validity
- Configuration injected from application.yaml

### JwtFilter.java (Filter)
Servlet filter for JWT authentication:
- Intercepts requests and extracts Bearer tokens
- Validates tokens using JwtUtil
- Sets SecurityContext with user authorities
- Runs before UsernamePasswordAuthenticationFilter

### CustomUserDetailsService.java (Service)
Spring Security UserDetailsService implementation:
- loadUserByUsername() - Loads user by email
- Converts User entity to SecurityUser with authorities
- Used by AuthenticationManager for credential validation

## Configuration Files

### application.yaml
- H2 database configuration (in-memory)
- JPA/Hibernate settings (ddl-auto: update)
- JWT properties:
  - secret: Signing key (must be >= 256 bits)
  - expiration: Token TTL (default: 15 minutes)
- Logging levels

### pom.xml
Key dependencies:
- spring-boot-starter-security
- spring-boot-starter-data-jpa
- spring-boot-starter-validation
- jjwt-api, jjwt-impl, jjwt-jackson (JWT)
- h2database (Development)
- lombok (Code generation)

## Authentication Flow

### Signup Flow
1. Client POSTs credentials to /api/auth/signup
2. Validation checks (email format, password length, role validity)
3. Check if email already registered
4. Hash password with BCrypt
5. Create Role entity with specified role name
6. Create User entity with hashed password
7. Save to database
8. Return success message

### Login Flow
1. Client POSTs credentials to /api/auth/login
2. Validation checks
3. AuthenticationManager authenticates using UsernamePasswordAuthenticationToken
4. CustomUserDetailsService loads user by email
5. BCrypt verifies password
6. JwtUtil generates JWT token with email and roles as claims
7. Return authResponse with accessToken

### Secured Request Flow
1. Client sends request with header: "Authorization: Bearer <token>"
2. JwtFilter intercepts request
3. Extracts token from Authorization header
4. JwtUtil validates token signature and expiration
5. Extracts claims (email, roles)
6. Sets SecurityContext with authenticated user
7. Request proceeds to secured endpoint
8. Endpoint checks role authorities (@PreAuthorize if added)

## Technical Highlights

✅ **Stateless Authentication** - No session storage, scalable
✅ **Role-Based Authorization** - Fine-grained access control
✅ **Enterprise Validation** - Input validation on all DTOs
✅ **Password Security** - BCrypt hashing with no plaintext
✅ **Token Expiration** - Configurable TTL for tokens
✅ **Exception Handling** - Proper error handling for JWT operations
✅ **Clean Architecture** - Separation of concerns (controller → service → repository)
✅ **Spring Best Practices** - Dependency injection, annotations, configuration properties

## Error Scenarios Handled

| Scenario | Handler | Response |
|----------|---------|----------|
| Invalid email format | @Email validation | 400 Bad Request |
| Password too short | @Size validation | 400 Bad Request |
| Invalid role | @Pattern validation | 400 Bad Request |
| Email already registered | authService check | 500 Internal Server Error* |
| Invalid JWT | JwtUtil.validateToken | Unauthenticated |
| Expired JWT | JwtFilter parsing | Unauthenticated |
| Missing roles | CustomUserDetailsService | Unauthorized |

*Note: Should be changed to throw proper HttpStatus.CONFLICT (409)

## Performance Considerations

- **In-Memory Database**: Perfect for development/testing
- **Eager Fetch**: User-Role relationship uses EAGER loading
- **Token Caching**: Consider caching user details after authentication
- **Database Indexing**: Email column has unique constraint for fast lookups

---
This architecture provides a solid foundation for enterprise-grade authentication with room for enhancements.
