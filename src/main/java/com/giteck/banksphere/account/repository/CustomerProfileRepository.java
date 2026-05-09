package com.giteck.banksphere.account.repository;

import com.giteck.banksphere.account.domain.CustomerProfile;
import com.giteck.banksphere.identity.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface CustomerProfileRepository extends JpaRepository<CustomerProfile, Long> {
    Optional<CustomerProfile> findByUser(User user);

    Optional<CustomerProfile> findByUserEmail(String email);
}
