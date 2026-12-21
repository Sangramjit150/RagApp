package com.sangramjit.RagApp.message;

import com.sangramjit.RagApp.chat.Chat;
import com.sangramjit.RagApp.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
public class Message extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id",nullable = false)
    private Chat chat;

    @Column(name = "author_id")
    private UUID authorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 12)
    private MessageRole role;

    @Column(nullable = false,columnDefinition = "text")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false,length = 20)
    private MessageStatus status;

    @Column(nullable = false)
    private long seq;

    public static Message assistantMessage(
            Chat chat,
            String content,
            MessageStatus status,
            long seq
    ){
        Message m=new Message();
        m.setChat(chat);
        m.setContent(content);
        m.setStatus(status);
        m.setRole(MessageRole.ASSISTANT);
        m.setSeq(seq);
        return m;
    }

    public static Message userMessage(
            Chat chat,
            String content,
            MessageStatus status,
            long seq
    ){
        Message m=new Message();
        m.setChat(chat);
        m.setContent(content);
        m.setStatus(status);
        m.setRole(MessageRole.USER);
        m.setSeq(seq);
        return m;
    }

}
