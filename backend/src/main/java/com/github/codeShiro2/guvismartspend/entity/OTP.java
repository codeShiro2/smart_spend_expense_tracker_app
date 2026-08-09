package com.github.codeShiro2.guvismartspend.entity;

import com.github.codeShiro2.guvismartspend.enums.Purpose;
import jakarta.persistence.*;
import lombok.*;

import javax.xml.crypto.KeySelector;
import java.time.LocalDateTime;

@Entity
@Table(name = "otp")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OTP {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String code;
    private String email;
    private Purpose purpose;

    private boolean usedOrInactive;

    private LocalDateTime expiresAt;
}