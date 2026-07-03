# Architecture & Technical Design Decisions

This document outlines the architectural structure, data flows, and technical choices implemented in this project. 

---

## 📐 Dependency Direction
As defined by Clean Architecture, dependencies point strictly inward. The **Domain** layer lies at the center and is completely isolated. It remains unaffected by database choices, networking libraries, or UI frameworks.

```text
               ┌──────────────────────────────┐
               │         Presentation         │
               │ (UI, ViewModels, Compose)   │
               └──────────────┬───────────────┘
                              │ (Depends on)
                              ▼
 ┌────────────────────────────────────────────────────────┐
 │                         Domain                         │
 │     (Pure Kotlin - Use Cases, Entities, Contracts)     │
 └────────────────────────────▲───────────────────────────┘
                              │ (Implements Contracts)
                              │
               ┌──────────────┴───────────────┐
               │             Data             │
               │  (Room DB, Retrofit, Impls)  │
               └──────────────────────────────┘
```

---

## 🗂️ Project Directory Structure

```text
com.rohith.cleanarchsample
├── CleanArchitectureApp.kt  <- Hilt Application Entry Point
├── MainActivity.kt          <- Hosts the Navigation Graph
│
├── di/                      <- Dependency Injection
│   └── AppModule.kt         <- Provides Singletons (Room, Retrofit, Repositories)
│
├── domain/                  <- Pure Core Business Rules
│   ├── model/
│   │   └── User.kt          <- Pure Domain Entity (No annotations)
│   ├── repository/
│   │   └── UserRepository.kt<- Abstract Contract
│   └── usecase/
│       ├── GetUsersUseCase.kt
│       ├── GetUserDetailUseCase.kt
│       └── RefreshUsersUseCase.kt
│
├── data/                    <- Infrastructure & Framework Implementations
│   ├── local/               <- Cache Data Source (Room DB)
│   │   ├── entity/
│   │   │   └── UserEntity.kt
│   │   ├── UserDao.kt
│   │   └── UserDatabase.kt
│   ├── remote/              <- Network Data Source (Retrofit API)
│   │   ├── dto/
│   │   │   └── UserDto.kt
│   │   └── UserApiService.kt
│   ├── mapper/
│   │   └── UserMappers.kt   <- Extension Mappers (DTO -> Entity -> Domain)
│   └── repository/
│       └── UserRepositoryImpl.kt <- Repository logic & caching strategies
│
└── presentation/            <- UI & State Management (MVVM)
    ├── navigation/
    │   ├── Screen.kt        <- Route constants and parameter builders
    │   └── Navigation.kt    <- Setup Compose NavHost
    ├── ui/theme/            <- M3 colors, typography, styles
    ├── user_list/           <- List screen components
    │   ├── components/
    │   │   └── UserListItem.kt
    │   ├── UserListScreen.kt
    │   ├── UserListViewModel.kt
    │   ├── UserListState.kt
    │   └── UserListEvent.kt
    └── user_detail/         <- Profile detail components
        ├── UserDetailScreen.kt
        ├── UserDetailViewModel.kt
        └── UserDetailState.kt
```

---

## ⚙️ Core Engineering Patterns

### 1. Offline-First Caching Strategy
The application utilizes Room database as the **Single Source of Truth (SSOT)**.
- **Reading Data**: The UI observes the local database flow via `GetUsersUseCase`. Whenever local data updates, the UI renders it instantly.
- **Syncing Data**: When the user requests a refresh (e.g. on launch or swipe-to-refresh), the UI calls `RefreshUsersUseCase`. This triggers the network request in `UserRepositoryImpl`.
- **Merging Data**: Once the network request completes, the repository updates the database cache. The database flow then automatically emits the updated list to the observer.
This prevents direct exposure of network streams to the UI, reducing jitter and supporting seamless offline usage.

### 2. Strict Boundary Mapping
To avoid coupling, different models are used across layers:
- `UserDto` (Data layer, maps to JSON API structure)
- `UserEntity` (Data layer, maps to SQLite local DB structure)
- `User` (Domain layer, pure Kotlin model)
Mapping between these boundaries is kept clean and legible through extension functions defined in `UserMappers.kt`.

### 3. State Management with StateFlow
ViewModels combine multiple state flows (e.g. database query updates, active search query, network error state, and loading spinners) into a single cohesive UI state object. This ensures predictable state handling and prevents race conditions.

---

## 🧪 Testing Approach
Separating the codebase makes testing simple and decoupled:
- **Domain Use Cases**: Tested with standard mock implementations of repositories (`GetUsersUseCaseTest.kt`).
- **Data Repositories**: Tested using mock API clients to verify that the cache clears and inserts data in the correct order (`UserRepositoryImplTest.kt`).
- **ViewModels**: Tested by mocking Use Cases, verifying that states change appropriately when actions or cache emissions occur (`UserListViewModelTest.kt`).
