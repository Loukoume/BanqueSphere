package com.giteck.banksphere.account.repository;

import com.giteck.banksphere.account.domain.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface BeneficiaryRepository extends JpaRepository<Beneficiary, Long> {
    Page<Beneficiary> findByOwnerAndStatusNot(CustomerProfile o, BeneficiaryStatus s, Pageable p);

    Optional<Beneficiary> findByIdAndOwner(Long id, CustomerProfile o);

    boolean existsByOwnerAndAccountNumberAndStatusNot(CustomerProfile o, String a, BeneficiaryStatus s);
}
