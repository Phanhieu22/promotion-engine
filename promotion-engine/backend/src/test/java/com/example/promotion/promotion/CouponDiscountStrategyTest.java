package com.example.promotion.promotion;

import com.example.promotion.domain.Coupon;
import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.exception.CouponNotFoundException;
import com.example.promotion.promotion.strategies.CouponDiscountStrategy;
import com.example.promotion.service.CouponService;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CouponDiscountStrategyTest {
    @Test
    void appliesCouponWhenValid() {
        CouponService couponService = mock(CouponService.class);
        Coupon coupon = new Coupon();
        coupon.setCode("SUMMER10");
        coupon.setDiscountAmount(BigDecimal.TEN);
        when(couponService.getValidCoupon("SUMMER10")).thenReturn(coupon);

        CouponDiscountStrategy strategy = new CouponDiscountStrategy(couponService);
        Promotion promotion = new Promotion();
        promotion.setName("Coupon");
        promotion.setDescription("Flat coupon");
        promotion.setType(PromotionType.COUPON);

        PromotionContext context = new PromotionContext(
                CustomerType.NORMAL,
                List.of(new OrderItemRequest("A100", BigDecimal.valueOf(100), 1)),
                "SUMMER10");
        context.setCurrentPromotion(promotion);

        assertTrue(strategy.apply(context).isPresent());
    }

    @Test
    void throwsWhenCouponInvalid() {
        CouponService couponService = mock(CouponService.class);
        when(couponService.getValidCoupon("BAD")).thenThrow(new CouponNotFoundException("bad"));

        CouponDiscountStrategy strategy = new CouponDiscountStrategy(couponService);
        Promotion promotion = new Promotion();
        promotion.setName("Coupon");
        promotion.setType(PromotionType.COUPON);

        PromotionContext context = new PromotionContext(
                CustomerType.NORMAL,
                List.of(new OrderItemRequest("A100", BigDecimal.valueOf(100), 1)),
                "BAD");
        context.setCurrentPromotion(promotion);

        assertThrows(CouponNotFoundException.class, () -> strategy.apply(context));
    }
}
