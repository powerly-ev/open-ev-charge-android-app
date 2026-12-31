<p align="center">
  <img src="screenshots/logo.png" alt="Powerly Logo" width="120" />
</p>

<h1 align="center">Open EV Charge: Android, iOS and Web App</h1>
<p align="center">Powerly EV charging app. Manage chargers, enable peer-to-peer sharing, integrate payments, and launch your smart energy services, all powered by the Powerly platform.</p>

---

[![License: Apache-2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![Issues](https://img.shields.io/github/issues/powerly-ev/open-ev-charge-android-app)](https://github.com/powerly-ev/open-ev-charge-android-app/issues)
[![Releases](https://img.shields.io/github/v/release/powerly-ev/open-ev-charge-android-app?include_prereleases&sort=semver)](https://github.com/powerly-ev/open-ev-charge-android-app/releases)
[![Stars](https://img.shields.io/github/stars/powerly-ev/open-ev-charge-android-app)](https://github.com/powerly-ev/open-ev-charge-android-app/stargazers)

---

## Table of Contents

- [About Powerly & Vision](#about-powerly--vision)
- [Features](#features)
- [Screenshots](#screenshots)
- [Architecture & Tech Stack](#architecture--tech-stack)
- [Getting Started](#getting-started)
    - [Requirements](#requirements)
    - [Configuration](#configuration)
    - [Android](#android)
    - [iOS](#ios)
    - [Web](#web)
- [Documentation](#documentation)
- [Contributing](#contributing)
- [License](#license)
- [Links](#links)

---

## About Powerly & Vision

**Powerly** is an open-source EV charging platform designed to make electric mobility accessible, scalable, and customizable.
This app is part of that ecosystem, allowing businesses, fleet operators, municipalities, and individuals to launch **branded EV charging apps** in minutes.

The platform supports **open protocols** like **OCPP** and **OCPI**, for charger compatibility, roaming, and backend integrations.
It includes **AI site planning**, **fleet tools**, **real-time analytics**, and **P2P charging** (share your private charger with others).

Read more: [Powerly Open Source](https://www.powerly.app/open-source/)

---

## Features

- White-label EV charging app template for Android, iOS and web
- Charger discovery with filtering by connector type and availability
- Real-time session control & monitoring
- Booking and scheduling charging sessions
- Usage history, cost breakdown & billing
- Peer-to-peer charging support for private chargers
- Roaming & cross-network integration
- OCPP & OCPI protocol support
- Integration-ready with [Powerly API](https://api.powerly.app/docs/)

The web app has [some limits](docs/kmp.md#payments): adding cards, place search and push messages aren't available there.

---

## Screenshots

| Map View | Charging Session | Feedback Screen |
|---|---|---|
| ![Map view](screenshots/map_view.webp) | ![Charging session](screenshots/charging_session.webp) | ![Feedback screen](screenshots/session_rating.webp) |

---

## Architecture & Tech Stack

**Architecture:** Clean Architecture with MVVM. The three apps share their code and UI.

**Languages & Tools:**

- Kotlin Multiplatform
- Compose Multiplatform
- Ktor
- Coroutines
- Multiplatform Settings for local persistence
- Koin for dependency injection
- MapLibre with OpenStreetMap, and Google Maps in the Android `gms` flavor and the iOS `iosApp-Google` target
- Stripe on Android and iOS
- GitHub Actions for CI/CD, with Fastlane for TestFlight

---

## Getting Started

### Requirements

- JDK 21
- The Android SDK, which Android Studio installs
- For iOS: a Mac with Xcode 26

```bash
git clone https://github.com/powerly-ev/open-ev-charge-android-app.git
cd open-ev-charge-android-app
```

### Configuration

#### Secrets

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

#### local.properties

In addition to `sdk.dir`, it may define the package name, version, theme colors and Android signing. All are optional:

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

### Android

Open the project in Android Studio and run the app, or build an APK:

```bash
./gradlew :app:android:assembleDefaultDebug
```

The APKs are in `app/android/build/outputs/apk/`.

| Flavor | Holds |
|---|---|
| `default` | The free map and place search, which need no key |
| `gms` | Google Maps and Google Places when `PLACES_API_KEY` is set, and Firebase Messaging and Crashlytics when `app/android/src/gms/google-services.json` exists |

| Build type | Holds |
|---|---|
| `debug` | The test server, with logs |
| `release` | The production server, optimized |
| `preRelease` | The production server, debuggable. Useful for staging and QA |

Join them for the task name, ex: `assembleGmsRelease`.

### iOS

1. Set your Apple team in `app/ios/Configuration/Local.xcconfig`:

   ```
   TEAM_ID=your_team_id
   ```

2. Open `app/ios/iosApp.xcodeproj` in Xcode and run a scheme:

| Scheme | Holds |
|---|---|
| `iosApp` | The free map and place search, which need no key |
| `iosApp-Google` | Google Maps and Google Places when `PLACES_API_KEY` is set |

The `Debug` configuration uses the test server, and `Release` the production one. Push messages need
[more setup](docs/kmp.md#push-messages).

### Web

```bash
./gradlew :app:web:wasmJsBrowserDevelopmentRun
```

---

## Documentation

| Guide | About |
|---|---|
| [Architecture](docs/architecture.md) | Layers, modules, build variants and tests |
| [Kotlin Multiplatform](docs/kmp.md) | How the shared code is organized, and the setup of each platform |
| [CI Workflows](docs/ci.md) | Builds, deploys, releases and the repository secrets |
| [Customizing the App](docs/customization.md) | Applying a name, logo, colors, languages and keys with a script |
| [Pusher Events](docs/powerly_pusher_docs.md) | The live charging events of the server |
| [Strings Translator](strings-translator/README.md) | Translating the app's texts with Gemini |

---

## Contributing

We welcome contributions!

1. Fork the repository
2. Create a new branch from `test`: `git checkout -b feature/your-feature`
3. Add your changes with tests
4. Commit and push: `git commit -m "Add feature"`
5. Open a pull request into `test`. It runs the tests and builds the three apps

Don't push directly to `test` or `main`: every push builds and deploys all the apps, which is expensive. See [CI Workflows](docs/ci.md#deploys).

---

## License

Distributed under the **Apache License 2.0**.
See [LICENSE](LICENSE) for more information.

---

## Links

- Website: [https://www.powerly.app](https://www.powerly.app)
- API Docs: [https://api.powerly.app/docs/](https://api.powerly.app/docs/)
- Native iOS App: [https://github.com/powerly-ev/open-ev-charge-ios-app](https://github.com/powerly-ev/open-ev-charge-ios-app)
- Powerly Open Source: [https://www.powerly.app/open-source/](https://www.powerly.app/open-source/)

---

<p align="center">Powering the future of electric mobility with open source.</p>
