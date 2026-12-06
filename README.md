# Velora for Android

Velora is a modern dark Android WebView shell for browsing the public pages of **https://www.freepornvideos.xxx/**. It intentionally keeps the source website's own HTML, page routes, pagination, category/model/channel links, search UI, and embedded player in the WebView rather than scraping or mirroring its catalog.

## Build

- Android Studio with JDK 17 and Android SDK Platform 35, or GitHub Actions.
- Push to `main`, or run **Actions → Android build → Run workflow**.
- Download the `Velora-debug` artifact from the completed workflow. It contains the installable debug APK.

## Included in this starter

- Dark native app shell with Home, Latest, Top Rated, Most Viewed, Categories, Models and Channels shortcuts.
- The source website remains responsible for its own content pages, pagination, tags/categories, performer pages, channel/network pages, suggestions and related videos.
- Search helper that submits through the website's own search form when it is present.
- Muted inline autoplay attempt for visible HTML5 videos.
- Android DownloadManager for direct downloadable media links exposed by the page.
- A small host-based request blocklist toggle.

## Important limitations

- This is a WebView integration, not a native reimplementation of every website component. It preserves site functionality only to the extent that the site permits it inside Android WebView.
- The site may require its own age confirmation. Velora does not bypass age checks, login, paywalls, geo restrictions, DRM, or anti-bot protections.
- Some video players use cross-origin iframes, protected streams, blob URLs, expiring URLs, or custom playback code. Autoplay, mute, seeking and downloading are therefore not guaranteed on every video.
- The built-in blocklist is **not uBlock Origin** and does not support uBlock filter syntax or cosmetic rules. Blocking some third-party hosts can also affect site features.
- Search autocomplete, tag/model/channel indexing, and page-number pagination are supplied by the website itself; they are not independently recreated by this app.
- Downloads work only when the website exposes a direct downloadable URL and permits the download.
- A debug APK is signed with the temporary Android debug key. Do not use it as a production release. Release signing should use a private keystore that is never committed to this repository.

## Privacy and safety

The app loads the original site and its third-party embeds. Their cookies, network requests and privacy practices remain applicable. Use only if you are legally an adult in your jurisdiction.


## StreamFlix CI

This branch also builds the uploaded StreamFlix Kotlin project from `StreamFlix_FreePornVideos_Android.zip` using GitHub Actions.
