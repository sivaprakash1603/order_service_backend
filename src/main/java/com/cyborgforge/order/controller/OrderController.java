package com.cyborgforge.order.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import com.cyborgforge.order.exception.ResourceNotFoundException;
import com.cyborgforge.order.model.CreateOrderRequestDTO;
import com.cyborgforge.order.model.OrderDTO;
import com.cyborgforge.order.model.UpdateOrderStatusRequestDTO;
import com.cyborgforge.order.model.UpdateOrderStatusResponseDTO;
import com.cyborgforge.order.service.OrderService;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    private String getUserIdFromJwt(Jwt jwt) {
        return jwt.getSubject(); // 'sub' claim typically holds user ID
    }

    @PostMapping("/create-order")
    public ResponseEntity<OrderDTO> createOrder(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody CreateOrderRequestDTO createOrderRequestDTO) {
        String userId = getUserIdFromJwt(jwt);
        OrderDTO createdOrder = orderService.createOrder(userId, createOrderRequestDTO);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    @GetMapping("/getMyOrder")
    public ResponseEntity<List<OrderDTO>> getMyOrders(@AuthenticationPrincipal Jwt jwt) {
        log.info("Attempting to getMyOrders: {}");
        String userId = getUserIdFromJwt(jwt);
        List<OrderDTO> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    @GetMapping("getOrderById/{orderId}")
    public ResponseEntity<OrderDTO> getMyOrderById(@AuthenticationPrincipal Jwt jwt, @PathVariable String orderId) {
        String userId = getUserIdFromJwt(jwt);
        return orderService.getOrderByIdAndUserId(orderId, userId)
                .map(ResponseEntity::ok)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Order not found with ID: " + orderId + " for this user."));
    }

    @PutMapping("/updateOrderStatus/{orderId}")
    public ResponseEntity<UpdateOrderStatusResponseDTO> updateOrderStatus(@AuthenticationPrincipal Jwt jwt,
            @PathVariable String orderId,
            @Valid @RequestBody UpdateOrderStatusRequestDTO request) {
        String userId = getUserIdFromJwt(jwt);
        OrderDTO updatedOrder = orderService.updateOrderStatus(orderId, userId, request.getStatus());
        UpdateOrderStatusResponseDTO response = new UpdateOrderStatusResponseDTO();
        response.setOrderId(updatedOrder.getId());
        response.setStatus(updatedOrder.getStatus().toString());
        response.setTotalAmount(updatedOrder.getTotalAmount());
        return ResponseEntity.ok(response);
    }

    // Internal endpoint for service-to-service communication (no authentication
    // required)
    @PutMapping("/internal/updateOrderStatus/{orderId}")
    public ResponseEntity<UpdateOrderStatusResponseDTO> updateOrderStatusInternal(
            @PathVariable String orderId,
            @Valid @RequestBody UpdateOrderStatusRequestDTO request) {
        log.info("Internal call to update order status for orderId: {} to status: {}", orderId, request.getStatus());
        OrderDTO updatedOrder = orderService.updateOrderStatusInternal(orderId, request.getStatus());
        UpdateOrderStatusResponseDTO response = new UpdateOrderStatusResponseDTO();
        response.setOrderId(updatedOrder.getId());
        response.setStatus(updatedOrder.getStatus().toString());
        response.setTotalAmount(updatedOrder.getTotalAmount());
        log.info("Order status updated successfully for orderId: {} to status: {}", orderId, updatedOrder.getStatus());
        return ResponseEntity.ok(response);
    }

}