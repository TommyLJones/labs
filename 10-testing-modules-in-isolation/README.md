# Testing Modules In Isolation

## Goal

Use **`@ApplicationModuleTest`** to test MarketPlace modules independently, verifying behavior, boundaries, and event publication without bootstrapping unrelated modules. Learn when to prefer **`STANDALONE`**, how to use **`DIRECT_DEPENDENCIES`** for realistic cross‑module collaboration, and how to test **time‑based behavior** with **Spring Modulith Moments**.

## Context

Spring Modulith’s `@ApplicationModuleTest` boots a **focused context** around your module. Choose the bootstrap mode based on your test’s needs:

* **`STANDALONE`** (*default*): only the module under test. Cross‑module collaborators are usually **mocked**.
* **`DIRECT_DEPENDENCIES`**: load your module **and** its **direct** dependencies (as defined by Modulith). Good when you want the **real API** of a neighboring module without the whole app.
* **`ALL_DEPENDENCIES`**: the entire dependency graph. Use sparingly.

> Time is a cross‑cutting concern in modular systems. **Spring Modulith Moments** provides time‑driven domain events (e.g., `HourHasPassed`) plus a **Time Machine** for deterministic time in tests.

## Steps

### Step 1: Convert Existing Tests To `@ApplicationModuleTest`

Replace `@SpringBootTest` with `@ApplicationModuleTest` in:

* `ProductRestControllerTests`
* `InventoryIntegrationTests`
* `OrderRestControllerTests`

Provide cross‑module collaborators as **mocks** when in `STANDALONE` mode. Example:

```java
@ApplicationModuleTest(webEnvironment = RANDOM_PORT, classes = TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class OrderRestControllerTests {

    @Autowired
    MockMvcTester mockMvcTester;

    @Autowired
    OrderService orderService;

    @MockitoBean
    CatalogFacade catalogFacade;

    @BeforeEach
    void setUp() {
        Product product = new Product("1002", "Kindle Paperwhite", "", null, new BigDecimal("139.99"));
        given(catalogFacade.getByCode("1002")).willReturn(Optional.of(product));
    }

    // … your tests …
}
```

> **Tip:** Check startup logs—only the module under test (plus mocks) should be loaded.

### Step 2: Verify Events With `AssertablePublishedEvents`

Assert event publication directly in tests:

```java
@Test
void shouldCreateOrderSuccessfully(AssertablePublishedEvents events) throws Exception {
    MvcTestResult testResult = mockMvcTester.post()
            .uri("/api/orders")
            .contentType(MediaType.APPLICATION_JSON)
            .content("""
                    {
                        "customer": {
                            "name": "Tim Berners-Lee",
                            "email": "tim@w3.org",
                            "phone": "9811122288"
                       },
                        "deliveryAddress": "CERN, Geneva, Switzerland",
                        "item":{
                                "code": "1002",
                                "name": "Kindle Paperwhite",
                                "price": 139.99,
                                "quantity": 2
                        }
                    }
                    """)
            .exchange();

    assertThat(testResult).hasStatus(HttpStatus.CREATED);

    assertThat(events)
            .contains(OrderCreatedEvent.class)
            .matching(OrderCreatedEvent::productCode, "1002")
            .matching(OrderCreatedEvent::quantity, 2)
            .matching(e -> e.customer().name(), "Tim Berners-Lee")
            .matching(e -> e.customer().email(), "tim@w3.org")
            .matching(e -> e.customer().phone(), "9811122288");
}
```

### Step 3: Test Inbound Event Handlers With `Scenario`

Use `Scenario` to publish events and assert side effects:

```java
@ApplicationModuleTest(webEnvironment = RANDOM_PORT, classes = TestcontainersConfiguration.class)
class InventoryIntegrationTests {

    @Autowired InventoryService inventoryService;

    @Test
    void handleOrderCreatedEvent(Scenario scenario) {
        var customer = new Customer("Tim Berners-Lee", "tim@w3.org", "9811122288");
        var productCode = "1002";
        var event = new OrderCreatedEvent(UUID.randomUUID().toString(), productCode, 2, customer);

        scenario.publish(event)
                .andWaitForStateChange(() -> inventoryService.getStockLevel(productCode) == 298)
                .andVerify(result -> assertThat(result).isTrue());
    }
}
```

### Step 4: Use `DIRECT_DEPENDENCIES` For Real Neighbor APIs

Load the module under test **plus its direct deps** to exercise a real cross‑module API (e.g., `orders → catalog`).

**4A — Controller test with real `catalog` (no mocks)**

```java
@ApplicationModuleTest(mode = BootstrapMode.DIRECT_DEPENDENCIES, webEnvironment = MOCK, classes = TestcontainersConfiguration.class)
@AutoConfigureMockMvc
class OrderRestControllerDirectDepsTests {

    @Autowired
    MockMvcTester mockMvcTester;

    @Test
    void placesOrder_usingRealCatalogApi() throws Exception {
        MvcTestResult testResult = mockMvcTester.post()
                .uri("/api/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                            "customer": {
                                "name": "Tim Berners-Lee",
                                "email": "tim@w3.org",
                                "phone": "9811122288"
                           },
                            "deliveryAddress": "CERN, Geneva, Switzerland",
                            "item":{
                                    "code": "1002",
                                    "name": "Kindle Paperwhite",
                                    "price": 139.99,
                                    "quantity": 2
                            }
                        }
                        """)
                .exchange();

        Assertions.assertThat(testResult).hasStatus(HttpStatus.CREATED);
    }
}
```

> **Seeding data:** Use fixtures, repositories, Flyway, or `@Sql` to create products in `catalog`.

**4B — Keep APIs real, stub infra**

```java
@ApplicationModuleTest(mode = BootstrapMode.DIRECT_DEPENDENCIES, classes = TestcontainersConfiguration.class)
class OrderServiceDirectDepsWithRepoOverrideTests {

    // Override catalog’s facade to avoid slow IO while keeping its API real
    @MockitoBean
    CatalogFacade catalogFacade;

    @Autowired
    OrderService orderService;

    @BeforeEach
    void stubCatalogFacade() {
        given(catalogFacade.getByCode("1002"))
                .willReturn(Optional.of(new Product("1002", "Kindle Paperwhite", null, null, new BigDecimal("139.99"))));
    }

    @Test
    void placesOrder_withCatalogStubbedRepo() {

        CreateOrderResponse response = orderService
                .placeOrder(new CreateOrderRequest(new Customer("Tim Berners-Lee", "tim@w3.org", "9811122288"), "CERN, Geneva, Switzerland",
                        new OrderItem("1002", "Kindle Paperwhite", new BigDecimal("139.99"), 2)));

        assertThat(response.orderNumber()).isNotBlank();
    }
}
```

> **Verify loaded modules:** Logs should show **orders** and **catalog** only. If more appear, you likely pulled transitive deps or used `ALL_DEPENDENCIES`.

### Step 5: Time‑Based Testing With **Spring Modulith Moments**

**What are Moments?**

Moments are **time‑driven domain events** published by Spring Modulith on a schedule, such as:

* `org.springframework.modulith.moments.HourHasPassed`
* `org.springframework.modulith.moments.DayHasPassed`
* `org.springframework.modulith.moments.WeekHasPassed`
* `org.springframework.modulith.moments.MonthHasPassed`
* `org.springframework.modulith.moments.QuarterHasPassed`
* `org.springframework.modulith.moments.ShiftedQuarter`
* `org.springframework.modulith.moments.YearHasPassed`

They allow modules to **react to time** without wiring their own `@Scheduled` tasks. Because Moments are events, handlers are regular `@ApplicationModuleListener`s, keep boundaries intact, and are naturally testable.

**Why use Moments instead of `@Scheduled`?**

* Keep **module boundaries**: time becomes another input signal, not a scheduler in your service.
* **Deterministic tests**: drive time with the **Time Machine**; no sleeps, no flakiness.
* **Consistent semantics**: events fire at boundaries derived from **granularity** and **zone**.

#### 5.1 Add the Dependency

If you want to use Moments in production code (recommended), add it to main scope:

```xml
<dependency>
  <groupId>org.springframework.modulith</groupId>
  <artifactId>spring-modulith-moments</artifactId>
</dependency>
```

(If you only need it for tests, you may place it under `<scope>test</scope>` and keep listeners in test sources.)

#### 5.2 Configure Test‑Time Behavior

Enable the **Time Machine** and choose your clock settings in `src/test/resources/application.properties` (or a test profile):

```properties
# Use a controllable clock in tests
spring.modulith.moments.enable-time-machine=true

# Smallest tick that can trigger a Moment
spring.modulith.moments.granularity=hours

# Define the zone for boundary alignment
spring.modulith.moments.zone-id=Europe/Zurich
```

* **Granularity** sets the minimal interval that Moments can fire (e.g., `hours`, `days`).
* **Zone** controls **when** a boundary occurs (e.g., `HourHasPassed` aligns to `HH:00` in the configured zone).
* With **Time Machine enabled**, tests can **advance** or **set** time and trigger Moments immediately.

#### 5.3 Implement a Time‑Driven Handler (Production Code)

```java
package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.modulith.moments.HourHasPassed;
import org.springframework.stereotype.Component;

@Component
class StockReconciliationJob {

    private static final Logger log = LoggerFactory.getLogger(StockReconciliationJob.class);
    private final InventoryService inventoryService;

    StockReconciliationJob(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @EventListener
    void on(HourHasPassed moment) {
        // Perform periodic work without @Scheduled
        int reconciled = inventoryService.reconcileIfNeeded();
        log.info("[Inventory] Hourly reconciliation done: {} items", reconciled);
    }
}
```

#### 5.4 Drive Time In a Focused Module Test

```java
package com.fortytwotalents.trainings.modulith.marketplace.inventory;

import com.fortytwotalents.trainings.modulith.marketplace.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.modulith.moments.support.TimeMachine;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.MOCK;

@ApplicationModuleTest(webEnvironment = MOCK, classes = TestcontainersConfiguration.class)
@TestPropertySource(properties = "spring.modulith.moments.enable-time-machine=true")
class InventoryMomentTests {

    @Autowired TimeMachine timeMachine;

    @Autowired InventoryService inventoryService;

    @Test
    void triggersHourlyJobWhenTimeAdvances() {

        int before = inventoryService.lastReconciledCount();

        timeMachine.shiftBy(Duration.ofHours(1));

        // The HourHasPassed moment should have been emitted and handled
        int after = inventoryService.lastReconciledCount();

        assertThat(after).isGreaterThanOrEqualTo(before);
    }
}
```

**Notes & Tips**

* Prefer **granularity** that matches your event (e.g., `PT1H` for `HourHasPassed`).
* In production, the real clock is used; **don’t** enable the Time Machine outside tests.
* Available moments include `HourHasPassed`, `DayHasPassed`, `WeekHasPassed`, `MonthHasPassed`, `QuarterHasPassed`, `ShiftedQuarterHasPassed`, and `YearHasPassed`. Pick the coarsest that fits your need.
* If another module must react, simply add another `@ApplicationModuleListener` on the moment type—no direct coupling.

## Acceptance Criteria

* Tests in the three suites use `@ApplicationModuleTest` instead of `@SpringBootTest`.
* Cross‑module collaborators are mocked in `STANDALONE` tests.
* Event publication is asserted with `AssertablePublishedEvents` where relevant.
* Inbound handlers are validated with `Scenario`.
* **At least one** test demonstrates `mode = DIRECT_DEPENDENCIES` successfully (real neighbor API, or API real + infra stubbed).
* A module contains a **Moment** handler and a focused test drives time with the **Time Machine** to verify behavior.

## Hints

* Prefer **`STANDALONE` first** for speed; switch to `DIRECT_DEPENDENCIES` only when you truly need the neighbor’s real API.
* If a needed collaborator is **transitive** (A → B → C), `DIRECT_DEPENDENCIES` won’t bring **C**. Mock C‑facing integration at B’s boundary—or use `ALL_DEPENDENCIES` sparingly.
* Keep data setup **local and explicit** to avoid hidden coupling.
* Stub repositories instead of services to keep module **APIs** real but tests **fast**.
* For Moments, align your **virtual time** to the **zone and granularity** so the expected moment fires deterministically.

## Estimated Timebox

25–40 minutes

## Summary

You refactored tests to **module‑focused** suites with `@ApplicationModuleTest`, asserted **published events**, and exercised **inbound event handlers** using `Scenario`. You learned how **`DIRECT_DEPENDENCIES`** strikes a balance—real cross‑module APIs without loading the full application—and how **Spring Modulith Moments** lets you express time as domain events and **test them deterministically** using the **Time Machine**.
