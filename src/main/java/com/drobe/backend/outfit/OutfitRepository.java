package com.drobe.backend.outfit;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutfitRepository extends JpaRepository<Outfit, Long>{
    Page<Outfit> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
