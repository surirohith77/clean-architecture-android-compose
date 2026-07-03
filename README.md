# Android Clean Architecture Showcase

A reactive, offline-first Android application built with Kotlin, Jetpack Compose, and Hilt. This project demonstrates Clean Architecture principles, reactive data flows, and robust local caching strategies.

---

## 🚀 Key Engineering Highlights
- **Single Source of Truth (SSOT)**: The presentation layer observes the local database cache reactively. The UI never queries the network directly, guaranteeing a seamless offline experience.
- **Reactive Data Streams**: Utilizes Kotlin `Flow` and `StateFlow` to propagate state changes from the database up to the Jetpack Compose UI.
- **Pure Domain Boundary**: The domain layer has zero Android dependencies, database annotations (Room), or network annotations (Gson). This isolates core business rules and prevents external API changes from breaking domain logic.
- **Modern Jetpack Compose**: A fully declarative UI leveraging Material 3 design guidelines and responsive state handling.
- **Comprehensive Unit Testing**: Standard JUnit 4, Mockito, and Truth assertion coverage validating Use Cases, Repository caching, and ViewModel state combination.

---

## 🛠️ Architecture Stack
- **UI**: Jetpack Compose (Material 3)
- **Dependency Injection**: Dagger-Hilt
- **Local DB**: Room Database
- **Networking**: Retrofit & OkHttp
- **Asynchronous Execution**: Kotlin Coroutines & Flow
- **Dependency Management**: Gradle Version Catalog (`libs.versions.toml`)

---

## 📂 Layer Responsibilities

The codebase follows the classic 3-layer Clean Architecture boundary:

1. **Domain Layer**: Core business logic. Contains pure Kotlin data entities, repository interfaces, and use cases.
2. **Data Layer**: Infrastructure and frameworks. Handles Room caching, Retrofit REST API requests, data mappers, and repository implementations.
3. **Presentation Layer**: UI and state management. Houses Compose screens, ViewModels, states, events, and navigation.

See [ARCHITECTURE.md](ARCHITECTURE.md) for a detailed look at the data flow and package directory layout.

---

## ⚙️ Setup & Run
1. Clone this repository.
2. Open Android Studio (Koala or newer recommended).
3. Import the project and allow Gradle to sync.
4. Run the app on an Android Emulator or connected physical device (API Level 24+).

---

## 🧪 Testing
Run the unit test suite via command line:
```bash
./gradlew test
```
Or execute them directly in Android Studio by right-clicking `app/src/test` and choosing **Run 'All Tests'**.
