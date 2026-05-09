package com.giteck.banksphere.transaction.domain;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.*;
import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bank_transactions")
public class BankTransaction extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String reference;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionType type;
    @Enumerated(EnumType.STRING)
    private TransactionChannel channel = TransactionChannel.WEB;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal feeAmount = BigDecimal.ZERO;
    @Column(precision = 19, scale = 2)
    private BigDecimal netAmount;
    @Column(nullable = false)
    private String currency;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status = TransactionStatus.INITIATED;
    private String reason;
    private LocalDateTime executedAt;
    private LocalDateTime rejectedAt;
    private String rejectionReason;
    @ManyToOne(fetch = FetchType.LAZY)
    private BankAccount sourceAccount;
    @ManyToOne(fetch = FetchType.LAZY)
    private BankAccount targetAccount;
    @ManyToOne(fetch = FetchType.LAZY)
    private Beneficiary beneficiary;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User initiatedBy;
    @ManyToOne(fetch = FetchType.LAZY)
    private User approvedBy;
    private Boolean otpValidated = false;
}
