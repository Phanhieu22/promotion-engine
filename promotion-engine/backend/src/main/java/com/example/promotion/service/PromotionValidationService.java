package com.example.promotion.service;

import com.example.promotion.domain.enums.PromotionType;
import com.example.promotion.exception.InvalidPromotionConfigException;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class PromotionValidationService {
    private static final String BUY_QTY = "buyQty";
    private static final String GET_QTY = "getQty";

    public void validate(PromotionType type, JsonNode config) {
        List<String> errors = new ArrayList<>();
        if (config == null || config.isNull()) {
            errors.add("config must be a JSON object");
        }
        if (type == PromotionType.PERCENTAGE || type == PromotionType.VIP) {
            validateRate(config, errors, type);
        } else if (type == PromotionType.BUY_X_GET_Y) {
            validateBuyGet(config, errors);
        } else if (type == PromotionType.COUPON) {
            // No required fields for coupon config yet.
        }
        if (!errors.isEmpty()) {
            throw new InvalidPromotionConfigException(errors);
        }
    }

    private void validateRate(JsonNode config, List<String> errors, PromotionType type) {
        if (config == null || !config.has("rate")) {
            errors.add(type + ": rate is required");
            return;
        }
        JsonNode rateNode = config.get("rate");
        if (!rateNode.isNumber()) {
            errors.add(type + ": rate must be a number between 0 and 1");
            return;
        }
        double rate = rateNode.asDouble();
        if (rate <= 0 || rate > 1) {
            errors.add(type + ": rate must be between 0 and 1");
        }
    }

    private void validateBuyGet(JsonNode config, List<String> errors) {
        if (config == null || !config.has(BUY_QTY)) {
            errors.add("BUY_X_GET_Y: buyQty is required");
        } else if (!config.get(BUY_QTY).canConvertToInt() || config.get(BUY_QTY).asInt() <= 0) {
            errors.add("BUY_X_GET_Y: buyQty must be a positive integer");
        }
        if (config == null || !config.has(GET_QTY)) {
            errors.add("BUY_X_GET_Y: getQty is required");
        } else if (!config.get(GET_QTY).canConvertToInt() || config.get(GET_QTY).asInt() <= 0) {
            errors.add("BUY_X_GET_Y: getQty must be a positive integer");
        }
    }
}
