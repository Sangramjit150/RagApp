package com.sangramjit.RagApp.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record AttachDocumentsRequest(
        @NotEmpty
        List<UUID>docIds
) {
}
