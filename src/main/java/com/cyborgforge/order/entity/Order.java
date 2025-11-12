package com.cyborgforge.order.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.cyborgforge.order.model.Address;
import com.cyborgforge.order.model.OrderStatus;

@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
public class Order {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY) 
	private Long id;

	@Column(name = "user_id", nullable = false)
	private String userId;

	// One Order has Many OrderItems
	@OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	private List<OrderItem> items = new ArrayList<>();

	@Embedded
	private Address shippingAddress;

	@Column(name = "total_amount", nullable = false)
	private BigDecimal totalAmount;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private OrderStatus status;

	@Column(name = "order_date", nullable = false, updatable = false)
	private LocalDateTime orderDate;

	@Column(name = "last_updated", nullable = false)
	private LocalDateTime lastUpdated;

	// Constructor used by OrderService
	public Order(String userId, Address shippingAddress) {
		this.userId = userId;
		this.shippingAddress = shippingAddress;
		this.orderDate = LocalDateTime.now();
		this.lastUpdated = LocalDateTime.now();
		this.status = OrderStatus.PENDING_PAYMENT; 
		this.items = new ArrayList<>();
		this.totalAmount = BigDecimal.ZERO;
	}

	public void addItem(OrderItem item) {
		this.items.add(item);
		item.setOrder(this);
	}

	@PrePersist
	protected void onPrePersist() {
		this.orderDate = LocalDateTime.now();
		this.lastUpdated = LocalDateTime.now();
		if (this.status == null) {
			this.status = OrderStatus.PENDING_PAYMENT;
		}
	}

	@PreUpdate
	protected void onPreUpdate() {
		this.lastUpdated = LocalDateTime.now();
	}
}