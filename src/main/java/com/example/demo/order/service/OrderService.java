package com.example.demo.order.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.order.client.ProductClient;
import com.example.demo.order.client.ProductFgnClient;
import com.example.demo.order.entity.Order;
import com.example.demo.order.repository.OrderRepository;

@Service
public class OrderService {
	private final OrderRepository repo;
	private final ProductClient productClient;
    private final OrderAuditService auditService;
    
    @Autowired
    private ProductFgnClient productFgnClient;
    
    @Autowired
    private KafkaTemplate<String, String> kafka;

   
	public OrderService(OrderRepository repo, ProductClient productClient, OrderAuditService auditService) {
		this.repo = repo;
		this.productClient = productClient;
		this.auditService = auditService;
	}

	@Transactional
	public Order create(Long productId, int qty, String customerEmail, String bearerToken) {
		Order order = new Order();
		order.setProductId(productId);
		order.setQuantity(qty);
		order.setCustomerEmail(customerEmail);

		boolean ok = productClient.hasStock(productId, qty, bearerToken);
		//boolean ok =productFgnClient.hasStock(productId, qty, bearerToken);
		if (!ok) {
			order.setStatus("REJECTED");
			order.setErrorMessage("Order rejected due to Product service unavailable");
			order=repo.save(order);
			auditService.log(order.getId(), "REJECTED", "Order rejected with quantity " + order.getQuantity());
			
			return order;
		}
		// Reserve/reduce stock
		productClient.reduceStock(productId, qty, bearerToken);
		order.setStatus("CREATED");
		order=repo.save(order);
		
		//kafka.send("stock-updates", "Order Created: " + order.getId());
		
		auditService.log(order.getId(), "CREATED", "Order created with quantity " + order.getQuantity());
        
		return order;
	}

	public Order get(Long id) {
		return repo.findById(id).orElseThrow();
	}
}
