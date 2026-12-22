# Application Architecture

## 1. Overview

This document describes the overall architecture of Munazzim Meem Alef, including the selected architectural style,
project modules, architectural layers, dependency rules, data flow, and cross-cutting concerns.

The architecture aims to maintain separation of concerns, maintainability, testability, and scalability while avoiding
unnecessary complexity.

## 2. Selected Architecture

The project follows **MVVM (Model-View-ViewModel) combined with Layered Architecture and Clean Architecture
Principles**.

### 2.1 Architectural Pattern

- **MVVM:** Separates the user interface from presentation logic and UI state management.
- **Layered Architecture:** Organizes the application into layers based on their responsibilities.
- **Clean Architecture Principles:** Enforces dependency direction toward the Domain Layer and isolates business logic
  from implementation details.

### 2.2 Architectural Layers

The application consists of three main layers:

1. **Presentation Layer:** Handles the user interface, presentation logic, and UI state.
2. **Domain Layer:** Contains business logic, business rules, entities, and repository contracts.
3. **Data Layer:** Handles data access, persistence, repository implementations, and data mapping.

## 3. Architecture Diagram

```text
----------------------------------------
|          Presentation Layer          |
|       Compose UI + ViewModels        |
----------------------------------------
                    |
                    v
----------------------------------------
|             Domain Layer             |
|    Entities + Use Cases + Contracts  |
----------------------------------------
                    ^
                    |
----------------------------------------
|               Data Layer             |
| Repositories + Data Sources + Storage|
----------------------------------------
```

## 4. Project Modules

The project consists of two primary Gradle modules:

- `desktopApp`: Responsible for desktop application configuration, entry point, and platform-specific integration.
- `shared`: Contains shared application functionality, including presentation, domain, and data layers.

Refer to [MODULES.md](MODULES.md) for detailed module responsibilities.

## 5. Architectural Layers

The `shared` module contains three architectural layers:

- `presentation`
- `domain`
- `data`

Refer to [LAYERS.md](LAYERS.md) for detailed layer responsibilities and organization.

## 6. Dependency Rules

1. The Presentation Layer may depend on the Domain Layer.
2. The Data Layer may depend on the Domain Layer.
3. The Domain Layer must not depend on the Presentation or Data Layers.
4. The Presentation Layer must not directly access data sources.
5. Repository interfaces belong to the Domain Layer, while their implementations belong to the Data Layer.
6. Dependencies must point toward the Domain Layer.
7. Cross-layer communication must follow defined interfaces and contracts.

## 7. Data Flow

The application follows a unidirectional presentation flow:

- User interactions are received by the UI.
- The UI forwards actions to the ViewModel.
- The ViewModel invokes the appropriate Use Case.
- The Use Case executes business rules and communicates through repository interfaces.
- Repository implementations retrieve or modify data through data sources.
- Results are returned to the ViewModel.
- The ViewModel updates the UI state.
- The UI reacts to state changes.

Refer to [DATA_FLOW.md](DATA_FLOW.md) for detailed data flow diagrams.

## 8. Error Handling Strategy

- Use typed errors to represent expected application failures.
- Use sealed interfaces or equivalent structures to model domain-specific errors.
- Handle exceptions at appropriate architectural boundaries.
- Separate validation, business, and data access errors.
- Prevent low-level technical exceptions from leaking into the Presentation Layer.
- Provide meaningful and user-friendly error messages.
- Log unexpected exceptions for debugging.

## 9. Logging Strategy

- Use a consistent logging mechanism.
- Define appropriate log levels: TRACE, DEBUG, INFO, WARN, and ERROR.
- Keep logging independent of business logic.
- Avoid logging sensitive information.
- Include useful contextual information in log messages.
- Apply appropriate log retention and rotation policies if persistent logging is introduced.

## 10. Dependency Injection Strategy

- Centralize dependency initialization and configuration.
- Depend on abstractions rather than concrete implementations.
- Provide dependencies through constructor injection where practical.
- Keep dependency creation outside business logic.
- Prefer a lightweight approach initially and introduce a dedicated dependency injection framework only when justified.

## 11. Architecture Decisions

Architecture-related decisions and their rationale are documented in [DECISIONS.md](DECISIONS.md).

## 12. Architecture Evolution

The architecture may evolve as the project grows.

Any significant architectural change should:

- Have a clear technical justification.
- Preserve the dependency rules whenever possible.
- Avoid unnecessary abstractions and complexity.
- Be documented in the architecture decision records.