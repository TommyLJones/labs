package com.fortytwotalents.trainings.modulith.marketplace.orders.web;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade;
import com.fortytwotalents.trainings.modulith.marketplace.catalog.Product;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.CreateOrderRequest;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.CreateOrderResponse;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.OrderService;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.AssertablePublishedEvents;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ApplicationModuleTest(webEnvironment = RANDOM_PORT, classes = TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class OrderRestControllerTests {

	@Autowired
	private MockMvcTester mockMvcTester;

	@Autowired
	private OrderService orderService;

	@MockitoBean
	private CatalogFacade catalogFacade;

	@BeforeEach
	void setUp() {
		Product product = new Product("1002", "Kindle Paperwhite", "", null, new BigDecimal("139.99"));
		given(catalogFacade.getByCode("1002")).willReturn(Optional.of(product));
	}

	@Test
	void shouldCreateOrderSuccessfully(AssertablePublishedEvents events) {
		MvcTestResult testResult = mockMvcTester.post()
			.uri("/api/orders")
			.contentType(MediaType.APPLICATION_JSON)
			.content("""
					{
					    "customer": {
					        "name": "Tim Berners-Lee",
					        "email": "tim@w3.org",
					        "phone": "9811122288"
					   },
					    "deliveryAddress": "CERN, Geneva, Switzerland",
					    "item":{
					            "code": "1002",
					            "name": "Kindle Paperwhite",
					            "price": 139.99,
					            "quantity": 2
					    }
					}
					""")
			.exchange();

		assertThat(testResult).hasStatus(HttpStatus.CREATED);

		assertThat(events).contains(OrderCreatedEvent.class)
			.matching(OrderCreatedEvent::productCode, "1002")
			.matching(OrderCreatedEvent::quantity, 2)
			.matching(e -> e.customer().name(), "Tim Berners-Lee")
			.matching(e -> e.customer().email(), "tim@w3.org")
			.matching(e -> e.customer().phone(), "9811122288");
	}

	@Test
	void shouldReturnNotFoundWhenOrderIdNotExist() {
		MvcTestResult testResult = mockMvcTester.get()
			.uri("/api/orders/{orderNumber}", "non-existing-order-number")
			.exchange();

		assertThat(testResult).hasStatus(HttpStatus.NOT_FOUND);
	}

	@Test
	void shouldGetOrderSuccessfully() {
		CreateOrderRequest request = buildCreateOrderRequest();
		CreateOrderResponse createOrderResponse = orderService.placeOrder(request);

		MvcTestResult testResult = mockMvcTester.get()
			.uri("/api/orders/{orderNumber}", createOrderResponse.orderNumber())
			.exchange();

		assertThat(testResult).hasStatus(HttpStatus.OK)
			.bodyJson()
			.extractingPath("$.orderNumber")
			.isEqualTo(createOrderResponse.orderNumber());
	}

	@Test
	void shouldGetOrdersSuccessfully() {
		CreateOrderRequest request = buildCreateOrderRequest();
		orderService.placeOrder(request);

		MvcTestResult testResult = mockMvcTester.get().uri("/api/orders").exchange();
		assertThat(testResult).hasStatus(HttpStatus.OK);
	}

	private static CreateOrderRequest buildCreateOrderRequest() {
		OrderItem item = new OrderItem("1002", "Kindle Paperwhite", new BigDecimal("139.99"), 1);
		return new CreateOrderRequest(new Customer("Tim Berners-Lee", "tim@w3.org", "9811122288"),
				"CERN, Geneva, Switzerland", item);
	}

}
