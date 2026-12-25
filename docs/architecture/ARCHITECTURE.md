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

The application consists of four main layers:

1. **Presentation Layer:** Handles the user interface, presentation logic, and UI state.
2. **Application Layer:** Coordinates application services, handles operation failures, and configures logging.
3. **Domain Layer:** Contains business logic, business rules, entities, use cases, and repository contracts.
4. **Data Layer:** Handles data access, persistence, repository implementations, and data mapping.

## 3. Architecture Diagram

```text
----------------------------------------
|          Presentation Layer          |
|            Compose UI                |
----------------------------------------
                    |
                    v
----------------------------------------
|          Application Layer            |
| Services + Error Handling + Logging   |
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
- `shared`: Contains shared application functionality, including presentation, application, domain, and data layers.

Refer to [MODULES.md](MODULES.md) for detailed module responsibilities.

## 5. Architectural Layers

The `shared` module contains four architectural layers:

- `presentation`
- `application`
- `domain`
- `data`

Refer to [LAYERS.md](LAYERS.md) for detailed layer responsibilities and organization.

## 6. Dependency Rules

1. The Presentation Layer may depend on Application services and presentation-facing Domain types.
2. The Application Layer may depend on the Domain Layer but not on Presentation or Data implementations.
3. The Data Layer may depend on the Domain Layer.
4. The Domain Layer must not depend on the Application, Presentation, or Data Layers.
5. The Presentation Layer must not directly access repositories or data sources.
6. Repository interfaces belong to the Domain Layer, while their implementations belong to the Data Layer.
7. Dependencies must point toward the Domain Layer through defined interfaces and contracts.

## 7. Data Flow

The application follows a unidirectional presentation flow:

- User interactions are received by the UI.
- The UI invokes the matching Application service.
- The service coordinates Domain Use Cases and applies operation-level error handling.
- The Use Case executes business rules and communicates through repository interfaces.
- Repository implementations retrieve or modify data through data sources.
- Results are returned through the Application service.
- The Presentation Layer updates the UI state.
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
- Preserve cancellation and expected domain errors while translating unexpected failures to typed application exceptions.

## 9. Logging Strategy

- Use a consistent logging mechanism.
- Define appropriate log levels: TRACE, DEBUG, INFO, WARN, and ERROR.
- Keep logging independent of business logic.
- Avoid logging sensitive information.
- Include useful contextual information in log messages.
- Keep exception messages and sensitive user data out of default console output.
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