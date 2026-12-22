package com.sums.university.service;

import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final long MAX_FILE_SIZE_BYTES = 10 * 1024 * 1024; // 10 Megabytes
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "pdf", "zip", "docx", "doc", "txt", "png", "jpg", "jpeg", "java", "sql"
    );

    private final Path uploadLocation;

    public FileStorageService() {
        this(Paths.get(System.getProperty("user.dir"), "uploads", "assignments"));
    }

    @org.springframework.beans.factory.annotation.Autowired
    public FileStorageService(@org.springframework.beans.factory.annotation.Value("${sums.storage.location:uploads}") String root) {
        this(Paths.get(root).resolve("assignments"));
    }

    public FileStorageService(Path uploadLocation) {
        this.uploadLocation = uploadLocation.toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize file storage directory: " + this.uploadLocation, e);
        }
    }

    public StoredFileResult storeFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }

        // 1. Validate file size
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new IllegalArgumentException("File size exceeds 10MB limit (uploaded: " + (file.getSize() / 1024 / 1024) + "MB).");
        }

        // 2. Sanitize original filename and check path traversal
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "submission");
        if (originalFilename.chars().anyMatch(c -> c < 32 || c == 127) || originalFilename.contains("..") || originalFilename.contains("/") || originalFilename.contains("\\")) {
            throw new IllegalArgumentException("Invalid filename sequence detected (Path Traversal attempt blocked).");
        }

        // 3. Validate file extension
        String extension = getFileExtension(originalFilename);
        if (extension.isEmpty() || !ALLOWED_EXTENSIONS.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("Disallowed file type: '." + extension + "'. Allowed types: " + ALLOWED_EXTENSIONS);
        }

        com.sums.university.storage.UploadContentValidator.validate(file, extension);

        // 4. Generate random secure storage filename
        String storageFilename = UUID.randomUUID().toString() + "." + extension.toLowerCase();
        Path targetPath = this.uploadLocation.resolve(storageFilename).normalize();

        // 5. Ensure target file remains within designated upload location
        if (!targetPath.startsWith(this.uploadLocation)) {
            throw new SecurityException("Storage directory traversal blocked.");
        }

        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Failed to persist file: " + originalFilename, e);
        }

        return new StoredFileResult(
                storageFilename,
                originalFilename,
                file.getSize(),
                "application/octet-stream"
        );
    }

    public Resource loadFileAsResource(String storageFilename) {
        if (storageFilename == null || storageFilename.contains("..") || storageFilename.contains("/") || storageFilename.contains("\\")) {
            throw new IllegalArgumentException("Invalid filename reference.");
        }
        Path filePath = this.uploadLocation.resolve(storageFilename).normalize();
        if (!filePath.startsWith(this.uploadLocation)) {
            throw new SecurityException("Directory traversal blocked.");
        }

        try {
            Resource resource = new UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new IllegalArgumentException("File not found or unreadable: " + storageFilename);
            }
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Malformed file URI: " + storageFilename, e);
        }
    }

    private String getFileExtension(String filename) {
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex > 0 && dotIndex < filename.length() - 1) {
            return filename.substring(dotIndex + 1);
        }
        return "";
    }

    public static class StoredFileResult {
        private final String storageFilename;
        private final String originalFilename;
        private final long fileSizeBytes;
        private final String contentType;

        public StoredFileResult(String storageFilename, String originalFilename, long fileSizeBytes, String contentType) {
            this.storageFilename = storageFilename;
            this.originalFilename = originalFilename;
            this.fileSizeBytes = fileSizeBytes;
            this.contentType = contentType;
        }

        public String getStorageFilename() {
            return storageFilename;
        }

        public String getOriginalFilename() {
            return originalFilename;
        }

        public long getFileSizeBytes() {
            return fileSizeBytes;
        }

        public String getContentType() {
            return contentType;
        }
    }
}
