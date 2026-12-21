package com.sangramjit.RagApp.common;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String code,
                       String message,
                       String field,
                       Map<String, Object> details) {

    public static ApiError of(ErrorCode code,
                              String message) {
        return new ApiError(code.name(),
                message, null, null);
    }

    public static ApiError of(ErrorCode code,
                              String message,
                              Map<String, Object> details) {
        return new ApiError(code.name(), message,
                null, details);
    }

    public static ApiError field(ErrorCode code, String message, String field) {
        return new ApiError(code.name(), message, field, null);
    }
}