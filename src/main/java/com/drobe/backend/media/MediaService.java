package com.drobe.backend.media;

import com.drobe.backend.common.ResourceNotFoundException;
import com.drobe.backend.common.UnauthorizedException;
import com.drobe.backend.config.AppProperties;
import com.drobe.backend.media.dto.MediaAssetResponse;
import com.drobe.backend.user.User;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.Instant;

@Service
public class MediaService {
    private final MediaAssetRepository mediaAssetRepository;
    private final StorageService storageService;
    private final BackgroundRemovalService backgroundRemovalService;
    private final AppProperties appProperties;

    public MediaService(
            MediaAssetRepository mediaAssetRepository,
            StorageService storageService,
            BackgroundRemovalService backgroundRemovalService,
            AppProperties appProperties
    ) {
        this.mediaAssetRepository = mediaAssetRepository;
        this.storageService = storageService;
        this.backgroundRemovalService = backgroundRemovalService;
        this.appProperties = appProperties;
    }

    @Transactional
    public MediaAsset create(User user, MultipartFile file, MediaKind mediaKind) throws IOException {
        StoredFile original = storageService.storeOriginal(file, user.getId(), mediaKind);

        MediaAsset mediaAsset = new MediaAsset();
        mediaAsset.setUser(user);
        mediaAsset.setKind(mediaKind);
        mediaAsset.setStorageProvider(StorageProvider.LOCAL);
        mediaAsset.setOriginalPath(original.storagePath());
        mediaAsset.setOriginalContentType(original.contentType());
        mediaAsset.setProcessingStatus(MediaProcessingStatus.SKIPPED);
        mediaAsset.setCreatedAt(Instant.now());

        try {
            BackgroundRemovalResult result = backgroundRemovalService.removeBackground(storageService.resolve(original.storagePath()));
            mediaAsset.setProcessingStatus(result.status());

            if (result.content() != null) {
                StoredFile processed = storageService.storeProcessed(result.content(), result.contentType(), user.getId(), mediaKind);
                mediaAsset.setProcessedPath(processed.storagePath());
                mediaAsset.setProcessedContentType(processed.contentType());
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            mediaAsset.setProcessingStatus(MediaProcessingStatus.FAILED);
        }

        return mediaAssetRepository.save(mediaAsset);
    }

    @Transactional(readOnly = true)
    public MediaAsset getOwnedMedia(Long mediaId, Long userId) {
        return mediaAssetRepository.findByIdAndUser_Id(mediaId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Media not found"));
    }

    public File resolveOriginalFile(MediaAsset mediaAsset) {
        return storageService.resolve(mediaAsset.getOriginalPath()).toFile();
    }

    @Transactional(readOnly = true)
    public Resource loadOriginal(Long mediaId, Long userId) throws IOException {
        MediaAsset mediaAsset = getOwnedMedia(mediaId, userId);
        return storageService.loadAsResource(mediaAsset.getOriginalPath());
    }

    @Transactional(readOnly = true)
    public Resource loadProcessed(Long mediaId, Long userId) throws IOException {
        MediaAsset mediaAsset = getOwnedMedia(mediaId, userId);
        if (mediaAsset.getProcessedPath() == null) {
            throw new ResourceNotFoundException("Processed media not found");
        }
        return storageService.loadAsResource(mediaAsset.getProcessedPath());
    }

    @Transactional(readOnly = true)
    public String originalContentType(Long mediaId, Long userId) {
        return getOwnedMedia(mediaId, userId).getOriginalContentType();
    }

    @Transactional(readOnly = true)
    public String processedContentType(Long mediaId, Long userId) {
        MediaAsset mediaAsset = getOwnedMedia(mediaId, userId);
        if (mediaAsset.getProcessedPath() == null) {
            throw new ResourceNotFoundException("Processed media not found");
        }
        return mediaAsset.getProcessedContentType();
    }

    public MediaAssetResponse toResponse(MediaAsset mediaAsset) {
        return MediaAssetResponse.from(mediaAsset, appProperties.getBaseUrl());
    }

    public void deleteFiles(MediaAsset mediaAsset) throws IOException {
        if (mediaAsset == null) {
            return;
        }
        storageService.deleteIfExists(mediaAsset.getOriginalPath());
        storageService.deleteIfExists(mediaAsset.getProcessedPath());
    }
}
