# Security Policy

## Scope and supported versions

The repository currently has a configured `1.0.0` version, but the release is still a candidate and has not been published. No published release series is currently declared as supported. Please include the affected application version or commit and operating system in a report.

## Reporting a vulnerability

Please do **not** report exploitable vulnerabilities in a public issue. Use [GitHub's private vulnerability reporting form](https://github.com/Barmajaa/MunazzimMeemAlef/security/advisories/new) if private reporting is enabled for the repository. If it is unavailable, contact the maintainers through a private contact method listed on the [repository owner's GitHub profile](https://github.com/Barmajaa). If no private route is available, open a minimal issue asking for one and do not include vulnerability details.

Include, when safe to do so:

- A short description of the potential impact and affected component.
- The affected version/commit and operating system.
- Minimal reproduction steps or a proof-of-concept that does not access other people's data or systems.
- Any suggested mitigation.

Do not include real personal data, credentials, or data belonging to another person. The maintainers will acknowledge and assess reports as their availability permits; no response or remediation deadline is promised. Please allow time for coordinated resolution before public disclosure.

## Data handling

The desktop application stores planning data in a local SQLite database. Treat database files and backups as sensitive: remove or replace real personal information before attaching diagnostic material. See [Database and Data Layer](docs/database/DATABASE.md) for the local data paths and backup behavior.