package com.drobe.backend.media.dto;

import com.drobe.backend.media.MediaAsset;

import java.time.Instant;

public record MediaAssetResponse(
        Long id,
        String originalUrl,
        String processedUrl,
        String processingStatus,
        Instant createdAt
) {
    public static MediaAssetResponse from(MediaAsset asset, String baseUrl) {
        String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String originalUrl = normalizedBaseUrl + "/api/media/" + asset.getId() + "/original";
        String processedUrl = asset.getProcessedPath() == null ? null : normalizedBaseUrl + "/api/media/" + asset.getId() + "/processed";
        return new MediaAssetResponse(
                asset.getId(),
                originalUrl,
                processedUrl,
                asset.getProcessingStatus().name(),
                asset.getCreatedAt()
        );
    }
}
