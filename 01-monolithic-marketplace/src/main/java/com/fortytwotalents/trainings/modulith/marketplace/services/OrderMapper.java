package com.fortytwotalents.trainings.modulith.marketplace.services;

import com.fortytwotalents.trainings.modulith.marketplace.entities.OrderEntity;
import com.fortytwotalents.trainings.modulith.marketplace.models.CreateOrderRequest;
import com.fortytwotalents.trainings.modulith.marketplace.models.OrderDto;
import com.fortytwotalents.trainings.modulith.marketplace.models.OrderStatus;

import java.util.UUID;

class OrderMapper {

	static OrderEntity convertToEntity(CreateOrderRequest request) {
		OrderEntity entity = new OrderEntity();
		entity.setOrderNumber(UUID.randomUUID().toString());
		entity.setStatus(OrderStatus.NEW);
		entity.setCustomer(request.customer());
		entity.setDeliveryAddress(request.deliveryAddress());
		entity.setOrderItem(request.item());
		return entity;
	}

	static OrderDto convertToDto(OrderEntity order) {
		return new OrderDto(order.getOrderNumber(), order.getOrderItem(), order.getCustomer(),
				order.getDeliveryAddress(), order.getStatus(), order.getCreatedAt());
	}

	private OrderMapper() {
	}

}
