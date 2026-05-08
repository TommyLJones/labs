package com.fortytwotalents.trainings.modulith.marketplace.services;

import com.fortytwotalents.trainings.modulith.marketplace.entities.ProductEntity;
import com.fortytwotalents.trainings.modulith.marketplace.models.PagedResult;
import com.fortytwotalents.trainings.modulith.marketplace.models.Product;
import com.fortytwotalents.trainings.modulith.marketplace.repositories.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductService {

	private static final int PRODUCT_PAGE_SIZE = 10;

	private final ProductRepository repo;

	ProductService(ProductRepository repo) {
		this.repo = repo;
	}

	public PagedResult<Product> getProducts(int pageNo) {
		Sort sort = Sort.by("name").ascending();
		int page = pageNo <= 1 ? 0 : pageNo - 1;
		Pageable pageable = PageRequest.of(page, PRODUCT_PAGE_SIZE, sort);
		Page<Product> productsPage = repo.findAll(pageable).map(this::toProduct);
		return new PagedResult<>(productsPage);
	}

	public Optional<Product> getByCode(String code) {
		return repo.findByCode(code).map(this::toProduct);
	}

	private Product toProduct(ProductEntity entity) {
		return new Product(entity.getCode(), entity.getName(), entity.getDescription(), entity.getImageUrl(),
				entity.getPrice());
	}

}
