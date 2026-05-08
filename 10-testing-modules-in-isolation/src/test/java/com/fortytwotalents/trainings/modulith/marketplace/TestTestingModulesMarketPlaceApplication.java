package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestTestingModulesMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(TestingModulesMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
