## Brute Force Protection - OTP Attempt Limit

---

## Overview

The authentication system includes brute force protection to prevent attackers from repeatedly guessing OTP codes.

**Configuration:**
- **Max Attempts:** 5 failed OTP verifications
- **Lock Duration:** 30 minutes
- **Status Code:** 429 (Too Many Requests)

---

## How It Works

```
Attempt 1 ─ Wrong OTP ─ Error, Try Again
Attempt 2 ─ Wrong OTP ─ Error, Try Again
Attempt 3 ─ Wrong OTP ─ Error, Try Again
Attempt 4 ─ Wrong OTP ─ Error, Try Again
Attempt 5 ─ Wrong OTP ─ ACCOUNT LOCKED FOR 30 MINUTES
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
  "message": "Invalid OTP provided",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

#### Database Entry (OtpAttempts table)
```
┌────┬─────────────────┬────────────────┬──────────────┬─────────────┐
│ id │ phoneNumber     │ attemptCount   │ isLocked     │ lockedUntil │
├────┼─────────────────┼────────────────┼──────────────┼─────────────┤
│ 1  │ 9876543210      │ 1              │ false        │ null        │
└────┴─────────────────┴────────────────┴──────────────┴─────────────┘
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
  "message": "Invalid OTP provided",
  "timestamp": "2026-01-30T10:06:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

#### Database Updates (Attempt Count Increments)
```
After 2nd attempt: attemptCount = 2
After 3rd attempt: attemptCount = 3
After 4th attempt: attemptCount = 4
```

---

### Attempt 5: Account Locked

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
- ✓ Lock account for 30 minutes

#### Response (Status: 429 Too Many Requests)
```json
{
  "status": 429,
  "message": "Too many failed OTP attempts. Account locked for 30 more minutes.",
  "timestamp": "2026-01-30T10:09:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

#### Database Entry (Account Locked)
```
┌────┬─────────────────┬────────────────┬──────────────┬─────────────────────┐
│ id │ phoneNumber     │ attemptCount   │ isLocked     │ lockedUntil         │
├────┼─────────────────┼────────────────┼──────────────┼─────────────────────┤
│ 1  │ 9876543210      │ 5              │ true         │ 2026-01-30 10:39:00 │
└────┴─────────────────┴────────────────┴──────────────┴─────────────────────┘
```

---

### Attempt 6: Immediately After Lock

#### Request (6th attempt - 1 minute later)
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

#### Process
- ✓ Phone validation passes
- ✗ Check attempt limit: isLocked = true AND now < lockedUntil
- Calculate remaining lock time: 29 minutes

#### Response (Status: 429 Too Many Requests)
```json
{
  "status": 429,
  "message": "Too many failed OTP attempts. Account locked for 29 more minutes.",
  "timestamp": "2026-01-30T10:10:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

---

### After 30 Minutes: Account Unlocked

#### Request (After lock period expires)
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

#### Process
- ✓ Phone validation passes
- ✓ Check attempt limit: isLocked = true BUT now > lockedUntil
- ✓ Auto-unlock: Delete OtpAttempt record
- ✓ Allow new OTP verification attempt

#### Response (Status: 200 or 401 based on OTP validity)
```json
{
  "status": 401,
  "message": "Invalid OTP provided",
  "timestamp": "2026-01-30T10:40:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

#### Note
- Account automatically unlocked after 30 minutes
- Attempt counter reset, can try again
- Max 5 new attempts allowed

---

## Successful OTP Verification - Clear Attempts

### Request (Correct OTP)
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

#### Process
- ✓ Phone validation passes
- ✓ Check attempt limit (if locked, throw error)
- ✓ OTP found in database
- ✓ OTP not expired
- ✓ Mark OTP as used
- ✓ **DELETE all OTP attempts** (Clear counter)
- ✓ Create/Update user
- ✓ Generate token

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

#### Database Update
```
OtpAttempts record DELETED for this phone number
Attempt counter reset for future logins
```

---

## Database Schema

### OTP_ATTEMPTS Table

```sql
CREATE TABLE otp_attempts (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  phoneNumber VARCHAR(15) NOT NULL UNIQUE,
  attemptCount INT DEFAULT 0,
  isLocked BOOLEAN DEFAULT false,
  lastAttemptAt TIMESTAMP,
  lockedUntil TIMESTAMP,
  createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

---

## Complete Attack Scenario Timeline

```
Time        Action                              Status      Attempts  Locked
──────────────────────────────────────────────────────────────────────────────
10:00:00    User requests OTP (/send-otp)      ✓ 200       -         -
10:05:00    Attempt 1: Wrong OTP               ✗ 401       1         false
10:05:30    Attempt 2: Wrong OTP               ✗ 401       2         false
10:06:00    Attempt 3: Wrong OTP               ✗ 401       3         false
10:06:30    Attempt 4: Wrong OTP               ✗ 401       4         false
10:07:00    Attempt 5: Wrong OTP               ✗ 429       5         true
            (Account locked until 10:37:00)
10:07:30    Attempt 6: Wrong OTP               ✗ 429       5         true
            (Still locked, 29 mins remaining)
...
10:37:00    Lock expires, attempts reset       -           -         false
10:37:30    Attempt 1 (new): Wrong OTP         ✗ 401       1         false
10:38:30    Attempt 2 (new): Correct OTP       ✓ 200       -         -
            (Account unlocked, attempts deleted)
```

---

## Error Messages

| Scenario | HTTP Status | Message |
|----------|-------------|---------|
| 1st-4th wrong attempt | 401 | `"Invalid OTP provided"` |
| 5th wrong attempt | 429 | `"Too many failed OTP attempts. Account locked for 30 more minutes."` |
| Locked account (during lock) | 429 | `"Too many failed OTP attempts. Account locked for X more minutes."` |
| Correct OTP (unlocks) | 200 | `"Login successful"` |

---

## Security Features

✅ **Prevents Brute Force Attacks**
- Maximum 5 attempts per phone number
- 30-minute lockout period

✅ **Automatic Unlock**
- Account automatically unlocks after 30 minutes
- No manual intervention needed

✅ **Attempt Tracking**
- Tracks timestamp of each attempt
- Logs failed attempts for monitoring

✅ **Clean Slate on Success**
- Clears all attempts on successful OTP verification
- User can attempt login fresh next time

✅ **Time-Based Management**
- Remaining lock time calculated dynamically
- Prevents confusion with exact unlock time

---

## Testing Brute Force Protection

### cURL Commands

```bash
# Get OTP (send 4 digits)
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210"}'

# Attempt 1 (Wrong OTP)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "1111"}'

# Attempt 2 (Wrong OTP)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "2222"}'

# Attempt 3 (Wrong OTP)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "3333"}'

# Attempt 4 (Wrong OTP)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "4444"}'

# Attempt 5 (Wrong OTP - Will Lock Account)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "5555"}'

# Response: Status 429 - Account Locked for 30 minutes

# Attempt 6 (Still Locked)
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "3456"}'

# Response: Status 429 - Still Locked
```

---

## Configuration

To modify brute force settings, update these constants in `AuthService.java`:

```java
private static final Integer MAX_OTP_ATTEMPTS = 5;        // Change max attempts
private static final Integer LOCK_TIME_MINUTES = 30;      // Change lock duration
```

**Examples:**
```java
// More strict: 3 attempts, 60 minutes lock
private static final Integer MAX_OTP_ATTEMPTS = 3;
private static final Integer LOCK_TIME_MINUTES = 60;

// More lenient: 10 attempts, 15 minutes lock
private static final Integer MAX_OTP_ATTEMPTS = 10;
private static final Integer LOCK_TIME_MINUTES = 15;
```

---

## Database Queries

### Check Active Locks
```sql
SELECT * FROM otp_attempts 
WHERE isLocked = true AND lockedUntil > NOW();
```

### Find Accounts with Multiple Attempts
```sql
SELECT phoneNumber, attemptCount, lastAttemptAt 
FROM otp_attempts 
WHERE attemptCount >= 3 
ORDER BY lastAttemptAt DESC;
```

### Clear Old Attempts (Older than 1 hour)
```sql
DELETE FROM otp_attempts 
WHERE lastAttemptAt < DATE_SUB(NOW(), INTERVAL 1 HOUR);
```

### Manually Unlock Account
```sql
UPDATE otp_attempts 
SET isLocked = false, attemptCount = 0 
WHERE phoneNumber = '9876543210';
```

---

## Flow Diagram

```
User submits OTP
        │
        ▼
┌──────────────────────────┐
│ Check Attempt Limit      │
└──────────────────────────┘
        │
    ┌───┴───┐
    │       │
    ▼       ▼
 LOCKED   ALLOWED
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
    │   │   ┌──────────────────┐
    │   │   │ Increment Count  │
    │   │   │ Check if >= 5    │
    │   │   │ If yes: Lock     │
    │   │   └──────────────────┘
    │   │       │
    │   │       ▼
    │   │   Error 401/429
    │   │
    │   ▼
    │ ┌──────────────────┐
    │ │ Delete Attempts  │
    │ │ Create User      │
    │ │ Generate Token   │
    │ └──────────────────┘
    │   │
    │   ▼
    │ Success 200
    │
    ▼
Error 429 (Locked)
```
