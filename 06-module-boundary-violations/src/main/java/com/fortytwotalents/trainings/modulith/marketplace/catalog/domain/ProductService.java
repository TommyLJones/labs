package com.fortytwotalents.trainings.modulith.marketplace.catalog.domain;

import com.fortytwotalents.trainings.modulith.marketplace.catalog.Product;
import com.fortytwotalents.trainings.modulith.marketplace.common.models.PagedResult;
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
