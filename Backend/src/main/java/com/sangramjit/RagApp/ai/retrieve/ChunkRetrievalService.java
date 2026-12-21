package com.sangramjit.RagApp.ai.retrieve;



import com.sangramjit.RagApp.ai.embedding.ChunkMetaData;
import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.common.ErrorCode;
import com.sangramjit.RagApp.config.RetrievalProperties;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The read side of the vector store: turns a user's question into the
 * chunks most likely to answer it.
 *
 * <p>The question is <em>not</em> embedded here. {@code similaritySearch}
 * takes the query as text and runs it through the same
 * {@code EmbeddingModel} that produced the stored vectors — which is what
 * makes the comparison meaningful. Using a different model on either side
 * would produce numbers that cannot be compared at all.
 *
 * <p>Ownership is <strong>not</strong> checked here. The vector store knows
 * nothing about users, so callers must verify the workspace belongs to the
 * caller before asking for its chunks.
 */
@Service
@RequiredArgsConstructor
public class ChunkRetrievalService {

    private static final Logger log = LoggerFactory.getLogger(ChunkRetrievalService.class);

    private final VectorStore vectorStore;
    private final RetrievalProperties retrievalProperties;

    /**
     * Finds the chunks in a workspace that best match a question.
     *
     * @param documentIds optional narrowing to specific documents; null or
     *                    empty searches the whole workspace
     * @param topK        null uses the configured default; larger values are
     *                    capped rather than rejected
     */
    public List<RetrievedChunk> retrieve(UUID workspaceId, String query,
                                         List<UUID> documentIds, Integer topK) {
        if (query == null || query.isBlank()) {
            throw new ApiException(ErrorCode.VALIDATION_FAILED,
                    "A search needs a question");
        }

        int limit = resolveTopK(topK);
        SearchRequest request = SearchRequest.builder()
                .query(query)
                .topK(limit)
                .similarityThreshold(retrievalProperties.similarityThreshold())
                .filterExpression(scopeFilter(workspaceId, documentIds))
                .build();

        List<Document> matches = vectorStore.similaritySearch(request);
        if (matches == null || matches.isEmpty()) {
            log.debug("No chunks matched in workspace {}", workspaceId);
            return List.of();
        }

        log.debug("Retrieved {} chunks in workspace {} (topK={})", matches.size(), workspaceId, limit);
        return matches.stream().map(ChunkRetrievalService::toRetrievedChunk).toList();
    }

    /**
     * Every query is scoped to one workspace. This is the only thing keeping
     * one user's documents out of another user's answers — the vector store
     * is a single shared table with no per-tenant structure of its own — so
     * the workspace clause is built here rather than left to callers to
     * remember.
     */
    private Filter.Expression scopeFilter(UUID workspaceId,
                                          List<UUID> documentIds) {
        FilterExpressionBuilder b = new FilterExpressionBuilder();
        FilterExpressionBuilder.Op scope = b.eq(
                ChunkMetaData.WORKSPACE_ID, workspaceId.toString());

        if (documentIds != null && !documentIds.isEmpty()) {
            List<Object> ids = documentIds.stream().map(
                    id -> (Object) id.toString()).toList();
            scope = b.and(scope, b.in(ChunkMetaData.DOCUMENT_ID, ids));
        }
        return scope.build();
    }

    private int resolveTopK(Integer requested) {
        int value = requested != null
                ? requested
                : retrievalProperties.defaultTopK();

        return Math.max(1, Math.min(value, retrievalProperties.maxTopK()));
    }

    private static RetrievedChunk toRetrievedChunk(Document match) {
        Map<String, Object> metadata = match.getMetadata();
        return new RetrievedChunk(
                UUID.fromString((String) metadata.get(ChunkMetaData.DOCUMENT_ID)),
                intValue(metadata.get(ChunkMetaData.CHUNK_INDEX)),
                match.getText(),
                match.getScore() != null ? match.getScore() : 0d,
                nullableInt(metadata.get(ChunkMetaData.PAGE_NUMBER)),
                nullableInt(metadata.get(ChunkMetaData.CHAR_START)),
                nullableInt(metadata.get(ChunkMetaData.CHAR_END)));
    }

    /** Metadata round-trips through JSON, so a number can come back as any {@link Number}. */
    private static int intValue(Object value) {
        return value instanceof Number n ? n.intValue() : 0;
    }

    private static Integer nullableInt(Object value) {
        return value instanceof Number n ? n.intValue() : null;
    }
}
