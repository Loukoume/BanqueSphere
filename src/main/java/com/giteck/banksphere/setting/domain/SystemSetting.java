package com.giteck.banksphere.setting.domain;

import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "system_settings")
public class SystemSetting extends BaseEntity {
    @Column(nullable = false, unique = true)
    private String settingKey;
    @Column(nullable = false)
    private String settingValue;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SettingValueType valueType = SettingValueType.STRING;
    private String category;
    private String description;
    @Column(nullable = false)
    private Boolean editable = true;
    private LocalDateTime updatedAtBusiness;
    @ManyToOne(fetch = FetchType.LAZY)
    private User updatedByUser;
}
