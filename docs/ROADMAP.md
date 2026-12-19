# Musicflow roadmap

Last updated: 2026-12-19. Every feature below is **Not started** unless this file says otherwise.

## Feature status

| Area | Status |
|---|---|
| Brand: logo and launcher icon assets | Done (assets only, not yet used in an app) |
| Project skeleton, Hilt, Material 3 theme (dark and light) | Not started |
| GitHub Actions build that produces an APK | Not started |
| Local audio library (scan files on the device) | Not started |
| Background playback (Media3 + `MediaSessionService`) | Not started |
| Mini player | Not started |
| Full Now Playing screen | Not started |
| Queue, shuffle, repeat | Not started |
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

## Known limitations

- There is no licensed catalogue like Spotify's or YouTube Music's. Until a legal API is connected, every song in the app comes from files on the device, so "Trending" and similar global sections cannot show real data.
- Recommendations start as simple rules over the local listening history. They are not machine learning.
- Any legal online provider will need API keys or terms that the project owner must accept.
- Development is done from a phone. There is no local emulator, so testing means installing the APK built by GitHub Actions.
- Entry-level Android phones are the performance target, so animations and image loading are kept light.
