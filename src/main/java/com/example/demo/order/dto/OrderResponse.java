package com.example.demo.order.dto;

public record OrderResponse(Long id, Long productId, Integer quantity, String status, String customerEmail,String errorMessage) {
}
