package com.example.promotion.service;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.AuditAction;
import com.example.promotion.domain.enums.AuditEntityType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.PromotionCreateRequest;
import com.example.promotion.dto.request.PromotionPriorityUpdateRequest;
import com.example.promotion.dto.request.PromotionTestRequest;
import com.example.promotion.dto.request.PromotionUpdateRequest;
import com.example.promotion.dto.response.PromotionAdminDto;
import com.example.promotion.dto.response.PromotionTestResponse;
import com.example.promotion.exception.PromotionNotFoundException;
import com.example.promotion.promotion.PromotionChain;
import com.example.promotion.promotion.PromotionContext;
import com.example.promotion.promotion.PromotionStrategy;
import com.example.promotion.repository.PromotionRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

@Service
public class PromotionAdminService {
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final PromotionRepository promotionRepository;
    private final PromotionValidationService validationService;
    private final AuditService auditService;
    private final ObjectMapper objectMapper;
    private final Map<PromotionType, PromotionStrategy> strategyMap;

    public PromotionAdminService(PromotionRepository promotionRepository,
            PromotionValidationService validationService,
            AuditService auditService,
            ObjectMapper objectMapper,
            Map<PromotionType, PromotionStrategy> strategyMap) {
        this.promotionRepository = promotionRepository;
        this.validationService = validationService;
        this.auditService = auditService;
        this.objectMapper = objectMapper;
        this.strategyMap = strategyMap;
    }

    public Page<PromotionAdminDto> listPromotions(PromotionType type, Boolean isActive, Pageable pageable) {
        Specification<Promotion> spec = Specification.where(notDeleted());
        if (type != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("type"), type));
        }
        if (isActive != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("isActive"), isActive));
        }
        return promotionRepository.findAll(spec, pageable).map(this::toAdminDto);
    }

    public PromotionAdminDto getPromotion(Long id) {
        Promotion promotion = getActiveRecord(id);
        return toAdminDto(promotion);
    }

    @Transactional
    public PromotionAdminDto createPromotion(PromotionCreateRequest request) {
        validationService.validate(request.type(), request.config());
        Promotion promotion = new Promotion();
        promotion.setName(request.name());
        promotion.setDescription(request.description());
        promotion.setType(request.type());
        promotion.setConfig(toConfigJson(request.config()));
        promotion.setPriority(request.priority());
        promotion.setActive(false);
        Promotion saved = promotionRepository.save(promotion);
        auditService.logAction(AuditAction.CREATE, AuditEntityType.PROMOTION, saved.getId(), null, toAdminDto(saved));
        return toAdminDto(saved);
    }

    @Transactional
    public PromotionAdminDto updatePromotion(Long id, PromotionUpdateRequest request) {
        Promotion promotion = getActiveRecord(id);
        validationService.validate(promotion.getType(), request.config());
        PromotionAdminDto before = toAdminDto(promotion);
        promotion.setName(request.name());
        promotion.setDescription(request.description());
        promotion.setConfig(toConfigJson(request.config()));
        promotion.setPriority(request.priority());
        Promotion saved = promotionRepository.save(promotion);
        auditService.logAction(AuditAction.UPDATE, AuditEntityType.PROMOTION, saved.getId(), before, toAdminDto(saved));
        return toAdminDto(saved);
    }

    @Transactional
    public PromotionAdminDto setActive(Long id, boolean active) {
        Promotion promotion = getActiveRecord(id);
        PromotionAdminDto before = toAdminDto(promotion);
        promotion.setActive(active);
        Promotion saved = promotionRepository.save(promotion);
        auditService.logAction(active ? AuditAction.ACTIVATE : AuditAction.DEACTIVATE,
                AuditEntityType.PROMOTION,
                saved.getId(),
                before,
                toAdminDto(saved));
        return toAdminDto(saved);
    }

    @Transactional
    public void deletePromotion(Long id) {
        Promotion promotion = getActiveRecord(id);
        promotion.setDeletedAt(LocalDateTime.now());
        promotion.setActive(false);
        Promotion saved = promotionRepository.save(promotion);
        auditService.logAction(AuditAction.DELETE, AuditEntityType.PROMOTION, saved.getId(), toAdminDto(saved), null);
    }

    @Transactional
    public void updatePriorities(List<PromotionPriorityUpdateRequest> updates) {
        if (updates == null || updates.isEmpty()) {
            return;
        }
        updates.stream()
                .sorted(Comparator.comparingInt(PromotionPriorityUpdateRequest::priority))
                .forEach(update -> {
                    Promotion promotion = getActiveRecord(update.id());
                    int oldPriority = promotion.getPriority();
                    promotion.setPriority(update.priority());
                    promotionRepository.save(promotion);
                    auditService.logAction(
                            AuditAction.PRIORITY_CHANGE,
                            AuditEntityType.PROMOTION,
                            promotion.getId(),
                            Map.of("priority", oldPriority),
                            Map.of("priority", update.priority()));
                });
    }

    public PromotionTestResponse testPromotion(PromotionTestRequest request) {
        validationService.validate(request.type(), request.config());
        Promotion promotion = new Promotion();
        promotion.setName("Test Promotion");
        promotion.setDescription("Test Preview");
        promotion.setType(request.type());
        promotion.setConfig(toConfigJson(request.config()));
        promotion.setPriority(1);
        promotion.setActive(true);

        PromotionContext context = new PromotionContext(request.customerType(), request.items(), null);
        PromotionChain chain = new PromotionChain(List.of(promotion), strategyMap);
        BigDecimal discount = chain.execute(context).stream()
                .map(dto -> dto.amount() == null ? BigDecimal.ZERO : dto.amount())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, ROUNDING);
        BigDecimal finalPrice = context.getCurrentTotal().setScale(MONEY_SCALE, ROUNDING);
        return new PromotionTestResponse(
                context.getSubtotal().setScale(MONEY_SCALE, ROUNDING),
                discount,
                finalPrice);
    }

    private Promotion getActiveRecord(Long id) {
        Promotion promotion = promotionRepository.findById(id)
                .orElseThrow(() -> new PromotionNotFoundException("Promotion " + id + " not found"));
        if (promotion.getDeletedAt() != null) {
            throw new PromotionNotFoundException("Promotion " + id + " not found");
        }
        return promotion;
    }

    private String toConfigJson(Object config) {
        try {
            return objectMapper.writeValueAsString(config);
        } catch (Exception ex) {
            return "{}";
        }
    }

    private PromotionAdminDto toAdminDto(Promotion promotion) {
        return new PromotionAdminDto(
                promotion.getId(),
                promotion.getName(),
                promotion.getDescription(),
                promotion.getType(),
                parseConfig(promotion.getConfig()),
                promotion.getPriority(),
                promotion.isActive(),
                promotion.getCreatedAt());
    }

    private Map<String, Object> parseConfig(String config) {
        if (config == null || config.isBlank()) {
            return Map.of();
        }
        try {
            return objectMapper.readValue(config, new TypeReference<Map<String, Object>>() {
            });
        } catch (Exception ignored) {
            return Map.of();
        }
    }

    private Specification<Promotion> notDeleted() {
        return (root, query, cb) -> cb.isNull(root.get("deletedAt"));
    }
}
