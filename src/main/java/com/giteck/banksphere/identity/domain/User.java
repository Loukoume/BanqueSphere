package com.giteck.banksphere.identity.domain;

import com.giteck.banksphere.referential.domain.Agency;
import com.giteck.banksphere.shared.domain.*;
import jakarta.persistence.*;
import lombok.*;

import java.time.*;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User extends BaseEntity {
    @Column(name = "customer_number", unique = true)
    private String customerNumber;
    @Column(nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(name = "phone_number", nullable = false, unique = true)
    private String phoneNumber;
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    private LocalDate birthDate;
    @Enumerated(EnumType.STRING)
    private Gender gender = Gender.UNSPECIFIED;
    private String nationality;
    @Embedded
    private Address address;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;
    private String kycReference;
    @Enumerated(EnumType.STRING)
    private KycStatus kycStatus = KycStatus.PENDING;
    private LocalDateTime lastLoginAt;
    private Integer failedLoginCount = 0;
    private LocalDateTime lockedUntil;
    @ManyToOne(fetch = FetchType.LAZY)
    private Agency agency;
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_permissions", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "permission_id"))
    private Set<Permission> permissions = new HashSet<>();

    public boolean enabledForLogin() {
        return status == UserStatus.ACTIVE && (lockedUntil == null || lockedUntil.isBefore(LocalDateTime.now()));
    }
}
