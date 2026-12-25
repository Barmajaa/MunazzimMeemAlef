# Architectural Layers

## 1. Overview

This document defines the responsibilities, internal structure, and dependency rules of the architectural layers used in
Munazzim Meem Alef.

The application follows a four-layer architecture:

1. Presentation Layer
2. Application Layer
3. Domain Layer
4. Data Layer

All four layers are initially organized inside the `shared` module.

## 2. Presentation Layer

### Purpose

Responsible for presenting application information to users and handling user interactions.

### Responsibilities

- Compose UI screens.
- Reusable UI components.
- ViewModels.
- UI state management.
- User interaction handling.
- Presentation-specific validation.
- Displaying loading, success, and error states.

### Main Components

- **View:** Displays application information and receives user interactions.
- **ViewModel:** Processes UI actions, invokes Application services, and exposes UI state.
- **UI State:** Represents the current state of the interface.
- **UI Events:** Represents one-time presentation events when needed.

### Suggested Package Structure

```text
presentation/
├── screens/
├── components/
├── viewmodel/
└── state/
```

## 3. Application Layer

### Purpose

Coordinates application operations between the Presentation and Domain Layers without exposing repositories to the UI.

### Responsibilities

- Provide application services for tasks, ideas, jobs, companies, time tracking, notifications, and settings.
- Coordinate existing Domain Use Cases and repository contracts.
- Centralize operation-level error handling and logging.
- Preserve cancellation and keep low-level failure details out of user-facing messages.
- Assemble service dependencies at the application composition root.

### Main Components

- **Application Services:** Expose focused operations to the Presentation Layer.
- **Error Handler:** Preserves typed domain failures and wraps unexpected operation failures.
- **Logger:** Emits contextual messages at consistent log levels without logging sensitive values.

### Suggested Package Structure

```text
application/
├── error/
├── logging/
└── service/
```

## 4. Domain Layer

### Purpose

Contains the core business logic and rules of the application.

This layer must remain independent of UI frameworks, databases, and external implementation details.

### Responsibilities

- Define business entities.
- Define business rules.
- Implement Use Cases.
- Define repository interfaces.
- Perform domain-level validation.
- Define domain-specific errors.

### Main Components

- **Entities:** Represent core business concepts.
- **Use Cases:** Encapsulate individual business operations.
- **Repository Interfaces:** Define contracts for accessing application data.
- **Domain Errors:** Represent business-related failures.

### Suggested Package Structure

```text
domain/
├── model/
├── repository/
├── usecase/
└── error/
```

## 5. Data Layer

### Purpose

Responsible for retrieving, storing, and managing application data.

### Responsibilities

- Implement repository interfaces.
- Manage data sources.
- Handle local persistence.
- Map data between storage models and domain models.
- Handle data access errors.
- Manage data serialization and deserialization when required.

### Main Components

- **Repository Implementations:** Implement domain repository contracts.
- **Data Sources:** Provide access to storage and external data sources.
- **Data Models:** Represent data used by storage and data transfer mechanisms.
- **Mappers:** Convert between data models and domain models.

### Suggested Package Structure

```text
data/
├── repository/
├── datasource/
├── model/
└── mapper/
```

## 6. Dependency Rules

The following dependency rules must be respected:

| Layer        | May Depend On              |
|--------------|----------------------------|
| Presentation | Application, Domain        |
| Application  | Domain                     |
| Domain       | No other application layer |
| Data         | Domain                     |

Additional rules:

1. The Domain Layer must not import Application, Presentation, or Data packages.
2. The Presentation Layer must call Application services instead of accessing repositories directly.
3. The Application Layer must depend on Domain contracts, not concrete Data implementations.
4. The Data Layer must implement repository interfaces defined in the Domain Layer.
5. Dependencies should be injected rather than created inside business logic.
6. Communication between layers must respect their defined responsibilities.

## 7. Layer Interaction

```text
Presentation
     |
     v
Application
     |
     v
   Domain
     ^
     |
    Data
```

The Presentation Layer invokes Application services. Those services coordinate Domain Use Cases and repository interfaces.

The Data Layer provides implementations of the repository interfaces defined by the Domain Layer.

## 8. Design Principles

The implementation should follow these principles:

- Separation of Concerns.
- Single Responsibility Principle.
- Dependency Inversion Principle.
- Encapsulation.
- High Cohesion.
- Low Coupling.
- Avoidance of unnecessary abstractions.

## 9. Evolution

New packages and components may be introduced when required by actual application functionality.

The architecture should remain simple and should not introduce layers or abstractions without a clear responsibility.