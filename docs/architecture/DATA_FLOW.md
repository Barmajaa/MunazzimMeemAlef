# Data Flow

## 1. Overview

This document describes how data and user interactions flow through the architectural layers of Munazzim Meem Alef.

The application follows a unidirectional presentation flow, with business operations handled by the Domain Layer and
data access delegated to the Data Layer.

## 2. Main Data Flow

The standard data flow is:

```text
------------------------
|      User            |
------------------------
           |
           v
------------------------
|      Compose UI      |
------------------------
           |
           v
------------------------
| Application Service  |
------------------------
           |
           v
------------------------
|       Use Case       |
------------------------
           |
           v
------------------------
|      Repository      |
|      Interface       |
------------------------
           |
           v
------------------------
| Repository           |
| Implementation       |
------------------------
           |
           v
------------------------
|      Data Source     |
------------------------
           |
           v
------------------------
|     Local Storage    |
------------------------
```

## 3. Read Operations

When retrieving data:

1. The UI invokes the matching Application service.
2. The service coordinates the appropriate Use Case.
3. The Use Case calls the repository interface.
4. The repository implementation retrieves data from the appropriate data source.
5. The data source returns the requested data.
6. The repository maps the data into domain models.
7. The Use Case returns the result through the service.
8. The Presentation Layer updates the UI state.
9. The UI displays the updated information.

## 4. Write Operations

When creating, updating, or deleting data:

1. The UI receives a user action.
2. The Presentation Layer calls the matching Application service.
3. The service invokes the appropriate Use Case.
4. The Use Case applies the required business rules.
5. The repository interface is invoked.
6. The repository implementation performs the requested operation through the data source.
7. The result or a typed failure is returned through the service.
8. The Presentation Layer updates the UI state.
9. The UI reflects the result.

## 5. UI State Management

The Presentation Layer should use observable UI state.

The ViewModel is responsible for exposing the current UI state and updating it in response to operations.

Typical UI states include:

- **Idle:** No active operation.
- **Loading:** An operation is in progress.
- **Success:** An operation completed successfully.
- **Error:** An operation failed.

Kotlin Flow and StateFlow may be used for reactive state management.

## 6. Data Transformation

Data transformation should occur at the appropriate boundaries:

- Data models are converted into domain models inside the Data Layer.
- Domain models are consumed by the Presentation Layer.
- Presentation-specific models may be introduced when the UI requires a different representation.

## 7. Error Propagation

Errors should be handled at the appropriate layer:

- Data Layer: Handles storage and data access failures.
- Domain Layer: Represents business-related failures.
- Application Layer: Preserves domain failures, logs unexpected failures, and wraps low-level exceptions.
- Presentation Layer: Converts operation results into appropriate UI states and messages.

Low-level exceptions should not be exposed directly to the UI.

## 8. Data Flow Principles

1. The UI must not directly access data sources.
2. Presentation components must not contain business rules or access repositories.
3. Use Cases must not depend on UI components.
4. Repository interfaces must be defined independently of their implementations.
5. Data transformation must occur at clear architectural boundaries.
6. UI state must be updated through the ViewModel.
7. Asynchronous operations should not block the UI thread.