# Lyryx — Music Player with Synchronized Lyrics

Lyryx is an Android karaoke player that synchronizes lyrics word by word. Load a local track, let the app find and align its lyrics, and sing along as every word lights up in time with the music.

### ✨ Features
- Local audio playback (MP3, FLAC, WAV, M4A)
- Track discovery from file metadata or via Deezer search
- Word-by-word lyric synchronization (word-synced LRC)
- Automatic forced-alignment fallback for songs without ready word timings
- Optional vocal separation for higher alignment quality
- English & Russian UI

### 🛠 Tech Stack
- **UI & Architecture**: Kotlin, Jetpack Compose, Material 3, Navigation 3, Dagger Hilt
- **Audio Engine**: Jetpack Media3 (ExoPlayer, MediaSession)
- **Networking & Storage**: Ktor Client, Retrofit, kotlinx.serialization, Room Database
- **APIs & Cloud Services**:
  - **[Deezer API](https://developers.deezer.com/api)** — Track discovery & metadata
  - **[LRCLIB](https://lrclib.net/)** — Word-synced, synced & plain lyrics (word-level timings parsed from the `lyricsfile` YAML)
  - **[LRCMux](https://lrcmux.dev)** — Word-level lyrics fallback
  - **[Supabase](https://supabase.com/)** — Storage, Auth & Edge Functions (LRCLIB search, word-lyrics parsing)
  - **Yandex Cloud** — Forced-alignment processing (container)
- **Localization**: English, Russian

## 🎥 Demonstration

![Lyryx Demo](preview2.gif)