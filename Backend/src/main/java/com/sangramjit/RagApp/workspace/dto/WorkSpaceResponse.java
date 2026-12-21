package com.sangramjit.RagApp.workspace.dto;

import com.sangramjit.RagApp.workspace.WorkSpace;

import java.time.Instant;
import java.util.UUID;

public record WorkSpaceResponse(
        UUID id,
        String name,
        String description,
        String color,
        int docCount,
        int chatCount,
        long bytesUsed,
        Instant createdAt,
        Instant updatedAt
) {

    public static WorkSpaceResponse response(WorkSpace workSpace){
        return new WorkSpaceResponse(
                workSpace.getOwnerId(),
                workSpace.getName(),
                workSpace.getDescription(),
                workSpace.getColor(),
                workSpace.getDocCount(),
                workSpace.getDocCount(),
                workSpace.getChatCount(),
                workSpace.getCreatedAt(),
                workSpace.getUpdatedAt()
        );
    }
}
