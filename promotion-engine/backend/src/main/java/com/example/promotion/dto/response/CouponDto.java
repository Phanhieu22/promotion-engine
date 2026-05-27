package com.example.promotion.dto.response;

import java.math.BigDecimal;

public record CouponDto(
        String code,
        BigDecimal discountAmount,
        boolean isActive) {
}
