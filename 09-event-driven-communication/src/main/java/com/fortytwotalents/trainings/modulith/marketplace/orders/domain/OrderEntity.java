package com.fortytwotalents.trainings.modulith.marketplace.orders.domain;

import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderItem;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderStatus;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "orders", schema = "orders")
@SequenceGenerator(name = "order_id_generator", sequenceName = "order_id_seq", schema = "orders")
class OrderEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "order_id_generator")
	private Long id;

	@Column(nullable = false, unique = true)
	private String orderNumber;

	@Embedded
	@AttributeOverrides({@AttributeOverride(name = "name", column = @Column(name = "customer_name")),
			@AttributeOverride(name = "email", column = @Column(name = "customer_email")),
			@AttributeOverride(name = "phone", column = @Column(name = "customer_phone"))})
	private Customer customer;

	@Column(nullable = false)
	private String deliveryAddress;

	@Embedded
	@AttributeOverrides({@AttributeOverride(name = "code", column = @Column(name = "product_code")),
			@AttributeOverride(name = "name", column = @Column(name = "product_name")),
			@AttributeOverride(name = "price", column = @Column(name = "product_price")),
			@AttributeOverride(name = "quantity", column = @Column(name = "quantity"))})
	private OrderItem orderItem;

	@Enumerated(EnumType.STRING)
	private OrderStatus status;

	@Column(name = "created_at", nullable = false, updatable = false)
	private LocalDateTime createdAt = LocalDateTime.now();

	@Column(name = "updated_at")
	private LocalDateTime updatedAt;

	public OrderEntity() {
	}

	public OrderEntity(Long id, String orderNumber, Customer customer, String deliveryAddress, OrderItem orderItem,
			OrderStatus status, LocalDateTime createdAt, LocalDateTime updatedAt) {
		this.id = id;
		this.orderNumber = orderNumber;
		this.customer = customer;
		this.deliveryAddress = deliveryAddress;
		this.orderItem = orderItem;
		this.status = status;
		this.createdAt = createdAt;
		this.updatedAt = updatedAt;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getOrderNumber() {
		return orderNumber;
	}

	public void setOrderNumber(String orderNumber) {
		this.orderNumber = orderNumber;
	}

	public Customer getCustomer() {
		return customer;
	}

	public void setCustomer(Customer customer) {
		this.customer = customer;
	}

	public String getDeliveryAddress() {
		return deliveryAddress;
	}

	public void setDeliveryAddress(String deliveryAddress) {
		this.deliveryAddress = deliveryAddress;
	}

	public OrderItem getOrderItem() {
		return orderItem;
	}

	public void setOrderItem(OrderItem orderItem) {
		this.orderItem = orderItem;
	}

	public OrderStatus getStatus() {
		return status;
	}

	public void setStatus(OrderStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

}
