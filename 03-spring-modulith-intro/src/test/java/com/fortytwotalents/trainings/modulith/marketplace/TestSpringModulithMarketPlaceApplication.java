package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestSpringModulithMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(SpringModulithMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
