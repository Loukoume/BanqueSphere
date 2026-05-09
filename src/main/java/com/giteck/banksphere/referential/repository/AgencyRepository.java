package com.giteck.banksphere.referential.repository;

import com.giteck.banksphere.referential.domain.Agency;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface AgencyRepository extends JpaRepository<Agency, Long> {
    Optional<Agency> findByCode(String code);
}
