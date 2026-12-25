# Roadmap

This roadmap reflects the current implementation and the outstanding work needed before a public desktop release. Priorities may change as release requirements are clarified.

## Project Status

**Configured Version:** `1.0.0` (candidate; no Git tag or published package found)

**Current Stage:** Release preparation; release-blocking verification remains.

**Last Updated:** 2026-12-25 (Gregorian)

## Current Release Scope: 1.0.0

The candidate scope is the desktop application currently present in the repository:

- Task and idea management, career opportunity tracking, and company records.
- Dashboard summaries, cross-entity search, notifications, Hijri calendar, and work-time tracking.
- Arabic and English language options, themes, local SQLite storage, and database backup/restore.
- Windows MSI and Linux DEB distributions, which are configured but not yet built or verified.

## Release Readiness

- [x] Confirm the candidate scope against the implemented screens and services.
- [x] Confirm Gradle's configured version is `1.0.0`; no version bump was inferred without a different target.
- [x] Update the README, changelog, roadmap, and draft release notes.
- [x] Review build metadata and existing Windows icon wiring.
- [ ] Run the test suite and build with the required JDK `25`.
- [ ] Reconcile pending SVG and nested font-archive changes; validate the Windows icon in a package and configure/verify a Linux package icon.
- [ ] Select and add the application license; verify distribution of the separately licensed Thmanyah fonts.
- [ ] Define supported OS versions and architectures; build, install, launch, upgrade, and uninstall each package.
- [ ] Publish artifacts, release notes, and a Git tag only after all release gates pass.

See [the 1.0.0 release notes](releases/v1.0.0/RELEASE_NOTES.md) for the draft scope and blockers.

## Future Development Candidates

These ideas appear in the project plan but are outside the current release scope and are not committed delivery dates:

- Cloud synchronization, authentication, and multi-device support.
- Advanced reports, external service integrations, and collaboration.
- Structured data import/export beyond the current database backup and restore.
- Additional languages and platform targets.

## Known Limitations and Open Decisions

- Data is stored locally; cloud synchronization and collaboration are not implemented.
- Minimum supported operating-system versions and package architectures have not been established.
- The application license is undecided. The Thmanyah font license is separate and must be checked against how font files are included in source and packaged builds.
- Release artifacts and installation tests are not present in the repository.