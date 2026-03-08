package com.drobe.backend.outfit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class OutfitService {
    private final OutfitRepository repo;
    private final Path uploadPath;
    private final String baseUrl;

    public OutfitService(OutfitRepository repo, @Value("${app.upload-dir}") String uploadDir, @Value("${app.base-url}") String baseUrl) {
        this.repo = repo;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.baseUrl = baseUrl;
    }

    public Outfit saveOutfit(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File is required");
        }
        Files.createDirectories(uploadPath);
        String original = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = "";
        int dot = original.lastIndexOf('.');
        if (dot >= 0 && dot < original.length() - 1) {
            ext = original.substring(dot);
        }
        String filename = UUID.randomUUID() + ext;
        Path target = uploadPath.resolve(filename);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        String imageUrl = baseUrl + "/uploads/" + filename;
        Outfit outfit = new Outfit(imageUrl);
        return repo.save(outfit);
    }
}
