package com.bookyourorder.bookyourorder.user.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = OtpValidator.class)
@Documented
public @interface ValidOtp {
    String message() default "Invalid OTP format";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
