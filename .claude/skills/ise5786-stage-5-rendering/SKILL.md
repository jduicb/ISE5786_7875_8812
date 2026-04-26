---
name: ISE5786 Stage 5 Rendering Pipeline
description: Implement Stage 5 (full rendering pipeline) for the ISE5786 graphics mini-project. Use this skill whenever working on Stage 5 in the `jduicb/ISE5786_7875_8812` repository — including: adding Color, AmbientLight, Scene, ImageWriter, RayTracerBase, SimpleRayTracer, extending Camera with renderImage/castRay/printGrid, extending Ray with findClosestPoint, writing ImageWriterTests, or running/debugging RenderTests. Also use when the user mentions the rendering pipeline, ray tracing, scene setup, or producing the first rendered image. This skill assumes Stage 4 (Camera + Builder) is already complete and working.
---

# ISE5786 Stage 5 — Full Rendering Pipeline

> **Repository API wins over examples in this skill.**
> All code blocks below are **reference patterns only** — not mandatory signatures.
> Before editing any file, inspect existing method names, field names, constructor signatures, and tests.
> Do not rename or change public APIs unless the assignment explicitly requires it.

## Goal

Complete pipeline: `Camera → Rays → Intersections → Color → Image`

**Deliverables:**
- `primitives.Color` (provided, add to project)
- `lighting.AmbientLight` (new, immutable)
- `scene.Scene` (new, PDS)
- `renderer.ImageWriter` (provided, add to project)
- `renderer.RayTracerType` (provided, add to project)
- `renderer.RayTracerBase` (new, abstract, package-private)
- `renderer.SimpleRayTracer` (new, package-private)
- Extensions to `Camera`: `renderImage`, `castRay`, `printGrid`, Builder updates
- Extension to `Ray`: `findClosestPoint`
- Tests: `ImageWriterTests`, updated `RayTests`, `RenderTests` (provided)

---

## Before You Code: Inspect the Repository

Read these before touching anything:

```
src/primitives/Ray.java          — understand head point, direction
src/primitives/Point.java        — distanceSquared method
src/renderer/Camera.java         — current Builder structure, existing fields
src/geometries/impl/Geometries.java — findIntersections signature
unittests/renderer/RenderTests.java — DO NOT MODIFY (except colors)
```

**Critical design facts:**
1. `Color`, `ImageWriter`, `RayTracerType`, `RenderTests` are **provided** — download and add, do not rewrite
2. `Scene` fields are `public` — **no getters**
3. `RayTracerBase` and `SimpleRayTracer` are **package-private** — no `public` keyword on the class
4. `RenderTests` must not be modified except color values
5. `distanceSquared` not `distance` — for performance in `findClosestPoint`

---

## Step-by-Step Implementation Order

### 1. Add Provided Files

Download from submission box and add to project:
- `src/primitives/Color.java`
- `src/renderer/ImageWriter.java`
- `src/renderer/RayTracerType.java`
- `unittests/renderer/RenderTests.java`

Create `images/` directory at project root. Add to `.gitignore`:
```
images/
```

Remove `images/` from IDE tracking (in IntelliJ: right-click → Git → Ignore).

---

### 2. Create `lighting.AmbientLight`

New package `lighting`, new class `AmbientLight`. **Immutable.**

```java
package lighting;

import primitives.Color;

public class AmbientLight {

    public static final AmbientLight NONE = new AmbientLight(Color.BLACK);

    private final Color _intensity;

    public AmbientLight(Color intensity) {
        this._intensity = intensity;
    }

    public Color getIntensity() {
        return _intensity;
    }
}
```

**Key points:**
- `Color.BLACK` is a constant on the provided `Color` class — use it, don't construct manually
- `NONE` is initialized with `Color.BLACK`
- Immutable: `private final`, no setters

---

### 3. Create `scene.Scene`

New package `scene`, new class `Scene`. **PDS — Passive Data Structure.**

```java
package scene;

import geometries.impl.Geometries;
import lighting.AmbientLight;
import primitives.Color;

public class Scene {

    public String name;
    public Color background = Color.BLACK;
    public AmbientLight ambientLight = AmbientLight.NONE;
    public Geometries geometries = new Geometries();

    public Scene(String name) {
        this.name = name;
    }

    public Scene setBackground(Color background) {
        this.background = background;
        return this;
    }

    public Scene setAmbientLight(AmbientLight ambientLight) {
        this.ambientLight = ambientLight;
        return this;
    }

    public Scene setGeometries(Geometries geometries) {
        this.geometries = geometries;
        return this;
    }
}
```

**Key points:**
- All fields `public` — **no getters**
- Setters return `this` for method chaining
- `geometries` initialized to `new Geometries()`, never null
- No logic, no validation — pure PDS

---

### 4. Create `ImageWriterTests`

New test class `unittests/renderer/ImageWriterTests.java`.

```java
package renderer;

import org.junit.jupiter.api.Test;
import primitives.Color;

class ImageWriterTests {

    private static final int IMAGE_WIDTH = 800;
    private static final int IMAGE_HEIGHT = 500;
    private static final int GRID_SIZE = 50;
    private static final Color GRID_COLOR = new Color(255, 0, 0);     // red grid
    private static final Color BACKGROUND_COLOR = new Color(0, 0, 255); // blue background

    @Test
    void testImageWriter() {
        ImageWriter imageWriter = new ImageWriter("testGrid", IMAGE_WIDTH, IMAGE_HEIGHT);

        for (int i = 0; i < IMAGE_HEIGHT; i++) {
            for (int j = 0; j < IMAGE_WIDTH; j++) {
                imageWriter.writePixel(j, i,
                    (i % GRID_SIZE == 0 || j % GRID_SIZE == 0) ? GRID_COLOR : BACKGROUND_COLOR);
            }
        }

        imageWriter.writeToImage();
    }
}
```

**Key points:**
- All numbers as named constants — no magic numbers
- One nested loop, ternary for color selection — no code duplication
- Choose high-contrast colors
- Run test and verify `images/testGrid.png` is created

---

### 5. Extend `Ray` — `findClosestPoint`

In `Ray.java`, first add the stub (TDD step 1):

```java
public Point findClosestPoint(List<Point> points) {
    return null;
}
```

Then add tests to `RayTests.java`:

```java
// ============ Equivalence Partitions Tests ==============

@Test
void testFindClosestPointMiddle() {
    // Point in the middle of the list is closest
    Ray ray = new Ray(new Point(0, 0, 0), new Vector(1, 0, 0));
    List<Point> points = List.of(
        new Point(3, 0, 0),
        new Point(1, 0, 0),   // closest
        new Point(5, 0, 0)
    );
    assertEquals(new Point(1, 0, 0), ray.findClosestPoint(points));
}

// =============== Boundary Values Tests ==================

@Test
void testFindClosestPointNull() {
    // null list → return null
    Ray ray = new Ray(new Point(0, 0, 0), new Vector(1, 0, 0));
    assertNull(ray.findClosestPoint(null));
}

@Test
void testFindClosestPointFirst() {
    // First point is closest
    Ray ray = new Ray(new Point(0, 0, 0), new Vector(1, 0, 0));
    List<Point> points = List.of(
        new Point(1, 0, 0),   // closest
        new Point(3, 0, 0),
        new Point(5, 0, 0)
    );
    assertEquals(new Point(1, 0, 0), ray.findClosestPoint(points));
}

@Test
void testFindClosestPointLast() {
    // Last point is closest
    Ray ray = new Ray(new Point(0, 0, 0), new Vector(1, 0, 0));
    List<Point> points = List.of(
        new Point(5, 0, 0),
        new Point(3, 0, 0),
        new Point(1, 0, 0)    // closest
    );
    assertEquals(new Point(1, 0, 0), ray.findClosestPoint(points));
}
```

Then implement in `Ray.java`:

```java
public Point findClosestPoint(List<Point> points) {
    if (points == null) return null;

    Point closest = null;
    double minDistSq = Double.POSITIVE_INFINITY;

    for (Point p : points) {
        double distSq = head.distanceSquared(p);
        if (distSq < minDistSq) {
            minDistSq = distSq;
            closest = p;
        }
    }
    return closest;
}
```

**Key points:**
- `null` list → return `null`. Do NOT check `isEmpty()` — spec says empty list won't be passed
- Use `distanceSquared`, not `distance` — avoids sqrt, more efficient
- Initialize with `Double.POSITIVE_INFINITY` — avoids double-access to first element
- `head` is the ray's origin point (check your Ray field name — may be `p0` or `_head`)

---

### 6. Create `renderer.RayTracerBase`

**Package-private, abstract, immutable.**

```java
package renderer;

import primitives.Color;
import primitives.Ray;
import scene.Scene;

abstract class RayTracerBase {

    protected final Scene _scene;

    RayTracerBase(Scene scene) {
        this._scene = scene;
    }

    abstract Color traceRay(Ray ray);
}
```

**Key points:**
- No `public` on class declaration — package-private
- `traceRay` is also package-private (no `public`)
- `_scene` is `protected final`

---

### 7. Create `renderer.SimpleRayTracer`

**Package-private.**

```java
package renderer;

import primitives.Color;
import primitives.Point;
import primitives.Ray;
import scene.Scene;

import java.util.List;

class SimpleRayTracer extends RayTracerBase {

    SimpleRayTracer(Scene scene) {
        super(scene);
    }

    @Override
    Color traceRay(Ray ray) {
        List<Point> intersections = _scene.geometries.findIntersections(ray);
        if (intersections == null) return _scene.background;

        Point closestPoint = ray.findClosestPoint(intersections);
        return calcColor(closestPoint);
    }

    private Color calcColor(Point intersection) {
        return _scene.ambientLight.getIntensity();
    }
}
```

**Key points:**
- `calcColor` takes the intersection point and returns the ambient light color (Stage 5 only)
- No `public` on class — package-private
- `traceRay` without `public` — package-private

---

### 8. Extend `Camera`

#### New fields

Add to `Camera` (not `Builder`):

```java
private ImageWriter _imageWriter;
private RayTracerBase _rayTracer;
```

#### `castRay` (private helper)

```java
private void castRay(int xIndex, int yIndex) {
    Ray ray = constructRay(/* use existing signature */);
    Color color = _rayTracer.traceRay(ray);
    _imageWriter.writePixel(xIndex, yIndex, color);
}
```

> ⚠️ **Do not invent a `constructRay` signature.** Open `Camera.java` and use the existing one from Stage 4 exactly as-is. It may be `constructRay(int j, int i)` or `constructRay(int nX, int nY, int j, int i)` — match it precisely.

**Watch for index confusion:** `xIndex` = column = j, `yIndex` = row = i. Match what `RenderTests` expects.

#### `renderImage`

> ⚠️ **Do not assume `ImageWriter` exposes `getNx()`/`getNy()`.** Open the provided `ImageWriter.java` and check its API. If it does expose those getters, use them. If not, use Camera's own stored `nX`/`nY` fields.

```java
public Camera renderImage() {
    // Use either _imageWriter.getNx()/_imageWriter.getNy()
    // OR Camera's own nX/nY fields — whichever the provided ImageWriter supports
    int nX = /* _imageWriter.getNx() OR nX field */;
    int nY = /* _imageWriter.getNy() OR nY field */;
    for (int i = 0; i < nY; i++) {
        for (int j = 0; j < nX; j++) {
            castRay(j, i);
        }
    }
    return this;
}
```

#### `printGrid`

```java
public Camera printGrid(int interval, Color color) {
    int nX = /* same source as renderImage */;
    int nY = /* same source as renderImage */;
    for (int i = 0; i < nY; i++) {
        for (int j = 0; j < nX; j++) {
            if (i % interval == 0 || j % interval == 0)
                _imageWriter.writePixel(j, i, color);
        }
    }
    return this;
}
```

#### `writeToImage` (delegation)

```java
public Camera writeToImage() {
    _imageWriter.writeToImage();
    return this;
}
```

---

### 9. Update `Camera.Builder`

#### `setRayTracer`

```java
public Builder setRayTracer(Scene scene, RayTracerType type) {
    camera._rayTracer = switch (type) {
        case SIMPLE -> new SimpleRayTracer(scene);
        default -> throw new IllegalArgumentException("Unknown ray tracer type: " + type);
    };
    return this;
}
```

Or with if-else if switch isn't available yet:
```java
public Builder setRayTracer(Scene scene, RayTracerType type) {
    if (type == RayTracerType.SIMPLE) {
        camera._rayTracer = new SimpleRayTracer(scene);
    } else {
        throw new IllegalArgumentException("Unknown ray tracer type: " + type);
    }
    return this;
}
```

#### Update `checkResolution` (or wherever resolution is validated)

> ⚠️ **Do not assume `ImageWriter` constructor signature.** Open the provided `ImageWriter.java` and use its exact constructor — it may be `new ImageWriter(name, nX, nY)`, `new ImageWriter(nX, nY)`, or another form.

After verifying resolution is valid, create the `ImageWriter` with the correct constructor:

```java
// Example only — verify actual constructor from provided ImageWriter.java:
camera._imageWriter = new ImageWriter(/* exact constructor args */);
```

#### Update `build`

> ⚠️ **Preserve existing `build()` return behavior.** If Stage 4 already returns a clone of the camera (e.g., `return (Camera) camera.clone()`), keep that — only add the new logic **before** the existing return statement.

Add default ray tracer if not set, then return via the existing mechanism:

```java
if (camera._rayTracer == null) {
    setRayTracer(new Scene("test"), RayTracerType.SIMPLE);
    // setRayTracer returns Builder — do NOT assign its return value to _rayTracer
    // the method sets camera._rayTracer as a side effect
}
// ... existing return / clone logic unchanged
```

> ⚠️ `setRayTracer` returns `Builder`, not `RayTracerBase`. Call it for its side effect only — never do `camera._rayTracer = setRayTracer(...)`.

---

## Running `RenderTests`

`RenderTests` is provided — do not modify logic, signatures, or structure.

**Allowed change:** color values only.

If you are **not** implementing the bonus (XML/JSON loader), mark those tests:

```java
@Disabled
void testXML() { ... }
```

After running, check `images/` for the rendered output. If something looks wrong:

| Symptom | Likely cause |
|---|---|
| Triangle/sphere missing | `findClosestPoint` or `traceRay` bug |
| Wrong colors | `calcColor` not returning `ambientLight.getIntensity()` |
| Image blank/black | `_imageWriter` or `_rayTracer` is null, or `writeToImage` not called |
| X/Y swapped | Confusion between `xIndex`/`yIndex` in `castRay` |
| Wrong geometry position | `constructRay` axis bug (from Stage 4) |

---

## Common Mistakes

1. **Making `RayTracerBase`/`SimpleRayTracer` `public`** — they must be package-private
2. **Adding getters to `Scene`** — spec forbids them; access fields directly
3. **Using `distance()` instead of `distanceSquared()`** in `findClosestPoint`
4. **Checking `isEmpty()` on points list in `findClosestPoint`** — spec says don't; only handle `null`
5. **Not initializing `_imageWriter` in `checkResolution`** — `renderImage` will NPE
6. **Forgetting `return this;` on Camera methods** — breaks method chaining in `RenderTests`
7. **Magic numbers** — all values must be named constants
8. **Calling `_imageWriter.writeToImage()` inside `renderImage`** — separate `writeToImage` method on Camera
9. **Inventing `constructRay` signature** — use the exact existing signature from Stage 4
10. **Assuming `ImageWriter` constructor args** — open the file and read the actual constructor
11. **Assuming `getNx()`/`getNy()` exist on `ImageWriter`** — verify from the provided file first
12. **Changing `build()` return statement** — preserve Stage 4 clone behavior; only add new logic before it
13. **Assigning `setRayTracer(...)` return value to `_rayTracer`** — `setRayTracer` returns `Builder`, not `RayTracerBase`

---

## Bonus: XML/JSON Scene Loader (optional, +2 points)

**Only if implementing bonus:**

- Create a dedicated loader class (e.g., `SceneBuilder` in `scene` package or `renderer` package)
- Do NOT parse inside `RenderTests`, `Camera`, or `RayTracer`
- Place `xml/` folder at project root for XML files
- Enforce SRP: separate parsing from object construction
- Must be extensible for lights, materials in later stages

The bonus is graded on design quality, not just functionality. A quick hack will lose points in later stages when lights/materials must be added.

---

## Definition of Done

Stage 5 is complete when:
- ✅ `Color`, `ImageWriter`, `RayTracerType` added from submission box
- ✅ `images/` created and in `.gitignore`
- ✅ `AmbientLight` immutable with `NONE` constant
- ✅ `Scene` PDS with public fields, no getters, method-chaining setters
- ✅ `ImageWriterTests` passes and produces a grid image
- ✅ `Ray.findClosestPoint` passes all 4 tests (BV: null, first, last; EP: middle)
- ✅ `RayTracerBase` package-private abstract class
- ✅ `SimpleRayTracer` package-private, returns ambient light color on hit
- ✅ `Camera` extended with `renderImage`, `castRay`, `printGrid`, `writeToImage`
- ✅ `Camera.Builder` has `setRayTracer`, updated `checkResolution`, updated `build`
- ✅ `RenderTests` runs and produces correct image in `images/`
- ✅ No `public` on `RayTracerBase` or `SimpleRayTracer` class declarations
- ✅ No getters on `Scene`
- ✅ No magic numbers anywhere