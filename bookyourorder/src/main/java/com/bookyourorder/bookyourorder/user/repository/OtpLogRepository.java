package com.bookyourorder.bookyourorder.user.repository;

import com.bookyourorder.bookyourorder.user.entity.OtpLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OtpLogRepository extends JpaRepository<OtpLog, Long> {
    Optional<OtpLog> findByPhoneNumberAndOtpAndIsUsedFalse(String phoneNumber, String otp);
}
