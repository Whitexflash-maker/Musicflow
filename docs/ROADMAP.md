# Musicflow roadmap

Last updated: 2026-12-21. "CI build OK" means the GitHub Actions build compiled the code and the unit tests passed (run on commit 1c7e10d). It does **not** mean the feature has been tried on a phone; nothing has been yet. Every feature below is **Not started** unless this file says otherwise.

## Feature status

| Area | Status |
|---|---|
| Brand: logo and launcher icon assets | Done (assets only, not yet used in an app) |
| Project skeleton, Hilt, Material 3 theme (dark and light) | CI build OK. Not yet seen on a device |
| Bottom navigation with Home, Search, Library, Profile | CI build OK. Not yet seen on a device. Home, Search and Profile are honest "not built yet" placeholders |
| GitHub Actions build that produces an APK | Works: the CI run builds the debug APK |
| Launcher icon from the Musicflow logo | Written, not yet seen on a device |
| Unit tests | 12 tests (3 navigation, 5 duration-format, 2 crash report, 2 repeat mode and progress) in the source; the CI build ran them and passed |
| Local audio library (scan files on the device) | CI build OK, **not tried on a device**. Reads MediaStore after the user grants permission; shown in the Library tab, sorted by title |
| Background playback (Media3 + `MediaSessionService`) | CI build OK, **not tried on a device**. Tap a song to play the whole library as the queue; media notification and lock-screen controls come from Media3 |
| Mini player | Seen working in a phone recording (artwork, title, play/pause, notification). Tap opens the full player (new, not yet tried). Missing: shuffle and repeat buttons, device output indicator, art-based background |
| Glass look (floating mini player and bottom bar blur the content behind them) | CI build OK, **not tried on a device**. Uses Haze 1.3.1. Blur needs Android 12+; older phones get a mostly solid colour. Blur strength, tint and a lighter mode are not adjustable yet (planned for the Profile/settings step) |
| Full Now Playing screen | CI build OK, **not tried on a device**: large artwork over a blurred copy of itself (Android 12+; plain background on older phones), seek bar, previous, play/pause, next, shuffle, repeat. Missing: like, queue, lyrics and effects tabs, output selection, animated artwork |
| Queue, shuffle, repeat | Shuffle and repeat (off / all / one) are in the Now Playing screen, CI build OK, not tried on a device. The queue list is not built |
| Playlists, likes, recently played (Room) | Not started |
| Home screen with recommendation sections | Not started |
| Search, Library, Profile | Not started |
| Sleep timer, playback speed, equalizer, audio quality | Not started |
| Lyrics (synced `.lrc` files) | Not started |
| Offline downloads | Not started (needs a legal source) |
| Online catalogue and streaming | Not started (needs a legal source and API access) |

## Phases

Each phase ends with a build, a test run where tests exist, and an update of this file.

1. **Foundation.** Gradle modules (`app`, `core`, `data`, `domain`, `feature/*`, `playback`, `database`, `network`, `designsystem`), Hilt, theme, navigation shell with four tabs, CI that builds a debug APK.
2. **Local playback.** Read audio files with MediaStore, play them with Media3 in a foreground `MediaSessionService`, and show a persistent mini player.
3. **Now Playing.** Full player with artwork, seek bar, shuffle, repeat, like, queue editing.
4. **Library data.** Room database for playlists, likes and listening history, with DataStore for settings.
5. **Home and discovery.** A simple, extensible recommendation engine that uses the user's own listening history: recently played, forgotten favourites, mixes, mood and genre groups. Sections that need an online catalogue (for example "Trending") stay hidden until a real source exists.
6. **Search and extras.** Search over songs, artists, albums and playlists; sleep timer, playback speed, equalizer integration, audio quality settings.
7. **Lyrics.** Show lyrics from `.lrc` files next to the audio, and plain text where available.
8. **Online sources.** A `MusicSource` provider interface, then one legal provider (candidates: public-domain and Creative Commons catalogues). Offline download only for tracks whose licence allows it.

## Decisions

- **One Gradle module for now.** The app starts as a single `app` module organised by package (`designsystem`, `navigation`, `feature/*`; `domain`, `data`, `playback`, `database`, `network` are added when they have code). Splitting into Gradle modules comes later, once the code exists to split. This keeps the first build simple, because builds cannot be run on the development side.
- **Conservative library versions.** AGP 8.7.3, Kotlin 2.0.21, KSP 2.0.21-1.0.28, Hilt 2.52, Compose BOM 2024.10.01, Gradle 8.10.2. They are a known-compatible set. They are older than the latest releases and will be raised once the build is green.
- **Haze 1.3.1 for the glass blur.** Haze is Apache-2.0. Haze 2.x needs a much newer Kotlin and Compose than this project uses, so the last 1.x line that fits is used. Its Android 12+ blur needs no extra setup; older phones get a solid fallback.
- **Theme follows the system** light or dark setting for now. The in-app switch arrives with the Profile and settings screen.
- **minSdk 24**, so older entry-level phones are covered.
- **Playback queue = the whole library**, in title order, starting at the tapped song. Shuffle and queue editing come with the Now Playing step.
- **Album art** is read from MediaStore's album-art URI. It is an older Android API that works on most phones, but a phone that no longer serves it will show the music-note icon instead.
- **Media3 1.5.1** for playback, **Coil 2.7.0** for images.

## Known limitations

- There is no licensed catalogue like Spotify's or YouTube Music's. Until a legal API is connected, every song in the app comes from files on the device, so "Trending" and similar global sections cannot show real data.
- Recommendations start as simple rules over the local listening history. They are not machine learning.
- The library list loads once when the Library tab opens. Files added later appear after the app is reopened; automatic refresh is not built yet.
- Very large libraries (thousands of songs) are all sent to the player as one queue. This is untested and may be slow on weak phones.
- Any legal online provider will need API keys or terms that the project owner must accept.
- Playback was seen working on one device recording (song plays, mini player and notification appear), but in another recording the app closed right after tapping a song. The cause is not known yet. A crash report dialog and a playback error line in the mini player were added to capture it.
- Development is done from a phone. There is no local emulator, so testing means installing the APK built by GitHub Actions.
- Entry-level Android phones are the performance target, so animations and image loading are kept light.
