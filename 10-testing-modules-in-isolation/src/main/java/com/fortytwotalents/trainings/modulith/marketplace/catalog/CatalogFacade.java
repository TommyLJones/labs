package com.fortytwotalents.trainings.modulith.marketplace.catalog;

import com.fortytwotalents.trainings.modulith.marketplace.catalog.domain.ProductService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CatalogFacade {

	private final ProductService productService;

	public CatalogFacade(ProductService productService) {
		this.productService = productService;
	}

	public Optional<Product> getByCode(String code) {
		return productService.getByCode(code);
	}

}
