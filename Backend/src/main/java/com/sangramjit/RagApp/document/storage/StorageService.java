package com.sangramjit.RagApp.document.storage;

import java.io.InputStream;
import java.time.Duration;

public interface StorageService {
    // Uploads and stores a file using the given key.
    // It also saves metadata such as content length and content type.
    void put(String key, InputStream data, long contentLength, String contentType);


    // Retrieves a stored file as an InputStream.
    // Useful when we want to stream or process the file contents.
    InputStream get(String key);


    // Retrieves a stored file and converts its content into a String.
    // Useful for text-based files or extracted text.
    String getAsString(String key);


    // Generates a temporary signed URL for downloading a private file.
    // The URL remains valid only for the specified TTL.
    PresignedUrl presignGet(String key, Duration ttl);


    // Deletes a single object identified by the given key.
    void delete(String key);


    // Deletes all objects whose keys start with the given prefix.
    // Useful for removing a folder-like group of files.
    void deletePrefix(String prefix);

    // Checks whether an object with the given key exists in storage.
    boolean exists(String key);
}
