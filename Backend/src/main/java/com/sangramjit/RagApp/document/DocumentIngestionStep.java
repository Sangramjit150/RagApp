package com.sangramjit.RagApp.document;

import com.sangramjit.RagApp.ai.chunk.Chunk;
import com.sangramjit.RagApp.ai.chunk.Chunker;
import com.sangramjit.RagApp.ai.chunk.DocumentChunk;
import com.sangramjit.RagApp.ai.chunk.DocumentChunkRepository;
import com.sangramjit.RagApp.ai.embedding.ChunkEmbeddingService;
import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.document.extract.ExtractionResult;
import com.sangramjit.RagApp.document.extract.PdfTextExtractor;
import com.sangramjit.RagApp.document.storage.StorageKeyFactory;
import com.sangramjit.RagApp.document.storage.StorageService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.sangramjit.RagApp.document.Document;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentIngestionStep {
    private final DocumentRepository documentRepository;

    private final Chunker chunker;
    private final PdfTextExtractor extractor;

    private final StorageService storageService;
    private final StorageKeyFactory keyFactory;
    private final DocumentChunkRepository chunkRepository;
    private final ChunkEmbeddingService embeddingService;

    @Transactional
    public boolean extract(UUID documentId,UUID workspaceId) throws IOException {
        Document document=documentRepository.findByIdAndDeletedAtIsNull(documentId).orElse(null);
        if(document==null){
            return false;
        }
        //Set DocumentStatus to Extracting
        document.setStatus(DocumentStatus.EXTRACTING);
        documentRepository.save(document);
        //Extract the content
        ExtractionResult result;
        try (InputStream original=storageService.get(document.getStorageKey())){
            result=extractor.extract(original);
        }
        String extractedKey= keyFactory.extractedKey(workspaceId,document.getId());
        //Convert this into byte Array
        byte arr[]=result.text().getBytes(StandardCharsets.UTF_8);
        storageService.put(extractedKey,new ByteArrayInputStream(arr),arr.length,
                "text/plain");
        document.setExtractedKey(extractedKey);
        document.setPageCount(result.pageCount());
        document.setCharCount(result.charCount());
        document.setStatus(DocumentStatus.CHUNKING);
        documentRepository.save(document);
        return true;
    }

    public boolean embed(UUID documentId,UUID workspaceId){
        Document document=documentRepository.findByIdAndDeletedAtIsNull(documentId).orElse(null);
        if(document==null)
            return false;
        List<DocumentChunk>chunks=chunkRepository.findByDocumentIdOrderByChunkIndex(documentId);
        embeddingService.embedDocument(documentId,workspaceId,chunks);
        return true;

    }
    @Transactional
    public void chunk(UUID documentId){
        Document doc=documentRepository.findByIdAndDeletedAtIsNull(documentId).orElse(null);
        if(doc==null)
            return;
        String text=storageService.getAsString(doc.getExtractedKey());
        List<Chunk>chunks=chunker.chunkList(text);
        chunkRepository.deleteByDocumentId(doc.getId());
        chunkRepository.saveAll(chunks.stream()
                .map(chunk -> DocumentChunk.from(doc.getId(), chunk))
                .toList());
        doc.setStatus(DocumentStatus.EMBEDDING);
        documentRepository.save(doc);
    }

    @Transactional
    public void markReady(UUID documentId){
        Document document=documentRepository.findByIdAndDeletedAtIsNull(documentId).orElse(null);
        if(document==null)
            return;
        document.setStatus(DocumentStatus.READY);
        documentRepository.save(document);
    }

    @Transactional
    public void markFailed(UUID documentId,Exception error,
                           String fallbackCode,String fallbackMessage){
        documentRepository.findByIdAndDeletedAtIsNull(documentId).ifPresent(document -> {
            String code = error instanceof ApiException apiEx ? apiEx.getCode().name() : fallbackCode;
            String message = error.getMessage() != null ? error.getMessage() : fallbackMessage;
            document.markFailed(code, message);
            documentRepository.save(document);
        });
    }

}
