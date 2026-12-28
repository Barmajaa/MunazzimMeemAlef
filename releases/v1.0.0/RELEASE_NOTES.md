# Munazzim Meem Alef 1.0.0 — Release Notes (Draft)

**Status:** Draft; not published.
**Release date:** TBD.  
**Version source:** `appVersion=1.0.0` in `gradle.properties`. Only the Windows 11 x64 MSI is planned for `1.0.0`; Windows 10 and Linux support and release work are deferred to future tasks. No Git release tag was found.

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

- Windows installer: MSI for Windows 11 (x64).
- Windows 10 and Linux: support, packaging, and validation deferred to future tasks; not part of `1.0.0`.

The Windows 11 MSI was rebuilt with `appVersion=1.0.0` and inspected for the Thmanyah resources. Windows 10 testing and all Linux packaging, installation, runtime, upgrade, and uninstall work are deferred to future tasks. Earlier Linux DEB and WSL checks are historical only. Final release-readiness review and Windows publication remain outstanding current release work; this candidate remains unpublished.

## Recorded Status and Pending Windows Release Work

- Forced `:shared:jvmTest` runs pass with JDK `25` on Windows. The previous Ubuntu/WSL test and Linux DEB inspection are historical only; Linux verification is deferred.
- The project owner confirms email approval for the packaged Thmanyah font use. The published license terms continue to apply; do not imply Thmanyah's endorsement or affiliation.
- The application MIT license is included.
- The extracted MSI launcher contains a 32×32 icon. Windows 11 (x64) is the selected support target; Windows 10 and Linux work are deferred to future tasks.

The following Windows release work remains outstanding and is not deferred:

- Complete final release-readiness review, including checking for known release-blocking bugs.
- Create the Git release tag and prepare the GitHub release.
- Upload the Windows MSI, publish these release notes, and verify download links.
- Announce the release.