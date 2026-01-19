# Testing Guide - Library Authentication Application

## Step 1: Build & Run the Application

### Build the Project
```bash
cd c:\Users\Harsh Gour\Downloads\LibraryAuthApplication\LibraryAuthApplication
mvn clean package -DskipTests
```

### Run the Application
```bash
mvn spring-boot:run
```

Or after building:
```bash
java -jar target/LibraryAuthApplication-0.0.1-SNAPSHOT.jar
```

**Expected Output:**
```
Started LibraryAuthApplication in X.XXX seconds (process running for X.XXX)
```

The application will start on **http://localhost:8080**

---

## Step 2: Test Using PowerShell/Curl

### Test 1: User Signup (Valid Data)

```powershell
$body = @{
    email = "john@example.com"
    password = "SecurePassword123"
    role = "MEMBER"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Expected Response:**
```
StatusCode        : 200
StatusDescription : OK
Content           : User registered successfully
```

### Test 2: User Login (Valid Credentials)

```powershell
$body = @{
    email = "john@example.com"
    password = "SecurePassword123"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Expected Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwicm9sZXMiOlsiUk9MRV9NRU1CRVIiXSwiaWF0IjoxNjc0MTIzNDU2LCJleHAiOjE2NzQxMjQzNTZ9.aBcDeFgHiJkLmNoPqRsTuVwXyZ..."
}
```

### Test 3: Validation - Invalid Email

```powershell
$body = @{
    email = "invalid-email"
    password = "SecurePassword123"
    role = "MEMBER"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Expected Response:** 400 Bad Request (Email validation fails)

### Test 4: Validation - Short Password

```powershell
$body = @{
    email = "user@example.com"
    password = "short"
    role = "MEMBER"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Expected Response:** 400 Bad Request (Password too short)

### Test 5: Validation - Invalid Role

```powershell
$body = @{
    email = "user@example.com"
    password = "SecurePassword123"
    role = "SUPERADMIN"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Expected Response:** 400 Bad Request (Invalid role)

### Test 6: Duplicate Email Registration

```powershell
# First signup
$body = @{
    email = "duplicate@example.com"
    password = "SecurePassword123"
    role = "GUEST"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body

# Second signup with same email
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Expected Response:** 500 Error (Email already registered)

---

## Step 3: Test Using Postman

### Setup Postman

1. Download and install [Postman](https://www.postman.com/downloads/)
2. Create a new Workspace

### Test Collection

#### Request 1: Signup

- **Method:** POST
- **URL:** `http://localhost:8080/api/auth/signup`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (raw JSON):**
```json
{
  "email": "alice@example.com",
  "password": "AliceSecure2024",
  "role": "ADMIN"
}
```

#### Request 2: Login

- **Method:** POST
- **URL:** `http://localhost:8080/api/auth/login`
- **Headers:** 
  - `Content-Type: application/json`
- **Body (raw JSON):**
```json
{
  "email": "alice@example.com",
  "password": "AliceSecure2024"
}
```

- **Save the returned token for next tests**

#### Request 3: Test with JWT Token (Secured Endpoint)

- **Method:** GET
- **URL:** `http://localhost:8080/api/admin/test` (or any secured endpoint)
- **Headers:**
  - `Authorization: Bearer <paste_your_token_here>`
  - `Content-Type: application/json`

---

## Step 4: Comprehensive Test Scenarios

### Scenario 1: Complete User Journey

| Step | Action | Expected Result |
|------|--------|-----------------|
| 1 | Signup with MEMBER role | 200 OK, User registered |
| 2 | Login with same credentials | 200 OK, JWT token received |
| 3 | Use token in Authorization header | Request accepted with token |
| 4 | Try admin endpoint with MEMBER token | 403 Forbidden (insufficient role) |

### Scenario 2: Signup Validation Tests

| Test | Input | Expected Result |
|------|-------|-----------------|
| Valid Signup | email, 8+ char password, valid role | 200 OK |
| Empty Email | email: "" | 400 Bad Request |
| Invalid Email | email: "notanemail" | 400 Bad Request |
| Short Password | password: "short" | 400 Bad Request |
| Empty Password | password: "" | 400 Bad Request |
| Invalid Role | role: "SUPERADMIN" | 400 Bad Request |
| Empty Role | role: "" | 400 Bad Request |

### Scenario 3: Login Validation Tests

| Test | Input | Expected Result |
|------|-------|-----------------|
| Valid Login | correct email & password | 200 OK + JWT |
| Wrong Password | correct email, wrong password | 401 Unauthorized |
| Non-existent User | unregistered email | 500 Error |
| Empty Email | email: "" | 400 Bad Request |
| Invalid Email | email: "notanemail" | 400 Bad Request |

---

## Step 5: Check Database

### Access H2 Console

1. Open browser: **http://localhost:8080/h2-console**
2. **JDBC URL:** `jdbc:h2:mem:testdb`
3. **Username:** `sa`
4. **Password:** (leave empty)
5. Click **Connect**

### SQL Queries to Check Data

#### View all Users
```sql
SELECT * FROM USERS;
```

#### View all Roles
```sql
SELECT * FROM ROLE;
```

#### View User-Role Mapping
```sql
SELECT u.ID, u.EMAIL, r.NAME 
FROM USERS u 
LEFT JOIN USERS_ROLES ur ON u.ID = ur.USER_ID 
LEFT JOIN ROLE r ON ur.ROLES_ID = r.ID;
```

#### Check User Details
```sql
SELECT * FROM USERS WHERE EMAIL = 'john@example.com';
```

---

## Step 6: Verify JWT Token Contents

### Decode JWT Token

Use an online JWT decoder: https://jwt.io/

1. Copy the `accessToken` from login response
2. Paste in JWT.io decoder
3. You'll see:
   - **Header:** Algorithm (HS256)
   - **Payload:** email, roles, issued time, expiration time
   - **Signature:** Verification key

**Sample Decoded Payload:**
```json
{
  "sub": "john@example.com",
  "roles": ["ROLE_MEMBER"],
  "iat": 1674123456,
  "exp": 1674124356
}
```

---

## Step 7: Test Token Expiration

### Create an Expired Token Test

1. Login and get a token
2. Wait or modify system time to simulate expiration
3. Try using the token
4. Expected: 401 Unauthorized or token validation error

**Alternative:** Modify token expiration in `application.yaml`:
```yaml
jwt:
  expiration: 1000  # 1 second (for quick testing)
```

---

## Step 8: Load Testing (Optional)

### Using Apache JMeter

```bash
# Install Apache JMeter
# Create a test plan with:
# - Signup endpoint
# - Login endpoint
# - Multiple concurrent users
# - Different scenarios
```

### Using Postman Collection Runner

1. Create a Postman Collection with all tests
2. Use Collection Runner for batch testing
3. Set iterations and concurrency

---

## Step 9: Security Testing

### Test 1: CSRF Protection
- Verify CSRF is disabled for API (expected for stateless API)

### Test 2: Password Encoding
```sql
-- Check if password is hashed (never plaintext)
SELECT EMAIL, PASSWORD FROM USERS;
-- Password should look like: $2a$10$...
```

### Test 3: SQL Injection
```powershell
$body = @{
    email = "' OR '1'='1"
    password = "password"
    role = "MEMBER"
} | ConvertTo-Json

# Should be rejected by validation
```

### Test 4: Token Tampering
1. Get a valid token
2. Modify any character in the token
3. Try using the modified token
4. Expected: 401 Unauthorized

---

## Step 10: Complete Testing Checklist

### Authentication Tests
- [ ] Signup with valid data
- [ ] Signup with invalid email
- [ ] Signup with short password
- [ ] Signup with invalid role
- [ ] Signup with duplicate email
- [ ] Login with correct credentials
- [ ] Login with wrong password
- [ ] Login with non-existent user
- [ ] Login with invalid email

### Authorization Tests
- [ ] GUEST role can access public endpoints
- [ ] MEMBER role can access appropriate endpoints
- [ ] ADMIN role can access admin endpoints
- [ ] Non-ADMIN cannot access admin endpoints

### Token Tests
- [ ] Token is returned on successful login
- [ ] Token can be used in Authorization header
- [ ] Expired token is rejected
- [ ] Tampered token is rejected
- [ ] Missing token is rejected
- [ ] Invalid token is rejected

### Data Persistence Tests
- [ ] User data saved to database
- [ ] Password is hashed
- [ ] Role is correctly assigned
- [ ] Email uniqueness enforced

### Validation Tests
- [ ] Email format validated
- [ ] Password length validated
- [ ] Role enum validated
- [ ] Required fields validated

---

## Troubleshooting

### Issue: Application won't start
```bash
# Check if port 8080 is already in use
netstat -ano | findstr :8080
# Kill the process if needed
taskkill /PID <PID> /F
```

### Issue: Database connection error
- Verify H2 dependency is in pom.xml
- Check application.yaml datasource configuration
- Ensure JPA/Hibernate auto-configuration is working

### Issue: JWT token validation fails
- Check jwt.secret length in application.yaml (must be >= 256 bits)
- Verify token hasn't expired
- Ensure Authorization header format is correct: `Bearer <token>`

### Issue: 403 Forbidden on admin endpoints
- Verify user has ADMIN role
- Check role is correctly saved in database
- Verify SecurityConfig allows access for that role

---

## Performance Metrics to Monitor

While running tests, monitor:
- **Response Time:** Should be < 200ms for signup/login
- **CPU Usage:** Should remain below 50%
- **Memory Usage:** Should remain stable
- **Database Connections:** Should not exceed pool size

---

## Next Steps After Testing

Once all tests pass:
1. ✅ Add integration tests with TestNG/JUnit
2. ✅ Add refresh token mechanism
3. ✅ Implement logout with token blacklist
4. ✅ Add rate limiting on auth endpoints
5. ✅ Add audit logging
6. ✅ Deploy to production server
7. ✅ Set up monitoring and alerting

