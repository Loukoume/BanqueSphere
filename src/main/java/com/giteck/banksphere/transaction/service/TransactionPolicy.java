package com.giteck.banksphere.transaction.service;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.shared.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.math.*;

@Component
public class TransactionPolicy {

    public void positive(BigDecimal a) {
        if (a == null || a.compareTo(BigDecimal.ZERO) <= 0) throw new BusinessException("Montant invalide");
    }

    public void debitAllowed(BankAccount a) {
        if (a.getStatus() != AccountStatus.ACTIVE) throw new BusinessException("Compte source non actif");
    }

    public void creditAllowed(BankAccount a) {
        if (a.getStatus() != AccountStatus.ACTIVE) throw new BusinessException("Compte cible non actif");
    }

    public void funds(BankAccount a, BigDecimal d) {
        if (a.getBalance().compareTo(d) < 0) throw new BusinessException("Solde insuffisant");
    }

    public void daily(BigDecimal done, BigDecimal amount, BigDecimal limit) {
        if (limit != null && done.add(amount).compareTo(limit) > 0)
            throw new BusinessException("Plafond journalier dépassé");
    }
}
