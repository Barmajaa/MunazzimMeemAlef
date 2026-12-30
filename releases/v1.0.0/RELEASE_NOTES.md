# Munazzim Meem Alef 1.0.0 — Release Notes

**Status:** Published on GitHub.
**Release date:** 1448-07-21.
**Version source:** `appVersion=1.0.0` in `gradle.properties`. This release provides a portable Windows 11 x64 application image; Windows 10 and Linux support and release work are deferred to future tasks. See the [published GitHub release](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0).

## Overview

Munazzim Meem Alef is an offline-first desktop workspace for personal tasks, ideas, career opportunities, and time tracking. The application stores its data locally in SQLite.

## Highlights

- Create and organize tasks by status, priority, category, due date, and company; filter, sort, and search task lists.
- Capture ideas and track their workflow status and category.
- Record career opportunities, application status, company, location, and follow-up dates.
- Review dashboard summaries, search tasks/ideas/opportunities/companies, and manage notifications.
- Use a Hijri calendar for task and career dates and daily, weekly, or monthly views for time tracking.
- Choose Arabic or English language settings, light or dark themes, and a default screen; back up or restore the local database.

## Distribution

- Windows portable application image: a directory containing `MunazzimMeemAlef.exe`, application files, and a bundled runtime for Windows 11 (x64). This is not an installer or a standalone single-file EXE; keep and distribute the full directory together. The EXE launcher is unsigned.
- Windows 10 and Linux: support, packaging, and validation deferred to future tasks; not part of `1.0.0`.

The portable Windows app image was generated with `appVersion=1.0.0` using `:desktopApp:createDistributable` and inspected: it contains the EXE launcher, application payload, and bundled runtime. Gradle `check` and image generation passed, and no public GitHub issues were found. Startup was smoke-tested from the image: the Arabic main window appeared, remained responsive after 12 seconds, and closed normally. The complete portable image archive `MunazzimMeemAlef-1.0.0-windows-x64.zip` (SHA-256: `68A0EFE175D6E0FBCF38FAB0CA96F699931C483D880685A50AA1A95A1B3BD2DD`) is attached to the [published GitHub release](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0). The release notes and archive are public; the download link was verified (HTTP `200`, `119421879` bytes). Previous MSI packaging and installation checks are historical and do not validate this portable distribution. Windows 10 testing and all Linux packaging, installation, runtime, upgrade, and uninstall work are deferred to future tasks. Earlier Linux DEB and WSL checks are historical only. A bilingual announcement has been added to the README and release documentation; no external social-media post is claimed.

## Recorded Validation and Release Status

- Forced `:shared:jvmTest` runs pass with JDK `25` on Windows. The previous Ubuntu/WSL test and Linux DEB inspection are historical only; Linux verification is deferred.
- The project owner confirms email approval for the packaged Thmanyah font use. The published license terms continue to apply; do not imply Thmanyah's endorsement or affiliation.
- The application MIT license is included.
- The previous MSI candidate's extracted launcher contained a 32×32 icon; the current portable image has a Windows EXE launcher and bundled runtime. Windows 11 (x64) is the selected support target; Windows 10 and Linux work are deferred to future tasks.

The build, image-structure checks, portable launcher smoke test, and publication checks have passed. The README now links to a bilingual Windows release announcement:

- [x] Build and structurally inspect the portable image; automated checks passed and no public GitHub issues were found. The launcher is unsigned.
- [x] Smoke-test startup from the portable Windows application image; the application window appeared and closed normally.
- [x] Create and push Git release tag `v1.0.0`.
- [x] Create and publish the GitHub release.
- [x] Prepare and validate an archive of the complete portable Windows image.
- [x] Upload the archive and publish these release notes.
- [x] Verify the public download link — HTTP `200`; the full archive is available.
- [x] Add the release announcement to the README and prepare bilingual announcement copy in `ANNOUNCEMENT.md`.