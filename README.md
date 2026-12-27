# InstaPlus

Independent Android client-style starter built with Kotlin and Jetpack Compose.

## Included
- Instagram-inspired feed and story strip, search and reels placeholders, profile/settings.
- Purple visual identity and light/dark theme.
- Direct downloads of public HTTP(S) file URLs through Android DownloadManager into the public Downloads folder.
- No Instagram login, private API, scraping, access-control bypass, story-view manipulation, or ad-removal claims.

## Build
Open in Android Studio with JDK 17 and sync Gradle. Run `gradle assembleDebug` (Gradle 8.9).
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions builds the debug APK on pushes, pull requests and manual dispatch, then uploads it as an artifact.

## Not yet implemented
Live Instagram feed/login, Instagram story/reel downloading, unseen-story mode, ad removal, persistent download history, and release signing. These require permitted APIs, provider authorization, or owner-supplied signing credentials.

InstaPlus is independent and is not affiliated with or endorsed by Meta or Instagram.
