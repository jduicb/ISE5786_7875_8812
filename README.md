# ISE5786_7875_8812 — Java Geometry Project ☕📐

מימוש תשתיות בסיסיות לפרויקט בג׳אווה, עם דגש על **Primitives** ו-**Geometries**, יחד עם בדיקות יחידה.

---

## 📁 Repository Structure
```text
.
├─ src/
│  ├─ primitives/         # Point / Vector / Ray + Utilities
│  └─ geometries/
│     ├─ api/             # Interfaces / API contracts
│     └─ impl/            # Implementations
├─ unittests/
│  ├─ primitives/         # Unit tests for primitives
│  └─ geometries/         # Unit tests for geometries
└─ doc/                   # Documentation / notes (as provided)
```

---

## 🧩 Main Components
- **`src/primitives`**: מחלקות תשתית מתמטיות (למשל `Point`, `Vector`, `Ray`, `Double3`, `Util`).
- **`src/geometries`**:
  - `api` — הגדרות ממשק/חוזה.
  - `impl` — מימושים בפועל.
- **`unittests`**: בדיקות יחידה שמוודאות תקינות של החישובים והגאומטריות.

---

## ✅ How to Run Tests
> לפי המבנה הנוכחי זה נראה כמו פרויקט Java פשוט (לא בהכרח Maven/Gradle).

פתח/י את הפרויקט ב־IDE (מומלץ IntelliJ) והריץ/י את הבדיקות מתוך `unittests/`.

---

## 📝 Notes
- הפרויקט מאורגן כך שניתן להפריד בין **API** למימוש (**impl**) בצורה נקייה.
- תיקיית `doc/` שמורה למסמכים/הנחיות/סיכומים לפי הצורך.

---
