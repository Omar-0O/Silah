# Silah (صِلَة) — Design System v2.1

> **Source of Truth:** Figma `Silah صِلَة — App Design v2` (File Key `5lcRj064eC4dswIczldtVA`, Page `0:1 Foundations` & Page `4:2 Components`).
> **Implementation:** `app/src/main/java/io/github/omar0o/silah/ui/theme/` (`Color.kt`, `Type.kt`, `SilaShapes.kt`, `SilaSpacing.kt`, `Theme.kt`).

---

## 1. Core Principles

1. **Warm, Calm & Guilt-Free:** Soft forest green paired with warm sand and earth tones — encouraging connection without harsh alarms.
2. **Arabic-First RTL + English LTR:** Generous line heights, tabular numerals (`tnum`) for counters/dates/badges, and 100% localized strings.
3. **100% Local-First Typography:** All Arabic fonts are bundled locally in `res/font/` — zero network calls, zero Play Services dependency, crisp rendering in JVM Roborazzi tests.
4. **No Hardcoded Values in UI:** Screens must consume `MaterialTheme.colorScheme`, `SilaTheme.extendedColors`, `SilaTheme.spacing`, and `SilaTheme.shapes`.

---

## 2. Color System (Figma `0:1`)

### Light & Dark Core Tokens

| Role | Light Mode | Dark Mode | Usage |
| :--- | :--- | :--- | :--- |
| `primary` | `#1B5E4B` | `#6EE7B7` | Primary CTAs, active navigation, key accents |
| `primaryContainer` | `#D7EFE6` | `#144234` | Tonal buttons, selected chips, highlights |
| `secondary` | `#7F5435` | `#E2B490` | Warm secondary accents, metadata emphasis |
| `secondaryContainer` | `#F5E6DA` | `#563722` | Warm pills, secondary cards |
| `surface` / `background` | `#FAF8F5` | `#101513` | Warm Sand / Deep Forest canvas |
| `surfaceContainerLowest` | `#FFFFFF` | `#0B0F0D` | Elevated card surfaces in Light mode |
| `surfaceContainerLow` | `#F5F1EB` | `#161D1A` | Subtle grouping containers |
| `surfaceContainer` | `#EFEAE2` | `#1B2420` | Standard containers, input backgrounds |

### Extended Semantic Status Tokens (`SilaTheme.extendedColors`)

| Status | Light Foreground / Container | Dark Foreground / Container |
| :--- | :--- | :--- |
| **Good** | `#1B5E4B` / `#E3F2EC` | `#6EE7B7` / `#143B2D` |
| **Due Soon** | `#92590B` / `#FEF3C7` | `#FCD34D` / `#3D2E0A` |
| **Overdue** | `#9E3A24` / `#FDECE6` | `#FCA58B` / `#422119` |
| **Warm** | `#7F5435` / `#F5E6DA` | `#E2B490` / `#3B281B` |

### Selective Glassmorphism Tokens
- `glassSurface`: `#CCFAF8F5` (Light) / `#CC161D1A` (Dark)
- `glassBorder`: `#331B5E4B` (Light) / `#33FFFFFF` (Dark)
- Applied selectively to floating navigation bars with translucent fallback on API < 31.

---

## 3. Typography (`Type.kt` — Local Bundled Fonts)

### Switchable Arabic Font Families (`SilaFontOption`)
Persisted locally in DataStore (`selected_font`):
- **`ALMARAI`** (default): `almarai_light`, `almarai_regular`, `almarai_bold`, `almarai_extrabold`
- **`CAIRO`**: `cairo_regular`, `cairo_medium`, `cairo_bold`
- **`IBM_PLEX_ARABIC`**: `ibm_plex_sans_arabic_regular`, `ibm_plex_sans_arabic_medium`, `ibm_plex_sans_arabic_bold`
- **`TAJAWAL`**: `tajawal_regular`, `tajawal_medium`, `tajawal_bold`

### Figma v2.1 Type Scale

| Token | Size / Line Height | Weight | Notes |
| :--- | :--- | :--- | :--- |
| `headlineMedium` | `24sp / 34sp` | Bold | Screen headlines & greetings |
| `titleLarge` | `20sp / 30sp` | Bold | Hero card names & modal titles |
| `titleMedium` | `16sp / 24sp` | Bold | Relative names & section titles |
| `bodyLarge` | `15sp / 24sp` | Regular | Messages, notes, body copy |
| `labelLarge` | `14sp / 20sp` | Bold | Buttons, badges, counts (`fontFeatureSettings = "tnum"`) |

Use `.withTabularNumbers()` on any dynamic counter, streak, or countdown text style.

---

## 4. Shapes & Spacing

### Shapes (`SilaTheme.shapes`)
- `extraSmall`: `8.dp` (chips, compact tags)
- `small`: `12.dp` (inputs, small buttons)
- `medium`: `16.dp` (standard cards)
- `large`: `24.dp` (hero cards, dialogs)
- `extraLarge`: `28.dp` (prominent surfaces)
- `pill`: `50%` (badges, floating nav bar, filter pills)
- `bottomSheet`: `topStart = 28.dp, topEnd = 28.dp`

### Spacing (`SilaTheme.spacing` & `MaterialTheme.spacing`)
4dp/8dp grid: `none (0)` · `xxs (2)` · `xs (4)` · `sm (8)` · `md (12)` · `lg (16)` · `xl (20)` · `xxl (24)` · `xxxl (32)` · `section (40)`.
Semantic aliases: `cardPadding = 16.dp`, `screenHorizontal = 16.dp`, `sectionGap = 20.dp`.

---

## 5. Theme Entry Point

```kotlin
SilaTheme(
    darkTheme = isDarkMode,
    fontOption = selectedFont
) {
    // Consume MaterialTheme.colorScheme, SilaTheme.extendedColors,
    // SilaTheme.spacing, and SilaTheme.shapes
}
```
