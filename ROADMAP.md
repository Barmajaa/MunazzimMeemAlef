# Roadmap

This roadmap reflects the current implementation, the published Windows desktop release, and future work. Priorities may change as requirements are clarified.

## Project Status

**Configured Version:** `1.0.0` (published as GitHub release [`v1.0.0`](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0))

**Current Stage:** Windows 11 x64 portable release published; archive and public download link verified. A bilingual release announcement is included in the README and release documentation; no external social-media post is claimed.

**Last Updated:** 1448-07-21

## Current Release Scope: 1.0.0

The published release includes the desktop application currently present in the repository:

- Task and idea management, career opportunity tracking, and company records.
- Dashboard summaries, cross-entity search, notifications, Hijri calendar, and work-time tracking.
- Arabic and English language options, themes, local SQLite storage, and database backup/restore.
- Windows 11 (x64), distributed as a portable application-image directory with an EXE launcher and bundled runtime. Windows 10 and all Linux support, packaging, and validation work are deferred to future tasks; the earlier MSI and DEB builds and inspections are historical only and excluded from `1.0.0`.

## Release Readiness

- [x] Confirm the candidate scope against the implemented screens and services.
- [x] Confirm Gradle's configured version is `1.0.0`; no version bump was inferred without a different target.
- [x] Update the README, changelog, roadmap, and release notes.
- [x] Review build metadata and existing Windows icon wiring.
- [x] Run Gradle `check` with JDK `25`, forcing `:shared:jvmTest` to execute on Windows and Ubuntu 26.04 x86_64 under WSL2.
- [x] Rebuild and inspect the previous release-version 1.0.0 Windows MSI and Linux x64 DEB; those artifacts are historical and not the current Windows distribution.
- [x] Validate the packaged Windows launcher icon (32×32) and generated Linux PNG (256×256).
- [x] Normalize visible and entered numbers according to the active language: Western digits in English and Eastern Arabic digits in Arabic.
- [x] Select and add the application MIT license and record the Thmanyah font license source.
- [x] Record font-use approval — the project owner confirms email approval for the packaged Thmanyah font use; the published license terms continue to apply.
- [x] Define the `1.0.0` support target as a portable Windows 11 (x64) application image; defer Windows 10 and all Linux work.
- [x] Record Windows 11 MSI installation, launch, upgrade, and uninstall checks as historical; these installer checks do not validate the current portable image.
- [x] Verify portable image generation and structure — Gradle `check` passed, the EXE launcher and runtime are present, and no public GitHub issues were found; the launcher is unsigned.
- [x] Smoke-test startup from the portable Windows application image.
- [x] Create and push Git tag `v1.0.0`.
- [x] Create the GitHub release.
- [x] Prepare and validate an archive of the complete portable Windows application image.
- [x] Upload the archive and publish the release notes.
- [x] Verify the public download link — HTTP `200`; the full archive is available.
- [x] Add the Windows release announcement to the README and prepare bilingual announcement copy in `releases/v1.0.0/ANNOUNCEMENT.md`.

See [the 1.0.0 release notes](releases/v1.0.0/RELEASE_NOTES.md) and the [published GitHub release](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0) for release details and the downloadable archive.

## Future Development Candidates

These ideas appear in the project plan but are outside the current release scope and are not committed delivery dates:

- Cloud synchronization, authentication, and multi-device support.
- Advanced reports, external service integrations, and collaboration.
- Structured data import/export beyond the current database backup and restore.
- Assess Windows 10 x64 support in a future task, including compatibility and portable-image launch and runtime checks; no Windows 10 support commitment is part of `1.0.0`.
- Additional languages and platform targets.

## Known Limitations and Open Decisions

- Data is stored locally; cloud synchronization and collaboration are not implemented.
- The `1.0.0` support target is Windows 11 (x64). Windows 10 and all Linux support, packaging, and validation work are deferred to future tasks.
- The application uses MIT and the Thmanyah Sans, Serif Display, and Serif Text families in all five weights throughout the UI.
- The 1.0.0 portable Windows application image is published as a complete archive, and its EXE launcher is unsigned. Build, structure, and startup smoke checks passed; the `v1.0.0` GitHub release, archive upload, and release notes are public, and the download link was verified. A bilingual announcement is included in the README and release documentation; external social-media publication is not claimed. Windows 10 and all Linux work are deferred.

## Current Windows Release Work

- [x] Complete automated checks and inspect the portable image — no public GitHub issues were found, and the EXE launcher is unsigned.
- [x] Smoke-test startup from the portable Windows application image.
- [x] Create and push Git release tag `v1.0.0`.
- [x] Create and publish the GitHub release.
- [x] Prepare and validate an archive of the complete portable Windows application image.
- [x] Upload the archive and publish release notes.
- [x] Verify the public download link.
- [x] Add the Windows release announcement to the README and prepare bilingual announcement copy in `releases/v1.0.0/ANNOUNCEMENT.md`.