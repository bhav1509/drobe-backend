package com.drobe.backend.outfit;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface OutfitRepository extends JpaRepository<Outfit, Long>{
    List<Outfit> findAllByOrderByCreatedAtDesc();
}
