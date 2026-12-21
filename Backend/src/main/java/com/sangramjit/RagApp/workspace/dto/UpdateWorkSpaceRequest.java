package com.sangramjit.RagApp.workspace.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateWorkSpaceRequest(
        @Size(max = 30)
        String name,

        @Size(max = 300)
        String description,

        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "color must be a hex value like #166A76")
        String color
) {
}
