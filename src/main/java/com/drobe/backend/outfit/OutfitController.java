package com.drobe.backend.outfit;

import org.springframework.http.MediaType;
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
    public Outfit upload(@RequestPart("file")MultipartFile file) throws IOException{
        return service.saveOutfit(file);
    }

    @GetMapping
    public List<Outfit> listLatestFirst(){
        return repo.findAllByOrderByCreatedAtDesc();
    }
}
