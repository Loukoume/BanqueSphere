package com.giteck.banksphere.account.domain;

import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "customer_profiles")
public class CustomerProfile extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", unique = true)
    private User user;
    @Enumerated(EnumType.STRING)
    private CustomerSegment segment = CustomerSegment.STANDARD;
    private String profession;
    @Column(precision = 19, scale = 2)
    private BigDecimal monthlyIncome;
    private String residencyCountry;
    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel = RiskLevel.LOW;
    private String preferredLanguage = "fr";
    private Boolean isPep = false;
    private String managerName;
}
