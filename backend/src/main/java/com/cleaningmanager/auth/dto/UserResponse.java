package com.cleaningmanager.auth.dto;

import com.cleaningmanager.security.AppUserDetails;
import com.cleaningmanager.user.Role;
import com.cleaningmanager.user.User;

import java.util.List;

public record UserResponse(
        Long id,
        String username,
        String displayName,
        List<String> roles
) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRoles().stream().map(Role::name).sorted().toList()
        );
    }

    public static UserResponse from(AppUserDetails principal) {
        return new UserResponse(
                principal.id(),
                principal.username(),
                principal.displayName(),
                principal.roles().stream().map(Role::name).sorted().toList()
        );
    }
}
