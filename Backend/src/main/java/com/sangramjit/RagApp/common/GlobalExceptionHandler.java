package com.sangramjit.RagApp.common;



import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> handleApiException(ApiException ex) {
        String traceId = traceId();
        if (ex.getCode().status().is5xxServerError()) {
            log.error("[{}] {}", traceId, ex.getMessage(), ex);
        }
        ApiError error = new ApiError(ex.getCode().name(), ex.getMessage(), ex.getField(), ex.getDetails());
        return ResponseEntity.status(ex.getCode().status()).body(ApiResponse.error(error, traceId));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, Object> fieldErrors = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            fieldErrors.put(fe.getField(), fe.getDefaultMessage());
        }
        ApiError error = ApiError.of(ErrorCode.VALIDATION_FAILED, "Validation failed", fieldErrors);
        return ResponseEntity.status(ErrorCode.VALIDATION_FAILED.status()).body(ApiResponse.error(error, traceId()));
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(ConstraintViolationException ex) {
        ApiError error = ApiError.of(ErrorCode.VALIDATION_FAILED, ex.getMessage());
        return ResponseEntity.status(ErrorCode.VALIDATION_FAILED.status()).body(ApiResponse.error(error, traceId()));
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleMaxUpload(MaxUploadSizeExceededException ex) {
        ApiError error = ApiError.of(ErrorCode.FILE_TOO_LARGE, "The uploaded file exceeds the size limit");
        return ResponseEntity.status(ErrorCode.FILE_TOO_LARGE.status()).body(ApiResponse.error(error, traceId()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> handleBadCredentials(BadCredentialsException ex) {
        ApiError error = ApiError.of(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
        return ResponseEntity.status(ErrorCode.INVALID_CREDENTIALS.status()).body(ApiResponse.error(error, traceId()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException ex) {
        ApiError error = ApiError.of(ErrorCode.FORBIDDEN, "Access denied");
        return ResponseEntity.status(ErrorCode.FORBIDDEN.status()).body(ApiResponse.error(error, traceId()));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleNoResource(NoResourceFoundException ex) {
        ApiError error = ApiError.of(ErrorCode.NOT_FOUND, "No such route: " + ex.getResourcePath());
        return ResponseEntity.status(ErrorCode.NOT_FOUND.status()).body(ApiResponse.error(error, traceId()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception ex) {
        String traceId = traceId();
        log.error("[{}] Unhandled exception", traceId, ex);
        ApiError error = ApiError.of(ErrorCode.INTERNAL, "Something went wrong. Reference: " + traceId);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error(error, traceId));
    }

    private String traceId() {
        return UUID.randomUUID().toString();
    }
}

