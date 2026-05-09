package com.giteck.banksphere.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

@ConfigurationProperties(prefix = "banksphere.business")
public record BusinessProperties(BigDecimal defaultInitialBalance,
                                 String defaultCurrency,
                                 BigDecimal defaultTransferFee,
                                 BigDecimal defaultDailyTransferLimit,
                                 BigDecimal strongValidationThreshold,
                                 boolean externalTransfersEnabled,
                                 String documentStoragePath)
{
}
