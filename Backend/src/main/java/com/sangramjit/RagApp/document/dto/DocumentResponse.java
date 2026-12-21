package com.sangramjit.RagApp.document.dto;

import com.sangramjit.RagApp.document.Document;

import java.time.Instant;
import java.util.UUID;

public record DocumentResponse(
        UUID id,
        String displayName,
        String originalFilename,
        String sourceType,
        String mimeType,
        long sizeBytes,
        String status,
        Integer pageCount,
        Integer charCount,
        String errorCode,
        String errorMessage,
        Instant createdAt,
        Instant updatedAt
) {
public static DocumentResponse getResponse(Document document){
    return new DocumentResponse(
            document.getId(),document.getDisplayName(),document.getOriginalFileName(),
            document.getSourceType().name(),document.getMimeType(),document.getSizeBytes(),
            document.getStatus().name(),document.getPageCount(),document.getCharCount(),
            document.getErrorCode(),document.getErrorMessage(),document.getCreatedAt(),
            document.getUpdatedAt()
    );
}
}
