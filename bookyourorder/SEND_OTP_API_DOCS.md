## Authentication API - Send OTP Endpoint Documentation

### Endpoint: POST /api/auth/send-otp

---

## SUCCESS CASE ✅

### Request
```bash
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d {
    "phoneNumber": "9876543210"
  }
```

### Request Body
```json
{
  "phoneNumber": "9876543210"
}
```

### Response (Status: 200 OK)
```json
{
  "success": true,
  "message": "OTP sent successfully to 9876543210",
  "token": null,
  "user": null
}
```

### What Happens
- OTP is generated (6 random digits, e.g., 234567)
- OTP is stored in database with 10-minute expiry
- OTP is logged in console for testing: `Test OTP for 9876543210: 234567`
- In production, SMS would be sent to user's phone
- User can now call `/api/auth/verify-otp` with this OTP

---

## FAILURE CASES ❌

### Case 1: Phone Number is Empty

#### Request
```json
{
  "phoneNumber": ""
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:15:30.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number is required"
  ]
}
```

---

### Case 2: Phone Number is Null/Not Provided

#### Request
```json
{
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:15:30.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number is required"
  ]
}
```

---

### Case 3: Phone Number Contains Letters/Special Characters

#### Request
```json
{
  "phoneNumber": "987654321a"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:15:30.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must contain only digits"
  ]
}
```

#### Examples That Fail:
- `9876543210a` - contains letter
- `98765-43210` - contains hyphen
- `9876 543210` - contains space
- `987654321@` - contains special character

---

### Case 4: Phone Number Wrong Length

#### Request - Too Short (less than 10 digits)
```json
{
  "phoneNumber": "987654321"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:15:30.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must be exactly 10 digits"
  ]
}
```

#### Request - Too Long (more than 10 digits)
```json
{
  "phoneNumber": "98765432100"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:15:30.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must be exactly 10 digits"
  ]
}
```

---

### Case 5: Invalid First Digit (Not 6, 7, 8, or 9)

#### Request - Starts with 0
```json
{
  "phoneNumber": "0876543210"
}
```

#### Response (Status: 400 Bad Request)
```json
{
  "status": 400,
  "message": "Validation failed",
  "timestamp": "2026-01-30T10:15:30.123456",
  "path": "/api/auth/send-otp",
  "errors": [
    "phoneNumber: Phone number must start with 6, 7, 8, or 9"
  ]
}
```

#### Examples That Fail:
- `0123456789` - starts with 0
- `1234567890` - starts with 1
- `2345678901` - starts with 2
- `3456789012` - starts with 3
- `4567890123` - starts with 4
- `5678901234` - starts with 5

---

## VALID PHONE NUMBER EXAMPLES ✓

All these will successfully send OTP:

```
6123456789 ✓ starts with 6
7123456789 ✓ starts with 7
8123456789 ✓ starts with 8
9123456789 ✓ starts with 9
6000000000 ✓ valid
7999999999 ✓ valid
8555555555 ✓ valid
9888888888 ✓ valid
```

---

## Phone Number Validation Rules Summary

| Rule | Details |
|------|---------|
| **First Digit** | Must be 6, 7, 8, or 9 |
| **Length** | Exactly 10 digits |
| **Characters** | Only digits (0-9), no letters or special chars |
| **Required** | Cannot be null or empty |

---

## Testing Examples

### Using Postman

1. **URL**: `http://localhost:8080/api/auth/send-otp`
2. **Method**: `POST`
3. **Headers**: 
   - `Content-Type: application/json`
4. **Body (raw JSON)**:
   ```json
   {
     "phoneNumber": "9123456789"
   }
   ```
5. **Send** → Check response

### Using cURL

```bash
# Success case
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "9123456789"}'

# Failure case - invalid phone
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "1234567890"}'

# Failure case - empty
curl -X POST http://localhost:8080/api/auth/send-otp \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": ""}'
```

---

## Next Step: Verify OTP

After successful `/send-otp`, user receives OTP and calls:

**Endpoint**: `POST /api/auth/verify-otp`

**Request**:
```json
{
  "phoneNumber": "9123456789",
  "otp": "234567"
}
```

**Success Response** (Status: 200):
```json
{
  "success": true,
  "message": "Login successful",
  "token": "token_1_1706601930123",
  "user": {
    "id": 1,
    "phoneNumber": "9123456789",
    "name": "User_9123456789",
    "email": null
  }
}
```
