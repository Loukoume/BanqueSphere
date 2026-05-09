package com.giteck.banksphere.account.domain;

import com.giteck.banksphere.referential.domain.Agency;
import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.*;
import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "bank_accounts")
public class BankAccount extends BaseEntity {
    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;
    @Column(unique = true)
    private String iban;
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @Column(nullable = false)
    private String currency;
    private String label;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(precision = 19, scale = 2)
    private BigDecimal availableBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(nullable = false)
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;

    @Column(precision = 19, scale = 2)
    private BigDecimal dailyTransferLimit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private CustomerProfile customer;

    @ManyToOne(fetch = FetchType.LAZY)
    private Agency agency;

}
