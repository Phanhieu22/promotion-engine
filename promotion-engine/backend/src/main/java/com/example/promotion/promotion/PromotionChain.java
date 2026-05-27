package com.example.promotion.promotion;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.response.AppliedDiscountDto;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class PromotionChain {
    private final List<Promotion> promotions;
    private final Map<PromotionType, PromotionStrategy> strategyMap;

    public PromotionChain(List<Promotion> activePromotions,
            Map<PromotionType, PromotionStrategy> strategyMap) {
        this.promotions = activePromotions.stream()
                .sorted(Comparator.comparingInt(this::priorityKey))
                .toList();
        this.strategyMap = strategyMap;
    }

    public List<AppliedDiscountDto> execute(PromotionContext context) {
        for (Promotion promotion : promotions) {
            PromotionStrategy strategy = strategyMap.get(promotion.getType());
            if (strategy == null) {
                continue;
            }
            context.setCurrentPromotion(promotion);
            strategy.apply(context).ifPresent(context::applyDiscount);
        }
        return context.getAppliedDiscounts();
    }

    private int priorityKey(Promotion promotion) {
        if (promotion.getType() == PromotionType.COUPON) {
            return Integer.MAX_VALUE;
        }
        return promotion.getPriority();
    }
}
