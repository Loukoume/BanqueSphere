package com.giteck.banksphere.transaction.domain;

import com.giteck.banksphere.account.domain.BankAccount;
import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.*;
import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "account_entries")
public class AccountEntry extends BaseEntity {
    @Column(nullable = false)
    private LocalDateTime entryDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EntryType entryType;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceBefore;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balanceAfter;
    private String description;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BankTransaction transaction;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private BankAccount account;
    private String counterpartyAccountNumber;
}
