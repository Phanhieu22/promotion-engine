package com.example.promotion.service;

import com.example.promotion.domain.Promotion;
import com.example.promotion.dto.response.PromotionDto;
import com.example.promotion.exception.PromotionNotFoundException;
import com.example.promotion.repository.PromotionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class PromotionService {
    private final PromotionRepository promotionRepository;
    private final ObjectMapper objectMapper;

    public PromotionService(PromotionRepository promotionRepository, ObjectMapper objectMapper) {
        this.promotionRepository = promotionRepository;
        this.objectMapper = objectMapper;
    }

    public List<Promotion> getActivePromotions() {
        return promotionRepository.findByIsActiveTrueAndDeletedAtIsNull();
    }

    public List<PromotionDto> getAllPromotions() {
        return promotionRepository.findByIsActiveTrueAndDeletedAtIsNull().stream()
                .map(this::toDto)
                .toList();
    }

    public PromotionDto getPromotion(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new PromotionNotFoundException("Promotion " + id + " not found"));
        if (promotion.getDeletedAt() != null || !promotion.isActive()) {
            throw new PromotionNotFoundException("Promotion " + id + " not found");
        }
        return toDto(promotion);
    }

    private PromotionDto toDto(Promotion promotion) {
        return new PromotionDto(
                promotion.getId(),
                promotion.getName(),
                promotion.getDescription(),
                promotion.getType(),
                parseConfig(promotion.getConfig()),
                promotion.getPriority(),
                promotion.isActive());
    }

    private Map<String, Object> parseConfig(String config) {
        if (config == null || config.isBlank()) {
            return Collections.emptyMap();
        }
        try {
            return objectMapper.readValue(config, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception ignored) {
            return Collections.emptyMap();
        }
    }
}
