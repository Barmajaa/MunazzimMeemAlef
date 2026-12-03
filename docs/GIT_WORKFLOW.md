# Git Workflow

## 1. Overview

This document defines the Git workflow used in this project, including branching strategy, branch naming conventions,
commit message conventions, and merging procedures.

The purpose is to maintain a consistent, organized, and traceable development history.

## 2. Branching Strategy

This project follows a simplified **Git Flow** approach.

### 2.1 Main Branches

| Branch    | Purpose                                                 |
|-----------|---------------------------------------------------------|
| `main`    | Contains stable, tested, and release-ready code.        |
| `develop` | Integrates completed features and fixes before release. |

### 2.2 Supporting Branches

Supporting branches are created from `develop` and merged back into it when completed.

| Branch Prefix | Purpose                                           | Example                   |
|---------------|---------------------------------------------------|---------------------------|
| `feature/`    | Develop new features.                             | `feature/task-management` |
| `fix/`        | Fix bugs and unexpected behavior.                 | `fix/task-validation`     |
| `refactor/`   | Improve code structure without changing behavior. | `refactor/database-layer` |
| `docs/`       | Add or update documentation.                      | `docs/update-readme`      |
| `test/`       | Add or modify tests.                              | `test/task-repository`    |
| `perf/`       | Improve application performance.                  | `perf/database-queries`   |
| `build/`      | Modify build configuration.                       | `build/update-gradle`     |

### 2.3 Branch Naming Rules

- Use lowercase letters.
- Separate words with hyphens (`-`).
- Use the appropriate prefix.
- Keep names short and descriptive.
- Avoid spaces and special characters.

Examples:

```text
feature/user-authentication
feature/task-management
fix/login-validation
refactor/database-layer
docs/update-installation-guide
test/task-validation
```

## 3. Branch Workflow

### 3.1 Starting New Work

1. Switch to `develop`.
2. Pull the latest changes.
3. Create a new branch using the appropriate prefix.
4. Implement the required changes.
5. Test the implementation.

Example:

```bash
git switch develop
git pull origin develop
git switch -c feature/task-management
```

### 3.2 Completing Work

1. Review the changes.
2. Run relevant tests.
3. Commit the changes using Conventional Commits.
4. Push the branch to the remote repository.
5. Create a Pull Request targeting `develop`.
6. Review and merge the Pull Request.
7. Delete the completed supporting branch.

Example:

```bash
git push -u origin feature/task-management
```

### 3.3 Preparing a Release

When `develop` contains a complete and tested release:

1. Verify that all intended changes are included.
2. Run the required tests.
3. Merge `develop` into `main`.
4. Create a version tag.
5. Publish the release.

Example:

```bash
git switch main
git pull origin main
git merge --no-ff develop
git tag -a v1.0.0 -m "Release v1.0.0"
git push origin main --tags
```

## 4. Commit Convention

This project follows **Conventional Commits** to maintain a consistent and readable commit history.

### 4.1 Commit Message Format

```text
<type>(<scope>): <description>
```

Components:

- `type`: Describes the nature of the change.
- `scope`: Specifies the affected area or component. Optional.
- `description`: Briefly explains what the commit does.

### 4.2 Commit Types

| Type       | Description                                               |
|------------|-----------------------------------------------------------|
| `feat`     | Introduces a new feature.                                 |
| `fix`      | Fixes a bug.                                              |
| `refactor` | Changes code structure without changing functionality.    |
| `docs`     | Adds or updates documentation.                            |
| `test`     | Adds or updates tests.                                    |
| `style`    | Makes formatting changes without affecting functionality. |
| `perf`     | Improves performance.                                     |
| `chore`    | Performs maintenance tasks.                               |
| `build`    | Changes build configuration or dependencies.              |
| `ci`       | Changes Continuous Integration configuration.             |
| `revert`   | Reverts a previous commit.                                |

### 4.3 Commit Message Rules

- Use English for commit messages.
- Write descriptions in the imperative mood.
- Start descriptions with lowercase letters.
- Keep descriptions concise and meaningful.
- Do not end descriptions with a period.
- Use the appropriate commit type.
- Keep each commit focused on a single logical change.
- Avoid vague descriptions such as `update`, `changes`, or `fix stuff`.

### 4.4 Commit Examples

```text
feat(tasks): add task creation
feat(auth): implement user authentication
fix(database): resolve connection error
fix(tasks): prevent duplicate task creation
refactor(ui): simplify task screen
docs(readme): update installation guide
test(tasks): add task validation tests
style(ui): format task components
chore(deps): update dependencies
build(gradle): update Kotlin version
ci(github): add automated test workflow
perf(database): optimize task queries
```

### 4.5 Breaking Changes

For commits that introduce backward-incompatible changes, add `!` after the type or scope and describe the breaking
change in the commit body.

Example:

```text
feat(database)!: redesign task data model

BREAKING CHANGE: The previous task database schema is no longer supported.
```

## 5. Pull Request Guidelines

Every Pull Request should:

- Have a clear and descriptive title.
- Explain the purpose of the changes.
- Reference related issues when applicable.
- Include relevant testing information.
- Avoid unrelated modifications.
- Pass the required checks before merging.

```text
## Summary
Implement task creation functionality.

## Changes
- Add task creation screen.
- Add task validation.
- Implement task repository integration.
- Add unit tests for task creation.

## Testing
- [x] Task creation works correctly.
- [x] Input validation works correctly.
- [x] Unit tests pass.

## Related Issues
Closes #12
```

### 5.1 Merge Rules

- Feature and supporting branches must target `develop`.
- Release changes must be merged from `develop` into `main`.
- Do not commit unfinished or untested changes directly to `main`.
- Resolve merge conflicts before completing the merge.
- Delete merged supporting branches when they are no longer needed.

## 6. Version Tags

This project uses **Semantic Versioning** for release tags.

Format:

```text
MAJOR.MINOR.PATCH
```

Examples:

| Version  | Meaning                                 |
|----------|-----------------------------------------|
| `v1.0.0` | Initial stable release.                 |
| `v1.1.0` | Adds backward-compatible functionality. |
| `v1.1.1` | Includes backward-compatible bug fixes. |
| `v2.0.0` | Introduces breaking changes.            |

## 7. Solo Development

When working individually, the workflow can be simplified:

- Create supporting branches from `main` instead of `develop`.
- Merge completed changes directly into `main`.
- Keep `main` stable and release-ready.
- Continue following the same branch naming and commit conventions.

This avoids unnecessary branch management while preserving an organized Git history.

## 8. References

- [Conventional Commits](https://www.conventionalcommits.org/)
- [Semantic Versioning](https://semver.org/)
- [Git Documentation](https://git-scm.com/doc)
- [GitHub Pull Requests Documentation](https://docs.github.com/en/pull-requests)

---

**Document Status:** Active  
**Document Type:** Development Standard  
**Last Updated:** 1448-06-23