package com.giteck.banksphere.setting.repository;

import com.giteck.banksphere.setting.domain.SystemSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface SystemSettingRepository extends JpaRepository<SystemSetting, Long> {
    Optional<SystemSetting> findBySettingKey(String k);

    boolean existsBySettingKey(String k);
}
