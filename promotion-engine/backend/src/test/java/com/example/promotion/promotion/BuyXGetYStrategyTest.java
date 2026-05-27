package com.example.promotion.promotion;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.promotion.strategies.BuyXGetYStrategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BuyXGetYStrategyTest {
    @Test
    void appliesCheapestItemFree() {
        BuyXGetYStrategy strategy = new BuyXGetYStrategy(new ObjectMapper());
        Promotion promotion = new Promotion();
        promotion.setName("Buy 2 Get 1 Free");
        promotion.setDescription("Buy 2 get 1");
        promotion.setType(PromotionType.BUY_X_GET_Y);
        promotion.setConfig("{\"buyQty\":2,\"getQty\":1}");

        PromotionContext context = new PromotionContext(
                CustomerType.NORMAL,
                List.of(
                        new OrderItemRequest("A100", BigDecimal.valueOf(100), 1),
                        new OrderItemRequest("B200", BigDecimal.valueOf(50), 1),
                        new OrderItemRequest("C300", BigDecimal.valueOf(75), 1)),
                null);
        context.setCurrentPromotion(promotion);

        var result = strategy.apply(context);

        assertTrue(result.isPresent());
        assertEquals(BigDecimal.valueOf(50.00).setScale(2), result.get().amount());
    }
}
