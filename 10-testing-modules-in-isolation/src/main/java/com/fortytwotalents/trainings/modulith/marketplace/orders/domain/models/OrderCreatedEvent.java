package com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models;

import org.jmolecules.event.annotation.Externalized;
import org.springframework.modulith.NamedInterface;

@NamedInterface("order-models")
@Externalized("MarketPlaceExchange::orders.new")
public record OrderCreatedEvent(String orderNumber, String productCode, int quantity, Customer customer) {
}
