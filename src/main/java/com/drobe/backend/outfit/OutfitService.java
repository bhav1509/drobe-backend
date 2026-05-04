package com.drobe.backend.outfit;

import com.drobe.backend.common.ImageCaptureTimeExtractor;
import com.drobe.backend.common.ResourceNotFoundException;
import com.drobe.backend.config.AppProperties;
import com.drobe.backend.media.MediaAsset;
import com.drobe.backend.media.MediaKind;
import com.drobe.backend.media.MediaService;
import com.drobe.backend.outfit.dto.OutfitResponse;
import com.drobe.backend.user.User;
import com.drobe.backend.user.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;

@Service
public class OutfitService {
    private final OutfitRepository repo;
    private final UserRepository userRepository;
    private final MediaService mediaService;
    private final ImageCaptureTimeExtractor imageCaptureTimeExtractor;
    private final AppProperties appProperties;

    public OutfitService(
            OutfitRepository repo,
            UserRepository userRepository,
            MediaService mediaService,
            ImageCaptureTimeExtractor imageCaptureTimeExtractor,
            AppProperties appProperties
    ) {
        this.repo = repo;
        this.userRepository = userRepository;
        this.mediaService = mediaService;
        this.imageCaptureTimeExtractor = imageCaptureTimeExtractor;
        this.appProperties = appProperties;
    }

    @Transactional
    public OutfitResponse saveOutfit(Long userId, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        MediaAsset mediaAsset = mediaService.create(user, file, MediaKind.OUTFIT);
        Instant createdAt = imageCaptureTimeExtractor.extractOrNow(mediaService.resolveOriginalFile(mediaAsset));

        Outfit outfit = new Outfit(user, mediaAsset, createdAt);
        Outfit saved = repo.save(outfit);
        return OutfitResponse.from(saved, appProperties.getBaseUrl());
    }

    @Transactional(readOnly = true)
    public Page<OutfitResponse> getOutfits(Long userId, int page, int size){
        Pageable pageable = PageRequest.of(page,size,Sort.by(Sort.Direction.DESC, "createdAt"));
        return repo.findByUser_IdOrderByCreatedAtDesc(userId, pageable)
                .map(outfit -> OutfitResponse.from(outfit, appProperties.getBaseUrl()));
    }

    @Transactional
    public void deleteOutfit(Long userId, Long id) throws IOException {
        Outfit outfit = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Outfit not found with id: " + id));

        if (outfit.getUser() == null || !outfit.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Outfit not found with id: " + id);
        }

        mediaService.deleteFiles(outfit.getMediaAsset());
        repo.delete(outfit);
    }
}
