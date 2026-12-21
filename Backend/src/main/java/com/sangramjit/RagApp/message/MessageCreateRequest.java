package com.sangramjit.RagApp.message;

import jakarta.validation.constraints.NotBlank;

public record MessageCreateRequest(
        @NotBlank
        String content
) {
}
