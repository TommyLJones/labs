package com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models;

import org.springframework.modulith.NamedInterface;

@NamedInterface("order-models")
public record OrderCreatedEvent(String orderNumber, String productCode, int quantity, Customer customer) {
}
