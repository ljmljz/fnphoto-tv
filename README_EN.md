# fnPhoto TV

[简体中文](README.md) | English

An Android TV app for browsing photos and videos from a Feiniu NAS (fnOS) photo gallery, driven entirely by the TV remote.

## Features

- **FN Connect login**: sign in via FN ID (cloud), LAN IP, or domain; auto-discovers a reachable NAS
- **Gallery timeline**: photos grouped by year/month/day with date cards showing a preview mosaic (Immich-style)
- **Folders / Albums / Favorites / Recently added**: common browsing entry points
- **People**: browse a person's timeline and photos
- **Places**: browse photos by location
- **Share**: shared-to-me, my-shares, and share links (parity with the fnOS web client)
- **Tags / Smart categories / Media types**: filter by tag, AI scene/information categories, and file type
- **Search**: search by file name
- **Full-screen photos / videos**: switch with left/right keys, slideshow, info overlay
- **Video orientation fix**: reads the rotation metadata stored in iPhone MOV containers and corrects rotation/aspect
- **Settings**: connection info, cache size view and clear
- **Legacy support**: Android 4.4 (API 19) with bundled TLS 1.2 and compatibility guards for newer font APIs

## Requirements

- Android TV or an Android device with API level 19+ (Android 4.4)
- Feiniu NAS (fnOS) running the photo gallery service
- Same LAN as the NAS, or reachable through FN Connect

## Installation

1. Clone the repository:

```bash
git clone https://github.com/ljmljz/fnphoto-tv.git
cd fnPhoto
```

2. Build a release APK:

```bash
./gradlew assembleRelease
```

3. Install it (or download a prebuilt APK from Releases):

```bash
adb install app/build/outputs/apk/release/app-release.apk
```

## Authentication

The app uses the authentication scheme from [fnnas-api](https://github.com/FNOSP/fnnas-api) by FNOSP:

1. WebSocket-based login to obtain an access token
2. Request signing (authx) using the API key
3. Timestamp + random nonce for replay protection

See [API.md](API.md) for details.

## Usage

1. **First launch**: enter FN ID, LAN IP, or domain, then your username and password
2. **Timeline**: photos grouped by year/month; click a date to open that day's photos
3. **Side menu**: press MENU on the remote (Folders, Albums, Favorites, Recently added, Search, Share, People, Places, Tags, Smart categories, Media types, Settings)
4. **Photos/videos**: open full screen, switch with left/right
5. **Detail keys**: OK to pause/resume, INFO for photo info, up/down to zoom
6. **Exit**: double-press BACK to exit

## Project structure (main classes)

- **LoginActivity**: login screen and launcher activity
- **MainActivity / MainFragment**: main screen, side drawer navigation, gallery grid
- **SharedActivity**: Share (shared-to-me / my-shares / share links)
- **CategoriesActivity**: Tags / Smart categories / Media types
- **SearchActivity / SettingsActivity**: search and settings
- **MediaDetailActivity**: full-screen photo/video viewer (ExoPlayer, falls back to MediaPlayer with rotation correction)
- **CardPresenter**: gallery cards and preview compositing
- **api/**: `FnAuthUtils`, `FnHttpApi`, `FnConnectApi`, `TlsUtils`, `HttpClientProvider`, `Reauthenticator`, ...
- **cache/**: `CachedImageLoader`, `ImageCacheManager` (size-aware cache)
- **player/**: `AuthenticatedHttpDataSourceFactory` (authenticated media data source)

## Key API endpoints

- Timeline / lists: `/p/api/v1/gallery/timeline`, `/p/api/v1/gallery/getList`
- Folders / albums: `/p/api/v1/photo/folder/list`, `/p/api/v1/album/list`, `/p/api/v1/album/photos`
- People / places: `/p/api/v1/ai-person/*`, `/p/api/v1/explore/geos`
- Share: `/p/api/v1/album_grant/list_to_me`, `/p/api/v1/album_grant/list_mine`, `/p/api/v1/share_link/list`
- Tags / smart categories / media types: `/p/api/v1/explore/tags`, `/p/api/v1/ai-smart-rec/categories`, `/p/api/v1/media_category/list`
- Search / filter: `POST /p/api/v2/search/results`, `POST /p/api/v1/magic-search/do`
- Streaming: `/p/api/v1/stream/p/t/{id}/{s|m|xs|xxs|o}/{uuid}`, video `/p/api/v1/stream/v/{id}`

All requests are authenticated with `accesstoken` + `authx`.

## Tech stack

- **Language**: Java
- **Min SDK**: 19 (Android 4.4 KitKat)
- **Target SDK**: 29 (Android 10)
- **TV UI**: Android Leanback
- **Image loading**: Glide 4.12
- **Video playback**: ExoPlayer 2.11.8 (falls back to MediaPlayer)
- **Networking**: OkHttp 3.12.x + Retrofit + Gson

## Notes

- The detail “large” image uses the medium preview (`/m`, usually a high-resolution image), matching the web client; on some servers the `/o` original endpoint returns 404.
- The image cache is keyed by target size so a small preview never overwrites a full-size bitmap.

## Acknowledgments

- Authentication based on [fnnas-api](https://github.com/FNOSP/fnnas-api) (FNOSP)
- Built with the Android Leanback library for a TV-optimized UI
- Image loading via Glide, video playback via ExoPlayer

## License

MIT License — see the LICENSE file

## Contributing

Pull requests are welcome. For major changes, please open an issue first to discuss the change.
