# Recipe Explorer

A Kotlin Android food-category browser using TheMealDB. Browse category images, search category names, and open a category's description. This project focuses on category discovery; it does not yet provide individual recipe ingredients or cooking instructions.

## Purpose

This project explores a complete API-driven Android browsing flow using Jetpack Compose, Retrofit, Gson, Coil, ViewModel state, and Navigation. The refined version keeps that original scope while improving loading, error handling, offline text availability, navigation restoration, and presentation.

## Features

- Browse food categories in an adaptive image grid.
- Search category names without case sensitivity.
- Open a category's image and scrollable description.
- Refresh categories or retry a failed request.
- Browse previously cached category text when refresh fails.
- See explicit loading, empty, no-results, unavailable-category, and image-error states.
- Restore search/navigation state during supported activity recreation.
- Use light and dark themes.

The interface avoids help buttons, marketing captions, and toast popups. No account or personal data is required.

## App screenshots

These are real screenshots of this project's UI running on an Android emulator. The category-grid capture uses live provider data. Other automated checks use controlled sample descriptions and failures; food thumbnails come from TheMealDB. The images are stored in this repository and embedded below.

### Category grid

<img src="docs/screenshots/categories.png" width="280" alt="Category grid in Recipe Explorer">

### Category detail

<img src="docs/screenshots/category-detail.png" width="280" alt="Category detail in Recipe Explorer">

### Search

<img src="docs/screenshots/search.png" width="280" alt="Search in Recipe Explorer">

### No results

<img src="docs/screenshots/no-results.png" width="280" alt="No results in Recipe Explorer">

### Network failure and retry

<img src="docs/screenshots/network-error.png" width="280" alt="Network failure and retry in Recipe Explorer">

### Previous categories after refresh failure

<img src="docs/screenshots/offline-copy.png" width="280" alt="Previous categories after refresh failure in Recipe Explorer">

### Dark mode

<img src="docs/screenshots/dark-mode.png" width="280" alt="Dark mode in Recipe Explorer">

### Loading

<img src="docs/screenshots/loading.png" width="280" alt="Loading in Recipe Explorer">

### Empty response

<img src="docs/screenshots/empty-categories.png" width="280" alt="Empty response in Recipe Explorer">

### Image fallback

<img src="docs/screenshots/image-fallback.png" width="280" alt="Image fallback in Recipe Explorer">

### Unavailable category

<img src="docs/screenshots/unavailable.png" width="280" alt="Unavailable category in Recipe Explorer">

## How to use

1. Open the app with an Internet connection to fetch the categories.
2. Enter a category name in **Search categories**, or scroll the grid.
3. Tap a card to see the category description and image.
4. Use Back to return; the search text is retained.
5. Tap the refresh icon to reload. If a request fails, use **Try again**.
6. If categories were cached successfully earlier, they remain available while a refresh fails.

Images are loaded separately from category text. Offline images depend on Coil's existing image cache and are not guaranteed to be available. If an image cannot load, its card and text still work and show an image-unavailable placeholder.

Search filters category names locally. It does not search individual meal names. An empty search restores all currently loaded categories.

## What changed from the original

- Added a consistent warm light theme, matching dark theme, adaptive cards, and a clearer detail layout.
- Added category search and refresh/retry actions.
- Replaced raw exception text and the generic error screen with useful, localized states.
- Added a small validated, atomic cache for category text.
- Kept existing data visible when refresh fails instead of leaving the user with a blank page.
- Added connection, read, and overall API-call timeouts.
- Preserved cancellation so an older request cannot replace a newer result.
- Removed the extra ViewModel created inside the category screen.
- Replaced a previous-back-stack Parcelable payload with an ID-only detail route. The detail is looked up from current data after restoration.
- Added explicit unavailable-category and missing-description states instead of empty placeholder records.
- Added image loading/error placeholders and descriptive image labels.
- Validated nullable Gson response fields before creating non-null UI records.
- Deduplicated categories by ID and bounded record/cache sizes.
- Restricted API-provided image URLs to the expected HTTPS TheMealDB image hosts/path.
- Disabled cleartext traffic and app-data backups.
- Removed the unnecessary Parcelable plugin and duplicate dependencies. Retrofit, Gson, Coil, Compose, and Navigation remain the existing building blocks.
- Removed ordinary source/configuration comments; preserved Gradle wrapper licence notices and the interpreter directive.

## How the API and cache work

The normal request is:

```text
GET https://www.themealdb.com/api/json/v1/1/categories.php
```

Data flows through:

**Retrofit response → nullable DTOs → validation → category records → ViewModel state → Compose UI**

The cache stores versioned category JSON in app-private files. On startup, a valid cached copy can be displayed while the app attempts a refresh. A successful response updates the UI and attempts to refresh the cache. Cache persistence is best effort; a cache write failure does not hide successfully downloaded categories.

If the network fails, existing data remains visible with a refresh-failure notice. A fresh install with no usable data shows a retryable error. A genuine empty API array has its own empty state. Malformed cache data is rejected rather than silently treated as valid categories.

Navigation stores a category ID, not the entire description. This avoids depending on the previous navigation entry's in-memory object and keeps large descriptions out of navigation state. If an ID cannot be resolved, the screen shows a clear loading/error/unavailable state.

## Code structure

| File | Responsibility |
| --- | --- |
| `MainActivity.kt` | Starts the themed Compose app. |
| `RecipeApp.kt` / `screen.kt` | Home and ID-based category-detail navigation. |
| `recipeScreen.kt` | Adaptive grid, local search, refresh, and list states. |
| `ContentDescription.kt` | Scrollable detail and shared image loading/error UI. |
| `Category.kt` | UI records, nullable DTOs, and validation rules. |
| `ApiService.kt` | Retrofit endpoint and bounded OkHttp timeouts. |
| `RecipeRepository.kt` | API/cache coordination and atomic JSON persistence. |
| `MainViewModel.kt` | Loading, request cancellation, previous-data preservation, and observable state. |
| `ui/theme/` | Light/dark colours and typography. |
| `scripts/capture_screenshots.py` | Development screenshot helper; not part of the Android runtime. |

No database, dependency-injection framework, analytics SDK, or new image-loading library was added.

## Build and run

Requirements:

- Android Studio or the Android command-line SDK tools.
- **JDK 17** for Gradle.
- Android SDK Platform **34**, Build Tools, and Platform Tools.
- An emulator or device running **Android 7.0 / API 24 or later**.
- Internet access for fresh category/image downloads.

Open this folder in Android Studio, select JDK 17 as the Gradle JDK, sync, and run `app` on an emulator. A physical Android phone is not required.

```sh
./gradlew assembleDebug
./gradlew testDebugUnitTest lintDebug
```

The normal APK is created at `app/build/outputs/apk/debug/app-debug.apk`.

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Keep the local SDK path in your ignored `local.properties` file. The app label is **Recipe Explorer**; the application ID remains `com.example.recipeapp`.

Toolchain: Gradle 8.2, Android Gradle Plugin 8.2.2, Kotlin 1.9.0, Compose compiler 1.5.1, Compose BOM 2023.10.01, compile/target SDK 34, minimum SDK 24.

If generated build folders copied from another machine cannot be written, fresh output directories can be used:

```sh
./gradlew --project-cache-dir /tmp/recipe-gradle -PbuildRoot=/tmp/recipe-build assembleDebug
```

With that option the APK is under `/tmp/recipe-build/outputs/apk/debug/`.

## API access and attribution

Category information and food thumbnails are supplied by [TheMealDB](https://www.themealdb.com/). The existing URL uses its publicly documented development/educational test key `1`; this is not a private credential.

The provider states that public app-store releases require supporter access. Review the current [API terms and access guidance](https://www.themealdb.com/api.php) before publishing an app-store build. This project does not include a private production key. A future production setup needs its own access/configuration review; putting a key in an Android APK does not make it secret.

Do not invent ingredients or cooking instructions from category descriptions. This app displays category content supplied by the API; it is not a full recipe database UI.

## Verification

Debug assembly, **5 JVM unit tests**, **6 emulator tests**, and Android lint completed successfully; lint warnings remain. A live request during refinement returned 14 categories. That count is provider-controlled and is not hardcoded into the app.

The checks cover:

- Null/malformed API fields, invalid IDs, duplicate records, empty arrays, and image URL validation.
- Cache round trips and rejection of corrupt data without erasing it.
- Request cancellation and preventing an old result from replacing a newer request.
- Failed loading, retry, search/no-results, image fallback, cached browsing, unavailable categories, and light/dark UI.
- Detail and search restoration through saved navigation state.

Run emulator tests using a separate application ID:

```sh
./gradlew connectedDebugAndroidTest -PisolatedTests -Pandroid.testInstrumentationRunnerArguments.class=com.example.recipeapp.RecipeFlowTest,com.example.recipeapp.RecipeCacheTest
```

`isolatedTests` builds the target as `com.example.recipeapp.verification`, leaving the normally installed app separate. Automated UI tests use controlled data sources; image requests may still use the provider. The real API is checked separately so most behavior tests do not depend on live API availability.

Refresh all screenshots with an emulator running:

```sh
python3 scripts/capture_screenshots.py
```

For fresh build directories:

```sh
RECIPE_CACHE_DIR=/tmp/recipe-gradle RECIPE_BUILD_DIR=/tmp/recipe-build python3 scripts/capture_screenshots.py
```

Build again without `-PisolatedTests` when preparing the normal APK. The Python helper is a development tool, not Android app code.

## Privacy and publishing

The app needs Internet access for public category data and images. It requests no location, contacts, camera, or photo-library permission. There are no accounts, ads, analytics, or personal profile fields. Category text and image caches stay in app-private storage; uninstalling or clearing app storage removes them. Backups/device transfer are disabled.

Ignore rules exclude environment files, local SDK settings, credentials, signing keys, IDE state, build outputs, logs, and archives. Before publishing, inspect the exact staged files and history. Browser uploads do not apply `.gitignore`, and ignore rules do not remove previously committed secrets.

## Limits

- Category browsing only: no individual meal list, recipe ingredients, instructions, favourites, or meal planning.
- Offline category text requires a previously successful cache write. Images have separate cache/availability limits.
- The public provider can change data, become unavailable, or apply usage restrictions.
- Validation does not make all third-party content factual or every possible response safe.
- The emulator checks do not cover every device, locale, font size, process interruption, network condition, or disk failure.
- Tests and lint do not guarantee that every bug or dependency vulnerability is eliminated. Store release needs current SDK-policy review and release signing.
