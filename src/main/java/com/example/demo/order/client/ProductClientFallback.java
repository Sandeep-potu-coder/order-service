package com.example.demo.order.client;

import org.springframework.stereotype.Component;

@Component
public class ProductClientFallback implements ProductFgnClient {

	@Override
	public boolean hasStock(Long productId, int qty, String bearerToken) {
		System.out.println("Fallback triggered for hasStock, productId=" + productId);
		return false; // default safe response }
	}

	@Override
	public void reduceStock(Long productId, int qty, String bearerToken) {
		System.out.println("Fallback triggered for reduceStock, productId=" + productId);
	}
}
