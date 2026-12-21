package com.sangramjit.RagApp.message.dto;

import com.sangramjit.RagApp.message.Message;

import java.time.Instant;
import java.util.UUID;

public record MessageResponse(
        UUID id,
        String role,
        String content,
        String status,
        long seq,
        Instant createdAt
) {

    public static MessageResponse from(Message m) {
        return new MessageResponse(m.getId(), m.getRole().name(), m.getContent(),
                m.getStatus().name(), m.getSeq(), m.getCreatedAt());
    }
}
