package com.giteck.banksphere.shared.util;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class ReferenceGenerator {
    private static final SecureRandom R = new SecureRandom();
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private ReferenceGenerator() {
    }

    public static String customerNumber() {
        return "CUS" + num(9);
    }

    public static String accountNumber() {
        return "220" + num(10);
    }

    public static String iban(String a) {
        return "TG53BANK" + a;
    }

    public static String rib(String a) {
        return "RIB-TG-" + a;
    }

    public static String txRef() {
        return "TRX" + LocalDateTime.now().format(F) + num(5);
    }

    public static String docNo() {
        return "DOC" + LocalDateTime.now().format(F) + num(4);
    }

    private static String num(int n) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < n; i++) b.append(R.nextInt(10));
        return b.toString();
    }
}
