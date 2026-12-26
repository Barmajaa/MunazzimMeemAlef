# Project Management

## 1. Overview

This document defines the project management methodology and workflow used to organize, prioritize, track, and complete
development tasks.

The project follows the **Kanban methodology**, which provides a visual and flexible approach to managing work and
monitoring progress.

## 2. Project Management Methodology

### 2.1 Selected Methodology: Kanban

Kanban is selected because it:

- Supports continuous development without fixed development cycles.
- Provides clear visibility into task progress.
- Allows priorities to change when necessary.
- Works well for individual developers and small teams.
- Helps identify bottlenecks in the development process.
- Requires minimal management overhead.

### 2.2 Why Not Scrum?

Scrum introduces structured development cycles called Sprints, along with specific roles and recurring events.

Since the project is currently developed individually, Kanban is a more practical choice.

The methodology can be reconsidered if the development team grows.

### 2.3 In-App Task Planning Preference

The project's development workflow remains Kanban. Separately, users can choose a preferred task-planning methodology in
the application's **Settings > Task management** section. The preference is stored locally, defaults to Kanban for
existing and new profiles, and changing it does not modify existing tasks.

| Methodology | Planning focus |
|-------------|----------------|
| `Kanban` | Visualize work by workflow stage and manage work in progress. |
| `Scrum` | Plan focused iterations around goals and regular reviews. |
| `Timeboxing` | Reserve fixed time blocks for focused work. |
| `GTD` | Capture commitments, identify next actions, and review them regularly. |
| `MoSCoW` | Prioritize items as Must, Should, Could, or Won't have. |
| `Eisenhower Matrix` | Prioritize by urgency and importance to decide what to do, schedule, delegate, or drop. |

The selected methodology is a planning preference; task records remain available when users change their selection.

### 2.4 Optional Project Lifecycle Template

When creating a task project, users may opt into a bilingual project lifecycle template. It groups generated tasks into
phases based on the software project lifecycle, from discovery and requirements through implementation, release,
operations, and handover. The template includes recommended core phases and allows users to select, clear, or include all
phases before creating the project.

The template is a starting point, not a mandatory checklist. Generated tasks belong to the new project, use their phase
as the task category, and begin in `To Do`; the existing task board and completion control are used to track them. Leaving
the option disabled creates an empty project as before. No database migration is needed because project association,
task categories, and task statuses already represent this workflow.

## 3. Kanban Board

The project uses the following workflow:

| Column        | Description                                                         |
|---------------|---------------------------------------------------------------------|
| `Backlog`     | Tasks identified but not yet scheduled for implementation.          |
| `To Do`       | Tasks selected and ready to be started.                             |
| `In Progress` | Tasks currently being implemented.                                  |
| `In Review`   | Tasks awaiting review, verification, or testing.                    |
| `Done`        | Tasks successfully completed and meeting their acceptance criteria. |

### 3.1 Workflow

Tasks move through the board in the following order:

```text
Backlog
   ↓
To Do
   ↓
In Progress
   ↓
In Review
   ↓
Done
```

Tasks may return to a previous column if additional work is required.

For example, a task that fails testing may return from `In Review` to `In Progress`.

## 4. Task Management Rules

### 4.1 Task Creation

Every task should:

- Have a clear and descriptive title.
- Include a short description of the required work.
- Define expected outcomes.
- Include acceptance criteria when applicable.
- Be assigned an appropriate priority.
- Be linked to a related requirement, issue, or feature when applicable.

### 4.2 Task Priorities

Tasks are classified using the following priority levels:

| Priority   | Description                                                                        |
|------------|------------------------------------------------------------------------------------|
| `Critical` | Essential tasks or issues that block development or compromise core functionality. |
| `High`     | Important tasks that should be completed soon.                                     |
| `Medium`   | Normal tasks that contribute to project progress.                                  |
| `Low`      | Optional improvements that can be postponed.                                       |

Priority should reflect the task's importance and impact, not simply its implementation difficulty.

### 4.3 Task Selection

When selecting the next task:

1. Review the `To Do` column.
2. Consider task priority and dependencies.
3. Select a task that can be completed with the available resources.
4. Move it to `In Progress`.
5. Avoid starting unnecessary tasks before completing current work.

### 4.4 Task Completion

A task can be moved to `Done` only when:

- Its implementation is complete.
- Its acceptance criteria are satisfied.
- Relevant tests have passed.
- Required documentation has been updated.
- No known blocking issues remain.

## 5. Work in Progress (WIP) Limits

Work in Progress (WIP) limits restrict the number of tasks being worked on simultaneously.

The initial limits are:

| Column        | WIP Limit |
|---------------|-----------|
| `In Progress` | 2 tasks   |
| `In Review`   | 2 tasks   |

These limits help reduce context switching and encourage task completion before starting additional work.

WIP limits can be adjusted according to actual development needs.

## 6. Task Tracking

Development tasks for this project should be tracked using a centralized Kanban board.

The selected tool should support:

- Creating and editing tasks.
- Moving tasks between workflow columns.
- Setting task priorities.
- Adding descriptions and checklists.
- Linking related issues and documentation.
- Tracking task progress.

The Kanban board should remain synchronized with the actual development status.

## 7. Continuous Improvement

The workflow should be reviewed periodically to identify opportunities for improvement.

Consider the following:

- Identify frequently delayed tasks.
- Investigate recurring blockers.
- Reduce unnecessary work in progress.
- Improve task descriptions and acceptance criteria.
- Adjust priorities when project requirements change.
- Simplify the workflow when unnecessary steps are identified.

## 8. Future Team Collaboration

If the project expands to include additional developers:

- Define responsibilities for each team member.
- Establish code review procedures.
- Agree on task ownership.
- Define communication practices.
- Reevaluate WIP limits.
- Consider introducing Scrum if structured Sprints become beneficial.

---

**Document Status:** Active  
**Document Type:** Project Management Standard  
**Methodology:** Kanban  
**Last Updated:** 1448-06-25