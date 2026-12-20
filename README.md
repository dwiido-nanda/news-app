# News

An Android news reader with a soft, neumorphic look, built with Kotlin and Jetpack Compose on top of [NewsAPI.org](https://newsapi.org).

## Features

- **Top headlines (US)** by category: Top, Business, Technology, Science, Health, Sports, Entertainment
- **Featured carousel** that auto-advances, pauses while you touch it, and gently zooms the side cards
- **Endless list** that loads the next page as you scroll
- **Search** across worldwide English news from the last 30 days, sorted by newest, relevance or popularity
- **Article screen** with a hero image transition, category, byline with the publisher's logo, and reading time
- **More from this publisher**: a sideways row of other recent stories from the same site
- **In-app reader**: "Read full story" opens the publisher's page in a sheet that slides up, with reload, close, and back through the page history
- **Bookmarks** saved on the device, readable offline, filterable by category, swipe to remove
- **Light and dark themes**, following the system until you pick one
- **Offline friendly**: responses are cached for 20 minutes and the last results are shown when there is no connection

## Requirements

- Android Studio (recent stable), using its bundled JDK
- An Android device or emulator running Android 9 (API 28) or newer
- A free API key from [newsapi.org/register](https://newsapi.org/register)

## Setup

1. Clone the repository and open it in Android Studio.
2. Add your NewsAPI key to `local.properties` in the project root (Android Studio creates this file; it is git-ignored):

   ```properties
   NEWSAPI_KEY=your_key_here
   ```

3. Run the `app` configuration, or build from the command line:

   ```sh
   ./gradlew :app:assembleDebug        # build the debug APK
   ./gradlew :app:installDebug         # install it on a connected device
   ./gradlew :app:testDebugUnitTest    # run the unit tests
   ```

   On Windows use `gradlew.bat`. If Gradle cannot find a JDK, point `JAVA_HOME` at Android Studio's bundled one (for example `C:\Program Files\Android\Android Studio\jbr`).

Without a key the app still opens, but every request fails with an invalid-key message.

## NewsAPI free plan limits

The free Developer plan shapes how the app behaves:

- **100 requests a day.** The app caches every response for 20 minutes and only fetches more pages when you scroll to them.
- **Headlines are US only** on the free plan; other countries return no results.
- **Articles arrive with a delay** of up to 24 hours, and search reaches back about 30 days.
- **Article text is cut to 200 characters**, which is why "Read full story" opens the publisher's page.
- **Development use only.** The key is compiled into the APK, so don't publish builds of this app.

## Tech stack

| Area | Library |
| --- | --- |
| UI | Jetpack Compose, Material 3, Navigation Compose, shared element transitions |
| Networking | Retrofit, OkHttp, kotlinx.serialization |
| Images | Coil 3 |
| Animations | Lottie for Compose |
| Tests | JUnit 4 |

Versions live in [`gradle/libs.versions.toml`](gradle/libs.versions.toml). There is no DI framework or database: `AppContainer` wires things by hand, and the cache and bookmarks are JSON files in the app's storage.

## Project structure

```
app/src/main/java/com/dwiido/newsapp/
├── MainActivity.kt        navigation, transitions, theme switch
├── AppContainer.kt        OkHttp, Retrofit, repository, stores
├── data/                  NewsApi, NewsRepository (cache, errors), JsonFileCache, BookmarkStore, models
└── ui/
    ├── home/              headlines, carousel, endless list
    ├── search/            search and sort
    ├── saved/             bookmarks with category filter
    ├── detail/            article screen and publisher row
    ├── web/               in-app reader
    ├── components/        cards, buttons, chips, bottom bar, image loading
    └── theme/             colors, type, neumorphic shadow drawing
```

## Credits

- Fonts: [Fraunces](https://fonts.google.com/specimen/Fraunces), [Plus Jakarta Sans](https://fonts.google.com/specimen/Plus+Jakarta+Sans) and [Newsreader](https://fonts.google.com/specimen/Newsreader), under the SIL Open Font License
- Icons: [Octicons](https://github.com/primer/octicons) by GitHub, MIT License
- Empty-state animations: recoloured free animations from [LottieFiles](https://lottiefiles.com), Lottie Simple License
- News data: [NewsAPI.org](https://newsapi.org); publisher logos come from Google's public favicon service

License texts and attributions are in [`third_party/`](third_party).
