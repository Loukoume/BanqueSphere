package com.giteck.banksphere.setting.service;

import com.giteck.banksphere.setting.domain.*;
import com.giteck.banksphere.setting.repository.SystemSettingRepository;
import com.giteck.banksphere.shared.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SettingService {
    private final SystemSettingRepository repo;

    @Transactional(readOnly = true)
    public List<SystemSetting> list() {
        return repo.findAll();
    }

    @Transactional
    public SystemSetting update(String k, String v) {
        SystemSetting s = repo.findBySettingKey(k).orElseThrow(() -> new ResourceNotFoundException("Paramètre introuvable"));
        if (!Boolean.TRUE.equals(s.getEditable())) throw new BusinessException("Paramètre non modifiable");
        validate(s, v);
        s.setSettingValue(v);
        s.setUpdatedAtBusiness(LocalDateTime.now());
        return repo.save(s);
    }

    public String str(String k, String f) {
        return repo.findBySettingKey(k).map(SystemSetting::getSettingValue).orElse(f);
    }

    public BigDecimal dec(String k, BigDecimal f) {
        return repo.findBySettingKey(k).map(SystemSetting::getSettingValue).map(BigDecimal::new).orElse(f);
    }

    public boolean bool(String k, boolean f) {
        return repo.findBySettingKey(k).map(SystemSetting::getSettingValue).map(Boolean::parseBoolean).orElse(f);
    }

    private void validate(SystemSetting s, String v) {
        try {
            switch (s.getValueType()) {
                case DECIMAL -> new BigDecimal(v);
                case INTEGER -> Integer.parseInt(v);
                case BOOLEAN -> {
                    if (!v.equalsIgnoreCase("true") && !v.equalsIgnoreCase("false"))
                        throw new IllegalArgumentException();
                }
                default -> {
                }
            }
        } catch (Exception e) {
            throw new BusinessException("Valeur incompatible avec " + s.getValueType());
        }
    }
}
