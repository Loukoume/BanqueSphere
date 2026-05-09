package com.giteck.banksphere.identity.repository;

import com.giteck.banksphere.identity.domain.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface PermissionRepository extends JpaRepository<Permission, Long> {
    Optional<Permission> findByCode(String code);
}
