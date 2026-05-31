# מנוע רינדור תלת-ממדי ב־Java (Ray Tracing)

פרויקט אקדמי בקורס ISE5786 לבניית מנוע רינדור תלת-ממדי מאפס ב־Java, המבוסס על אלגוריתם **Ray Tracing**. הפרויקט תומך במגוון גאומטריות, מודלי תאורה מתקדמים (Phong), יצירת צללים, שקיפות, השתקפויות (Global Illumination), רינדור מקבילי להאצת ביצועים, ומנגנון Anti-Aliasing לקבלת תמונה חלקה.

הפרויקט נבנה ללא ספריות חיצוניות לגרפיקה (מלבד JUnit לבדיקות), כפרויקט טהור ב־IntelliJ IDEA.

---

## 🌟 יכולות המנוע (Features)

* **גאומטריות נתמכות:** כדור (`Sphere`), מישור (`Plane`), משולש (`Triangle`), מצולע (`Polygon`), גליל (`Cylinder`), וצינור אינסופי (`Tube`).
* **מודל תאורה (Phong):** אור סביבתי (`Ambient`), אור כיווני (`Directional`), אור נקודתי (`Point`), וזרקור (`SpotLight`) הכולל תמיכה באלומה צרה (Narrow Beam).
* **אפקטים אופטיים מתקדמים:**
  * **צללים (Shadows):** תמיכה בצללים חדים, כולל שקיפות חלקית של צלליות אובייקטים שקופים.
  * **השתקפויות (Reflections):** חישוב השתקפויות ריאליסטיות בצורה רקורסיבית (מראות).
  * **שקיפות (Refractions):** חומרים שקופים או חצי-שקופים (זכוכית/מים).
* **שיפורי תמונה וביצועים:**
  * **רינדור מקבילי (Multi-threading):** ניצול ליבות המעבד דרך `PixelManager` (כולל מצב אוטומטי `-2` ומצב Parallel Streams `-1`) להאצה משמעותית של זמן הרינדור.
  * **Anti-Aliasing (Super-sampling):** תשתית כללית ומודולרית להפקת אלומות קרניים (Ray Beams), המשמשת כעת להחלקת קצוות (Jaggies) ומוכנה להרחבות עתידיות (כמו עומק שדה או צללים רכים).
* **טעינת סצנות:** תמיכה בטעינת סצנות מקבצי XML ו-JSON בצורה מודולרית.

---

## 🏗 ארכיטקטורה ומבנה הפרויקט

הקוד מחולק לחבילות באופן מודולרי:

```text
src/
├── geometries/   # גופים הנדסיים, משוואות חיתוך וחישובי נורמלים (Sphere, Polygon, Cylinder...)
├── lighting/     # מודלי תאורה מתקדמים (PointLight, SpotLight...)
├── parser/       # מפענח מתקדם לקבצי XML (כולל חומרים ותאורה)
├── primitives/   # אבני הבניין המתמטיות (Point, Vector, Ray, Color, Material)
├── renderer/     # מנוע הרינדור הראשי (Camera, SimpleRayTracer, ImageWriter, PixelManager)
│   └── sampling/ # מנגנוני Super-sampling ו-Anti-Aliasing
└── scene/        # ניהול רכיבי הסצנה ומנגנוני טעינה בסיסיים מ-XML/JSON

unittests/        # חבילת בדיקות מקיפה לכל רכיבי המערכת (JUnit 5)
xml/, json/       # קבצי נתונים המשמשים לטעינת סצנות
images/           # תיקיית פלט לתמונות המרונדרות (.png)
```

### פירוט המצב הנוכחי לפי רכיבים
| חבילה | תכולה מרכזית |
| :--- | :--- |
| **`primitives`** | אלגברה ליניארית ווקטורים, עבודה בטוחה עם מספרי נקודה צפה (`Util`), אובייקטי צבע וחומר. |
| **`geometries`** | כלל הגופים מממשים את הממשק `Intersectable`. לכל גוף מוגדר חישוב נורמל ונקודות חיתוך מדויקות. |
| **`renderer`** | מצלמה עם תבנית `Builder`, יצירת הקרניים, מערכת תזמון אסינכרונית (`PixelManager`), ומערך ה־Anti-Aliasing. |
| **`ray tracing`** | `SimpleRayTracer` לניהול עץ הקרניים, חישוב מודל Phong, הצללה ורקורסיות של שקיפות/השתקפות (מוגבל לעומק 10 וסף מינימלי). |
| **`scene`** | ייצוג מלא של סצנה, ומחלקות עזר כמו `SceneLoader` ו-`SceneXmlParser` ליצירת סצנות דרך קבצים. |

---

## 🚀 איך מריצים?

הפרויקט מבוסס תשתית Java פשוטה ללא כלי בנייה כמו Maven. 

1. פתחו את תיקיית הפרויקט באמצעות **IntelliJ IDEA**.
2. ודאו שמוגדר **Project SDK** תקין (Java 11+).
3. ודאו שהתיקייה `src` מסומנת כ־**Sources Root**, והתיקייה `unittests` כ־**Test Sources Root**.
4. הפרויקט כולל כיסוי נרחב של בדיקות שניתן להריץ ישירות מתוך IntelliJ. הבדיקות שייצרו קבצי תמונה ישמרו אותם תחת התיקייה `images/`.

### בדיקות ונקודות כניסה מרכזיות
* **רינדור בסיסי וטעינת קבצים:** `unittests/renderer/RenderTests.java`
* **מערכת תאורה וצללים:** `LightsTests.java` ו-`ShadowTests.java`
* **שקיפות והשתקפויות:** `TransparencyReflectionTests.java`
* **Mini Project 1 (ביצועים ואיכות):** `Mp01AntiAliasingTests.java` ו-`CameraSamplingTests.java`
* **סצנת בונוס מרשימה:** `BonusStage8Tests.java` (סצנה עשירה ב-10+ גופים, מגוון חומרים, צללים, שקיפות, מזוויות צילום שונות).

---

## 💻 דוגמת שימוש בקוד

בניית סצנה מרהיבה עם כדור משתקף ומשולש, הכוללת תאורת ספוט:

```java
Scene scene = new Scene("Reflective sphere")
    .setBackground(new Color(20, 20, 30))
    .setAmbientLight(new AmbientLight(new Color(25, 25, 25)));

// הוספת גאומטריות וחומרים
scene.geometries.add(
    new Sphere(new Point(0, 0, -80), 40)
        .setEmission(new Color(20, 40, 160))
        .setMaterial(new Material().setKD(0.4).setKS(0.5).setShininess(120).setKR(0.25)),
    new Triangle(new Point(-90, -70, -120), new Point(90, -70, -120), new Point(0, 80, -140))
        .setMaterial(new Material().setKD(0.5).setKS(0.2).setShininess(40))
);

// הוספת תאורת ספוט
scene.lights.add(
    new SpotLight(new Color(700, 450, 250), new Point(-80, -80, 120), new Vector(1, 1, -2))
        .setKl(0.0001).setKq(0.00001).setNarrowBeam(4)
);

// הגדרת המצלמה ורינדור התמונה
Camera.getBuilder()
    .setLocation(new Point(0, 0, 500))
    .setDirection(Point.ZERO, Vector.AXIS_Y)
    .setVpDistance(500)
    .setVpSize(200, 200)
    .setResolution(600, 600)
    .setMultithreading(3) // שימוש ב-3 Threads לרינדור מקבילי
    .setRayTracer(scene, RayTracerType.SIMPLE)
    .build()
    .renderImage()
    .writeToImage("reflective-sphere"); // שומר לתיקיית images
```

---

## 📄 טעינת סצנות מקבצים (XML/JSON)

המנוע כולל שני מנגנונים לטעינת סצנות באופן דינאמי ללא צורך בקימפול מחדש:
1. **`SceneLoader`**: מנגנון בסיסי המאפשר לטעון מבנה סצנה (רקע, תאורת רקע, כדורים ומשולשים) גם מ-XML וגם מ-JSON. 
2. **`SceneXmlParser`**: מפענח XML מתקדם התומך גם במידע על חומרים (מקדמי השתקפות, בליעה וכד') ותאורת ספוט (SpotLight).

דוגמה לטעינת XML דרך `SceneLoader`:
```java
Scene myScene = SceneLoader.fromXml("myCoolScene"); // קורא מ-xml/myCoolScene.xml
```

---

## 🏆 פירוט משימות בונוס ומיני-פרויקט

מעבר לדרישות החובה של הקורס, שולבו והוכחו היכולות הבאות בעזרת קוד ובדיקות:

| נושא | יכולת שמומשה | קבצים מרכזיים להוכחה |
| :--- | :--- | :--- |
| **MP1 (תשתית)** | **תשתית Sampling מודולרית** לפי עקרון ה-RDD (הפרדה בין `SamplingSettings`, `SamplingGrid` ל-`RayBeamFactory`). | [`RayBeamFactory.java`](src/renderer/sampling/RayBeamFactory.java), [`SamplingSettings.java`](src/renderer/sampling/SamplingSettings.java) |
| **MP1 (שיפורים)** | **Anti-Aliasing** (החלקת קצוות באמצעות אלומת קרניים המחושבת לכל פיקסל ומיצוע צבעים מרכזי ב-`RayTracerBase`) | [`Camera.java`](src/renderer/Camera.java), [`Mp01AntiAliasingTests.java`](unittests/renderer/Mp01AntiAliasingTests.java) |
| **MP1 (ביצועים)** | **Multi-threading** (רינדור מקבילי התומך בחלוקה אוטומטית ל-Threads או שימוש ב-Parallel Streams) | [`PixelManager.java`](src/renderer/PixelManager.java), [`CameraSamplingTests.java`](unittests/renderer/CameraSamplingTests.java) |
| **Stage 8** | **סצנה עשירה (10+ גופים)** הכוללת מגוון אובייקטים, תאורות, שקיפויות, והשתקפויות מורכבות. | [`BonusStage8Tests.java`](unittests/renderer/BonusStage8Tests.java) |
| **Stage 8** | **רינדור מזוויות שונות**, תוך שימוש במנגנון סיבוב מצלמה סביב ציר הראייה (`Camera.rotate`). | [`BonusStage8Tests.java`](unittests/renderer/BonusStage8Tests.java) |
| **Stage 7** | **SpotLight: אלומה צרה (Narrow Beam)** לקבלת אפקט של זרקור ממוקד. | [`SpotLight.java`](src/lighting/SpotLight.java), [`LightsTests.java`](unittests/renderer/LightsTests.java) |
| **Stage 8** | **ייעול הצללות (Max Distance)**: חיתוכים פוסלים גאומטריות הרחוקות ממקור האור למניעת חישובים מיותרים. | [`Intersectable.java`](src/geometries/api/Intersectable.java), [`GeometriesTests.java`](unittests/geometries/impl/GeometriesTests.java) |
| **Stage 3-4** | מימוש מתקדם לגלילים (`Tube`, `Cylinder`) ופוליגונים, כולל חישובי חיתוך ודחיית השקות. | מבדקי `CylinderTests.java`, `TubeTests.java`, `PolygonTests.java` |

*(הערה: משולש Möller-Trumbore לא צוין כבונוס כיוון ש-`Triangle` יורש חיתוכים ישירות מ-`Polygon`)*

---

## 🔮 כיווני המשך ותכנון עתידי
- הוספת מנגנון אופטימיזציה מבוסס חלוקה מרחבית (כגון `BVH` או `Grid`).
- הרחבת מפענחי ה-XML/JSON לתמיכה מלאה בכל הגאומטריות (כולל Polygon ו-Cylinder) וטעינת מאפייני `kR` ו-`kT`.
- שילוב תמיכה ב-Adaptive Super-Sampling (דגימה מסתגלת) לשיפור יעילות ה-Anti-Aliasing.
- הוספת מנגנוני בדיקת רגרסיה חזותית להשוואת תמונות בין ריצות לתרחישים מורכבים.

---
**תגי הגשה (Tags):** `PR03`, `PR04`, `PR07`
