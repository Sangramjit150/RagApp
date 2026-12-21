package com.sangramjit.RagApp.ai.retrieve.dto;

import com.sangramjit.RagApp.ai.retrieve.RetrievedChunk;

import java.util.UUID;

public record RetrieveChunkResponse(
        UUID documentId,
        int chunkIndex,
        String content,
        double score,
        Integer pageNumber,
        Integer charStart,
        Integer charEnd
) {
    public static RetrieveChunkResponse from(RetrievedChunk retrievedChunk){
        return new RetrieveChunkResponse(
                retrievedChunk.documentId(),
                retrievedChunk.chunkIndex(),
                retrievedChunk.content(),
                retrievedChunk.score(),
                retrievedChunk.pageNumber(),
                retrievedChunk.charStart(),
                retrievedChunk.charEnd()
        );
    }
}
