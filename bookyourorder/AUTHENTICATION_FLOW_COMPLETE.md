## Complete Authentication Flow - Input/Output Cases

---

# 🔄 COMPLETE AUTHENTICATION FLOW

```
┌─────────────────────────────────────────────────────────────────┐
│                    USER AUTHENTICATION FLOW                      │
└─────────────────────────────────────────────────────────────────┘

    ┌──────────────────┐
    │  User enters     │
    │  phone number    │
    └────────┬─────────┘
             │
             ▼
    ┌──────────────────────────────┐
    │  POST /api/auth/send-otp     │
    │  (Validate & Generate OTP)   │
    └────────┬─────────────────────┘
             │
         ┌───┴───┐
         │       │
         ▼       ▼
    SUCCESS   FAILURE
    (200)     (400/500)
         │       │
         └───┬───┘
             ▼
    ┌──────────────────────────────┐
    │  Receive OTP via SMS/Log      │
    │  (In Dev: Check Console)      │
    └────────┬─────────────────────┘
             │
             ▼
    ┌──────────────────────────────┐
    │  User enters phone & OTP      │
    └────────┬─────────────────────┘
             │
             ▼
    ┌──────────────────────────────┐
    │  POST /api/auth/verify-otp   │
    │  (Verify & Create User)      │
    └────────┬─────────────────────┘
             │
         ┌───┴───┐
         │       │
         ▼       ▼
    SUCCESS   FAILURE
    (200)     (400/401/500)
    (Token)   (Invalid/Expired)
         │       │
         └───┬───┘
             ▼
    ┌──────────────────────────────┐
    │  User Logged In / Registered │
    │  Token Received              │
    └──────────────────────────────┘
```

---

# 📊 STEP 1: SEND OTP

## Success Case 1: Valid Phone Number

### INPUT
```json
{
  "phoneNumber": "9876543210"
}
```

### PROCESS
1. ✓ Phone number passes validation (6-9 start, 10 digits, only numbers)
2. ✓ Generate 6-digit OTP: `345678`
3. ✓ Save OTP in database with 10-minute expiry
4. ✓ Log OTP for testing: `Test OTP for 9876543210: 345678`
5. ✓ In production: Send SMS to phone

### OUTPUT (HTTP 200 OK)
```json
{
  "success": true,
  "message": "OTP sent successfully to 9876543210",
  "token": null,
  "user": null
}
```

### Database Entry
```
OTP_LOGS table:
┌─────┬───────────────┬────────┬─────────┬──────────────────┬──────────────────────┬─────────┐
│ id  │ phoneNumber   │ otp    │ isUsed  │ createdAt        │ expiresAt            │ usedAt  │
├─────┼───────────────┼────────┼─────────┼──────────────────┼──────────────────────┼─────────┤
│ 1   │ 9876543210    │ 345678 │ false   │ 2026-01-30 10:00 │ 2026-01-30 10:10    │ null    │
└─────┴───────────────┴────────┴─────────┴──────────────────┴──────────────────────┴─────────┘
```

---

## Failure Cases: SEND OTP

### Failure Case 1: Empty Phone Number

#### INPUT
```json
{
  "phoneNumber": ""
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number is required"
  ]
}
```

---

### Failure Case 2: Null Phone Number

#### INPUT
```json
{
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number is required"
  ]
}
```

---

### Failure Case 3: Phone with Letters/Special Characters

#### INPUT
```json
{
  "phoneNumber": "9876543@10"
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must contain only digits"
  ]
}
```

---

### Failure Case 4: Phone Too Short

#### INPUT
```json
{
  "phoneNumber": "987654321"
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must be exactly 10 digits"
  ]
}
```

---

### Failure Case 5: Phone Too Long

#### INPUT
```json
{
  "phoneNumber": "98765432109"
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must be exactly 10 digits"
  ]
}
```

---

### Failure Case 6: Invalid First Digit

#### INPUT
```json
{
  "phoneNumber": "5876543210"
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must start with 6, 7, 8, or 9"
  ]
}
```

---

### Failure Case 7: Database Error (Rare)

#### INPUT
```json
{
  "phoneNumber": "9876543210"
}
```

#### PROCESS
- Phone validation passes ✓
- OTP generated ✓
- Database connection fails ✗

#### OUTPUT (HTTP 500 Internal Server Error)
```json
{
  "status": 500,
  "message": "Failed to send OTP. Please try again.",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/send-otp",
  "errors": null
}
```

---

# 📊 STEP 2: VERIFY OTP

## Success Case: Valid OTP

### INPUT
```json
{
  "phoneNumber": "9876543210",
  "otp": "345678"
}
```

### PROCESS
1. ✓ Phone & OTP format validation passes
2. ✓ Find OTP in database: `345678` for `9876543210`
3. ✓ OTP found and not used yet (isUsed = false)
4. ✓ Check expiry: Current time < expiresAt
5. ✓ Mark OTP as used: isUsed = true, usedAt = now
6. ✓ Check if user exists with this phone
7. ✓ User EXISTS → Update lastLogin, keep same user
   OR User DOESN'T EXIST → Create new user
8. ✓ Generate token: `token_<userId>_<timestamp>`

### OUTPUT (HTTP 200 OK)
```json
{
  "success": true,
  "message": "Login successful",
  "token": "token_1_1706601930123",
  "user": {
    "id": 1,
    "phoneNumber": "9876543210",
    "name": "User_9876543210",
    "email": null
  }
}
```

### Database Updates

#### OTP_LOGS table (OTP marked as used)
```
┌─────┬───────────────┬────────┬─────────┬──────────────────┬──────────────────────┬──────────────────┐
│ id  │ phoneNumber   │ otp    │ isUsed  │ createdAt        │ expiresAt            │ usedAt           │
├─────┼───────────────┼────────┼─────────┼──────────────────┼──────────────────────┼──────────────────┤
│ 1   │ 9876543210    │ 345678 │ true    │ 2026-01-30 10:00 │ 2026-01-30 10:10    │ 2026-01-30 10:05 │
└─────┴───────────────┴────────┴─────────┴──────────────────┴──────────────────────┴──────────────────┘
```

#### USERS table (New user created)
```
┌─────┬───────────────┬──────────────────┬───────┬──────────┬──────────────────────┬──────────────────────┐
│ id  │ phoneNumber   │ name             │ email │ isActive │ createdAt            │ updatedAt            │
├─────┼───────────────┼──────────────────┼───────┼──────────┼──────────────────────┼──────────────────────┤
│ 1   │ 9876543210    │ User_9876543210  │ null  │ true     │ 2026-01-30 10:05    │ 2026-01-30 10:05    │
└─────┴───────────────┴──────────────────┴───────┴──────────┴──────────────────────┴──────────────────────┘
```

---

## Failure Cases: VERIFY OTP

### Failure Case 1: Empty Phone Number

#### INPUT
```json
{
  "phoneNumber": "",
  "otp": "345678"
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "phoneNumber: Phone number is required"
  ]
}
```

---

### Failure Case 2: Invalid OTP Format

#### INPUT
```json
{
  "phoneNumber": "9876543210",
  "otp": "34567"
}
```

#### OUTPUT (HTTP 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:00:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP must be exactly 6 digits"
  ]
}
```

---

### Failure Case 3: OTP Not Found / Wrong OTP

#### INPUT
```json
{
  "phoneNumber": "9876543210",
  "otp": "999999"
}
```

#### PROCESS
- Validation passes ✓
- Search database for OTP `999999` for phone `9876543210`
- OTP not found OR OTP already used
- Throw exception

#### OUTPUT (HTTP 401 Unauthorized)
```json
{
  "status": 401,
  "message": "Invalid OTP provided",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

---

### Failure Case 4: OTP Expired

#### INPUT
```json
{
  "phoneNumber": "9876543210",
  "otp": "345678"
}
```

#### PROCESS
- Validation passes ✓
- OTP found in database ✓
- Check current time > expiresAt
- OTP expired! (More than 10 minutes old)

#### OUTPUT (HTTP 401 Unauthorized)
```json
{
  "status": 401,
  "message": "OTP has expired. Please request a new OTP.",
  "timestamp": "2026-01-30T10:15:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

**Solution:** User must call `/send-otp` again to get a new OTP

---

### Failure Case 5: OTP Already Used

#### INPUT
```json
{
  "phoneNumber": "9876543210",
  "otp": "345678"
}
```

#### PROCESS
- Validation passes ✓
- OTP found: `345678`
- Check isUsed = true (already verified once)
- Cannot reuse OTP

#### OUTPUT (HTTP 401 Unauthorized)
```json
{
  "status": 401,
  "message": "Invalid OTP provided",
  "timestamp": "2026-01-30T10:10:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

**Solution:** User must request a new OTP via `/send-otp`

---

### Failure Case 6: Database Error

#### INPUT
```json
{
  "phoneNumber": "9876543210",
  "otp": "345678"
}
```

#### PROCESS
- Validation passes ✓
- OTP found ✓
- Not expired ✓
- Database connection fails when saving user

#### OUTPUT (HTTP 500 Internal Server Error)
```json
{
  "status": 500,
  "message": "Failed to verify OTP. Please try again.",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

---

# 🎯 COMPLETE USER JOURNEY EXAMPLE

### Timeline of Events

```
Time: 10:00:00 AM
──────────────────────────────────────────────────────────────

User Action:
  POST /api/auth/send-otp
  Body: { "phoneNumber": "9876543210" }

Server Response (200 OK):
  {
    "success": true,
    "message": "OTP sent successfully to 9876543210"
  }

Database:
  OTP_LOGS INSERT:
    - id: 1
    - phoneNumber: 9876543210
    - otp: 345678
    - isUsed: false
    - createdAt: 2026-01-30 10:00:00
    - expiresAt: 2026-01-30 10:10:00

Console Log:
  "Test OTP for 9876543210: 345678"

──────────────────────────────────────────────────────────────

Time: 10:05:15 AM (5 minutes later)
──────────────────────────────────────────────────────────────

User Action:
  POST /api/auth/verify-otp
  Body: {
    "phoneNumber": "9876543210",
    "otp": "345678"
  }

Server Process:
  ✓ Validation OK
  ✓ OTP Found
  ✓ Not Expired (10:05 < 10:10)
  ✓ Not Used Yet
  ✓ User Doesn't Exist → Create New User

Server Response (200 OK):
  {
    "success": true,
    "message": "Login successful",
    "token": "token_1_1706601515000",
    "user": {
      "id": 1,
      "phoneNumber": "9876543210",
      "name": "User_9876543210",
      "email": null
    }
  }

Database Updates:
  OTP_LOGS UPDATE:
    - isUsed: true
    - usedAt: 2026-01-30 10:05:15

  USERS INSERT:
    - id: 1
    - phoneNumber: 9876543210
    - name: User_9876543210
    - isActive: true
    - createdAt: 2026-01-30 10:05:15

──────────────────────────────────────────────────────────────

User Has Token Now:
  Token: "token_1_1706601515000"
  
  Use this token for:
  - Future API calls (Header: Authorization: Bearer token_...)
  - Session management
  - User identification

──────────────────────────────────────────────────────────────
```

---

# 📋 VALIDATION RULES SUMMARY

## Phone Number Validation

| Field | Validation Rule | Valid Example | Invalid Example |
|-------|-----------------|----------------|-----------------|
| **Required** | Cannot be empty | `"9876543210"` | `""` |
| **Length** | Exactly 10 digits | `"9876543210"` | `"987654321"` (9 digits) |
| **Characters** | Only digits 0-9 | `"9876543210"` | `"987654321a"` (has letter) |
| **First Digit** | Must be 6, 7, 8, or 9 | `"9876543210"` | `"5876543210"` (starts with 5) |

## OTP Validation

| Field | Validation Rule | Valid Example | Invalid Example |
|-------|-----------------|----------------|-----------------|
| **Required** | Cannot be empty | `"345678"` | `""` |
| **Length** | Exactly 6 digits | `"345678"` | `"34567"` (5 digits) |
| **Characters** | Only digits 0-9 | `"345678"` | `"34567a"` (has letter) |
| **Format** | Random 6-digit number | `"000000"` to `"999999"` | Non-numeric values |

---

# 🔐 Security Notes

1. **OTP Expiry**: 10 minutes maximum
2. **OTP Reuse**: Once used, cannot be reused
3. **OTP Uniqueness**: New OTP generated per request
4. **Token Format**: `token_<userId>_<timestamp>`
   - In production, use JWT (JSON Web Token)
5. **Phone Validation**: Indian phone numbers (starts with 6-9)
6. **Rate Limiting**: Not implemented yet (recommended for production)
