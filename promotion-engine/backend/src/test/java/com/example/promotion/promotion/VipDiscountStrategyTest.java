package com.example.promotion.promotion;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.promotion.strategies.VipDiscountStrategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VipDiscountStrategyTest {
    @Test
    void appliesOnlyForVip() {
        VipDiscountStrategy strategy = new VipDiscountStrategy(new ObjectMapper());
        Promotion promotion = new Promotion();
        promotion.setName("VIP Discount");
        promotion.setDescription("VIP rate");
        promotion.setType(PromotionType.VIP);
        promotion.setConfig("{\"rate\":0.05}");

        PromotionContext vipContext = new PromotionContext(
                CustomerType.VIP,
                List.of(new OrderItemRequest("A100", BigDecimal.valueOf(100), 1)),
                null);
        vipContext.setCurrentPromotion(promotion);

        PromotionContext normalContext = new PromotionContext(
                CustomerType.NORMAL,
                List.of(new OrderItemRequest("A100", BigDecimal.valueOf(100), 1)),
                null);
        normalContext.setCurrentPromotion(promotion);

        assertTrue(strategy.apply(vipContext).isPresent());
        assertFalse(strategy.apply(normalContext).isPresent());
    }
}
