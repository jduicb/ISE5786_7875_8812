---
name: ISE5786 Stage 4 Camera/Builder
description: Implement Stage 4 (Camera and Builder pattern) for the ISE5786 graphics mini-project. Use this skill whenever working on the Camera class, Builder pattern, view-plane pixel-to-ray construction, or Stage 4 tests in the `jduicb/ISE5786_7875_8812` repository. Also use for debugging Stage 4 failures, validating camera construction, or integrating camera rays with existing geometry intersections. This skill assumes the codebase already has primitives (Point, Vector, Ray) and intersection logic, and the task is to add camera foundation without later rendering concerns.
---

# ISE5786 Stage 4 Camera/Builder Implementation

## Quick Start

You're implementing **Stage 4** of the ISE5786 graphics mini-project in `jduicb/ISE5786_7875_8812`.

**Goal:** Add camera foundation that supports this pipeline:
```
Camera → View Plane pixel → Ray → existing geometry intersections
```

**Deliverables:**
- `Camera` class (immutable value-like object)
- internal `Builder` with chaining API
- `constructRay(...)` method
- unit tests (build + ray construction)
- integration tests with `Sphere`, `Plane`, `Triangle`

**Key constraint:** Stage 4 only. No Scene, ImageWriter, RayTracer, lights, or rendering yet.

---

## Before You Code: Inspect the Repository

Read these files first to understand the existing design:

**Primitives (immutable style):**
- `src/primitives/Point.java` — final coordinates, operations like `subtract`, `add`, `distance`
- `src/primitives/Vector.java` — final, extends Point, forbids zero vector
- `src/primitives/Ray.java` — final, stores head + normalized direction

**Geometry API & Implementation:**
- `src/geometries/api/Intersectable.java` — `findIntersections(Ray)` returns `List<Point>`
- `src/geometries/api/Geometry.java` — base for all geometries
- `src/geometries/impl/Geometries.java` — aggregates multiple geometries
- `src/geometries/impl/Sphere.java`, `Plane.java`, `Triangle.java` — concrete shapes

**Test style (learn the patterns):**
- Any test under `unittests/primitives/` or `unittests/geometries/impl/`

**Critical design facts to respect:**
1. **Zero vector is forbidden** — `Vector(Double3)` throws on zero, so `scale(0)` is dangerous
2. **Ray normalizes direction automatically** — don't duplicate normalization
3. **Intersections API is Stage 3 simple** — `List<Point>`, no `Intersection` objects yet
4. **Immutable style everywhere** — final fields, no setters after construction
5. **Package layout matters** — don't reorganize

---

## Implementation Strategy

Follow this order **strictly**.

### 1. Create the Camera Package
If `src/renderer` doesn't exist, create it. Otherwise reuse.
Do not move existing files.

### 2. Implement Camera (Immutable Value Object)

**Shape:**
```java
public final class Camera {
    private final Point p0;  // location
    private final Vector vTo, vUp, vRight;  // orientation (normalized)
    private final double width, height;  // view-plane dimensions
    private final double distance;  // view-plane distance
    private final int nX, nY;  // resolution
    // optionally: precomputed pCenter, pixel sizes
    
    // Constructor is private; use Builder instead
    private Camera(Builder builder) { ... }
    
    public static Builder getBuilder() { return new Builder(); }
    
    public Ray constructRay(int column, int row) { ... }
}
```

**Rules:**
- Store only Stage 4 data
- Precompute derived fields in `build()` to keep `constructRay` fast
- Final fields everywhere
- Never allow zero vectors or invalid state

### 3. Implement Builder (Mutable Accumulator)

**Shape:**
```java
public static class Builder {
    private Point p0;
    private Vector vTo, vUp;
    private double width, height, distance;
    private int nX, nY;
    
    // Chaining setters
    public Builder setLocation(Point p0) { this.p0 = p0; return this; }
    public Builder setDirection(Vector vTo, Vector vUp) { ... return this; }
    public Builder setDirection(Point target, Vector vUp) { ... return this; }
    public Builder setVpSize(double width, double height) { ... return this; }
    public Builder setVpDistance(double distance) { ... return this; }
    public Builder setImageSize(int nX, int nY) { ... return this; }
    
    public Camera build() {
        // Validate everything
        // Compute vRight, pCenter, pixel sizes
        // Return new Camera(this)
    }
}
```

**Rules:**
- Accumulate state gradually
- `build()` is the **only** validation gate
- Re-check completeness, legal values, orthogonality in `build()`
- Compute all derived data there

### 4. Direction Setup (Respect Official Tests)

Check if course staff provided `CameraTests`. If yes, match their signature exactly.

**If no official test, prefer these overloads:**
```java
public Builder setDirection(Vector vTo, Vector vUp) { ... }
public Builder setDirection(Point target, Vector vUp) { ... }
```

**Implementation rules:**
- Normalize `vTo` and `vUp`
- Enforce orthogonality: `vTo · vUp = 0`
- Compute `vRight = vTo.crossProduct(vUp).normalize()`
- Never allow zero vectors

### 5. Implement constructRay(int column, int row)

**Core geometric logic:**
```
1. Compute view-plane center: pCenter = p0 + vTo * distance
2. Compute pixel size: pW = width / nX, pH = height / nY
3. For pixel (column, row):
   - xJ = (column - (nX-1) / 2.0) * pW  // horiz offset
   - yI = (nY-1) / 2.0 - row) * pH      // vert offset
   - Build point: pPixel = pCenter + vRight * xJ + vUp * yI
4. Return Ray(p0, pPixel - p0)
```

**Critical rule for this repository:**
- **Never call `scale(0)` blindly** — Vector forbids zero vectors
- Only add `vRight.scale(xJ)` if `xJ ≠ 0`
- Only add `vUp.scale(yI)` if `yI ≠ 0`

### 6. Unit Tests: Build Validation

Create `unittests/renderer/CameraTests.java`.

**Test structure (match repo style):**
```java
class CameraTests {
    // ============ Equivalence Partitions Tests ==============
    
    @Test
    void testValidBuild() { ... }
    
    @Test
    void testMissingLocationFails() { ... }
    
    @Test
    void testMissingDirectionFails() { ... }
    
    // =============== Boundary Values Tests ==================
    
    @Test
    void testZeroWidthFails() { ... }
    
    @Test
    void testNegativeDistanceFails() { ... }
}
```

**What to test:**
- Valid build succeeds
- Missing required fields fail
- Invalid numeric values (≤ 0) fail
- Each `setDirection(...)` overload works
- Orthogonality enforcement

### 7. Unit Tests: Ray Construction

Same test file, new section.

**Recommended coverage:**
- 3×3 view plane on 6×6 resolution: center pixel, corners, edges
- 4×4 view plane on 8×8 resolution: verify corner rays

**Example:**
```java
@Test
void testConstructRayCenter() {
    // Pixel (2,2) of 5×5 grid should give expected Ray
    Ray ray = camera.constructRay(2, 2);
    assertTrue(...);
}
```

Focus on **deterministic expected rays**. Be careful with row/column sign conventions.

### 8. Integration Tests: Geometry Intersections

Create `unittests/renderer/CameraIntegrationTests.java` (optional but recommended).

**Test scenarios:**
- Camera + Sphere: shoot rays through 3×3 view plane, count intersection points
- Camera + Plane: similar
- Camera + Triangle: similar

**Method:**
```java
@Test
void testCameraSphereShoots3Rays() {
    // Configure small camera
    // 3×3 view plane
    // For each pixel, construct ray, find intersections in sphere
    // Total intersections == expected count
    int totalIntersections = 0;
    for (int i = 0; i < 3; i++) {
        for (int j = 0; j < 3; j++) {
            Ray ray = camera.constructRay(j, i);
            List<Point> intersections = sphere.findIntersections(ray);
            totalIntersections += intersections.size();
        }
    }
    assertEquals(expectedTotal, totalIntersections);
}
```

**Must use current repo API:**
- `constructRay(...)`
- `findIntersections(Ray)` returning `List<Point>`

---

## Test-Writing Conventions (Imitate Repo Style)

- Package-private test class
- `@Test` methods with clear, descriptive names
- Named constants for error messages, test values: `ERROR_COUNT`, `ERROR_POINT`, `DELTA`
- Explicit `// ============ Equivalence Partitions Tests ==============` sections
- Explicit `// =============== Boundary Values Tests ==================` sections
- Use `assertNull`, `assertEquals`, `assertThrows`, `assertDoesNotThrow`
- Keep tests small and readable

If the repo's test style includes a default constructor JavaDoc comment, include it.

---

## Key Pitfalls to Avoid

1. **Zero vector explosions**
   - `Vector` forbids zero
   - Never do `scale(0)` then wrap as vector
   - Guard zero coefficients explicitly in `constructRay`

2. **Signature drift vs. official tests**
   - If staff supplied `CameraTests`, match their method signatures exactly
   - Don't "improve" the API away from their tests

3. **Overbuilding too early**
   - No `Scene`, `AmbientLight`, `ImageWriter`, `Renderer`, `RayTracer`
   - No `Intersection` objects, NVI pattern, acceleration structures
   - This stage uses simple `List<Point>` intersections

4. **Unnecessary mutation**
   - Repo is immutable-first
   - Prefer immutable `Camera` with mutable `Builder`
   - Not a permanently mutable camera object

5. **Breaking repo style**
   - Keep naming, Javadoc, packages, test structure aligned
   - Don't reorganize the filesystem

---

## Definition of Done

Stage 4 is complete when:
- ✅ `Camera` exists in `src/renderer` (or equivalent)
- ✅ `Builder` exists and constructs legal cameras
- ✅ Illegal configurations fail predictably in `build()`
- ✅ `constructRay(...)` works correctly for center / corner / side pixels
- ✅ Integration tests pass with `Sphere`, `Plane`, `Triangle`
- ✅ No Stage 5+ code introduced (no Scene, lights, rendering)
- ✅ Changes are minimal and fit repo architecture

---

## Repo-Specific Files to Check Before Starting

If any of these have changed since the skill was written, re-read them to align with current codebase:

- `src/primitives/Ray.java` — verify direction normalization contract
- `src/geometries/api/Intersectable.java` — verify `findIntersections` signature
- Any existing `CameraTests.java` supplied by course staff — **follow their API exactly**

---

## When NOT to Use This Skill

Do not use this skill for:
- Later stages (Scene, Lights, Rendering, Acceleration)
- Refactoring `Intersectable` into `Intersection` objects
- NVI or Template Method redesigns
- Performance optimization beyond Stage 4
- Broad cleanup of existing code

This skill is **Stage 4 only**.
