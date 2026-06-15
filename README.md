# ISE5786 Ray Tracing Renderer / מנוע רינדור תלת-ממדי

פרויקט אקדמי בקורס ISE5786: מנוע Ray Tracing תלת-ממדי שנכתב ב-Java מאפס, ללא Maven/Gradle וללא ספריות גרפיקה חיצוניות.
The renderer builds a complete image pipeline: camera rays, geometry intersections, Phong lighting, shadows, reflections, transparency, super-sampling, adaptive super-sampling, and PNG output.

המטרה המרכזית של ה-README הזה היא לעזור לבודק לראות מהר מה מומש, איפה הקוד נמצא, איך מריצים, ואילו בדיקות/תוצרים מוכיחים את המימוש.

---

## תוצרים מהירים / Visual Evidence

| Showcase | What it demonstrates | Output |
| :--- | :--- | :--- |
| Stage 8 scene | Complex scene, materials, reflections, transparency, lighting | ![Stage 8 showcase](images/stage8CrazyShowcase.png) |
| MP1 super-sampling | Regular grid anti-aliasing, averaged color samples | ![MP1 super sampling](images/mp02_ass_main_image_regular-aa-no-mt.png) |
| MP2 ASS | Adaptive Super-Sampling comparison render | ![MP2 adaptive super sampling](images/mp02_ass_main_image_ass-no-mt.png) |

Generated images are written to `images/` by `ImageWriter.writeToImage(...)`.

---

## יכולות מרכזיות / Feature Highlights

- **Ray tracing core:** `Camera` constructs rays, `SimpleRayTracer` shades the closest intersection, and `ImageWriter` exports PNG files.
- **Geometries / גאומטריות:** `Sphere`, `Plane`, `Triangle`, `Polygon`, `Tube`, `Cylinder`, plus composite `Geometries` and the showcase `OrbitalRing`.
- **Lighting / תאורה:** ambient, directional, point, and spot lights, including distance attenuation and `SpotLight.setNarrowBeam(...)`.
- **Phong model:** diffuse/specular lighting through material coefficients `kD`, `kS`, and `nShininess`.
- **Global effects:** recursive reflection `kR` and transparency/refraction `kT`, with recursion depth and minimal-contribution stopping.
- **Shadows:** hard shadows and partial shadow transparency through transparent geometries.
- **Camera builder:** fluent setup for location, direction/target, view plane, resolution, rotation, ray tracer, sampling, and threading.
- **Multi-threading:** sequential rendering, Java parallel streams (`-1`), explicit worker threads, and automatic worker count (`-2`) through `PixelManager`.
- **Scene loading:** XML and JSON loading through `SceneLoader`, with the richer XML path handled by `SceneXmlParser`.

---

## מבנה הפרויקט / Architecture

```text
src/
|-- geometries/
|   |-- api/        # Intersectable, Geometry
|   `-- impl/       # Sphere, Plane, Polygon, Triangle, Tube, Cylinder, Geometries
|-- lighting/       # AmbientLight, DirectionalLight, PointLight, SpotLight
|-- parser/         # SceneXmlParser
|-- primitives/     # Point, Vector, Ray, Color, Double3, Material, Util
|-- renderer/
|   |-- sampling/   # SamplingSettings, SamplingGrid, SamplingArea, RayBeamFactory
|   `-- Camera, SimpleRayTracer, ImageWriter, PixelManager
|-- scene/          # Scene, SceneLoader
`-- test/           # Small manual entry point

unittests/          # JUnit 5 tests, including renderer and MP tests
xml/, json/         # Scene input examples
images/             # Rendered PNG outputs
```

| Package | תפקיד / Role |
| :--- | :--- |
| `primitives` | Math and data primitives: points, vectors, rays, colors, materials, numeric utilities. |
| `geometries` | Shape definitions, normals, and ray intersection logic. |
| `lighting` | Light-source models and attenuation behavior. |
| `renderer` | Camera, ray tracing, image writing, pixel scheduling, and sampling. |
| `renderer.sampling` | Reusable sampling configuration and beam construction for anti-aliasing and ASS. |
| `scene` + `parser` | Scene containers and XML/JSON loading. |

---

## זרימת רינדור / Rendering Pipeline

1. **Camera setup:** `Camera.Builder` validates location, direction, view-plane size, distance, resolution, sampling, and ray tracer.
2. **Ray construction:** each pixel receives either a center ray, a regular sampled beam, or adaptive samples.
3. **Intersection search:** scene geometries return intersections; the closest hit is selected.
4. **Local shading:** emission, ambient light, diffuse/specular Phong terms, light direction, and transparency toward lights are evaluated.
5. **Global recursion:** reflection and transparency rays are traced recursively when their contribution is still meaningful.
6. **Pixel output:** final colors are averaged when needed and written to `images/<name>.png`.

---

## MP1 + MP2: Anti-Aliasing and Adaptive Super-Sampling

### MP1 / Regular Super-Sampling

Regular sampling remains supported through:

- `Camera.Builder.setSampling(rows, columns)`
- `Camera.Builder.setSamplingAreaScale(scale)`
- `SamplingSettings`, `SamplingGrid`, and `RayBeamFactory`
- `RayTracerBase.traceRays(...)` for centralized color averaging

This implementation uses configurable grid sampling and keeps the single center-ray mode available with `1x1` sampling or zero sampling area.

### MP2 / Adaptive Super-Sampling

Adaptive Super-Sampling is implemented on top of the MP1 sampling infrastructure:

- `Camera.Builder.setAdaptiveSuperSampling(depth, colorThreshold)`
- `AdaptiveSuperSampler` recursively subdivides a pixel lattice.
- Shared lattice samples are cached per pixel to avoid recalculating the same sample.
- Depth maps to the expected lattice size: `1 -> 2x2`, `2 -> 3x3`, `3 -> 5x5`, `4 -> 9x9`.
- `Camera.getTracedRayCount()` records actual ray evaluations for comparison and benchmarks.

Evidence files:

- Unit tests: `AdaptiveSuperSamplerTests`, `SamplingSettingsTests`, `SamplingGridTests`, `SamplingAreaTests`, `CameraSamplingTests`
- Manual benchmark: `Mp02AdaptiveSuperSamplingComparisonTests` (disabled by default because it is long-running)
- Render outputs: `images/mp02_ass_main_image_*.png`

---

## איך מריצים / How to Run

This is a plain IntelliJ IDEA Java project.

1. Open the project root in **IntelliJ IDEA**.
2. Use the module file `camera.iml`.
3. Ensure `src/` is marked as **Sources Root**.
4. Ensure `unittests/` is marked as **Test Sources Root**.
5. JUnit 5.14 is configured in `camera.iml` for tests.
6. Run individual JUnit tests or full test packages from IntelliJ.
7. Render tests that call `writeToImage(...)` write PNG files into `images/`.

Optional source-only compile check from PowerShell:

```powershell
$out = "out\manual-compile-check"
New-Item -ItemType Directory -Force -Path $out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d $out $sources
```

---

## בדיקות והוכחות / Tests and Evidence

The project includes broad JUnit coverage across primitives, geometries, lighting, rendering, sampling, and image generation.

| Area | Relevant tests |
| :--- | :--- |
| Primitives | `ColorTests`, `Double3Tests`, `PointTests`, `RayTests`, `VectorTests`, `MaterialTests` |
| Geometries | `SphereTests`, `PlaneTests`, `TriangleTests`, `PolygonTests`, `TubeTests`, `CylinderTests`, `GeometriesTests` |
| Lighting | `LightSourceTests`, `LightsTests` |
| Camera + rendering | `CameraTests`, `CameraIntegrationTests`, `RenderTests`, `SimpleRayTracerTests`, `ImageWriterTests` |
| Shadows/global effects | `ShadowTests`, `TransparencyReflectionTests` |
| Sampling + MP1/MP2 | `SamplingGridTests`, `SamplingAreaTests`, `SamplingSettingsTests`, `CameraSamplingTests`, `AdaptiveSuperSamplerTests` |
| Showcase images | `Stage8RequiredImageTests`, `Stage8CrazyShowcaseTests`, `BonusStage8Tests` |

Long-running visual or benchmark tests are intentionally annotated with `@Disabled`; enable them manually when regenerating showcase images or timing comparisons.

---

## דוגמת קוד / Example Usage

```java
import geometries.impl.Plane;
import geometries.impl.Sphere;
import lighting.AmbientLight;
import lighting.SpotLight;
import primitives.Color;
import primitives.Material;
import primitives.Point;
import primitives.Vector;
import renderer.Camera;
import renderer.RayTracerType;
import scene.Scene;

Scene scene = new Scene("Reflective glass sphere")
        .setBackground(new Color(16, 18, 28))
        .setAmbientLight(new AmbientLight(new Color(24, 24, 28)));

scene.geometries.add(
        new Plane(new Point(0, -60, 0), Vector.AXIS_Y)
                .setEmission(new Color(35, 36, 42))
                .setMaterial(new Material().setKD(0.45).setKS(0.25).setKR(0.18).setShininess(90)),
        new Sphere(new Point(0, 0, -120), 45)
                .setEmission(new Color(30, 80, 160))
                .setMaterial(new Material().setKD(0.25).setKS(0.55).setKT(0.35).setKR(0.20).setShininess(160))
);

scene.lights.add(
        new SpotLight(new Color(650, 420, 260), new Point(-120, 90, 140), new Vector(1, -1, -2))
                .setKl(0.0002)
                .setKq(0.000002)
                .setNarrowBeam(6)
);

Camera.getBuilder()
        .setLocation(new Point(0, 35, 360))
        .setDirection(new Point(0, -10, -120), Vector.AXIS_Y)
        .setVpDistance(400)
        .setVpSize(220, 220)
        .setResolution(600, 600)
        .setSampling(5, 5)
        .setAdaptiveSuperSampling(4, 10)
        .setMultithreading(-2)
        .setRayTracer(scene, RayTracerType.SIMPLE)
        .build()
        .renderImage()
        .writeToImage("readme-example");
```

---

## טעינת סצנות / XML and JSON Scene Loading

Two scene-loading paths are available:

- `SceneLoader.fromXml("name")` reads `xml/name.xml`.
- `SceneLoader.fromJson("name")` reads `json/name.json`.
- `SceneXmlParser` supports richer XML parsing, including material coefficients and spot-light attributes.

Existing examples:

- `xml/basicRenderTestTwoColors.xml`
- `xml/multipleLightsTest.xml`
- `xml/sphereSpotSharp.xml`
- `json/basicRenderTestTwoColors.json`

---

## הערות הגשה / Submission Notes

- The renderer is implemented in plain Java and organized by responsibility: primitives, geometries, lighting, scene loading, and rendering.
- MP1 regular sampling remains available and is not replaced by ASS.
- MP2 Adaptive Super-Sampling is implemented, configurable, tested, and benchmark-ready.
- Rendered evidence exists under `images/`, including Stage 8, MP1, and MP2 outputs.
- `RayTracerType.GRID` is reserved in the enum; the active ray tracer implementation is `RayTracerType.SIMPLE`.
- Disabled render/benchmark tests are disabled only because they are expensive, not because the feature is missing.

---

## בונוסים ומימושים מיוחדים / Bonus Work

| Topic | מה מומש / What was implemented | Evidence |
| :--- | :--- | :--- |
| MP1 sampling infrastructure | תשתית sampling מודולרית לפי DRY/RDD: הפרדה בין הגדרות, שטח הדגימה, נקודות הדגימה ובניית אלומת הקרניים. | `SamplingSettings`, `SamplingGrid`, `SamplingArea`, `RayBeamFactory`, `Sampling*Tests` |
| MP1 Anti-Aliasing | Regular super-sampling configurable by rows/columns, sample area scale, and centralized color averaging. | `Mp01AntiAliasingTests`, `CameraSamplingTests`, `images/mp02_ass_main_image_regular-aa-no-mt.png` |
| MP1 Multi-threading | Sequential rendering, Java parallel streams (`-1`), automatic worker count (`-2`), and explicit thread count through `PixelManager`. | `Camera.setMultithreading(...)`, `PixelManager`, `PixelManagerTests` |
| MP2 Adaptive Super-Sampling | Recursive adaptive subdivision with color-threshold stopping, shared sample cache, configurable depth, and traced-ray counting for comparisons. | `AdaptiveSuperSampler`, `AdaptiveSuperSamplerTests`, `Mp02AdaptiveSuperSamplingComparisonTests`, `images/mp02_ass_main_image_ass-no-mt.png` |
| Stage 8 showcase scene | סצנה עשירה עם יותר מ-10 גופים, כמה סוגי תאורה, חומרים שונים, שקיפות, השתקפויות וצללים. | `Stage8RequiredImageTests`, `Stage8CrazyShowcaseTests`, `BonusStage8Tests`, `images/stage8CrazyShowcase.png` |
| Camera rotation bonus | Rotation around the camera viewing direction for alternate rendered viewpoints. | `Camera.Builder.rotate(...)`, `CameraTests`, `CameraIntegrationTests`, `BonusStage8Tests` |
| SpotLight narrow beam | Focused spotlight exponent through `setNarrowBeam(...)`, including XML parsing support. | `SpotLight`, `LightsTests`, `LightSourceTests`, `SceneXmlParser` |
| Max-distance intersections | Intersection queries support a maximum distance, useful for avoiding shadow hits beyond the light source. | `Intersectable`, `GeometriesTests`, `ShadowTests` |
| Geometry robustness | Extra coverage for tubes, cylinders, polygons, normals, boundary cases, and intersection edge cases. | `TubeTests`, `CylinderTests`, `PolygonTests`, `GeometriesTests` |

---

## Submission tags

`PR03` `PR04` `PR07`
