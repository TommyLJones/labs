package com.fortytwotalents.trainings.modulith.marketplace.web;

import com.fortytwotalents.trainings.modulith.marketplace.exceptions.ProductNotFoundException;
import com.fortytwotalents.trainings.modulith.marketplace.models.PagedResult;
import com.fortytwotalents.trainings.modulith.marketplace.models.Product;
import com.fortytwotalents.trainings.modulith.marketplace.services.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
class ProductRestController {

	private static final Logger log = LoggerFactory.getLogger(ProductRestController.class);

	private final ProductService productService;

	ProductRestController(ProductService productService) {
		this.productService = productService;
	}

	@GetMapping
	PagedResult<Product> getProducts(@RequestParam(name = "page", defaultValue = "1") int page) {
		log.info("Fetching products for page: {}", page);
		return productService.getProducts(page);
	}

	@GetMapping("/{code}")
	Product getProductByCode(@PathVariable String code) {
		log.info("Fetching product by code: {}", code);
		return productService.getByCode(code).orElseThrow(() -> ProductNotFoundException.forCode(code));
	}

}
