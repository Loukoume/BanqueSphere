package com.giteck.banksphere.transaction.service;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.account.repository.*;
import com.giteck.banksphere.identity.repository.UserRepository;
import com.giteck.banksphere.shared.security.SecurityUtils;
import com.giteck.banksphere.transaction.domain.TransactionStatus;
import com.giteck.banksphere.transaction.dto.*;
import com.giteck.banksphere.transaction.mapper.TransactionMapper;
import com.giteck.banksphere.transaction.repository.BankTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;

@Service
@RequiredArgsConstructor
public class DashboardService {
    private final BankAccountRepository accounts;
    private final CustomerProfileRepository profiles;
    private final UserRepository users;
    private final BankTransactionRepository transactions;

    @Transactional(readOnly = true)
    public DashboardResponse client() {
        var u = users.findByEmail(SecurityUtils.currentUsername()).orElseThrow();
        var c = profiles.findByUser(u).orElseThrow();
        var p = accounts.findByCustomer(c, PageRequest.of(0, 100));
        BigDecimal total = p.stream().map(BankAccount::getBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
        long active = p.stream().filter(a -> a.getStatus() == AccountStatus.ACTIVE).count();
        var recent = transactions.findByInitiatedBy(u, PageRequest.of(0, 5, Sort.by(Sort.Direction.DESC, "executedAt"))).map(TransactionMapper::toResponse).getContent();
        return new DashboardResponse(total, active, transactions.findByInitiatedBy(u, PageRequest.of(0, 1)).getTotalElements(), recent);
    }

    @Transactional(readOnly = true)
    public AdminDashboardResponse admin() {
        return new AdminDashboardResponse(profiles.count(), accounts.countByStatus(AccountStatus.ACTIVE), transactions.countByStatus(TransactionStatus.SUCCESS), transactions.sumFeesCollected());
    }
}
