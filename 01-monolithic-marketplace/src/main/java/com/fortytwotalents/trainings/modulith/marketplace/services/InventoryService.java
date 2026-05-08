package com.fortytwotalents.trainings.modulith.marketplace.services;

import com.fortytwotalents.trainings.modulith.marketplace.entities.InventoryEntity;
import com.fortytwotalents.trainings.modulith.marketplace.repositories.InventoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class InventoryService {

	private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

	private final AtomicInteger counter = new AtomicInteger();

	private final InventoryRepository inventoryRepository;

	InventoryService(InventoryRepository inventoryRepository) {
		this.inventoryRepository = inventoryRepository;
	}

	@Transactional
	public void decreaseStockLevel(String productCode, int quantity) {
		log.info("Decrease stock level for product code {} and quantity {}", productCode, quantity);
		var inventory = inventoryRepository.findByProductCode(productCode).orElse(null);
		if (inventory != null) {
			long newQuantity = inventory.getQuantity() - quantity;
			inventory.setQuantity(newQuantity);
			inventoryRepository.save(inventory);
			log.info("Updated stock level for product code {} to : {}", productCode, newQuantity);
		}
		else {
			log.warn("Invalid product code {}", productCode);
		}
	}

	@Transactional(readOnly = true)
	public Long getStockLevel(String productCode) {
		Long stock = inventoryRepository.findByProductCode(productCode).map(InventoryEntity::getQuantity).orElse(0L);
		log.info("Stock level for product code {} is : {}", productCode, stock);
		return stock;
	}

	public int reconcileIfNeeded() {
		return counter.addAndGet(42);
	}

	public int lastReconciledCount() {
		return counter.get();
	}

}
