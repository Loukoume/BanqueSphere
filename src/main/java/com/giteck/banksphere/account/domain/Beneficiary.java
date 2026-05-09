package com.giteck.banksphere.account.domain;

import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "beneficiaries", uniqueConstraints = @UniqueConstraint(columnNames = {"owner_id", "account_number"}))
public class Beneficiary extends BaseEntity {
    @Column(nullable = false)
    private String label;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryType beneficiaryType;
    private String bankName;
    private String bankCode;
    @Column(name = "account_number", nullable = false)
    private String accountNumber;
    private String iban;
    private String phoneNumber;
    private String email;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryStatus status = BeneficiaryStatus.ACTIVE;
    private Boolean isFavorite = false;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private CustomerProfile owner;
    private LocalDateTime validatedAt;
}
