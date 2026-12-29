# Changelog

All notable changes to this project are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project uses [Semantic Versioning](https://semver.org/).

## [1.1.0] (versionCode 2)

### Added

- Online tab: a grid of free portrait photos from Pexels, with search, eight categories (Nature, Abstract, Dark, City, Space, Minimal, Animals, Architecture), Load more (and automatic loading near the end of the list), pull-down retry after an error, and friendly empty, error and no-connection messages.
- Pexels API key: paste your own free key in Settings, with Show/Hide and Clear. The key is stored only on the phone. Without a key, the Online tab explains how to add one.
- Online photo view: the picture at screen size, a "Photo by NAME on Pexels" credit that opens the photographer's page, Set as Home, Set as Lock, Set as Both, Save to Gallery and Favourite. Wallpapers use the full-size photo, centre-cropped to the screen.
- Favourites tab shows both recipe wallpapers and Pexels photos. Favourites saved by 1.0.0 still load.
- Settings: Pexels key card, a Photos credit with a link to Pexels, and an updated About section.
- Permissions: `INTERNET` and `ACCESS_NETWORK_STATE` added. `SET_WALLPAPER` and the Android 9 storage permission are unchanged.
- Requests go only to `api.pexels.com` and `images.pexels.com`.
- 60 new unit tests for Pexels parsing, URL building, key checks, HTTP error mapping, online favourites, the feed state and image sizing. The 67 tests from 1.0.0 are unchanged.

## [1.0.0] (versionCode 1)

### Added

- First release. Offline wallpaper recipes, Explore with about 30 built-in gradients, Create with a live preview, full preview with Set as Home, Lock or Both, Save to Gallery, Shuffle, Favourites and Settings.
