package com.giteck.banksphere.notification.domain;

import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.shared.domain.BaseEntity;
import com.giteck.banksphere.transaction.domain.BankTransaction;
import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "notifications")
public class Notification extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationChannel channel;
    private String subject;
    @Column(nullable = false, length = 2000)
    private String message;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationStatus status = NotificationStatus.QUEUED;
    private LocalDateTime sentAt;
    private String failureReason;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User recipient;
    @ManyToOne(fetch = FetchType.LAZY)
    private BankTransaction transaction;
}
