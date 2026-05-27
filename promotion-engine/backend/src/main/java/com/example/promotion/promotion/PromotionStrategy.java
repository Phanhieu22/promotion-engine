package com.example.promotion.promotion;

import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.response.AppliedDiscountDto;
import java.util.Optional;

public interface PromotionStrategy {
    Optional<AppliedDiscountDto> apply(PromotionContext context);

    PromotionType getSupportedType();
}
