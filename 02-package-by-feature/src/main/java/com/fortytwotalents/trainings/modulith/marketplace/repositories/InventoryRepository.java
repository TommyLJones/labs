package com.fortytwotalents.trainings.modulith.marketplace.repositories;

import com.fortytwotalents.trainings.modulith.marketplace.entities.InventoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<InventoryEntity, Long> {

	Optional<InventoryEntity> findByProductCode(String productCode);

}
