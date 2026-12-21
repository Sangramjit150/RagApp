package com.sangramjit.RagApp.ai.embedding;

import com.sangramjit.RagApp.ai.chunk.Chunk;
import com.sangramjit.RagApp.ai.chunk.DocumentChunk;
import com.sangramjit.RagApp.config.EmbeddingProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ChunkEmbeddingService {

    private final VectorStore vectorStore;
    private final EmbeddingProperties embeddingProperties;

    public void embedDocument(UUID documentId,
                              UUID workspaceId,
                              List<DocumentChunk> chunks) {
        deleteDocument(documentId);
        if (chunks.isEmpty()) {
            return;
        }

        int batchSize = Math.max(embeddingProperties.batchSize(), 1);
        for (int from = 0; from < chunks.size(); from += batchSize) {
            int to = Math.min(from + batchSize, chunks.size());
            List<Document> batch = toDocument(documentId, workspaceId,
                    chunks.subList(from, to));

            vectorStore.add(batch);
        }
    }
    public void deleteDocument(UUID documnetId){
        Filter.Expression byDocument=new FilterExpressionBuilder()
                .eq(ChunkMetaData.DOCUMENT_ID,documnetId.toString())
                .build();
        vectorStore.delete(byDocument);
    }

    private List<Document>toDocument(UUID documentId, UUID workspaceId, List<DocumentChunk>chunkList){
        List<Document>docs=new ArrayList<>(chunkList.size());
        for(DocumentChunk chunk:chunkList){
            Map<String,Object>map=new HashMap<>();
            map.put(ChunkMetaData.DOCUMENT_ID,documentId.toString());
            map.put(ChunkMetaData.WORKSPACE_ID,workspaceId.toString());
            map.put(ChunkMetaData.CHUNK_INDEX,chunk.getChunkIndex());
            map.put(ChunkMetaData.CHAR_START,chunk.getCharStart());
            map.put(ChunkMetaData.CHAR_END,chunk.getCharEnd());
            if(chunk.getPageNumber()!=null){
                map.put(ChunkMetaData.PAGE_NUMBER,chunk.getPageNumber());
            }
            docs.add(Document.builder()
                    .id(ChunkMetaData.vectorId(documentId, chunk.getChunkIndex()))
                    .text(chunk.getContent())
                    .metadata(map)
                    .build());
        }
        return docs;
    }
}
