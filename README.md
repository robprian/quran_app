# Quran App — Walkthrough

## What Was Built

A complete **Kotlin + Jetpack Compose** Android project at `d:\robby\quran` implementing a neumorphic spiritual Quran app.

---

## Project Structure

```
d:\robby\quran\
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties
└── app/
    ├── build.gradle.kts           ← all dependencies
    └── src/main/
        ├── AndroidManifest.xml
        ├── res/values/
        │   ├── strings.xml
        │   └── themes.xml
        └── java/com/quran/app/
            ├── MainActivity.kt
            ├── navigation/NavGraph.kt
            ├── ui/theme/
            │   ├── Color.kt        ← neumorphic palette
            │   ├── Theme.kt        ← CompositionLocal `NeuColors`
            │   └── Type.kt         ← typography scale
            ├── ui/components/
            │   ├── NeumorphicCard.kt
            │   ├── NeumorphicButton.kt
            │   ├── NeumorphicSearchBar.kt
            │   └── ProgressRing.kt
            ├── ui/home/
            │   ├── HomeScreen.kt
            │   └── HomeViewModel.kt
            ├── ui/quran/
            │   ├── QuranScreen.kt
            │   └── QuranViewModel.kt
            ├── ui/detail/
            │   ├── SurahDetailScreen.kt
            │   └── SurahDetailViewModel.kt
            ├── data/api/
            │   ├── ApiModels.kt
            │   ├── AlQuranService.kt
            │   └── RetrofitClient.kt
            ├── data/local/
            │   ├── BookmarkEntity.kt
            │   ├── BookmarkDao.kt
            │   ├── QuranDatabase.kt
            │   └── PreferencesManager.kt
            ├── data/repository/QuranRepository.kt
            └── domain/model/
                ├── SurahInfo.kt
                └── AyahItem.kt
```

---

## Key Design Decisions

### Neumorphic Shadow Engine
`NeumorphicCard.kt` uses `android.graphics.BlurMaskFilter` via `drawIntoCanvas` — the correct approach for real
blurred shadows in Compose (not CSS box-shadow simulation):

- **Light shadow** → offset top-left, white color, blurred
- **Dark shadow** → offset bottom-right, `#A3B1C6`, blurred
- **Solid background** drawn on top → only shadow edges peek out around the card

`NeumorphicButton` inverts the shadow on press (debossed), with a spring-animated scale for tactile feedback.

### Theme System
`NeuColors` is passed through `CompositionLocal` (`LocalNeuColors`) so any composable can access `MaterialTheme.neu.*` for context-aware light/dark values without threading state manually.

### Prayer Countdown
`HomeViewModel` runs a 1-second coroutine loop computing the delta from the current time to the next prayer in the hardcoded schedule. No GPS/network required for the demo.

### Audio
`SurahDetailViewModel` uses **Media3 ExoPlayer** per ayah. Tapping the same playing ayah pauses it; tapping a different one stops the previous player and creates a new one. Audio URLs follow the CDN pattern:
```
https://cdn.islamic.network/quran/audio/128/ar.alafasy/{globalAyahNumber}.mp3
```

---

## How to Open in Android Studio

1. Open **Android Studio** (Hedgehog / Iguana or later)
2. **File → Open** → select `d:\robby\quran`
3. Wait for Gradle sync to complete (first sync downloads ~400 MB of dependencies)
4. Select an emulator (API 30+ recommended) or connect a device
5. Press **Run ▶**

> [!IMPORTANT]
> The app needs an internet connection to fetch surah data from `api.alquran.cloud` and stream audio from `cdn.islamic.network`.

---

## Screens Summary

| Screen | Features |
|--------|----------|
| **Home** | Live prayer countdown · 2×2 quick menu · animated progress rings · Ayat of the Day |
| **Qur'an** | Full 114-surah list · debossed search bar · number badges · type/verse count |
| **Surah Detail** | Right-aligned Arabic (24sp) · translation · per-ayah ▶/⏸ · bookmark toggle |

---

## Dark Mode

Switch the system theme to **Dark** — the neumorphic dark palette (`#1E2530` background, `#2D3748` / `#0D1117` shadows) activates automatically via `isSystemInDarkTheme()`.
