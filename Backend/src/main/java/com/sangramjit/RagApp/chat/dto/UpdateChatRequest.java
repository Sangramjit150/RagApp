package com.sangramjit.RagApp.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateChatRequest(
        @NotBlank @Size(max = 200)
        String title
) {
}
