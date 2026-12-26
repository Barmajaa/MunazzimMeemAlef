# Contributing

Thank you for considering a contribution to Munazzim Meem Alef. This guide describes the expected workflow; please also follow the [Code of Conduct](CODE_OF_CONDUCT.md).

## Before you start

- Check the [issue tracker](https://github.com/Barmajaa/MunazzimMeemAlef/issues) for existing reports or proposals. For a substantial change, open an issue first so the scope can be discussed.
- Keep contributions focused and explain the user need or problem they address.
- Do not add credentials, personal data, generated build output, or third-party assets unless their license and redistribution terms have been verified. In particular, review the open Thmanyah font-license compliance item in the [roadmap](ROADMAP.md) before changing or distributing font resources.

## Development setup

The project is a Kotlin/Compose Multiplatform desktop application. Development and builds use JDK `25` and the Gradle wrapper. Clone the repository and run the application from its root:

```shell
git clone https://github.com/Barmajaa/MunazzimMeemAlef.git
cd MunazzimMeemAlef
```

On Windows PowerShell:

```powershell
.\gradlew.bat :desktopApp:run
```

On Linux or macOS:

```shell
./gradlew :desktopApp:run
```

To run the project checks, use `.\gradlew.bat check` on Windows or `./gradlew check` on Linux/macOS. The repository's shared tests target the JVM. See the [database guide](docs/database/DATABASE.md) before changing schema or migrations.

## Making a change

1. Create a focused branch from the repository's current default branch. The project documents branch and commit conventions in [Git Workflow](docs/GIT_WORKFLOW.md); if that document conflicts with the active repository settings, ask a maintainer before choosing a merge target.
2. Follow the [project conventions](docs/CONVENTIONS.md) and keep changes consistent with nearby code.
3. Add or update tests for behavior changes. For database changes, update the SQLDelight schema, add a new migration rather than editing a released migration, and update the schema snapshot.
4. Run the relevant tests and checks. Do not claim a check passed unless it was run; include any limitations or failures in the pull request.
5. Update user-facing documentation and `CHANGELOG.md` when appropriate.

## Pull requests

Open a pull request against the target requested by the maintainers and complete the repository's [pull request template](PULL_REQUEST_TEMPLATE.md). Include the motivation, a concise summary, verification performed, and any remaining caveats. Link related issues when applicable, keep unrelated changes out of the PR, and do not include sensitive information in public discussion.

Contributions may be reviewed, requested for changes, or declined to keep the project maintainable and consistent with its licensing and release requirements.