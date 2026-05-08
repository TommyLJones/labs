package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

	static ApplicationModules modules = ApplicationModules.of(EventDrivenCommunicationMarketPlaceApplication.class);

	@Test
	void verifiesModularStructure() {
		modules.verify();
	}

}
