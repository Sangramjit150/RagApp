package com.sangramjit.RagApp.user.dto;

import com.sangramjit.RagApp.user.Role;
import com.sangramjit.RagApp.user.User;

import java.time.Instant;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String fullName,
        String role,
        boolean emailVerified,
        Instant createdAt
) {

    public static UserResponse getResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                user.getRole().toString(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }
}
