# Munazzim Meem Alef (منظّم ميم ألف)

An offline-first desktop workspace for organizing tasks, ideas, career opportunities, and time.

> **Release status:** `1.0.0` is the version currently configured in Gradle. It is a release candidate target, not a published release. See the [draft release notes](releases/v1.0.0/RELEASE_NOTES.md).

## Overview

Munazzim Meem Alef is a Kotlin desktop application built with Compose Multiplatform. It keeps personal planning data in a local SQLite database and provides Arabic and English language options, right-to-left layout support, and light and dark themes. Cloud synchronization is not included.

## Features

- Organize tasks by status, priority, category, due date, and optional company; search, filter, and sort task lists, and choose a planning methodology: Kanban, Scrum, Timeboxing, GTD, MoSCoW, or the Eisenhower Matrix.
- Optionally create project tasks from a customizable, Arabic/English software lifecycle template; select only the phases relevant to the project.
- Capture and organize ideas by status and category.
- Track career opportunities, application stages, follow-up dates, and associated companies.
- Review task and career dates in a Hijri calendar and track work time with daily, weekly, and monthly views.
- Search tasks, ideas, career opportunities, and companies from one place.
- View dashboard summaries and manage in-app notifications.
- Configure language, theme, startup screen, and sidebar preferences.
- Keep data locally in SQLite and create or restore a database backup from Settings.

## Release Scope

The current `1.0.0` candidate covers the desktop workflows listed above. The Windows MSI and Linux x64 DEB have been rebuilt and inspected, but are unpublished. Minimum supported OS versions, Linux installation and interactive runtime checks, upgrade testing, a valid Debian maintainer contact, and Thmanyah font-license approval remain open. Do not distribute until the outstanding items in the [release notes](releases/v1.0.0/RELEASE_NOTES.md) are cleared.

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

The Windows 1.0.0 MSI and Linux x64 1.0.0 DEB were rebuilt from the current source and inspected with the Thmanyah font resources. The DEB launcher initialized an isolated database under Ubuntu 26.04/WSL2, but WSLg could not create a Linux GL context; package installation and interactive Linux behavior remain unverified.

## Data and Privacy

The application uses a local SQLite database; there is no cloud account or synchronization service. The database is stored in the user's operating-system application data directory. See [Database and Data Layer](docs/database/DATABASE.md) for the platform paths, schema, and migration policy. Backup and restore are available from the application settings.

## Documentation

- [Contributing](CONTRIBUTING.md) · [Code of Conduct](CODE_OF_CONDUCT.md) · [Security](SECURITY.md) · [Support](SUPPORT.md)
- [License details](LICENSE.md) · [Funding](FUNDING.md) · [FAQ](FAQ.md)
- [Architecture overview](ARCHITECTURE.md) · [Deprecation policy](DEPRECATION.md) · [Project TODO](TODO.md)
- [Pull request template](PULL_REQUEST_TEMPLATE.md) · [Issue templates](.github/ISSUE_TEMPLATE/)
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

The application is licensed under the [MIT License](LICENSE); see [license details](LICENSE.md). The UI uses only the Thmanyah Sans, Serif Display, and Serif Text families in Light, Regular, Medium, Bold, and Black weights. Ticket `539417` permits app use subject to the [published online font license](https://font.thmanyah.com/licenses); the applicable license version and repository-administrator review remain unresolved. Internal approval is required before distribution and must not imply Thmanyah's endorsement or affiliation. The [font license record](resources/fonts/Thmanyah-Font-Family/NOTICE.md) records the official URL and review date.