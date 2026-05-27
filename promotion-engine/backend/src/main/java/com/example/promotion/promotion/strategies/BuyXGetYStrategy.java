package com.example.promotion.promotion.strategies;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.dto.response.AppliedDiscountDto;
import com.example.promotion.promotion.PromotionContext;
import com.example.promotion.promotion.PromotionStrategy;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

@Component
public class BuyXGetYStrategy implements PromotionStrategy {
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final ObjectMapper objectMapper;

    public BuyXGetYStrategy(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Optional<AppliedDiscountDto> apply(PromotionContext context) {
        Promotion promotion = context.getCurrentPromotion();
        if (promotion == null) {
            return Optional.empty();
        }
        Config config = readConfig(promotion.getConfig());
        if (config == null || config.buyQty() <= 0 || config.getQty() <= 0) {
            return Optional.empty();
        }
        List<BigDecimal> prices = expandPrices(context.getItems(), config.applySku());
        int groupSize = config.buyQty() + config.getQty();
        int groups = prices.size() / groupSize;
        int freeCount = groups * config.getQty();
        if (freeCount <= 0) {
            return Optional.empty();
        }
        prices.sort(Comparator.naturalOrder());
        BigDecimal discount = BigDecimal.ZERO;
        for (int i = 0; i < freeCount && i < prices.size(); i++) {
            discount = discount.add(prices.get(i));
        }
        discount = discount.setScale(MONEY_SCALE, ROUNDING);
        if (discount.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        return Optional.of(new AppliedDiscountDto(
                promotion.getName(),
                promotion.getDescription(),
                discount));
    }

    @Override
    public PromotionType getSupportedType() {
        return PromotionType.BUY_X_GET_Y;
    }

    private List<BigDecimal> expandPrices(List<OrderItemRequest> items, String applySku) {
        List<BigDecimal> prices = new ArrayList<>();
        for (OrderItemRequest item : items) {
            if (applySku != null && !applySku.isBlank() && !applySku.equalsIgnoreCase(item.sku())) {
                continue;
            }
            for (int i = 0; i < item.quantity(); i++) {
                prices.add(item.price());
            }
        }
        return prices;
    }

    private Config readConfig(String configJson) {
        if (configJson == null || configJson.isBlank()) {
            return null;
        }
        try {
            JsonNode node = objectMapper.readTree(configJson);
            int buyQty = node.has("buyQty") ? node.get("buyQty").asInt() : 0;
            int getQty = node.has("getQty") ? node.get("getQty").asInt() : 0;
            String applySku = node.has("applySku") && !node.get("applySku").isNull()
                    ? node.get("applySku").asText()
                    : null;
            return new Config(buyQty, getQty, applySku);
        } catch (Exception ignored) {
            return null;
        }
    }

    private record Config(int buyQty, int getQty, String applySku) {
    }
}
