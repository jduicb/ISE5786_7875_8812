# AGENTS.md

This file provides guidance to Codex (Codex.ai/code) when working with code in this repository.

## Project

ISE5786 university course — incremental Java ray-tracing renderer. Each graded stage adds one layer of the pipeline. The current branch is through **Stage 4** (Camera + Builder). Later stages will add Scene, Lighting, RayTracer, and ImageWriter.

**Hard scope rule:** implement only what the current stage requires. Do not introduce classes or abstractions belonging to future stages.

---

## Build & Test

This is a plain IntelliJ IDEA project (JDK 25, no build tool). Run tests from the IDE.

**Compile from CLI (verification only):**
```bash
# All production sources
javac -d out/production -cp src src/primitives/*.java src/geometries/api/*.java src/geometries/impl/*.java src/renderer/*.java

# Run a single test class (requires JUnit 5 jars on classpath)
# IntelliJ handles this automatically — prefer running tests from the IDE
```

**Javadoc** is generated to `doc/` with scope `private` (all access levels).

---

## Architecture

```
src/
  primitives/          # Immutable value types
    Double3            # Internal coordinate triad
    Point              # 3D point; has Point.ZERO constant
    Vector             # Extends Point; zero-vector forbidden in constructor
    Ray                # head (Point) + direction (Vector, always normalized)
    Util               # isZero / alignZero — must use for all double comparisons

  geometries/
    api/
      Intersectable    # Abstract: findIntersections(Ray) → List<Point> or null
      Geometry         # Extends Intersectable; adds getNormal(Point)
    impl/
      RadialGeometry   # Abstract base for Sphere, Tube, Cylinder
      Sphere, Plane, Polygon, Triangle, Tube, Cylinder
      Geometries       # Composite pattern over Intersectable

  renderer/
    Camera             # Immutable pinhole camera; constructed via inner Builder

unittests/             # Mirrors src/ package structure
  primitives/          # PointTests, VectorTests, RayTests
  geometries/impl/     # Per-shape intersection + normal tests
  renderer/            # CameraTests (unit), CameraIntegrationTests
```

### Key design decisions

- **`Vector` forbids zero:** `new Vector(0,0,0)` throws. Never call `vector.scale(x)` without guarding `Util.isZero(x)` first.
- **`Ray` self-normalizes:** the constructor always normalizes the direction. Do not normalize before passing to `new Ray(...)`.
- **`findIntersections` returns `null`, not an empty list**, when there are no hits. Callers must null-check.
- **`Camera` is immutable** with a mutable inner `Builder`. All validation and derived-value computation (`pCenter`, `pW`, `pH`) happen in `build()`. The Builder does not mutate its own fields during `build()`, so the same Builder instance can call `build()` multiple times.
- **`Camera.Builder.setDirection`** accepts a non-orthogonal `vUp` hint; it applies Gram-Schmidt to compute the orthonormal frame: `vRight = normalize(vTo × vUp)`, then `vUp = normalize(vRight × vTo)`.
- **`rotate(degrees)`** rotates the camera clockwise (as seen on screen) around `vTo` using Rodrigues' formula. Updates `vUp` and `vRight`; leaves `vTo` unchanged.

---

## Coding conventions

- `Util.isZero(x)` / `Util.alignZero(x)` for every floating-point comparison (threshold ≈ 1e-12).
- Return `null` for empty intersection results — never `List.of()`.
- `List<T>` as declared type; `ArrayList` when building dynamically; `List.of(...)` for a known fixed result.
- `foreach` is the only loop form allowed inside `Geometries.findIntersections`; no explicit `Iterator`.
- JavaDoc on every class, field, and method (all access levels, including `private`).

---

## Test conventions

- Test classes are **package-private** (no `public` modifier).
- Named constants for all magic numbers and error strings.
- Each test method is divided into sections:
  ```java
  // ============ Equivalence Partitions Tests ==============
  // =============== Boundary Values Tests ==================
  ```
- Integration tests in `CameraIntegrationTests` count **total intersections across all 9 pixels** of a 3×3 grid and compare to an analytically computed expected value. There is a shared `countIntersections(Camera, Intersectable)` helper to avoid loop duplication.
- Camera rotation tests must be **indirect** — verify via `constructRay(...)` output, not via getters on internal vectors.

---

## Submission tags

| Stage | Tag |
|-------|-----|
| 3     | `PR03` |
| 4     | `PR04` |
