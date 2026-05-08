package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ModulithicMarketPlaceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ModulithicMarketPlaceApplication.class, args);
	}

}
