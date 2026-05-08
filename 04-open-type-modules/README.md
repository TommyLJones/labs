# OPEN-Type Modules

## Goal

Learn when and how to declare a module as **OPEN** in Spring Modulith, and why this should be used sparingly.

## Context

By default, Spring Modulith enforces **encapsulation**: only explicitly exposed types of a module can be used by others. If another module uses non-exposed internals, your `ModularityTest` will fail with violations. In some cases, especially for **cross-cutting, foundational modules** (like `common`), you may deliberately decide to mark a module as **OPEN**, making all of its types available to other modules.

See also Spring Modulith documentation: [Open Application Modules](https://docs.spring.io/spring-modulith/reference/fundamentals.html#modules.open).

## Steps

### 1. Identify Violations

Run your `ModularityTest`. Typical violations include use of internal DTOs, services, or event classes across modules:

```text
- Module 'catalog' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.common.models.PagedResult within module 'common'!
- Module 'orders' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.catalog.domain.ProductService within module 'catalog'!
- Module 'inventory' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent within module 'orders'!
```

### 2. Prefer Alternatives First

Before marking a module as OPEN:

* Define a **named interface** exposing only the needed types.
* Introduce **DTOs** or **domain events** for cross-module communication.
* Keep business features (`catalog`, `orders`, `inventory`) **closed**.

### 3. Make a Module OPEN (when justified)

For foundational utility modules (like `common`), create a `package-info.java` in the module’s base package:

```java
@ApplicationModule(type = ApplicationModule.Type.OPEN)
package com.fortytwotalents.trainings.modulith.marketplace.common;

import org.springframework.modulith.ApplicationModule;
```

This annotation marks the `common` module as **OPEN**, exposing all types in it (including subpackages).

Important: All types in an OPEN module are treated as public API and become part of the module’s stable dependency surface.

### 4. Verify the Fix

Re-run the modularity verification test:

```java
package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {
    static ApplicationModules modules = ApplicationModules.of(OpenTypeMarketPlaceApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }
}
```

The previous violations involving `PagedResult` from `common` should now be resolved.

## Acceptance Criteria

* Learners understand the concept of **OPEN** modules.
* `common` module is annotated as OPEN and passes `ModularityTest`.
* Other feature modules remain **closed**.

## Hints

* Use **OPEN** only for infrastructure-style modules.
* For business features, **prefer named interfaces** or **domain events**.
* Remember: every class in an OPEN module becomes part of its public API.

## Estimated Timebox

20–25 minutes

## Summary

By completing this exercise, you:

* Learned how Spring Modulith enforces encapsulation.
* Saw how violations appear in `ModularityTest`.
* Practiced marking `common` as an **OPEN** module to intentionally expose all its types.
* Understood why OPEN should be used carefully, and how alternatives (named interfaces, DTOs, domain events) usually provide safer modular boundaries.
