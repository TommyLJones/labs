package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

interface InventoryRepository extends JpaRepository<InventoryEntity, Long> {

	Optional<InventoryEntity> findByProductCode(String productCode);

}
