package com.drobe.backend.media;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Path;

public interface StorageService {
    StoredFile storeOriginal(MultipartFile file, Long userId, MediaKind mediaKind) throws IOException;

    StoredFile storeProcessed(byte[] content, String contentType, Long userId, MediaKind mediaKind) throws IOException;

    Resource loadAsResource(String storagePath) throws IOException;

    Path resolve(String storagePath);

    void deleteIfExists(String storagePath) throws IOException;
}
