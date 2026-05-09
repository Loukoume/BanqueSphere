package com.giteck.banksphere.identity.domain;

import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "roles")
public class Role extends BaseEntity {
    @Column(nullable = false, unique = true, length = 40)
    private String name;
    private String label;
    private String description;
    @Column(nullable = false)
    private Boolean systemRole = true;

    public Role(String n, String l, String d, Boolean s) {
        name = n;
        label = l;
        description = d;
        systemRole = s;
    }
}
