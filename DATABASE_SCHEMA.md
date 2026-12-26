# Database Schema

This entity-relationship diagram reflects the SQLDelight schema defined in `shared/src/commonMain/sqldelight/com/barmajaa/munazzimmeemalef/data/database/AppDatabase.sq`.

```mermaid
erDiagram
    COMPANY o|--o{ TASK : "optionally associated with"
    COMPANY o|--o{ JOB : "optionally associated with"
    COMPANY o|--o{ TASK_PROJECT : "optionally associated with"
    IDEA o|--o{ TASK_PROJECT : "optionally associated with"
    TASK_PROJECT o|--o{ TASK : "optionally contains"
    TASK ||--o{ TIME_ENTRY : "has"

    COMPANY {
        TEXT id PK
        TEXT name
        TEXT website "nullable"
        TEXT industry "nullable"
        TEXT notes "nullable"
        INTEGER created_at
        INTEGER updated_at
    }

    TASK_PROJECT {
        TEXT id PK
        TEXT name
        TEXT company_id FK "nullable"
        TEXT methodology
        INTEGER created_at
        INTEGER updated_at
        TEXT idea_id FK "nullable"
    }

    TASK {
        TEXT id PK
        TEXT title
        TEXT description "nullable"
        TEXT status
        TEXT priority
        TEXT category "nullable"
        TEXT company_id FK "nullable"
        TEXT task_project_id FK "nullable"
        INTEGER due_at "nullable"
        INTEGER created_at
        INTEGER updated_at
    }

    IDEA {
        TEXT id PK
        TEXT title
        TEXT description "nullable"
        TEXT status
        TEXT category "nullable"
        INTEGER created_at
        INTEGER updated_at
    }

    JOB {
        TEXT id PK
        TEXT company_id FK "nullable"
        TEXT title
        TEXT description "nullable"
        TEXT status
        TEXT location "nullable"
        TEXT posting_url "nullable"
        INTEGER applied_at "nullable"
        INTEGER follow_up_at "nullable"
        INTEGER created_at
        INTEGER updated_at
    }

    TIME_ENTRY {
        TEXT id PK
        TEXT task_id FK
        INTEGER started_at
        INTEGER ended_at "nullable"
        TEXT note "nullable"
        INTEGER created_at
    }

    NOTIFICATION {
        TEXT id PK
        TEXT title
        TEXT message
        INTEGER created_at
        INTEGER read_at "nullable"
    }

    APP_SETTING {
        TEXT key PK
        TEXT value
        INTEGER updated_at
    }
```

`company_id`, `idea_id`, and `task_project_id` references use `ON DELETE SET NULL`; deleting a task cascades to its `time_entry` rows. Task projects store their selected management methodology and may be linked independently to a company and an idea. Timestamps are Unix epoch milliseconds stored as SQLite `INTEGER` values. Required columns are non-null unless marked `nullable`.