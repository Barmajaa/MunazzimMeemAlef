# Munazzim Meem Alef 1.0.0 — Release Notes (Draft)

**Status:** Draft; not approved or published.  
**Release date:** TBD.  
**Version source:** `appVersion=1.0.0` in `gradle.properties`; MSI and DEB build artifacts exist but are unpublished, and no Git release tag was found.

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

MSI and DEB artifacts have been built and their contents inspected for this draft; neither has been installed or smoke-tested.

## Release Blockers

- Gradle `check` and `:shared:jvmTest` pass with JDK `25`; the MSI and DEB artifacts were built and inspected. A fresh DEB rebuild is currently blocked because the Ubuntu environment has no JDK and Docker is unavailable.
- Thmanyah Sans and Serif Display are bundled as Compose resources. Both inspected packages expose all 10 OTF files directly in the `shared-jvm` JAR, so independent extraction is possible and the font-license packaging requirement is not met. The applicable version and repository-administrator review remain unresolved. Ticket `539417` permits app use subject to the [official online font license](https://font.thmanyah.com/licenses); no separate license file is required. Internal review does not waive the published terms. Do not distribute or imply Thmanyah's endorsement or affiliation.
- The application MIT license is included in both app JARs, and the DEB includes its MIT copyright notice. Third-party dependency license compatibility and distribution obligations have not been fully reviewed and remain a release blocker.
- The extracted MSI launcher contains a 32×32 icon, and the DEB contains the generated 256×256 PNG. Supported OS versions and architectures are undefined; installation, launch, upgrade, and uninstall checks remain outstanding. The Windows installation attempt was blocked by access restrictions, and Ubuntu installation requires interactive `sudo` authentication.
- Commit `4937ce9` containing Thmanyah font binaries is present in `origin/main`. Review current and historical font binaries with repository administrators before further repository or release distribution; do not rewrite history without that review.

Do not publish these notes or tag `v1.0.0` until the blockers above are resolved and the release requirements are verified.