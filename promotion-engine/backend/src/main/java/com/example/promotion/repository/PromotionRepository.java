package com.example.promotion.repository;

import com.example.promotion.domain.Promotion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PromotionRepository extends JpaRepository<Promotion, Long>, JpaSpecificationExecutor<Promotion> {
    List<Promotion> findByIsActiveTrueAndDeletedAtIsNull();
}
