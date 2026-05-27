package com.example.promotion.controller;

import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.PromotionCreateRequest;
import com.example.promotion.dto.request.PromotionPriorityUpdateRequest;
import com.example.promotion.dto.request.PromotionStatusRequest;
import com.example.promotion.dto.request.PromotionTestRequest;
import com.example.promotion.dto.request.PromotionUpdateRequest;
import com.example.promotion.dto.response.PromotionAdminDto;
import com.example.promotion.dto.response.PromotionTestResponse;
import com.example.promotion.service.PromotionAdminService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/promotions")
public class AdminPromotionController {
    private final PromotionAdminService promotionAdminService;

    public AdminPromotionController(PromotionAdminService promotionAdminService) {
        this.promotionAdminService = promotionAdminService;
    }

    @GetMapping
    public Page<PromotionAdminDto> listPromotions(
            @RequestParam(required = false) PromotionType type,
            @RequestParam(required = false) Boolean active,
            Pageable pageable) {
        return promotionAdminService.listPromotions(type, active, pageable);
    }

    @GetMapping("/{id}")
    public PromotionAdminDto getPromotion(@PathVariable Long id) {
        return promotionAdminService.getPromotion(id);
    }

    @PostMapping
    public PromotionAdminDto create(@Valid @RequestBody PromotionCreateRequest request) {
        return promotionAdminService.createPromotion(request);
    }

    @PutMapping("/{id}")
    public PromotionAdminDto update(@PathVariable Long id, @Valid @RequestBody PromotionUpdateRequest request) {
        return promotionAdminService.updatePromotion(id, request);
    }

    @PatchMapping("/{id}/status")
    public PromotionAdminDto updateStatus(@PathVariable Long id, @Valid @RequestBody PromotionStatusRequest request) {
        return promotionAdminService.setActive(id, request.isActive());
    }

    @PutMapping("/priorities")
    public void updatePriorities(@Valid @RequestBody List<PromotionPriorityUpdateRequest> updates) {
        promotionAdminService.updatePriorities(updates);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        promotionAdminService.deletePromotion(id);
    }

    @PostMapping("/test")
    public PromotionTestResponse test(@Valid @RequestBody PromotionTestRequest request) {
        return promotionAdminService.testPromotion(request);
    }
}
