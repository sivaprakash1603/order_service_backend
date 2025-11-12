package com.cyborgforge.order.service;

import java.util.List;
import java.util.Optional;

import com.cyborgforge.order.model.CreateOrderRequestDTO;
import com.cyborgforge.order.model.OrderDTO;

public interface OrderService {
    OrderDTO createOrder(String userId, CreateOrderRequestDTO createOrderRequestDTO);

    Optional<OrderDTO> getOrderByIdAndUserId(String orderId, String userId);

    List<OrderDTO> getOrdersByUserId(String userId);

    OrderDTO updateOrderStatus(String orderId, String userId, String newStatus);

    // Internal method for service-to-service communication (no user validation)
    OrderDTO updateOrderStatusInternal(String orderId, String newStatus);

}