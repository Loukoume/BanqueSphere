package com.giteck.banksphere.identity.domain;

import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "permissions")
public class Permission extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String code;
    private String label;
    private String description;
}
