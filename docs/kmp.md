# Kotlin Multiplatform Guide

How the shared code for Android, iOS and Web (Wasm) is organized and set up. See the
[Architecture Guide](architecture.md) for the layers, variants and tests.

## Modules

| Module | Holds |
|---|---|
| `app:android` | Android app, flavors and signing |
| `app/ios` | Xcode project, links the `Shared` framework |
| `app:web` | Wasm app |
| `app:shared` | The root UI the three apps start |
| `app:benchmark` | The startup benchmark of `app:android` |
| `core:config` | `BuildInfo`: build type, version and secrets |
| `core:domain` | Models, and the repository and manager interfaces |
| `core:database` | `StorageManager`: login, user and app settings, and the cached countries |
| `core:managers` | Live charging updates (Pusher), location, country, places, notifications and reminders |
| `core:network` | `KtorClient`: the API client, and its error handling |
| `core:data` | Repositories, API endpoints and their models |
| `feature:main` | The bottom tabs and their screens |
| `feature:main:account` | Account tab, profile, invite and language |
| `feature:main:home` | Home and the station map |
| `feature:main:orders` | Active and past charging sessions |
| `feature:main:scan` | The QR scanner |
| `feature:payment` | Wallet, cards, adding balance and withdrawing |
| `feature:power-source:charging` | Starting a charge, the running session and the feedback |
| `feature:power-source:details` | Station details, photos, reviews and the how-to |
| `feature:splash` | Splash and the update screen |
| `feature:user` | Welcome, login and registration |
| `feature:vehicles` | The user's vehicles |
| `common:navigation` | `AppRoutes`: the screens of the app |
| `common:platform` | The platform code: logging (`AppLog`), storage, HTTP engine, location and places, notifications, Stripe, device info |
| `common:resources` | Strings in 4 languages, images, fonts and raw files, read through `com.powerly.resources.Res` |
| `common:testing` | `MainDispatcherRule`, for the `feature` tests |
| `common:ui` | `AppTheme`, and the shared components, containers, dialogs and screens |

## Adding a module

1. Add `include(":core:network")` to `settings.gradle.kts`.
2. Create `core/network/build.gradle.kts` with the plugins it needs.
3. Add the code, in the folders of its group:

| Group | Holds | Folders |
|---|---|---|
| `core`, `feature` | Common code only | `src/main/java`, `src/test/java` |
| `common` | Shared UI and all platform code | `src/commonMain/kotlin`, `androidMain`, `iosMain`, `wasmJsMain`, `skikoMain` in `common:ui` for iOS and web, and `mobileMain` in `common:google` for Android and iOS |

| Plugin | Adds |
|---|---|
| `powerly.kmp.library` | Android, iOS and Wasm targets, and the test libraries |
| `powerly.kmp.compose` | The above, Compose, lifecycle and `composeResources` |
| `powerly.kmp.feature` | The above, Koin, serialization, navigation, `core:config`, `core:domain`, `core:network`, `common:platform` and `common:ui` |
| `powerly.koin` | Koin and its compiler plugin |
| `powerly.serialization` | Kotlin serialization with JSON |
| `powerly.buildinfo` | The generated `BuildInfo` object |

Tests of `core` run on every target. Tests of `feature` use MockK and JUnit, so they run on the JVM only, with the rules of
`common:testing`.

`common:platform` has a package for each part, ex: `com.powerly.location`. It can't use `core:domain`, which uses it, so
`core:managers` converts its types to the app's models.

Packages are the same as in the Android app: `:core:network` is `com.powerly.core.network`, `:common:ui` is
`com.powerly.ui` and `:feature:main:account` is `com.powerly.account`.

## Strings and images

They are in `common/resources/src/commonMain/composeResources`. Android code changes like this:

| Android | KMP |
|---|---|
| `R.string.home` | `Res.string.home` |
| `@StringRes title: Int` | `title: StringResource` |
| `@DrawableRes icon: Int` | `icon: DrawableResource` |
| `context.getString(...)` | `getString(...)` in a coroutine |

- Arguments are numbered: `%1$s`. `%s`, `%d` and `%.1f` are not replaced, so format decimals in code.
- Apostrophes and quotes are written as they are, without `\`.
- Vector images take hex colors only, not `@color/...`.

`AppTheme(language)` sets the app language.

## Wide screens

- `MyScreen` centers a screen in the window, up to `ScreenMaxWidth` wide. `maxWidth = Dp.Unspecified` fills the window.
- `isMediumWindow()`, from 600 dp, puts the main tabs at the side.
- `isWideWindow()`, from 840 dp, puts the slider of the home screen beside the map.
- `@WideScreenPreviews` shows a preview on a tablet and a desktop.

## Configuration

The files are in the project root.

- **Versions and libraries:** `gradle/libs.versions.toml`.
- **`local.properties`:** signing keys (`DEBUG_*`, `RELEASE_*`), and optional `PACKAGE_NAME`, `VERSION_NAME` and
  `VERSION_CODE`. Signing keys can also come from environment variables.
- **Secrets:** `secrets.debug.properties` for debug, `secrets.production.properties` for release and preRelease.
  Missing keys are read from `secrets.default.properties`.
- **gms flavor:** `app/android/src/gms/google-services.json` is optional. Without it the flavor has no Firebase.
- **CI:** the workflows write these files from the repository secrets, see [CI Workflows](ci.md).
- **iOS:** `app/ios/Configuration/Config.xcconfig`, with machine values in `Local.xcconfig`.
- **Theme colors:** optional `PRIMARY_COLOR` and `SECONDARY_COLOR` in `local.properties`, ex: `#008CE9`.
- **Customer branding:** `scripts/customize.py`, see [Customizing the App](customization.md).

`BuildInfo` follows the requested task, so build one build type per run. `assemble` counts as debug.

Everything in `BuildInfo` ships inside the apps, and is readable in the web app.

## App start

`app:shared` holds the root of the app: `PowerlyApp()`, `RootGraph` and `MainViewModel`. Each platform calls
`AppSetup.start` before it shows `PowerlyApp()`:

| Platform | Where |
|---|---|
| Android | `app/android/.../App.kt` |
| iOS | `app/ios/iosApp/AppDelegate.swift` |
| Web | `app/web/.../main.kt` |

A new Koin module is added in `app/shared/.../di/InitKoin.kt`.

Classes created by Koin need a unique name in the whole app: on web, Koin finds them by class name, without the package.

## Links

A station link, ex: `https://www.powerly.app/charging-point/?cp_id=ABC`, opens the station. Android reads it in
`MainActivity`, iOS in `ContentView.swift`, and both pass it to `AppLinks.onOpened` in `app:shared`, as they do for a
tapped notification. The website files that connect it to the apps are `/.well-known/assetlinks.json` and `/.well-known/apple-app-site-association`.

On web, the address bar shows the current screen, ex: `#powersource/details`, and the browser's Back and Forward
buttons work. Opening such an address starts the app normally. The code is in `main.kt` of `app:web`.

## Push messages

Tapping a message opens the station in its `cp_id`, or the app on its current screen when it has none.

- **Android:** the `gms` flavor, with `app/android/src/gms/google-services.json`.
- **iOS:** in Xcode, add the `firebase-ios-sdk` package (`FirebaseMessaging`), the Push Notifications capability and
  `app/ios/iosApp/GoogleService-Info.plist`. Without them the app runs without push messages.
- **Web:** none.

## Payments

- **Android:** nothing to set up.
- **iOS:** the Xcode project has the `stripe-ios-spm` package. `app/ios/iosApp/StripePayments.swift` connects it to the
  shared code.
- **Web:** a placeholder. Cards can't be added, and payments the bank must confirm fail.

`STRIP_PUBLISHABLE_KEY` is the Stripe key of all platforms.

## Map

`PlatformMap` in `common:ui` is the map of the app.

- **All platforms:** `OpenStreetMap`, which is MapLibre with OpenFreeMap. It needs no key. On iOS, the Xcode project links
  the system libraries MapLibre uses, in **Other Linker Flags**.
- **Android `gms` flavor and iOS `iosApp-Google` target:** Google Maps, when `PLACES_API_KEY` is set. The key needs the
  Maps SDK for Android and the Maps SDK for iOS.

`common:google` holds the Google map and place search. `flavorModules()` replaces the shared ones with them:

| App | Its `flavorModules()` |
|---|---|
| Android | `app/android/src/gms` and `src/default` |
| iOS | `app/shared/src/iosGoogle` and `src/iosDefault` |

The `iosApp-Google` target builds the shared code with `-PiosGoogle=true`, and has the `ios-maps-sdk` package. Keep the
package at the version `kmp-maps-compose` was built with: `10.15.0` for `0.7.0`. Settings of one target must also be set
on the other.

## Scanner

On web the camera covers what is drawn over it, so the frame and the flash button aren't visible.

## Location and places

- **All platforms:** Photon, which needs no key. Its public server is for occasional searches: for production, run your own
  and set its address in `PhotonPlacesSearch`. It returns English, German, French or local names.
- **Android `gms` flavor and iOS `iosApp-Google` target:** Google Places, when `PLACES_API_KEY` is set. The key needs the
  Places API (New). One key serves both apps, so don't restrict it to only one of them.

Addresses are a placeholder on web.

## Logging

`AppLog.i(TAG, "message")` writes to logcat, the iOS system log or the browser console.

- `AppLog.minLevel` drops lower levels. It is `VERBOSE` in debug and preRelease, and `NONE` in release.
- `AppLog.mutedTags` drops the lines of the given tags.
