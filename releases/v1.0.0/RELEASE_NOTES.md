# Munazzim Meem Alef 1.0.0 — Release Notes (Draft)

**Status:** Draft; not approved or published.  
**Release date:** TBD.  
**Version source:** `appVersion=1.0.0` in `gradle.properties`. The current Windows MSI and Linux x64 DEB were rebuilt and inspected, but remain unpublished; no Git release tag was found.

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

The Windows MSI and Linux x64 DEB were rebuilt with `appVersion=1.0.0` and inspected for the Thmanyah resources. The DEB launcher initialized an isolated database under Ubuntu 26.04/WSL2, but WSLg could not create a Linux GL context. Linux package installation and interactive behavior remain unverified.

## Release Blockers

- Forced `:shared:jvmTest` runs pass with JDK `25` on Windows and Ubuntu 26.04 x86_64 under WSL2. The current 1.0.0 MSI and DEB build successfully and their packaged font resources were inspected.
- The UI uses only the Thmanyah Sans, Serif Display, and Serif Text families in Light, Regular, Medium, Bold, and Black weights. The applicable license version and repository-administrator review remain unresolved. Ticket `539417` permits app use subject to the [official online font license](https://font.thmanyah.com/licenses); no separate license file is required. Internal review does not waive the published terms. Do not distribute until compliance review is complete or imply Thmanyah's endorsement or affiliation.
- The application MIT license is included.
- The extracted MSI launcher contains a 32×32 icon, and the release DEB contains the generated 256×256 PNG. Minimum supported OS versions and architectures are undefined; Linux installation, interactive launch, upgrade, and uninstall checks remain outstanding. The DEB metadata needs a valid maintainer contact (`Maintainer: Barmajaa <Unknown>`).
- Commit `4937ce9` containing Thmanyah font binaries is present in `origin/main`. Review current and historical font binaries with repository administrators before further repository or release distribution; do not rewrite history without that review.

Do not publish these notes or tag `v1.0.0` until the blockers above are resolved and the release requirements are verified.