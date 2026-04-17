# ISE5786 — Java Ray-Tracing Renderer

פרויקט קורס הנדסת תוכנה מבוא (ISE5786) — מימוש מדורג של מנוע רינדור Ray-Tracing בג׳אווה.

---

## מצב הפרויקט

| שלב | תוכן | סטטוס |
|-----|------|--------|
| 1 | Primitives: `Point`, `Vector`, `Ray`, `Double3`, `Util` | ✅ |
| 2 | Geometries: `getNormal` + Unit Tests | ✅ |
| 3 | `findIntersections` לכל הגופים + `Geometries` Composite | ✅ |
| 4 | `Camera` + `Builder` + `constructRay` + בונוס `rotate` | ✅ |
| 5+ | Scene, Lighting, RayTracer, ImageWriter | 🔜 |

---

## מבנה הפרויקט

```
src/
  primitives/        Point · Vector · Ray · Double3 · Util
  geometries/
    api/             Intersectable · Geometry
    impl/            Sphere · Plane · Triangle · Polygon · Tube · Cylinder · Geometries
  renderer/          Camera (+ Builder)

unittests/           בדיקות JUnit 5, מבנה מקביל ל-src
doc/                 Javadoc מיוצר
```

---

## הרצת בדיקות

הפרויקט מנוהל ב-**IntelliJ IDEA** (JDK 25, ללא Maven/Gradle).

- **כל הבדיקות:** לחץ ימני על תיקיית `unittests` → _Run All Tests_
- **בדיקת מודול ספציפי:** לחץ ימני על קובץ `*Tests.java` → _Run_

---

## Pipeline (שלב 4)

```
Camera
  └─ constructRay(col, row)
        └─ Ray
              └─ Geometry.findIntersections(ray) → List<Point>
```

`Camera` נבנית דרך `Builder` בלבד — אין בנאי ציבורי:

```java
Camera camera = Camera.getBuilder()
    .setLocation(new Point(0, 0, 0))
    .setDirection(new Vector(0, 0, -1), new Vector(0, 1, 0))
    .setVpSize(8, 8)
    .setVpDistance(10)
    .setResolution(800, 800)
    .build();

Ray ray = camera.constructRay(400, 400); // מרכז התמונה
```

**בונוס — סיבוב מצלמה** (עם כיוון השעון סביב `vTo`):

```java
Camera rotated = Camera.getBuilder()
    .setLocation(...)
    .setDirection(...)
    .setVpSize(8, 8).setVpDistance(10)
    .rotate(45)   // מעלות
    .build();
```

---

## עקרונות מימוש

- **`Vector` אוסר אפס** — `new Vector(0,0,0)` זורק. לפני כל `scale(x)` יש לבדוק `Util.isZero(x)`.
- **`findIntersections` מחזיר `null`** (לא רשימה ריקה) כשאין חיתוכים.
- **`Ray`** מנרמל את הכיוון אוטומטית בבנאי.
- כל השוואות `double` — דרך `Util.isZero` / `Util.alignZero` (threshold ≈ 1e-12).

---

## תגי הגשה

`PR03` · `PR04`
