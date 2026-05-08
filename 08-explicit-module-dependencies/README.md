# Explicit Module Dependencies

## Goal

Learn how to explicitly declare dependencies between modules in the **MarketPlace** application to enforce stricter architectural boundaries.

## Context

By default, a module can depend on any other module as long as there are no circular dependencies. However, with **Spring Modulith**, you can restrict a module’s dependencies to an explicit set of other modules. This prevents accidental coupling and makes the architecture more predictable.

## Steps

1. **Declare Allowed Dependencies**
   In the `orders` module, add a `package-info.java` under `com.fortytwotalents.trainings.modulith.marketplace.orders`:

   ```java
   @ApplicationModule(allowedDependencies = {"catalog"})
   package com.fortytwotalents.trainings.modulith.marketplace.orders;

   import org.springframework.modulith.ApplicationModule;
   ```

   This means that the `orders` module can only depend on the `catalog` module.

2. **Introduce a Violating Dependency**
   In `OrderRestController`, add an API method returning a type from the `common` module:

   ```java
   @GetMapping("/test")
   PagedResult<OrderView> getOrdersPaged() {
       return null;
   }
   ```

   Here, `PagedResult` comes from `common.models`, which is **not** declared in the allowed dependencies.

   ![Undeclared-Module-Violation.png](assets/Undeclared-Module-Violation.png)

3. **Run the Modularity Test**
   Execute `ModularityTest`:

   ```shell
   org.springframework.modulith.core.Violations:
   - Module 'orders' depends on module 'common' via
     com.fortytwotalents.trainings.modulith.marketplace.orders.web.OrderRestController ->
     com.fortytwotalents.trainings.modulith.marketplace.common.models.PagedResult.
     Allowed targets: catalog.
   ```

   The test fails, as expected.

4. **Fix the Violation**
   Options:

    * Update `package-info.java` to allow `common` as well:

      ```java
      @ApplicationModule(allowedDependencies = {"catalog", "common"})
      ```
    * Or refactor your code to avoid this dependency (preferred when possible). For example, expose a DTO or Named Interface from `orders` instead of returning `PagedResult` directly.

    ![Adding-Explicit-Dependency.png](assets/Adding-Explicit-Dependency.png)

## Acceptance Criteria

* Declaring `allowedDependencies` in the `orders` module restricts its dependencies.
* The violation is detected when referencing a non-allowed module.
* After fixing (by updating allowed dependencies or refactoring), `ModularityTest` passes.

## Hints

* Favor **Named Interfaces** to expose shared types over opening entire modules.
* Keep dependencies as minimal as possible to reduce coupling.
* Use `allowedDependencies` strategically: start restrictive, then expand only when necessary.

## Estimated Timebox

20–30 minutes

## Summary

You configured explicit module dependencies in the `orders` module, observed how Modulith detects violations, and learned how to fix them. This ensures **greater control over module interactions** and promotes cleaner architecture.
