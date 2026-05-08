# Spring Modulith Introduction

## Goal

Integrate **Spring Modulith** into the MarketPlace project so you can *detect*, *verify*, and *visualize* module boundaries, and enforce them during development and CI.

## Context

You have refactored MarketPlace to a **package‑by‑feature** structure (e.g., `catalog`, `orders`, `inventory`) and decoupled `OrderService` from `InventoryService` using **Application Events**. Adding Spring Modulith now lets you:

* model the modules (`ApplicationModules`),
* verify boundaries in tests (`modules.verify()`), and
* benefit from IDE insights (IntelliJ) for day‑to‑day navigation.

## Steps

### 1) Add Spring Modulith Dependencies (Maven)

```xml
<properties>
    <spring-modulith.version>2.1.0-RC1</spring-modulith.version>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.modulith</groupId>
            <artifactId>spring-modulith-bom</artifactId>
            <version>${spring-modulith.version}</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- other dependencies -->
    <dependency>
        <groupId>org.springframework.modulith</groupId>
        <artifactId>spring-modulith-starter-core</artifactId>
    </dependency>
    
    <dependency>
        <groupId>org.springframework.modulith</groupId>
        <artifactId>spring-modulith-starter-test</artifactId>
        <scope>test</scope>
    </dependency>
</dependencies>
```

> **Gradle**: import the BOM via `platform("org.springframework.modulith:spring-modulith-bom:${springModulithVersion}")` and add the same starters to your dependencies.

### 2) Check IDE Support

**IntelliJ IDEA** has built‑in Spring Modulith tooling (module detection, structure view, inspections). Other IDEs may provide partial support—use the test below as the source of truth.

**Module indicators in the package structure:**

![Module-Indicators-on-Packages.png](assets/Module-Indicators-on-Packages.png)

**Modules view in the Structure tool window:**

![Modules-in-Structure-Tool-Window.png](assets/Modules-in-Structure-Tool-Window.png)

### 3) Understand The Core Concepts (Used In This Repo)

* **Top‑level modules** — packages directly beneath the base package that represent business capabilities (e.g., `catalog`, `orders`).
* **Nested modules** — subpackages that further decompose a capability when needed (e.g., `orders.web`, `orders.domain`).
* **Provided interface** — the minimal, intentionally exposed API of a module that other modules may depend on.
* **Internal implementation** — types kept package‑private wherever possible to prevent accidental coupling.
* **Required interface** — a module’s outgoing dependencies on other modules.
* **`ApplicationModules`** — the in‑memory model of your modules that you can inspect, verify, and document from tests.

### 4) Create A `ModularityTest`

Add an architectural test that verifies module boundaries on every build:

```java
package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {
    static final ApplicationModules modules = ApplicationModules.of(SpringModulithMarketPlaceApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }
}
```

> **Expected first run:** This test may **fail initially**, surfacing cross‑module usages of **non‑exposed** types so you can tighten boundaries.

**Example console output (truncated):**

```text
- Module 'catalog' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.common.models.PagedResult within module 'common'!
- Module 'orders' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.catalog.domain.ProductService within module 'catalog'!
- Module 'inventory' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.orders.domain.models.OrderCreatedEvent within module 'orders'!
```

Use these violations to:

1. move shared types into an explicit **API** of the owning module,
2. lower visibility of internals, or
3. switch to **domain events** for cross‑module collaboration.

### 5) See Violations Directly In The Editor (IntelliJ)

![Modulith-Violations-Intellij.png](assets/Modulith-Violations-Intellij.png)

You’ll fix these violations in the next steps by exposing proper APIs and favoring event‑driven interactions between modules.

## Acceptance Criteria

* Maven build imports the **Spring Modulith BOM** and includes `spring-modulith-starter-core` and `spring-modulith-starter-test`.
* The project compiles and the **`ModularityTest`** is present under `src/test/java`.
* Running tests executes `modules.verify()`; violations (if any) are reported.
* (If using IntelliJ) Modulith **module indicators** and **Structure** view are visible for the MarketPlace base package.

## Hints

* Ensure the application class passed to `ApplicationModules.of(…)` is your real entry point (e.g., `MarketPlaceApplication`).
* Keep internal types **package‑private** where possible; expose only what other modules need.
* Prefer **Application Events** over direct service calls for cross‑module collaboration.
* Commit the failing test first if you’re working in steps; then make changes to satisfy the verifier.

## Estimated Timebox

20–30 minutes

## Summary

You added Spring Modulith to the MarketPlace project, enabled IDE insights, and implemented a verification test (`modules.verify()`). This gives you immediate feedback about **module boundary violations** and sets the stage for enforcing a clean, evolvable **modular monolith**.
