package com.example.promotion.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record OrderItemRequest(
        @NotBlank String sku,
        @Positive BigDecimal price,
        @Positive @Min(1) int quantity) {
}
