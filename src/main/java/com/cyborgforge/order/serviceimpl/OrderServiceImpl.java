package com.cyborgforge.order.serviceimpl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.cyborgforge.order.client.CartServiceClient;
import com.cyborgforge.order.client.ProductServiceClient;
import com.cyborgforge.order.entity.Order;
import com.cyborgforge.order.entity.OrderItem;
import com.cyborgforge.order.exception.ResourceNotFoundException;
import com.cyborgforge.order.model.Address;
import com.cyborgforge.order.model.AddressDTO;
import com.cyborgforge.order.model.CartDTO;
import com.cyborgforge.order.model.CartItemDTO;
import com.cyborgforge.order.model.CreateOrderRequestDTO;
import com.cyborgforge.order.model.OrderDTO;
import com.cyborgforge.order.model.OrderItemDTO;
import com.cyborgforge.order.model.OrderStatus;
import com.cyborgforge.order.model.ProductDTO;
import com.cyborgforge.order.repository.OrderRepository;
import com.cyborgforge.order.service.OrderService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ProductServiceClient productServiceClient;
    private final CartServiceClient cartServiceClient;

    @Override
    @Transactional
    public OrderDTO createOrder(String userId, CreateOrderRequestDTO createOrderRequestDTO) {
        log.info("Attempting to create order for user: {}", userId);

        CartDTO userCart;
        try {
            userCart = cartServiceClient.getMyCart();
            if (userCart == null || userCart.getItems() == null || userCart.getItems().isEmpty()) {
                throw new IllegalArgumentException(
                        "Cannot create order: Cart is empty or not found for user " + userId);
            }
        } catch (Exception e) {
            log.error("Error fetching cart for user {}: {}", userId, e.getMessage(), e);
            throw new RuntimeException("Failed to retrieve cart details. Please try again.", e);
        }

        Address shippingAddress = new Address();
        BeanUtils.copyProperties(createOrderRequestDTO.getShippingAddress(), shippingAddress);
        Order order = new Order(userId, shippingAddress);

        BigDecimal calculatedTotalAmount = BigDecimal.ZERO; // Initialize to ZERO

        for (CartItemDTO cartItem : userCart.getItems()) {
            ProductDTO product;
            try {
                product = productServiceClient.getProductById(cartItem.getProductId());
                if (product == null) {
                    throw new ResourceNotFoundException(
                            "Product with ID " + cartItem.getProductId() + " not found during order creation.");
                }
                // VVVV ---- ADD THIS CRUCIAL CHECK ---- VVVV
                if (product.getPrice() == null) {
                    log.error(
                            "Product with ID {} (Name: {}) has a null price. Order creation cannot proceed for this item.",
                            product.getId(), product.getName());
                    throw new IllegalStateException("Product " + product.getName() + " (ID: " + product.getId()
                            + ") has an invalid price (null). Order cannot be created.");
                }
                // ^^^^ ---- END OF CHECK ---- ^^^^
                if (cartItem.getQuantity() == null || cartItem.getQuantity() <= 0) {
                    log.error(
                            "Product with ID {} (Name: {}) has an invalid quantity: {}. Order creation cannot proceed for this item.",
                            product.getId(), product.getName(), cartItem.getQuantity());
                    throw new IllegalStateException("Product " + product.getName() + " (ID: " + product.getId()
                            + ") has an invalid quantity. Order cannot be created.");
                }

            } catch (ResourceNotFoundException | IllegalStateException e) { // Catch specific exceptions here
                log.error("Validation failed for product ID {}: {}", cartItem.getProductId(), e.getMessage());
                throw e; // Re-throw to stop order creation
            } catch (Exception e) { // Catch other Feign/network errors
                log.error("Error fetching product details for product ID {}: {}", cartItem.getProductId(),
                        e.getMessage(), e);
                throw new RuntimeException("Failed to retrieve details for product " + cartItem.getProductId()
                        + ". Order cannot be created.", e);
            }

            // Basic stock check
            if (product.getStockQuantity() == null || product.getStockQuantity() < cartItem.getQuantity()) {
                throw new IllegalArgumentException(
                        "Not enough stock for product: " + product.getName() + " (ID: " + product.getId() + ")");
            }

            OrderItem orderItem = new OrderItem(
                    product.getId(),
                    product.getName(),
                    cartItem.getQuantity(),
                    product.getPrice() // Now we know product.getPrice() is not null
            );
            order.addItem(orderItem);

            // Defensive check, though the OrderItem constructor should now always set
            // itemTotal if price/qty are valid
            if (orderItem.getItemTotal() == null) {
                log.error(
                        "OrderItem total is null after creation for product ID {}. This should not happen if price and quantity are valid.",
                        product.getId());
                throw new IllegalStateException(
                        "Internal error: Failed to calculate item total for product " + product.getName());
            }
            calculatedTotalAmount = calculatedTotalAmount.add(orderItem.getItemTotal());
        }

        order.setTotalAmount(calculatedTotalAmount);
        order.setLastUpdated(LocalDateTime.now());

        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully for user {} with ID: {}", userId, savedOrder.getId());

        try {
            cartServiceClient.clearMyCart();
            log.info("Cart cleared for user {}", userId);
        } catch (Exception e) {
            log.warn(
                    "Failed to clear cart for user {} after order creation (Order ID: {}): {}. Manual cleanup might be needed.",
                    userId, savedOrder.getId(), e.getMessage());
        }

        return convertToOrderDTO(savedOrder);
    }

    @Override
    @Transactional(readOnly = true) // Good practice for read operations
    public Optional<OrderDTO> getOrderByIdAndUserId(String orderId, String userId) {
        // Assuming orderId is Long now, controller might need adjustment or conversion
        Long id;
        try {
            id = Long.parseLong(orderId);
        } catch (NumberFormatException e) {
            log.warn("Invalid order ID format: {}", orderId);
            return Optional.empty();
        }
        return orderRepository.findById(id)
                .filter(order -> order.getUserId().equals(userId))
                .map(this::convertToOrderDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByUserId(String userId) {
        return orderRepository.findByUserIdOrderByOrderDateDesc(userId).stream()
                .map(this::convertToOrderDTO)
                .collect(Collectors.toList());
    }

    private OrderDTO convertToOrderDTO(Order order) {
        OrderDTO dto = new OrderDTO();
        dto.setId(order.getId() != null ? order.getId().toString() : null);
        dto.setUserId(order.getUserId());
        dto.setStatus(order.getStatus());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setOrderDate(order.getOrderDate());
        dto.setLastUpdated(order.getLastUpdated());

        if (order.getShippingAddress() != null) {
            AddressDTO addressDTO = new AddressDTO();
            BeanUtils.copyProperties(order.getShippingAddress(), addressDTO);
            dto.setShippingAddress(addressDTO);
        }

        if (order.getItems() != null) {
            dto.setItems(order.getItems().stream()
                    .map(this::convertOrderItemToDTO)
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    private OrderItemDTO convertOrderItemToDTO(OrderItem orderItem) {
        OrderItemDTO dto = new OrderItemDTO();
        // Assuming OrderItem.id is not needed in OrderItemDTO for now, or add it if
        // required.
        dto.setProductId(orderItem.getProductId());
        dto.setProductName(orderItem.getProductName());
        dto.setQuantity(orderItem.getQuantity());
        dto.setPricePerUnit(orderItem.getPricePerUnit());
        dto.setItemTotal(orderItem.getItemTotal());
        return dto;
    }

    @Override
    @Transactional
    public OrderDTO updateOrderStatus(String orderId, String userId, String newStatus) {
        return orderRepository.findById(Long.parseLong(orderId))
                .filter(order -> order.getUserId().equals(userId))
                .map(order -> {
                    order.setStatus(OrderStatus.valueOf(newStatus.toUpperCase()));
                    return convertToOrderDTO(orderRepository.save(order));
                })
                .orElseThrow(
                        () -> new ResourceNotFoundException("Order not found with ID: " + orderId + " for this user."));
    }

    @Override
    @Transactional
    public OrderDTO updateOrderStatusInternal(String orderId, String newStatus) {
        log.info("Internal call to update order status - orderId: {}, newStatus: {}", orderId, newStatus);
        return orderRepository.findById(Long.parseLong(orderId))
                .map(order -> {
                    OrderStatus oldStatus = order.getStatus();
                    order.setStatus(OrderStatus.valueOf(newStatus.toUpperCase()));
                    Order updatedOrder = orderRepository.save(order);
                    log.info("Order status updated successfully - orderId: {}, oldStatus: {}, newStatus: {}",
                            orderId, oldStatus, updatedOrder.getStatus());
                    return convertToOrderDTO(updatedOrder);
                })
                .orElseThrow(
                        () -> new ResourceNotFoundException(
                                "Order not found with ID: " + orderId + " for internal status update."));
    }
}