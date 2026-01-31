## OTP Validation - Detailed Error Messages & Examples

---

## OTP Validation Rules

| Rule | Details | Valid | Invalid |
|------|---------|-------|---------|
| **Required** | Cannot be empty | `"1234"` | `""` |
| **Length** | Exactly 4 digits | `"1234"` | `"123"` (3 digits) |
| **Characters** | Only digits 0-9 | `"1234"` | `"123a"` (has letter) |
| **No Spaces** | No leading/trailing spaces | `"1234"` | `" 1234"` (space) |

---

## SUCCESS CASE ✅

### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

### Response (Status: 200 OK)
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

---

## FAILURE CASES - OTP VALIDATION ❌

### Case 1: OTP is Empty

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": ""
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP is required"
  ]
}
```

---

### Case 2: OTP is Null/Not Provided

#### Request
```json
{
  "phoneNumber": "9876543210"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP is required"
  ]
}
```

---

### Case 3: OTP Contains Letters

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "34567a"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP must contain only digits (0-9)"
  ]
}
```

#### Examples That Fail:
- `12345a` - contains letter
- `ABC123` - contains letters
- `123@45` - contains special character
- `12 345` - contains space
- `12-345` - contains hyphen

---

### Case 4: OTP Too Short

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "345"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP must be exactly 4 digits"
  ]
}
```

#### Examples That Fail:
- `1` - 1 digit
- `123` - 3 digits
- `12345` - 5 digits

---

### Case 5: OTP Too Long

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "34567"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP must be exactly 4 digits"
  ]
}
```

---

### Case 6: OTP with Leading/Trailing Spaces

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": " 345678 "
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "otp: OTP must contain only digits (0-9)"
  ]
}
```

---

## FAILURE CASES - BUSINESS LOGIC ❌

### Case 7: OTP Not Found (Wrong OTP)

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "9999"
}
```

#### Process
- ✓ Phone validation passes
- ✓ OTP format validation passes
- ✗ OTP `9999` not found in database for this phone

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

**Solution:** User must request a new OTP via `/send-otp`

---

### Case 8: OTP Expired (More than 10 minutes old)

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

#### Process
- ✓ Phone validation passes
- ✓ OTP format validation passes
- ✓ OTP found in database
- ✗ Current time > expiresAt (OTP older than 10 minutes)

#### Response (Status: 401 Unauthorized)
```json
{
  "status": 401,
  "message": "OTP has expired. Please request a new OTP.",
  "timestamp": "2026-01-30T10:15:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": null
}
```

**Solution:** User must request a new OTP via `/send-otp`

---

### Case 9: OTP Already Used

#### Request
```json
{
  "phoneNumber": "9876543210",
  "otp": "3456"
}
```

#### Process
- ✓ Phone validation passes
- ✓ OTP format validation passes
- ✓ OTP found in database
- ✗ OTP is already marked as used (isUsed = true)

#### Response (Status: 401 Unauthorized)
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

## MULTIPLE VALIDATION ERRORS

### Case 10: Both Phone & OTP Invalid

#### Request
```json
{
  "phoneNumber": "5123456789",
  "otp": "345"
}
```

#### Process
- Phone: ✗ Starts with 5 (invalid first digit)
- OTP: ✗ Only 3 digits (too short)

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:05:00.123456",
  "path": "/api/auth/verify-otp",
  "errors": [
    "phoneNumber: Phone number must start with 6, 7, 8, or 9",
    "otp: OTP must be exactly 4 digits"
  ]
}
```

---

## VALID OTP EXAMPLES ✓

All these will pass validation:

```
0000 ✓ valid
0001 ✓ valid
1234 ✓ valid
3456 ✓ valid
6543 ✓ valid
9999 ✓ valid
1000 ✓ valid
```

---

## OTP VALIDATION ERROR MESSAGES SUMMARY

| Scenario | Error Message |
|----------|---------------|
| **Empty OTP** | `"OTP is required"` |
| **Null OTP** | `"OTP is required"` |
| **Contains letters** | `"OTP must contain only digits (0-9)"` |
| **Contains special chars** | `"OTP must contain only digits (0-9)"` |
| **Contains spaces** | `"OTP must contain only digits (0-9)"` |
| **Less than 4 digits** | `"OTP must be exactly 4 digits"` |
| **More than 4 digits** | `"OTP must be exactly 4 digits"` |
| **OTP not found** | `"Invalid OTP provided"` |
| **OTP expired** | `"OTP has expired. Please request a new OTP."` |
| **OTP already used** | `"Invalid OTP provided"` |

---

## TESTING EXAMPLES

### Using cURL

```bash
# Success case
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "3456"}'

# Failure - OTP too short
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "345"}'

# Failure - OTP with letters
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": "34a6"}'

# Failure - Empty OTP
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210", "otp": ""}'

# Failure - Missing OTP field
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9876543210"}'

# Failure - Invalid first digit + Wrong OTP
curl -X POST http://localhost:8080/api/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "5876543210", "otp": "345"}'
```

### Postman

1. **URL**: `http://localhost:8080/api/auth/verify-otp`
2. **Method**: `POST`
3. **Headers**: `Content-Type: application/json`
4. **Body**:
   ```json
   {
     "phoneNumber": "9876543210",
     "otp": "3456"
   }
   ```

---

## COMPLETE VALIDATION FLOW

```
User enters OTP: "3456"
        │
        ▼
┌─────────────────────────────────┐
│ Step 1: Check if empty          │
│ "3456" is not empty ✓           │
└─────────────────────────────────┘
        │
        ▼
┌─────────────────────────────────┐
│ Step 2: Check only digits       │
│ matches "^[0-9]+$" ✓            │
└─────────────────────────────────┘
        │
        ▼
┌─────────────────────────────────┐
│ Step 3: Check length = 4        │
│ length("3456") = 4 ✓            │
└─────────────────────────────────┘
        │
        ▼
   VALIDATION PASSED ✓
   │
   ├─ Search DB for OTP
   ├─ Check if expired
   ├─ Check if already used
   └─ Proceed with login
```

---

## OTP GENERATION & EXPIRY

```
Timeline:

10:00:00 - OTP Generated: "3456"
          Stored: isUsed = false
          Expires: 10:10:00

10:05:00 - User submits OTP ✓ Valid (5 mins, not expired)

10:10:00 - OTP expires at this exact moment
          Now: otp is 10 minutes old

10:10:01 - User tries to use OTP ✗ Expired (over 10 mins)
          Error: "OTP has expired. Please request a new OTP."
```
