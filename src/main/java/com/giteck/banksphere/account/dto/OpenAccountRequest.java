package com.giteck.banksphere.account.dto;

import com.giteck.banksphere.account.domain.AccountType;
import jakarta.validation.constraints.*;

import java.math.*;

public record OpenAccountRequest(@NotNull Long customerProfileId, @NotNull AccountType type, String label,
                                 String currency, BigDecimal initialBalance, BigDecimal dailyTransferLimit) {
}
