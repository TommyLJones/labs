package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestModuleBoundaryViolationsMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ModuleBoundaryViolationsMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
