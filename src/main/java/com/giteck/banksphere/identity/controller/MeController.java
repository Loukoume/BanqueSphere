package com.giteck.banksphere.identity.controller;

import com.giteck.banksphere.identity.dto.*;
import com.giteck.banksphere.identity.mapper.UserMapper;
import com.giteck.banksphere.identity.service.UserService;
import com.giteck.banksphere.shared.api.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {
    private final UserService service;

    @GetMapping
    ApiResponse<UserResponse> me() {
        return ApiResponse.ok("Profil chargé", UserMapper.toResponse(service.current()));
    }

    @PutMapping
    ApiResponse<UserResponse> update(@Valid @RequestBody UpdateProfileRequest r) {
        return ApiResponse.ok("Profil mis à jour", UserMapper.toResponse(service.update(r)));
    }
}
