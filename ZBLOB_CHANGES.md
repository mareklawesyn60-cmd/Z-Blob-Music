# Z-Blob Music — unofficial fork of SimpMusic

Z-Blob Music is an **unofficial fork** of [SimpMusic](https://github.com/maxrave-dev/SimpMusic)
by maxrave-dev, based on SimpMusic 2.9.0. It is not the official SimpMusic app and is not
affiliated with its creators. The original project keeps all credit for the base app;
this fork only adds the features below. Licensed under GPL-3.0, same as SimpMusic
(see `LICENSE`). The full corresponding source code is this repository.

## What this fork adds

- **Audio / Music video switch like Spotify Premium** — "Audio" is the real audio track
  with the original album cover and audio length; "Teledysk" (music video) is the real,
  separate official video with its own length (e.g. Lady Gaga "Paparazzi": audio ~3 min,
  video ~7 min). One tap switches both ways and lands on the same moment of the song,
  including video intros (SponsorBlock intro/break data; intros are never skipped).
- **Automatic mode** (Settings → Playback): Audio / Music video / Last used. The main
  player switch always wins; automations never fight it or bounce between versions.
- **Albums play real audio** — for every album track the app finds the real audio version
  itself; every track shows the album cover; every album track is matched.
- **Video-only tracks** (no audio version exists) play the video's sound under the album
  cover in Audio mode and the real video in Music video mode.
- **Synced lyrics during music videos** that wait through intros and breaks instead of
  drifting; video captions/translations off by default (no yellow translated lines).
- **Shared likes and downloads** for the audio/video pair, no duplicates in Favorites.
- **Queue like Spotify/YouTube Music** — smooth drag reorder with a ≡ handle, swipe left
  to remove, swipe right to play next, multi-select of several tracks, note/film badges
  in the queue only, swipe-action setting (4 options), optional automatic radio.
- **Track menu as a tile grid** (also without liquid glass) without duplicating player
  controls: Download, Add to playlist, Play next, Add to queue, Artists, Album, Radio,
  Share, Choose cover, Sleep timer, Speed & pitch (also with crossfade), Block.
- **Choose cover** — pick from several real covers (Apple Music/iTunes, Deezer, YouTube
  Music thumbnail); the choice is remembered per track and audio/video pair, with an
  "Automatic" option to reset.
- **Working sleep timer** (time / end of track / end of queue / track count / custom),
  speed and pitch sheets.
- **Artist discography closest to Spotify without a key** — Singles/Albums from
  Deezer + Apple Music catalogs, playback from YouTube Music, album page looks like the
  original SimpMusic; covers like Spotify without a key (Apple Music → Deezer → YouTube).
- **Settings cleanup** — no Discord section, no official updates/blog; "About" screen
  with an "Inspirations" section crediting SimpMusic.
- **Liquid glass only where it belongs** — account window, track menu, sleep timer,
  speed/pitch, artists sheet and cover picker always use the real SimpMusic liquid-glass
  effect, uniformly, without the blue tint; everything else stays like the original,
  including blue settings switches.
- **Choose music video / Choose audio** with search, remembered per track; **Lyrics** tile
  with source switching, extra sources, internet search and custom lyrics; track menu as
  3 tiles per row with an **Effects** tile opening Settings; playlist Edit/Done mode with
  left ≡ handles; square covers and full titles in search; **download choice**
  (audio only / video only / both) with offline Audio/Video switching; full Polish
  translation; double-tap 10 s seek in the old video player; separate Z2Blob Music variant.
- **Z-Blob Music name and icons** (Z-Blob with Play / without Play first in the icon
  picker on Android; Z-Blob icon on desktop), Z-Blob badge in the Android playback
  notification.

## Platforms

- **Android** — release APK (full-arm64), versioned 1.0, 1.1, … (current: 2.0.4).
- **Windows / macOS / Linux** — desktop app (Compose Multiplatform + mpv) with the same
  shared features; packaged with Conveyor (Windows .msix offline installer zip,
  macOS .dmg, Linux .AppImage) by the `desktop-package` GitHub Actions workflow.
- **iOS** — the upstream project has an iOS target and a GitHub Actions workflow
  (`ios-ipa.yml`) that builds an **unsigned** IPA on a macOS runner; users sign it
  themselves (AltStore, Sideloadly). It cannot be built on Linux/Windows, and a signed
  App Store build would need an Apple developer account.

## Building

Standard Gradle build of the upstream project. Android: `./gradlew :androidApp:assembleRelease`.
Desktop packages: see `.github/workflows/desktop-package.yml` (Conveyor cross-builds
Windows/macOS/Linux from Linux; the macOS .dmg wrap runs on a macOS runner).

## Licence and attribution

GPL-3.0 (see `LICENSE`). Based on SimpMusic by maxrave-dev and contributors:
https://github.com/maxrave-dev/SimpMusic — thank you for the open-source project
this fork builds on. "Packaged with Conveyor" (https://hydraulic.dev) for desktop builds.
