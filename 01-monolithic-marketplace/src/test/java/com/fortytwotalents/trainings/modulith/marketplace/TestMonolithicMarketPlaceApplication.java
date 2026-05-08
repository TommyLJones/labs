package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestMonolithicMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(MonolithicMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
