package com.drobe.backend.media;

import com.drobe.backend.config.AppProperties;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

@Service
public class LocalStorageService implements StorageService {
    private final Path rootPath;

    public LocalStorageService(AppProperties appProperties) throws IOException {
        this.rootPath = Paths.get(appProperties.getUploadDir()).toAbsolutePath().normalize();
        Files.createDirectories(rootPath);
    }

    @Override
    public StoredFile storeOriginal(MultipartFile file, Long userId, MediaKind mediaKind) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }

        String extension = extensionFromFilename(file.getOriginalFilename());
        Path relativePath = buildRelativePath(userId, mediaKind, "original", extension);
        Path target = resolve(relativePath.toString());
        Files.createDirectories(target.getParent());
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        String contentType = StringUtils.hasText(file.getContentType()) ? file.getContentType() : MediaType.APPLICATION_OCTET_STREAM_VALUE;
        return new StoredFile(relativePath.toString(), contentType);
    }

    @Override
    public StoredFile storeProcessed(byte[] content, String contentType, Long userId, MediaKind mediaKind) throws IOException {
        Path relativePath = buildRelativePath(userId, mediaKind, "processed", ".png");
        Path target = resolve(relativePath.toString());
        Files.createDirectories(target.getParent());
        Files.write(target, content);

        String resolvedContentType = StringUtils.hasText(contentType) ? contentType : MediaType.IMAGE_PNG_VALUE;
        return new StoredFile(relativePath.toString(), resolvedContentType);
    }

    @Override
    public Resource loadAsResource(String storagePath) throws IOException {
        Path path = resolve(storagePath);
        if (!Files.exists(path)) {
            throw new IOException("Stored file not found");
        }
        try {
            return new UrlResource(path.toUri());
        } catch (MalformedURLException ex) {
            throw new IOException("Unable to read stored file", ex);
        }
    }

    @Override
    public Path resolve(String storagePath) {
        return rootPath.resolve(storagePath).normalize();
    }

    @Override
    public void deleteIfExists(String storagePath) throws IOException {
        if (StringUtils.hasText(storagePath)) {
            Files.deleteIfExists(resolve(storagePath));
        }
    }

    private Path buildRelativePath(Long userId, MediaKind mediaKind, String variant, String extension) {
        String normalizedExtension = StringUtils.hasText(extension) ? extension : ".bin";
        return Paths.get(
                "users",
                String.valueOf(userId),
                mediaKind.name().toLowerCase(Locale.ROOT),
                variant,
                UUID.randomUUID() + normalizedExtension
        );
    }

    private String extensionFromFilename(String originalFilename) {
        if (!StringUtils.hasText(originalFilename)) {
            return ".bin";
        }

        int lastDot = originalFilename.lastIndexOf('.');
        if (lastDot < 0 || lastDot == originalFilename.length() - 1) {
            return ".bin";
        }

        return originalFilename.substring(lastDot);
    }
}
