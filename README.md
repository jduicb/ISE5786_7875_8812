# ISE5786 Java Ray Tracing Renderer

פרויקט קורס ב־Java למימוש מדורג של מנוע רינדור מבוסס Ray Tracing.

כרגע הריפו כבר כולל לא רק primitives וגיאומטריות, אלא גם מצלמה עם Builder, טעינת סצנות מ־XML/JSON, מנגנון רינדור בסיסי, כתיבה לקובץ תמונה, בדיקות יחידה ו־Javadoc מוכן.

## מה יש בפרויקט היום

| אזור | מה ממומש | הערות |
| --- | --- | --- |
| `primitives` | `Point`, `Vector`, `Ray`, `Double3`, `Color`, `Util` | כולל עזרי דיוק מספרי |
| `geometries` | `Sphere`, `Plane`, `Triangle`, `Polygon`, `Tube`, `Cylinder`, `Geometries` | כולל `getNormal` ו־`findIntersections` |
| `renderer` | `Camera`, `Camera.Builder`, `RayTracerBase`, `SimpleRayTracer`, `ImageWriter` | רינדור תמונה מלאה וכתיבת PNG |
| `scene` | `Scene`, `SceneLoader` | טעינת סצנות מ־XML ו־JSON |
| `lighting` | `AmbientLight` | בשלב זה התאורה בשימוש היא תאורת סביבה |
| `unittests` | בדיקות JUnit 5 | בדיקות ל־primitives, גיאומטריות, מצלמה ורינדור |
| `doc` | Javadoc | קיים כבר בריפו |

## מצב נוכחי ומגבלות ידועות

- מסלול הרינדור הפעיל הוא `RayTracerType.SIMPLE`.
- `SimpleRayTracer` מחזיר כרגע את צבע תאורת הסביבה עבור הפגיעה הקרובה ביותר, או את צבע הרקע אם אין חיתוך.
- `SceneLoader` תומך כרגע בטעינת `sphere` ו־`triangle` בלבד מתוך קבצי XML/JSON.
- enum בשם `GRID` כבר קיים, אבל אינו ממומש עדיין ב־builder.
- אין בפרויקט כרגע `Maven` או `Gradle`; העבודה מתבצעת ישירות מתוך `IntelliJ IDEA`.

## מבנה הפרויקט

```text
src/
  geometries/
    api/        Geometry, Intersectable
    impl/       Sphere, Plane, Triangle, Polygon, Tube, Cylinder, Geometries
  lighting/     AmbientLight
  primitives/   Point, Vector, Ray, Double3, Color, Util
  renderer/     Camera, ImageWriter, RayTracerBase, SimpleRayTracer, RayTracerType
  scene/        Scene, SceneLoader
  test/         Main

unittests/
  geometries/
  primitives/
  renderer/

xml/            דוגמאות קלט לסצנות
json/           דוגמאות קלט לסצנות
doc/            Javadoc שנוצר לפרויקט
images/         פלטי PNG שנוצרים בזמן ריצה
```

## איך מריצים

הפרויקט מנוהל כפרויקט Java רגיל ב־`IntelliJ IDEA`.

1. פותחים את התיקייה כריפו ב־IntelliJ.
2. מוודאים שמוגדר JDK מודרני שתומך בגרסת השפה של הפרויקט.
3. מריצים בדיקות מתוך `unittests`.
4. מריצים את בדיקות הרינדור כדי לייצר קבצי תמונה תחת `images/`.

### הרצת כל הבדיקות

- לחיצה ימנית על התיקייה `unittests` ואז `Run All Tests`

### הרצת בדיקת רינדור

- לחיצה ימנית על `unittests/renderer/RenderTests.java`
- מריצים אחת מהבדיקות:
  - `testBasicRenderTwoColors`
  - `testBasicRenderXml`
  - `testBasicRenderJson`

## דוגמת שימוש מהירה

### בניית סצנה בקוד ורינדור ל־PNG

```java
Scene scene = new Scene("Two colors")
    .setBackground(new Color(75, 127, 90))
    .setAmbientLight(new AmbientLight(new Color(255, 191, 191)));

scene.geometries.add(
    new Sphere(new Point(0, 0, -100), 50),
    new Triangle(
        new Point(-100, 0, -100),
        new Point(0, 100, -100),
        new Point(-100, 100, -100)
    )
);

Camera.getBuilder()
    .setLocation(Point.ZERO)
    .setDirection(new Point(0, 0, -1))
    .setVpDistance(100)
    .setVpSize(500, 500)
    .setResolution(1000, 1000)
    .setRayTracer(scene, RayTracerType.SIMPLE)
    .build()
    .renderImage()
    .printGrid(100, new Color(java.awt.Color.YELLOW))
    .writeToImage("two-colors");
```

קובץ התמונה יישמר אוטומטית תחת `images/two-colors.png`.

### טעינת סצנה מקובץ XML

```java
Scene scene = SceneLoader.fromXml("basicRenderTestTwoColors");

Camera.getBuilder()
    .setLocation(Point.ZERO)
    .setDirection(new Point(0, 0, -1))
    .setVpDistance(100)
    .setVpSize(500, 500)
    .setResolution(1000, 1000)
    .setRayTracer(scene, RayTracerType.SIMPLE)
    .build()
    .renderImage()
    .writeToImage("scene-from-xml");
```

אותו API זמין גם עבור `SceneLoader.fromJson(...)`.

## פורמט קלט לסצנות

### XML

קבצי XML נשמרים תחת `xml/` ונטענים באמצעות:

```java
Scene scene = SceneLoader.fromXml("fileNameWithoutExtension");
```

דוגמה:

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

### JSON

קבצי JSON נשמרים תחת `json/` ונטענים באמצעות:

```java
Scene scene = SceneLoader.fromJson("fileNameWithoutExtension");
```

דוגמה:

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
    }
  ]
}
```

## עקרונות מימוש חשובים

- `Vector` אינו מאפשר וקטור אפס.
- `Ray` מנרמל את וקטור הכיוון בבנאי.
- `findIntersections` מחזיר `null` כאשר אין חיתוכים, ולא רשימה ריקה.
- השוואות `double` מתבצעות דרך `Util.isZero` ו־`Util.alignZero`.
- `Camera` נבנית דרך `Builder` בלבד.
- אפשר לבצע סיבוב מצלמה דרך `rotate(double angleDegrees)` סביב ציר הראייה.

## קבצים שימושיים להתחלה

- `src/renderer/Camera.java` - לוגיקת המצלמה, ה־Builder והרינדור
- `src/scene/SceneLoader.java` - טעינת סצנות מ־XML/JSON
- `src/renderer/SimpleRayTracer.java` - אסטרטגיית הרינדור הנוכחית
- `unittests/renderer/RenderTests.java` - דוגמאות end-to-end
- `doc/index.html` - תיעוד API מוכן

## כיווני המשך טבעיים

- הרחבת `SimpleRayTracer` לתאורה מקומית, חומרים, צללים והחזרות
- הוספת תמיכה לעוד גופים בתוך `SceneLoader`
- מימוש `RayTracerType.GRID`
- הוספת תרחישי רינדור עשירים יותר ובדיקות השוואת תמונה

## תגי הגשה

`PR03`, `PR04`
