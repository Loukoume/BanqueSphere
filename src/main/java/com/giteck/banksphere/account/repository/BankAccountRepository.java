package com.giteck.banksphere.account.repository;

import com.giteck.banksphere.account.domain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    boolean existsByAccountNumber(String n);

    Optional<BankAccount> findByAccountNumber(String n);

    Page<BankAccount> findByCustomer(CustomerProfile c, Pageable p);

    long countByStatus(AccountStatus s);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from BankAccount a where a.id=:id")
    Optional<BankAccount> findLockedById(@Param("id") Long id);
}
