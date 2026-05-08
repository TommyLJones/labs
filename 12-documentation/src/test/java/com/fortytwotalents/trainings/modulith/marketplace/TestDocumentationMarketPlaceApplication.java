package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestDocumentationMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(DocumentationMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
