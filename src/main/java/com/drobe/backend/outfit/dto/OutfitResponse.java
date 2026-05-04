package com.drobe.backend.outfit.dto;

import com.drobe.backend.media.dto.MediaAssetResponse;
import com.drobe.backend.outfit.Outfit;

import java.time.Instant;

public record OutfitResponse(
        Long id,
        Instant createdAt,
        MediaAssetResponse media
) {
    public static OutfitResponse from(Outfit outfit, String baseUrl) {
        return new OutfitResponse(
                outfit.getId(),
                outfit.getCreatedAt(),
                MediaAssetResponse.from(outfit.getMediaAsset(), baseUrl)
        );
    }
}
