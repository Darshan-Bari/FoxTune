# FoxTune

**Your music, uninterrupted.**

FoxTune is a minimal Android hub for music streaming websites. It uses standard Android **WebView** with network-level content blocking (uBlock-style filter lists), background audio support, custom fullscreen video integration, and persistent sessions.

## Stack

| Layer | Choice |
|-------|--------|
| UI | Jetpack Compose (Material 3, AMOLED dark theme) |
| Browser | Standard Android `WebView` |
| Ad blocking | Custom `AdBlocker` checking network requests (`shouldInterceptRequest`) + cosmetic script injections |
| Sessions | Separate `WebView` instances per service |

> **Note:** The PRD specifies Flutter for the UI layer. This repo uses **native Compose** instead so WebView, MediaSession, and content blocking stay in Kotlin without platform channels. Flutter is optional for a future rewrite of screens only.

## Features (MVP)

- Home screen with YouTube Music, Spotify Web, JioSaavn, SoundCloud
- Full-screen browser powered by Android WebView with immersive video and auto-hiding toolbar
- Per-service cookie/session isolation (toggle in Settings)
- Filter list updates (EasyList, EasyPrivacy, uBlock filters)
- Foreground service + MediaSession scaffold for background playback

## Requirements

- Android 8.0+ (API 26)
- Android Studio with JDK 17+ (project uses Android Studio JBR)
- ~30 MB free storage (lightweight without heavy external browser engines)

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
├── engine/          WebViewManager, AdBlocker, FilterUpdateManager
├── model/           MusicService
├── ui/              Compose screens & theme
├── service/         MediaPlaybackService
└── FoxTuneApplication.kt
```

## Roadmap (from PRD)

- [ ] PiP for video
- [ ] Custom “Add Service” cards
- [ ] Light theme toggle
- [x] Wire downloaded filter files into WebView blocklists
- [ ] Spotify Web / Widevine compatibility spike

## License

Third-party: Filter list authors (EasyList, uBlock Origin). See app About for full notices when implemented.
