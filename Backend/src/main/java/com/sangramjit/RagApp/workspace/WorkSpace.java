package com.sangramjit.RagApp.workspace;

import com.sangramjit.RagApp.common.SoftDeletableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity(name = "WorkSpace")
@Getter
@Setter
@NoArgsConstructor
@Table(name = "workspaces")
public class WorkSpace extends SoftDeletableEntity {

    @Column(name = "owner_id",nullable = false)
    private UUID ownerId;

    @Column( nullable = false,length = 30)
    private String name;

    @Column( length = 300)
    private String description;

    @Column(nullable = false, length = 7)
    private String color = "#166A76";

    @Column(name = "doc_count", nullable = false)
    private int docCount=0;

    @Column(name = "chat_count", nullable = false)
    private int chatCount=0;

    @Column(name = "bytes_used", nullable = false)
    private long bytesUsed=0L;

    public static WorkSpace create(UUID ownerId,String name,String description){
       WorkSpace ws=new WorkSpace();
       ws.setOwnerId(ownerId);
       ws.setDescription(description);
       ws.setName(name);
       return ws;
    }



}
