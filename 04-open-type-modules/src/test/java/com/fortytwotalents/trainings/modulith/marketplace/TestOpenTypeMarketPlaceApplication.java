package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestOpenTypeMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(OpenTypeMarketPlaceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
