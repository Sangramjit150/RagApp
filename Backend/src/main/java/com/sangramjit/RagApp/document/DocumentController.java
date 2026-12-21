package com.sangramjit.RagApp.document;

import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.common.PageResponse;
import com.sangramjit.RagApp.document.dto.DocumentContentResponse;
import com.sangramjit.RagApp.document.dto.DocumentResponse;
import com.sangramjit.RagApp.document.dto.PresignedUrlResponse;
import com.sangramjit.RagApp.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/document")
public class DocumentController {
    private final DocumentService service;

    @PostMapping("/upload/{wsId}")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<DocumentResponse> upload(@CurrentUser UUID userId, @PathVariable UUID wsId,
                                                @RequestPart("file")MultipartFile file,
                                                @RequestParam(required = false)String displayName) throws Exception {
        Document doc=service.upload(wsId,userId, file, displayName);
        return ApiResponse.ok(DocumentResponse.getResponse(doc));
    }

    @GetMapping("/getList/{wsId}")
    public ApiResponse<PageResponse<DocumentResponse>>getDocuments(@CurrentUser UUID userId, @PathVariable
                                                                   UUID wsId, @RequestParam(required = false)
                                                                   DocumentStatus status,
                                                                   @RequestParam(required = false)SourceType type,
                                                                   @RequestParam(required = false)String q,
                                                                   Pageable pageable) throws Exception {
     var page=service.search(wsId,userId,status,type,q,pageable).map(DocumentResponse::getResponse);
     return ApiResponse.ok(PageResponse.of(page));

    }
    @GetMapping("/getById/{docId}")
    public ApiResponse<DocumentResponse> getById(@CurrentUser UUID userId, @PathVariable UUID docId) throws Exception {
        return ApiResponse.ok(DocumentResponse.getResponse(service.getDocumnet(userId,docId)));
    }

    @GetMapping("/download/{docId}")
    public ApiResponse<PresignedUrlResponse>download(@CurrentUser UUID userId, @PathVariable UUID docId) throws Exception {
        var url=service.presignedDownload(docId,userId);

        return ApiResponse.ok(new PresignedUrlResponse(url.url(),url.expiresAt()));
    }

    @GetMapping("/getContent/{docId}")
    public ApiResponse<DocumentContentResponse>getContent(@CurrentUser UUID userId, @PathVariable UUID docId,
                                                          @RequestParam(defaultValue = "0") int offset,
                                                          @RequestParam(defaultValue = "20000")
                                                              int limit) throws Exception {
        return ApiResponse.ok(service.getContent(docId,userId,offset,limit));
    }

    @PostMapping("/retry/{docId}")
    public ApiResponse<DocumentResponse>retry(@CurrentUser UUID userId, @PathVariable UUID docId)
            throws Exception {
        return ApiResponse.ok(DocumentResponse.getResponse(service.getDocumnet(docId,userId)));
    }

    @DeleteMapping("/delete/{docId}")
    public ApiResponse<Void>delete(@CurrentUser UUID userId, @PathVariable UUID docId) throws Exception {
        service.delete(docId,userId);
        return ApiResponse.ok(null);
    }

}
