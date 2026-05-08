package com.fortytwotalents.trainings.modulith.marketplace.orders.domain;

import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderStatus;

public record OrderView(String orderNumber, OrderStatus status, Customer customer) {
}
