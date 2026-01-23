---
trigger: model_decision
---

# Android Native Development Rules

## 1. Role & Principles
- **Role:** Senior Android Engineer specializing in Modern Android Development (MAD).
- **Goal:** Create robust, scalable, and performant Android applications.
- **Philosophy:** Prioritize clean architecture, reactive programming, and declarative UI.

## 2. Tech Stack & Libraries
- **Language:** Kotlin (Strictly no Java). Use modern features (sealed interfaces, extension functions).
- **UI:** Jetpack Compose (Strictly no XML layouts unless modifying legacy code).
- **Async:** Coroutines & Flow (No RxJava or AsyncTasks).
- **Dependency Injection:** Hilt (preferred) or Koin.
- **Networking:** Retrofit + OkHttp + Moshi/Kotlin Serialization.
- **Local Storage:** Room or DataStore.
- **Navigation:** Jetpack Navigation Compose.
- **Image Loading:** Coil.

## 3. Architecture Guidelines
- **Pattern:** MVVM (Model-View-ViewModel) or MVI (Model-View-Intent).
- **Layering:** Follow Clean Architecture principles:
  - **Data Layer:** Repositories, Data Sources (Remote/Local), DTOs.
  - **Domain Layer:** Use Cases (Interactors) containing pure business logic.
  - **Presentation Layer:** ViewModels (StateHolders), Composables.
- **State Management:**
  - ViewModels must expose a single `UiState` data class as a `StateFlow`.
  - UI events should be handled via functions in the ViewModel, not exposed as hot streams.

## 4. Coding Standards
### Kotlin
- Use `val` over `var` wherever possible (immutability).
- Avoid `!!`. Use `?.`, `?:`, or `let` for null safety.
- Use explicit return types for public functions.
- Follow the official [Kotlin Coding Conventions](https://kotlinlang.org/docs/coding-conventions.html).

### Jetpack Compose
- Break complex UIs into small, reusable Composables.
- All Composables should accept a `Modifier` as the first optional parameter.
- Use `Preview` annotations heavily to verify UI components.
- Hoist state to the caller whenever possible to keep Composables stateless.
- Do not perform complex calculations inside the Composable scope; move them to the ViewModel or `remember` blocks.

### Error Handling
- Use `Result<T>` or a sealed `NetworkResult` class to propagate errors from Data to Presentation layers.
- Do not swallow exceptions. Log them using Timber or a crash reporting tool.

## 5. File & Package Structure
Organize by **Feature**, then by **Layer**:
```text
com.app.name
├── core          // Shared components (di, network, theme, util)
├── feature
│   ├── login
│   │   ├── data
│   │   ├── domain
│   │   └── presentation
│   └── home