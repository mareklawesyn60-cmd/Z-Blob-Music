<div align="center">
<img src="composeApp/icon/zblob_app_icon_512.png" width="160" alt="Z-Blob Music logo">
<h1>Z-Blob Music 💚</h1>
<p><b>Prawdziwe audio z okładką albo prawdziwy teledysk — jedno tapnięcie, jak w Spotify Premium, bez Premium.</b></p>
<p><b>Real audio with the album cover or the real music video — one tap, like Spotify Premium, without Premium.</b></p>
</div>

**Z-Blob Music** to nieoficjalny fork [SimpMusic](https://github.com/maxrave-dev/SimpMusic)
(baza SimpMusic 2.9.0, licencja GPL-3.0) z przełącznikiem Audio/Teledysk, prawdziwym audio
przy albumach, kolejką jak w Spotify, wyborem okładki, wyłącznikiem czasowym i wieloma innymi
funkcjami. To nie jest oficjalna aplikacja SimpMusic. Oryginalne README SimpMusic znajduje się
poniżej, dla atrybucji i podziękowania twórcom.

**Z-Blob Music** is an unofficial fork of [SimpMusic](https://github.com/maxrave-dev/SimpMusic)
(based on SimpMusic 2.9.0, GPL-3.0) with an Audio/Music video switch, real-audio album
playback, a Spotify-like queue, cover picker, sleep timer and much more. This is not the
official SimpMusic app. The original SimpMusic README follows below for attribution and
thanks to its creators.

<p align="center">
<img src="asset/zblob-screenshots/01-odtwarzacz-audio-teledysk.png" width="260" alt="Odtwarzacz z przełącznikiem Audio/Teledysk">
<img src="asset/zblob-screenshots/02-menu-utworu-kafelki.png" width="260" alt="Menu utworu jako siatka kafelków">
</p>

## Pobieranie / Download

- **Android:** `Z-Blob-Music-2.0.4-full-arm64-release.apk` w sekcji Releases tego repozytorium (najnowsza wersja: 2.0.4).
- **Windows / macOS / Linux:** przenośne paczki `.zip` 1.5.8 w sekcji Releases — rozpakuj i uruchom, bez instalatora.
- **iOS:** niepodpisany IPA budowany w CI, do samodzielnego podpisania (AltStore/Sideloadly).

- **Android:** `Z-Blob-Music-2.0.4-full-arm64-release.apk` in this repository's Releases (latest version: 2.0.4).
- **Windows / macOS / Linux:** portable 1.5.8 `.zip` packages in Releases — unzip and run, no installer.
- **iOS:** unsigned IPA built in CI, sign it yourself (AltStore/Sideloadly).

## Licencja / License

GPL-3.0, tak jak SimpMusic. Dziękujemy twórcom SimpMusic (maxrave-dev) za oryginalną aplikację.
GPL-3.0, same as SimpMusic. Thank you to the SimpMusic creators (maxrave-dev) for the original app.

## Funkcje Z-Blob Music (dodane względem SimpMusic)

- Przełącznik **Audio / Teledysk** jak w Spotify Premium: Audio to prawdziwe audio z oryginalną okładką albumu, Teledysk to prawdziwy, oficjalny teledysk o własnej długości (np. „Paparazzi”: audio ok. 3 min, teledysk ok. 7 min).
- Główny przełącznik w odtwarzaczu jest najważniejszy; automaty nie walczą z nim i nie powodują skakania między audio a teledyskiem.
- Tryb automatyczny w Ustawienia → Odtwarzanie: **Audio / Teledysk / Ostatnio używany**; przy Audio każda kolejna piosenka zaczyna jako audio.
- Przy albumie aplikacja sama znajduje prawdziwe audio dla każdego utworu, także kolejnych; każdy utwór albumu ma okładkę albumu i każdy utwór ma być znaleziony.
- Rozpoznawanie pary audio↔teledysk po artyście i tytule oraz oficjalnym źródle; odrzucane są lyric video, live, remix, cover, karaoke i samo audio z okładką; przy braku pewności komunikat zamiast zgadywania.
- Utwór bez teledysku: przygaszony segment „Teledysk” i komunikat „Ten utwór nie ma teledysku”, audio gra dalej.
- Utwór istniejący tylko jako teledysk: w trybie Audio dźwięk teledysku gra pod okładką albumu i jest oznaczony jako audio; w trybie Teledysk prawdziwe wideo.
- Przełączanie trafia w ten sam moment piosenki, nie ten sam czas: wstęp teledysku doliczany z bazy SponsorBlock albo przybliżenia; wstęp i przerwy nie są pomijane.
- Tekst synchronizowany przy teledysku stoi podczas wstępu i przerw i rusza z melodią, bez rozjeżdżania.
- Napisy w teledysku domyślnie wyłączone; żółte tłumaczenia napisów nie pokazują się same, opcja tłumaczenia napisów w ustawieniach.
- Buforowanie: druga wersja utworu znajdowana zawczasu w tle, przy albumie przygotowywany też następny utwór; zbuforowane fragmenty zostają w pamięci podręcznej.
- Przycisk Audio/Teledysk dopasowany do każdego z czterech stylów odtwarzacza (Spotify, M3 Expressive, Apple Music, SoundCloud), w obu trybach płynnego szkła; bez kreski między segmentami, styl jak dolny pasek nawigacji.
- Znaczki nutka/film przy utworach tylko w widoku kolejki; przycisk przy utworze działa tak samo jak główny przełącznik.
- Kolejka jak w Spotify/YouTube Music: płynne przeciąganie bez skakania, uchwyt ≡ do łapania i przeciągania, zaznaczanie kilku utworów, swipe w lewo usuwa z kolejki, swipe w prawo „odtwórz jako następny”, grającej piosenki swipe nie usuwa; znaczki swipe na przezroczystym tle.
- Ustawienie „Akcja swipe” (4 opcje: automatycznie, ostatnio używane, zawsze dodaj do kolejki, zawsze odtwórz jako następny) i opcja wyłączenia automatycznego radia z jednej piosenki.
- Opcje utworu i gest swipe już w podpowiedziach wyszukiwania, bez zatwierdzania lupką.
- Menu utworu jako siatka kafelków (także przy wyłączonym płynnym szkle), bez duplikatów z odtwarzacza: Pobierz, Dodaj do playlisty, Odtwórz następny, Dodaj do kolejki, Artyści, Album, Włącz radio, Udostępnij, Wybierz okładkę, wyłącznik czasowy, prędkość i tonacja (także przy crossfade), blokowanie utworu lub artysty.
- **Wybierz okładkę**: kilka okładek do wyboru (Apple Music/iTunes, Deezer, miniatura YouTube Music), wybór zapamiętany dla utworu i pary audio/teledysk, wygrywa w odtwarzaczu, miniplayerze, kolejce, listach i powiadomieniu na ekranie blokady; „Automatyczna” wraca do domyślnej.
- Okładki jak ze Spotify bez klucza (Apple Music/iTunes, Deezer, YouTube Music), tylko pewne dopasowania, nigdy puste miejsce.
- Sekcje **Single / Albumy** na stronie wykonawcy najbliżej Spotify bez klucza (Deezer + Apple Music, odtwarzanie z YouTube Music), wygląd strony albumu jak w oryginalnym SimpMusic, inna tylko zawartość; np. „The Fame Monster (Deluxe Edition)” Lady Gagi jako całość.
- Wspólne polubienia i pobrania pary audio↔teledysk w obie strony; w Ulubionych i pobranych jedna piosenka występuje raz, bez dubli.
- Wyłącznik czasowy, który działa poprawnie: po czasie, na końcu utworu, na końcu kolejki, po liczbie utworów, własny czas; widać aktywny wyłącznik i pozostały czas, da się anulować.
- Płynne szkło tylko na wybranych elementach, prawdziwym mechanizmem SimpMusic, jednolicie jak w iOS i bez niebieskiego efektu: okienko konta, menu utworu, wyłącznik czasowy, prędkość/tonacja, arkusz artystów, arkusze wyboru okładki, teledysku i audio; reszta jak w oryginalnym SimpMusic, przełączniki w ustawieniach niebieskie jak w oryginale.
- Nazwa Z-Blob Music, ikony Z-Blob z Play (domyślna) i Z-Blob bez Play na początku listy ikon, potem ikony SimpMusic; znaczek Z-Blob Music w powiadomieniu na ekranie blokady zamiast nutki.
- Porządek w ustawieniach: bez starego ustawienia wideo, bez aktualizacji i bloga twórców, bez sekcji Discord; ekran „O nas” z sekcją „Inspiracje”, małym znaczkiem SimpMusic i linkiem do oryginału.
- **Wybierz teledysk** i **Wybierz audio** z wyszukiwaniem, gdy automatyka źle dobierze wersję; wybór zapamiętany dla utworu i pary audio/teledysk, „Automatyczny” wraca do automatycznego doboru.
- Kafelek **Tekst**: informacje o tekście, zmiana źródła, dodatkowe źródła, szukanie tekstu w internecie i wpisanie własnego tekstu (także LRC), zapamiętanego dla utworu.
- Menu utworu: siatka **3 kafelków w rzędzie**, także bez płynnego szkła; bez edycji kafelków. Kafelek **Efekty** otwiera prawdziwe Ustawienia przy efektach.
- Własna playlista: przycisk **Edytuj/Gotowe**, dopiero w edycji uchwyt ≡ po lewej stronie utworu i swipe w lewo usuwający utwór z playlisty; rząd przycisków z Play dokładnie na środku, plus otwiera wyszukiwarkę utworów do dodania.
- Kolejka i playlista przeciągane bez nachodzenia wierszy; po upuszczeniu lista nie skacze do góry; przewijanie przy krawędzi wolniejsze w małej kolejce odtwarzacza i szybsze na pełnym ekranie kolejki.
- Wyszukiwarka: wszędzie kwadratowa okładka jak ze Spotify i cały, nieucięty tytuł (podpowiedzi i wszystkie filtry, w tym Filmy).
- **Wybór przy pobieraniu**: Tylko audio / Tylko teledysk / Audio i teledysk; po pobraniu przełączanie Audio/Teledysk działa offline w tym samym momencie piosenki, bez dubli w Ulubionych i Pobranych.
- Wszystkie opcje i funkcje przetłumaczone na polski (zasoby językowe, inne języki zachowane pod publikację).
- Stary odtwarzacz wideo bez przycisków -5 s/+5 s; tylko podwójne kliknięcie w lewą/prawą połowę wideo albo okładki przewija o 10 s.
- Powiadomienie odtwarzacza znika po wyłączeniu aplikacji i nie pojawia się samo.
- Osobny wariant **Z2Blob Music** z tego samego kodu, z własnymi danymi, instalowany obok Z-Blob Music.
- Platformy: Android (APK), Windows, macOS i Linux (paczki przenośne z tego samego kodu); iOS jako niepodpisany IPA budowany w CI.

## Z-Blob Music features (added on top of SimpMusic)

- **Audio / Music video** switch like Spotify Premium: Audio is the real audio track with the original album cover, Music video is the real official video with its own length (e.g. “Paparazzi”: audio ~3 min, video ~7 min).
- The main player switch has the final say; automation never fights it or makes playback jump between audio and video.
- Automatic mode in Settings → Playback: **Audio / Music video / Last used**; with Audio, every next song starts as audio.
- For albums, the app finds the real audio for every track by itself, including upcoming tracks; every album track shows the album cover and every track is found.
- Audio↔video pair matching by artist and title from official sources; lyric videos, live, remixes, covers, karaoke and audio-only uploads are rejected; when unsure, the app says so instead of guessing.
- A track without a music video: dimmed “Music video” segment and a “This track has no music video” message, audio keeps playing.
- A video-only track: in Audio mode the video sound plays under the album cover and is labelled as audio; in Music video mode the real video plays.
- Switching lands on the same moment of the song, not the same timestamp: video intros are accounted for via SponsorBlock or an estimate; intros and breaks are never skipped.
- Synced lyrics during a music video wait through intros and breaks and move with the melody, without drifting.
- Video subtitles off by default; yellow translated subtitles never appear on their own, with a subtitle-translation option in settings.
- Buffering: the other version of the track is found ahead of time in the background, the next album track is prepared too, and buffered parts stay cached.
- The Audio/Music video button matches each of the four player styles (Spotify, M3 Expressive, Apple Music, SoundCloud) in both liquid-glass modes; no divider between segments, styled like the bottom navigation bar.
- Note/film badges on tracks only in the queue view; the per-track button works exactly like the main switch.
- Spotify/YouTube Music-style queue: smooth dragging without jumping, a ≡ handle to grab and drag, multi-select, swipe left removes from queue, swipe right plays next, the playing song cannot be swiped away; swipe badges on a transparent background.
- “Swipe action” setting (4 options: automatic, last used, always add to queue, always play next) and an option to turn off automatic radio from a single song.
- Track options and swipe gesture already in search suggestions, without confirming the search.
- Track menu as a tile grid (also with liquid glass off), without duplicating the player: Download, Add to playlist, Play next, Add to queue, Artists, Album, Start radio, Share, Choose cover, sleep timer, speed and pitch (also during crossfade), block track or artist.
- **Choose cover**: several covers to pick from (Apple Music/iTunes, Deezer, YouTube Music thumbnail), the choice is remembered for the track and its audio/video pair and wins in the player, mini player, queue, lists and lock-screen notification; “Automatic” returns to the default.
- Spotify-like covers without an API key (Apple Music/iTunes, Deezer, YouTube Music), confident matches only, never an empty slot.
- **Singles / Albums** sections on the artist page as close to Spotify as possible without a key (Deezer + Apple Music, playback from YouTube Music), album page looking like original SimpMusic with only the content changed; e.g. Lady Gaga's “The Fame Monster (Deluxe Edition)” as a whole.
- Shared likes and downloads for the audio↔video pair in both directions; one song appears once in Favorites and downloads, no duplicates.
- A sleep timer that actually works: after a time, at end of track, at end of queue, after a number of tracks, custom time; the active timer and remaining time are visible and can be cancelled.
- Liquid glass only on selected elements, using SimpMusic's real mechanism, uniform like iOS and without a blue tint: account window, track menu, sleep timer, speed/pitch, artists sheet, cover/video/audio picker sheets; everything else like original SimpMusic, settings switches blue like the original.
- Z-Blob Music name, Z-Blob with Play (default) and Z-Blob without Play icons first in the icon list, then SimpMusic icons; Z-Blob Music badge in the lock-screen notification instead of a note.
- Tidy settings: no old video setting, no creator updates/blog, no Discord section; an “About” screen with an “Inspirations” section, a small SimpMusic badge and a link to the original.
- **Choose music video** and **Choose audio** with search when automatic matching picks the wrong version; the choice is remembered per track and audio/video pair, “Automatic” restores automatic matching.
- **Lyrics** tile: lyrics info, source switching, extra sources, searching lyrics on the internet and entering your own lyrics (including LRC), remembered per track.
- Track menu: a grid of **3 tiles per row**, also without liquid glass; no tile editing. The **Effects** tile opens the real Settings at the effects section.
- Your own playlist: an **Edit/Done** button; only in edit mode a ≡ handle on the left of each track and swipe-left to remove from the playlist; button row with Play exactly in the middle, plus opens a track search to add songs.
- Queue and playlist dragging without overlapping rows; the list does not jump to the top after dropping; edge auto-scroll is slower in the small player queue and faster on the full-screen queue.
- Search: square Spotify-like covers and full, untruncated titles everywhere (suggestions and all filters, including Videos).
- **Download choice**: Audio only / Music video only / Audio and music video; after downloading, Audio/Music video switching works offline at the same moment of the song, with no duplicates in Favorites or Downloads.
- All options and features translated into Polish (language resources, other languages kept for publication).
- Old video player without -5 s/+5 s buttons; only double-tapping the left/right half of the video or cover seeks by 10 s.
- The player notification disappears when the app is closed and does not reappear by itself.
- A separate **Z2Blob Music** variant from the same code, with its own data, installed next to Z-Blob Music.
- Platforms: Android (APK), Windows, macOS and Linux (portable packages from the same code); iOS as an unsigned IPA built in CI.

---

<div align="center"> <img src="https://raw.githubusercontent.com/maxrave-dev/SimpMusic/dev/fastlane/metadata/android/en-US/images/featureGraphic.png"> 
<h1>SimpMusic</h1> A FOSS YouTube Music client for Android, iOS and Desktop with many features from<br>Spotify, SponsorBlock, ReturnYouTubeDislike using Compose Multiplatform to develop.  
<br> 
<h3>SimpMusic is now available on iOS</h3>  
<br>  
<a href="https://github.com/maxrave-dev/SimpMusic/releases"><img src="https://img.shields.io/github/v/release/maxrave-dev/SimpMusic"></a> <a href="https://github.com/maxrave-dev/SimpMusic/releases"><img src="https://img.shields.io/github/downloads/maxrave-dev/SimpMusic/total"></a> <br> <br> <a href="https://trendshift.io/repositories/13482" target="_blank"><img src="https://trendshift.io/api/badge/repositories/13482" alt="maxrave-dev%2FSimpMusic | Trendshift" style="width: 250px; height: 55px;" width="250" height="55"/></a>  
<br>  
<br>  
<a href="https://www.producthunt.com/products/simpmusic/reviews?utm_source=badge-product_rating&utm_medium=badge&utm_source=badge-simpmusic" target="_blank"><img src="https://api.producthunt.com/widgets/embed-image/v1/product_rating.svg?product_id=903836&theme=dark" alt="SimpMusic - A&#0032;FOSS&#0032;YouTube&#0032;Music&#0032;client&#0032;for&#0032;Android&#0032;with&#0032;many&#0032;features | Product Hunt" style="width: 242px; height: 108px;" width="242" height="108" /></a>  
<br> <h4>Download</h4> <a href="https://apt.izzysoft.de/packages/com.maxrave.simpmusic/"><img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" width="200"></a> <a href="https://f-droid.org/en/packages/com.maxrave.simpmusic/"><img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" width="200"></a> <a href="https://www.openapk.net/simpmusic/com.maxrave.simpmusic/"><img src="https://www.openapk.net/images/openapk-badge.png" width="200"></a> <a href="https://github.com/maxrave-dev/SimpMusic/releases"><img src="https://raw.githubusercontent.com/NeoApplications/Neo-Backup/034b226cea5c1b30eb4f6a6f313e4dadcbb0ece4/badge_github.png" width="200"></a> <br><sub>On vivo phones, install <code>SimpMusic-full-vivo-*.apk</code> from <a href="https://github.com/maxrave-dev/SimpMusic/releases">Releases</a> for Origin Island and the music widget. It installs as a separate app and can't sit next to Spotify.</sub>  
<h4>Nightly Build</h4> <a href="https://www.simpmusic.org/download/nightly"><img src="https://github.com/maxrave-dev/SimpMusic/actions/workflows/android.yml/badge.svg"></a><br/> <a href="https://www.simpmusic.org/download/nightly"><img src="https://raw.githubusercontent.com/NeoApplications/Neo-Backup/034b226cea5c1b30eb4f6a6f313e4dadcbb0ece4/badge_github.png" width="200"></a> <br>  
<br>  
<a href="https://apps.apple.com/app/id6813831686"><img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/kaout-banner.png?raw=true" alt="kaout: karaoke out of anything playing, from the maker of SimpMusic" width="800"></a>  
</div>   

> [kotlin-footguns](https://github.com/maxrave-dev/kotlin-footguns) — the Kotlin, Compose Multiplatform and desktop JVM traps this project ran into the hard way. Star it if it saves you a night.  
  
## Features ✨️      
- Play music from YouTube Music or YouTube for free, without ads and in the background  
- Available on iOS now (NEW)  
- ListenBrainz scrobbling in every build, and scrobbles made offline are sent once you are back online (NEW)  
- Skip AI-generated artists in radio (NEW)  
- Library sync between your phone and your computer: likes, followed artists, saved albums and podcasts, playlists and listening history  
- Radio builder: pick artists, songs and genres and tune one radio from all of them, plus a daily Replay Mix of the songs you play most  
- 8D audio that moves the song around your head  
- Delete lyrics, and an animated lyrics background that pulses to the beat  
- Choose the app icon (Android), full screen on Desktop, search in Settings and a switch to stop long titles scrolling  
- Import your YouTube and Spotify sign-ins from a browser on Desktop  
- Recognize the song playing near you, then find it in SimpMusic (Android)  
- Add your own synced lyrics, line by line or word by word, to songs that have none  
- Read YouTube comments in Now Playing, and post, reply or like them when signed in  
- Your library sidebar on Desktop with your playlists, albums, artists and podcasts  
- Four Now Playing styles: Classic, Material 3 Expressive, a redesigned Apple Music player with Apple Music-style lyrics, and SoundCloud  
- Ten-band equalizer with presets and AutoEq headphone profiles, plus Delay and Reverb effects, or your phone's system equalizer on Android  
- Pick the speaker, headphones or Cast device SimpMusic plays on, without moving other apps' audio  
- SimpMusic Wrapped: your year in music, plus monthly recap playlists  
- On-device listening analytics: charts, period history, listening clock, a listening calendar with milestones and a shareable listening receipt  
- Word-by-word Apple Music-style lyrics, romanization for 12 languages, share lyrics as an image, landscape fullscreen lyrics and a timing offset  
- Home screen widgets: turntable, playlists and listening insights  
- Send your sign-ins from Android to Desktop by scanning a QR code  
- Preferred audio language for videos with several audio tracks  
- High quality up-to 256kbps stream (Opus or AAC) for YouTube Music Premium users  
- Browsing Home, Charts, Podcast, Moods & Genre with YouTube Music data at high speed      
- Search everything on YouTube      
- Spotify Canvas and Animated Album Art supported  
- Power your experience with SimpMusic Chart (https://chart.simpmusic.org/)  
- Play 1080p video option with subtitle      
- Play YouTube Music live stations  
- AI song suggestions and an AI reading of your music taste  
- Import Spotify and Apple Music playlists from a link, or playlists converted from other apps (NEW)  
- Customize your playlist, synced with YouTube Music  
- Notifications from followed artists      
- Caching and offline playback support, plus Smart downloads of the songs you play most (Android and iOS)
- Crossfade with DJ-style like Apple Music  
- Customizing THEME (Light, Dark, AMOLED, Color, presets from popular music apps, system font, liquid glass look, etc)  
- Synced lyrics from SimpMusic Lyrics, LRCLIB, BetterLyrics, Spotify (require login) and YouTube Transcript - AI lyrics translation (BETA) (\*)
- Personalize data (\**) and multi-YouTube-account support      
- Dislike songs on YouTube Music so it recommends them less  
- Last.fm scrobbling (Full version)  
- Supports SponsorBlock and Return YouTube Dislike  
- Sleep Timer      
- Android Auto with online content and voice requests, feature rich UI/UX  
- Discord Rich Presence support  
- Listen Together: shared rooms that play in sync with friends, joined by QR code or link, compatible with Metrolist  
- And many more!      
    
> (\*) Use your own API key from OpenAI, Gemini, OpenRouter, Groq, DeepSeek, Mistral AI, xAI, Together AI, Fireworks AI, Cerebras, Anthropic or any OpenAI-compatible service, or no API key needed with the Kilo provider      
> (\**) For users who chose "Send back to Google" feature      
      
> **Warning**      
> This app is in the beta stage, so it may have many bugs and make it crash. If you find any bugs,        
> please create an issue or contact me via email or Discord server.     
> Because of depending on YouTube Music, the player error will happen and it's normally, please don't ask me about the stable state of this app.  
      
## Screenshots      
 <p align="center">            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/01.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/02.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/03.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/04.png?raw=true" width="200" /> </p> <p align="center">            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/05.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/06.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/07.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/08.png?raw=true" width="200" /> </p> <p align="center">            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/09.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/10.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/11.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/12.png?raw=true" width="200" /> </p> <p align="center">            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/13.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/14.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/15.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/16.png?raw=true" width="200" /> </p> <p align="center">            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/17.png?raw=true" width="200" />            
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/18.png?raw=true" width="200" /> </p> <p align="center">    
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/screenshot/19.png?raw=true" width="800" /> </p>  
  
  #### More [screenshots](https://photos.app.goo.gl/AbieoXG5ctDrpwzp7) here.  

## Data
- This app uses hidden API from YouTube Music with some tricks to get data from YouTube Music.      
- Use Spotify Web API and some tricks to get Spotify Canvas and Lyrics      
- Thanks to [InnerTune](https://github.com/z-huang/InnerTune/) for the idea to get data from YouTube Music. This repo is my inspiration to create this app.      
- Special thanks to [SmartTube](https://github.com/yuliskov/SmartTube). This repo help me to extract the streaming URL of YouTube Music.      
- My app is using [SponsorBlock](https://sponsor.ajay.app/) to skip sponsor in YouTube videos.      
- ReturnYouTubeDislike for getting information on votes   
- Main lyrics data from SimpMusic Lyrics  
- Alternative lyrics data from LRCLIB, BetterLyrics, etc
- Song recognition by Shazam.

## Privacy      
SimpMusic doesn't have any tracker or third-party server for collecting user data in FOSS version. If YouTube logged-in users enable "Send back to Google" feature, SimpMusic only uses YouTube Music Tracking API to send listening history and listening record of video to Google for better recommendations and supporting artist or YouTube Creator (For API reference, see [this](https://github.com/maxrave-dev/core/blob/master/service/kotlinYtmusicScraper/src/commonMain/kotlin/com/maxrave/kotlinytmusicscraper/Ytmusic.kt)).  
  
The Full version sends usage analytics and crashlytics. You can opt out of usage analytics in Settings (crashlytics is always sent in the Full version).  
     
## Full or FOSS version  
Every Android release comes in two builds, `SimpMusic-full-*.apk` and `SimpMusic-foss-*.apk`. The Desktop and iOS apps are the Full build.  
  
| | Full | FOSS |  
|---|---|---|  
| Crash reports | [Sentry](https://github.com/getsentry/sentry) (open source) | None |  
| Usage statistics | Sentry, can be turned off in Settings › About us | None |  
| Google Cast | Yes | No (no Google Play Services) |  
| Last.fm scrobbling | Yes | No |  
| Discord Rich Presence | Log in on Discord's own page | Log in with your Discord account token |  
  
Last.fm and the Discord login need the app's own API keys, which only the official Full build carries. The FOSS build has no keys, no Google Play Services and no tracking. If you want neither crash reports nor usage statistics, use the FOSS version.  
   
## Desktop app  
  
### Which file should I download?  
- For Windows: Download `SimpMusic-Windows-installer.zip`, unzip it and run `install.bat`.  
- For macOS (macOS 15 or newer): Download the file with extension `.dmg`.  
- For Linux: Download the file with extension `.AppImage` (all Linux distributions)  
  
### Log in guide: https://www.simpmusic.org/blogs/en/how-to-log-in-on-desktop-app  
#### Discord: log in from Settings on Discord's own page in your browser, no token needed  
  
### Some limitations on Desktop app:  
- Some Linux distributions may have stability issues (upstream JetBrains issue).  
- ARM64 on Windows and Linux: use the x64 build.  
  
Please report issues on our Discord server if you find any bugs.  
   
## iOS app  
- Download `SimpMusic-*-unsigned.ipa` from [Releases](https://github.com/maxrave-dev/SimpMusic/releases). Requires iOS 16 or newer.  
- The IPA is not signed: sign and install it with an IPA signer such as Feather or ESign, using your own certificate.  
  
## Translation      
[![Crowdin](https://badges.crowdin.net/simpmusic/localized.svg)](https://crowdin.com/project/simpmusic)
<br/>
You can help me translate this app into your language by using Crowdin [SimpMusic on Crowdin](https://crowdin.com/project/simpmusic)      
 #### Special thanks to all translators on Crowdin ❤️      
 ## FAQ      
 #### 1. Wrong Lyrics?      
 Lyrics are provided by LRCLIB and other sources. Sometimes lyrics may not match perfectly with the YouTube `videoId` parameter. So I need to use some "String Matcher" and "Duration" to search lyrics. So sometimes, some songs or videos get the wrong lyrics.      
      
#### 2. Why the name or brand is "SimpMusic"?      
 Simply, because I love the name. It's a combination of 'Simple' and 'Music'. But SimpMusic is not a simple app, it's all you need for a powerful music streaming app.      
    
#### More FAQ, join [my Discord channel](https://discord.com/channels/1136988323819298856/1349800418745778196)   
## Contributing  
  
Contributions are welcome — the full guide lives in [CONTRIBUTING.md](CONTRIBUTING.md). The short version:  
  
1. **Start from an issue.** Every PR needs an accepted issue behind it — open one first so the change is agreed before the code exists.  
2. **Fork and branch from `dev`** (`main` tracks releases), and fill in the whole PR template — one checkbox is machine-checked.  
3. **AI policy.** AI-*assisted* work is welcome; AI-*driven* work is not:  
   - A human must have written or personally reviewed **every line** and be able to answer review comments about it.  
   - Unattended agent submissions (Jules, Devin, and friends) are **closed automatically** by the triage bot, on sight.  
   - Commits carrying AI co-author trailers (`Co-Authored-By: Claude/Copilot/…`) or "Generated with …" markers are rejected the same way — squash them out first.  
   - Repeat offenders are blocked.  
4. **Translations** go through [Crowdin](https://crowdin.com/project/simpmusic), never PRs editing the string files directly.  
  
See our [CODE OF CONDUCT](https://github.com/maxrave-dev/SimpMusic/blob/main/CODE_OF_CONDUCT.md). Thanks for all my contributors:  
  
<a href="https://github.com/maxrave-dev/SimpMusic/graphs/contributors">  
  <img src="https://contrib.rocks/image?repo=maxrave-dev/SimpMusic" />  
</a>  
  
## Legal Disclaimer & Terms of Use  
  
### 1. 100% Free, Open-Source & Strictly Non-Commercial  
SimpMusic is a fully open-source project (FOSS) created purely for educational purposes and personal use. **We do not sell this application, nor do we monetize it in any way.** There are no advertisements, no premium features, no subscriptions, and no hidden fees within the app. This project has absolutely no commercial value or financial intent.   
  
### 2. A Custom Browser with Content Filtering  
SimpMusic acts strictly as a specialized, third-party web browser and client. It simply parses the publicly available website content and APIs of YouTube and YouTube Music, rendering them in a custom user interface. The ad-free experience it provides is fundamentally no different from using a standard web browser (like Chrome, Firefox, or Brave) equipped with a common ad-blocking extension (such as uBlock Origin).   
  
### 3. Support Content Creators  
We deeply respect the hard work of artists, musicians, and content creators. **We strongly encourage all users to subscribe to [YouTube Premium](https://www.youtube.com/premium).** Purchasing a Premium subscription is the best way to financially support the creators you listen to and ensure the continued growth of the platform. SimpMusic is built as a proof-of-concept for developers and enthusiasts, not to harm creators' revenues.  
  
### 4. No Hosting of Copyrighted Material  
We do not host, upload, distribute, or store any audio, video, or copyrighted media files on our own servers. All content accessed through this application is stored entirely on Google's/YouTube's servers and remains the property of their respective copyright owners. The app merely acts as a conduit to stream publicly accessible links.  
  
### 5. User Responsibility & Legal Contact  
The software is provided "AS IS", without warranty of any kind. The developers of SimpMusic do not encourage or condone piracy. Users are solely responsible for ensuring their usage of this app complies with their local copyright laws and the Terms of Service of the platforms they access.   
  
Because we do not host any media files, we cannot process DMCA takedown requests for audio or video content. However, if you represent a copyright holder or have legal concerns regarding the open-source code itself, please contact us via email at: **ndtminh2608@gmail.com**  
  
  ## Showcase  
This project is following clean architecture and MVVM pattern (in UI, app module).  
  
 ### Dependencies graph  
  <p float="left">          
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/dependencies_graph.svg?raw=true" width="800">   
 </p>  
  
  ## Support & Donations   
 #### Special thanks to all supporter ❤️      
 <div align="left">   
 <a href="https://simpmusic.org/"><img alt="Visit the website" height="50" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/documentation/website_vector.svg"></a> &nbsp; <a href="https://discord.gg/Rq5tWVM9Hg"><img alt="Discord Server" height="50" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/social/discord-plural_vector.svg"></a> &nbsp; <br> <a href="https://www.buymeacoffee.com/maxrave"><img alt="Buy me a Coffee" height="50" src="https://cdn.jsdelivr.net/npm/@intergrav/devins-badges@3/assets/cozy/donate/buymeacoffee-singular_vector.svg"></a> &nbsp; <a href="https://liberapay.com/maxrave/"><img alt="liberapay" height="50" src="https://raw.githubusercontent.com/liberapay/liberapay.com/master/www/assets/liberapay/logo-v2_black-on-yellow.svg"></a> </div>  

  ### MOMO or Vietnamese banking      
 <p float="left">          
 <img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/52770992.jpg?raw=true" width="300">   
 </p>  
  
## SimpMusic is sponsored by:  
<br />  
<a href="https://crowdin.com">  
<img src="https://support.crowdin.com/assets/logos/plate/png/crowdin-logo-with-plate.png" width="300"/>  
</a>  
<br>  
<a href="https://sentry.io">  
<img src="https://github.com/maxrave-dev/SimpMusic/blob/dev/asset/sentry.svg?raw=true" width="300"/>  
</a>  
<br>  
<br>  
  
Crowdin and Sentry both have a free enterprise plan for Open-source projects. Follow the URLs:   
- [Open Source License Request Form | Crowdin](https://crowdin.com/page/open-source-project-setup-request)  
- [Sentry for Open Source | Sentry](https://sentry.io/for/open-source/)  
  
## Past sponsored:  
<br />  
<a href="https://vercel.com/oss">  
  <img alt="Vercel OSS Program" src="https://vercel.com/oss/program-badge.svg" />  
</a>  
<br />  
<br />  
  
Check out the Vercel open-source program:  
- https://vercel.com/open-source-program  
  
This project is tested with BrowserStack  
- Checkout BrowserStack now: https://www.browserstack.com/  
  
*This project is a part of SimpMusic.org Open-source project by me [maxrave-dev](https://github.com/maxrave-dev)*  
  
<!-- GitAds-Verify: 9788276LHF131ESPL12SWLJ8LACOJE89 -->
