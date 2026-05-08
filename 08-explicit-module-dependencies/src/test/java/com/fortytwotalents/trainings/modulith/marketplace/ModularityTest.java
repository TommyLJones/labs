package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

	static ApplicationModules modules = ApplicationModules.of(ExplicitModuleDependenciesMarketPlaceApplication.class);

	@Test
	@Disabled
	void verifiesModularStructure() {
		modules.verify();
	}

}
