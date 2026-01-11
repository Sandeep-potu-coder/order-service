package com.example.demo.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.order.entity.OrderAudit;

public interface OrderAuditRepository extends JpaRepository<OrderAudit, Long> {}
