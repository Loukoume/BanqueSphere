package com.giteck.banksphere.account.mapper;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.account.dto.*;

public final class AccountMapper {
    private AccountMapper() {
    }

    public static AccountResponse toAccount(BankAccount a) {
        return new AccountResponse(a.getId(), a.getAccountNumber(), a.getIban(), a.getRib(), a.getType(), a.getCurrency(), a.getLabel(), a.getBalance(), a.getAvailableBalance(), a.getStatus(), a.getOpenedAt(), a.getDailyTransferLimit());
    }

    public static BeneficiaryResponse toBeneficiary(Beneficiary b) {
        return new BeneficiaryResponse(b.getId(), b.getLabel(), b.getBeneficiaryType(), b.getBankName(), b.getAccountNumber(), b.getIban(), b.getStatus(), b.getIsFavorite(), b.getValidatedAt());
    }
}
