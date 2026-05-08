package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ApplicationModuleTest(webEnvironment = RANDOM_PORT, classes = TestcontainersConfiguration.class)
class InventoryIntegrationTests {

	@Autowired
	private InventoryService inventoryService;

	@Test
	void handleOrderCreatedEvent(Scenario scenario) {
		var customer = new Customer("Tim Berners-Lee", "tim@w3.org", "9811122288");
		var productCode = "1002";
		var event = new OrderCreatedEvent(UUID.randomUUID().toString(), productCode, 2, customer);

		scenario.publish(event)
			.andWaitForStateChange(() -> inventoryService.getStockLevel(productCode) == 298)
			.andVerify(result -> assertThat(result).isTrue());
	}

}
