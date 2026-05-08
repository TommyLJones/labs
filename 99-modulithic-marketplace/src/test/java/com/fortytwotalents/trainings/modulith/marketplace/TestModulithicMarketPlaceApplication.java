package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestModulithicMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ModulithicMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
