package com.drobe.backend.outfit;

import com.drobe.backend.outfit.dto.OutfitResponse;
import com.drobe.backend.security.AppUserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/outfits")
public class OutfitController {
    private final OutfitService service;

    public OutfitController(OutfitService service) {
        this.service = service;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public OutfitResponse upload(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestPart("file") MultipartFile file
    ) throws IOException {
        return service.saveOutfit(principal.getUserId(), file);
    }

    @GetMapping
    public ResponseEntity<Page<OutfitResponse>> getOutfits(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ResponseEntity.ok(service.getOutfits(principal.getUserId(), page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOutfit(
            @AuthenticationPrincipal AppUserPrincipal principal,
            @PathVariable("id") Long id
    ) throws IOException {
        service.deleteOutfit(principal.getUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
