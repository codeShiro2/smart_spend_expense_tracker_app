package com.github.codeShiro2.guvismartspend.repository;

import com.github.codeShiro2.guvismartspend.entity.OTP;
import com.github.codeShiro2.guvismartspend.enums.Purpose;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OTPRepository extends JpaRepository<OTP, Long> {
    Optional<OTP> findByEmail(String email);
    Optional<OTP> findByEmailAndCodeAndPurpose(String email, String code, Purpose purpose);

    Optional<OTP> findByEmailAndPurpose(String email, Purpose purpose);

    void deleteByExpiresAtBefore(LocalDateTime now);

    void deleteByEmailAndPurposeAndExpiresAtBefore(String email, Purpose purpose, LocalDateTime now);

    @Query("""
    SELECT o
    FROM OTP o
    WHERE o.email = :email
      AND o.purpose = :purpose
      AND o.usedOrInactive = false
    ORDER BY o.expiresAt DESC
""")
    Optional<OTP> findLatestActiveOtp(
            @Param("email") String email,
            @Param("purpose") Purpose purpose
    );
}
