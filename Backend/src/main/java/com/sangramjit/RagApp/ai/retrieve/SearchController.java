package com.sangramjit.RagApp.ai.retrieve;

import com.sangramjit.RagApp.ai.retrieve.dto.RetrieveChunkResponse;
import com.sangramjit.RagApp.ai.retrieve.dto.SearchChunkRequest;
import com.sangramjit.RagApp.common.ApiResponse;
import com.sangramjit.RagApp.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.aop.target.LazyInitTargetSource;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/search")
@RequiredArgsConstructor
public class SearchController {
    private final ChunkSearchService chunkSearchService;

    @PostMapping("/{wsId}/find")
    public ApiResponse<List<RetrieveChunkResponse>>getChunks(@CurrentUser UUID userId,
                                                             @PathVariable UUID wsId,
                                                              @RequestBody SearchChunkRequest
                                                              request) throws Exception {
        List<RetrieveChunkResponse>getChunks=chunkSearchService.searchWorkspace(wsId,userId,request)
                .stream().map(RetrieveChunkResponse::from).toList();
        return ApiResponse.ok(getChunks);
    }

}
