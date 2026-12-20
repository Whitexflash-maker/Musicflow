# Musicflow

**Your Music. Your Flow.**

Musicflow is an Android music app built with Kotlin and Jetpack Compose. The goal is a premium, dark, music-focused experience with its own identity: personalised discovery like YouTube Music, and polished playback like Spotify, without copying either.

> **Status: early.** The code for theme, four-tab navigation, device music library, background playback and a basic mini player builds on GitHub Actions and its unit tests pass. Nothing has been tried on a phone yet. See [docs/ROADMAP.md](docs/ROADMAP.md) for exactly what is done and what is not.

## Planned stack

Kotlin, Jetpack Compose, Material 3, Clean Architecture + MVVM, Media3 ExoPlayer with `MediaSessionService`, Room, DataStore, Coroutines/StateFlow, Hilt, Retrofit (only when a backend is needed).

## Music sources and copyright

Musicflow only plays music that is legal to play:

- audio files the user owns and stores on the device,
- public-domain music,
- properly licensed music and legal music APIs.

It does not scrape Spotify or YouTube Music, and it does not bypass DRM, subscriptions, authentication or download restrictions. Sources will sit behind a provider interface so that new legal providers can be added later. If no licensed streaming API is available, local playback comes first.

## Repository layout (current)

```
app/                       the Android app (single module for now)
  src/main/java/com/musicflow/app/
    core/util/             small shared helpers
    domain/                Song model and the SongRepository interface
    data/local/            reads music files through MediaStore
    playback/              background playback service and the app's connection to it
    di/                    Hilt modules
    designsystem/          theme (dark and light) and shared components
    navigation/            bottom bar, nav host, app shell
    feature/               home, search, library, player (mini player), profile
branding/logo/             original logo and icon exports
docs/ROADMAP.md            roadmap, decisions, limitations, feature status
.github/workflows/         GitHub Actions build
```

## Building

Development happens from an Android phone, so builds run on GitHub Actions.

1. Open the repository on GitHub, go to **Actions**, and choose the **Android CI** workflow.
2. A run starts on every push to `main`. You can also start one with **Run workflow**.
3. When the run succeeds, open it and download the **musicflow-debug-apk** artifact at the bottom of the page. Unzip it and install the APK.
4. If the run fails, open it. The summary at the top has a short error excerpt, and the **build-log** artifact has the full log.
