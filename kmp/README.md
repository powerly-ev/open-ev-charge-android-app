# Open Powerly KMP

Kotlin Multiplatform build of the app for Android, iOS and Web (Wasm). It is a separate Gradle
build: open this folder in the IDE.

## Modules

| Module | Holds |
|---|---|
| `androidApp` | Android app, flavors and signing |
| `iosApp` | Xcode project, links the `Shared` framework |
| `webApp` | Wasm app |
| `shared` | The root UI the three apps start |
| `core:config` | `BuildInfo`: build type, version and secrets |
| `core:logging` | `AppLog`: the logger for all platforms |

## Adding a module

1. Add `include(":core:network")` to `settings.gradle.kts`.
2. Create `core/network/build.gradle.kts` with the plugins it needs.
3. Put common code in `src/commonMain/kotlin`, and platform code in `androidMain`, `iosMain` and `wasmJsMain`.

| Plugin | Adds |
|---|---|
| `powerly.kmp.library` | Android, iOS and Wasm targets, and the test libraries |
| `powerly.kmp.compose` | The above, Compose, lifecycle and `composeResources` |
| `powerly.kmp.feature` | The above, Koin, serialization, navigation, `core:config` and `core:logging` |
| `powerly.koin` | Koin and its compiler plugin |
| `powerly.serialization` | Kotlin serialization with JSON |
| `powerly.buildinfo` | The generated `BuildInfo` object |

The Android namespace is the module path: `:core:network` is `com.powerly.core.network`.

## Configuration

Each file is read from this folder first, then from the parent folder.

- **Versions and libraries:** `gradle/libs.versions.toml`.
- **`local.properties`:** signing keys (`DEBUG_*`, `RELEASE_*`), and optional `PACKAGE_NAME`, `VERSION_NAME` and
  `VERSION_CODE`. Signing keys can also come from environment variables.
- **Secrets:** `secrets.debug.properties` for debug, `secrets.production.properties` for release and preRelease.
  Missing keys are read from `secrets.default.properties`.
- **gms flavor:** needs `androidApp/src/gms/google-services.json`.
- **iOS:** `iosApp/Configuration/Config.xcconfig`, with machine values in `Local.xcconfig`.

`BuildInfo` follows the requested task, so build one build type per run. `assemble` counts as debug.

Everything in `BuildInfo` ships inside the apps, and is readable in the web app.

## Logging

`AppLog.i(TAG, "message")` writes to logcat, the iOS system log or the browser console.

- `AppLog.minLevel` drops lower levels. It is `VERBOSE` in debug and preRelease, and `NONE` in release.
- `AppLog.mutedTags` drops the lines of the given tags.
