# Object-Oriented Programming in Fitness Tracker Android App

## Part A: Object Orientation in Kotlin and Android

Kotlin is a modern object-oriented language that integrates OOP principles including encapsulation, inheritance, polymorphism, and abstraction. These principles are extensively applied throughout the Fitness Tracker application to enhance code quality and maintainability. Encapsulation was implemented through ViewModel classes and repository patterns, where internal state is protected within `MutableStateFlow` objects and exposed only through immutable `StateFlow` interfaces. This ensures UI components interact exclusively through controlled state updates, preventing direct mutation of implementation details. Polymorphism was achieved through sealed class hierarchies, enabling multiple behavior variations to be represented through unified type systems. Kotlin data classes represent immutable domain entities such as `User`, `Workout`, `FitnessGoal`, and `Activity`, ensuring referential transparency and predictable UI rendering. Dependency injection using Hilt leverages OOP principles by abstracting implementation details behind repository classes, improving testability and separation of concerns.

---

## Part B: Inheritance Usage

Inheritance was strategically employed in three distinct areas to support code reuse and structural organization:

### **Example 1: Sealed Class Hierarchy for Result Handling**

A sealed class hierarchy was implemented to represent API operation states: `Success`, `Error`, and `Loading`. Each subclass inherits from the sealed `Result<T>` parent, enabling exhaustive pattern matching within ViewModel logic. This polymorphic approach allows the application to model multiple related outcomes within a single type hierarchy without inspecting low-level implementation details. The compiler enforces exhaustive `when` expressions, ensuring all possible states are handled. This sealed hierarchy is used consistently across all repositories (`AuthRepository`, `WorkoutRepository`, `GoalRepository`, `ActivityRepository`) and ViewModels, creating a uniform error handling mechanism throughout the application. The generic type parameter demonstrates covariance, allowing flexible type handling while maintaining type safety. UI components render loading indicators, error messages, or data lists based on the concrete subclass, improving consistency and reducing conditional branching.

### **Example 2: ViewModel Inheritance for Lifecycle Management**

All ViewModels inherit from Android's `ViewModel` class, establishing a consistent pattern for lifecycle-aware state management. Five distinct ViewModels inherit this base class: `AuthViewModel` manages authentication state, `WorkoutViewModel` manages workout operations, `GoalViewModel` manages fitness goals, `DashboardViewModel` aggregates dashboard metrics, and `LiveTrackingViewModel` manages GPS tracking. Each ViewModel encapsulates domain-specific state using `MutableStateFlow` internally and exposes immutable `StateFlow` interfaces to UI components. By inheriting from `ViewModel`, each screen gains automatic state persistence across configuration changes such as device rotation. The `viewModelScope` property, inherited from the base class, automatically cancels coroutines when the ViewModel is destroyed, preventing memory leaks. This inheritance pattern ensures consistent behavior across all screens while reducing code duplication and improving maintainability.

### **Example 3: Base Repository Class for Common Error Handling**

A base repository class was implemented to provide common error handling logic that all repositories inherit from. The `BaseRepository` class encapsulates HTTP exception handling and Result emission through a protected `handleApiCall()` method, which is inherited by `WorkoutRepository`, `GoalRepository`, `AuthRepository`, and `ActivityRepository`. Each concrete repository inherits this method, eliminating code duplication and ensuring consistent error handling across all data layer operations. When repositories inherit from `BaseRepository`, they gain automatic logging, HTTP error parsing, and Result wrapping without reimplementing this logic. This inheritance pattern improves maintainability because error handling changes only need to be made in the base class, automatically benefiting all derived repositories. The protected `handleApiCall()` method demonstrates encapsulation, where implementation details are hidden from external classes while being accessible to child repositories. This inheritance hierarchy ensures that all repositories follow the same error handling strategy, reducing bugs and improving code consistency throughout the data layer.

---

## Summary

Object-oriented inheritance techniques enabled type-safe result handling through sealed classes, consistent lifecycle management across ViewModels, and unified error handling through base repository inheritance, collectively supporting clean architecture, code reusability, and maintainability throughout the Fitness Tracker application.
