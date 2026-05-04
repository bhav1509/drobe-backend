package com.drobe.backend.media;

import com.cloudinary.Cloudinary;
import com.cloudinary.Transformation;
import com.cloudinary.utils.ObjectUtils;
import com.drobe.backend.config.AppProperties;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@Service
public class CloudinaryBackgroundRemovalService implements BackgroundRemovalService {
    private final ObjectProvider<Cloudinary> cloudinaryProvider;
    private final AppProperties appProperties;
    private final HttpClient httpClient;

    public CloudinaryBackgroundRemovalService(ObjectProvider<Cloudinary> cloudinaryProvider, AppProperties appProperties) {
        this.cloudinaryProvider = cloudinaryProvider;
        this.appProperties = appProperties;
        this.httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
    }

    @Override
    public BackgroundRemovalResult removeBackground(Path originalPath) throws IOException, InterruptedException {
        AppProperties.Cloudinary cloudinaryConfig = appProperties.getMedia().getCloudinary();
        Cloudinary cloudinary = cloudinaryProvider.getIfAvailable();

        if (!cloudinaryConfig.isEnabled() || cloudinary == null) {
            return BackgroundRemovalResult.skipped();
        }

        String publicId = buildPublicId(cloudinaryConfig.getFolder());

        try {
            cloudinary.uploader().upload(originalPath.toFile(), ObjectUtils.asMap(
                    "public_id", publicId,
                    "resource_type", "image",
                    "overwrite", true
            ));

            String transformedUrl = cloudinary.url()
                    .secure(true)
                    .transformation(new Transformation().effect("background_removal"))
                    .generate(publicId + ".png");

            byte[] transformedContent = downloadWithRetry(transformedUrl, cloudinaryConfig.getPollAttempts(), cloudinaryConfig.getPollDelay());
            return new BackgroundRemovalResult(transformedContent, MediaType.IMAGE_PNG_VALUE, MediaProcessingStatus.READY);
        } catch (Exception ex) {
            return new BackgroundRemovalResult(null, null, MediaProcessingStatus.FAILED);
        } finally {
            try {
                cloudinary.uploader().destroy(publicId, ObjectUtils.asMap("resource_type", "image", "invalidate", true));
            } catch (Exception ignored) {
            }
        }
    }

    private byte[] downloadWithRetry(String transformedUrl, int attempts, Duration pollDelay)
            throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(transformedUrl))
                .GET()
                .build();

        IOException lastError = null;

        for (int attempt = 1; attempt <= attempts; attempt++) {
            HttpResponse<byte[]> response;
            try {
                response = httpClient.send(request, HttpResponse.BodyHandlers.ofByteArray());
            } catch (IOException ex) {
                lastError = ex;
                sleepIfNeeded(attempt, attempts, pollDelay);
                continue;
            }

            if (response.statusCode() == 200) {
                return response.body();
            }

            if (response.statusCode() != 420 && response.statusCode() != 423) {
                throw new IOException("Cloudinary background removal failed with status " + response.statusCode());
            }

            sleepIfNeeded(attempt, attempts, pollDelay);
        }

        if (lastError != null) {
            throw lastError;
        }

        throw new IOException("Cloudinary background removal did not complete in time");
    }

    private void sleepIfNeeded(int attempt, int attempts, Duration pollDelay) throws InterruptedException {
        if (attempt < attempts) {
            Thread.sleep(pollDelay.toMillis());
        }
    }

    private String buildPublicId(String folder) {
        if (StringUtils.hasText(folder)) {
            return folder + "/" + UUID.randomUUID();
        }
        return UUID.randomUUID().toString();
    }
}
