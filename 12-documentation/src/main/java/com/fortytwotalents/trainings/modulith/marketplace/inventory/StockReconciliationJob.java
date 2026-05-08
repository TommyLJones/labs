package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.modulith.moments.HourHasPassed;
import org.springframework.stereotype.Component;

@Component
class StockReconciliationJob {

	private static final Logger log = LoggerFactory.getLogger(StockReconciliationJob.class);

	private final InventoryService inventoryService;

	StockReconciliationJob(InventoryService inventoryService) {
		this.inventoryService = inventoryService;
	}

	@EventListener
	void on(HourHasPassed moment) {
		// Perform periodic work without @Scheduled
		int reconciled = inventoryService.reconcileIfNeeded();
		log.info("[Inventory] Hourly reconciliation done: {} items", reconciled);
	}

}
