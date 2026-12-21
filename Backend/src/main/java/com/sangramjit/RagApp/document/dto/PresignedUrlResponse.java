package com.sangramjit.RagApp.document.dto;

import java.time.Instant;

public record PresignedUrlResponse(
        String url, Instant expiresAt
        ) {
}
