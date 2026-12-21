package com.sangramjit.RagApp.document.storage;

import com.sangramjit.RagApp.config.StorageProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StorageServiceImpl implements StorageService{

    private final StorageProperties properties;
    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    @Override
    public void put(String key, InputStream data, long contentLength, String contentType) {
        byte[] bytes;
        try {
            bytes = data.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read data for " + key, e);
        }
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(properties.bucket())
                        .key(key)
                        .contentType(contentType)
                        .contentLength((long) bytes.length)
                        .build(),
                RequestBody.fromBytes(bytes));
    }

    @Override
    public InputStream get(String key) {
        return s3Client.getObject(GetObjectRequest.builder()
                .bucket(properties.bucket())
                .key(key)
                .build());
    }

    @Override
    public String getAsString(String key) {
        try (InputStream in = get(key)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
//            Creates an in-memory buffer where the downloaded bytes can be collected.


            in.transferTo(out);
//            eads bytes from the B2 download stream and copies them into
//            ByteArrayOutputStream.

            return out.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read " + key + " from storage", e);
        }
    }

    @Override
    public PresignedUrl presignGet(String key, Duration ttl) {
        var presigned = s3Presigner.presignGetObject(GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(properties.bucket())
                        .key(key)
                        .build())
                .build());
        return new PresignedUrl(presigned.url().toString(), Instant.now().plus(ttl));
    }

    @Override
    public void delete(String key) {
        s3Client.deleteObject(DeleteObjectRequest.builder()
                .bucket(properties.bucket())
                .key(key)
                .build());
    }

    @Override
    public void deletePrefix(String prefix) {
        ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                .bucket(properties.bucket())
                .prefix(prefix)
                .build();

        List<ObjectIdentifier> toDelete = new ArrayList<>();
        s3Client.listObjectsV2Paginator(listRequest).contents().stream()
                .map(S3Object::key)
                .forEach(key -> toDelete.add(ObjectIdentifier.builder().key(key).build()));

        if (toDelete.isEmpty()) {
            return;
        }
        s3Client.deleteObjects(DeleteObjectsRequest.builder()
                .bucket(properties.bucket())
                .delete(Delete.builder().objects(toDelete).build())
                .build());
    }

    @Override
    public boolean exists(String key) {
        try {
            s3Client.headObject(HeadObjectRequest.builder()
                    .bucket(properties.bucket())
                    .key(key)
                    .build());
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        }
    }

}
