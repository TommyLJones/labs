# Monolithic MarketPlace

## Goal

Gain a clear understanding of the **current MarketPlace codebase**, its layered structure, and its runtime behavior. This foundational knowledge will help you recognize architectural limitations and prepare for modularization.

## Context

The MarketPlace application is currently organized using a **package-by-layer** approach:

```
com.fortytwotalents.trainings.modulith.marketplace
  ├─ config
  ├─ entities
  ├─ exceptions
  ├─ models
  ├─ repositories
  ├─ services
  └─ web
```

While this approach is common, it often leads to tightly coupled systems where business features are not clearly expressed. Future exercises will guide you toward a **package-by-feature** and **Spring Modulith-based** structure.

## Steps

1. **Explore the Codebase**

    * Browse each package and note its purpose.
    * Identify how repositories, services, and entities depend on each other.
    * Pay attention to cross-package references and shared responsibilities.

2. **Run the Application Locally**

    * Start the project in your IDE or using the command line.
    * Verify that the application runs successfully.
    * Observe how requests flow through layers at runtime.

3. **Reflect on the Architecture**

    * Where do you see responsibilities spread across multiple layers?
    * Which classes are declared `public` but should ideally be internal?
    * Are there places where the code feels overly coupled?

## Acceptance Criteria

* You can run the MarketPlace application locally without errors.
* You understand the role of each existing package.
* You can explain how at least one business feature (e.g., order handling) crosses multiple layers.
* You can identify initial weaknesses in the package-by-layer design.

## Hints

* Use your IDE’s dependency visualization tools (if available) to see cross-package dependencies.
* Look for **service-to-service calls** that could later be replaced with **domain events**.
* Keep in mind that **most classes being `public`** is usually a sign of weak boundaries.

## Estimated Timebox

10–15 minutes

## Summary

In this exercise, you explored and ran the MarketPlace application to understand its **current layered structure**. You identified how responsibilities are distributed, observed runtime behavior, and reflected on the risks of a **tightly coupled package-by-layer architecture**. This knowledge sets the stage for refactoring the system into a **modular monolith** with **clear feature boundaries**.
