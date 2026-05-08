package com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models;

public record OrderCreatedEvent(String orderNumber, String productCode, int quantity, Customer customer) {
}
