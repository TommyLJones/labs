package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestProductionReadyFeaturesMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ProductionReadyFeaturesMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
