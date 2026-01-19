# Quick Start - Testing Your Application

## 1. Start the Application

Open a PowerShell terminal and run:

```powershell
cd "c:\Users\Harsh Gour\Downloads\LibraryAuthApplication\LibraryAuthApplication"
mvn spring-boot:run
```

OR use the JAR file:

```powershell
cd "c:\Users\Harsh Gour\Downloads\LibraryAuthApplication\LibraryAuthApplication\target"
java -jar LibraryAuthApplication-0.0.1-SNAPSHOT.jar
```

**Wait for:** `Started LibraryAuthApplication in X seconds`

---

## 2. Quick Test Commands (Copy & Paste)

### Test A: Signup (New Terminal)

```powershell
$body = @{
    email = "testuser@example.com"
    password = "TestPassword123"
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

### Test B: Login (Get Token)

```powershell
$body = @{
    email = "testuser@example.com"
    password = "TestPassword123"
} | ConvertTo-Json

$response = Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
  -Method POST `
  -Headers @{"Content-Type"="application/json"} `
  -Body $body

$token = ($response.Content | ConvertFrom-Json).accessToken
Write-Host "Token: $token"
$token | Set-Clipboard
```

**Copy the token (automatically copied to clipboard)**

---

### Test C: Check Database (H2 Console)

Open browser and go to:
```
http://localhost:8080/h2-console
```

**Login:**
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: (leave empty)

**Query to see users:**
```sql
SELECT * FROM USERS;
```

---

## 3. All Test Scenarios

### ✅ Success Cases

**Test 1: Valid Signup**
```powershell
$body = @{
    email = "alice@example.com"
    password = "AliceSecret123"
    role = "ADMIN"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: `200 OK - User registered successfully`

**Test 2: Valid Login**
```powershell
$body = @{
    email = "alice@example.com"
    password = "AliceSecret123"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: `200 OK - JSON with accessToken`

---

### ❌ Validation Error Cases

**Test 3: Invalid Email Format**
```powershell
$body = @{
    email = "notanemail"
    password = "ValidPass123"
    role = "MEMBER"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: `400 Bad Request`

**Test 4: Password Too Short**
```powershell
$body = @{
    email = "user@example.com"
    password = "short"
    role = "MEMBER"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: `400 Bad Request`

**Test 5: Invalid Role**
```powershell
$body = @{
    email = "user@example.com"
    password = "ValidPass123"
    role = "SUPERADMIN"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: `400 Bad Request`

---

### 🔐 Login Edge Cases

**Test 6: Wrong Password**
```powershell
$body = @{
    email = "testuser@example.com"
    password = "WrongPassword"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/login" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: `401 Unauthorized`

**Test 7: Duplicate Email**
```powershell
# First attempt
$body = @{
    email = "duplicate@example.com"
    password = "Duplicate123"
    role = "GUEST"
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body

# Second attempt with same email
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body
```
Expected: 
- First: `200 OK`
- Second: `500 Error - Email already registered`

---

## 4. Test All Roles

```powershell
# GUEST Role
$body1 = @{ email = "guest@test.com"; password = "GuestPass123"; role = "GUEST" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body1

# MEMBER Role
$body2 = @{ email = "member@test.com"; password = "MemberPass123"; role = "MEMBER" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body2

# ADMIN Role
$body3 = @{ email = "admin@test.com"; password = "AdminPass123"; role = "ADMIN" } | ConvertTo-Json
Invoke-WebRequest -Uri "http://localhost:8080/api/auth/signup" `
  -Method POST -Headers @{"Content-Type"="application/json"} -Body $body3
```

---

## 5. Database Verification Queries

**View All Users:**
```sql
SELECT * FROM USERS;
```

**View All Roles:**
```sql
SELECT * FROM ROLE;
```

**View User-Role Mapping:**
```sql
SELECT u.EMAIL, r.NAME FROM USERS u 
LEFT JOIN USERS_ROLES ur ON u.ID = ur.USER_ID 
LEFT JOIN ROLE r ON ur.ROLES_ID = r.ID;
```

**Count Users:**
```sql
SELECT COUNT(*) as TOTAL_USERS FROM USERS;
```

---

## 6. Stop the Application

Press `Ctrl + C` in the PowerShell terminal where the app is running.

---

## 7. Verify Project Structure

```
LibraryAuthApplication/
├── src/main/java/
│   └── com/example/LibraryAuthApplication/
│       ├── auth/
│       │   ├── authController.java
│       │   ├── authService.java
│       │   └── DTO/
│       │       ├── loginRequest.java
│       │       ├── signupRequest.java
│       │       └── authResponse.java
│       ├── security/
│       │   ├── SecurityConfig.java
│       │   ├── JwtUtil.java
│       │   └── JwtFilter.java
│       ├── user/
│       │   ├── User.java
│       │   ├── Role.java
│       │   ├── RoleName.java
│       │   ├── UserRepository.java
│       │   └── CustomUserDetailsService.java
│       └── LibraryAuthApplication.java (Main)
├── src/main/resources/
│   └── application.yaml
└── pom.xml
```

---

## 8. Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| Port 8080 already in use | Change port in application.yaml or kill existing process |
| Dependencies not downloading | Run `mvn clean install` first |
| H2 Console not accessible | Check application.yaml has `h2.console.enabled: true` |
| JWT token invalid | Check jwt.secret length in application.yaml |
| Password encoding mismatch | Ensure BCryptPasswordEncoder is used consistently |

---

## 9. Performance Check

While running tests, monitor:

```powershell
# Check CPU usage
Get-Process | Where-Object {$_.Name -eq "java"} | Select-Object CPU, Memory
```

Expected:
- Startup time: < 5 seconds
- Response time: < 200ms
- Memory usage: < 300MB

---

## 10. Next: Advanced Testing with Postman

1. Download [Postman](https://www.postman.com/)
2. Import test collection (create a collection with all endpoints)
3. Set up environment variables for base URL and token
4. Run collection runner for batch testing

**Example Environment Variable:**
```
{
  "base_url": "http://localhost:8080",
  "token": "your_jwt_token_here"
}
```

---

That's it! Your application is ready for enterprise-level use. 🚀

