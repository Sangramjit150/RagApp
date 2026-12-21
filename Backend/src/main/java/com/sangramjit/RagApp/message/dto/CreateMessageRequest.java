package com.sangramjit.RagApp.message.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateMessageRequest(
        @NotBlank(message = "Content must not be blank")
        String content
) {
}
