package com.example.promotion.service;

import com.example.promotion.domain.Promotion;
import com.example.promotion.dto.request.OrderCalculateRequest;
import com.example.promotion.dto.response.AppliedDiscountDto;
import com.example.promotion.dto.response.OrderCalculateResponse;
import com.example.promotion.promotion.PromotionChain;
import com.example.promotion.promotion.PromotionContext;
import com.example.promotion.promotion.PromotionStrategy;
import com.example.promotion.domain.enums.PromotionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class OrderCalculationService {
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final PromotionService promotionService;
    private final Map<PromotionType, PromotionStrategy> strategyMap;

    public OrderCalculationService(PromotionService promotionService,
            Map<PromotionType, PromotionStrategy> strategyMap) {
        this.promotionService = promotionService;
        this.strategyMap = strategyMap;
    }

    public OrderCalculateResponse calculate(OrderCalculateRequest request) {
        List<Promotion> activePromotions = promotionService.getActivePromotions();
        PromotionContext context = new PromotionContext(
                request.customerType(),
                request.items(),
                request.couponCode());
        PromotionChain chain = new PromotionChain(activePromotions, strategyMap);
        List<AppliedDiscountDto> appliedDiscounts = chain.execute(context);
        BigDecimal totalDiscount = appliedDiscounts.stream()
                .map(AppliedDiscountDto::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(MONEY_SCALE, ROUNDING);
        BigDecimal finalPrice = context.getCurrentTotal().setScale(MONEY_SCALE, ROUNDING);
        return new OrderCalculateResponse(
                context.getSubtotal().setScale(MONEY_SCALE, ROUNDING),
                appliedDiscounts,
                totalDiscount,
                finalPrice);
    }
}
