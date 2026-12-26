# 🌿 Silah (صِلَة) — Kinship & Family Ties Android Application (`v3.0.0`)

> **«مَنْ سَرَّهُ أَنْ يُبْسَطَ لَهُ فِي رِزْقِهِ، وَأَنْ يُنْسَأَ لَهُ فِي أَثَرِهِ، فَلْيَصِلْ رَحِمَهُ»**  
> *"Whoever would like his provision to be expanded and his lifespan extended, let him maintain his family ties."* — Prophet Muhammad ﷺ

**Silah (صِلَة)** (`io.github.omar0o.silah`) is a calm, **100% Local-First / Zero-Cloud** native Android Jetpack Compose application designed to help users nurture family ties gently — with **zero `INTERNET` permission**, zero analytics or crash-reporting SDKs, and full Google Play policy compliance.

---

## ✨ What's New in `v3.0.0`

### 🎨 Design System v2.1 (Warm Sand & Emerald)
- **Arabic-First Palette:** Calm Warm Sand (`#FAF8F5`) & Emerald (`#1B5E4B`) in Light Mode; deep charcoal-emerald (`#101513` / `#6EE7B7`) in Dark Mode.
- **4 Locally Bundled OFL Arabic Fonts** (zero network / Downloadable Fonts dependency):
  - **Almarai** (default)
  - **Cairo**
  - **IBM Plex Sans Arabic**
  - **Tajawal**
- **Reusable Component Library (`ui/components/`):** `SilaAvatar`, `SilaStatusBadge` (4 semantic variants: `GOOD`, `WARM`, `DUE_SOON`, `OVERDUE` with tabular numerals), `SilaButton`, `SilaChip`, `SilaSwitch`, `SilaTextField`, `SilaSettingRow`, `SilaChoiceCard`, `SilaHeroCard`, `SilaRelativeCard`, and `SilaEmptyState`.
- **3-Destination Floating Navigation Bar:** **صلتك / Home**, **العائلة / Family**, and **الذكريات / Memories** with selective `Haze` glassmorphism on Android 12+ and clean translucent fallback on older devices.

### 🧭 Screen-by-Screen Experience
- **Home (`صلتك اليوم`):** Time-of-day greeting, positive weekly encouragement progress ring, priority **Hero Card** (prioritizing `PARENTS`) with 1-tap Call (`ACTION_DIAL`), WhatsApp, Quick Message, *Not now*, and *Remind tomorrow*, grouped status lists (`Today` / `Soon` / `All Good`), and global **Undo Snackbar**.
- **Family Directory (`العائلة`):** Grouped by `RelationshipDegree`, instant search, `FilterSort` bottom sheet, RTL-safe snap-back swipe actions (swipe to call / swipe to mark connected + Undo), and Native Contact Picker FAB.
- **Memories & Templates (`الذكريات والقوالب`):** Segmented view combining `FamilyMemory` photo cards (using Android **Photo Picker** `PickVisualMedia`), upcoming occasions (Friday, Eids, notes reminders), and a 1-tap copy/WhatsApp template library.
- **Relative Detail:** Warm header, horizontal gender-aware **Quick Message Chips**, unified chronological **Timeline** (`CommunicationLog` + `FamilyMemory`), and offline **QR Share** (`vCard`) inside a `ModalBottomSheet`.
- **Zero-Friction 2-Step Onboarding:** Add your closest relatives via the Native Contact Picker (zero broad contacts permission) and opt into daily reminders contextually.
- **Home Screen Widget:** Scannable priority list (max 3 relatives), soft semantic status dot, 1-tap Call (`ACTION_DIAL`) & WhatsApp buttons, with full Light/Dark and RTL/LTR support.
- **Adaptive App Icon:** Redesigned *"تقوى القلوب"* vector emblem centered inside Android's 66dp safe zone with `#1B5E4B` background and a dedicated single-color Material You monochrome vector (`ic_launcher_monochrome.xml`).

---

## 🛠️ Architecture & Tech Stack

- **Language:** Kotlin (Coroutines, StateFlow, SharedFlow)
- **UI:** Jetpack Compose + Material Design 3 + `Haze` (`1.7.2`) + Coil (`2.7.0`)
- **DI:** Dagger Hilt (`@HiltViewModel`, pure `ViewModel` without Android `Context`)
- **Database:** Room v5 with type-safe Kotlin enums, `ForeignKey(ON DELETE CASCADE)`, indexes, exported schemas, and tested `MIGRATION_4_5`
- **Preferences:** Unified Jetpack DataStore (Preferences) with automatic migration from legacy `SharedPreferences`
- **Background Work:** WorkManager + AlarmManager
- **Offline QR:** ZXing (`3.5.3`)
- **Backup & Restore:** Storage Access Framework (SAF) JSON export/import

---

## 🛡️ Play-Safe Zero-Cloud Privacy

- **Zero `INTERNET` permission** — no servers, no cloud accounts, no Firebase/Crashlytics.
- **No `READ_CONTACTS`**, **no `READ_CALL_LOG`**, **no `CALL_PHONE`**, **no `READ_MEDIA_IMAGES`**, **no `READ_EXTERNAL_STORAGE`**, and **no `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`**.
- Uses **Native Contact Picker** (`Intent.ACTION_PICK`), **Android Photo Picker** (`PickVisualMedia`), **`Intent.ACTION_DIAL`** (never direct calling), and **SAF** for user-controlled JSON backups.
- Only **`POST_NOTIFICATIONS`** (Android 13+) is requested contextually in Onboarding Step 2 or when enabling reminders in Settings.

---

## 🧪 Testing & Quality Gates

- **JVM Unit Tests:** Domain use cases (`CalculateRelativeStatusUseCase`, `GenerateMessageUseCase` Arabic gender-aware + English), `RelativeViewModel` sheet transitions & Undo flow, `SilaThemeTokensTest`, `SilaFloatingNavigationBarTest`, and `BackupManagerTest`.
- **Database Migration Tests:** Room `MigrationTestHelper` verifying `MIGRATION_4_5` (orphan pruning, legacy enum normalization, `ON DELETE CASCADE`).
- **Visual Regression Tests (Roborazzi):** Golden screenshot verification across **4 combinations** (Light RTL `ar`, Dark RTL `ar`, Light LTR `en`, Dark LTR `en`) for Home, Family, Memories & Templates, Relative Detail, Onboarding, and `QuickMessageBottomSheet`.
- **Strict Lint:** `lint { abortOnError = true; checkReleaseBuilds = true }`

```bash
# Full Verification Gate
./gradlew clean testDebugUnitTest verifyRoborazziDebug lintDebug assembleRelease

# Record / update Roborazzi screenshots
./gradlew recordRoborazziDebug
```

---

## 🚀 Build Requirements

- **JDK:** Java 21
- **Android SDK:** Compile SDK 36.1 / Target SDK 36 / Min SDK 24
- **Release Signing:** Configured via `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` environment variables (never falls back to debug signing).

---

## 📄 License

**Silah (صِلَة)** is free and open-source software licensed under the **GNU General Public License v3.0 (GPLv3)**. See [LICENSE](LICENSE).
