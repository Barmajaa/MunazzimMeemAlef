# Frequently Asked Questions

## What is Munazzim Meem Alef?

It is an offline-first desktop workspace for organizing tasks, ideas, career opportunities, companies, and time.

## Which operating systems are supported?

The `1.0.0` release target is Windows 11 (x64), distributed as a portable application-image directory containing an EXE launcher, application files, and a bundled runtime. It is not an installer or a single-file EXE, so keep the full directory together. Windows 10 and all Linux support, packaging, and validation work are deferred to future tasks and are not part of this release. See [ROADMAP.md](ROADMAP.md) before treating a package as supported.

## Is version 1.0.0 released?

Yes. The Windows 11 (x64) portable release is published on [GitHub](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0). Download and extract the complete ZIP archive; the EXE is not distributed by itself. Windows 10 and Linux are not supported by this release.

## Where is my data stored? Is it sent to a cloud service?

Application data is stored in a local SQLite database in the operating-system application data directory. Cloud synchronization and accounts are not implemented. Database backup and restore are available in application settings. See [Database and Data Layer](docs/database/DATABASE.md).

## Which languages and themes are available?

The application provides Arabic and English options, right-to-left support, and light and dark themes. It displays Eastern Arabic digits in Arabic and Western digits in English.

## How can I build and run it?

Use JDK `25` and the Gradle wrapper. For the current Windows release target, run `.\gradlew.bat :desktopApp:run` on Windows. Linux build and run guidance is deferred to future tasks. See the [README](README.md) for more detail.

## What license applies?

The application code is under MIT; the full text is in [`LICENSE`](LICENSE). Third-party fonts have separate terms. The project owner confirms email approval for the packaged Thmanyah font use. See [LICENSE.md](LICENSE.md) and the [official Thmanyah font license](https://font.thmanyah.com/licenses).

## Where should I ask for help or report an issue?

Use [SUPPORT.md](SUPPORT.md) for questions and bug reports. Report security vulnerabilities privately as described in [SECURITY.md](SECURITY.md); do not put sensitive details in a public issue.