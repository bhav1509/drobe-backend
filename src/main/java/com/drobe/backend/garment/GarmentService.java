package com.drobe.backend.garment;

import com.drobe.backend.common.ImageCaptureTimeExtractor;
import com.drobe.backend.common.ResourceNotFoundException;
import com.drobe.backend.config.AppProperties;
import com.drobe.backend.garment.dto.GarmentResponse;
import com.drobe.backend.media.MediaAsset;
import com.drobe.backend.media.MediaKind;
import com.drobe.backend.media.MediaService;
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

@Service
public class GarmentService {
    private final GarmentRepository repo;
    private final UserRepository userRepository;
    private final MediaService mediaService;
    private final ImageCaptureTimeExtractor imageCaptureTimeExtractor;
    private final AppProperties appProperties;

    public GarmentService(
            GarmentRepository repo,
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
    public GarmentResponse saveGarment(Long userId, MultipartFile file) throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        MediaAsset mediaAsset = mediaService.create(user, file, MediaKind.GARMENT);
        var originalFile = mediaService.resolveOriginalFile(mediaAsset);

        Garment garment = new Garment(
                user,
                mediaAsset,
                imageCaptureTimeExtractor.extractOrNow(originalFile)
        );

        Garment saved = repo.save(garment);
        return GarmentResponse.from(saved, appProperties.getBaseUrl());
    }

    @Transactional(readOnly = true)
    public Page<GarmentResponse> getGarments(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return repo.findByUser_IdOrderByCreatedAtDesc(userId, pageable)
                .map(garment -> GarmentResponse.from(garment, appProperties.getBaseUrl()));
    }

    @Transactional
    public void deleteGarment(Long userId, Long id) throws IOException {
        Garment garment = repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Garment not found with id: " + id));

        if (garment.getUser() == null || !garment.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Garment not found with id: " + id);
        }

        mediaService.deleteFiles(garment.getMediaAsset());
        repo.delete(garment);
    }
}
