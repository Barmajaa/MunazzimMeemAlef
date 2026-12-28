# Roadmap

This roadmap reflects the current implementation and the outstanding work needed before a public desktop release. Priorities may change as release requirements are clarified.

## Project Status

**Configured Version:** `1.0.0` (candidate; no Git tag or published package found)

**Current Stage:** Windows 11 x64 release preparation and publishing; final readiness review and publication remain outstanding.

**Last Updated:** 1448-07-16

## Current Release Scope: 1.0.0

The candidate scope is the desktop application currently present in the repository:

- Task and idea management, career opportunity tracking, and company records.
- Dashboard summaries, cross-entity search, notifications, Hijri calendar, and work-time tracking.
- Arabic and English language options, themes, local SQLite storage, and database backup/restore.
- Windows 11 (x64), distributed as an MSI. Windows 10 and all Linux support, packaging, and validation work are deferred to future tasks; the earlier DEB build and inspection are historical only and excluded from `1.0.0`.

## Release Readiness

- [x] Confirm the candidate scope against the implemented screens and services.
- [x] Confirm Gradle's configured version is `1.0.0`; no version bump was inferred without a different target.
- [x] Update the README, changelog, roadmap, and draft release notes.
- [x] Review build metadata and existing Windows icon wiring.
- [x] Run Gradle `check` with JDK `25`, forcing `:shared:jvmTest` to execute on Windows and Ubuntu 26.04 x86_64 under WSL2.
- [x] Rebuild and inspect the release-version 1.0.0 Windows MSI and Linux x64 DEB with the Thmanyah font resources.
- [x] Validate the packaged Windows launcher icon (32×32) and generated Linux PNG (256×256).
- [x] Normalize visible and entered numbers according to the active language: Western digits in English and Eastern Arabic digits in Arabic.
- [x] Select and add the application MIT license and record the Thmanyah font license source.
- [x] Record font-use approval — the project owner confirms email approval for the packaged Thmanyah font use; the published license terms continue to apply.
- [x] Define the `1.0.0` support target as Windows 11 (x64), distributed as an MSI; defer Windows 10 and all Linux work.
- [x] Verify installation, launch, upgrade, and uninstall on Windows 11 (x64); defer Windows 10 testing to a future task.
- [ ] Complete final release-readiness review and publish the Windows MSI, release notes, and Git tag.

See [the 1.0.0 release notes](releases/v1.0.0/RELEASE_NOTES.md) for the draft scope and pending release work.

## Future Development Candidates

These ideas appear in the project plan but are outside the current release scope and are not committed delivery dates:

- Cloud synchronization, authentication, and multi-device support.
- Advanced reports, external service integrations, and collaboration.
- Structured data import/export beyond the current database backup and restore.
- Assess Windows 10 x64 support in a future task, including compatibility and MSI installation, launch, upgrade, and uninstall checks; no Windows 10 support commitment is part of `1.0.0`.
- Additional languages and platform targets.

## Known Limitations and Open Decisions

- Data is stored locally; cloud synchronization and collaboration are not implemented.
- The `1.0.0` support target is Windows 11 (x64). Windows 10 and all Linux support, packaging, and validation work are deferred to future tasks.
- The application uses MIT and the Thmanyah Sans, Serif Display, and Serif Text families in all five weights throughout the UI.
- The rebuilt 1.0.0 MSI is unpublished; only the Windows MSI is planned for distribution. Final release-readiness review, GitHub release preparation, MSI upload, release-note publication, download-link verification, and announcement remain outstanding current release work. Windows 10 and all Linux work are deferred.

## Current Windows Release Work

- Complete the final check for release-blocking bugs and release-readiness review.
- Create the Git release tag and prepare the GitHub release.
- Upload the Windows MSI, publish release notes, and verify download links.
- Announce the Windows release.