# Architecture

Munazzim Meem Alef is a desktop application built with Kotlin, Compose Multiplatform, and SQLDelight. The repository has two Gradle modules:

- `desktopApp` contains the JVM desktop entry point, window integration, packaging configuration, and dependency composition.
- `shared` contains the application presentation, services, domain contracts/models/use cases, SQLDelight repositories, and shared UI code. The current supported implementation is JVM desktop; common code is organized for Kotlin Multiplatform, but this does not imply other shipped targets.

## Layers and data flow

The UI invokes application services. Services coordinate domain use cases and repository contracts; SQLDelight-backed repositories implement persistence. The domain layer defines models and repository interfaces, while the data layer owns SQLDelight queries and maps rows to domain models. SQLite/JDBC work is performed by the JVM implementation, and database access is kept out of UI and domain code.

```text
desktopApp entry point
        ↓
Compose UI / presentation
        ↓
Application services
        ↓
Domain use cases and repository contracts
        ↓
SQLDelight repositories → SQLite database
```

The application is offline-first and stores user data locally; cloud synchronization is not implemented. The JVM database driver uses the operating-system application data directory. Database schema changes use versioned SQLDelight migrations and schema snapshots; see [Database and Data Layer](docs/database/DATABASE.md) and [Database Schema](DATABASE_SCHEMA.md).

For detailed layer boundaries, data-flow behavior, module responsibilities, and architectural decisions, see [the architecture documentation](docs/architecture/ARCHITECTURE.md), [data flow](docs/architecture/DATA_FLOW.md), [modules](docs/architecture/MODULES.md), and [decision records](docs/architecture/DECISIONS.md).