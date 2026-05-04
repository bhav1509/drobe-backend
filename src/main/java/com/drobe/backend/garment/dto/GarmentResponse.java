package com.drobe.backend.garment.dto;

import com.drobe.backend.garment.Garment;
import com.drobe.backend.media.dto.MediaAssetResponse;

import java.time.Instant;

public record GarmentResponse(
        Long id,
        Instant createdAt,
        MediaAssetResponse media
) {
    public static GarmentResponse from(Garment garment, String baseUrl) {
        return new GarmentResponse(
                garment.getId(),
                garment.getCreatedAt(),
                MediaAssetResponse.from(garment.getMediaAsset(), baseUrl)
        );
    }
}
