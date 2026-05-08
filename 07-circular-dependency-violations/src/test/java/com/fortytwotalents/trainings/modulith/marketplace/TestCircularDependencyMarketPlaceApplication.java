package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestCircularDependencyMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(CircularDependencyMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
