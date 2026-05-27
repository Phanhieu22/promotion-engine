package com.example.promotion.dto.request;

import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.domain.enums.PromotionType;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record PromotionTestRequest(
        @NotNull PromotionType type,
        @NotNull JsonNode config,
        @NotNull CustomerType customerType,
        @Valid List<OrderItemRequest> items) {
}
