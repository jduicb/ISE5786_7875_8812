# Repository Constraints & Design Principles

This reference expands on the quick-start material. Read when you're ready to dive deep.

## 1. Package Structure (Don't Reorganize)

Current layout you must preserve:

```
src/
├── primitives/
│   ├── Point.java
│   ├── Vector.java
│   └── Ray.java
└── geometries/
    ├── api/
    │   ├── Intersectable.java
    │   └── Geometry.java
    ├── impl/
    │   ├── Geometries.java
    │   ├── Sphere.java
    │   ├── Plane.java
    │   └── Triangle.java
    └── renderer/  ← Stage 4 target
        └── Camera.java  (new)

unittests/
├── primitives/
│   ├── PointTests.java
│   ├── VectorTests.java
│   └── RayTests.java
├── geometries/
│   ├── impl/
│   │   ├── SphereTests.java
│   │   ├── PlaneTests.java
│   │   └── TriangleTests.java
│   └── ...
└── renderer/  ← Stage 4 target
    ├── CameraTests.java  (new)
    └── CameraIntegrationTests.java  (optional)
```

Create `src/renderer` if it doesn't exist. Do not move existing files.

## 2. Immutability & Zero Vector Constraints

### Point
- `public final class Point`
- Stores final `double x, y, z`
- Exposes operations:
  - `subtract(Point)` → `Vector`
  - `add(Vector)` → `Point`
  - `distance(Point)` → `double`
  - `distanceSquared(Point)` → `double`

### Vector
- `public final class Vector extends Point`
- Also stores final coordinates (inherited)
- **Constructor forbids zero vector:** `Vector(Double3)` throws if magnitude = 0
- Exposes operations:
  - `scale(double t)` → `Vector` (but not zero!)
  - `normalize()` → `Vector` with length = 1
  - `crossProduct(Vector)` → `Vector`
  - `dotProduct(Vector)` → `double`
  - `length()` → `double`

### Critical Implication for Camera Code
If you compute `vRight.scale(xJ)` where `xJ = 0`, you **will crash** because `scale(0)` produces the zero vector, which Vector forbids.

**Solution:** Guard zero coefficients explicitly:
```java
Vector offset = Vector.ZERO;  // or start with zero point
if (xJ != 0) {
    offset = offset.add(vRight.scale(xJ));
}
if (yI != 0) {
    offset = offset.add(vUp.scale(yI));
}
```

Or compute carefully to avoid zero scale:
```java
// Build the offset by components
Vector rightComponent = (xJ != 0) ? vRight.scale(xJ) : new Vector(0, 0, 0);  // NO! Crashes
```

Better approach: accumulate in a Point:
```java
Point pPixel = pCenter;
if (xJ != 0) {
    pPixel = pPixel.add(vRight.scale(xJ));
}
if (yI != 0) {
    pPixel = pPixel.add(vUp.scale(yI));
}
```

### Ray
- `public final class Ray`
- Stores final `Point p0` (head)
- Stores final `Vector d` (direction, **always normalized**, length = 1)
- Constructor automatically normalizes direction: `Ray(Point p0, Vector d)` normalizes `d`
- Do not call `normalize()` again; it's already done

## 3. Intersection API (Stage 3 Simple)

```java
public interface Intersectable {
    List<Point> findIntersections(Ray ray);
}
```

That's it. Returns raw `Point` objects, not `Intersection` objects.

`Geometries` aggregates results:
```java
public class Geometries implements Intersectable {
    private List<Geometry> geometries;
    
    @Override
    public List<Point> findIntersections(Ray ray) {
        List<Point> result = new LinkedList<>();
        for (Geometry geo : geometries) {
            result.addAll(geo.findIntersections(ray));
        }
        return result;
    }
}
```

**Don't refactor this yet.** Stage 4 uses `List<Point>` as-is. Stage 9+ may introduce `Intersection` objects, but that's not your concern.

## 4. Test Style to Imitate

All repo tests follow this pattern:

```java
package unittests.renderer;  // package-private is fine

class CameraTests {
    private static final String ERROR_MESSAGE = "...";
    private static final double DELTA = 1e-10;
    
    /**
     * Default constructor (JavaDoc placeholder for generator)
     */
    CameraTests() {}
    
    // ============ Equivalence Partitions Tests ==============
    
    @Test
    void testValidBuild() {
        // Arrange: configure builder
        Camera camera = new Camera.Builder()
            .setLocation(new Point(...))
            .setDirection(new Vector(...), new Vector(...))
            .setVpSize(3, 4)
            .setVpDistance(10)
            .setImageSize(600, 600)
            .build();
        
        // Act: do something
        Ray ray = camera.constructRay(300, 300);
        
        // Assert: check result
        assertNotNull(ray);
    }
    
    @Test
    void testMissingLocationThrows() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Camera.Builder()
                .setDirection(new Vector(...), new Vector(...))
                .setVpSize(3, 4)
                .setVpDistance(10)
                .setImageSize(600, 600)
                .build(),
            ERROR_MESSAGE
        );
    }
    
    // =============== Boundary Values Tests ==================
    
    @Test
    void testZeroWidthThrows() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Camera.Builder()
                .setLocation(new Point(...))
                .setDirection(new Vector(...), new Vector(...))
                .setVpSize(0, 4)  // ← boundary: zero width
                .setVpDistance(10)
                .setImageSize(600, 600)
                .build()
        );
    }
}
```

**Key patterns:**
- Package-private class
- Named constants for messages and deltas
- Explicit EP (Equivalence Partition) and BV (Boundary Value) sections
- `assertThrows` for exceptions
- Small, focused test methods
- Clear Arrange/Act/Assert flow

## 5. Geometries You'll Integrate With

These already exist and pass their own tests. **Don't modify them unless Stage 4 compatibility absolutely requires it.**

### Sphere
```java
public class Sphere extends Geometry {
    public Sphere(Point center, double radius) { ... }
    @Override
    public List<Point> findIntersections(Ray ray) { ... }
}
```

### Plane
```java
public class Plane extends Geometry {
    public Plane(Point p0, Vector normal) { ... }
    @Override
    public List<Point> findIntersections(Ray ray) { ... }
}
```

### Triangle
```java
public class Triangle extends Geometry {
    public Triangle(Point p0, Point p1, Point p2) { ... }
    @Override
    public List<Point> findIntersections(Ray ray) { ... }
}
```

All three implement `Intersectable` via `Geometry`, so you can shoot rays at them and collect intersection points.

## 6. If Staff Supplied CameraTests

This is critical: **match their API exactly.**

If `unittests/renderer/CameraTests.java` already exists (provided by course staff):
1. Open it
2. Note the exact method signatures for:
   - `setLocation(...)`
   - `setDirection(...)`  (overload count and parameter types)
   - `setVpSize(...)`
   - `setVpDistance(...)`
   - `setImageSize(...)`
   - `build()`
   - `constructRay(...)`
3. Implement Camera + Builder to match their test expectations **exactly**
4. Do not rename, reorder, or add parameters
5. If their test calls `new Camera(...)` directly, expose a public constructor; if they use `Builder`, use Builder

The tests are the contract. Your implementation must satisfy them.

## 7. Coordinate System & Camera Orientation

Standard right-handed coordinate system:
- **vTo** points from camera toward scene (into the view plane)
- **vUp** points upward in the view plane
- **vRight** = vTo × vUp, points rightward
- **p0** is the camera location (observer's eye)

View plane is perpendicular to vTo, at distance `distance` ahead of p0.

Pixel (column, row) maps to view-plane coordinates:
- Row 0 is the **top** of the image
- Row (nY-1) is the **bottom**
- Column 0 is the **left**
- Column (nX-1) is the **right**

Pixel center formula:
```
xJ = (column - (nX-1) / 2.0) * pixelWidth   // positive right
yI = ((nY-1) / 2.0 - row) * pixelHeight     // positive up
```

Then:
```
pPixel = pCenter + vRight * xJ + vUp * yI
ray = Ray(p0, pPixel - p0)
```

---

**End of Repository Constraints Reference**
