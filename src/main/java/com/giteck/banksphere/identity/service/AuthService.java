package com.giteck.banksphere.identity.service;

import com.giteck.banksphere.account.domain.CustomerProfile;
import com.giteck.banksphere.account.repository.CustomerProfileRepository;
import com.giteck.banksphere.account.service.AccountService;
import com.giteck.banksphere.audit.aop.Audited;
import com.giteck.banksphere.identity.domain.*;
import com.giteck.banksphere.identity.dto.*;
import com.giteck.banksphere.identity.repository.*;
import com.giteck.banksphere.identity.security.JwtService;
import com.giteck.banksphere.referential.repository.AgencyRepository;
import com.giteck.banksphere.shared.domain.Address;
import com.giteck.banksphere.shared.exception.*;
import com.giteck.banksphere.shared.util.ReferenceGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.stream.*;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository users;
    private final RoleRepository roles;
    private final CustomerProfileRepository profiles;
    private final AgencyRepository agencies;
    private final AccountService accounts;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final AuthenticationManager auth;

    @Transactional
    @Audited(action = "REGISTER_CLIENT", module = "IDENTITY")
    public AuthResponse register(RegisterRequest r) {
        if (users.existsByEmail(r.email())) throw new ConflictException("Email déjà utilisé");
        if (users.existsByPhoneNumber(r.phoneNumber())) throw new ConflictException("Téléphone déjà utilisé");
        Role client = roles.findByName("CLIENT").orElseThrow();

        User u = new User();
        String cn;
        do {
            cn = ReferenceGenerator.customerNumber();
        } while (users.existsByCustomerNumber(cn));

        u.setCustomerNumber(cn);
        u.setFirstName(r.firstName());
        u.setLastName(r.lastName());
        u.setEmail(r.email().toLowerCase());
        u.setPhoneNumber(r.phoneNumber());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setKycReference(r.kycReference());
        u.setBirthDate(r.birthDate());
        u.setAddress(new Address(r.street(), null, r.city() == null ? "Lomé" : r.city(), null, r.country() == null ? "Togo" : r.country(), null));
        u.getRoles().add(client);
        agencies.findByCode("LOME-CENTRE").ifPresent(u::setAgency);
        u = users.save(u);
        CustomerProfile p = new CustomerProfile();
        p.setUser(u);
        p.setResidencyCountry("Togo");
        p = profiles.save(p);
        accounts.createDefaultAccount(p);
        return response(u, jwt.generate(u));
    }

    @Transactional
    @Audited(action = "LOGIN", module = "IDENTITY")
    public AuthResponse login(LoginRequest r) {
        auth.authenticate(new UsernamePasswordAuthenticationToken(r.email(), r.password()));
        User u = users.findByEmail(r.email().toLowerCase()).orElseThrow(() -> new BusinessException("Identifiants invalides"));
        u.setLastLoginAt(LocalDateTime.now());
        users.save(u);
        return response(u, jwt.generate(u));
    }

    private AuthResponse response(User u, String token) {
        return new AuthResponse(token, "Bearer", jwt.expirationSeconds(), u.getId(), u.getEmail(), u.getFirstName() + " " + u.getLastName(), u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
    }
}
