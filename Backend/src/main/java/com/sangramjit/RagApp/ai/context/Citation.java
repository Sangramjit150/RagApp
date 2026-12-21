package com.sangramjit.RagApp.ai.context;

import com.sangramjit.RagApp.ai.retrieve.RetrievedChunk;

import java.util.UUID;

public record Citation(
        int marker,
        UUID docId,
        int chunkIdx,
        Integer pageNumber,
        Integer charStart,
        Integer charEnd,
        double score
) {

    public static Citation of(int marker, RetrievedChunk chunk){
        return new Citation(marker,chunk.documentId(), chunk.chunkIndex(), chunk.pageNumber(),
                chunk.charStart(), chunk.charEnd(), chunk.score());
    }
}
