package com.example.promotion.promotion;

import com.example.promotion.domain.Promotion;
import com.example.promotion.domain.enums.CustomerType;
import com.example.promotion.dto.request.OrderItemRequest;
import com.example.promotion.dto.response.AppliedDiscountDto;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class PromotionContext {
    private static final int MONEY_SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final CustomerType customerType;
    private final List<OrderItemRequest> items;
    private final String couponCode;
    private final List<AppliedDiscountDto> appliedDiscounts = new ArrayList<>();
    private BigDecimal currentTotal;
    private Promotion currentPromotion;

    public PromotionContext(CustomerType customerType, List<OrderItemRequest> items, String couponCode) {
        this.customerType = customerType;
        this.items = items;
        this.couponCode = couponCode;
        this.currentTotal = calculateSubtotal();
    }

    public CustomerType getCustomerType() {
        return customerType;
    }

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public BigDecimal getCurrentTotal() {
        return currentTotal;
    }

    public BigDecimal getSubtotal() {
        return calculateSubtotal();
    }

    public List<AppliedDiscountDto> getAppliedDiscounts() {
        return appliedDiscounts;
    }

    public Promotion getCurrentPromotion() {
        return currentPromotion;
    }

    void setCurrentPromotion(Promotion currentPromotion) {
        this.currentPromotion = currentPromotion;
    }

    public void applyDiscount(AppliedDiscountDto dto) {
        BigDecimal amount = dto.amount() == null ? BigDecimal.ZERO : dto.amount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        appliedDiscounts.add(dto);
        currentTotal = currentTotal.subtract(amount).max(BigDecimal.ZERO).setScale(MONEY_SCALE, ROUNDING);
    }

    private BigDecimal calculateSubtotal() {
        BigDecimal subtotal = BigDecimal.ZERO;
        for (OrderItemRequest item : items) {
            BigDecimal lineTotal = item.price().multiply(BigDecimal.valueOf(item.quantity()));
            subtotal = subtotal.add(lineTotal);
        }
        return subtotal.setScale(MONEY_SCALE, ROUNDING);
    }
}
