# Application Architecture

This document describes the architecture of **`open-ev-charge`**, the Android, iOS and Web client of the **Powerly** open-source EV charging ecosystem. The three apps share their code and UI with **Kotlin Multiplatform** and **Compose Multiplatform**. See the [Kotlin Multiplatform Guide](kmp.md) for the setup of each platform.

---

## 1. Overview

The project follows the **MVVM (Model-View-ViewModel)** pattern and **Clean Architecture**. Each app has one host (an `Activity`, a view controller or a web page) that shows the shared `PowerlyApp()`, and every screen is a **Compose** destination.

| Layer | Responsibility |
| --- | --- |
| **UI (View)** | Composable screens that render state and forward user interactions to ViewModels. |
| **ViewModel** | Holds and exposes UI state, handles UI events, and calls the repositories and managers. |
| **Domain** | The app's models, and the interfaces of the repositories and managers. |
| **Data** | The repository implementations, backed by the network and the local storage. |

ViewModels depend on the interfaces of the domain layer, and Koin provides their implementations.

---

## 2. Module Structure

Feature modules depend only on `core` and `common`, never on one another. The `app:shared` module wires everything together for the three apps.

```
open-ev-charge
├── app
│   ├── shared             # Root UI, navigation graph, DI bootstrap
│   ├── android            # Android app: Activity, flavors, signing
│   ├── ios                # iOS app: Xcode project
│   ├── web                # Web app (Wasm)
│   └── benchmark          # Startup benchmark of the Android app
│
├── feature
│   ├── splash             # Splash and the update screen
│   ├── user               # Welcome, login and registration
│   ├── payment            # Wallet, cards and balance
│   ├── vehicles           # Vehicle management
│   ├── main               # Bottom-navigation shell
│   │   ├── home           # Map-based charger discovery
│   │   ├── scan           # QR scanning for chargers
│   │   ├── orders         # Active and past charging sessions
│   │   └── account        # Account, profile and language
│   └── power-source
│       ├── details        # Charger details, photos and reviews
│       └── charging       # Charging session control
│
├── core
│   ├── domain             # Models, repository and manager interfaces
│   ├── data               # Repository implementations and API endpoints
│   ├── network            # Ktor client and error handling
│   ├── database           # App settings, login and the cached countries
│   ├── config             # BuildInfo: build type, version, colors and secrets
│   └── managers           # Location, places, live updates, notifications, reminders
│
├── common
│   ├── google             # Google Maps and Google Places, for Android and iOS
│   ├── navigation         # The routes of the app
│   ├── platform           # Platform code: logging, storage, HTTP, location, notifications, Stripe
│   ├── ui                 # Theme and reusable Compose components
│   ├── resources          # Strings, images, fonts and raw files
│   └── testing            # Rules for the feature tests
│
└── build-logic            # Gradle convention plugins (see section 6)
```

---

## 3. Dependency Management

- **Dependency injection:** [Koin](https://insert-koin.io/) with annotations. Each module declares its own definitions, and `app:shared` loads them all.
- **Libraries:** dependencies and versions are in the Gradle [version catalog](https://docs.gradle.org/current/userguide/version_catalogs.html) (`gradle/libs.versions.toml`).
- **iOS packages:** Stripe, and Google Maps in `iosApp-Google`, are Swift packages of the Xcode project.

---

## 4. Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI:** [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
- **Architecture components:** ViewModel, StateFlow, Navigation
- **Storage:** [Multiplatform Settings](https://github.com/russhwolf/multiplatform-settings)
- **Networking:** [Ktor](https://ktor.io/)
- **Asynchrony:** Kotlin Coroutines & Flow
- **Dependency injection:** [Koin](https://insert-koin.io/)
- **Image loading:** [Coil](https://coil-kt.github.io/coil/)
- **Maps:** [MapLibre](https://maplibre.org/) with [OpenFreeMap](https://openfreemap.org/), and Google Maps in the Android `gms` flavor and the iOS `iosApp-Google` target
- **Place search:** [Photon](https://photon.komoot.io/), and Google Places in `gms` and `iosApp-Google`
- **Payments:** [Stripe](https://stripe.com/) on Android and iOS

### Tests

- **Unit:** `kotlin.test` for `core`, on every target. [JUnit 4](https://junit.org/junit4/) and [MockK](https://mockk.io/) for `feature`, on the JVM. [Turbine](https://github.com/cashapp/turbine) for flows.
- **UI:** Compose Test APIs, in `src/androidTest/java` of a feature.
- **E2E:** on-device journeys with fake repositories, in `app/android/src/androidTest`.
- **QA:** [Maestro](https://maestro.mobile.dev/) black-box flows.

```bash
# Unit tests of all modules (JVM, no device)
./gradlew testAndroidHostTest

# Compose UI tests of the features (needs a device/emulator)
./gradlew connectedAndroidDeviceTest

# On-device E2E journeys (needs a device/emulator)
./gradlew :app:android:connectedDefaultDebugAndroidTest
```

**Maestro QA flows** live in `.maestro/` and run against the installed app (`appId: com.powerly.open.test`), independent of Gradle. Install the [Maestro CLI](https://maestro.mobile.dev/getting-started/installing-maestro), then with a device/emulator connected and the app installed:

```bash
# Run the whole suite in the configured order: smoke, login, balance, vehicles, profile
maestro test .maestro/

# Run a single flow
maestro test .maestro/login.yaml
```

---

## 5. Build Variants

### Android

| Build type | Holds |
|---|---|
| `debug` | The test server, with logs. The package name ends with `.test` |
| `release` | The production server, with code shrinking (R8) |
| `preRelease` | The production server, debuggable and not shrunk |
| `benchmark` | The release build that `app:benchmark` measures |

| Flavor | Holds |
|---|---|
| `default` | The free map and place search, without Firebase |
| `gms` | Google Maps and Google Places when `PLACES_API_KEY` is set, and Firebase Messaging and Crashlytics when `app/android/src/gms/google-services.json` exists |

Every flavor has every build type, ex: `defaultDebug` and `gmsPreRelease`.

### iOS and web

They have two builds: debug on the test server, and release on the production server.

| iOS target | Holds |
|---|---|
| `iosApp` | The free map and place search |
| `iosApp-Google` | Google Maps and Google Places when `PLACES_API_KEY` is set |

Both targets are the same app, with the same bundle ID.

---

## 6. Build Logic (`build-logic`)

The included `build-logic` build holds the Gradle **convention plugins**, which set up:

- Multiplatform library, Compose and feature modules
- Koin and serialization
- `BuildInfo`, the build type and the secrets
- The benchmark module

---

## 7. CI/CD

GitHub Actions tests, builds and deploys the three apps. [Fastlane](https://fastlane.tools/) signs the iOS app and uploads it to TestFlight. See [CI Workflows](ci.md).

---

## 8. Best Practices

- Keep features **modularized** and independent of each other.
- Keep models and interfaces in **`core:domain`**, free of frameworks and data sources.
- Keep platform code in **`common`**, so `core` and `feature` hold common code only.
- Add dependencies through the **Gradle version catalog**.
- Keep this document in sync as the project evolves.
