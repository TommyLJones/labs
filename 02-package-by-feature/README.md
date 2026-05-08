# 📦 Package-by-Feature Refactoring

## Goal

Refactor the **MarketPlace** application from a **package-by-layer** structure into a **package-by-feature** structure. This improves modularity, readability, and maintainability while aligning with Spring Modulith principles.

## Context

Before you start refactoring, **look at the code again**. We already decoupled the `OrderService` from the `InventoryService` using **Application Events**. This exercise builds directly on that work.

The existing codebase uses a **package-by-layer** approach, which makes it harder to see business boundaries and often leads to tight coupling. In this exercise, you will:

1. Restructure the codebase by business feature (e.g., catalog, orders, inventory).
2. Split global exception handling into **module-specific exception handlers**.
3. Align test packages with the new feature-based structure.

Note: A package-by-feature structure improves readability but does not, by itself, enforce architectural boundaries; boundary enforcement is added later via Spring Modulith verification.

For reference, see the Spring Framework documentation:

* [Application Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events)
* [Testing Application Events](https://docs.spring.io/spring-framework/reference/testing/testcontext-framework/application-events.html)

## Steps

### Step 1: Restructure Project Packages

Move code into a feature-based structure:

```
com.fortytwotalents.trainings.modulith.marketplace
  ├─ config
  ├─ common
  │   └─ models
  ├─ catalog
  │   ├─ domain
  │   └─ web
  ├─ orders
  │   ├─ domain
  │   └─ web
  └─ inventory
```

Create the directories:

```bash
cd src/main/java/com/fortytwotalents/trainings/modulith/marketplace
mkdir -p {common/models,catalog/{domain,web},orders/{domain,web},orders/domain/models,inventory}
```

#### Example Layout

```
com.fortytwotalents.trainings.modulith.marketplace
  ├─ config
  ├─ common
  │   └─ models
  │        └─ PagedResult.java
  ├─ catalog
  │   ├─ Product.java
  │   ├─ domain
  │   │    ├─ ProductEntity.java
  │   │    ├─ ProductRepository.java
  │   │    ├─ ProductService.java
  │   │    └─ ProductNotFoundException.java
  │   └─ web
  │        ├─ ProductRestController.java
  │        └─ CatalogExceptionHandler.java
  ├─ orders
  │   ├─ domain
  │   │    ├─ OrderEntity.java
  │   │    ├─ OrderRepository.java
  │   │    ├─ OrderService.java
  │   │    ├─ CreateOrderRequest.java
  │   │    ├─ CreateOrderResponse.java
  │   │    ├─ OrderMapper.java
  │   │    ├─ OrderView.java
  │   │    ├─ OrderDTO.java
  │   │    ├─ OrderNotFoundException.java
  │   │    ├─ InvalidOrderException.java
  │   │    └─ models
  │   │         ├─ Customer.java
  │   │         ├─ OrderItem.java
  │   │         └─ OrderStatus.java
  │   └─ web
  │        ├─ OrderRestController.java
  │        └─ OrdersExceptionHandler.java
  └─ inventory
       ├─ InventoryEntity.java
       ├─ InventoryRepository.java
       ├─ InventoryService.java
       └─ OrderEventsInventoryHandler.java
```

### Step 2: Split Exception Handlers

Replace the **GlobalExceptionHandler** with **feature-specific handlers**.

#### CatalogExceptionHandler

```java
package com.fortytwotalents.trainings.modulith.marketplace.catalog.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;

@RestControllerAdvice
class CatalogExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ProductNotFoundException.class)
    ProblemDetail handle(ProductNotFoundException e) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problemDetail.setTitle("Product Not Found");
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }
}
```

#### OrdersExceptionHandler

```java
package com.fortytwotalents.trainings.modulith.marketplace.orders.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.Instant;

@RestControllerAdvice
class OrdersExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(OrderNotFoundException.class)
    ProblemDetail handle(OrderNotFoundException e) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problemDetail.setTitle("Order Not Found");
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }

    @ExceptionHandler(InvalidOrderException.class)
    ProblemDetail handle(InvalidOrderException e) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
        problemDetail.setTitle("Invalid Order Creation Request");
        problemDetail.setProperty("timestamp", Instant.now());
        return problemDetail;
    }
}
```

### Step 3: Move Tests

Update test packages so they mirror the new structure:

```
com.fortytwotalents.trainings.modulith.marketplace.catalog.domain → catalog domain tests
com.fortytwotalents.trainings.modulith.marketplace.catalog.web    → catalog web tests
com.fortytwotalents.trainings.modulith.marketplace.orders.domain  → orders domain tests
com.fortytwotalents.trainings.modulith.marketplace.orders.web     → orders web tests
```

Colocating tests with their modules makes maintenance and navigation easier.

## Acceptance Criteria

* The project follows the **package-by-feature** structure.
* `GlobalExceptionHandler` is removed and replaced with module-specific handlers.
* Tests are colocated with their respective features.
* The application runs successfully after the refactoring.

## Hints

* Move files incrementally and re-run the application often.
* Use your IDE’s **refactor → move** functionality to keep imports correct.
* Keep exception handling **local to each module** to avoid unnecessary dependencies.

## Estimated Timebox

20–30 minutes

## Summary

You refactored the MarketPlace project to a **feature-based structure**, split global concerns into **module-specific exception handlers**, and reorganized tests. This strengthens modular boundaries and prepares the project for **Spring Modulith-driven validation and runtime features** in upcoming exercises.
