package com.sangramjit.RagApp.document.storage;




import com.sangramjit.RagApp.config.StorageProperties;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.regex.Pattern;

/**
 * The document id sits in the path, not the filename, so two files both
 * called "report.pdf" never collide and deleting a document is a single
 * prefix delete.
 */
@Component
public class StorageKeyFactory {

    private static final Pattern UNSAFE_CHARS =
            Pattern.compile("[^A-Za-z0-9._-]");

    private static final int MAX_FILENAME_LENGTH = 180;

    private final String keyPrefix;


    // Reads the optional global storage prefix from configuration
    // and normalizes it so generated B2 keys always start consistently.
    public StorageKeyFactory(StorageProperties storageProperties) {
        String prefix = storageProperties.keyPrefix();

        if (prefix == null || prefix.isBlank()) {
            this.keyPrefix = "";
        } else {
            this.keyPrefix =
                    prefix.endsWith("/") ? prefix : prefix + "/";
        }
    }


    // Creates the base B2 path for one document inside a workspace.
    // This keeps every document isolated under its own unique prefix.
    public String documentPrefix(UUID workspaceId, UUID documentId) {
        return keyPrefix
                + "w/" + workspaceId
                + "/d/" + documentId
                + "/";
    }


    // Creates the B2 key used to store the originally uploaded document.
    // The filename is sanitized before being added to the storage path.
    public String originalKey(
            UUID workspaceId,
            UUID documentId,
            String filename) {

        return documentPrefix(workspaceId, documentId)
                + "original/"
                + sanitize(filename);
    }


    // Creates the fixed B2 key used for the text extracted from a document.
    // The extracted content is stored separately from the original file.
    public String extractedKey(
            UUID workspaceId,
            UUID documentId) {

        return documentPrefix(workspaceId, documentId)
                + "derived/extracted.txt";
    }


    // Converts the original filename into a safe value for use inside a B2 key.
    // Unsafe characters are replaced and excessively long filenames are shortened.
    public String sanitize(String filename) {

        if (filename == null || filename.isBlank()) {
            return "file";
        }

        String cleaned =
                UNSAFE_CHARS.matcher(filename)
                        .replaceAll("_");

        return cleaned.length() > MAX_FILENAME_LENGTH
                ? cleaned.substring(0, MAX_FILENAME_LENGTH)
                : cleaned;
    }
}
