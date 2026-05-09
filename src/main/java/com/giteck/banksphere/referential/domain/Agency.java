package com.giteck.banksphere.referential.domain;

import com.giteck.banksphere.shared.domain.*;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "agencies")
public class Agency extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String code;
    @Column(nullable = false)
    private String name;
    private String phone;
    private String email;
    @Embedded
    private Address address;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AgencyStatus status = AgencyStatus.ACTIVE;
    private LocalDate openedAt;
    private String bicCode;
}
