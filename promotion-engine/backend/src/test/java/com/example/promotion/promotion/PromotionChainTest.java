package com.example.promotion.promotion;

import com.example.promotion.domain.Coupon;
import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.promotion.strategies.CouponDiscountStrategy;
import com.example.promotion.promotion.strategies.PercentageDiscountStrategy;
import com.example.promotion.service.CouponService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PromotionChainTest {
    @Test
    void couponAlwaysRunsLast() {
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
        couponPromo.setPriority(1);

        CouponService couponService = mock(CouponService.class);
        Coupon coupon = new Coupon();
        coupon.setCode("SUMMER10");
        coupon.setDiscountAmount(BigDecimal.TEN);
        when(couponService.getValidCoupon("SUMMER10")).thenReturn(coupon);

        Map<PromotionType, PromotionStrategy> strategyMap = new EnumMap<>(PromotionType.class);
        strategyMap.put(PromotionType.PERCENTAGE, new PercentageDiscountStrategy(new ObjectMapper()));
        strategyMap.put(PromotionType.COUPON, new CouponDiscountStrategy(couponService));

        PromotionContext context = new PromotionContext(
                CustomerType.NORMAL,
                List.of(new OrderItemRequest("A100", BigDecimal.valueOf(100), 1)),
                "SUMMER10");

        PromotionChain chain = new PromotionChain(List.of(couponPromo, percentage), strategyMap);
        chain.execute(context);

        assertEquals(BigDecimal.valueOf(80.00).setScale(2), context.getCurrentTotal());
    }
}
