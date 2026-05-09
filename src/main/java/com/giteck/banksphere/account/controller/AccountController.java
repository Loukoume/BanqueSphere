package com.giteck.banksphere.account.controller;

import com.giteck.banksphere.account.dto.*;
import com.giteck.banksphere.account.mapper.AccountMapper;
import com.giteck.banksphere.account.service.AccountService;
import com.giteck.banksphere.shared.api.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    private final AccountService service;

    @GetMapping
    ApiResponse<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok("Comptes chargés", PageResponse.from(service.mine(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "openedAt"))).map(AccountMapper::toAccount)));
    }

    @GetMapping("/{id}")
    ApiResponse<AccountResponse> get(@PathVariable Long id) {
        return ApiResponse.ok("Compte chargé", AccountMapper.toAccount(service.get(id)));
    }

    @PostMapping
    ResponseEntity<ApiResponse<AccountResponse>> open(@Valid @RequestBody OpenAccountRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.created("Compte ouvert", AccountMapper.toAccount(service.open(r))));
    }

    @PatchMapping("/{id}/status")
    ApiResponse<AccountResponse> status(@PathVariable Long id, @Valid @RequestBody AccountStatusUpdateRequest r) {
        return ApiResponse.ok("Statut mis à jour", AccountMapper.toAccount(service.status(id, r.status())));
    }
}
