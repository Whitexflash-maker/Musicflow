# Musicflow

**Your Music. Your Flow.**

Musicflow is an Android music app built with Kotlin and Jetpack Compose. The goal is a premium, dark, music-focused experience with its own identity: personalised discovery like YouTube Music, and polished playback like Spotify, without copying either.

> **Status: just started.** The repository contains the brand assets and the roadmap only. There is no app code yet, so nothing here can be built or run. See [docs/ROADMAP.md](docs/ROADMAP.md) for exactly what is planned and what is not done.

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
branding/
  logo/          original logo and icon exports
  android-res/   Android launcher icon resources (will move into app/src/main/res)
docs/
  ROADMAP.md     roadmap, limitations, feature status
```

## Building

Development happens from an Android phone, so builds will run on GitHub Actions and publish an APK as a build artifact. The workflow does not exist yet; it is the first item on the roadmap.
