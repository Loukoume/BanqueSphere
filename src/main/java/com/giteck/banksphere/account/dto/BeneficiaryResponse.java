package com.giteck.banksphere.account.dto;

import com.giteck.banksphere.account.domain.*;

import java.time.*;

public record BeneficiaryResponse(Long id, String label, BeneficiaryType beneficiaryType, String bankName,
                                  String accountNumber, String iban, BeneficiaryStatus status, Boolean favorite,
                                  LocalDateTime validatedAt) {
}
