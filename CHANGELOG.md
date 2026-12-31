# Changelog

Notable project changes are recorded here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and version numbers follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Changed

- Replace the default OS window chrome with a custom app-matched undecorated window frame featuring a themed title bar, app icon, active route indicator, Thmanyah typography, RTL/LTR mirrored caption buttons, rounded floating corners, active/inactive styling, drag/double-click/drag-to-unmaximize support, 8-way resizing, minimum size constraints, centered startup, and taskbar-aware maximized bounds.
- Display Eastern Arabic digits in Arabic and Western digits in English, normalizing entered digits and existing saved text according to the active language.
- Use only the Thmanyah Sans, Serif Display, and Serif Text families and their Light, Regular, Medium, Bold, and Black variants throughout the UI.
- Add subtle animated transitions for screen navigation, selection, card sizing, and button loading; provide custom theme-aware scrollbars with larger drag targets and direction-aware horizontal movement for RTL content.
- Generate the Linux DEB package icon from the existing Windows ICO during packaging.
- Require a valid Debian maintainer email before generating a DEB package.
- Scope the `1.0.0` distribution to a portable Windows application image with an EXE launcher for Windows 11 (x64); defer Windows 10 and Linux work.

### Added

- Add a Windows GitHub Actions workflow that runs Gradle checks and validates portable application-image generation on pushes and pull requests.
- Add an optional bilingual project lifecycle template that creates categorized tasks for selected project phases.
- Add GitHub contribution, conduct, security, support, funding, license, architecture, deprecation, and FAQ documentation, plus issue and pull request templates.
- Add a persistent task-planning methodology preference with Kanban, Scrum, Timeboxing, GTD, MoSCoW, and Eisenhower Matrix options.
- Add the application's MIT license.

## [1.0.0] - 1448-07-21

First published desktop release: Windows 11 (x64), distributed as a portable application image with an EXE launcher and bundled runtime. Windows 10 and Linux are not supported by this release.

### Added

- Local desktop workflows for tasks, ideas, career opportunities, and associated companies.
- Dashboard summaries, global search, notifications, task and career calendars, and work-time tracking.
- Arabic and English language options, light and dark themes, and configurable application preferences.
- Offline SQLite persistence with database backup and restore.
- Portable Windows application-image distribution with the complete runtime bundled.

## Versioning

Version numbers use the format `MAJOR.MINOR.PATCH`:

- **MAJOR:** Incompatible changes that break backward compatibility.
- **MINOR:** New backward-compatible functionality.
- **PATCH:** Backward-compatible bug fixes.