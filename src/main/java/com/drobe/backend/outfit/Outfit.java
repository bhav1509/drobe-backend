package com.drobe.backend.outfit;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name="outfits")
public class Outfit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String imageUrl;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Outfit() {}

    public Outfit(String imageUrl){
        this.imageUrl = imageUrl;
    }

    public Long getId(){ return id; }
    public String getImageUrl(){ return imageUrl; }
    public void setImageUrl(String imageUrl){ this.imageUrl = imageUrl; }
    public Instant getCreatedAt(){return createdAt; }

}
