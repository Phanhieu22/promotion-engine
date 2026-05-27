package com.example.promotion.dto.request;

import jakarta.validation.constraints.NotNull;

public record PromotionStatusRequest(
        @NotNull Boolean isActive) {
}
