# Stage 4 Pitfalls & Troubleshooting

This reference covers mistakes to avoid and how to recover if something goes wrong.

## 1. Zero Vector Trap

### The Problem
`Vector` forbids zero vectors. If you do this:

```java
Vector offset = vRight.scale(0);  // CRASHES! scale(0) → zero vector
```

You get an exception during ray construction.

### The Symptom
```
IllegalArgumentException: Vector cannot be zero
```

### The Fix
Guard coefficients **before** scaling:

```java
Vector offset = new Vector(0, 0, 0);  // NO! This also crashes.

// Instead:
Vector offset = Vector.ZERO;  // If ZERO exists
// OR compute as Point, not Vector:

Point pPixel = pCenter;
if (xJ != 0) {
    pPixel = pPixel.add(vRight.scale(xJ));
}
if (yI != 0) {
    pPixel = pPixel.add(vUp.scale(yI));
}
```

### Prevention
- In `constructRay`, always check `xJ != 0` and `yI != 0` before calling `scale`
- Consider precomputing pixel sizes in `build()` to avoid zero scales
- Add unit tests specifically for center pixel (xJ=0, yI=0)

---

## 2. Signature Drift from Official Tests

### The Problem
Staff provided `CameraTests.java`, but you changed the method signatures:

```java
// Official test expects:
camera.constructRay(int column, int row)

// You implemented:
camera.constructRay(double xJ, double yI)  // WRONG signature
```

### The Symptom
Tests don't compile or fail with "method not found".

### The Fix
1. Open the supplied `CameraTests.java`
2. Match your implementation **exactly** to what they expect
3. If doubt: ask or re-read the test file

### Prevention
- Before you code, read `CameraTests.java` line-by-line
- Extract all method signatures
- Implement to match those signatures **exactly**
- Don't rename, reorder parameters, or change return types

---

## 3. Orthogonality Failures

### The Problem
Builder accepts non-orthogonal vTo and vUp:

```java
Vector vTo = new Vector(1, 0, 0);
Vector vUp = new Vector(1, 1, 0);  // NOT orthogonal to vTo!
camera = builder.setDirection(vTo, vUp).build();
```

Result: incorrect rays, weird view distortion.

### The Symptom
Rays don't point where you expect. Integration tests show wrong intersection counts.

### The Fix
In `build()`, validate orthogonality:

```java
double dot = vTo.normalize().dotProduct(vUp.normalize());
if (Math.abs(dot) > EPSILON) {
    throw new IllegalArgumentException("vTo and vUp must be orthogonal");
}
```

Then compute `vRight = vTo.crossProduct(vUp).normalize()`.

### Prevention
- Unit test each `setDirection` overload with both legal and illegal pairs
- Test boundary: nearly orthogonal (dot ≈ epsilon)
- Test clear failures: parallel vectors

---

## 4. Row/Column Confusion

### The Problem
Pixel coordinates are backwards:

```java
// WRONG: treating row as horizontal
xJ = (row - (nY-1) / 2.0) * pixelWidth;
yI = (column - (nX-1) / 2.0) * pixelHeight;
```

Result: image is transposed or mirrored.

### The Symptom
Integration tests expect 5 intersections but get 3. Visual inspection (if you add image output later) shows scrambled image.

### The Fix
Standard convention:
- **column** → horizontal axis (left-right) → vRight
- **row** → vertical axis (top-bottom, inverted) → -vUp
- Row 0 is top; row (nY-1) is bottom

```java
int column = ...;  // 0 to nX-1, left to right
int row = ...;     // 0 to nY-1, top to bottom

double xJ = (column - (nX - 1) / 2.0) * pixelWidth;    // positive right
double yI = ((nY - 1) / 2.0 - row) * pixelHeight;      // positive up
```

### Prevention
- Write out the coordinate system on paper before coding
- Unit test specific pixels: (0, 0), (nX-1, nY-1), center
- Compare against expected ray directions for each pixel

---

## 5. View-Plane Center Calculation

### The Problem
pCenter is wrong:

```java
// WRONG: forgot to normalize vTo
Point pCenter = p0.add(vTo.scale(distance));

// WRONG: vTo is already normalized, but you scaled it wrong
Vector vToNorm = vTo.normalize().normalize();  // redundant
```

Result: all rays are off by a constant offset.

### The Symptom
Integration tests show intersections, but in wrong locations. All rays seem shifted.

### The Fix
```java
// Correct (vTo should already be normalized from build())
Vector vToNorm = vTo.normalize();  // do it once
Point pCenter = p0.add(vToNorm.scale(distance));
```

Or in `build()`, normalize once and store:
```java
this.vTo = vTo.normalize();  // store normalized
// Later in constructRay:
Point pCenter = p0.add(vTo.scale(distance));  // vTo is already normalized
```

### Prevention
- Check Ray constructor: it normalizes direction automatically
- If you normalize vTo in Builder, don't normalize again in constructRay
- Unit test: verify pCenter is at the right location (distance ahead of p0)

---

## 6. Incomplete Validation in build()

### The Problem
Setters do some checks, but `build()` is missing critical validations:

```java
public Camera build() {
    // No validation! Just return.
    return new Camera(this);
}
```

Result: invalid cameras are constructed, tests fail mysteriously.

### The Symptom
Invalid configurations pass `build()` without error. Tests crash inside `constructRay`.

### The Fix
Move **all** validation to `build()`, even if setters also check:

```java
public Camera build() {
    // Check all required fields exist
    if (p0 == null) throw new IllegalArgumentException("Location not set");
    if (vTo == null || vUp == null) throw new IllegalArgumentException("Direction not set");
    
    // Check numeric ranges
    if (width <= 0) throw new IllegalArgumentException("Width must be positive");
    if (height <= 0) throw new IllegalArgumentException("Height must be positive");
    if (distance <= 0) throw new IllegalArgumentException("Distance must be positive");
    if (nX <= 0 || nY <= 0) throw new IllegalArgumentException("Resolution must be positive");
    
    // Check orthogonality
    double dot = vTo.normalize().dotProduct(vUp.normalize());
    if (Math.abs(dot) > 1e-10) throw new IllegalArgumentException("vTo and vUp not orthogonal");
    
    // Compute derived fields
    Vector vRight = vTo.crossProduct(vUp).normalize();
    Point pCenter = p0.add(vTo.normalize().scale(distance));
    double pixelWidth = width / nX;
    double pixelHeight = height / nY;
    
    // Return new Camera
    return new Camera(p0, vTo, vUp, vRight, width, height, distance, nX, nY, pCenter, pixelWidth, pixelHeight);
}
```

### Prevention
- Unit test every invalid configuration:
  - Missing location
  - Missing direction
  - Zero/negative width, height, distance
  - Non-orthogonal vTo/vUp
  - Mismatched resolution
- Each should throw with a clear message

---

## 7. Signature Mismatch with setDirection Overloads

### The Problem
Official test expects `setDirection(Point target, Vector vUp)`, but you only implemented `setDirection(Vector vTo, Vector vUp)`:

```java
// Test calls this:
builder.setDirection(new Point(1, 2, 3), new Vector(0, 1, 0));

// You only have:
public Builder setDirection(Vector vTo, Vector vUp) { ... }
```

### The Symptom
Compilation error: "no method found".

### The Fix
Check official tests and implement **all** required overloads:

```java
public Builder setDirection(Vector vTo, Vector vUp) {
    this.vTo = vTo;
    this.vUp = vUp;
    return this;
}

public Builder setDirection(Point target, Vector vUp) {
    this.vTo = target.subtract(p0).normalize();  // point subtraction → vector
    this.vUp = vUp;
    return this;
}
```

### Prevention
- Before coding, list all method signatures from official `CameraTests.java`
- Implement each one
- Test each overload independently in unit tests

---

## 8. Mutation After Build

### The Problem
Camera has public setters; users can mutate it after construction:

```java
public final class Camera {
    public Point p0;  // public, mutable reference!
    public void setLocation(Point p0) { this.p0 = p0; }  // bad!
}

// Usage:
camera.setLocation(new Point(0, 0, 0));  // changes after build!
```

Result: unpredictable behavior, hard to debug.

### The Fix
Make Camera truly immutable:

```java
public final class Camera {
    private final Point p0;
    // No public setters!
    // No public mutator methods!
    // All state passed through Builder, then final after build()
}
```

### Prevention
- Make all Camera fields `private final`
- No setters
- No public mutator methods
- All construction via Builder
- Builder is mutable; Camera is immutable after `build()`

---

## 9. Breaking Existing Geometry Tests

### The Problem
You modified `Ray` or `Intersectable` to support Camera, and now existing geometry tests fail:

```
SphereTests: FAIL
PlaneTests: FAIL
```

### The Symptom
Changes to primitives or geometry API break unrelated tests.

### The Fix
Don't modify existing code unless absolutely necessary. If you must:

1. Run existing test suite **before** changes
2. Make minimal changes only (e.g., add one parameter, preserve defaults)
3. Run tests **after**
4. If still broken, revert and find another approach

Better: work only with Camera. Don't touch Ray, Point, Vector, or Geometry unless a tiny compatibility fix is required.

### Prevention
- Don't reorganize or refactor existing code
- Keep changes Stage 4 isolated in `src/renderer/`
- Test independently before integrating

---

## 10. Incorrect Integration Test Setup

### The Problem
Integration test is set up wrong:

```java
@Test
void testCameraSphereShoots() {
    Camera camera = new Camera.Builder()
        .setLocation(new Point(0, 0, 10))
        .setDirection(new Point(0, 0, -1), new Vector(0, 1, 0))
        .setVpSize(2, 2)
        .setVpDistance(5)
        .setImageSize(2, 2)
        .build();
    
    Sphere sphere = new Sphere(new Point(0, 0, -10), 5);  // 20 units away!
    
    // Shoot 4 rays (2x2 grid)
    int totalIntersections = 0;
    for (int row = 0; row < 2; row++) {
        for (int col = 0; col < 2; col++) {
            Ray ray = camera.constructRay(col, row);
            List<Point> hits = sphere.findIntersections(ray);
            totalIntersections += hits.size();
        }
    }
    
    assertEquals(4, totalIntersections);  // But sphere is 20 units away! No hits!
}
```

Result: test asserts 4 intersections but gets 0.

### The Fix
Place geometry close enough to actually intersect:

```java
@Test
void testCameraSphereShoots() {
    // Camera at origin, looking down -z axis
    Camera camera = new Camera.Builder()
        .setLocation(new Point(0, 0, 0))
        .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
        .setVpSize(4, 4)
        .setVpDistance(5)
        .setImageSize(2, 2)
        .build();
    
    // Sphere centered 5 units away, radius large enough for all rays to hit
    Sphere sphere = new Sphere(new Point(0, 0, -5), 3);
    
    int totalIntersections = 0;
    for (int row = 0; row < 2; row++) {
        for (int col = 0; col < 2; col++) {
            Ray ray = camera.constructRay(col, row);
            List<Point> hits = sphere.findIntersections(ray);
            totalIntersections += hits.size();
        }
    }
    
    // All 4 rays should hit the sphere (2 intersections each = 8 total)
    assertEquals(8, totalIntersections);
}
```

### Prevention
- Sketch the camera + scene on paper before coding
- Verify geometry is in front of camera
- Verify view plane actually "sees" the geometry
- Start with simple 2×2 grids before larger tests
- Check distances with paper calculations first

---

## Quick Checklist

Before you declare Stage 4 done:

- [ ] Camera class exists in `src/renderer`
- [ ] Builder exists with chaining API
- [ ] `build()` validates all inputs
- [ ] `constructRay(int col, int row)` works for center, corners, sides
- [ ] Zero-vector trap is guarded (xJ=0, yI=0 cases)
- [ ] Orthogonality is enforced
- [ ] Unit tests cover build validation
- [ ] Unit tests cover ray construction
- [ ] Integration tests pass with Sphere, Plane, Triangle
- [ ] Existing geometry tests still pass
- [ ] No Stage 5+ code leaked in
- [ ] Code matches repo style and immutability

---

**End of Pitfalls & Troubleshooting**
