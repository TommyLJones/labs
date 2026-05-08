package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;

public class TestEventDrivenCommunicationMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.from(EventDrivenCommunicationMarketPlaceApplication::main)
			.with(TestcontainersConfiguration.class)
			.run(args);
	}

}
