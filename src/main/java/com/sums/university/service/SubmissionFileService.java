package com.sums.university.service;

import com.sums.university.exception.SubmissionValidationException;
import com.sums.university.storage.StorageService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Set;

@Service
public class SubmissionFileService {

    private static final Logger log = LoggerFactory.getLogger(SubmissionFileService.class);

    public static final String SUBMISSION_CATEGORY = "submissions";
    public static final long MAX_FILE_SIZE_BYTES = 20 * 1024 * 1024L; // 20 MB

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "docx", "pptx", "xlsx", "txt", "png", "jpg", "jpeg", "zip", "java", "sql", "csv"
    );

    private final StorageService storageService;

    @Autowired
    public SubmissionFileService(StorageService storageService) {
        this.storageService = storageService;
    }

    public StoredSubmissionFileResult storeSubmissionFile(MultipartFile file, String uploaderUsername) {
        if (file == null || file.isEmpty()) {
            throw new SubmissionValidationException("Uploaded file cannot be empty.");
        }

        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new SubmissionValidationException("File size exceeds 20MB limit. Current: " + (file.getSize() / (1024 * 1024)) + "MB");
        }

        String rawFilename = file.getOriginalFilename();
        if (rawFilename == null || rawFilename.isBlank()) {
            rawFilename = "submission-file";
        }

        String cleanFilename = StringUtils.cleanPath(rawFilename);

        // Path traversal guard
        if (cleanFilename.chars().anyMatch(c -> c < 32 || c == 127) || cleanFilename.contains("..") || cleanFilename.contains("/") || cleanFilename.contains("\\")) {
            throw new SubmissionValidationException("Invalid filename pattern: " + cleanFilename);
        }

        String ext = getExtension(cleanFilename).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new SubmissionValidationException("File type '." + ext + "' is not permitted. Allowed: " + ALLOWED_EXTENSIONS);
        }

        try {
            com.sums.university.storage.UploadContentValidator.validate(file, ext);
        } catch (IllegalArgumentException ex) {
            throw new SubmissionValidationException(ex.getMessage());
        }
        try {
            // Compute SHA-256 Checksum while storing
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String storedFilename;
            try (InputStream is = file.getInputStream();
                 DigestInputStream dis = new DigestInputStream(is, digest)) {
                storedFilename = storageService.storeStream(dis, cleanFilename, SUBMISSION_CATEGORY);
            }

            String checksum = HexFormat.of().formatHex(digest.digest());
            String contentType = "application/octet-stream";

            return new StoredSubmissionFileResult(
                    storedFilename,
                    cleanFilename,
                    storedFilename,
                    contentType,
                    file.getSize(),
                    checksum,
                    uploaderUsername
            );
        } catch (Exception ex) {
            log.error("Failed to store submission file {}: {}", cleanFilename, ex.getMessage(), ex);
            throw new RuntimeException("Could not store submission file: " + ex.getMessage(), ex);
        }
    }

    public Resource loadFileAsResource(String storedFilename) {
        if (storedFilename == null || storedFilename.isBlank()) {
            throw new SubmissionValidationException("Stored filename is required.");
        }
        return storageService.loadAsResource(storedFilename, SUBMISSION_CATEGORY);
    }

    public void deleteStoredFile(String storedFilename) {
        try {
            if (storedFilename != null && !storedFilename.isBlank()) {
                storageService.delete(storedFilename, SUBMISSION_CATEGORY);
            }
        } catch (Exception e) {
            log.warn("Could not delete stored submission file {}: {}", storedFilename, e.getMessage());
        }
    }

    private String getExtension(String filename) {
        int dotIdx = filename.lastIndexOf('.');
        return dotIdx >= 0 ? filename.substring(dotIdx + 1) : "";
    }

    public static class StoredSubmissionFileResult {
        private final String storageKey;
        private final String originalFilename;
        private final String storedFilename;
        private final String contentType;
        private final long fileSizeBytes;
        private final String checksumSha256;
        private final String uploadedBy;

        public StoredSubmissionFileResult(String storageKey, String originalFilename,
                                         String storedFilename, String contentType,
                                         long fileSizeBytes, String checksumSha256,
                                         String uploadedBy) {
            this.storageKey = storageKey;
            this.originalFilename = originalFilename;
            this.storedFilename = storedFilename;
            this.contentType = contentType;
            this.fileSizeBytes = fileSizeBytes;
            this.checksumSha256 = checksumSha256;
            this.uploadedBy = uploadedBy;
        }

        public String getStorageKey() {
            return storageKey;
        }

        public String getOriginalFilename() {
            return originalFilename;
        }

        public String getStoredFilename() {
            return storedFilename;
        }

        public String getContentType() {
            return contentType;
        }

        public long getFileSizeBytes() {
            return fileSizeBytes;
        }

        public String getChecksumSha256() {
            return checksumSha256;
        }

        public String getUploadedBy() {
            return uploadedBy;
        }
    }
}

