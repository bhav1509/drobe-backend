package com.drobe.backend.media;

import com.drobe.backend.security.AppUserPrincipal;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/media")
public class MediaController {
    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @GetMapping("/{id}/original")
    public ResponseEntity<Resource> original(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) throws IOException {
        Resource resource = mediaService.loadOriginal(id, principal.getUserId());
        String contentType = mediaService.originalContentType(id, principal.getUserId());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }

    @GetMapping("/{id}/processed")
    public ResponseEntity<Resource> processed(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUserPrincipal principal
    ) throws IOException {
        Resource resource = mediaService.loadProcessed(id, principal.getUserId());
        String contentType = mediaService.processedContentType(id, principal.getUserId());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
    }
}
