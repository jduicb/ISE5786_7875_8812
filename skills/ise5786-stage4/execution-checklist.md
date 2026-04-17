# Stage 4 Execution Checklist

Use this checklist to track your progress through Stage 4 implementation.

---

## Phase 1: Preparation & Analysis

- [ ] Read `src/primitives/Point.java` — understand immutable design, operations
- [ ] Read `src/primitives/Vector.java` — note zero-vector prohibition
- [ ] Read `src/primitives/Ray.java` — verify direction normalization
- [ ] Read `src/geometries/api/Intersectable.java` — understand `findIntersections` signature
- [ ] Read `src/geometries/api/Geometry.java` — base class structure
- [ ] Read representative tests (`unittests/primitives/` or `unittests/geometries/impl/`) — learn test style
- [ ] Check for `unittests/renderer/CameraTests.java` (official tests if provided)
  - [ ] If exists, extract all method signatures
  - [ ] If exists, note exact API expectations (parameters, return types, exception types)
- [ ] Create or verify `src/renderer` package exists
- [ ] Check whether `setDirection(Vector vTo, Vector vUp)` is needed
- [ ] Check whether `setDirection(Point target, Vector vUp)` is needed
- [ ] Verify `constructRay(int column, int row)` signature with official tests

---

## Phase 2: Camera Implementation

### 2a. Camera Class Structure

- [ ] Create `src/renderer/Camera.java`
- [ ] Declare `public final class Camera`
- [ ] Add private final fields:
  - [ ] `Point p0` (location)
  - [ ] `Vector vTo, vUp, vRight` (orientation, normalized)
  - [ ] `double width, height` (view-plane dimensions)
  - [ ] `double distance` (view-plane distance)
  - [ ] `int nX, nY` (resolution)
  - [ ] Optionally: `Point pCenter` (precomputed)
  - [ ] Optionally: `double pixelWidth, pixelHeight` (precomputed)
- [ ] Add private constructor `Camera(Builder builder)` that copies builder state
- [ ] Add static factory: `public static Builder getBuilder()`

### 2b. Builder Inner Class

- [ ] Declare `public static class Builder`
- [ ] Add mutable fields (mirror Camera's but non-final):
  - [ ] `Point p0`
  - [ ] `Vector vTo, vUp`
  - [ ] `double width, height, distance`
  - [ ] `int nX, nY`
- [ ] Implement `setLocation(Point p0)` with `return this`
- [ ] Implement required `setDirection` overloads:
  - [ ] `setDirection(Vector vTo, Vector vUp)` with `return this`
  - [ ] `setDirection(Point target, Vector vUp)` with `return this` (if official tests require)
- [ ] Implement `setVpSize(double width, double height)` with `return this`
- [ ] Implement `setVpDistance(double distance)` with `return this`
- [ ] Implement `setImageSize(int nX, int nY)` with `return this`

### 2c. Builder.build() Validation & Computation

- [ ] Implement `public Camera build()`
- [ ] Validate all required fields are set:
  - [ ] p0 != null
  - [ ] vTo != null, vUp != null
  - [ ] All numeric fields > 0 (width, height, distance, nX, nY)
- [ ] Validate orthogonality (if required by API):
  - [ ] `Math.abs(vTo.normalize().dotProduct(vUp.normalize())) < EPSILON`
- [ ] Compute derived fields:
  - [ ] Normalize `vTo` and `vUp`
  - [ ] Compute `vRight = vTo.crossProduct(vUp).normalize()`
  - [ ] Optionally precompute `pCenter = p0.add(vTo.scale(distance))`
  - [ ] Optionally precompute `pixelWidth = width / nX`, `pixelHeight = height / nY`
- [ ] Return `new Camera(this)` with all fields

---

## Phase 3: Ray Construction

### 3a. constructRay Method

- [ ] Implement `public Ray constructRay(int column, int row)`
- [ ] Compute view-plane center if not precomputed:
  ```java
  Point pCenter = p0.add(vTo.scale(distance));
  ```
- [ ] Compute pixel dimensions if not precomputed:
  ```java
  double pixelWidth = width / nX;
  double pixelHeight = height / nY;
  ```
- [ ] Compute pixel offsets:
  ```java
  double xJ = (column - (nX - 1) / 2.0) * pixelWidth;
  double yI = ((nY - 1) / 2.0 - row) * pixelHeight;
  ```
- [ ] Guard zero-vector trap:
  - [ ] `if (xJ != 0)` before adding `vRight.scale(xJ)`
  - [ ] `if (yI != 0)` before adding `vUp.scale(yI)`
- [ ] Build pixel point:
  ```java
  Point pPixel = pCenter;
  if (xJ != 0) pPixel = pPixel.add(vRight.scale(xJ));
  if (yI != 0) pPixel = pPixel.add(vUp.scale(yI));
  ```
- [ ] Return ray:
  ```java
  return new Ray(p0, pPixel.subtract(p0));
  ```

### 3b. Test constructRay Locally

- [ ] Manual walk-through: center pixel (nX/2, nY/2)
  - Expected: xJ ≈ 0, yI ≈ 0, ray direction ≈ vTo
- [ ] Manual walk-through: corner pixel (0, 0)
  - Expected: xJ < 0, yI > 0, ray direction ≈ vTo - vRight/2 + vUp/2
- [ ] Manual walk-through: side pixel (column=0, row=nY/2)
  - Expected: xJ < 0, yI ≈ 0

---

## Phase 4: Unit Tests — Build Validation

- [ ] Create `unittests/renderer/CameraTests.java`
- [ ] Add package-private class: `class CameraTests { }`
- [ ] Add default constructor with JavaDoc comment (if repo style uses it)
- [ ] Add named constants:
  - [ ] `ERROR_*` strings for all error cases
  - [ ] `DELTA` for floating-point tolerance
  - [ ] `LOCATION`, `DIRECTION`, `SIZE`, `DISTANCE` test values

### 4a. Equivalence Partition Tests

- [ ] `testValidBuild()` — configure all required fields, build succeeds
- [ ] `testMissingLocationThrows()` — build without location
- [ ] `testMissingDirectionThrows()` — build without direction
- [ ] `testMissingVpSizeThrows()` — build without view-plane size
- [ ] `testMissingVpDistanceThrows()` — build without distance
- [ ] `testMissingImageSizeThrows()` — build without resolution
- [ ] `testSetDirectionVectors()` — `setDirection(Vector, Vector)` works
- [ ] `testSetDirectionPointTarget()` — `setDirection(Point, Vector)` works (if applicable)
- [ ] `testChaining()` — builder returns `this` for chaining

### 4b. Boundary Value Tests

- [ ] `testZeroWidthThrows()` — width = 0 fails
- [ ] `testNegativeWidthThrows()` — width < 0 fails
- [ ] `testZeroHeightThrows()` — height = 0 fails
- [ ] `testNegativeHeightThrows()` — height < 0 fails
- [ ] `testZeroDistanceThrows()` — distance = 0 fails
- [ ] `testNegativeDistanceThrows()` — distance < 0 fails
- [ ] `testZeroResolutionXThrows()` — nX = 0 fails
- [ ] `testNegativeResolutionXThrows()` — nX < 0 fails
- [ ] `testZeroResolutionYThrows()` — nY = 0 fails
- [ ] `testNegativeResolutionYThrows()` — nY < 0 fails
- [ ] `testNonOrthogonalDirectionThrows()` — vTo ⊥ vUp enforcement (if required)

### 4c. Run Tests & Fix

- [ ] All build tests pass
- [ ] All exception messages are clear
- [ ] No crashes in constructRay due to zero vectors

---

## Phase 5: Unit Tests — Ray Construction

### 5a. 3×3 View Plane Tests

- [ ] Setup: 3×3 view plane, 6×6 resolution, camera looking in standard direction
- [ ] `testConstructRayCenter()` — pixel (3, 3) (center)
  - [ ] Verify ray direction is close to vTo
- [ ] `testConstructRayCornersTopLeft()` — pixel (0, 0)
  - [ ] Verify ray direction has negative vRight, positive vUp components
- [ ] `testConstructRayCornersTopRight()` — pixel (5, 0)
  - [ ] Verify ray direction has positive vRight, positive vUp components
- [ ] `testConstructRayCornersBottomLeft()` — pixel (0, 5)
  - [ ] Verify ray direction has negative vRight, negative vUp components
- [ ] `testConstructRayCornersBottomRight()` — pixel (5, 5)
  - [ ] Verify ray direction has positive vRight, negative vUp components

### 5b. 4×4 View Plane Tests

- [ ] Setup: 4×4 view plane, 8×8 resolution
- [ ] `testConstructRaySmallGrid()` — verify 4 corner pixels have expected offsets
- [ ] `testConstructRayEdgePixels()` — verify pixels at edges are correct

### 5c. Run Tests & Fix

- [ ] All ray construction tests pass
- [ ] Ray head is always p0
- [ ] Ray direction varies correctly with pixel position
- [ ] No zero-vector exceptions

---

## Phase 6: Integration Tests (Optional but Recommended)

### 6a. Setup Test Class

- [ ] Create `unittests/renderer/CameraIntegrationTests.java`
- [ ] Package-private class: `class CameraIntegrationTests { }`
- [ ] Add setup method to create camera and geometries

### 6b. Camera + Sphere Tests

- [ ] `testCameraShootsSphere()` — 3×3 grid through small sphere
  - [ ] Count total intersection points
  - [ ] Assert expected count (e.g., 8 if all rays hit sphere twice)
- [ ] `testCameraSphereMisses()` — camera looking away from sphere
  - [ ] Assert zero intersections

### 6c. Camera + Plane Tests

- [ ] `testCameraShootsPlane()` — 3×3 grid through plane
  - [ ] Assert all 9 rays hit plane exactly once
- [ ] `testCameraPlaneParallel()` — camera parallel to plane
  - [ ] Assert zero intersections

### 6d. Camera + Triangle Tests

- [ ] `testCameraShootsTriangle()` — 3×3 grid through triangle
  - [ ] Center rays hit, edge rays may or may not
  - [ ] Count intersection points, verify expected
- [ ] `testCameraTriangleEdgeMiss()` — rays miss triangle
  - [ ] Assert correct miss count

### 6e. Run Tests & Fix

- [ ] All integration tests pass
- [ ] Existing geometry tests (Sphere, Plane, Triangle) still pass

---

## Phase 7: Final Validation

- [ ] All unit tests pass (build validation)
- [ ] All ray construction tests pass
- [ ] All integration tests pass (if written)
- [ ] Existing geometry tests still pass (no regressions)
- [ ] Code follows repo style:
  - [ ] Naming consistent with Point, Vector, Ray
  - [ ] Javadoc comments present
  - [ ] Package-private test classes
  - [ ] Clear EP / BV test sections
- [ ] No Stage 5+ code introduced (Scene, Lights, RayTracer, etc.)
- [ ] Camera is effectively immutable after build
- [ ] Builder follows chaining pattern
- [ ] Zero-vector guard is in place
- [ ] Comments clarify row/column conventions

---

## Phase 8: Code Review Checklist

Before declaring done, review your code:

### Camera Class
- [ ] All fields are `private final`
- [ ] Constructor is `private` (accessible only from Builder)
- [ ] `getBuilder()` is `public static`
- [ ] `constructRay` signature matches official tests exactly
- [ ] No public setters or mutators

### Builder Class
- [ ] All fields are `private` (non-final, mutable)
- [ ] All setters return `this`
- [ ] `build()` does all validation
- [ ] `build()` computes all derived fields
- [ ] `build()` returns new Camera

### Ray Construction
- [ ] xJ and yI computation matches expected coordinates
- [ ] Zero-vector guards are in place
- [ ] Ray direction is computed as `pPixel.subtract(p0)`
- [ ] Comments explain row/column conventions

### Tests
- [ ] Test class is package-private
- [ ] Named constants for error messages
- [ ] EP and BV sections clearly separated
- [ ] Each test has Arrange/Act/Assert flow
- [ ] Edge cases covered (zero, negative, orthogonality)

---

## Sign-Off

Once all boxes are checked:

- ✅ Stage 4 is **complete and ready for submission**

---

**End of Execution Checklist**
