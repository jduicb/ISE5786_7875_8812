# ISE5786 Java Ray Tracing Renderer

פרויקט Java לקורס ISE5786: מנוע רינדור תלת־ממדי מבוסס Ray Tracing, עם primitives, גאומטריות, מצלמה, טעינת סצנות, תאורה, צללים, שקיפות והשתקפויות.

הפרויקט מנוהל כרגע כפרויקט Java רגיל ב־IntelliJ IDEA, ללא Maven או Gradle. קובץ המודול `camera.iml` מגדיר את `src` כתיקיית קוד ואת `unittests` כתיקיית בדיקות, עם JUnit 5 עבור הטסטים.

## מצב נוכחי

| אזור | מה ממומש |
| --- | --- |
| `primitives` | `Point`, `Vector`, `Ray`, `Double3`, `Color`, `Material`, `Util` |
| `geometries` | `Sphere`, `Plane`, `Triangle`, `Polygon`, `Tube`, `Cylinder`, `Geometries` |
| `renderer` | `Camera` עם Builder, יצירת קרניים, רינדור תמונה, grid, כתיבה ל־PNG |
| `ray tracing` | `SimpleRayTracer` עם Phong, צללים, שקיפות חלקית, השתקפויות ורקורסיה |
| `lighting` | `AmbientLight`, `DirectionalLight`, `PointLight`, `SpotLight`, attenuation ו־narrow beam |
| `scene` | `Scene`, טעינת XML/JSON בסיסית דרך `SceneLoader` |
| `parser` | `SceneXmlParser` לטעינת XML עשיר יותר עם חומרים ו־spot light |
| `unittests` | בדיקות JUnit ל־primitives, גאומטריות, מצלמה, תאורה, צללים ורינדור |

## מבנה הפרויקט

```text
src/
  geometries/
    api/        Geometry, Intersectable
    impl/       Sphere, Plane, Triangle, Polygon, Tube, Cylinder, Geometries
  lighting/     AmbientLight, DirectionalLight, PointLight, SpotLight, LightSource
  parser/       SceneXmlParser
  primitives/   Point, Vector, Ray, Double3, Color, Material, Util
  renderer/     Camera, ImageWriter, RayTracerBase, SimpleRayTracer, RayTracerType
  scene/        Scene, SceneLoader
  test/         Main

unittests/
  geometries/
  lighting/
  primitives/
  renderer/

xml/            דוגמאות XML לסצנות
json/           דוגמאות JSON לסצנות
images/         פלטי PNG שנוצרים בזמן ריצה
doc/            Javadoc שנוצר מקומית
```

`images/`, `doc/`, `.idea/`, `out/` וקבצים מקומיים נוספים מוחרגים ב־`.gitignore`.

## איך מריצים

1. פותחים את התיקייה ב־IntelliJ IDEA.
2. מוודאים שמוגדר Project SDK מתאים ל־Java.
3. מוודאים ש־`src` מסומן כ־Sources Root ו־`unittests` מסומן כ־Test Sources Root.
4. מריצים את הבדיקות מתוך IntelliJ.

אין כרגע פקודת CLI רשמית להרצת כל הפרויקט, כי אין `pom.xml` או `build.gradle`.

### בדיקות שימושיות

| מטרה | קובץ |
| --- | --- |
| primitives ו־Ray | `unittests/primitives/*Tests.java` |
| חיתוכי גאומטריות | `unittests/geometries/impl/*Tests.java` |
| מצלמה ו־constructRay | `unittests/renderer/CameraTests.java`, `CameraIntegrationTests.java` |
| רינדור בסיסי וטעינת XML/JSON | `unittests/renderer/RenderTests.java` |
| תאורה מקומית | `unittests/lighting/LightsTests.java`, `unittests/renderer/LightsTests.java` |
| צללים | `unittests/renderer/ShadowTests.java` |
| שקיפות והשתקפויות | `unittests/renderer/TransparencyReflectionTests.java` |
| בונוס שלב 8 | `unittests/renderer/BonusStage8Tests.java` |

בדיקות רינדור כותבות קבצי PNG לתיקיית `images/`.

## בונוסים שמומשו ואומתו

הסעיף הזה מתעד רק בונוסים שיש להם מימוש ברור בקוד ובדיקות רלוונטיות. צללים, שקיפות והשתקפות הם דרישות חובה של שלב 8, לא בונוס; הם ממומשים ב־[`SimpleRayTracer.java`](src/renderer/SimpleRayTracer.java#L61) ונבדקים ב־[`ShadowTests.java`](unittests/renderer/ShadowTests.java#L73) וב־[`TransparencyReflectionTests.java`](unittests/renderer/TransparencyReflectionTests.java#L32).

| שלב | בונוס | קישור למימוש | קישור לבדיקה | הקשר קצר |
| --- | --- | --- | --- | --- |
| 2 | `Cylinder.getNormal` | [`Cylinder.java`](src/geometries/impl/Cylinder.java#L42) | [`CylinderTests.java`](unittests/geometries/impl/CylinderTests.java#L77) | נורמל למעטפת, לבסיס תחתון, לבסיס עליון ולנקודות שפה. |
| 3 | חיתוכי קרן עם `Polygon` | [`Polygon.java`](src/geometries/impl/Polygon.java#L95) | [`PolygonTests.java`](unittests/geometries/impl/PolygonTests.java#L124) | חיתוך עם מישור המצולע ואז בדיקה שהנקודה בתוך המצולע, עם דחיית צלעות וקודקודים. |
| 3 | חיתוכי קרן עם `Tube` | [`Tube.java`](src/geometries/impl/Tube.java#L45) | [`TubeTests.java`](unittests/geometries/impl/TubeTests.java#L80) | פתרון משוואה ריבועית לחיתוך עם גליל אינסופי, כולל מקרים מקבילים, משיקים, מתוך הגוף ומחוץ לו. |
| 3 | חיתוכי קרן עם `Cylinder` | [`Cylinder.java`](src/geometries/impl/Cylinder.java#L56) | [`CylinderTests.java`](unittests/geometries/impl/CylinderTests.java#L221) | חיתוך מעטפת ובסיסים, כולל נקודות חיבור בסיס־מעטפת ללא כפילויות, עם דחיית השקות. |
| 4 | טרנספורמציית סיבוב מצלמה | [`Camera.java`](src/renderer/Camera.java#L255) | [`CameraTests.java`](unittests/renderer/CameraTests.java#L297) | `rotate(double angleDegrees)` מסובב את `vUp` ו־`vRight` סביב ציר הראייה. |
| 5 | טעינת סצנה מ־XML/JSON | [`SceneLoader.java`](src/scene/SceneLoader.java#L41) | [`RenderTests.java`](unittests/renderer/RenderTests.java#L140) | טעינת סצנות בסיסיות מקבצים חיצוניים, כולל רקע, תאורה סביבתית, sphere ו־triangle. |
| 7 | אלומה צרה ל־`SpotLight` | [`SpotLight.java`](src/lighting/SpotLight.java#L122) | [`LightsTests.java`](unittests/renderer/LightsTests.java#L192) | שימוש ב־`Math.pow` על הזווית כדי לרכז את אלומת הספוט. |
| 8 | `maxDistance` יעיל | [`Intersectable.java`](src/geometries/api/Intersectable.java#L108) | [`GeometriesTests.java`](unittests/geometries/impl/GeometriesTests.java#L80) | כל חיתוך מקבל מרחק מקסימלי, וצללים משתמשים בו ישירות דרך [`SimpleRayTracer.java`](src/renderer/SimpleRayTracer.java#L88). |
| 8 | תמונה מרשימה עם 10+ גופים | [`BonusStage8Tests.java`](unittests/renderer/BonusStage8Tests.java#L81) | [`BonusStage8Tests.java`](unittests/renderer/BonusStage8Tests.java#L38) | סצנה עשירה עם planes, spheres, triangles, polygon, cylinders, שלושה מקורות אור, שקיפות והשתקפויות. |
| 8 | כמה זוויות צילום | [`BonusStage8Tests.java`](unittests/renderer/BonusStage8Tests.java#L158) | [`BonusStage8Tests.java`](unittests/renderer/BonusStage8Tests.java#L49) | אותה סצנה נכתבת ל־front, side, high ו־rotated; הזווית rotated משתמשת ב־`Camera.rotate`. |

לא סומנו כבונוסים ממומשים: `Triangle` עם Möller-Trumbore, כי `Triangle` יורש את חישובי החיתוך מ־`Polygon`; ותחזוקת XML/JSON מלאה לשלבים 6-8, כי הטעינה עדיין חלקית ולא מכסה את כל החומרים, מקורות האור ואפקטי שלב 8.

## דוגמת שימוש מהירה

```java
Scene scene = new Scene("Reflective sphere")
    .setBackground(new Color(20, 20, 30))
    .setAmbientLight(new AmbientLight(new Color(25, 25, 25)));

scene.geometries.add(
    new Sphere(new Point(0, 0, -80), 40)
        .setEmission(new Color(20, 40, 160))
        .setMaterial(new Material()
            .setKD(0.4)
            .setKS(0.5)
            .setShininess(120)
            .setKR(0.25)),
    new Triangle(
        new Point(-90, -70, -120),
        new Point(90, -70, -120),
        new Point(0, 80, -140))
        .setMaterial(new Material()
            .setKD(0.5)
            .setKS(0.2)
            .setShininess(40))
);

scene.lights.add(
    new SpotLight(
        new Color(700, 450, 250),
        new Point(-80, -80, 120),
        new Vector(1, 1, -2))
        .setKl(0.0001)
        .setKq(0.00001)
        .setNarrowBeam(4)
);

Camera.getBuilder()
    .setLocation(new Point(0, 0, 500))
    .setDirection(Point.ZERO, Vector.AXIS_Y)
    .setVpDistance(500)
    .setVpSize(200, 200)
    .setResolution(600, 600)
    .setRayTracer(scene, RayTracerType.SIMPLE)
    .build()
    .renderImage()
    .writeToImage("reflective-sphere");
```

הפלט יישמר כ־`images/reflective-sphere.png`.

## טעינת סצנות מקבצים

יש בפרויקט שני מנגנוני טעינה שונים:

| מחלקה | שימוש | מצב |
| --- | --- | --- |
| `SceneLoader` | `SceneLoader.fromXml("name")`, `SceneLoader.fromJson("name")` | טעינה בסיסית מתוך `xml/` ו־`json/` |
| `SceneXmlParser` | `SceneXmlParser.parse("xml/file.xml")` | XML עשיר יותר, כולל חומרים ו־spot light |

### `SceneLoader`

`SceneLoader` קורא קבצים לפי שם ללא סיומת:

```java
Scene xmlScene = SceneLoader.fromXml("basicRenderTestTwoColors");
Scene jsonScene = SceneLoader.fromJson("basicRenderTestTwoColors");
```

הוא תומך כרגע ב:

- `background`
- `ambientLight`
- גאומטריות מסוג `sphere`
- גאומטריות מסוג `triangle`

הוא עדיין לא טוען חומרים, emission או מקורות אור.

### XML בסיסי עבור `SceneLoader`

```xml
<scene name="Two colors">
    <background r="75" g="127" b="90"/>
    <ambientLight r="255" g="191" b="191"/>
    <geometries>
        <sphere cx="0" cy="0" cz="-100" radius="50"/>
        <triangle>
            <vertex x="-100" y="0" z="-100"/>
            <vertex x="0" y="100" z="-100"/>
            <vertex x="-100" y="100" z="-100"/>
        </triangle>
    </geometries>
</scene>
```

### JSON בסיסי עבור `SceneLoader`

```json
{
  "name": "Two colors",
  "background": { "r": 75, "g": 127, "b": 90 },
  "ambientLight": { "r": 255, "g": 191, "b": 191 },
  "geometries": [
    {
      "type": "sphere",
      "center": { "x": 0, "y": 0, "z": -100 },
      "radius": 50
    },
    {
      "type": "triangle",
      "p0": { "x": -100, "y": 0, "z": -100 },
      "p1": { "x": 0, "y": 100, "z": -100 },
      "p2": { "x": -100, "y": 100, "z": -100 }
    }
  ]
}
```

### `SceneXmlParser`

`SceneXmlParser` מיועד לקבצי XML מפורטים יותר, למשל `xml/sphereSpotSharp.xml`.

הוא תומך כרגע ב:

- `background`
- `ambientLight`
- `sphere`
- emission על sphere דרך `r`, `g`, `b`
- חומר על sphere דרך `kA`, `kD`, `kS`, `nShininess`
- `spotLight` עם `kC`, `kL`, `kQ`, `narrowBeam`

מגבלות ידועות:

- parsing של `triangle` קיים כשלד אך עדיין לא ממומש בפועל בתוך `SceneXmlParser`.
- `directionalLight` ו־`pointLight` עדיין לא נטענים דרך `SceneXmlParser`.
- `kR` ו־`kT` קיימים בקוד, אבל עדיין לא נטענים מקובצי XML/JSON.

## פרטי מימוש חשובים

- `RayTracerType.SIMPLE` הוא המנוע הפעיל. `RayTracerType.GRID` קיים ב־enum אך עדיין לא ממומש ב־`Camera.Builder`.
- `SimpleRayTracer` מחשב תאורה מקומית לפי Phong: `ambient`, `emission`, `diffuse`, `specular`.
- צללים מחושבים בעזרת קרני shadow עם הגבלת מרחק לפי מקור האור.
- שקיפות חלקית בצללים מחושבת דרך `Material.kT`.
- אפקטים גלובליים מחושבים רקורסיבית דרך `Material.kR` ו־`Material.kT`.
- עומק הרקורסיה המקסימלי הוא 10, עם סף תרומה מינימלי `0.001`.
- `Camera` נבנית דרך `Camera.Builder` בלבד.
- ניתן לכוון מצלמה בעזרת וקטורים או נקודת יעד, למשל `setDirection(Point.ZERO, Vector.AXIS_Y)`.
- ניתן לסובב מצלמה סביב ציר הראייה עם `rotate(double angleDegrees)`.
- `Vector` לא מאפשר וקטור אפס.
- `Ray` מנרמל את וקטור הכיוון בבנאי.
- `findIntersections` מחזיר `null` כשאין חיתוכים, לפי דרישות הפרויקט.
- חישובי `double` עוברים דרך `Util.isZero` ו־`Util.alignZero` במקומות הרגישים.

## קבצים שכדאי להכיר

- `src/renderer/Camera.java` - בניית מצלמה, יצירת קרניים, רינדור וכתיבה לתמונה.
- `src/renderer/SimpleRayTracer.java` - התאורה, הצללים, השקיפות וההשתקפויות.
- `src/primitives/Material.java` - מקדמי חומר: `kA`, `kD`, `kS`, `kR`, `kT`, `nShininess`.
- `src/lighting/LightSource.java` - חוזה משותף למקורות אור, כולל `getDistance`.
- `src/scene/SceneLoader.java` - טעינה בסיסית מ־XML/JSON.
- `src/parser/SceneXmlParser.java` - טעינת XML עם חומרים ו־spot light.
- `unittests/renderer/RenderTests.java` - דוגמאות end-to-end לרינדור.
- `unittests/renderer/ShadowTests.java` - תרחישי צל.
- `unittests/renderer/TransparencyReflectionTests.java` - שקיפות, השתקפויות וצל חלקי.

## כיווני המשך טבעיים

- מימוש `RayTracerType.GRID` או מנגנון האצה אחר.
- הרחבת `SceneLoader` ו־`SceneXmlParser` לתמיכה בכל הגאומטריות, החומרים ומקורות האור.
- טעינת `kR` ו־`kT` מתוך XML/JSON.
- הוספת רינדור מקבילי לשיפור ביצועים.
- הוספת בדיקות השוואת תמונה לתרחישי רינדור מורכבים.

## תגי הגשה

`PR03`, `PR04`, `PR07`
