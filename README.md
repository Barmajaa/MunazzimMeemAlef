# Munazzim Meem Alef (منظّم ميم ألف)

An offline-first desktop workspace for organizing tasks, ideas, career opportunities, and time.

![Munazzim Meem Alef application preview](assets/images/MunazzimMeemAlefPreview.png)

> **Windows release — `1.0.0`:** Available for Windows 11 (x64) as a portable application image. Download the complete image archive from the [GitHub release](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0); the public download link was verified. Read the [bilingual release announcement](releases/v1.0.0/ANNOUNCEMENT.md) and [release notes](releases/v1.0.0/RELEASE_NOTES.md).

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

The `1.0.0` release targets Windows 11 (x64) and is distributed as a portable application-image directory with an EXE launcher and bundled runtime, not an installer or a standalone single-file EXE. Download and run the complete directory; Windows 10 and all Linux support, packaging, and validation work are deferred to future tasks. Earlier MSI and Linux DEB work is historical and not part of this release. The project owner confirms that email approval for the packaged Thmanyah font use was received. Gradle checks, portable image generation, and a startup smoke test passed. The GitHub release and complete-image archive are published, and the download link was verified. The generated launcher is unsigned. See the [release notes](releases/v1.0.0/RELEASE_NOTES.md).

## Technology

- Kotlin `2.4.21` and Kotlin Multiplatform
- Compose Multiplatform `1.12.2` with Material 3
- SQLDelight `2.4.1` and SQLite
- Gradle Wrapper `9.9.4`
- JDK `25` toolchain for development and builds

## Build and Run

Use JDK `25` and the Gradle wrapper from the repository root.

### Windows (PowerShell)

```powershell
.\gradlew.bat :desktopApp:run
```

Build the portable Windows application image with:

```powershell
.\gradlew.bat :desktopApp:createDistributable
```

The image is written to `desktopApp/build/compose/binaries/main/app/MunazzimMeemAlef`. Keep the whole directory together
and run `MunazzimMeemAlef.exe` inside it; the `app` and `runtime` folders are required.

### Linux (deferred)

Linux build, package, and runtime guidance is deferred to future tasks. A Linux DEB was built and inspected during earlier candidate work, but Linux is not a supported or planned distribution target for `1.0.0`.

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

The application is licensed under the [MIT License](LICENSE); see [license details](LICENSE.md). The UI uses only the Thmanyah Sans, Serif Display, and Serif Text families in Light, Regular, Medium, Bold, and Black weights. The project owner confirms email approval for this packaged use; the [published online font license](https://font.thmanyah.com/licenses) remains applicable. Do not imply Thmanyah's endorsement or affiliation.