package com.example.promotion.config;

import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.promotion.PromotionStrategy;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PromotionConfig {
    @Bean
    public Map<PromotionType, PromotionStrategy> promotionStrategyMap(List<PromotionStrategy> strategies) {
        Map<PromotionType, PromotionStrategy> map = new EnumMap<>(PromotionType.class);
        for (PromotionStrategy strategy : strategies) {
            map.put(strategy.getSupportedType(), strategy);
        }
        return map;
    }
}
