# Frequently Asked Questions

## What is Munazzim Meem Alef?

It is an offline-first desktop workspace for organizing tasks, ideas, career opportunities, companies, and time.

## Which operating systems are supported?

The project configures Windows MSI and Linux DEB packaging, but minimum supported operating-system versions and architectures have not been established. Linux installation and interactive behavior, as well as install/upgrade/uninstall coverage, remain open release checks. See [ROADMAP.md](ROADMAP.md) before treating a package as a supported release.

## Is version 1.0.0 released?

No. `1.0.0` is the version configured in Gradle and a release candidate target; the release notes and packages are not published as an approved release. Do not infer publication from the configured version.

## Where is my data stored? Is it sent to a cloud service?

Application data is stored in a local SQLite database in the operating-system application data directory. Cloud synchronization and accounts are not implemented. Database backup and restore are available in application settings. See [Database and Data Layer](docs/database/DATABASE.md).

## Which languages and themes are available?

The application provides Arabic and English options, right-to-left support, and light and dark themes. It displays Eastern Arabic digits in Arabic and Western digits in English.

## How can I build and run it?

Use JDK `25` and the Gradle wrapper. On Windows run `.\gradlew.bat :desktopApp:run`; on Linux run `./gradlew :desktopApp:run`. See the [README](README.md) for package commands and more detail.

## What license applies?

The application code is under MIT; the full text is in [`LICENSE`](LICENSE). Third-party fonts have separate terms. The applicable Thmanyah font license version and administrator review remain unresolved, so distribution is blocked until that compliance review is complete. See [LICENSE.md](LICENSE.md) and the [official Thmanyah font license](https://font.thmanyah.com/licenses).

## Where should I ask for help or report an issue?

Use [SUPPORT.md](SUPPORT.md) for questions and bug reports. Report security vulnerabilities privately as described in [SECURITY.md](SECURITY.md); do not put sensitive details in a public issue.