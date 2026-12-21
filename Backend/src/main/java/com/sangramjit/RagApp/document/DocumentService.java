package com.sangramjit.RagApp.document;

import com.sangramjit.RagApp.common.ApiException;
import com.sangramjit.RagApp.common.ErrorCode;
import com.sangramjit.RagApp.config.LimitProperties;
import com.sangramjit.RagApp.config.StorageProperties;
import com.sangramjit.RagApp.document.dto.DocumentContentResponse;
import com.sangramjit.RagApp.document.dto.DocumentResponse;
import com.sangramjit.RagApp.document.storage.PresignedUrl;
import com.sangramjit.RagApp.document.storage.StorageKeyFactory;
import com.sangramjit.RagApp.document.storage.StorageService;
import com.sangramjit.RagApp.workspace.WorkSpace;
import com.sangramjit.RagApp.workspace.WorkSpcaeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class DocumentService {
    private static final Duration DOWNLOAD_URL_TTL = Duration.ofMinutes(10);
    private final StorageService storageService;
    private final DocumentRepository repository;
    private final DocumentValidator validator;
    private final WorkSpcaeService workSpcaeService;
    private final LimitProperties limitProperties;
    private final DocumentIngestionStep documentIngestionStep;
    private final StorageProperties properties;
    private final StorageKeyFactory factory;
    private final DocumentIngestionService ingestionService;

    @Transactional
    public Document upload(UUID workspaceId,UUID userId,
                           MultipartFile file,String displayNameOverride) throws Exception {
        WorkSpace workSpace=workSpcaeService.getByIdAndOwnerId(workspaceId,userId);
        DocumentValidator.ValidateUpload validateUpload=validator.validate(file);
        asertWithinQuota(workSpace,validateUpload.sizeBytes());

        Document existing=repository.findByWorkSpace_IdAndChecksumSha256AndDeletedAtIsNull(workspaceId,
                validateUpload.checksumSha256()).orElse(null);
        if(existing!=null)
            return existing;

        String displayName = displayNameOverride != null
                && !displayNameOverride.isBlank()
                ? displayNameOverride : file.getOriginalFilename();

        Document doc=Document.create(workSpace,userId,displayName,file.getOriginalFilename(),
                validateUpload.sourceType(),validateUpload.mimeType(),validateUpload.sizeBytes(),
                validateUpload.checksumSha256(),properties.bucket(),"pending");
        doc=repository.save(doc);

        String storageFactory=factory.originalKey(workspaceId,doc.getId(),doc.getOriginalFileName());
        doc.setStorageKey(storageFactory);


        try {
            storageService.put(storageFactory, file.getInputStream(), file.getSize(),
                    file.getContentType() != null ? file.getContentType() : validateUpload.mimeType());
        } catch (IOException e) {
            doc.markFailed("STORAGE_WRITE_FAILED",
                    "Could not upload the file - please try again");
            repository.save(doc);
            throw new UncheckedIOException(e);
        }

        doc.setStatus(DocumentStatus.UPLOADED);
        repository.save(doc);

        workSpcaeService.adjustCounters(workspaceId, 1, validateUpload.sizeBytes());
        //ingestion
        //Upload PDF
        //Extract Text
        ingestionService.ingest(doc.getId(),workspaceId);


        return doc;
    }

    public Document getDocumnet(UUID ownerId, UUID docId)
            throws Exception {

        return repository
                .findByIdAndWorkSpace_OwnerIdAndDeletedAtIsNull(docId, ownerId)
                .orElseThrow(() -> new Exception("Document was not found"));
    }

    public DocumentContentResponse getContent(UUID docId,UUID ownerId,int offset,int limit) throws Exception {
        Document doc=getDocumnet(docId,ownerId);
        if(doc.getStatus()!=DocumentStatus.READY || doc.getExtractedKey()==null){
            throw new ApiException(ErrorCode.DOCUMENT_NOT_READY,"The document is still under processing");
        }
        String full=storageService.getAsString(doc.getExtractedKey());
        int from=Math.min(Math.max(offset,0),full.length());
        int to=Math.min(from+Math.max(limit,0),full.length());
        return new DocumentContentResponse(full.substring(from,to),from,to-from,full.length());
    }

    public Document retry(UUID docId,UUID ownerId) throws Exception {
        Document doc=getDocumnet(docId,ownerId);
        if(doc.getStatus()!=DocumentStatus.FAILED){
            throw new ApiException(ErrorCode.VALIDATION_FAILED,"Only failed documents can be " +
                    "retried");
        }
        doc.setStatus(DocumentStatus.UPLOADED);
        doc.setErrorCode(null);
        doc.setErrorMessage(null);
        repository.save(doc);
        return doc;
    }

    public void delete(UUID docId,UUID ownerId) throws Exception {
        Document doc=getDocumnet(docId,ownerId);
        doc.softDelete();
        repository.save(doc);
        //chunkservices remaining
        workSpcaeService.adjustCounters(doc.getWorkSpace().getId(),-1,-doc.getSizeBytes());
    }

    private void asertWithinQuota(WorkSpace workSpace, Long size) {
        long limit= limitProperties.workspaceBytes();
        if (workSpace.getBytesUsed() + size > limit)
        throw new ApiException(ErrorCode.QUOTA_EXCEEDED,
                "This workspace is using " + (workSpace.getBytesUsed() / (1024 * 1024)) + " MB of its "
                        + (limit / (1024 * 1024)) + " MB limit.");
        
    }
    /**
     * Ingestion runs on another thread, so it must not start until this
     * transaction has committed — otherwise it can look for a document that
     * is not visible to it yet.
     */

    public Page<Document> search(UUID workspaceId, UUID ownerId,
                                 DocumentStatus status,
                                 SourceType sourceType,
                                 String q, Pageable pageable) throws Exception {
        workSpcaeService.getByIdAndOwnerId(workspaceId, ownerId); // ownership check
        // Never bind a null String for :q — see the note on DocumentRepository.search
        // for why that specific combination breaks under PostgreSQL. "" matches every
        // display name via LIKE '%%', so this preserves "no text filter" exactly.
        String normalizedQ = q == null ? "" : q;
        return repository.search(workspaceId, status, sourceType, normalizedQ, pageable);
    }

    public PresignedUrl presignedDownload(UUID docId,UUID userId) throws Exception {
        Document doc=getDocumnet(docId,userId);
        return storageService.presignGet(doc.getStorageKey(),DOWNLOAD_URL_TTL);
    }

    private void ingestAfterCommit(UUID documentId,UUID workspaceId){
        if(!TransactionSynchronizationManager.isSynchronizationActive()){
            ingestionService.ingest(documentId,workspaceId);
        }
        TransactionSynchronizationManager.registerSynchronization(
                new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        ingestionService.ingest(documentId, workspaceId);
                    }
                }
        );
    }

}
