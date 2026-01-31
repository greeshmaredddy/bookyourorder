## Authentication System - Class Flow Diagram

---

# 🔄 SEND OTP FLOW (Class to Class)

```
┌────────────────────────────────────────────────────────────────┐
│                      HTTP Request                               │
│  POST /api/auth/send-otp                                        │
│  { "phoneNumber": "9876543210" }                                │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthController.sendOtp()                                │
│  @PostMapping("/send-otp")                                       │
│  ├─ @Valid - Trigger ValidationAnnotations                      │
│  └─ Call authService.sendOtp(phoneNumber)                       │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ├─────────────────────────────────────────────────────┐
             │                                                     │
             ▼                                                     ▼
   ✓ VALIDATION SUCCESS                         ✗ VALIDATION FAILURE
   (Phone is valid)                             (Invalid format)
             │                                                     │
             │                                 ┌───────────────────┘
             │                                 │
             │                                 ▼
             │                    GlobalExceptionHandler
             │                    (MethodArgumentNotValidException)
             │                    ├─ Build error messages
             │                    ├─ Status: 400
             │                    └─ Return ErrorResponse
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthService.sendOtp()                                   │
│  ├─ generateOtp() → "345678"                                     │
│  └─ Create OtpLog object                                         │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          OtpLogRepository.save(otpLog)                           │
│  (JpaRepository interface)                                        │
│  ├─ INSERT INTO otp_logs (phoneNumber, otp, isUsed...)          │
│  └─ Return saved OtpLog with ID                                 │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          DATABASE (H2/MySQL)                                     │
│  OTP_LOGS table:                                                 │
│  ┌──────┬──────────────┬────────┬──────────┐                    │
│  │ id   │ phoneNumber  │ otp    │ isUsed   │                    │
│  ├──────┼──────────────┼────────┼──────────┤                    │
│  │ 1    │ 9876543210   │ 345678 │ false    │                    │
│  └──────┴──────────────┴────────┴──────────┘                    │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthService.sendOtp() - Continue                        │
│  ├─ Return AuthResponse (success=true)                           │
│  └─ Status: 200 OK                                               │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthController.sendOtp() - Return                       │
│  └─ ResponseEntity.ok(response)                                  │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌────────────────────────────────────────────────────────────────┐
│                    HTTP Response (200 OK)                        │
│  {                                                                │
│    "success": true,                                              │
│    "message": "OTP sent successfully to 9876543210"             │
│  }                                                                │
└────────────────────────────────────────────────────────────────┘
```

---

# 🔄 VERIFY OTP FLOW (Class to Class)

```
┌────────────────────────────────────────────────────────────────┐
│                      HTTP Request                                │
│  POST /api/auth/verify-otp                                       │
│  {                                                                │
│    "phoneNumber": "9876543210",                                  │
│    "otp": "345678"                                               │
│  }                                                                │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthController.verifyOtp()                              │
│  @PostMapping("/verify-otp")                                     │
│  ├─ @Valid - Trigger ValidationAnnotations                      │
│  └─ Call authService.verifyOtp(phone, otp)                      │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ├─────────────────────────────────────────────────────┐
             │                                                     │
             ▼                                                     ▼
   ✓ VALIDATION SUCCESS                         ✗ VALIDATION FAILURE
   (Phone & OTP valid)                          (Invalid format)
             │                                                     │
             │                                 ┌───────────────────┘
             │                                 │
             │                                 ▼
             │                    GlobalExceptionHandler
             │                    (MethodArgumentNotValidException)
             │                    ├─ Build error messages
             │                    ├─ Status: 400
             │                    └─ Return ErrorResponse
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthService.verifyOtp()                                 │
│  ├─ Find OTP in database                                         │
│  ├─ Check if expired                                             │
│  ├─ Find or Create User                                          │
│  └─ Generate token                                               │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ├──────────────────────┬──────────────────────┬────────┐
             │                      │                      │        │
             ▼                      ▼                      ▼        ▼
      FIND OTP           CHECK EXPIRY         FIND/CREATE USER  GENERATE
      (1st Step)         (2nd Step)           (3rd Step)        TOKEN
             │                      │                      │
             ▼                      ▼                      ▼
   OtpLogRepository      (LocalDateTime      UserRepository
   .findByPhoneNumber    comparison)         .findByPhoneNumber
   AndOtpAndIsUsedFalse                      (or save new)
             │                      │                      │
             └──────────────────────┴──────────────────────┘
                         │
                    ┌────┴─────┐
                    │           │
                    ▼           ▼
              SUCCESS      FAILURE
           (All valid)    (Invalid/Expired)
                    │           │
                    │      ┌────┴─────────────────────────────┐
                    │      │                                  │
                    │      ▼                                  ▼
                    │  InvalidOtpException       OtpExpiredException
                    │  or OtpExpiredException    or InvalidOtpException
                    │      │                                  │
                    │      └────────────┬─────────────────────┘
                    │                   │
                    │                   ▼
                    │        GlobalExceptionHandler
                    │        (Custom Exception Handler)
                    │        ├─ Catch InvalidOtpException
                    │        ├─ Catch OtpExpiredException
                    │        ├─ Status: 401
                    │        └─ Return ErrorResponse
                    │
                    ▼
┌─────────────────────────────────────────────────────────────────┐
│          OtpLogRepository.save()                                 │
│  UPDATE otp_logs SET isUsed=true, usedAt=NOW                    │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          UserRepository.findByPhoneNumber()                      │
│  SELECT * FROM users WHERE phoneNumber = ?                      │
│  ├─ User EXISTS → Update updatedAt                              │
│  └─ User NOT EXISTS → Save new User                             │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          DATABASE (H2/MySQL)                                     │
│  Table Updates:                                                  │
│  ┌─ OTP_LOGS: Mark as used                                      │
│  └─ USERS: Create or Update user                                │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthService.generateToken()                             │
│  └─ "token_<userId>_<timestamp>"                                │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthService - Build Response                            │
│  ├─ Create UserDto                                               │
│  ├─ Create AuthResponse (success=true, token=..., user=...)     │
│  └─ Return response                                              │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌─────────────────────────────────────────────────────────────────┐
│          AuthController.verifyOtp() - Return                     │
│  └─ ResponseEntity.ok(response)                                  │
└────────────┬─────────────────────────────────────────────────────┘
             │
             ▼
┌────────────────────────────────────────────────────────────────┐
│                    HTTP Response (200 OK)                        │
│  {                                                                │
│    "success": true,                                              │
│    "message": "Login successful",                                │
│    "token": "token_1_1706601515000",                            │
│    "user": {                                                      │
│      "id": 1,                                                    │
│      "phoneNumber": "9876543210",                                │
│      "name": "User_9876543210",                                  │
│      "email": null                                               │
│    }                                                              │
│  }                                                                │
└────────────────────────────────────────────────────────────────┘
```

---

# 📦 CLASS HIERARCHY & LAYERS

```
┌─────────────────────────────────────────────────────────────────┐
│                   PRESENTATION LAYER                             │
├─────────────────────────────────────────────────────────────────┤
│  AuthController                                                   │
│  ├─ sendOtp(@Valid SendOtpRequest)                              │
│  └─ verifyOtp(@Valid VerifyOtpRequest)                          │
└────────────┬─────────────────────────────────────────────────────┘
             │
┌────────────▼─────────────────────────────────────────────────────┐
│                   VALIDATION LAYER                                │
├─────────────────────────────────────────────────────────────────┤
│  SendOtpRequest (DTO)                                             │
│  ├─ @NotBlank phoneNumber                                        │
│  └─ @ValidPhoneNumber (Custom Validator)                         │
│                                                                   │
│  VerifyOtpRequest (DTO)                                           │
│  ├─ @NotBlank phoneNumber                                        │
│  ├─ @ValidPhoneNumber (Custom Validator)                         │
│  ├─ @NotBlank otp                                                │
│  └─ @Pattern (6 digits)                                          │
│                                                                   │
│  PhoneNumberValidator (Custom Validator)                         │
│  └─ isValid(value, context)                                      │
│                                                                   │
│  GlobalExceptionHandler (Exception Handler)                      │
│  ├─ handleValidationException()                                  │
│  ├─ handleInvalidOtpException()                                  │
│  ├─ handleOtpExpiredException()                                  │
│  ├─ handleOtpSendException()                                     │
│  └─ handleGlobalException()                                      │
└────────────┬─────────────────────────────────────────────────────┘
             │
┌────────────▼─────────────────────────────────────────────────────┐
│                   BUSINESS LOGIC LAYER                            │
├─────────────────────────────────────────────────────────────────┤
│  AuthService                                                      │
│  ├─ sendOtp(phoneNumber)                                         │
│  │  ├─ generateOtp()                                             │
│  │  ├─ otpLogRepository.save(otpLog)                             │
│  │  └─ return AuthResponse                                       │
│  │                                                                │
│  ├─ verifyOtp(phoneNumber, otp)                                  │
│  │  ├─ otpLogRepository.findByPhoneNumberAndOtp()               │
│  │  ├─ validateExpiry()                                          │
│  │  ├─ userRepository.findByPhoneNumber() or save()             │
│  │  ├─ generateToken()                                           │
│  │  └─ return AuthResponse                                       │
│  │                                                                │
│  └─ validateToken(token)                                         │
└────────────┬─────────────────────────────────────────────────────┘
             │
┌────────────▼─────────────────────────────────────────────────────┐
│                  DATA ACCESS LAYER (Repositories)                 │
├─────────────────────────────────────────────────────────────────┤
│  UserRepository (extends JpaRepository)                           │
│  ├─ findByPhoneNumber(phoneNumber)                               │
│  ├─ existsByPhoneNumber(phoneNumber)                             │
│  └─ save(user)                                                   │
│                                                                   │
│  OtpLogRepository (extends JpaRepository)                         │
│  ├─ findByPhoneNumberAndOtpAndIsUsedFalse()                      │
│  ├─ findTopByPhoneNumberAndIsUsedFalse...()                      │
│  └─ save(otpLog)                                                 │
└────────────┬─────────────────────────────────────────────────────┘
             │
┌────────────▼─────────────────────────────────────────────────────┐
│                   ENTITY/MODEL LAYER                              │
├─────────────────────────────────────────────────────────────────┤
│  User (JPA Entity)                                                │
│  ├─ id (PK)                                                       │
│  ├─ phoneNumber (UK)                                              │
│  ├─ name                                                          │
│  ├─ email                                                         │
│  ├─ isActive                                                      │
│  ├─ createdAt                                                     │
│  └─ updatedAt                                                     │
│                                                                   │
│  OtpLog (JPA Entity)                                              │
│  ├─ id (PK)                                                       │
│  ├─ phoneNumber                                                   │
│  ├─ otp                                                           │
│  ├─ isUsed                                                        │
│  ├─ createdAt                                                     │
│  ├─ expiresAt                                                     │
│  └─ usedAt                                                        │
└────────────┬─────────────────────────────────────────────────────┘
             │
┌────────────▼─────────────────────────────────────────────────────┐
│                   DATABASE LAYER                                  │
├─────────────────────────────────────────────────────────────────┤
│  H2/MySQL Database                                                │
│  ├─ users table                                                   │
│  └─ otp_logs table                                                │
└─────────────────────────────────────────────────────────────────┘
```

---

# 🔄 COMPLETE MESSAGE FLOW

```
CLIENT                          SERVER

  │                              │
  │  1. POST /send-otp ────────► │
  │  { phone: "9876543210" }     │
  │                              │ AuthController
  │                              │   ↓ @Valid annotation
  │                              │ PhoneNumberValidator
  │                              │   ↓ validation passes
  │                              │ AuthService.sendOtp()
  │                              │   ↓ generateOtp()
  │                              │ OtpLogRepository.save()
  │                              │   ↓ INSERT DB
  │                              │
  │ ◄─────── Response 200 ────── │
  │ {                            │
  │   success: true,             │
  │   message: "OTP sent..."     │
  │ }                            │
  │                              │
  │ [User receives OTP: 345678]  │
  │                              │
  │  2. POST /verify-otp ──────► │
  │  {                           │
  │    phone: "9876543210",      │
  │    otp: "345678"             │
  │  }                           │
  │                              │ AuthController
  │                              │   ↓ @Valid annotation
  │                              │ PhoneNumberValidator + OTP Pattern
  │                              │   ↓ validation passes
  │                              │ AuthService.verifyOtp()
  │                              │   ↓ OtpLogRepository.find()
  │                              │   ↓ Check expiry
  │                              │   ↓ UserRepository.find/save()
  │                              │   ↓ generateToken()
  │                              │
  │ ◄───── Response 200 ──────── │
  │ {                            │
  │   success: true,             │
  │   token: "token_1_...",      │
  │   user: {...}                │
  │ }                            │
  │                              │
  │ [User Logged In!]            │
  │                              │
```

---

# 📝 KEY TAKEAWAYS

**Request → Validation → Service → Repository → Database → Response**

1. **AuthController** receives HTTP request
2. **Annotations (@Valid)** trigger validation
3. **Custom Validators** check phone & OTP format
4. **GlobalExceptionHandler** catches validation errors
5. **AuthService** contains business logic
6. **Repositories** handle database operations
7. **Entities** are database table representations
8. **Response** sent back to client
