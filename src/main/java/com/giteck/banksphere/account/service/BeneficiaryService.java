package com.giteck.banksphere.account.service;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.account.dto.BeneficiaryRequest;
import com.giteck.banksphere.account.repository.BeneficiaryRepository;
import com.giteck.banksphere.audit.aop.Audited;
import com.giteck.banksphere.shared.exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;

@Service
@RequiredArgsConstructor
public class BeneficiaryService {
    private final BeneficiaryRepository repo;
    private final AccountService accounts;

    @Transactional
    @Audited(action = "CREATE_BENEFICIARY", module = "BENEFICIARY")
    public Beneficiary create(BeneficiaryRequest r) {
        var owner = accounts.currentCustomer();
        if (repo.existsByOwnerAndAccountNumberAndStatusNot(owner, r.accountNumber(), BeneficiaryStatus.DELETED))
            throw new ConflictException("Bénéficiaire déjà existant");
        Beneficiary b = new Beneficiary();
        apply(r, b);
        b.setOwner(owner);
        b.setValidatedAt(LocalDateTime.now());
        return repo.save(b);
    }

    @Transactional(readOnly = true)
    public Page<Beneficiary> mine(Pageable p) {
        return repo.findByOwnerAndStatusNot(accounts.currentCustomer(), BeneficiaryStatus.DELETED, p);
    }

    @Transactional
    public Beneficiary update(Long id, BeneficiaryRequest r) {
        Beneficiary b = repo.findByIdAndOwner(id, accounts.currentCustomer()).orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire introuvable"));
        apply(r, b);
        return repo.save(b);
    }

    @Transactional
    public void delete(Long id) {
        Beneficiary b = repo.findByIdAndOwner(id, accounts.currentCustomer()).orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire introuvable"));
        b.setStatus(BeneficiaryStatus.DELETED);
        repo.save(b);
    }

    private void apply(BeneficiaryRequest r, Beneficiary b) {
        b.setLabel(r.label());
        b.setBeneficiaryType(r.beneficiaryType());
        b.setBankName(r.bankName());
        b.setBankCode(r.bankCode());
        b.setAccountNumber(r.accountNumber());
        b.setIban(r.iban());
        b.setPhoneNumber(r.phoneNumber());
        b.setEmail(r.email());
        b.setIsFavorite(Boolean.TRUE.equals(r.favorite()));
    }
}
