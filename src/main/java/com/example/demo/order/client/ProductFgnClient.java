package com.example.demo.order.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "PRODUCT-SERVICE", fallback = ProductClientFallback.class)
public interface ProductFgnClient {

	@GetMapping("/products/{id}/stock")
	boolean hasStock(@PathVariable("id") Long productId, @RequestParam("qty") int qty,
			@RequestHeader("Authorization") String bearerToken);

	@PostMapping("/products/{id}/reduce")
	void reduceStock(@PathVariable("id") Long productId, @RequestParam("qty") int qty,
			@RequestHeader("Authorization") String bearerToken);

}
