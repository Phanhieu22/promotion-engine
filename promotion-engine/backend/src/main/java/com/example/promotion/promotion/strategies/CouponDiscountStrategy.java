package com.example.promotion.promotion.strategies;

import com.example.promotion.domain.Coupon;
import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.response.AppliedDiscountDto;
import com.example.promotion.promotion.PromotionContext;
import com.example.promotion.promotion.PromotionStrategy;
import com.example.promotion.service.CouponService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class CouponDiscountStrategy implements PromotionStrategy {
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final CouponService couponService;

    public CouponDiscountStrategy(CouponService couponService) {
        this.couponService = couponService;
    }

    @Override
    public Optional<AppliedDiscountDto> apply(PromotionContext context) {
        String code = context.getCouponCode();
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        Promotion promotion = context.getCurrentPromotion();
        if (promotion == null) {
            return Optional.empty();
        }
        Coupon coupon = couponService.getValidCoupon(code);
        BigDecimal discount = coupon.getDiscountAmount().setScale(MONEY_SCALE, ROUNDING);
        if (discount.compareTo(context.getCurrentTotal()) > 0) {
            discount = context.getCurrentTotal();
        }
        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        return Optional.of(new AppliedDiscountDto(
                promotion.getName(),
                "Coupon " + coupon.getCode(),
                discount));
    }

    @Override
    public PromotionType getSupportedType() {
        return PromotionType.COUPON;
    }
}
