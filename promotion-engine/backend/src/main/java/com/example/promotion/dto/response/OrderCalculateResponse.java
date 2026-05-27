package com.example.promotion.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record OrderCalculateResponse(
        BigDecimal subtotal,
        List<AppliedDiscountDto> appliedDiscounts,
        BigDecimal totalDiscount,
        BigDecimal finalPrice) {
}
