package com.drobe.backend.media;

import com.drobe.backend.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "media_assets", indexes = {
        @Index(name = "idx_media_assets_user_id", columnList = "user_id")
})
public class MediaAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaKind kind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StorageProvider storageProvider;

    @Column(nullable = false)
    private String originalPath;

    @Column(nullable = false)
    private String originalContentType;

    @Column
    private String processedPath;

    @Column
    private String processedContentType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MediaProcessingStatus processingStatus;

    @Column(nullable = false)
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public MediaKind getKind() {
        return kind;
    }

    public void setKind(MediaKind kind) {
        this.kind = kind;
    }

    public StorageProvider getStorageProvider() {
        return storageProvider;
    }

    public void setStorageProvider(StorageProvider storageProvider) {
        this.storageProvider = storageProvider;
    }

    public String getOriginalPath() {
        return originalPath;
    }

    public void setOriginalPath(String originalPath) {
        this.originalPath = originalPath;
    }

    public String getOriginalContentType() {
        return originalContentType;
    }

    public void setOriginalContentType(String originalContentType) {
        this.originalContentType = originalContentType;
    }

    public String getProcessedPath() {
        return processedPath;
    }

    public void setProcessedPath(String processedPath) {
        this.processedPath = processedPath;
    }

    public String getProcessedContentType() {
        return processedContentType;
    }

    public void setProcessedContentType(String processedContentType) {
        this.processedContentType = processedContentType;
    }

    public MediaProcessingStatus getProcessingStatus() {
        return processingStatus;
    }

    public void setProcessingStatus(MediaProcessingStatus processingStatus) {
        this.processingStatus = processingStatus;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
