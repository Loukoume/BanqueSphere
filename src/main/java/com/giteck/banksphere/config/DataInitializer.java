package com.giteck.banksphere.config;

import com.giteck.banksphere.account.domain.*;
import com.giteck.banksphere.account.repository.*;
import com.giteck.banksphere.identity.domain.*;
import com.giteck.banksphere.identity.domain.Role;
import com.giteck.banksphere.identity.repository.*;
import com.giteck.banksphere.referential.domain.*;
import com.giteck.banksphere.referential.repository.*;
import com.giteck.banksphere.setting.domain.*;
import com.giteck.banksphere.setting.repository.*;
import com.giteck.banksphere.shared.domain.Address;
import com.giteck.banksphere.shared.util.ReferenceGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.*;
import java.time.*;

@Configuration
@RequiredArgsConstructor
@Profile({"dev", "test"})
public class DataInitializer {
    private final RoleRepository roles;
    private final UserRepository users;
    private final AgencyRepository agencies;
    private final CustomerProfileRepository profiles;
    private final BankAccountRepository accounts;
    private final SystemSettingRepository settings;
    private final PasswordEncoder encoder;

    @Bean
    CommandLineRunner initDemoData() {
        return args -> {
            role("CLIENT", "Client", "Accès client");
            role("AGENT", "Agent", "Accès agent");
            role("ADMIN", "Administrateur", "Administration");
            setting("INITIAL_BALANCE", "25000", SettingValueType.DECIMAL, "BANKING", "Solde initial");
            setting("DEFAULT_CURRENCY", "XOF", SettingValueType.STRING, "BANKING", "Devise");
            setting("TRANSFER_FEE", "500", SettingValueType.DECIMAL, "TRANSACTION", "Frais");
            setting("DAILY_TRANSFER_LIMIT", "2000000", SettingValueType.DECIMAL, "TRANSACTION", "Plafond");
            setting("STRONG_VALIDATION_THRESHOLD", "500000", SettingValueType.DECIMAL, "SECURITY", "Seuil OTP");
            setting("EXTERNAL_TRANSFERS_ENABLED", "true", SettingValueType.BOOLEAN, "TRANSACTION", "Virements externes");
            Agency a = agency();
            user("admin@banksphere.local", "Admin", "Principal", "90000001", "ADMIN", a);
            user("agent@banksphere.local", "Agent", "Guichet", "90000002", "AGENT", a);
            User c = user("client@banksphere.local", "Afi", "Mensah", "90000003", "CLIENT", a);
            if (profiles.findByUser(c).isEmpty()) {
                CustomerProfile p = new CustomerProfile();
                p.setUser(c);
                p.setSegment(CustomerSegment.PREMIUM);
                p.setResidencyCountry("Togo");
                p = profiles.save(p);
                account(p, a, AccountType.CURRENT, "Compte courant", new BigDecimal("1500000"));
                account(p, a, AccountType.SAVINGS, "Compte épargne", new BigDecimal("500000"));
            }
        };
    }

    private void role(String n, String l, String d) {
        if (!roles.existsByName(n)) roles.save(new Role(n, l, d, true));
    }

    private Agency agency() {
        return agencies.findByCode("LOME-CENTRE").orElseGet(() -> {
            Agency a = new Agency();
            a.setCode("LOME-CENTRE");
            a.setName("Agence Lomé Centre");
            a.setAddress(new Address("Boulevard du Mono", null, "Lomé", "Maritime", "Togo", null));
            a.setStatus(AgencyStatus.ACTIVE);
            a.setOpenedAt(LocalDate.of(2026, 1, 1));
            return agencies.save(a);
        });
    }

    private User user(String e, String f, String l, String phone, String role, Agency a) {
        return users.findByEmail(e).orElseGet(() -> {
            User u = new User();
            u.setCustomerNumber(ReferenceGenerator.customerNumber());
            u.setFirstName(f);
            u.setLastName(l);
            u.setEmail(e);
            u.setPhoneNumber(phone);
            u.setPasswordHash(encoder.encode("Password@123"));
            u.setAgency(a);
            u.setAddress(new Address("Rue demo", null, "Lomé", "Maritime", "Togo", null));
            u.getRoles().add(roles.findByName(role).orElseThrow());
            return users.save(u);
        });
    }

    private void account(CustomerProfile p, Agency ag, AccountType t, String label, BigDecimal bal) {
        BankAccount a = new BankAccount();
        a.setCustomer(p);
        a.setAgency(ag);
        a.setType(t);
        a.setLabel(label);
        a.setCurrency("XOF");
        a.setBalance(bal);
        a.setAvailableBalance(bal);
        a.setDailyTransferLimit(new BigDecimal("2000000"));
        a.setOpenedAt(LocalDateTime.now());
        String n = ReferenceGenerator.accountNumber();
        a.setAccountNumber(n);
        a.setIban(ReferenceGenerator.iban(n));
        a.setRib(ReferenceGenerator.rib(n));
        accounts.save(a);
    }

    private void setting(String k, String v, SettingValueType type, String c, String d) {
        if (!settings.existsBySettingKey(k)) {
            SystemSetting s = new SystemSetting();
            s.setSettingKey(k);
            s.setSettingValue(v);
            s.setValueType(type);
            s.setCategory(c);
            s.setDescription(d);
            s.setUpdatedAtBusiness(LocalDateTime.now());
            settings.save(s);
        }
    }
}
