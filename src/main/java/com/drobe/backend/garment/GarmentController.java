package com.drobe.backend.garment;

import com.drobe.backend.garment.dto.GarmentResponse;
import com.drobe.backend.security.AppUserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/garments")
@CrossOrigin
public class GarmentController {

    private final GarmentService service;

    public GarmentController(GarmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<GarmentResponse> uploadGarment(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestParam("file") MultipartFile file
    ) throws IOException {
        GarmentResponse saved = service.saveGarment(principal.getUserId(), file);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<Page<GarmentResponse>> getGarments(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.getGarments(principal.getUserId(), page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGarment(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable Long id
    ) throws IOException {
        service.deleteGarment(principal.getUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
