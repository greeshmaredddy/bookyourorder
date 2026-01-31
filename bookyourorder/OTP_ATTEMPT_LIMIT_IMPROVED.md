## Brute Force Protection - OTP Attempt Limit (Improved)

---

## Overview

The authentication system includes smart brute force protection that **invalidates OTP after 5 failed attempts** instead of locking the account.

**Configuration:**
- **Max Attempts:** 5 failed OTP verifications per OTP
- **On Limit Exceeded:** OTP is invalidated, user must request new OTP
- **Recovery:** Immediate - user can request new OTP and try again
- **User Experience:** No waiting period, just request fresh OTP

---

## How It Works

```
Attempt 1 ─ Wrong OTP ─ Error (4 attempts left)
Attempt 2 ─ Wrong OTP ─ Error (3 attempts left)
Attempt 3 ─ Wrong OTP ─ Error (2 attempts left)
Attempt 4 ─ Wrong OTP ─ Error (1 attempt left)
Attempt 5 ─ Wrong OTP ─ "Please request a new OTP"
            ↓
User immediately requests new OTP via /send-otp
            ↓
User gets fresh 4-digit OTP and tries again
```

---

## Scenario: Brute Force Attack

### Attempt 1: First Wrong OTP

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "1111"
}
```

#### Response (Status: 401 Unauthorized)
```json
{
  "status": 401,
  "message": "Invalid OTP provided. 4 attempts remaining.",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

#### Database Entry (OtpAttempts table)
```
┌────┬─────────────────┬────────────────┬────────────────────┐
│ id │ phoneNumber     │ attemptCount   │ lastAttemptAt      │
├────┼─────────────────┼────────────────┼────────────────────┤
│ 1  │ 9876543210      │ 1              │ 2026-01-30 10:05:00│
└────┴─────────────────┴────────────────┴────────────────────┘
```

---

### Attempts 2-4: Subsequent Wrong OTPs

#### Request (2nd attempt)
```json
{
  "phoneNumber": "9876543210",
  "otp": "2222"
}
```

#### Response (Status: 401 Unauthorized)
```json
{
  "status": 401,
  "message": "Invalid OTP provided. 3 attempts remaining.",
  "timestamp": "2026-01-30T10:06:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

**Remaining Attempts Flow:**
```
After 1st attempt: 4 attempts remaining
After 2nd attempt: 3 attempts remaining
After 3rd attempt: 2 attempts remaining
After 4th attempt: 1 attempt remaining
```

---

### Attempt 5: Max Attempts Reached

#### Request (5th attempt)
```json
{
  "phoneNumber": "9876543210",
  "otp": "5555"
}
```

#### Process
- ✓ Phone validation passes
- ✓ Check attempt limit: attemptCount = 4 (allow)
- ✗ Wrong OTP: increment to 5
- ✗ Attempts >= MAX_ATTEMPTS (5)
- ✗ OTP is now invalid

#### Response (Status: 401 Unauthorized)
```json
{
  "status": 401,
  "message": "Too many failed attempts. Please request a new OTP.",
  "timestamp": "2026-01-30T10:09:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

---

### Attempt 6: OTP Already Invalidated

#### Request (6th attempt - trying same OTP again)
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

#### Process
- ✓ Phone validation passes
- ✗ Check attempt limit: attemptCount >= 5
- ✗ This OTP is already invalidated

#### Response (Status: 401 Unauthorized)
```json
{
  "status": 401,
  "message": "Too many failed attempts. Please request a new OTP.",
  "timestamp": "2026-01-30T10:10:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

---

## Recovery: Request New OTP

#### Request
```json
{
  "phoneNumber": "9876543210"
}
```

#### Process
- ✓ Generate new OTP: "5678"
- ✓ Save to database with fresh 10-minute expiry
- ✓ Delete previous attempt counter (reset)
- ✓ User ready for 5 fresh attempts with new OTP

#### Response (Status: 200 OK)
```json
{
  "success": true,
  "message": "OTP sent successfully to 9876543210",
  "token": null,
  "user": null
}
```

#### Database Updates
```
OLD OTP_ATTEMPTS entry: DELETED (reset for new OTP)
NEW OTP_LOGS entry: Created
  - otp: "5678"
  - isUsed: false
  - createdAt: 2026-01-30 10:15:00
  - expiresAt: 2026-01-30 10:25:00
```

---

## Successful OTP Verification

### Request (Correct OTP)
```json
{
  "phoneNumber": "9876543210",
  "otp": "5678"
}
```

#### Response (Status: 200 OK)
```json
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
```

#### Database Updates
```
OtpAttempts record: DELETED (cleared on success)
OtpLogs record: Updated
  - isUsed: true
  - usedAt: 2026-01-30 10:15:30
Users record: Created/Updated
  - phoneNumber: 9876543210
  - isActive: true
```

---

## Error Messages Summary

| Scenario | HTTP Status | Message |
|----------|-------------|---------|
| 1st-4th wrong attempt | 401 | `"Invalid OTP provided. X attempts remaining."` |
| 5th wrong attempt | 401 | `"Too many failed attempts. Please request a new OTP."` |
| Any attempt after 5 | 401 | `"Too many failed attempts. Please request a new OTP."` |
| OTP expired | 401 | `"OTP has expired. Please request a new OTP."` |
| Correct OTP | 200 | `"Login successful"` |

---

## Complete Attack Scenario Timeline

```
Time        Action                              Status      Attempts  Message
──────────────────────────────────────────────────────────────────────────────
10:00:00    User requests OTP (/send-otp)      ✓ 200       -         OTP sent
10:05:00    Attempt 1: Wrong OTP (1111)        ✗ 401       1/5       4 remaining
10:05:30    Attempt 2: Wrong OTP (2222)        ✗ 401       2/5       3 remaining
10:06:00    Attempt 3: Wrong OTP (3333)        ✗ 401       3/5       2 remaining
10:06:30    Attempt 4: Wrong OTP (4444)        ✗ 401       4/5       1 remaining
10:07:00    Attempt 5: Wrong OTP (5555)        ✗ 401       5/5       Request new
10:07:30    Attempt 6: Wrong OTP (5555 again)  ✗ 401       5/5       Request new
10:08:00    Attempt 7: Any OTP                 ✗ 401       5/5       Request new
                     ↓↓↓ USER MUST REQUEST NEW OTP ↓↓↓
10:08:30    User requests new OTP              ✓ 200       -         New OTP sent
10:09:00    Attempt 1 (new): Wrong OTP         ✗ 401       1/5       4 remaining
10:09:30    Attempt 2 (new): Correct OTP       ✓ 200       -         Login success
                     ↓↓↓ ACCOUNT UNLOCKED, ATTEMPTS RESET ↓↓↓
```

---

## Database Schema

### OTP_ATTEMPTS Table (Simplified)

```sql
CREATE TABLE otp_attempts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  phoneNumber VARCHAR(15) NOT NULL UNIQUE,
  attemptCount INT DEFAULT 0,
  lastAttemptAt TIMESTAMP,
  createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

**Fields:**
- `phoneNumber` - User's phone number (UNIQUE)
- `attemptCount` - Number of failed attempts (increments 1-5)
- `lastAttemptAt` - Timestamp of most recent attempt
- `createdAt` - When this attempt record was created
- `updatedAt` - When this record was last updated

---

## Security Features

✅ **Prevents Brute Force Attacks**
- Maximum 5 attempts per OTP
- After 5 attempts, OTP becomes invalid

✅ **User-Friendly Recovery**
- No account lockout
- User immediately requests new OTP
- Gets fresh 5 attempts with new code

✅ **Automatic Reset**
- Attempt counter deleted on successful login
- New OTP request resets attempt counter
- User can try again with no waiting

✅ **Attempt Tracking**
- Logs each failed attempt with timestamp
- Shows remaining attempts to user
- Prevents confusion

✅ **Smart Validation**
- Checks if OTP already invalidated before verification
- Prevents brute force on same exhausted OTP
- Clear error messages guide user action

---

## Benefits of This Approach

| Aspect | Account Lock | OTP Invalidation (Current) |
|--------|--------------|--------------------------|
| **Wait Time** | 30 minutes | None - immediate |
| **User Recovery** | Manual unlock needed | Request new OTP |
| **Attempts Reset** | After 30 mins | On new OTP request |
| **User Frustration** | High (forced waiting) | Low (immediate action) |
| **Security** | Good | Excellent |
| **UX** | Poor | Excellent |

---

## Testing Brute Force Protection

### cURL Commands

```bash
# Step 1: Send OTP
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210"}'
# Response: OTP sent (e.g., 3456)

# Step 2: Attempt 1 (Wrong)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "1111"}'
# Response: 401 - "Invalid OTP provided. 4 attempts remaining."

# Step 3: Attempt 2 (Wrong)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "2222"}'
# Response: 401 - "Invalid OTP provided. 3 attempts remaining."

# Step 4: Attempt 3 (Wrong)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "3333"}'
# Response: 401 - "Invalid OTP provided. 2 attempts remaining."

# Step 5: Attempt 4 (Wrong)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "4444"}'
# Response: 401 - "Invalid OTP provided. 1 attempt remaining."

# Step 6: Attempt 5 (Wrong - Exceeds Limit)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "5555"}'
# Response: 401 - "Too many failed attempts. Please request a new OTP."

# Step 7: Attempt 6 (Still Fails - OTP Invalidated)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "3456"}'
# Response: 401 - "Too many failed attempts. Please request a new OTP."

# Step 8: Request New OTP
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210"}'
# Response: OTP sent (new OTP, e.g., 5678)

# Step 9: New Attempt 1 with New OTP
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "5678"}'
# Response: 200 - "Login successful"
```

---

## Configuration

To modify attempt limit, update constant in `AuthService.java`:

```java
private static final Integer MAX_OTP_ATTEMPTS = 5;  // Change this value
```

**Examples:**
```java
// Stricter: 3 attempts max
private static final Integer MAX_OTP_ATTEMPTS = 3;

// More lenient: 10 attempts max
private static final Integer MAX_OTP_ATTEMPTS = 10;
```

---

## Database Queries

### Check Attempts for Phone Number
```sql
SELECT * FROM otp_attempts 
WHERE phoneNumber = '9876543210';
```

### Find Phones with High Attempt Count
```sql
SELECT phoneNumber, attemptCount, lastAttemptAt 
FROM otp_attempts 
WHERE attemptCount >= 4 
ORDER BY lastAttemptAt DESC;
```

### Reset Attempts for Phone (Manual)
```sql
DELETE FROM otp_attempts 
WHERE phoneNumber = '9876543210';
```

### Cleanup Old Attempts (Older than 1 day)
```sql
DELETE FROM otp_attempts 
WHERE lastAttemptAt < DATE_SUB(NOW(), INTERVAL 1 DAY);
```

---

## Flow Diagram

```
User submits OTP
        │
        ▼
┌──────────────────────────┐
│ Check if OTP invalidated │
│ (attemptCount >= 5)      │
└──────────────────────────┘
        │
    ┌───┴───┐
    │       │
    ▼       ▼
INVALID   ALLOWED
    │       │
    │       ▼
    │   ┌─────────────────┐
    │   │ Verify OTP      │
    │   └─────────────────┘
    │       │
    │   ┌───┴───┐
    │   │       │
    │   ▼       ▼
    │ VALID   INVALID
    │   │       │
    │   │       ▼
    │   │   ┌──────────────────────┐
    │   │   │ Increment Count      │
    │   │   │ Check if >= 5        │
    │   │   │ Show remaining count │
    │   │   └──────────────────────┘
    │   │       │
    │   │       ▼
    │   │   401 Error
    │   │
    │   ▼
    │ ┌──────────────────┐
    │ │ Delete Attempts  │
    │ │ Create User      │
    │ │ Generate Token   │
    │ └──────────────────┘
    │   │
    │   ▼
    │ 200 Success
    │
    ▼
401 Error - "Please request new OTP"
```

---

## Summary

**Key Improvements:**
1. ✅ No account lockout - user not trapped
2. ✅ Immediate recovery - request new OTP anytime
3. ✅ Better UX - clear remaining attempts
4. ✅ Same security - prevents OTP brute force
5. ✅ User friendly - tells exactly what to do
6. ✅ Automatic reset - fresh start with new OTP

**User Journey:**
```
5 wrong attempts → "Request new OTP" → New OTP sent → Try again
```

Perfect balance between security and user experience!
