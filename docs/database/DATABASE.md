# Database and Data Layer

## Technology and Ownership

The application uses SQLite as its embedded, offline-first database and SQLDelight 2.4.1 to compile SQL into typed
Kotlin
query APIs. SQLDelight is configured in the `shared` module, which owns the schema, database API, domain models, and
repository interfaces. The JVM driver lives in `jvmMain`; no database or driver types are exposed through repository
contracts.

`DatabaseManager` creates an `AppDatabase` using an injected `SqlDriver` and closes the driver when the application is
finished with it. The default JVM driver stores `munazzim.db` in the user's application data directory:

- Windows: `%LOCALAPPDATA%/MunazzimMeemAlef` (falling back to `~/AppData/Local/MunazzimMeemAlef`).
- macOS: `~/Library/Application Support/MunazzimMeemAlef`.
- Linux and other JVM desktops: `$XDG_DATA_HOME/MunazzimMeemAlef` or `~/.local/share/MunazzimMeemAlef`.

The driver enables SQLite foreign-key enforcement. The application is the only owner of the database connection, and the
driver can be replaced in tests with an in-memory SQLite database.

## Schema

The initial schema is version 1 and is defined in
`shared/src/commonMain/sqldelight/com/barmajaa/munazzimmeemalef/data/database/AppDatabase.sq`.

| Table          | Purpose and relationships                                                       |
|----------------|---------------------------------------------------------------------------------|
| `company`      | Organizations and optional company details.                                     |
| `task`         | Task status, priority, category, due date, and optional company association.    |
| `idea`         | Captured ideas with a workflow status and optional category.                    |
| `job`          | Job opportunities and application status, optionally associated with a company. |
| `time_entry`   | Time intervals associated with tasks; deleting a task deletes its time entries. |
| `notification` | User-facing messages and read timestamps.                                       |
| `app_setting`  | Key/value preferences, with one row per setting key.                            |

IDs are supplied by the application as non-empty strings. Timestamps are Unix epoch milliseconds stored as SQLite
`INTEGER`
values. Foreign keys from tasks and jobs to companies use `ON DELETE SET NULL`; task deletion cascades to its time
entries.
Indexes cover task due-date/status views, company associations, recent ideas/jobs, task time entries, and notification
chronology.

## Domain Models and Validation

Domain models live in `shared/src/commonMain/kotlin/.../domain/model`; repository contracts live in
`.../domain/repository`.
Model constructors reject invalid values, and the database repeats the critical checks so invalid rows cannot be
inserted
outside the model layer.

- IDs and setting keys must not be blank; titles/names and notification messages must not be blank.
- Company, task, idea, and job titles/names are limited to 200 characters.
- Descriptions, notes, categories, URLs, and locations have explicit maximum lengths in both the models and schema.
- Task, idea, and job workflow values are enumerated in Kotlin and constrained to the same values in SQLite.
- Creation/update and start/end/read timestamps must be non-negative and chronologically consistent.
- Foreign keys enforce the company/task relationships, and each setting key is unique.

## Data Access and Repository Strategy

Use the generated SQLDelight query APIs from the data layer; do not execute SQL from Compose UI, presentation, or domain
code. The `.sq` schema file contains named select, insert, update, delete, and upsert statements for the entity types.
Repository interfaces use suspending functions so persistence can be called asynchronously; implementations must move
blocking JDBC work off the UI thread. The task repository is implemented in
`shared/src/commonMain/kotlin/com/barmajaa/munazzimmeemalef/data/repository/SqlDelightTaskRepository.kt`; it maps
generated SQLDelight rows to domain tasks and performs database work on `Dispatchers.IO`. Implementations for the
remaining repository contracts and application use cases are part of later development.

Repository interfaces are defined for tasks, ideas, jobs, companies, time entries, notifications, and settings. The
contracts express entity-level operations without leaking SQLite, generated row types, or driver details.

## Initialization and Migrations

The JVM driver passes `AppDatabase.Schema` to SQLDelight's `JdbcSqliteDriver`. SQLDelight creates a new database from
the current schema and applies versioned `.sqm` migrations when opening an older database. The current schema is version
1; the initial definition is the baseline, so there is no migration from a previous application version yet.

When changing a released schema:

1. Update the `.sq` definition to describe the latest schema.
2. Add a migration under `shared/src/commonMain/sqldelight/migrations`, named for the schema version being upgraded (for
   example, `1.sqm` upgrades version 1 to version 2).
3. Generate and commit the corresponding versioned schema snapshot in
   `shared/src/commonMain/sqldelight/databases`.
4. Run `verifySqlDelightMigration` and the database integration tests before release; do not edit an already shipped
   migration.

`verifyMigrations` is enabled in the Gradle configuration. Keep each migration transactional through the driver and do
not place explicit `BEGIN`/`COMMIT` statements in migration files.

## Future Considerations

Backup/restore, cloud synchronization, and multi-device conflict resolution are intentionally out of scope for this
local
database setup. Add a platform-specific driver and its tests if another Kotlin Multiplatform target is introduced.