package com.fortytwotalents.trainings.modulith.marketplace.repositories;

import com.fortytwotalents.trainings.modulith.marketplace.entities.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<ProductEntity, Long> {

	Optional<ProductEntity> findByCode(String code);

}
