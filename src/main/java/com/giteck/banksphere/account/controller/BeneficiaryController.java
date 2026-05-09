package com.giteck.banksphere.account.controller;

import com.giteck.banksphere.account.dto.*;
import com.giteck.banksphere.account.mapper.AccountMapper;
import com.giteck.banksphere.account.service.BeneficiaryService;
import com.giteck.banksphere.shared.api.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/beneficiaries")
@RequiredArgsConstructor
public class BeneficiaryController {
    private final BeneficiaryService service;

    @PostMapping
    ResponseEntity<ApiResponse<BeneficiaryResponse>> create(@Valid @RequestBody BeneficiaryRequest r) {
        return ResponseEntity.status(201).body(ApiResponse.created("Bénéficiaire ajouté", AccountMapper.toBeneficiary(service.create(r))));
    }

    @GetMapping
    ApiResponse<?> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.ok("Bénéficiaires chargés", PageResponse.from(service.mine(PageRequest.of(page, size)).map(AccountMapper::toBeneficiary)));
    }

    @PutMapping("/{id}")
    ApiResponse<?> update(@PathVariable Long id, @Valid @RequestBody BeneficiaryRequest r) {
        return ApiResponse.ok("Bénéficiaire mis à jour", AccountMapper.toBeneficiary(service.update(id, r)));
    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
