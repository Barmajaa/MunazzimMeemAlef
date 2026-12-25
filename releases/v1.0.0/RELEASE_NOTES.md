# Munazzim Meem Alef 1.0.0 — Release Notes (Draft)

**Status:** Draft; not approved or published.  
**Release date:** TBD.  
**Version source:** `appVersion=1.0.0` in `gradle.properties`; no Git release tag or distribution artifact was found.

## Overview

Munazzim Meem Alef is an offline-first desktop workspace for personal tasks, ideas, career opportunities, and time tracking. The application stores its data locally in SQLite.

## Candidate Highlights

- Create and organize tasks by status, priority, category, due date, and company; filter, sort, and search task lists.
- Capture ideas and track their workflow status and category.
- Record career opportunities, application status, company, location, and follow-up dates.
- Review dashboard summaries, search tasks/ideas/opportunities/companies, and manage notifications.
- Use a Hijri calendar for task and career dates and daily, weekly, or monthly views for time tracking.
- Choose Arabic or English language settings, light or dark themes, and a default screen; back up or restore the local database.

## Planned Distribution

- Windows installer: MSI.
- Linux package: DEB.

These package formats are configured in Gradle but have not been built, installed, or smoke-tested for this draft.

## Release Blockers

- The test/build command could not run in the current environment because Java is unavailable and `JAVA_HOME` is invalid. The project requires JDK `25`.
- Some staged SVG drawable and nested `Thmanyah-Font-Family` entries under `shared/src/commonMain/composeResources` are deleted from the current checkout; reconcile those changes before building. The ten flat OTF resources referenced by `AppTheme` are present. None of these resource changes were altered during this preparation.
- Review the staged font archive and macOS metadata files (`__MACOSX`, `._*`, and `.DS_Store`) before including them in a release. The Thmanyah font license is separate and restricts redistribution and independent extraction.
- Choose and document the application's own license; no application `LICENSE` file is present.
- The Windows ICO has a valid 256×256 embedded PNG structure, but visual/package validation remains; no Linux package icon is configured. Define supported OS versions and architectures, and complete clean-install, launch, upgrade, and uninstall checks.

Do not publish these notes or tag `v1.0.0` until the blockers above are resolved and the release requirements are verified.