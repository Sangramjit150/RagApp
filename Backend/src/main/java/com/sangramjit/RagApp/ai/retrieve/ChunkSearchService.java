package com.sangramjit.RagApp.ai.retrieve;

import com.sangramjit.RagApp.ai.retrieve.dto.SearchChunkRequest;
import com.sangramjit.RagApp.workspace.WorkSpcaeService;
import lombok.RequiredArgsConstructor;
import org.apache.catalina.LifecycleState;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChunkSearchService {
    private final WorkSpcaeService workSpcaeService;
    private final ChunkRetrievalService chunkRetrievalService;

    public List<RetrievedChunk> searchWorkspace(UUID workspaceId, UUID ownerId,
                                                SearchChunkRequest chunkRequest) throws Exception {

        workSpcaeService.getByIdAndOwnerId(workspaceId,ownerId);

        return chunkRetrievalService.retrieve(workspaceId,chunkRequest.query(),
                chunkRequest.documentIds(),chunkRequest.defaultTopK());
    }
}
