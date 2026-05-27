package com.example.promotion.service;

import com.example.promotion.domain.Coupon;
import com.example.promotion.exception.CouponNotFoundException;
import com.example.promotion.repository.CouponRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CouponService {
    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    public Coupon getValidCoupon(String code) {
        Coupon coupon = couponRepository.findByCodeIgnoreCase(code)
                .orElseThrow(() -> new CouponNotFoundException("Coupon '" + code + "' not found or expired"));
        if (!coupon.isActive()) {
            throw new CouponNotFoundException("Coupon '" + code + "' not found or expired");
        }
        if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new CouponNotFoundException("Coupon '" + code + "' not found or expired");
        }
        return coupon;
    }

    public List<Coupon> getActiveCoupons() {
        LocalDateTime now = LocalDateTime.now();
        return couponRepository.findAll().stream()
                .filter(Coupon::isActive)
                .filter(coupon -> coupon.getExpiresAt() == null || coupon.getExpiresAt().isAfter(now))
                .toList();
    }
}
