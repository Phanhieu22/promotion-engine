package com.example.promotion.promotion;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.promotion.strategies.PercentageDiscountStrategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PercentageDiscountStrategyTest {
    @Test
    void appliesRateToCurrentTotal() {
        PercentageDiscountStrategy strategy = new PercentageDiscountStrategy(new ObjectMapper());
        Promotion promotion = new Promotion();
        promotion.setName("10% Off");
        promotion.setDescription("10% discount");
        promotion.setType(PromotionType.PERCENTAGE);
        promotion.setConfig("{\"rate\":0.10}");

        PromotionContext context = new PromotionContext(
                CustomerType.NORMAL,
                List.of(new OrderItemRequest("A100", BigDecimal.valueOf(100), 2)),
                null);
        context.setCurrentPromotion(promotion);

        var result = strategy.apply(context);

        assertTrue(result.isPresent());
        assertEquals(BigDecimal.valueOf(20.00).setScale(2), result.get().amount());
    }
}
