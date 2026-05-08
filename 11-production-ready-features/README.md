# Observability with Spring Boot Actuator, Micrometer & Spring Modulith Insight

## Goal

Set up **observability** for the MarketPlace application using **Spring Boot Actuator**, **Micrometer metrics & tracing**, **Zipkin** for viewing traces, optional **Prometheus** scraping, and **Spring Modulith Insight & Runtime** for module‑level visibility and guardrails. Ensure logs are **trace‑correlated** and JDBC activity is observable.

## Context

A modular monolith benefits from clear runtime visibility across module boundaries. In this step you will:

* expose Actuator endpoints for health/metrics and the **Modulith** view,
* emit distributed **traces/spans** with Micrometer + OTel,
* ship spans to **Zipkin** locally,
* expose **Prometheus** metrics,
* observe **JDBC** activity,
* enable **Modulith Insight** (module graph + inter‑module spans) and optional **Runtime verification** to fail fast when boundaries regress.

Note: Modulith Insight and Runtime are optional production features. They are not required for defining or verifying application modules.

## Steps

### Step 1: Add Dependencies

```xml
<properties>
  <datasource-micrometer-spring-boot.version>2.2.1</datasource-micrometer-spring-boot.version>
</properties>

<dependencies>
  <!-- Modulith Insight: actuator endpoint + observability for modules -->
  <dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-starter-insight</artifactId>
    <scope>runtime</scope>
  </dependency>

  <!-- Modulith Runtime: enable startup boundary verification & module initializers -->
  <dependency>
    <groupId>org.springframework.modulith</groupId>
    <artifactId>spring-modulith-runtime</artifactId>
    <scope>runtime</scope>
  </dependency>

  <!-- Metrics export: Prometheus (runtime only) -->
  <dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
    <scope>runtime</scope>
  </dependency>

  <!-- Tracing with Spring Boot Micrometer Tracing bridge + Zipkin exporter -->
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-micrometer-tracing</artifactId>
  </dependency>
  <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-zipkin</artifactId>
  </dependency>
  <dependency>
      <groupId>io.micrometer</groupId>
      <artifactId>micrometer-tracing-bridge-brave</artifactId>
  </dependency>

  <!-- JDBC observations (Micrometer + DataSource proxy helper) -->
  <dependency>
    <groupId>net.ttddyy.observation</groupId>
    <artifactId>datasource-micrometer-spring-boot</artifactId>
    <version>${datasource-micrometer-spring-boot.version}</version>
  </dependency>
</dependencies>
```

> Ensure you define `datasource-micrometer-spring-boot.version` in your `<properties>`.

### Step 2: Configure Application Properties (Dev Defaults)

**`src/main/resources/application.properties`**

```properties
# Actuator
management.endpoints.web.exposure.include=health,info,metrics,prometheus,modulith
management.endpoint.health.probes.enabled=true

# Tracing
management.tracing.export.enabled=true
management.tracing.sampling.probability=1.0
management.zipkin.tracing.endpoint=http://localhost:9411/api/v2/spans

# Observations via annotations
management.observations.annotations.enabled=true

# Optional SQL logging via datasource-proxy (dev only)
jdbc.datasource-proxy.include-parameter-values=true
jdbc.datasource-proxy.query.enable-logging=true
jdbc.datasource-proxy.query.log-level=INFO
jdbc.datasource-proxy.multiline=false

# Log correlation (traceId/spanId in each log line)
logging.pattern.correlation=[${spring.application.name:},%X{traceId:-},%X{spanId:-}]
logging.include-application-name=false
```

> Use `management.endpoints.web.exposure.include=*` only during local experiments.

### Step 3: Run Zipkin (Pick One)

**A) Docker Compose** (`docker-compose.yml`):

```yaml
services:
  zipkin:
    image: openzipkin/zipkin:3.5
    environment:
      - STORAGE_TYPE=mem
    networks:
      - infrastructure
    labels:
      - "org.springframework.boot.service-connection=openzipkin/zipkin"
    ports:
      - "9411:9411"
```

**B) Testcontainers (tests or local dev bootstrap)**

```java
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;

@Configuration
class TestcontainersConfig {

  // …  

  @Bean
  @ServiceConnection(name = "openzipkin/zipkin")
  GenericContainer<?> zipkinContainer() {
    return new GenericContainer<>(DockerImageName.parse("openzipkin/zipkin:3.5"))
        .withExposedPorts(9411);
  }
}
```

> After starting, Zipkin UI should be available at: `http://localhost:9411`.

### Step 4: Verify Actuator, Metrics & Modulith Endpoint

* `GET /actuator/health` → expect `UP` with probe details.
* `GET /actuator/metrics` → browse metric names (HTTP, JVM, JDBC, custom).
* `GET /actuator/metrics/http.server.requests` → verify HTTP metrics.
* `GET /actuator/prometheus` (if Prometheus dependency present) → plaintext exposition.
* `GET /actuator/modulith` → **module graph** (Insight). You should see modules like `catalog`, `orders`, `inventory` with dependency types such as `USES_COMPONENT` and `EVENT_LISTENER`.

### Step 5: Verify Traces, Spans & Log Correlation

1. Invoke a real endpoint, e.g. `POST /api/orders`.
2. Open Zipkin, search for recent traces.
3. Expect spans for:

    * HTTP server handling,
    * synchronous calls (e.g., `orders → catalog` facade),
    * event handling (e.g., `orders → inventory` via `OrderCreatedEvent`).
4. Check logs: each line shows `[appName, traceId, spanId]` from `logging.pattern.correlation`.

> Optional: add custom spans with `@Observed` on service methods.

```java
import io.micrometer.observation.annotation.Observed;

@Service
@Transactional
public class OrderService {

    // …
    
    @Observed(name = "order.placed")
    public CreateOrderResponse placeOrder(CreateOrderRequest request) {
        // …
    }
}
```

Make sure you added the properties needed to enable observation.

```properties
# Tracing
management.observations.annotations.enabled=true
```

> Check out published metrics and traces in Zipkin.

### Step 6: Observe Database Activity

With `datasource-micrometer-spring-boot` on the classpath:

* JDBC operations produce **observations** and can participate in traces.
* Optional SQL logging (above) prints executed queries — keep **off** in prod.

Trigger repository calls (e.g., create an order) and inspect traces/logs.

### Step 7 (Optional): Modulith Runtime – Startup Guardrails & Initializers

While developers could use Spring’s standard `@Order` or `Ordered` to control startup sequence, Spring Modulith provides `ApplicationModuleInitializer` beans that run on application startup. Their execution order automatically follows the application module dependency graph, so providers initialize before consumers without manual ordering.

* Enable startup verification (**fail fast** on boundary regressions):
  * `spring.modulith.runtime.verification-enabled=true`
* Run per‑module initialization in **dependency order** using `ApplicationModuleInitializer` (idempotent!):

```java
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
```

When working with application modules, it is pretty common to need to execute some code specific to an individual module on application startup.

> `ApplicationModuleInitializer` is only executed if `spring-modulith-runtime` is on the classpath.

## Acceptance Criteria

* Actuator endpoints respond: `/actuator/health`, `/actuator/metrics` (and `/actuator/prometheus` if enabled).
* `/actuator/modulith` returns the **module graph** for MarketPlace (Insight).
* Traces appear in **Zipkin**, showing cross‑module interactions.
* Logs include trace correlation (`traceId`/`spanId`).
* JDBC interactions emit observations; optional SQL logs are visible in dev.
* (Optional) App **fails fast** on startup when `spring.modulith.runtime.verification-enabled=true` and a boundary violation exists.

## Hints

* Lower `management.tracing.sampling.probability` outside dev to reduce volume.
* Restrict Actuator exposure per environment; secure `/actuator/**` in prod.
* Be mindful of PII in spans/logs; tag selectively.
* If traces are missing: check sampling, exporter deps, Zipkin availability, and that your request actually crosses modules.
* Prometheus: point your server to scrape `/actuator/prometheus`.

## Estimated Timebox

40–60 minutes

## Summary

You enabled Actuator, Micrometer metrics & tracing, Zipkin export, optional Prometheus metrics, and JDBC observations. With **Modulith Insight**, you can now see the **module graph** and inter‑module spans; with **Modulith Runtime**, you can **verify boundaries at startup** and run **module initializers** in dependency order. The MarketPlace application is now observable across module boundaries and safer to evolve.
