package com.giteck.banksphere.identity.mapper;

import com.giteck.banksphere.identity.domain.*;
import com.giteck.banksphere.identity.dto.UserResponse;

import java.util.stream.*;

public final class UserMapper {
    private UserMapper() {
    }

    public static UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getCustomerNumber(), u.getFirstName(), u.getLastName(), u.getEmail(), u.getPhoneNumber(), u.getStatus(), u.getKycStatus(), u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()), u.getLastLoginAt());
    }
}
