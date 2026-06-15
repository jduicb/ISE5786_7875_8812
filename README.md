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
- `SceneXmlParser` supports a richer but still partial XML path: sphere emission/material attributes and `spotLight` attributes such as `narrowBeam`.
- Full Stage 8 XML/JSON coverage is not claimed as a completed bonus.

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

### Claimed and Implemented

| Topic | מה קיים בפועל / What exists in code | Evidence |
| :--- | :--- | :--- |
| Stage 8 showcase scene | סצנה תלת-ממדית עשירה עם יותר מ-10 אובייקטים, עומק, גבהים שונים, הסתרות חלקיות, שקיפות, השתקפויות, צללים וכמה מקורות אור. בפועל היא כוללת `Sphere`, `Cylinder`, `Plane`, `Triangle`, `Polygon` וגם `OrbitalRing`. | [scene builder](unittests/renderer/BonusStage8Tests.java#L125), [OrbitalRing in scene](unittests/renderer/BonusStage8Tests.java#L194), [Stage8CrazyShowcase render](unittests/renderer/Stage8CrazyShowcaseTests.java#L37), [showcase image](images/stage8CrazyShowcase.png) |
| Stage 8 multi-angle renders | אותה סצנת showcase מרונדרת מכמה מצלמות: front, side, high, rotated, right-low diagonal, וגם portal low diagonal variant. הבדיקות מסומנות `@Disabled` כי הן ארוכות, אבל התמונות קיימות ב-`images/`. | [front](unittests/renderer/BonusStage8Tests.java#L46), [side](unittests/renderer/BonusStage8Tests.java#L58), [high](unittests/renderer/BonusStage8Tests.java#L70), [rotated](unittests/renderer/BonusStage8Tests.java#L82), [right-low](unittests/renderer/BonusStage8Tests.java#L94), [portal](unittests/renderer/BonusStage8Tests.java#L106), [portal scene](unittests/renderer/BonusStage8Tests.java#L678) |
| `maxDistance` intersections | `calcIntersections(ray, maxDistance)` קיים דרך `Intersectable`, מועבר דרך `Geometries`, וממומש בגאומטריות. בצללים/שקיפות `SimpleRayTracer` משתמש במרחק למקור האור כדי לא לחשב פגיעות שמעבר אליו. | [public API](src/geometries/api/Intersectable.java#L108), [abstract hook](src/geometries/api/Intersectable.java#L118), [composite forwarding](src/geometries/impl/Geometries.java#L52), [shadow use](src/renderer/SimpleRayTracer.java#L139), tests: [Sphere](unittests/geometries/impl/SphereTests.java#L166), [Plane](unittests/geometries/impl/PlaneTests.java#L183), [Polygon](unittests/geometries/impl/PolygonTests.java#L164), [Triangle](unittests/geometries/impl/TriangleTests.java#L158), [Tube](unittests/geometries/impl/TubeTests.java#L275), [Cylinder](unittests/geometries/impl/CylinderTests.java#L201), [Geometries](unittests/geometries/impl/GeometriesTests.java#L80), [behind-light shadow](unittests/renderer/SimpleRayTracerTests.java#L109) |
| `Cylinder.getNormal` | נורמלים תקינים למעטפת, בסיס תחתון, בסיס עליון, מרכזי בסיסים ושפת בסיס. | [implementation](src/geometries/impl/Cylinder.java#L42), [unit test](unittests/geometries/impl/CylinderTests.java#L75) |
| `Cylinder` intersections | חיתוכי גליל סופי מול מעטפת, בסיסים, מעבר בסיס-מעטפת, שפות, tangents, מניעת כפילויות, ו-`maxDistance`. | [finite-cylinder intersections](src/geometries/impl/Cylinder.java#L56), [cap inclusion](src/geometries/impl/Cylinder.java#L107), [duplicate prevention](src/geometries/impl/Cylinder.java#L135), tests: [general intersections](unittests/geometries/impl/CylinderTests.java#L119), [maxDistance](unittests/geometries/impl/CylinderTests.java#L201), [rim no duplicates](unittests/geometries/impl/CylinderTests.java#L221) |
| `Camera.rotate` | סיבוב מצלמה סביב כיוון הצפייה, כולל בדיקות יחידה ואינטגרציה, ומשמש ברינדור `bonusStage8Rotated`. | [builder API](src/renderer/Camera.java#L236), [rotation math](src/renderer/Camera.java#L431), [unit test](unittests/renderer/CameraTests.java#L311), [integration test](unittests/renderer/CameraIntegrationTests.java#L217), [Stage 8 rotated render](unittests/renderer/BonusStage8Tests.java#L82) |
| `SpotLight narrowBeam` | אלומת spotlight צרה בעזרת exponent (`Math.pow(cos, narrowBeam)`), ולידציה לערכים חיוביים, שימוש בטסטים וב-XML. | [setter + validation](src/lighting/SpotLight.java#L110), [intensity exponent](src/lighting/SpotLight.java#L123), [unit test](unittests/lighting/LightSourceTests.java#L100), [render tests](unittests/renderer/LightsTests.java#L196), [XML parse](src/parser/SceneXmlParser.java#L151), [XML example](xml/sphereSpotSharp.xml#L12) |
| MP1 sampling infrastructure | תשתית sampling מודולרית לפי DRY/RDD: הפרדה בין הגדרות, שטח הדגימה, נקודות הדגימה ובניית אלומת הקרניים. | [SamplingSettings](src/renderer/sampling/SamplingSettings.java#L13), [setGrid](src/renderer/sampling/SamplingSettings.java#L184), [SamplingGrid.generate](src/renderer/sampling/SamplingGrid.java#L28), [SamplingArea.fromPixel](src/renderer/sampling/SamplingArea.java#L29), [RayBeamFactory.constructBeam](src/renderer/sampling/RayBeamFactory.java#L28), tests: [SamplingGrid](unittests/renderer/SamplingGridTests.java#L28), [SamplingArea](unittests/renderer/SamplingAreaTests.java#L25) |
| MP1 Anti-Aliasing | Regular super-sampling configurable by rows/columns, sample area scale, and centralized color averaging. | [Camera.setSampling](src/renderer/Camera.java#L246), [constructRayBeam](src/renderer/Camera.java#L101), [regular sampling path](src/renderer/Camera.java#L553), [color averaging](src/renderer/RayTracerBase.java#L39), [MP1 render test](unittests/renderer/Mp01AntiAliasingTests.java#L53), [beam unit test](unittests/renderer/CameraSamplingTests.java#L49), [output image](images/mp02_ass_main_image_regular-aa-no-mt.png) |
| MP1 Multi-threading | Sequential rendering, Java parallel streams (`-1`), automatic worker count (`-2`), and explicit thread count through `PixelManager`. | [setMultithreading](src/renderer/Camera.java#L384), [render switch](src/renderer/Camera.java#L469), [raw threads](src/renderer/Camera.java#L492), [parallel stream](src/renderer/Camera.java#L524), [PixelManager.nextPixel](src/renderer/PixelManager.java#L69), [synchronized writePixel](src/renderer/ImageWriter.java#L65), tests: [PixelManager](unittests/renderer/PixelManagerTests.java#L41), [builder modes](unittests/renderer/CameraSamplingTests.java#L134) |
| MP2 Adaptive Super-Sampling | Recursive adaptive subdivision with color-threshold stopping, shared sample cache, configurable depth, and traced-ray counting for comparisons. | [builder API](src/renderer/Camera.java#L361), [camera adaptive path](src/renderer/Camera.java#L564), [sampler class](src/renderer/AdaptiveSuperSampler.java#L14), [recursive subdivision](src/renderer/AdaptiveSuperSampler.java#L67), [sample cache](src/renderer/AdaptiveSuperSampler.java#L101), tests: [smooth stop](unittests/renderer/AdaptiveSuperSamplerTests.java#L30), [cache reuse](unittests/renderer/AdaptiveSuperSamplerTests.java#L49), [ray count](unittests/renderer/CameraSamplingTests.java#L102), [benchmark render](unittests/renderer/Mp02AdaptiveSuperSamplingComparisonTests.java#L45), [output image](images/mp02_ass_main_image_ass-no-mt.png) |

### Not Claimed as Completed Bonuses

- `Triangle` Moller-Trumbore is not claimed. [`Triangle`](src/geometries/impl/Triangle.java#L8) currently extends `Polygon` and does not override `calcIntersectionsHelper(...)`.
- Full XML/JSON Stage 6-8 scene loading is not claimed. [`SceneLoader`](src/scene/SceneLoader.java#L18) covers basic XML/JSON scenes with spheres, triangles, background, and ambient light ([XML sphere/triangle switch](src/scene/SceneLoader.java#L131), [JSON sphere/triangle switch](src/scene/SceneLoader.java#L199)). [`SceneXmlParser`](src/parser/SceneXmlParser.java#L91) adds partial XML support for sphere material/emission ([properties](src/parser/SceneXmlParser.java#L114)) and spot lights ([lights](src/parser/SceneXmlParser.java#L138)), but not full geometry/light/material coverage.

---

## Submission tags

`PR03` `PR04` `PR07`
