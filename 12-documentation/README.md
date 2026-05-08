# Documentation Generation

## Goal

Generate **C4-style module documentation** from code using Spring Modulith’s `Documenter`, and wire it into your existing architectural verification so the docs stay in sync.

## Context

You already have a `ModularityTest` that validates boundaries. The simplest, most reliable setup is to **run verification and documentation together** so docs are produced only for a **passing** architecture. If verification fails, the test fails and no new docs are written—preventing stale or misleading documentation.

> **Dependency Note**
> If you use the **test starter**, you don’t need to add the docs jar separately:
>
> ```xml
> <dependency>
>   <groupId>org.springframework.modulith</groupId>
>   <artifactId>spring-modulith-starter-test</artifactId>
>   <scope>test</scope>
> </dependency>
> ```
>
> This already brings `spring-modulith-docs` onto the test classpath. If you **don’t** want the whole starter, you can use the docs artifact directly:
>
> ```xml
> <dependency>
>   <groupId>org.springframework.modulith</groupId>
>   <artifactId>spring-modulith-docs</artifactId>
>   <scope>test</scope>
> </dependency>
> ```

## Steps

### Step 1: Ensure Test Dependency Is Present

Add **one** of the following under `<dependencies>`:

**A) Recommended — Starter (includes docs & testing support)**

```xml
<dependency>
  <groupId>org.springframework.modulith</groupId>
  <artifactId>spring-modulith-starter-test</artifactId>
  <scope>test</scope>
</dependency>
```

**B) Minimal — Docs only**

```xml
<dependency>
  <groupId>org.springframework.modulith</groupId>
  <artifactId>spring-modulith-docs</artifactId>
  <scope>test</scope>
</dependency>
```

### Step 2: Update `ModularityTest` To Verify **and** Write Docs

Create or modify `src/test/java/com/fortytwotalents/trainings/modulith/marketplace/ModularityTest.java`:

```java
package com.fortytwotalents.trainings.modulith.marketplace;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

class ModularityTest {

    static final ApplicationModules modules = ApplicationModules.of(DocumentationMarketPlaceApplication.class);

    @Test
    void verifiesModularStructureAndWritesDocs() {
        // 1) Fail fast if boundaries are violated
        modules.verify();
        // 2) Produce C4-style docs (AsciiDoc + PlantUML) for the verified state
        new Documenter(modules).writeDocumentation();
    }
}
```

> **Why combine both?** Keeping them in one test guarantees that your C4 docs reflect a **valid** architecture. If you prefer to always generate docs (even on failures), create a **second test** that only calls `new Documenter(modules).writeDocumentation();` and mark it to run separately.

### Step 2.1 (Optional): Tailor What Gets Generated

You can restrict or expand the outputs from `Documenter` as needed.

**Default (full set)**

```java
new Documenter(modules)
    .writeDocumentation();
```

Generates the standard AsciiDoc pages and PlantUML diagrams under `target/spring-modulith-docs/`.

**Only module overview diagrams**

```java
new Documenter(modules)
    .writeModulesAsPlantUml();
```

Writes the **overall module** diagram(s) as `.puml` files without the AsciiDoc pages.

**Per‑module diagrams**

```java
new Documenter(modules)
    .writeIndividualModulesAsPlantUml();
```

Creates **one PlantUML diagram per module**, useful when focusing on a single module’s inbound/outbound relationships.

**Combine as needed**

```java
new Documenter(modules)
    .writeModulesAsPlantUml()
    .writeIndividualModulesAsPlantUml()
    .writeDocumentation();
```

> **Tip:** Keep these calls in the same test that runs `modules.verify()` so you only publish docs for a **passing** architecture.

### Step 3: Print Modules (Quick Inspection)

When debugging or reviewing, it’s handy to print discovered modules and their dependencies:

```java
@Test
void printUniqueTargetModules() {
    System.out.println("\n=== Modulith Dependencies (by Module) ===\n");

    modules.stream().forEach(m -> {
        var moduleName = m.getIdentifier().toString();

        var targets = m.getDirectDependencies(modules, DependencyType.DEFAULT)
                .stream()
                .map(d -> d.getTargetModule().getIdentifier().toString()) // module name
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        System.out.printf("%-12s → %s%n", moduleName, targets.isBlank() ? "<none>" : targets);
    });
}
```

This is **optional** and not part of the docs generation; use it to quickly inspect what Modulith discovered.

### Step 4: Run And Inspect Output

Run tests from IDE or Maven:

```bash
mvn -Dtest=ModularityTest#verifiesModularStructureAndWritesDocs test
```

Open the generated docs:

```
./target/spring-modulith-docs/
```

You’ll find AsciiDoc pages and PlantUML diagrams for the overall system and individual modules.

## IDE Preview Tips (IntelliJ IDEA)

* **AsciiDoc**: install the **AsciiDoc** plugin (JetBrains). It renders `.adoc` files with live preview, includes navigation and image support.
* **PlantUML**: install **plantuml4idea**. It previews `.puml` diagrams and can export to PNG/SVG. If prompted, allow the plugin to download Graphviz for better rendering.

> After installing, open files in `target/spring-modulith-docs/` and use the preview panes to review diagrams and pages.

## Acceptance Criteria

* Test dependencies are configured (either the **starter-test** or **docs** artifact in **test** scope).
* `ModularityTest` both **verifies** and **writes** documentation.
* `target/spring-modulith-docs/` contains generated AsciiDoc and PlantUML files.
* Diagrams reflect the current MarketPlace modules (e.g., `catalog`, `orders`, `inventory`).

## Hints

* If no docs are generated, double-check the **application class** used in `ApplicationModules.of(...)` and the **base package**.
* Keep docs generation in **tests** so CI produces fresh, versioned artifacts.
* Add IDE plugins for PlantUML and AsciiDoc for convenient previews.
* If you split verification and documentation into separate tests, ensure the **docs job** doesn’t mask a failing verifier in CI.

## Estimated Timebox

10–20 minutes

## Summary

You integrated Spring Modulith’s `Documenter` into your architectural test so **C4 documentation** is generated for a **verified** module graph. The optional tailoring lets you produce just the diagrams you need (overview and/or per-module) while keeping the docs living and trustworthy.
