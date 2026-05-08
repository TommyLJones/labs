# Event-Driven Communication

## Goal

Enable **event-driven communication** between modules using Spring Modulith’s event infrastructure. This approach reduces coupling, improves resilience, and provides reliable delivery.

## Context

Modules often need to interact when something happens, like an **order being created**. Instead of calling services directly, prefer publishing and handling **events**. Spring Modulith builds on Spring’s eventing model, adds stronger guarantees, and integrates persistence, retries, and externalization.

## Steps

### Step 1: Using Spring’s ApplicationEventPublisher

```java
@Service
public class OrderService {
    // …
    private final ApplicationEventPublisher publisher;

     // …
    public CreateOrderResponse placeOrder(/* … */) {
        // Create order, persist, etc.
        OrderCreatedEvent event = new OrderCreatedEvent(/* … */);
        publisher.publishEvent(event);
        return new CreateOrderResponse(savedOrder.getOrderNumber());
    }
}

@Component
class OrderEventsInventoryHandler {
    // …
    @EventListener
    void handle(OrderCreatedEvent event) {
        log.info("[Inventory]: Received order created event: {}", event);
        // …
    }
}
```

**Issue:** The handler runs in the same transaction as the publisher. If it fails, the whole transaction may roll back.

> **Test it:** Place an order and inspect the transaction context in `OrderService.placeOrder()` and `OrderEventsInventoryHandler.handle()` and, with the **Spring Debugger** plugin, verify the handler executes in the same transaction.

### Step 2: Using TransactionalEventListener

```java
@Component
class OrderEventsInventoryHandler {
    // …

    @Async
    @TransactionalEventListener
    void handle(OrderCreatedEvent event) {
        log.info("[Inventory]: Received order created event: {}", event);
        // …
    }
}
```

**Issue:** Now the handler runs in a separate transaction. If it fails, the event may be **lost**.

### Step 3: Use Spring Modulith Event Publishing

Add the dependency:

```xml
<dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-events-api</artifactId>
</dependency>
```

Use `@ApplicationModuleListener` for safer handling and cleaner defaults:

```java
import org.springframework.modulith.events.ApplicationModuleListener;

@Component
class OrderEventsInventoryHandler {
    // …

    /*
        @Async
        @Transactional(propagation = Propagation.REQUIRES_NEW)
        @TransactionalEventListener
    */
    @ApplicationModuleListener
    void handle(OrderCreatedEvent event) {
        log.info("[Inventory]: Received order created event: {}", event);
        // …
    }
}
```

Spring Modulith ensures proper transactional boundaries and integrates with the **Event Publication Registry**.

> **Test it:** Run `OrderRestControllerTests.shouldCreateOrderSuccessfully()` and, with the **Spring Debugger** plugin, verify the handler executes in a separate transaction.

### Step 4: Persist Events in the Event Publication Registry

Add the JDBC starter:

```xml
<dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-starter-jdbc</artifactId>
</dependency>
```

Configure persistence:

```properties
spring.modulith.events.jdbc.schema-initialization.enabled=true
spring.modulith.events.completion-mode=update   # options: update | delete | archive
spring.modulith.events.republish-outstanding-events-on-restart=true
```

> **Verify:** Start the app, create an order, and inspect the `event_publication` table. Entries complete when listeners succeed.

### Step 5: Retry Failed Events

There’s no automatic retry by default; add it explicitly:

**Option A — Republish on application restart**

```properties
spring.modulith.events.republish-outstanding-events-on-restart=true
```

This republish happens when the application starts. Useful for local testing, but not ideal as a primary strategy.

**Option B — Periodic in-app retry using the Registry** *(recommended)*

1. Ensure scheduling is enabled (e.g., on your main app class or a @Configuration):

```java
@EnableScheduling
@SpringBootApplication
public class MarketPlaceApplication { /* … */ }
```

1. Create a small retry component:

```java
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
```

> This will keep retrying **while the application is running**; no restart required.

> **Failed vs. Incomplete:** Spring Modulith 2.x distinguishes `IncompleteEventPublications` (still pending) from `FailedEventPublications` (explicitly marked failed). For failed entries, use `failed.resubmit(ResubmissionOptions.defaults().maxAttempts(3).delay(Duration.ofMinutes(5)))` for fine-grained control. A **Staleness Monitor** can additionally promote stuck `PROCESSING` entries to `FAILED` automatically.

Delivery semantics note: Spring Modulith provides at-least-once delivery when event persistence and retries are enabled. Event handlers must therefore be idempotent.

**Message ordering caveat**

* With Spring Modulith, listeners are typically invoked asynchronously; retries can happen concurrently. **Ordering is not guaranteed**.
* If ordering matters (e.g., when later using Kafka), design your listeners and routing accordingly.

**Running multiple instances**

* Each instance would run the `@Scheduled` task; guard against **double processing**.
* Use a single-runner strategy (e.g., leader election or a scheduling lock) so only one instance performs retries at a time.

### Step 6: Externalize Events to a Message Broker

Add the AMQP integration:

```xml
<!-- Starters and application dependencies -->
<dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-events-amqp</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>
        
<!-- Test dependencies -->
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers-rabbitmq</artifactId>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.springframework.amqp</groupId>
    <artifactId>spring-rabbit-test</artifactId>
    <scope>test</scope>
</dependency>
```

Let's add a RabbitMQ configuration:

```java
package com.fortytwotalents.trainings.modulith.marketplace.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import tools.jackson.databind.json.JsonMapper;

@Configuration
class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "MarketPlaceExchange";

    public static final String ROUTING_KEY = "orders.new";

    public static final String QUEUE_NAME = "new-orders";

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }

    @Bean
    Queue newOrdersQueue() {
        return new Queue(QUEUE_NAME, false);
    }

    @Bean
    Binding newOrdersQueueBinding(Queue newOrdersQueue, TopicExchange exchange) {
        return BindingBuilder.bind(newOrdersQueue).to(exchange).with(ROUTING_KEY);
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, JsonMapper jsonMapper) {
        final var rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(producerJackson2MessageConverter(jsonMapper));
        return rabbitTemplate;
    }

    @Bean
    JacksonJsonMessageConverter producerJackson2MessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }
}
```

Adding a test configuration:

````java
package com.fortytwotalents.trainings.modulith.marketplace;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import org.testcontainers.utility.DockerImageName;

@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    // …
    
    @Bean
    @ServiceConnection
    RabbitMQContainer rabbitmq() {
        return new RabbitMQContainer(DockerImageName.parse("rabbitmq:4-alpine"));
    }
}

````

Mark an event for externalization:

```java
import org.springframework.modulith.events.Externalized;

@Externalized("MarketPlaceExchange::orders.new")
public record OrderCreatedEvent(String orderNumber) {}
```

> **Optional RabbitMQ verification:**
>
> * Rabbitmq starts automatically when running the application. (docker-compose integration)
> * Open RabbitMQ Admin at `http://localhost:15672` (credentials `guest/guest`).
> * Create an order.
> * Check the `new-orders` queue to see the published message.

## Acceptance Criteria

* `OrderService` publishes an `OrderCreatedEvent`.
* Handlers use `@ApplicationModuleListener` instead of plain `@EventListener`.
* Events are persisted in the `event_publication` table.
* **Retries:** Either restart re-publish is enabled or an in-app scheduled retry is implemented and observable in logs.
* Optionally, events are externalized to RabbitMQ or another broker.

## Hints

* Use the **Spring Debugger** plugin in IntelliJ to visualize event transactions.
* Favor **event-driven collaboration** over direct service calls.
* For shared contracts, expose events via a **Named Interface**.
* If running multiple instances, protect the scheduled retry with a **distributed lock** to avoid duplicate processing.

## Estimated Timebox

30–45 minutes

## Summary

You learned three approaches to event handling:

1. Plain Spring `@EventListener` (same transaction).
2. `@TransactionalEventListener` (separate transaction, risk of loss).
3. Spring Modulith’s `@ApplicationModuleListener` with persistence, **retries**, and optional externalization.

This gives you reliable, decoupled **event-driven communication** between modules and external systems.
