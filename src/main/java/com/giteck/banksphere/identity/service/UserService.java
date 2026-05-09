package com.giteck.banksphere.identity.service;

import com.giteck.banksphere.audit.aop.Audited;
import com.giteck.banksphere.identity.domain.*;
import com.giteck.banksphere.identity.dto.UpdateProfileRequest;
import com.giteck.banksphere.identity.repository.UserRepository;
import com.giteck.banksphere.shared.domain.Address;
import com.giteck.banksphere.shared.exception.*;
import com.giteck.banksphere.shared.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository repo;

    @Transactional(readOnly = true)
    public User current() {
        return repo.findByEmail(SecurityUtils.currentUsername()).orElseThrow(() -> new ResourceNotFoundException("Utilisateur courant introuvable"));
    }

    @Transactional
    @Audited(action = "UPDATE_PROFILE", module = "IDENTITY")
    public User update(UpdateProfileRequest r) {
        User u = current();
        u.setFirstName(r.firstName());
        u.setLastName(r.lastName());
        if (r.email() != null) u.setEmail(r.email().toLowerCase());
        if (r.phoneNumber() != null) u.setPhoneNumber(r.phoneNumber());
        u.setAddress(new Address(r.street(), null, r.city(), null, r.country(), null));
        return repo.save(u);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('ADMIN')")
    public Page<User> list(Pageable p) {
        return repo.findAll(p);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public User status(Long id, UserStatus s) {
        User u = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        u.setStatus(s);
        return repo.save(u);
    }
}
