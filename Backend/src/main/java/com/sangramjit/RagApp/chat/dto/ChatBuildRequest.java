package com.sangramjit.RagApp.chat.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record ChatBuildRequest(
    @Size(max = 200)
    String title,
    List<UUID>documentIds
) {
}
