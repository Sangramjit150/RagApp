package com.sangramjit.RagApp.ai.retrieve.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record SearchChunkRequest(
        @NotBlank @Size(max = 2000) String query,
        List<UUID> documentIds,
        @Positive Integer defaultTopK
) {
}
