package com.example.promotion.controller;

import com.example.promotion.dto.request.OrderCalculateRequest;
import com.example.promotion.dto.response.OrderCalculateResponse;
import com.example.promotion.service.OrderCalculationService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderCalculationService orderCalculationService;

    public OrderController(OrderCalculationService orderCalculationService) {
        this.orderCalculationService = orderCalculationService;
    }

    @PostMapping("/calculate")
    public OrderCalculateResponse calculate(@Valid @RequestBody OrderCalculateRequest request) {
        return orderCalculationService.calculate(request);
    }
}
