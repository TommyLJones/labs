package com.fortytwotalents.trainings.modulith.marketplace.orders.domain;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade;
import com.fortytwotalents.trainings.modulith.marketplace.catalog.Product;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.ApplicationModuleTest.BootstrapMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

@ApplicationModuleTest(mode = BootstrapMode.DIRECT_DEPENDENCIES, classes = TestcontainersConfiguration.class)
class OrderServiceDirectDepsWithRepoOverrideTests {

	// Override catalog’s facade to avoid slow IO while keeping its API real
	@MockitoBean
	CatalogFacade catalogFacade;

	@Autowired
	OrderService orderService;

	@BeforeEach
	void stubCatalogFacade() {
		given(catalogFacade.getByCode("1002"))
			.willReturn(Optional.of(new Product("1002", "Kindle Paperwhite", null, null, new BigDecimal("139.99"))));
	}

	@Test
	void placesOrder_withCatalogStubbedRepo() {

		CreateOrderResponse response = orderService.placeOrder(new CreateOrderRequest(
				new Customer("Tim Berners-Lee", "tim@w3.org", "9811122288"), "CERN, Geneva, Switzerland",
				new OrderItem("1002", "Kindle Paperwhite", new BigDecimal("139.99"), 2)));

		assertThat(response.orderNumber()).isNotBlank();
	}

}
