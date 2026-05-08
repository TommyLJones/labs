# Module Boundary Violations

## Goal

Detect and fix module boundary violations by replacing direct dependencies on internal components with explicit, published APIs.

## Context

Currently, the `orders` module depends directly on the internal `ProductService` of the `catalog` module. This violates Spring Modulith’s rules, as internal types must not be used outside their owning module.

Running the modularity test (`modules.verify()`) produces a failure like:

```shell
- Module 'orders' depends on non-exposed type com.fortytwotalents.trainings.modulith.marketplace.catalog.domain.ProductService within module 'catalog'!
```

To fix this, you will create a **CatalogFacade** that acts as the public API of the `catalog` module, and update `OrderService` to depend on this facade instead.

## Steps

### Step 1: Create a Catalog Facade

Add a new class in the root of the `catalog` module:

```java
package com.fortytwotalents.trainings.modulith.marketplace.catalog;

import com.fortytwotalents.trainings.modulith.marketplace.catalog.Product;
import com.fortytwotalents.trainings.modulith.marketplace.catalog.domain.ProductService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CatalogFacade {

    private final ProductService productService;

    public CatalogFacade(ProductService productService) {
        this.productService = productService;
    }

    public Optional<Product> getByCode(String code) {
        return productService.getByCode(code);
    }
}
```

* The facade lives in the **root package** of the `catalog` module.
* It delegates to `ProductService`, which stays **internal**.
* Other modules will now depend **only** on the `CatalogFacade`.

### Step 2: Update OrderService

Refactor the `orders` module to depend on the new facade instead of the internal service:

```java
@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final CatalogFacade catalogFacade;
    private final ApplicationEventPublisher eventPublisher;

    OrderService(OrderRepository orderRepository, CatalogFacade catalogFacade,
                 ApplicationEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.catalogFacade = catalogFacade;
        this.eventPublisher = eventPublisher;
    }

    public CreateOrderResponse placeOrder(CreateOrderRequest request) {
        validate(request);
        OrderEntity newOrder = OrderMapper.convertToEntity(request);
        OrderEntity savedOrder = this.orderRepository.save(newOrder);
        log.info("Created Order with orderNumber={}", savedOrder.getOrderNumber());
        OrderCreatedEvent event = new OrderCreatedEvent(savedOrder.getOrderNumber(), savedOrder.getOrderItem().code(),
                savedOrder.getOrderItem().quantity(), savedOrder.getCustomer());
        eventPublisher.publishEvent(event);
        return new CreateOrderResponse(savedOrder.getOrderNumber());
    }

    // …
}
```

### Step 3: Verify Again

Re-run the modularity test:

```java
class ModularityTest {
    static ApplicationModules modules = ApplicationModules.of(MarketPlaceApplication.class);

    @Test
    void verifiesModularStructure() {
        modules.verify();
    }
}
```

This time the test should **PASS**, confirming the violation has been resolved.

## Acceptance Criteria

* `CatalogFacade` is created in the `catalog` root package.
* `OrderService` depends only on the `CatalogFacade`.
* `ProductService` remains an internal component.
* `ModularityTest` passes without violations.

## Hints

* Use **facades** to expose module functionality safely.
* Keep domain services like `ProductService` **internal**.
* Always re-run `ModularityTest` after changes to verify module boundaries.

## Estimated Timebox

25–35 minutes

## Summary

You detected and fixed a module boundary violation: `OrderService` was depending directly on an internal `ProductService`. By introducing a `CatalogFacade`, you provided a clean, public API for cross-module access. This approach keeps the `catalog` internals hidden, while enabling safe collaboration with other modules.
