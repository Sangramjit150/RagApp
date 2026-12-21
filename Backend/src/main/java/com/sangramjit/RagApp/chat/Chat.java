package com.sangramjit.RagApp.chat;

import com.sangramjit.RagApp.common.SoftDeletableEntity;
import com.sangramjit.RagApp.workspace.WorkSpace;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "chats")
@NoArgsConstructor
public class Chat extends SoftDeletableEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workspace_id",nullable = false)
    private WorkSpace workSpace;

    @Column(name = "created_by",nullable = false)
    private UUID createdBy;

    @Column(length = 200,nullable = false)
    private String title="New Chat";

    @Column(name = "message_count",nullable = false)
    private int messageCount=0;

    @Column(name = "last_message_at")
    private Instant lastMessageAt;

    public static Chat create(WorkSpace workSpace,UUID createdBy,String title){
        Chat chat=new Chat();
        chat.setWorkSpace(workSpace);
        chat.setCreatedBy(createdBy);
        if(title!=null && !title.isBlank()){
            chat.setTitle(title.trim());
        }
        return chat;
    }
    
}
