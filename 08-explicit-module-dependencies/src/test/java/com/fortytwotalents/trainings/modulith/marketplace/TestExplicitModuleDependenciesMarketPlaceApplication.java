package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestExplicitModuleDependenciesMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ExplicitModuleDependenciesMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
