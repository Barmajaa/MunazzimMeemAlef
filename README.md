# Munazzim Meem Alef (منظّم ميم ألف)

An offline-first desktop workspace for organizing tasks, ideas, career opportunities, and time.

> **Release status:** `1.0.0` is the version currently configured in Gradle. It is a release candidate target, not a published release. See the [draft release notes](releases/v1.0.0/RELEASE_NOTES.md).

## Overview

Munazzim Meem Alef is a Kotlin desktop application built with Compose Multiplatform. It keeps personal planning data in a local SQLite database and provides Arabic and English language options, right-to-left layout support, and light and dark themes. Cloud synchronization is not included.

## Features

- Organize tasks by status, priority, category, due date, and optional company; search, filter, and sort task lists.
- Capture and organize ideas by status and category.
- Track career opportunities, application stages, follow-up dates, and associated companies.
- Review task and career dates in a Hijri calendar and track work time with daily, weekly, and monthly views.
- Search tasks, ideas, career opportunities, and companies from one place.
- View dashboard summaries and manage in-app notifications.
- Configure language, theme, startup screen, and sidebar preferences.
- Keep data locally in SQLite and create or restore a database backup from Settings.

## Release Scope

The current `1.0.0` candidate covers the desktop workflows listed above. Windows MSI and Linux DEB packaging are configured. Gradle `check` passed with `:shared:jvmTest` executed, and a fresh Linux x64 validation DEB (`appVersion=1.0.5`) was inspected after adding the font-resource exclusion. That validation package is not the `1.0.0` release artifact; the previously inspected MSI still contains the old font resources and has not been rebuilt. Minimum supported OS versions, supported architectures, and install/launch/upgrade/uninstall checks remain to be established. Do not distribute until the outstanding items in the [release notes](releases/v1.0.0/RELEASE_NOTES.md) are cleared.

## Technology

- Kotlin `2.4.21` and Kotlin Multiplatform
- Compose Multiplatform `1.12.2` with Material 3
- SQLDelight `2.4.1` and SQLite
- Gradle Wrapper `9.5.1`
- JDK `25` toolchain for development and builds

## Build and Run

Use JDK `25` and the Gradle wrapper from the repository root.

### Windows (PowerShell)

```powershell
.\gradlew.bat :desktopApp:run
```

Build the Windows MSI package with:

```powershell
.\gradlew.bat :desktopApp:packageMsi
```

### Linux

```shell
./gradlew :desktopApp:run
```

Build the Debian package with:

```shell
./gradlew :desktopApp:packageDeb
```

The Linux DEB task was verified in the Ubuntu/WSL build environment. The MSI must be rebuilt and inspected on Windows after the font-resource exclusion; the DEB built with `appVersion=1.0.5` was a validation artifact only. Package installation and runtime behavior have not been tested on supported target systems.

## Data and Privacy

The application uses a local SQLite database; there is no cloud account or synchronization service. The database is stored in the user's operating-system application data directory. See [Database and Data Layer](docs/database/DATABASE.md) for the platform paths, schema, and migration policy. Backup and restore are available from the application settings.

## Documentation

- [Project structure](PROJECT_STRUCTURE.md)
- [Project plan](docs/PROJECT_PLAN.md)
- [Roadmap](ROADMAP.md)
- [Changelog](CHANGELOG.md)
- [Architecture](docs/architecture/ARCHITECTURE.md)
- [Data flow](docs/architecture/DATA_FLOW.md)
- [Architecture decisions](docs/architecture/DECISIONS.md)
- [Database](docs/database/DATABASE.md) and [database schema](DATABASE_SCHEMA.md)
- [Design system](docs/design/DESIGN_SYSTEM.md)
- [Git workflow](docs/GIT_WORKFLOW.md), [project management](docs/PROJECT_MANAGEMENT.md), and [conventions](docs/CONVENTIONS.md)

## License

The application is licensed under the [MIT License](LICENSE). The UI now uses platform-provided sans-serif and serif families. Thmanyah font source files remain in the repository, but the JVM JAR excludes font resources and a verification task fails if font files are present. A fresh Linux validation DEB passed that check; the previously inspected MSI has not been rebuilt and still exposes the old font resources. Ticket `539417` permits app use subject to the [published online font license](https://font.thmanyah.com/licenses); the applicable license version and repository-administrator review remain unresolved. Do not distribute old packages or imply Thmanyah's endorsement or affiliation. The [font license record](resources/fonts/Thmanyah-Font-Family/NOTICE.md) records the official URL and review date.