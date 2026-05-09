package com.giteck.banksphere.account.service;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.account.dto.OpenAccountRequest;
import com.giteck.banksphere.account.repository.*;
import com.giteck.banksphere.audit.aop.Audited;
import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.identity.repository.UserRepository;
import com.giteck.banksphere.setting.service.SettingService;
import com.giteck.banksphere.shared.exception.*;
import com.giteck.banksphere.shared.security.SecurityUtils;
import com.giteck.banksphere.shared.util.ReferenceGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.*;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final BankAccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final UserRepository users;
    private final SettingService settings;

    @Transactional
    public BankAccount createDefaultAccount(CustomerProfile c) {
        BankAccount a = new BankAccount();
        a.setCustomer(c);
        a.setAgency(c.getUser().getAgency());
        a.setType(AccountType.CURRENT);
        a.setLabel("Compte courant principal");
        a.setCurrency(settings.str("DEFAULT_CURRENCY", "XOF"));
        a.setBalance(settings.dec("INITIAL_BALANCE", new BigDecimal("25000")));
        a.setAvailableBalance(a.getBalance());
        a.setDailyTransferLimit(settings.dec("DAILY_TRANSFER_LIMIT", new BigDecimal("2000000")));
        a.setOpenedAt(LocalDateTime.now());
        ref(a);
        return accounts.save(a);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Audited(action = "OPEN_ACCOUNT", module = "ACCOUNT")
    public BankAccount open(OpenAccountRequest r) {
        CustomerProfile c = profiles.findById(r.customerProfileId()).orElseThrow(() -> new ResourceNotFoundException("Profil client introuvable"));
        BankAccount a = new BankAccount();
        a.setCustomer(c);
        a.setAgency(c.getUser().getAgency());
        a.setType(r.type());
        a.setLabel(r.label() == null ? r.type().name() : r.label());
        a.setCurrency(r.currency() == null ? "XOF" : r.currency());
        BigDecimal initial = r.initialBalance() == null ? BigDecimal.ZERO : r.initialBalance();
        a.setBalance(initial);
        a.setAvailableBalance(initial);
        a.setDailyTransferLimit(r.dailyTransferLimit() == null ? settings.dec("DAILY_TRANSFER_LIMIT", new BigDecimal("2000000")) : r.dailyTransferLimit());
        a.setOpenedAt(LocalDateTime.now());
        ref(a);
        return accounts.save(a);
    }

    @Transactional(readOnly = true)
    public Page<BankAccount> mine(Pageable p) {
        return accounts.findByCustomer(currentCustomer(), p);
    }

    @Transactional(readOnly = true)
    public BankAccount get(Long id) {
        return accounts.findById(id).orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));
    }

    @Transactional
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    @Audited(action = "CHANGE_ACCOUNT_STATUS", module = "ACCOUNT")
    public BankAccount status(Long id, AccountStatus s) {
        BankAccount a = get(id);
        a.setStatus(s);
        if (s == AccountStatus.CLOSED) a.setClosedAt(LocalDateTime.now());
        return accounts.save(a);
    }

    @Transactional(readOnly = true)
    public CustomerProfile currentCustomer() {
        User u = users.findByEmail(SecurityUtils.currentUsername()).orElseThrow(() -> new ResourceNotFoundException("Utilisateur courant introuvable"));
        return profiles.findByUser(u).orElseThrow(() -> new BusinessException("Profil client absent"));
    }

    private void ref(BankAccount a) {
        String n;
        do {
            n = ReferenceGenerator.accountNumber();
        } while (accounts.existsByAccountNumber(n));
        a.setAccountNumber(n);
        a.setIban(ReferenceGenerator.iban(n));
        a.setRib(ReferenceGenerator.rib(n));
    }
}
