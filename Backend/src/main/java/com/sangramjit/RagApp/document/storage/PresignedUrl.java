package com.sangramjit.RagApp.document.storage;

import java.time.Instant;

public record PresignedUrl(String url, Instant expiresAt) {
}
