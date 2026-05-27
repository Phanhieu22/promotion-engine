package com.example.promotion.controller;

import com.example.promotion.dto.response.CouponDto;
import com.example.promotion.service.CouponService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {
    private final CouponService couponService;

    public CouponController(CouponService couponService) {
        this.couponService = couponService;
    }

    @GetMapping
    public List<CouponDto> getCoupons() {
        return couponService.getActiveCoupons().stream()
                .map(coupon -> new CouponDto(coupon.getCode(), coupon.getDiscountAmount(), coupon.isActive()))
                .toList();
    }
}
