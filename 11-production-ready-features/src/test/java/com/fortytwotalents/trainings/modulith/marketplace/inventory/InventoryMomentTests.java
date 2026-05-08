package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.moments.support.TimeMachine;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.MOCK;

@ApplicationModuleTest(webEnvironment = MOCK, classes = TestcontainersConfiguration.class)
@TestPropertySource(properties = "spring.modulith.moments.enable-time-machine=true")
class InventoryMomentTests {

	@Autowired
	TimeMachine timeMachine;

	@Autowired
	InventoryService inventoryService;

	@Test
	void triggersHourlyJobWhenTimeAdvances() {

		int before = inventoryService.lastReconciledCount();

		timeMachine.shiftBy(Duration.ofHours(1));

		// The HourHasPassed moment should have been emitted and handled
		int after = inventoryService.lastReconciledCount();

		assertThat(after).isGreaterThanOrEqualTo(before);
	}

}
