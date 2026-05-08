package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestPackageByFeatureMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(PackageByFeatureMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
