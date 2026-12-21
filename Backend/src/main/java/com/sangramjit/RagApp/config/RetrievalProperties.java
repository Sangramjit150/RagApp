package com.sangramjit.RagApp.config;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.retrieval")
public record RetrievalProperties(
        @Min(1) @Max(100)
        int defaultTopK,

        @Min(1) @Max(10)
        int maxTopK,

        @DecimalMin("0.0") @DecimalMax("1.0")
        double similarityThreshold
) {
}
