# Application Architecture — Open Powerly

This document describes the architecture of **`open-ev-charge`**, the Android, iOS and Web client of the **Powerly** open-source EV charging ecosystem. All three apps share their code and UI with **Kotlin Multiplatform** and **Compose Multiplatform**; see the [Kotlin Multiplatform Guide](kmp.md) for the setup of each platform. The architecture is designed to keep the application **scalable**, **modular**, **testable**, and **maintainable** as it grows.

---

## 1. Architectural Overview

The project follows the **MVVM (Model–View–ViewModel)** pattern, guided by **Clean Architecture** principles and a clear separation of concerns. Each app has one host (an `Activity`, a view controller or a web page) that shows the shared `App()`, and every screen is a **Compose** destination.

### Layered Architecture

| Layer | Responsibility |
| --- | --- |
| **UI (View)** | Composable screens that render state and forward user interactions. They contain no business logic and delegate to ViewModels. |
| **ViewModel** | Holds and exposes UI state via `StateFlow`, handles UI events, and coordinates use cases and repositories. |
| **Domain** | Pure business logic expressed as use cases and domain entities. Independent of any framework or data source. |
| **Data** | Repository implementations backed by data sources (network, database, preferences). Exposes a clean API to the layers above and hides implementation details. |

Each layer has a single responsibility, depends only on the layer beneath it, and can be tested in isolation.

---

## 2. Module Structure

The application is split into Gradle modules, each owning a well-defined part of the system. Feature modules depend only on `core` and `common` — never on one another — and the `app:shared` module wires everything together for the three apps.

```
open-ev-charge
├── app
│   ├── shared             # Root UI, navigation graph, DI bootstrap
│   ├── android            # Android app: Activity, flavors, signing
│   ├── ios                # iOS app: Xcode project
│   ├── web                # Web app (Wasm)
│   └── benchmark          # Macrobenchmark & profiling for critical flows
│
├── feature
│   ├── splash              # Launch & initial routing
│   ├── user               # Authentication and onboarding
│   ├── payment            # Payments and Stripe integration
│   ├── vehicles           # Vehicle management
│   ├── main               # Bottom-navigation shell
│   │   ├── home           # Map-based charger discovery
│   │   ├── scan           # QR scanning for chargers
│   │   ├── orders         # Charging history & billing
│   │   └── account        # Account and profile management
│   └── power-source
│       ├── details        # Power-source / charger details
│       └── charging       # Charging session control
│
├── core
│   ├── domain             # Use cases and domain entities (business rules)
│   ├── data               # Repository implementations & data-source contracts
│   ├── network            # Ktor setup, DTOs, API services
│   ├── database           # App settings, login and the cached countries
│   ├── config             # BuildInfo: build type, version and secrets
│   └── managers           # Cross-cutting managers (location, live updates, notifications)
│
├── common
│   ├── navigation         # Shared navigation routes & contracts
│   ├── platform           # Platform code: logging, storage, HTTP, location, notifications, Stripe
│   ├── ui                 # Reusable Compose components
│   ├── resources          # Themes, strings, drawables, dimensions
│   └── testing            # Test utilities, fixtures, and base classes
│
└── build-logic            # Gradle convention plugins (see §6)
```

### App Modules

- **`app:shared`** — the root UI, the top-level navigation graph and the dependency graph.
- **`app:android`**, **`app/ios`**, **`app:web`** — the entry point of each platform. They start `app:shared` and hold what only that platform needs.

### Feature Modules

Feature modules encapsulate user-facing functionality and apply MVVM internally. Because they are isolated from each other, features can evolve independently and be developed in parallel.

### Core Modules

Core modules provide the business and infrastructure foundation shared across features — the domain layer (`core:domain`), data layer (`core:data`), and the platform integrations they rely on (`network`, `database`, `managers`).

### Common Modules

Common modules host the shared presentation and tooling layer: navigation contracts, reusable UI components, design resources, platform code, and testing infrastructure.

### Benchmark Module

- **`app:benchmark`** — Macrobenchmarks and profiling for performance-critical app flows (e.g. startup and navigation).

---

## 3. Dependency Management

- **Dependency Injection** — [Koin](https://insert-koin.io/) provides the DI graph. Modules declare their own definitions, which are injected into ViewModels, repositories, and use cases.
- **Module Dependencies** — Feature modules depend only on `core` and `common` modules, never on each other, preserving loose coupling. The `app:shared` module composes the full graph.
- **Version Catalog** — Dependencies and versions are centralized in a Gradle [version catalog](https://docs.gradle.org/current/userguide/version_catalogs.html) (`gradle/libs.versions.toml`).

---

## 4. Tech Stack

- **Language:** [Kotlin](https://kotlinlang.org/)
- **UI:** [Compose Multiplatform](https://www.jetbrains.com/compose-multiplatform/)
- **Architecture Components:** ViewModel, StateFlow, Navigation
- **Storage:** [Multiplatform Settings](https://github.com/russhwolf/multiplatform-settings)
- **Networking:** Ktor
- **Asynchrony:** Kotlin Coroutines & Flow
- **Dependency Injection:** [Koin](https://insert-koin.io/)
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/)

**Testing:**

- Unit — `kotlin.test` for `core`, on every target; [JUnit 4](https://junit.org/junit4/) and [MockK](https://mockk.io/) for `feature`, on the JVM; [Turbine](https://github.com/cashapp/turbine)
- UI — Compose Test APIs, in `src/androidTest/java` of a feature
- E2E — on-device journeys with fake repositories, installed via a custom instrumentation runner
- QA — [Maestro](https://maestro.mobile.dev/) black-box flows

### Running the Test Suites

```bash
# Unit tests (JVM, no device) — all modules
./gradlew testAndroidHostTest

# Compose UI tests of the features (needs a device/emulator)
./gradlew connectedAndroidDeviceTest

# On-device E2E journeys (needs a device/emulator)
./gradlew :app:android:connectedDefaultDebugAndroidTest
```

**Maestro QA flows** live in `.maestro/` and run against the installed app (`appId: com.powerly.open.test`), independent of Gradle. Install the [Maestro CLI](https://maestro.mobile.dev/getting-started/installing-maestro), then with a device/emulator connected and the app installed:

```bash
# Run the whole suite in the configured order (smoke → login → balance → vehicles → profile)
maestro test .maestro/

# Run a single flow
maestro test .maestro/login.yaml
```

---

## 5. Build Variants & Product Flavors

The app uses Gradle's variant system to support multiple build configurations.

### Build Types

- **`debug`** — Development builds with debug symbols and verbose logging.
- **`release`** — Production builds with code shrinking (R8/ProGuard), signing, and optimizations.

### Product Flavors

Flavors are defined on the `services` dimension:

- **`default`** — Base build without Firebase / Google services.
- **`gms`** — Google Mobile Services build, adding Firebase Cloud Messaging and Crashlytics.

> `gms` builds require a `google-services.json` under `app/android/src/gms/`.

**Resulting variants:**

- `defaultDebug`
- `gmsDebug`
- `defaultRelease`
- `gmsRelease`
- `gmsPreRelease` — production API, debuggable

---

## 6. Build Logic (`build-logic`)

The included `build-logic` build centralizes Gradle configuration through Kotlin DSL **convention plugins**, keeping module build scripts DRY and type-safe. It provides shared conventions for:

- Multiplatform library, Compose and feature modules
- Koin and serialization
- `BuildInfo`, the build type and the secrets
- On-device test modules

---

## 7. CI/CD with Fastlane

[Fastlane](https://fastlane.tools/) automates the Android build and release pipelines:

- **Build Automation** — Generates debug and release builds across flavors.
- **Code Signing** — Manages signing keys and provisioning.
- **Distribution** — Publishes builds to the configured distribution channels.

---

## 8. Future-Proofing & Best Practices

- Keep features **modularized** to enable parallel development and on-demand delivery.
- Keep business logic in **`core:domain`**, isolated from frameworks and data sources.
- Centralize dependencies through the **Gradle version catalog**.
- Treat module boundaries as contracts — depend on abstractions, not implementations.

---

## Final Note

This document is a **living resource** — keep it in sync as the project evolves. Its purpose is to guide contributors and keep the codebase clean, scalable, and ready to power the future of electric mobility.
