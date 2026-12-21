package com.sangramjit.RagApp.chat;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "chat-documents")
public class ChatDocument {

    @EmbeddedId
    private ChatDocumentId id;

    @Column(name = "attached_by",nullable = false)
    private UUID attachedBy;

    @Column(name = "attached_at",nullable = false)
    private Instant attachedAt=Instant.now();

    public static ChatDocument attach(UUID chatId,UUID documentId,UUID attachedBy){
        ChatDocument chatDocument=new ChatDocument();
        chatDocument.setId(new ChatDocumentId(chatId, documentId));
        chatDocument.setAttachedBy(attachedBy);
        return chatDocument;
    }
}
