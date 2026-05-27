package com.example.promotion.service;

import com.example.promotion.domain.Coupon;
import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderCalculateRequest;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.promotion.PromotionStrategy;
import com.example.promotion.promotion.strategies.CouponDiscountStrategy;
import com.example.promotion.promotion.strategies.PercentageDiscountStrategy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OrderCalculationServiceTest {
    @Test
    void calculatesFullChain() {
        Promotion percentage = new Promotion();
        percentage.setName("10% Off");
        percentage.setDescription("10% discount");
        percentage.setType(PromotionType.PERCENTAGE);
        percentage.setConfig("{\"rate\":0.10}");
        percentage.setPriority(2);

        Promotion couponPromo = new Promotion();
        couponPromo.setName("Coupon");
        couponPromo.setDescription("Flat coupon");
        couponPromo.setType(PromotionType.COUPON);
        couponPromo.setPriority(4);

        PromotionService promotionService = mock(PromotionService.class);
        when(promotionService.getActivePromotions()).thenReturn(List.of(percentage, couponPromo));

        CouponService couponService = mock(CouponService.class);
        Coupon coupon = new Coupon();
        coupon.setCode("SUMMER10");
        coupon.setDiscountAmount(BigDecimal.TEN);
        when(couponService.getValidCoupon("SUMMER10")).thenReturn(coupon);

        Map<PromotionType, PromotionStrategy> strategyMap = new EnumMap<>(PromotionType.class);
        strategyMap.put(PromotionType.PERCENTAGE, new PercentageDiscountStrategy(new ObjectMapper()));
        strategyMap.put(PromotionType.COUPON, new CouponDiscountStrategy(couponService));

        OrderCalculationService service = new OrderCalculationService(promotionService, strategyMap);

        OrderCalculateRequest request = new OrderCalculateRequest(
                CustomerType.NORMAL,
                List.of(
                        new OrderItemRequest("A100", BigDecimal.valueOf(100), 2),
                        new OrderItemRequest("B200", BigDecimal.valueOf(50), 1)),
                "SUMMER10");

        var response = service.calculate(request);

        assertEquals(BigDecimal.valueOf(250.00).setScale(2), response.subtotal());
        assertEquals(BigDecimal.valueOf(35.00).setScale(2), response.totalDiscount());
        assertEquals(BigDecimal.valueOf(215.00).setScale(2), response.finalPrice());
    }
}
