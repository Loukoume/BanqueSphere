package com.giteck.banksphere.account.dto;

import com.giteck.banksphere.account.domain.AccountStatus;
import jakarta.validation.constraints.NotNull;

public record AccountStatusUpdateRequest(@NotNull AccountStatus status) {
}
