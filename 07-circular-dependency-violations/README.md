# Circular Dependencies Between Modules

## Goal

Detect and eliminate **circular dependencies** between application modules (e.g., `catalog → orders → catalog`) using Spring Modulith’s verification. Learn how to **design for acyclic dependencies**.

## Context

Assume `orders` already depends on `catalog` (to fetch product details). If `catalog` starts to reference a type from `orders` (e.g., the `OrderCreatedEvent`), a cycle is created: `catalog → orders → catalog`. Cycles make evolution and testing harder and are **disallowed** by Modulith’s `modules.verify()`.

## Steps

### Step 1: Intentionally Create a Cycle (Demonstration)

Add a reference to `OrderCreatedEvent` in `CatalogFacade` to provoke a cycle:

```java
package com.fortytwotalents.trainings.modulith.marketplace.catalog;

import com.fortytwotalents.trainings.modulith.marketplace.catalog.domain.ProductService;
import com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent; // ← creates dependency on 'orders'
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CatalogFacade {

    private final ProductService productService;

    public CatalogFacade(ProductService productService) {
        this.productService = productService;
    }

    public Optional<Product> getByCode(String code) {
        // Intentional bad reference to trigger a cycle:
        OrderCreatedEvent event = new OrderCreatedEvent(null, null, 0, null);
        return productService.getByCode(code);
    }
}
```

### Step 2: Run the Modularity Test

```java
package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {
    static final ApplicationModules modules = ApplicationModules.of(CircularDependencyMarketPlaceApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify(); // fails if a circular dependency exists
    }
}
```

**Expected failure (sample):**

```text
- Cycle detected: Slice catalog ->
                Slice orders ->
                Slice catalog
  1. Dependencies of Slice catalog
    - Method <com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade.getByCode(java.lang.String)> calls constructor <com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent.<init>(java.lang.String, java.lang.String, int, com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.Customer)> in (CatalogFacade.java:20)
  2. Dependencies of Slice orders
    - Constructor <com.fortytwotalents.trainings.modulith.marketplace.orders.domain.OrderService.<init>(com.fortytwotalents.trainings.modulith.marketplace.orders.domain.OrderRepository, com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade, org.springframework.context.ApplicationEventPublisher)> has parameter of type <com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade> in (OrderService.java:0)
    - Field <com.fortytwotalents.trainings.modulith.marketplace.orders.domain.OrderService.catalogFacade> has type <com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade> in (OrderService.java:0)
    - Method <com.fortytwotalents.trainings.modulith.marketplace.orders.domain.OrderService.validate(com.fortytwotalents.trainings.modulith.marketplace.orders.domain.CreateOrderRequest)> calls method <com.fortytwotalents.trainings.modulith.marketplace.catalog.CatalogFacade.getByCode(java.lang.String)> in (OrderService.java:49)
    - Method <com.fortytwotalents.trainings.modulith.marketplace.orders.domain.OrderService.validate(com.fortytwotalents.trainings.modulith.marketplace.orders.domain.CreateOrderRequest)> calls method <com.fortytwotalents.trainings.modulith.marketplace.catalog.Product.price()> in (OrderService.java:51)
```

### Step 3: Remove the Cycle

Delete the problematic reference so `catalog` no longer depends on `orders`:

```java
// Remove this line:
// OrderCreatedEvent event = new OrderCreatedEvent(null, null, 0, null);
```

Re-run the test; it should pass once the cycle is removed.

## Acceptance Criteria

* A circular dependency between `catalog` and `orders` is reproduced (for demonstration) and then removed.
* `ModularityTest` fails with a **cycle detected** message while the cycle exists, and **passes** after the fix.
* Final dependency graph between modules is **acyclic**.

## Hints

* **Expose stable APIs only one way.** If `orders` needs product data, depend on a published API from `catalog` (e.g., `CatalogFacade`). Do not import domain types back from `orders`.
* **Share event contracts neutrally.** If both modules must use the same event/DTO, place it in a **neutral package** and expose it via a **Named Interface**, rather than importing each other’s domain types.
* **Think in directionality.** Data-ownership usually defines direction: consumers depend on providers, not vice versa.

## Estimated Timebox

20–25 minutes

## Summary

You used Spring Modulith’s verification to catch a **circular dependency**, then removed the offending reference to restore an **acyclic** module graph. You also learned design tactics—publishing a single direction of dependency and centralizing shared contracts—to prevent cycles from reappearing.
