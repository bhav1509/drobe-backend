package com.drobe.backend.garment;

import com.drobe.backend.media.MediaAsset;
import com.drobe.backend.user.User;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "garments")
public class Garment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "media_asset_id")
    private MediaAsset mediaAsset;

    private Instant createdAt;

    public Garment() {
    }

    public Garment(User user, MediaAsset mediaAsset, Instant createdAt) {
        this.user = user;
        this.mediaAsset = mediaAsset;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public MediaAsset getMediaAsset() {
        return mediaAsset;
    }

    public void setMediaAsset(MediaAsset mediaAsset) {
        this.mediaAsset = mediaAsset;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
