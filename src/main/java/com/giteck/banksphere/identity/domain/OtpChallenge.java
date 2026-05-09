package com.giteck.banksphere.identity.domain;

import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "otp_challenges")
public class OtpChallenge extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpChannel channel;
    @Column(nullable = false)
    private String codeHash;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpPurpose purpose;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OtpStatus status = OtpStatus.CREATED;
    @Column(nullable = false)
    private LocalDateTime expiresAt;
    private LocalDateTime consumedAt;
    private Integer attemptCount = 0;
    private Integer maxAttempts = 3;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private Long relatedTransactionId;
}
