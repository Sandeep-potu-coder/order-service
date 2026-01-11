package com.example.demo.order.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.order.dto.CreateOrderRequest;
import com.example.demo.order.dto.OrderResponse;
import com.example.demo.order.entity.Order;
import com.example.demo.order.service.OrderService;

@RestController
@RequestMapping("/orders")
public class OrderController {
	private final OrderService service;

	public OrderController(OrderService service) {
		this.service = service;
	}

//	@PostMapping
//	@PreAuthorize("hasAnyRole('USER','ADMIN')")
	@PostMapping("/")
	@PreAuthorize("hasRole('USER')")
	public ResponseEntity<OrderResponse> create(@RequestBody CreateOrderRequest req, Authentication auth,
			@RequestHeader("Authorization") String authorization) {
		String token = authorization.startsWith("Bearer ") ? authorization.substring(7) : authorization;
		Order o = service.create(req.productId(), req.quantity(), auth.getName(), token);
		return ResponseEntity.status(HttpStatus.CREATED).body(new OrderResponse(o.getId(), o.getProductId(), o.getQuantity(), o.getStatus(), o.getCustomerEmail(),o.getErrorMessage()));
	}

	@GetMapping("/{id}")
	@PreAuthorize("hasAnyRole('USER','ADMIN')")
	public OrderResponse get(@PathVariable Long id) {
		Order o = service.get(id);
		return new OrderResponse(o.getId(), o.getProductId(), o.getQuantity(), o.getStatus(), o.getCustomerEmail(),o.getErrorMessage());
	}
}
