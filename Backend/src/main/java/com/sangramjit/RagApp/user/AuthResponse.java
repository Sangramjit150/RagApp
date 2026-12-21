package com.sangramjit.RagApp.user;

import com.sangramjit.RagApp.user.dto.UserResponse;

public record AuthResponse(
        String accessToken,
        UserResponse response
) {
}
