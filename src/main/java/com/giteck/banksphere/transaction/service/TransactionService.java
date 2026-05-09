package com.giteck.banksphere.transaction.service;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.account.repository.*;
import com.giteck.banksphere.account.service.AccountService;
import com.giteck.banksphere.audit.aop.Audited;
import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.identity.repository.UserRepository;
import com.giteck.banksphere.setting.service.SettingService;
import com.giteck.banksphere.shared.exception.*;
import com.giteck.banksphere.shared.security.SecurityUtils;
import com.giteck.banksphere.shared.util.ReferenceGenerator;
import com.giteck.banksphere.transaction.domain.*;
import com.giteck.banksphere.transaction.dto.*;
import com.giteck.banksphere.transaction.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.*;
import java.time.*;

@Service
@RequiredArgsConstructor
public class TransactionService {
    private final BankAccountRepository accounts;
    private final BeneficiaryRepository beneficiaries;
    private final BankTransactionRepository transactions;
    private final AccountEntryRepository entries;
    private final UserRepository users;
    private final AccountService accountService;
    private final SettingService settings;
    private final TransactionPolicy policy;

    @Transactional
    @Audited(action = "TRANSFER", module = "TRANSACTION")
    public BankTransaction transfer(TransferRequest r) {
        policy.positive(r.amount());
        User u = currentUser();
        CustomerProfile customer = accountService.currentCustomer();
        BankAccount source = lock(r.sourceAccountId());
        if (!source.getCustomer().getId().equals(customer.getId()))
            throw new BusinessException("Compte source non autorisé", org.springframework.http.HttpStatus.FORBIDDEN);

        policy.debitAllowed(source);
        BigDecimal fee = settings.dec("TRANSFER_FEE", new BigDecimal("500"));
        BigDecimal threshold = settings.dec("STRONG_VALIDATION_THRESHOLD", new BigDecimal("500000"));
        boolean otp = r.amount().compareTo(threshold) >= 0;
        if (otp && !"123456".equals(r.otpCode())) throw new BusinessException("OTP requis : 123456");
        BigDecimal total = r.amount().add(fee);

        policy.funds(source, total);
        BigDecimal daily = transactions.sumDailyTransfers(source, LocalDateTime.now().with(LocalTime.MIN), LocalDateTime.now().with(LocalTime.MAX));
        policy.daily(daily, r.amount(), source.getDailyTransferLimit());
        BankTransaction tx = new BankTransaction();
        tx.setReference(ReferenceGenerator.txRef());
        tx.setAmount(r.amount());
        tx.setFeeAmount(fee);
        tx.setNetAmount(r.amount());
        tx.setCurrency(source.getCurrency());
        tx.setSourceAccount(source);
        tx.setReason(r.reason());
        tx.setInitiatedBy(u);
        tx.setOtpValidated(otp);
        BigDecimal sourceBefore = source.getBalance();
        source.setBalance(sourceBefore.subtract(total));
        source.setAvailableBalance(source.getBalance());
        if (r.targetAccountId() != null) {
            BankAccount target = lock(r.targetAccountId());
            if (target.getId().equals(source.getId())) throw new BusinessException("Comptes identiques");
            policy.creditAllowed(target);
            BigDecimal tb = target.getBalance();
            target.setBalance(tb.add(r.amount()));
            target.setAvailableBalance(target.getBalance());
            tx.setTargetAccount(target);
            tx.setType(TransactionType.TRANSFER_INTERNAL);
        } else if (r.beneficiaryId() != null) {
            if (!settings.bool("EXTERNAL_TRANSFERS_ENABLED", true))
                throw new BusinessException("Virements externes désactivés");
            Beneficiary b = beneficiaries.findByIdAndOwner(r.beneficiaryId(), customer).orElseThrow(() -> new ResourceNotFoundException("Bénéficiaire introuvable"));
            if (b.getStatus() != BeneficiaryStatus.ACTIVE) throw new BusinessException("Bénéficiaire non actif");
            tx.setBeneficiary(b);
            tx.setType(TransactionType.TRANSFER_EXTERNAL);
        } else throw new BusinessException("Compte cible ou bénéficiaire requis");
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setExecutedAt(LocalDateTime.now());
        BankTransaction saved = transactions.save(tx);
        entry(saved, source, EntryType.DEBIT, r.amount(), sourceBefore, sourceBefore.subtract(r.amount()), "Débit virement", counterparty(saved));
        if (fee.compareTo(BigDecimal.ZERO) > 0)
            entry(saved, source, EntryType.FEE, fee, sourceBefore.subtract(r.amount()), source.getBalance(), "Frais", null);
        if (saved.getTargetAccount() != null) {
            BankAccount t = saved.getTargetAccount();
            entry(saved, t, EntryType.CREDIT, r.amount(), t.getBalance().subtract(r.amount()), t.getBalance(), "Crédit virement", source.getAccountNumber());
            accounts.save(t);
        }
        accounts.save(source);
        return saved;
    }

    @Transactional
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    public BankTransaction deposit(DepositWithdrawRequest r) {
        return cash(r, TransactionType.DEPOSIT);
    }

    @Transactional
    @PreAuthorize("hasAnyRole('AGENT','ADMIN')")
    public BankTransaction withdraw(DepositWithdrawRequest r) {
        return cash(r, TransactionType.WITHDRAWAL);
    }

    private BankTransaction cash(DepositWithdrawRequest r, TransactionType type) {
        policy.positive(r.amount());
        BankAccount a = lock(r.accountId());
        User u = currentUser();
        BigDecimal before = a.getBalance();
        if (type == TransactionType.WITHDRAWAL) {
            policy.debitAllowed(a);
            policy.funds(a, r.amount());
            a.setBalance(before.subtract(r.amount()));
        } else {
            policy.creditAllowed(a);
            a.setBalance(before.add(r.amount()));
        }
        a.setAvailableBalance(a.getBalance());
        BankTransaction tx = new BankTransaction();
        tx.setReference(ReferenceGenerator.txRef());
        tx.setType(type);
        tx.setSourceAccount(a);
        tx.setAmount(r.amount());
        tx.setFeeAmount(BigDecimal.ZERO);
        tx.setNetAmount(r.amount());
        tx.setCurrency(a.getCurrency());
        tx.setStatus(TransactionStatus.SUCCESS);
        tx.setReason(r.reason());
        tx.setExecutedAt(LocalDateTime.now());
        tx.setInitiatedBy(u);
        BankTransaction saved = transactions.save(tx);
        entry(saved, a, type == TransactionType.DEPOSIT ? EntryType.CREDIT : EntryType.DEBIT, r.amount(), before, a.getBalance(), type.name(), null);
        accounts.save(a);
        return saved;
    }

    @Transactional(readOnly = true)
    public Page<BankTransaction> mine(Pageable p) {
        return transactions.findByInitiatedBy(currentUser(), p);
    }

    @Transactional(readOnly = true)
    public BankTransaction byRef(String r) {
        return transactions.findByReference(r).orElseThrow(() -> new ResourceNotFoundException("Transaction introuvable"));
    }

    private BankAccount lock(Long id) {
        return accounts.findLockedById(id).orElseThrow(() -> new ResourceNotFoundException("Compte introuvable"));
    }

    private User currentUser() {
        return users.findByEmail(SecurityUtils.currentUsername()).orElseThrow(() -> new ResourceNotFoundException("Utilisateur courant introuvable"));
    }

    private void entry(BankTransaction tx, BankAccount a, EntryType t, BigDecimal amt, BigDecimal before, BigDecimal after, String d, String cp) {
        AccountEntry e = new AccountEntry();
        e.setTransaction(tx);
        e.setAccount(a);
        e.setEntryType(t);
        e.setAmount(amt);
        e.setBalanceBefore(before);
        e.setBalanceAfter(after);
        e.setEntryDate(LocalDateTime.now());
        e.setDescription(d);
        e.setCounterpartyAccountNumber(cp);
        entries.save(e);
    }

    private String counterparty(BankTransaction t) {
        return t.getTargetAccount() != null ? t.getTargetAccount().getAccountNumber() : (t.getBeneficiary() != null ? t.getBeneficiary().getAccountNumber() : null);
    }
}
