# Project TODO

This file tracks completed feature work, the requested GitHub documentation setup, and known release work. A checked item means that specific work is complete; it does not mean every project or release task is complete.

## GitHub documentation requested

- [x] `README.md` — project overview, build/run guidance, and documentation index.
- [x] `CONTRIBUTING.md` — development and pull request guidance.
- [x] `CODE_OF_CONDUCT.md` — participation expectations and reporting route.
- [x] `LICENSE.md` — summary of application and third-party asset licensing.
- [x] `CHANGELOG.md` — project change history, including this documentation addition.
- [x] `SECURITY.md` — private vulnerability reporting and data handling.
- [x] `SUPPORT.md` — support and issue routing.
- [x] `FUNDING.md` — current funding status.
- [x] `.github/ISSUE_TEMPLATE/bug_report.md` — bug report form.
- [x] `.github/ISSUE_TEMPLATE/feature_request.md` — feature proposal form.
- [x] `.github/ISSUE_TEMPLATE/custom.md` — general question and feedback form.
- [x] `PULL_REQUEST_TEMPLATE.md` — pull request checklist.
- [x] `TODO.md` — completion checklist and open work.
- [x] `ARCHITECTURE.md` — current architecture overview.
- [x] `DEPRECATION.md` — deprecation status and process.
- [x] `FAQ.md` — answers to common project questions.

## Completed application work

- [x] Add an optional, selectable project lifecycle task template with bilingual phases, categorized project tasks, and atomic batch creation.
- [x] Correct suspend project validation during batch task creation.
- [x] Keep lifecycle-task completion UI coverage aligned with the app and board scroll containers.
- [x] Polish shared UI motion, card presentation, and button loading feedback; add theme-aware, custom draggable scrollbars with 24 dp hit targets and direction-aware horizontal movement in RTL layouts while retaining Thmanyah typography and theme tokens.

## Completed performance work

- [x] Add SQLite indexes for common list ordering and case-insensitive company/project name ordering, including a versioned migration.
- [x] Avoid reloading every company when matching a company name while saving a job.
- [x] Cache derived time-entry summaries and task-board column groups between unrelated recompositions.
- [x] Move global-search result mapping and sorting off the UI dispatcher, render search cards in batches, and skip redundant company reads for unfiltered job searches.

## Performance follow-up

- [x] Profile global search with representative large datasets and define measurable loading and first-page rendering budgets; see [global-search profile](docs/performance/GLOBAL_SEARCH.md).

## Repository setup

- [x] Add Windows GitHub Actions validation for Gradle checks and portable application-image generation.
- [x] Align the security policy with the published `1.0.0` Windows 11 (x64) release scope.

## Release status

The project owner confirms email approval for the packaged Thmanyah font use. The previous MSI candidate's installation, launch, upgrade, and uninstall checks are historical and do not validate the current portable distribution. Gradle `check` passed, the portable Windows application image was generated and inspected for its EXE launcher and bundled runtime, and the public GitHub issue tracker had no issues. The unsigned portable launcher passed a startup smoke test, Git tag `v1.0.0` was pushed, and the complete-image archive and release notes are published on GitHub. The public download link was verified; a bilingual release announcement is now included in the README and release documentation. No external social-media post is claimed. See the [roadmap](ROADMAP.md) and [release notes](releases/v1.0.0/RELEASE_NOTES.md).

## Current Windows release work

- [x] Complete automated release checks — `check` and portable application-image generation passed; its EXE launcher and bundled runtime are present, no public GitHub issues were found, and the launcher is unsigned.
- [x] Smoke-test startup from the portable Windows application image; the app window appeared and closed normally.
- [x] Create and push Git release tag `v1.0.0`.
- [x] Create and publish the GitHub release.
- [x] Prepare and validate an archive containing the complete portable Windows application image.
- [x] Upload the archive and publish the release notes.
- [x] Verify the public download link — HTTP `200`; the complete archive is available.
- [x] Add the release announcement to the README and prepare bilingual announcement copy in `releases/v1.0.0/ANNOUNCEMENT.md`.

## Future Windows 10 work

Windows 10 x64 is not part of `1.0.0`; decide on support separately and verify compatibility before making a support commitment.

- [ ] Assess Windows 10 x64 compatibility and decide whether to support it.
- [ ] Test the portable application image, launch, and upgrade behavior on Windows 10 x64.
- [ ] Verify Windows 10-specific portable application-image and runtime behavior.

## Deferred Linux work — future tasks

All Linux support, packaging, release, and platform-validation work are deferred and are not part of `1.0.0`. Do not treat the earlier DEB build or inspection as a release commitment.

## Future candidates

Not committed delivery dates: cloud synchronization and multi-device support, advanced reports and integrations, structured import/export beyond database backup, and additional languages or platform targets. See [ROADMAP.md](ROADMAP.md).