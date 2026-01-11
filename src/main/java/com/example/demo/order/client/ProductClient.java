package com.example.demo.order.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;

@Component
public class ProductClient {
	private final RestTemplate rt = new RestTemplate();
	private final String baseUrl;

	public ProductClient(@Value("${product.service.base-url}") String baseUrl) {
		this.baseUrl = baseUrl;
	}

	@CircuitBreaker(name = "productService", fallbackMethod = "fallbackGetStock")
	@Retry(name = "productService")
	public boolean hasStock(Long productId, int qty, String bearerToken) {
		String url = baseUrl + "/products/" + productId + "/stock?qty=" + qty;
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(bearerToken);
		HttpEntity<Void> entity = new HttpEntity<>(headers);
		ResponseEntity<Boolean> resp = rt.exchange(url, HttpMethod.GET, entity, Boolean.class);
		return resp.getBody() != null && resp.getBody();
	}

	public void reduceStock(Long productId, int qty, String bearerToken) {
		String url = baseUrl + "/products/" + productId + "/reduce?qty=" + qty;
		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(bearerToken);
		rt.exchange(url, HttpMethod.POST, new HttpEntity<>(headers), Void.class);
	}
	
	// Fallback method must have same signature + extra Throwable param
	public boolean fallbackGetStock(Long productId, int qty, String bearerToken, Throwable t) {
	    System.out.println("Fallback triggered for productId=" + productId + " due to: " + t.getMessage());
	    return false;
	}
}
