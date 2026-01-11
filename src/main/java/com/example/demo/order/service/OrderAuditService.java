package com.example.demo.order.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.example.demo.order.entity.OrderAudit;
import com.example.demo.order.repository.OrderAuditRepository;

@Service
public class OrderAuditService {
    private final OrderAuditRepository repo;

    public OrderAuditService(OrderAuditRepository repo) {
        this.repo = repo;
    }

    public void log(Long orderId, String action,  String details) {
        OrderAudit audit = new OrderAudit();
        audit.setOrderId(orderId);
        audit.setAction(action);
        //audit.setPerformedBy(performedBy);
        audit.setTimestamp(LocalDateTime.now());
        audit.setDetails(details);
        repo.save(audit);
    }
}
