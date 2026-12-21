package com.sangramjit.RagApp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.storage")
public record StorageProperties(
        String endPoint,
        String region,
        String bucket,
        String keyId,
        String applicationKey,
        boolean pathStyleAccess,
        String keyPrefix
) {
}
