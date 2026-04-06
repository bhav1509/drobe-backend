package com.drobe.backend.outfit;

import com.drew.imaging.ImageProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/outfits")
public class OutfitController {
    private final OutfitService service;
    private final OutfitRepository repo;

    public OutfitController(OutfitService service, OutfitRepository repo) {
        this.service = service;
        this.repo = repo;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Outfit upload(@RequestPart("file")MultipartFile file) throws IOException, ImageProcessingException {
        return service.saveOutfit(file);
    }

    @GetMapping
    public ResponseEntity<Page<Outfit>> getOutfits(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        return ResponseEntity.ok(service.getOutfits(page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOutfit(@PathVariable("id") Long id) throws IOException {
        service.deleteOutfit(id);
        return ResponseEntity.noContent().build();
    }
}
