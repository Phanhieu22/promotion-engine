package com.example.promotion.dto.request;

import com.example.promotion.domain.enums.CustomerType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record OrderCalculateRequest(
        @NotNull CustomerType customerType,
        @NotEmpty @Valid List<OrderItemRequest> items,
        String couponCode) {
}
