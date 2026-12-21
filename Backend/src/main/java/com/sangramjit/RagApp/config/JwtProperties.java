package com.sangramjit.RagApp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret,java.time.Duration accessTtl) {

}
