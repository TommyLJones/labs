package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.IncompleteEventPublications;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Component
class OrderEventsPublicationRetrier {

	private static final Logger log = LoggerFactory.getLogger(OrderEventsPublicationRetrier.class);

	private final IncompleteEventPublications incompleteEventPublications;

	OrderEventsPublicationRetrier(IncompleteEventPublications incompleteEventPublications) {
		this.incompleteEventPublications = incompleteEventPublications;
	}

	@Scheduled(fixedRate = 5, timeUnit = TimeUnit.SECONDS)
	public void retries() {
		// Re-submit incomplete publications older than 5 seconds
		incompleteEventPublications.resubmitIncompletePublicationsOlderThan(Duration.ofSeconds(5));
	}

}
