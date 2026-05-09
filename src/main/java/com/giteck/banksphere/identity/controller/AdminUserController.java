package com.giteck.banksphere.identity.controller;

import com.giteck.banksphere.identity.dto.*;
import com.giteck.banksphere.identity.mapper.UserMapper;
import com.giteck.banksphere.identity.service.UserService;
import com.giteck.banksphere.shared.api.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {
    private final UserService service;

    @GetMapping
    ApiResponse<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok("Utilisateurs chargés", PageResponse.from(service.list(PageRequest.of(page, size, Sort.by("lastName"))).map(UserMapper::toResponse)));
    }

    @PatchMapping("/{id}/status")
    ApiResponse<?> status(@PathVariable Long id, @Valid @RequestBody UserStatusUpdateRequest r) {
        return ApiResponse.ok("Statut mis à jour", UserMapper.toResponse(service.status(id, r.status())));
    }
}
