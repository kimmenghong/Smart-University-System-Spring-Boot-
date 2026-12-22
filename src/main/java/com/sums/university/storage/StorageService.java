package com.sums.university.storage;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.Path;

public interface StorageService {

    void init();

    String store(MultipartFile file, String category);

    String storeStream(InputStream inputStream, String originalFilename, String category);

    Resource loadAsResource(String storedFilename, String category);

    Path load(String storedFilename, String category);

    void delete(String storedFilename, String category);

    boolean exists(String storedFilename, String category);
}

