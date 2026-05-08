package com.fortytwotalents.trainings.modulith.marketplace.models;

public record OrderCreatedEvent(String orderNumber, String productCode, int quantity, Customer customer) {
}
