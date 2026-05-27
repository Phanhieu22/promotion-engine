package com.example.promotion.dto.response;

import java.math.BigDecimal;

public record PromotionTestResponse(
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal finalPrice) {
}
