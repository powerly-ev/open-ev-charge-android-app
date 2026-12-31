# Build Guide

How to configure, run and build the Android, iOS and web apps.

## Requirements

- JDK 21
- The Android SDK, which Android Studio installs
- For iOS: a Mac with Xcode 26

## Configuration

The files are in the project root, and git ignores the ones with your values.

### Secrets

Create two files in the project root:

- `secrets.debug.properties`: used for `debug` builds
- `secrets.production.properties`: used for `release` and `preRelease` builds

A key missing from them is read from `secrets.default.properties`, so you can also fill in only that file.

```properties
PLACES_API_KEY=your_google_api_key
STRIP_PUBLISHABLE_KEY=your_stripe_publishable_key
API_BASE_URL=https://api.example.com
API_KEY=your_api_key
PUSHER_HOST=your_pusher_host
PUSHER_APP_KEY=your_pusher_app_key
PRIVACY_POLICY_URL=https://example.com/privacy
TERMS_AND_CONDITIONS_URL=https://example.com/terms
SUPPORT_NUMBER=your_support_number
```

| Key | Used for |
|---|---|
| `API_BASE_URL`, `API_KEY` | The test or production server |
| `PLACES_API_KEY` | Optional: Google Maps and place search, in the Android `gms` flavor and the iOS `iosApp-Google` target |
| `STRIP_PUBLISHABLE_KEY` | Payments |
| `PUSHER_HOST`, `PUSHER_APP_KEY` | Live charging updates |
| `PRIVACY_POLICY_URL`, `TERMS_AND_CONDITIONS_URL`, `SUPPORT_NUMBER` | Optional links and support number |

### local.properties

In addition to `sdk.dir`, it may define the package name, version, theme colors and Android signing. All are optional,
and the signing keys can also come from environment variables:

```properties
PACKAGE_NAME=com.company.app
VERSION_NAME=1.0.0
VERSION_CODE=1

PRIMARY_COLOR=#008CE9
SECONDARY_COLOR=#222222

DEBUG_STORE_FILE=/path/to/debug.keystore
DEBUG_STORE_PASSWORD=your_debug_store_password
DEBUG_KEY_ALIAS=your_debug_alias
DEBUG_KEY_PASSWORD=your_debug_key_password

RELEASE_STORE_FILE=/path/to/release.keystore
RELEASE_STORE_PASSWORD=your_release_store_password
RELEASE_KEY_ALIAS=your_release_alias
RELEASE_KEY_PASSWORD=your_release_key_password
```

### Other files

- **Versions and libraries:** `gradle/libs.versions.toml`.
- **iOS:** `app/ios/Configuration/Config.xcconfig`, with machine values in `Local.xcconfig`.
- **Firebase on Android:** `app/android/src/gms/google-services.json`, optional.
- **CI:** the workflows write these files from the repository secrets, see [CI Workflows](ci.md).
- **Customer branding:** `scripts/customize.py`, see [Customizing the App](customization.md).

The build type and the keys follow the requested task, so build one build type per run. `assemble` counts as debug.

The keys ship inside the apps, and are readable in the web app.

## Android

Open the project in Android Studio and run the app, or build an APK:

```bash
./gradlew :app:android:assembleDefaultDebug
```

The APKs are in `app/android/build/outputs/apk/`. Join a flavor and a build type for the task name, ex:
`assembleGmsRelease`.

| Flavor | Holds |
|---|---|
| `default` | The free map and place search, which need no key. No Firebase |
| `gms` | Google Maps and Google Places when `PLACES_API_KEY` is set, and Firebase Messaging and Crashlytics when `google-services.json` exists |

Without the key, `gms` uses the free map and place search. Without `google-services.json`, it has no Firebase.

| Build type | Holds |
|---|---|
| `debug` | The test server, with logs. The package name ends with `.test` |
| `release` | The production server, with code shrinking (R8). For phones only, not emulators |
| `preRelease` | The production server, debuggable and not shrunk. Useful for staging and QA |
| `benchmark` | The release build that `app:benchmark` measures |

The native files are compressed in the APK, and unpacked when it is installed. 32-bit `x86` emulators aren't supported.

## iOS

1. Set your Apple team in `app/ios/Configuration/Local.xcconfig`:

   ```
   TEAM_ID=your_team_id
   ```

2. Open `app/ios/iosApp.xcodeproj` in Xcode and run a scheme:

| Scheme | Holds |
|---|---|
| `iosApp` | The free map and place search, which need no key |
| `iosApp-Google` | Google Maps and Google Places when `PLACES_API_KEY` is set |

Both are the same app, with the same bundle ID. The `Debug` configuration uses the test server, and `Release` the
production one. Push messages need [more setup](kmp.md#push-messages).

## Web

```bash
# Run in the browser
./gradlew :app:web:wasmJsBrowserDevelopmentRun

# Build the production website
./gradlew :app:web:wasmJsBrowserDistribution
```
