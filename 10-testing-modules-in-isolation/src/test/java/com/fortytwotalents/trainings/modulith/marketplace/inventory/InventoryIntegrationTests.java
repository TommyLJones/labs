package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT, classes = TestcontainersConfiguration.class)
class InventoryIntegrationTests {

	@Autowired
	private ApplicationEventPublisher eventPublisher;

	@Autowired
	private InventoryService inventoryService;

	@Test
	void handleOrderCreatedEvent() {
		var customer = new Customer("Tim Berners-Lee", "tim@w3.org", "9811122288");
		var productCode = "1002";
		var event = new OrderCreatedEvent(UUID.randomUUID().toString(), productCode, 2, customer);

		eventPublisher.publishEvent(event);

		Awaitility.await().atMost(Duration.ofSeconds(13)).untilAsserted(() -> {
			assertThat(inventoryService.getStockLevel(productCode)).isEqualTo(298);
		});
	}

}
