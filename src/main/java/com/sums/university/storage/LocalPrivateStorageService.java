package com.sums.university.storage;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class LocalPrivateStorageService implements StorageService {

    private static final Logger log = LoggerFactory.getLogger(LocalPrivateStorageService.class);

    private final Path rootLocation;

    public LocalPrivateStorageService() {
        this("uploads");
    }

    @org.springframework.beans.factory.annotation.Autowired
    public LocalPrivateStorageService(@Value("${sums.storage.location:uploads}") String storageLocation) {
        this.rootLocation = Paths.get(storageLocation).toAbsolutePath().normalize();
    }

    public LocalPrivateStorageService(Path rootLocation) {
        this.rootLocation = rootLocation.toAbsolutePath().normalize();
    }

    @Override
    @PostConstruct
    public void init() {
        try {
            Files.createDirectories(this.rootLocation);
            Files.createDirectories(this.rootLocation.resolve("assignments"));
            Files.createDirectories(this.rootLocation.resolve("submissions"));
            log.info("Secure local private storage initialized at: {}", this.rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage directory: " + this.rootLocation, e);
        }
    }

    @Override
    public String store(MultipartFile file, String category) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Cannot store empty or null file.");
        }
        String originalFilename = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");
        validateFilenameSafety(originalFilename);

        try (InputStream inputStream = file.getInputStream()) {
            return storeStream(inputStream, originalFilename, category);
        } catch (IOException e) {
            throw new RuntimeException("Failed to read file input stream: " + originalFilename, e);
        }
    }

    @Override
    public String storeStream(InputStream inputStream, String originalFilename, String category) {
        String cleanOriginal = StringUtils.cleanPath(originalFilename != null ? originalFilename : "resource");
        validateFilenameSafety(cleanOriginal);

        String extension = getFileExtension(cleanOriginal);
        String uniqueStoredName = UUID.randomUUID().toString() + (extension.isEmpty() ? "" : "." + extension.toLowerCase());

        Path targetDir = resolveCategoryDir(category);
        Path targetPath = targetDir.resolve(uniqueStoredName).normalize();

        if (!targetPath.startsWith(this.rootLocation)) {
            throw new SecurityException("Storage directory traversal blocked.");
        }

        try {
            Files.copy(inputStream, targetPath, StandardCopyOption.REPLACE_EXISTING);
            return uniqueStoredName;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file: " + cleanOriginal, e);
        }
    }

    @Override
    public Resource loadAsResource(String storedFilename, String category) {
        try {
            Path file = load(storedFilename, category);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new IllegalArgumentException("Could not read file: " + storedFilename);
            }
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Malformed file URI: " + storedFilename, e);
        }
    }

    @Override
    public Path load(String storedFilename, String category) {
        validateFilenameSafety(storedFilename);
        Path categoryDir = resolveCategoryDir(category);
        Path resolved = categoryDir.resolve(storedFilename).normalize();

        if (!resolved.startsWith(this.rootLocation)) {
            throw new SecurityException("Path traversal attempt blocked: " + storedFilename);
        }
        return resolved;
    }

    @Override
    public void delete(String storedFilename, String category) {
        try {
            Path file = load(storedFilename, category);
            Files.deleteIfExists(file);
        } catch (IOException e) {
            log.warn("Failed to delete file {}: {}", storedFilename, e.getMessage());
        }
    }

    @Override
    public boolean exists(String storedFilename, String category) {
        try {
            Path file = load(storedFilename, category);
            return Files.exists(file);
        } catch (Exception e) {
            return false;
        }
    }

    private Path resolveCategoryDir(String category) {
        String cleanCategory = (category != null && !category.isBlank())
                ? StringUtils.cleanPath(category)
                : "assignments";
        if (cleanCategory.contains("..") || cleanCategory.contains("/") || cleanCategory.contains("\\")) {
            throw new SecurityException("Invalid category directory: " + category);
        }
        Path dir = this.rootLocation.resolve(cleanCategory).normalize();
        if (!Files.exists(dir)) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                throw new RuntimeException("Could not create directory: " + dir, e);
            }
        }
        return dir;
    }

    private void validateFilenameSafety(String filename) {
        if (filename == null || filename.isBlank()) {
            throw new IllegalArgumentException("Filename cannot be blank.");
        }
        if (filename.contains("..") || filename.contains("/") || filename.contains("\\") || filename.contains("\0")) {
            throw new SecurityException("Path traversal or illegal character sequence in filename: " + filename);
        }
    }

    private String getFileExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        if (dot > 0 && dot < filename.length() - 1) {
            return filename.substring(dot + 1);
        }
        return "";
    }
}
