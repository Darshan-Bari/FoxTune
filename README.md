# FoxTune

**Your music, uninterrupted.**

FoxTune is a minimal Android hub for music streaming websites. It uses **Mozilla GeckoView** with strict content blocking (uBlock-style filter lists + Enhanced Tracking Protection), per-service isolated sessions, and background playback.

## Stack

| Layer | Choice |
|-------|--------|
| UI | Jetpack Compose (Material 3, AMOLED dark theme) |
| Browser | GeckoView 135 (`org.mozilla.geckoview:geckoview`) |
| Ad blocking | GeckoView `ContentBlocking` (STRICT ETP) + downloadable EasyList / uBO lists |
| Sessions | Separate `GeckoSession` + `contextId` per service |

> **Note:** The PRD specifies Flutter for the UI layer. This repo uses **native Compose** instead so GeckoView, MediaSession, and content blocking stay in Kotlin without platform channels. Flutter is optional for a future rewrite of screens only.

## Features (MVP)

- Home screen with YouTube Music, Spotify Web, JioSaavn, SoundCloud
- Full-screen GeckoView browser with auto-hiding toolbar
- Per-service cookie/session isolation (toggle in Settings)
- Filter list updates (EasyList, EasyPrivacy, uBlock filters)
- Foreground service + MediaSession scaffold for background playback

## Requirements

- Android 8.0+ (API 26)
- Android Studio with JDK 17+ (project uses Android Studio JBR)
- ~150 MB free storage (GeckoView libraries)

## Build

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
cd path\to\foxtune
.\gradlew.bat assembleDebug
```

Install the APK from `app/build/outputs/apk/debug/`.

## Project layout

```
app/src/main/java/com/example/foxtune/
├── engine/          GeckoViewManager, AdBlocker, FilterUpdateManager
├── model/           MusicService
├── ui/              Compose screens & theme
├── service/         MediaPlaybackService
└── FoxTuneApplication.kt
```

## Roadmap (from PRD)

- [ ] PiP for video
- [ ] Custom “Add Service” cards
- [ ] Light theme toggle
- [ ] Wire downloaded filter files into GeckoView blocklists
- [ ] Spotify Web / Widevine compatibility spike

## License

Third-party: Mozilla GeckoView, filter list authors (EasyList, uBlock Origin). See app About for full notices when implemented.
