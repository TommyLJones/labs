package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class OrderEventsInventoryHandler {

	private static final Logger log = LoggerFactory.getLogger(OrderEventsInventoryHandler.class);

	private final InventoryService inventoryService;

	OrderEventsInventoryHandler(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@ApplicationModuleListener
	void handle(OrderCreatedEvent event) {
		log.info("[Inventory]: Received order created event: {}", event);
		inventoryService.decreaseStockLevel(event.productCode(), event.quantity());
	}

}
