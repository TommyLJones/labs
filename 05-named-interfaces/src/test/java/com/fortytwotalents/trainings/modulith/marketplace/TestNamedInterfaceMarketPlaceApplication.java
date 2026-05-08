package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestNamedInterfaceMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(NamedInterfaceMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
