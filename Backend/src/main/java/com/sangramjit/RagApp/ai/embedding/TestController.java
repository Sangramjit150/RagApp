package com.sangramjit.RagApp.ai.embedding;

import com.sangramjit.RagApp.common.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/embedding")
public class TestController {

    private final EmbeddingModel embeddingModel;

    @GetMapping("/create")
    public ApiResponse<?>createEmbedding(@RequestParam(required = true)String text){
        return ApiResponse.ok(embeddingModel.embed(text));
    }
}
