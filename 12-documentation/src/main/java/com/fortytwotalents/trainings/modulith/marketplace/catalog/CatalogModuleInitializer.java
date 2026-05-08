package com.fortytwotalents.trainings.modulith.marketplace.catalog;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.ApplicationModuleInitializer;
import org.springframework.stereotype.Component;

@Component
class CatalogModuleInitializer implements ApplicationModuleInitializer {

	private static final Logger log = LoggerFactory.getLogger(CatalogModuleInitializer.class);

	private final CatalogFacade catalogFacade;

	CatalogModuleInitializer(CatalogFacade catalogFacade) {
		this.catalogFacade = catalogFacade;
	}

	@Override
	public void initialize() {
		log.info("Initializing catalog module. Making sure sample data is available.");
		// catalogFacade.ensureSampleProducts();
	}

}
