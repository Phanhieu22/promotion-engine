package com.example.promotion.dto.response;

public record AuthResponse(
        String token,
        String role,
        String username) {
}
