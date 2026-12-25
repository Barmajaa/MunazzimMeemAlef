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

- Tests and builds have not run because JDK `25` is unavailable in the current environment.
- Thmanyah Sans and Serif Display OTF weights are bundled as Compose resources and used by the application. The email confirmation (ticket `539417`) permits app use subject to the [published font license](https://font.thmanyah.com/licenses); written confirmation that this binary packaging and distribution complies with the license's redistribution and extraction restrictions is still required. Do not imply Thmanyah's endorsement or affiliation.
- The application MIT license is in `LICENSE`; third-party dependencies remain subject to their own licenses.
- The Windows ICO structure was reviewed, and the DEB task now generates its PNG icon from that ICO; package-level visual validation remains. Supported OS versions and architectures are undefined; clean-install, launch, upgrade, and uninstall checks remain outstanding.
- Commit `4937ce9` containing Thmanyah font binaries is present in `origin/main`. Review the current and historical font binaries with the rights holder and repository administrators before further repository or release distribution; do not rewrite history without that review.

Do not publish these notes or tag `v1.0.0` until the blockers above are resolved and the release requirements are verified.