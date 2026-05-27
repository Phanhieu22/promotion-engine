package com.example.promotion.dto.response;

import java.math.BigDecimal;

public record AppliedDiscountDto(
        String promotionName,
        String description,
        BigDecimal amount) {
}
