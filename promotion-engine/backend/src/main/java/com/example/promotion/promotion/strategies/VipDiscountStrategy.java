package com.example.promotion.promotion.strategies;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.response.AppliedDiscountDto;
import com.example.promotion.promotion.PromotionContext;
import com.example.promotion.promotion.PromotionStrategy;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class VipDiscountStrategy implements PromotionStrategy {
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final ObjectMapper objectMapper;

    public VipDiscountStrategy(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<AppliedDiscountDto> apply(PromotionContext context) {
        if (context.getCustomerType() != CustomerType.VIP) {
            return Optional.empty();
        }
        Promotion promotion = context.getCurrentPromotion();
        if (promotion == null) {
            return Optional.empty();
        }
        BigDecimal rate = readRate(promotion.getConfig());
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        BigDecimal discount = context.getCurrentTotal().multiply(rate).setScale(MONEY_SCALE, ROUNDING);
        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        return Optional.of(new AppliedDiscountDto(
                promotion.getName(),
                promotion.getDescription(),
                discount));
    }

    @Override
    public PromotionType getSupportedType() {
        return PromotionType.VIP;
    }

    private BigDecimal readRate(String config) {
        if (config == null || config.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(config);
            if (node.has("rate")) {
                return node.get("rate").decimalValue();
            }
        } catch (Exception ignored) {
            return null;
        }
        return null;
    }
}
