package com.drobe.backend.garment;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GarmentRepository extends JpaRepository<Garment, Long> {
    Page<Garment> findByUser_IdOrderByCreatedAtDesc(Long userId, Pageable pageable);
}
