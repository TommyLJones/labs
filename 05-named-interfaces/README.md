# Named Interfaces

## Goal

Learn how to expose selected types from a module using **Named Interfaces** instead of opening the entire module. This enables controlled sharing (e.g., exposing events like `OrderCreatedEvent`) while keeping module internals encapsulated.

## Context

Currently, the `inventory` module depends on a **non‑exposed** type `com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent` from the `orders` module. By default, Modulith forbids this, since `OrderCreatedEvent` is not explicitly part of the `orders` module API.

Instead of marking `orders` as **OPEN** (which exposes everything), you should publish only the necessary type(s) via a **Named Interface**.

## Steps

### Step 1: Understand Named Interfaces

A **Named Interface** is a curated, documented API surface of a module. Instead of making the whole module public, you expose only the parts other modules should depend on.

**Benefits:**

* Keeps module boundaries explicit.
* Prevents accidental coupling.
* Documents what is safe for reuse.

### Step 2: Choose How to Expose Types

You have two options:

#### Option 1: Annotate the **Type**

Expose only the `OrderCreatedEvent` type by annotating it directly:

```java
package com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models;

import org.springframework.modulith.NamedInterface;

@NamedInterface("order-models")
public record OrderCreatedEvent(
        String orderNumber,
        String productCode,
        int quantity,
        Customer customer
) {}
```

#### Option 2: Annotate the **Package** (preferred)

If multiple types in the package should be exposed, annotate the entire package. Create `package-info.java` under `orders/domain/models/`:

```java
@NamedInterface("order-models")
package com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models;

import org.springframework.modulith.NamedInterface;
```

This marks all types in `orders.domain.models` as part of the `order-models` interface.

### Step 3: Re‑run Modularity Test

Run `ModularityTest` to confirm the violation disappears:

```java
package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {
    static ApplicationModules modules = ApplicationModules.of(NamedInterfaceMarketPlaceApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }
}
```

Expected result: the violation about `OrderCreatedEvent` being non‑exposed should be resolved.

## Acceptance Criteria

* `OrderCreatedEvent` is explicitly exposed via a Named Interface.
* The `inventory` module’s dependency on `OrderCreatedEvent` passes verification.
* Other internals of `orders` remain hidden.

## Hints

* Use **package-level Named Interfaces** for DTOs/events that belong together.
* Keep aggregates, repositories, and services **internal**.
* Use **OPEN modules** only for foundational/common infrastructure modules, not feature modules.

## Estimated Timebox

20–30 minutes

## Summary

You learned how to fix cross‑module violations by publishing **Named Interfaces**. This allows the `orders` module to safely expose `OrderCreatedEvent` while keeping its other internals hidden. Named Interfaces give you fine-grained control over module APIs and help preserve strong modular boundaries.
