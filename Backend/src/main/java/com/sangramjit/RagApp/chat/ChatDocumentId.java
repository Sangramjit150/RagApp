package com.sangramjit.RagApp.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class ChatDocumentId implements Serializable {
    @Column(name = "chat_id")
    private UUID chatId;
    @Column(name = "document_id")
    private UUID documentId;
}
