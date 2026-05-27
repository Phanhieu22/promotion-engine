package com.example.promotion.dto.response;

import com.example.promotion.domain.enums.PromotionType;
import java.time.LocalDateTime;
import java.util.Map;

public record PromotionAdminDto(
        Long id,
        String name,
        String description,
        PromotionType type,
        Map<String, Object> config,
        int priority,
        boolean isActive,
        LocalDateTime createdAt) {
}
