# Project Modules

## 1. Overview

This document defines the Gradle modules used in Munazzim Meem Alef and describes their responsibilities, dependencies,
and internal organization.

The project uses Kotlin Multiplatform to share application functionality while supporting desktop platforms.

## 2. Module Structure

The project consists of the following modules:

```text
MunazzimMeemAlef/
├── desktopApp/
└── shared/
```

## 3. Module Responsibilities

### 3.1 desktopApp

**Purpose:** Provides the desktop application entry point and platform-specific integration.

**Responsibilities:**

- Application entry point.
- Desktop application configuration.
- Window management.
- Desktop-specific functionality.
- Application initialization.
- Dependency initialization and composition.
- Integration with shared application functionality.

### 3.2 shared

**Purpose:** Contains shared application functionality and business logic.

**Responsibilities:**

- Presentation Layer.
- Application Layer and application services.
- Domain Layer.
- Data Layer.
- Shared UI components.
- Business rules and use cases.
- Data access and persistence abstractions.
- Shared application state management.
- Cross-platform functionality.

## 4. Module Dependencies

The module dependency direction is:

```text
desktopApp
    |
    v
  shared
```

Rules:

1. `desktopApp` may depend on `shared`.
2. `shared` must not depend on `desktopApp`.
3. Shared functionality should remain independent of desktop-specific implementations whenever possible.
4. Platform-specific functionality must be isolated from common application logic.
5. Module dependencies must remain explicit.

## 5. Internal Organization

The `shared` module organizes its functionality into architectural layers:

```text
shared/
└── src/
    └── commonMain/
        └── kotlin/
            └── com/barmajaa/munazzimmeemalef/
                ├── application/
                ├── data/
                ├── domain/
                ├── platform/
                └── presentation/
```

Shared presentation and domain code lives in `commonMain`. Platform contracts are placed in the `platform` package, with JVM implementations in `shared/src/jvmMain/kotlin/com/barmajaa/munazzimmeemalef/platform/`.

## 6. Module Expansion

Additional Gradle modules may be introduced when justified by:

- Independent build requirements.
- Reusable functionality.
- Clear separation of platform-specific functionality.
- Significant changes in project size or complexity.

Architectural layers should not automatically become separate Gradle modules.