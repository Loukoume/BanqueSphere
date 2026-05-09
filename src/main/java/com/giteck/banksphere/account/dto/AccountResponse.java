package com.giteck.banksphere.account.dto;

import com.giteck.banksphere.account.domain.*;

import java.math.*;
import java.time.*;

public record AccountResponse(Long id, String accountNumber, String iban, String rib, AccountType type, String currency,
                              String label, BigDecimal balance, BigDecimal availableBalance, AccountStatus status,
                              LocalDateTime openedAt, BigDecimal dailyTransferLimit) {
}
