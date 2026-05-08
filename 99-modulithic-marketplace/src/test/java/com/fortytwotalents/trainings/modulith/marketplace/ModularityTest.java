package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.core.DependencyType;
import org.springframework.modulith.docs.Documenter;

import java.util.stream.Collectors;

class ModularityTest {

	static final ApplicationModules modules = ApplicationModules.of(ModulithicMarketPlaceApplication.class);

	@Test
	void verifiesModularStructureAndWritesDocs() {
		// 1) Fail fast if boundaries are violated
		modules.verify();
		// 2) Produce C4-style docs (AsciiDoc + PlantUML) for the verified state
		new Documenter(modules).writeDocumentation();
	}

	@Test
	void printUniqueTargetModules() {
		System.out.println("\n=== Modulith Dependencies (by Module) ===\n");

		modules.stream().forEach(m -> {
			var moduleName = m.getIdentifier().toString();

			var targets = m.getDirectDependencies(modules, DependencyType.DEFAULT)
				.stream()
				.map(d -> d.getTargetModule().getIdentifier().toString()) // module name
				.distinct()
				.sorted()
				.collect(Collectors.joining(", "));

			System.out.printf("%-12s → %s%n", moduleName, targets.isBlank() ? "<none>" : targets);
		});
	}

}
