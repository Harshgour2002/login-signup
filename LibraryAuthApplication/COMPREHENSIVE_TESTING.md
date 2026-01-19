# Complete Testing Guide - LibraryAuthApplication

## 📋 Table of Contents
1. [Setup & Running](#setup--running)
2. [Testing Endpoints](#testing-endpoints)
3. [Test Scenarios](#test-scenarios)
4. [Database Verification](#database-verification)
5. [Advanced Testing](#advanced-testing)
6. [Troubleshooting](#troubleshooting)

---

## Setup & Running

### Prerequisites
- Java 21 installed
- Maven 3.9+ installed
- Port 8080 available

### Step 1: Start Application (Terminal 1)

```powershell
cd "c:\Users\Harsh Gour\Downloads\LibraryAuthApplication\LibraryAuthApplication"
mvn spring-boot:run
```

**Wait for this output:**
```
Started LibraryAuthApplication in X.XXX seconds
```

### Step 2: Open New Terminal (Terminal 2)

Use this for testing commands.

---

## Testing Endpoints

### Endpoint 1: User Signup
- **URL:** `POST http://localhost:8080/api/auth/signup`
- **Content-Type:** `application/json`
- **Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123",
  "role": "MEMBER"
}
```
- **Success Response:** 200 OK - "User registered successfully"
- **Validation Errors:** 400 Bad Request

---

### Endpoint 2: User Login
- **URL:** `POST http://localhost:8080/api/auth/login`
- **Content-Type:** `application/json`
- **Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123"
}
```
- **Success Response:** 200 OK
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIiwicm9sZXMiOlsiUk9MRV9NRU1CRVIiXSwiaWF0IjoxNjc0MTIzNDU2LCJleHAiOjE2NzQxMjQzNTZ9...."
}
```

---

## Test Scenarios

### Scenario 1: Complete Signup → Login → Database Verification

**Step 1: Signup with MEMBER role**

Terminal 2:
```powershell
$body = @{
    email = "john.doe@example.com"
    password = "JohnPassword123"
    role = "MEMBER"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body

Write-Host $response.Content
```

**Expected Output:**
```
User registered successfully
```

---

**Step 2: Login to get JWT token**

```powershell
$body = @{
    email = "john.doe@example.com"
    password = "JohnPassword123"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body

$responseJson = $response.Content | ConvertFrom-Json
$token = $responseJson.accessToken
Write-Host "JWT Token:"
Write-Host $token
```

**Expected Output:**
```
JWT Token:
eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJqb2huLmRvZUBleGFtcGxlLmNvbSIsInJvbGVzIjpbIlJPTEVfTUVNQkVSIl0sImlhdCI6...
```

---

**Step 3: Verify in H2 Database**

Open browser: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (empty)
- Click: **Connect**

Run SQL:
```sql
SELECT * FROM USERS;
```

**Expected Output:**
| ID | EMAIL | PASSWORD | 
|----|-------|----------|
| 1 | john.doe@example.com | $2a$10$... (hashed) |

**Query user roles:**
```sql
SELECT u.ID, u.EMAIL, r.NAME 
FROM USERS u 
LEFT JOIN USERS_ROLES ur ON u.ID = ur.USER_ID 
LEFT JOIN ROLE r ON ur.ROLES_ID = r.ID 
WHERE u.EMAIL = 'john.doe@example.com';
```

**Expected Output:**
| ID | EMAIL | NAME |
|----|-------|------|
| 1 | john.doe@example.com | ROLE_MEMBER |

---

### Scenario 2: Test All Roles

**Create GUEST user:**
```powershell
$body = @{
    email = "guest.user@example.com"
    password = "GuestPass123"
    role = "GUEST"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Create ADMIN user:**
```powershell
$body = @{
    email = "admin.user@example.com"
    password = "AdminPass123"
    role = "ADMIN"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body
```

**Verify in database:**
```sql
SELECT u.EMAIL, r.NAME FROM USERS u 
LEFT JOIN USERS_ROLES ur ON u.ID = ur.USER_ID 
LEFT JOIN ROLE r ON ur.ROLES_ID = r.ID 
ORDER BY u.EMAIL;
```

**Expected Roles:**
- guest.user@example.com → ROLE_GUEST
- john.doe@example.com → ROLE_MEMBER  
- admin.user@example.com → ROLE_ADMIN

---

### Scenario 3: Validation Tests

#### Test 3A: Invalid Email Format

```powershell
$body = @{
    email = "invalid-email"
    password = "ValidPass123"
    role = "MEMBER"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body `
  -ErrorAction SilentlyContinue

Write-Host "Status: $($response.StatusCode)"
```

**Expected Result:** `400 Bad Request`

---

#### Test 3B: Password Too Short

```powershell
$body = @{
    email = "test@example.com"
    password = "short"
    role = "MEMBER"
} | ConvertTo-Json

try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
      -Method POST `
      -Headers @{"Content-Type"="application/json"} `
      -Body $body
} catch {
    Write-Host "Error Status: $($_.Exception.Response.StatusCode)"
}
```

**Expected Result:** `400 Bad Request` (Password must be 8+ characters)

---

#### Test 3C: Invalid Role Value

```powershell
$body = @{
    email = "user@example.com"
    password = "ValidPass123"
    role = "SUPERADMIN"
} | ConvertTo-Json

try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
      -Method POST `
      -Headers @{"Content-Type"="application/json"} `
      -Body $body
} catch {
    Write-Host "Error Status: $($_.Exception.Response.StatusCode)"
}
```

**Expected Result:** `400 Bad Request` (Invalid role - must be GUEST, MEMBER, or ADMIN)

---

### Scenario 4: Authentication Errors

#### Test 4A: Duplicate Email Registration

```powershell
# First signup
$body = @{
    email = "duplicate@example.com"
    password = "DuplicatePass123"
    role = "MEMBER"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body

Write-Host "First signup: SUCCESS"

# Try second signup with same email
try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
      -Method POST `
      -Headers @{"Content-Type"="application/json"} `
      -Body $body
} catch {
    Write-Host "Second signup: ERROR"
    Write-Host "Status: $($_.Exception.Response.StatusCode)"
}
```

**Expected:**
- First: `200 OK`
- Second: `500 Error` (Email already registered)

---

#### Test 4B: Wrong Password Login

```powershell
$body = @{
    email = "john.doe@example.com"
    password = "WrongPassword"
} | ConvertTo-Json

try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
      -Method POST `
      -Headers @{"Content-Type"="application/json"} `
      -Body $body
} catch {
    Write-Host "Login failed with wrong password"
    Write-Host "Status: $($_.Exception.Response.StatusCode)"
}
```

**Expected Result:** `401 Unauthorized`

---

#### Test 4C: Non-existent User Login

```powershell
$body = @{
    email = "nonexistent@example.com"
    password = "SomePassword123"
} | ConvertTo-Json

try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
      -Method POST `
      -Headers @{"Content-Type"="application/json"} `
      -Body $body
} catch {
    Write-Host "Login failed - user not found"
    Write-Host "Status: $($_.Exception.Response.StatusCode)"
}
```

**Expected Result:** `500 Error` (User not found)

---

## Database Verification

### H2 Console Access

**URL:** `http://localhost:8080/h2-console`

**Credentials:**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave blank)

### Important Queries

**1. View all users:**
```sql
SELECT ID, EMAIL, PASSWORD FROM USERS ORDER BY ID;
```

**2. Verify password is hashed (BCrypt):**
```sql
SELECT EMAIL, LENGTH(PASSWORD) as PASSWORD_LENGTH FROM USERS;
```
Expected: All passwords start with `$2a$10$` and are 60+ characters

**3. View complete user with roles:**
```sql
SELECT u.ID, u.EMAIL, r.NAME, u.PASSWORD 
FROM USERS u 
LEFT JOIN USERS_ROLES ur ON u.ID = ur.USER_ID 
LEFT JOIN ROLE r ON ur.ROLES_ID = r.ID 
ORDER BY u.ID;
```

**4. Count total users:**
```sql
SELECT COUNT(*) as TOTAL_USERS FROM USERS;
```

**5. Count users by role:**
```sql
SELECT r.NAME as ROLE, COUNT(u.ID) as USER_COUNT 
FROM USERS u 
LEFT JOIN USERS_ROLES ur ON u.ID = ur.USER_ID 
LEFT JOIN ROLE r ON ur.ROLES_ID = r.ID 
GROUP BY r.NAME;
```

---

## Advanced Testing

### Test JWT Token Content

1. Get a token from login response
2. Visit: `https://jwt.io/`
3. Paste token in the "Encoded" section
4. You'll see decoded payload:

```json
{
  "sub": "user@example.com",     // Subject (email)
  "roles": ["ROLE_MEMBER"],      // User roles
  "iat": 1674123456,             // Issued at
  "exp": 1674124356              // Expiration
}
```

### Test Token Expiration

**Quick expiration test:**

1. Edit `application.yaml`:
```yaml
jwt:
  expiration: 5000  # 5 seconds
```

2. Restart application

3. Test:
```powershell
# Login and get token
$body = @{
    email = "test@example.com"
    password = "TestPass123"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body

$token = ($response.Content | ConvertFrom-Json).accessToken
Write-Host "Token obtained, waiting 6 seconds..."
Start-Sleep -Seconds 6

# Try using expired token
try {
    Invoke-WebRequest -Uri "http://localhost:8080/api/admin/test" `
      -Method GET `
      -Headers @{"Authorization"="Bearer $token"} `
      -ContentType "application/json"
} catch {
    Write-Host "Token expired - request rejected"
    Write-Host "Status: $($_.Exception.Response.StatusCode)"
}
```

---

## Troubleshooting

### Issue 1: Port 8080 Already in Use

**Solution:**
```powershell
# Find process using port 8080
netstat -ano | findstr :8080

# Kill the process
taskkill /PID <PID> /F
```

### Issue 2: Dependencies Not Downloading

**Solution:**
```powershell
mvn clean install -U
```

### Issue 3: Cannot Access H2 Console

**Check in application.yaml:**
```yaml
h2:
  console:
    enabled: true
    path: /h2-console
```

Restart application and try: `http://localhost:8080/h2-console`

### Issue 4: JWT Token Validation Fails

**Check:**
1. JWT secret length (must be ≥ 256 bits)
2. Token hasn't expired (check expiration in `application.yaml`)
3. Authorization header format: `Authorization: Bearer <token>`

### Issue 5: "Email already registered" on first signup

**Cause:** Application crashed before, data persisted in H2
**Solution:** Restart application (in-memory H2 will reset)

---

## Summary Checklist

Use this to verify everything works:

### Signup Tests
- [ ] Signup with valid email and password (8+ chars) → 200 OK
- [ ] Signup with invalid email format → 400 Bad Request
- [ ] Signup with short password (< 8 chars) → 400 Bad Request
- [ ] Signup with invalid role → 400 Bad Request
- [ ] Duplicate email signup → 500 Error
- [ ] All three roles can be registered (GUEST, MEMBER, ADMIN)

### Login Tests
- [ ] Login with correct credentials → 200 OK + JWT token
- [ ] Login with wrong password → 401 Unauthorized
- [ ] Login with non-existent user → 500 Error
- [ ] JWT token contains email and roles in payload
- [ ] Token expiration is set correctly

### Database Tests
- [ ] Users table has data
- [ ] Passwords are hashed (BCrypt format)
- [ ] Role assignments are correct
- [ ] User-Role relationships stored properly

### Security Tests
- [ ] Password stored as hash, never plaintext
- [ ] Token validates on each request
- [ ] Expired tokens are rejected
- [ ] Modified tokens are rejected

---

## Performance Baseline

After all tests, monitor performance:

```powershell
# Check system resources
Get-Process | Where-Object {$_.Name -like "*java*"} | Select-Object Name, CPU, @{Name="Memory(MB)";Expression={[Math]::Round($_.WorkingSet/1MB)}}
```

**Expected:**
- Startup: < 5 seconds
- Response Time: < 200ms
- Memory: < 300MB
- CPU: < 30% during normal operation

---

## Next Steps

Once all tests pass successfully:

1. ✅ Code review
2. ✅ Add integration tests
3. ✅ Add unit tests
4. ✅ Set up CI/CD pipeline
5. ✅ Deploy to staging
6. ✅ Production deployment
7. ✅ Monitor in production

---

**Status:** ✅ READY FOR TESTING & DEPLOYMENT

