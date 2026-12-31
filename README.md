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

The web app has [some limits](docs/kmp.md#payments): adding cards and push messages aren't available there.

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

You need JDK 21 and Android Studio, and for iOS a Mac with Xcode 26.

```bash
git clone https://github.com/powerly-ev/open-ev-charge-android-app.git
cd open-ev-charge-android-app
```

Add your server and keys in `secrets.debug.properties`, as described in [Configuration](docs/build.md#configuration). The
map needs no key. Then run an app:

| App | Run |
|---|---|
| Android | `./gradlew :app:android:installDefaultDebug`, or run it from Android Studio |
| iOS | The `iosApp` scheme of `app/ios/iosApp.xcodeproj` in Xcode |
| Web | `./gradlew :app:web:wasmJsBrowserDevelopmentRun` |

The [Build Guide](docs/build.md) has all the keys, the signing, the build variants and Google Maps.

---

## Documentation

| Guide | About |
|---|---|
| [Build](docs/build.md) | Requirements, keys, build variants, and running each app |
| [Architecture](docs/architecture.md) | Layers, modules and tests |
| [Kotlin Multiplatform](docs/kmp.md) | How the shared code is organized, the map, links, push messages and payments |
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
