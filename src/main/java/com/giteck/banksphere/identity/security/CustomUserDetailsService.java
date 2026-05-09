package com.giteck.banksphere.identity.security;

import com.giteck.banksphere.identity.domain.*;
import com.giteck.banksphere.identity.domain.User;
import com.giteck.banksphere.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository repo;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) {
        User u = repo.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable"));
        List<SimpleGrantedAuthority> auth = new ArrayList<>();
        for (Role r : u.getRoles()) auth.add(new SimpleGrantedAuthority("ROLE_" + r.getName()));
        for (Permission p : u.getPermissions()) auth.add(new SimpleGrantedAuthority(p.getCode()));
        return org.springframework.security.core.userdetails.User.withUsername(u.getEmail()).password(u.getPasswordHash()).authorities(auth).disabled(!u.enabledForLogin()).accountLocked(!u.enabledForLogin()).build();
    }
}
