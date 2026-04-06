package com.drobe.backend.garment;

import com.drew.imaging.ImageMetadataReader;
import com.drew.imaging.ImageProcessingException;
import com.drew.metadata.Metadata;
import com.drew.metadata.exif.ExifSubIFDDirectory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

@Service
public class GarmentService {
    private final GarmentRepository repo;
    private final Path uploadPath;
    private final String baseUrl;

    public GarmentService(
            GarmentRepository repo,
            @Value("${app.upload-dir}") String uploadDir,
            @Value("${app.base-url}") String baseUrl
    ) {
        this.repo = repo;
        this.uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        this.baseUrl = baseUrl;
    }

    public Garment saveGarment(MultipartFile file) throws IOException, ImageProcessingException {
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

        Date exifDate = extractExifDate(target.toFile());

        Instant createdAt;
        if (exifDate != null && exifDate.toInstant().isAfter(Instant.parse("2000-01-01T00:00:00Z"))) {
            createdAt = exifDate.toInstant();
        } else {
            createdAt = Instant.now();
        }

        Garment garment = new Garment(imageUrl, createdAt);

        return repo.save(garment);
    }

    private Date extractExifDate(File file) throws ImageProcessingException, IOException {
        try {
            Metadata metadata = ImageMetadataReader.readMetadata(file);
            ExifSubIFDDirectory directory = metadata.getFirstDirectoryOfType(ExifSubIFDDirectory.class);
            if (directory != null) {
                Date date = directory.getDateOriginal();
                if (date != null) {
                    return date;
                }
            }
        } catch (Exception e) {
            System.out.println("EXIF read failed: " + e.getMessage());
        }
        return null;
    }

    public Page<Garment> getGarments(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return repo.findAll(pageable);
    }

    public void deleteGarment(Long id) throws IOException {
        Garment garment = repo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Garment not found with id: " + id));

        String imageUrl = garment.getImageUrl();

        if (imageUrl != null && !imageUrl.isBlank()) {
            String prefix = baseUrl + "/uploads/";
            if (imageUrl.startsWith(prefix)) {
                String filename = imageUrl.substring(prefix.length());
                Path filePath = uploadPath.resolve(filename).normalize();
                Files.deleteIfExists(filePath);
            }
        }

        repo.delete(garment);
    }
}
