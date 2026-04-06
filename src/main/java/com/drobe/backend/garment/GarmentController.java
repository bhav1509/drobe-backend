package com.drobe.backend.garment;

import com.drew.imaging.ImageProcessingException;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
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
    public ResponseEntity<Garment> uploadGarment(@RequestParam("file") MultipartFile file)
            throws IOException, ImageProcessingException {
        Garment saved = service.saveGarment(file);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<Page<Garment>> getGarments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.getGarments(page, size));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGarment(@PathVariable Long id) throws IOException {
        service.deleteGarment(id);
        return ResponseEntity.noContent().build();
    }
}
