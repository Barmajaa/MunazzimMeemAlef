# Architectural Layers

## 1. Overview

This document defines the responsibilities, internal structure, and dependency rules of the architectural layers used in
Munazzim Meem Alef.

The application follows a three-layer architecture:

1. Presentation Layer
2. Domain Layer
3. Data Layer

All three layers are initially organized inside the `shared` module.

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
- **ViewModel:** Processes UI actions, invokes Use Cases, and exposes UI state.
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

## 3. Domain Layer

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

## 4. Data Layer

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

## 5. Dependency Rules

The following dependency rules must be respected:

| Layer        | May Depend On              |
|--------------|----------------------------|
| Presentation | Domain                     |
| Domain       | No other application layer |
| Data         | Domain                     |

Additional rules:

1. The Domain Layer must not import Presentation or Data packages.
2. The Presentation Layer must not access data sources directly.
3. The Data Layer must implement repository interfaces defined in the Domain Layer.
4. Dependencies should be injected rather than created inside business logic.
5. Communication between layers must respect their defined responsibilities.

## 6. Layer Interaction

```text
Presentation
     |
     v
   Domain
     ^
     |
    Data
```

The Presentation Layer invokes Domain operations through Use Cases.

The Data Layer provides implementations of the repository interfaces defined by the Domain Layer.

## 7. Design Principles

The implementation should follow these principles:

- Separation of Concerns.
- Single Responsibility Principle.
- Dependency Inversion Principle.
- Encapsulation.
- High Cohesion.
- Low Coupling.
- Avoidance of unnecessary abstractions.

## 8. Evolution

New packages and components may be introduced when required by actual application functionality.

The architecture should remain simple and should not introduce layers or abstractions without a clear responsibility.