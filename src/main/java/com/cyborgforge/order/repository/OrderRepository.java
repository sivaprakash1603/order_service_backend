package com.cyborgforge.order.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.cyborgforge.order.entity.Order;
import com.cyborgforge.order.model.OrderStatus;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserIdOrderByOrderDateDesc(String userId);
    List<Order> findByStatus(OrderStatus status);
    
}