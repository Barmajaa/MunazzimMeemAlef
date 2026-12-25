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
- Windows MSI and Linux DEB distributions, which have been built and had their contents inspected; installation and runtime checks remain outstanding.

## Release Readiness

- [x] Confirm the candidate scope against the implemented screens and services.
- [x] Confirm Gradle's configured version is `1.0.0`; no version bump was inferred without a different target.
- [x] Update the README, changelog, roadmap, and draft release notes.
- [x] Review build metadata and existing Windows icon wiring.
- [x] Run Gradle `check` (including `:shared:jvmTest`) with JDK `25`; build and inspect the MSI and DEB artifacts.
- [x] Validate the packaged Windows launcher icon (32×32) and generated Linux PNG (256×256).
- [x] Select and add the application MIT license; configure Thmanyah Sans and Serif Display as Compose OTF font resources.
- [ ] Review third-party dependency licenses and distribution obligations.
- [ ] Complete and record an internal license-compliance sign-off against the [official online license](https://font.thmanyah.com/licenses): identify the applicable version and review current and historical repository font copies (including commit `4937ce9`) with repository administrators. Package inspection found all ten OTF files independently accessible in both packages, so the technical requirement is not met. Ticket `539417` permits app use subject to the published terms; no separate license file is required, and internal sign-off does not waive those terms.
- [ ] Define supported OS versions and architectures; install, launch, upgrade, and uninstall each package.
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
- The application uses MIT; both inspected packages include its license. Thmanyah Sans and Serif Display remain directly extractable from both packages, so their distribution is blocked pending a compliant packaging change or other validated resolution and internal review.
- MSI and DEB build artifacts exist in the build output but are unpublished; installation, launch, upgrade, and uninstall tests are incomplete. The current Ubuntu environment lacks JDK `25` and Docker is unavailable, preventing a fresh DEB rebuild.