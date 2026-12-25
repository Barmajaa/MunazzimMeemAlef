# Munazzim Meem Alef 1.0.0 — Release Notes (Draft)

**Status:** Draft; not approved or published.  
**Release date:** TBD.  
**Version source:** `appVersion=1.0.0` in `gradle.properties`; the `1.0.5` DEB is a validation build only. MSI and DEB artifacts are unpublished, and no Git release tag was found.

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

A Linux x64 validation DEB built with `appVersion=1.0.5` was inspected after adding the font-resource exclusion; it is not the `1.0.0` release artifact. The existing MSI has not been rebuilt after that change. Neither format has been installed or smoke-tested on a supported target.

## Release Blockers

- Gradle `check` and `:shared:jvmTest` pass with JDK `25` when forced to rerun. The fresh Linux x64 validation DEB passed packaging and font-resource verification; the Windows 1.0.0 MSI was rebuilt and extracted for inspection. The DEB's `1.0.5` version is for validation only.
- The UI now uses platform sans-serif and serif families; the JVM artifact excludes font-resource paths and common font extensions. The fresh DEB has no font payload, but the previously inspected MSI still exposes the old OTF files. The applicable license version and repository-administrator review remain unresolved. Ticket `539417` permits app use subject to the [official online font license](https://font.thmanyah.com/licenses); no separate license file is required. Internal review does not waive the published terms. Do not distribute old packages or imply Thmanyah's endorsement or affiliation.
- The application MIT license is included and the DEB contains its copyright notice. Third-party dependency license compatibility and distribution obligations have not been fully reviewed and remain a release blocker; the automated report task could not be generated because the report plugin failed.
- The extracted MSI launcher contains a 32×32 icon, and the validation DEB contains the generated 256×256 PNG. Minimum supported OS versions and architectures are undefined; installation, launch, upgrade, and uninstall checks remain outstanding. The DEB metadata also needs a valid maintainer contact (`Maintainer: Barmajaa <Unknown>` was generated).
- Commit `4937ce9` containing Thmanyah font binaries is present in `origin/main`. Review current and historical font binaries with repository administrators before further repository or release distribution; do not rewrite history without that review.

Do not publish these notes or tag `v1.0.0` until the blockers above are resolved and the release requirements are verified.