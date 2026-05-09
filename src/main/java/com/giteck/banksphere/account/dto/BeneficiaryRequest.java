package com.giteck.banksphere.account.dto;

import com.giteck.banksphere.account.domain.BeneficiaryType;
import jakarta.validation.constraints.*;

public record BeneficiaryRequest(@NotBlank String label, @NotNull BeneficiaryType beneficiaryType, String bankName,
                                 String bankCode, @NotBlank String accountNumber, String iban, String phoneNumber,
                                 String email, Boolean favorite) {
}
