package com.bookyourorder.bookyourorder.user.repository;

import com.bookyourorder.bookyourorder.user.entity.OtpAttempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OtpAttemptRepository extends JpaRepository<OtpAttempt, Long> {
    Optional<OtpAttempt> findByPhoneNumber(String phoneNumber);
    void deleteByPhoneNumber(String phoneNumber);
}
