# Neumorphic Quran Android App — Implementation Plan

Full Kotlin + Jetpack Compose project with MVVM, neumorphism design, and AlQuran.cloud API integration.

## Proposed Changes

### Project Root

#### [NEW] settings.gradle.kts
Root Gradle settings: app name, repositories.

#### [NEW] build.gradle.kts (project-level)
Classpath for Kotlin, Hilt (optional), Compose compiler plugin version.

#### [NEW] app/build.gradle.kts
`compileSdk 34`, `minSdk 24`. Dependencies:
- Jetpack Compose BOM
- Retrofit + Gson
- Coroutines
- Navigation Compose
- Room (bookmarks)
- DataStore (last read)
- Media3/ExoPlayer (audio)
- Coil (images)

#### [NEW] app/src/main/AndroidManifest.xml
Internet permission, MainActivity entry point.

---

### Theme & Design System

#### [NEW] ui/theme/Color.kt
Neumorphic palette: `NeuBackground #E0E5EC`, `NeuLightShadow #FFFFFF`, `NeuDarkShadow #A3B1C6`, `IslamicGold #D4AF37`, dark-mode variants.

#### [NEW] ui/theme/Theme.kt
`MaterialTheme` wrapper with light/dark color schemes derived from neumorphic palette.

#### [NEW] ui/theme/Type.kt
Typography using **Amiri** (Arabic) and **Poppins** (Latin).

---

### Reusable Neumorphic Components

#### [NEW] ui/components/NeumorphicCard.kt
`@Composable` with `drawBehind` — two `BoxShadow`-style `drawRoundRect` calls (light top-left, dark bottom-right) to simulate embossed/debossed effect.

#### [NEW] ui/components/NeumorphicButton.kt
Pressable neumorphic button that inverts shadow on press (debossed).

#### [NEW] ui/components/NeumorphicSearchBar.kt
Debossed search bar inset style.

#### [NEW] ui/components/ProgressRing.kt
Circular progress for prayer/Qur'an/Dhikr.

---

### Data Layer

#### [NEW] data/api/AlQuranService.kt
Retrofit interface:
- `GET surah` — list all surahs
- `GET surah/{number}` — surah with Arabic text
- `GET surah/{number}/{edition}` — translation edition
- `GET ayah/{ref}/{edition}` — single verse audio URL

#### [NEW] data/api/ApiModels.kt
Data classes: `SurahResponse`, `Surah`, `Ayah`, `Edition`.

#### [NEW] data/repository/QuranRepository.kt
Combines API calls, maps to domain models; exposes `Flow`/`suspend` functions.

#### [NEW] data/local/BookmarkDao.kt + BookmarkEntity.kt
Room DAO + entity for saved ayahs.

#### [NEW] data/local/QuranDatabase.kt
Room database singleton.

#### [NEW] data/local/PreferencesManager.kt
DataStore for `lastReadSurah`, `lastReadAyah`.

---

### Domain Models

#### [NEW] domain/model/SurahInfo.kt
#### [NEW] domain/model/AyahItem.kt
Clean domain models (decoupled from API).

---

### ViewModels

#### [NEW] ui/home/HomeViewModel.kt
- Prayer times (computed locally from device time/hardcoded demo)
- Countdown timer via `StateFlow`
- Daily progress state

#### [NEW] ui/quran/QuranViewModel.kt
- Fetch surah list
- Search/filter

#### [NEW] ui/detail/SurahDetailViewModel.kt
- Load ayahs + translation
- Audio playback (MediaPlayer per ayah)
- Bookmark toggle (Room)

---

### Screens

#### [NEW] ui/home/HomeScreen.kt
- Neumorphic prayer time card (current prayer + countdown)
- 2×2 grid menu (Daily Duas, Qibla, Schedule, Mosque)
- Daily progress section with `ProgressRing`
- Ayat of the Day card

#### [NEW] ui/quran/QuranScreen.kt
- `NeumorphicSearchBar`
- `LazyColumn` of surah list items (neumorphic card per row)

#### [NEW] ui/detail/SurahDetailScreen.kt
- `LazyColumn` of ayah cards
- Arabic text (right-aligned, large Amiri font)
- Translation below
- Play/Pause + Bookmark icon per card

---

### Navigation

#### [NEW] navigation/NavGraph.kt
`NavHost` with routes: `home`, `quran`, `detail/{surahNumber}`.

#### [NEW] MainActivity.kt
Single-activity entry, sets up `NavHost`, handles system bar theming.

---

## Verification Plan

### Automated / Build Check
```
# From d:\robby\quran (project root):
./gradlew assembleDebug
```
A successful `BUILD SUCCESSFUL` confirms all Kotlin compiles, Compose, Retrofit, Room annotations are correct.

### Manual Testing (Android Studio / Emulator)
1. Open project in Android Studio Hedgehog or later.
2. Run on emulator API 30+.
3. **Home Screen** — verify neumorphic card renders, countdown ticks, progress rings show.
4. **Quran Screen** — surah list loads from API; search filters correctly.
5. **Surah Detail** — ayahs render with Arabic right-aligned; tap ▶ to stream audio.
6. **Bookmarks** — tap bookmark icon; re-open app → persists.
7. **Dark Mode** — switch system to Dark → neumorphic dark palette applies.
