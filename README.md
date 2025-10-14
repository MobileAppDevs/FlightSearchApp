## FlightSearchApp

Android app to search flights using a clean MVVM architecture with Jetpack Compose, Hilt for DI, Coroutines/Flow, and Retrofit.

### Instructions to run the app

- **Prerequisites**
  - Android Studio (Koala or Jellyfish or newer) with AGP support up to 8.13.0
  - Android SDK 24+ (target/compile SDK 36)
  - Gradle wrapper bundled with the project
  - JDK 17 (recommended). Project JVM target is 11

- **Clone and open**
  - Open the project in Android Studio: File → Open → select this folder
  - Let Gradle sync complete

- **Run from Android Studio**
  - Create or select an emulator (Android 8.0+ recommended) or connect a device
  - Click Run ▶ to launch the `app` module

- **Build from terminal**
  - Debug build: `./gradlew :app:assembleDebug`
  - Install on a connected device: `./gradlew :app:installDebug`
  - Run connected tests: `./gradlew :app:connectedAndroidTest`

Notes:
- The project uses AGP `8.13.0` (see `gradle/libs.versions.toml`). If your Android Studio warns about AGP compatibility, upgrade Studio or align with this AGP.

### Time spent

Approx 1 day.

### Design and architecture decisions

- **Architecture**: MVVM
  - `ViewModel` (e.g., `FlightViewModel`) owns UI state and handles UI events using `StateFlow`
  - `Repository` (`FlightRepository`) abstracts data access (network + simple in-memory cache)
  - UI built with **Jetpack Compose** collects state and delegates actions to the ViewModel

- **Dependency Injection**: **Hilt** for DI (`@HiltViewModel`, `@AndroidEntryPoint`), enabling scoped dependencies and easy testing

- **Concurrency**: **Coroutines** with `viewModelScope` and `Dispatchers.IO`; state exposed via `StateFlow`

- **Networking**: **Retrofit/OkHttp** for API calls; manual JSON parsing with Gson; simple in-memory cache keyed by route and date

- **State**: Single source of truth in `FlightSearchState` for loading, data, and error; additional inputs tracked as flows

- **Build & tooling**: Version catalogs (`gradle/libs.versions.toml`), AGP `8.13.0`, Kotlin, Compose BOM

### Project structure (high-level)

- `app/src/main/java/com/ongraph/flightsearchapp`
  - `ui/` — Compose screens and UI
  - `ui/flights/` — `FlightScreen`, `SearchViewModel`, UI state/events
  - `data/` — repository, remote services, models
  - `data/repository/` — `FlightRepository`
  - `data/remote/` — Retrofit services
  - `data/model/` — DTOs and UI state models

### 📱 App Screenshots

![Home](docs/screenshots/home_screen.jpg)
![Results](docs/screenshots/screen_result.jpg)


