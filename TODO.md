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

## Open release work

These items remain open and are tracked in the [roadmap](ROADMAP.md) and [1.0.0 draft release notes](releases/v1.0.0/RELEASE_NOTES.md):

- [ ] Complete repository-administrator review of the applicable Thmanyah font license and current/historical font copies; record compliance approval before distribution.
- [ ] Define supported operating-system versions and architectures; verify install, launch, upgrade, and uninstall on each supported target.
- [ ] Set a valid Debian package maintainer contact and complete Linux interactive runtime verification.
- [ ] Publish release artifacts and notes, and create a Git tag only after all release gates pass.

## Future candidates

Not committed delivery dates: cloud synchronization and multi-device support, advanced reports and integrations, structured import/export beyond database backup, and additional languages or platform targets. See [ROADMAP.md](ROADMAP.md).