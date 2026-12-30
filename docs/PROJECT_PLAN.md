# Project Plan

This document defines the project's development phases, features, tasks, and implementation priorities.

Tasks should be tracked using the Kanban board and completed according to their dependencies and priorities.

---

# Phase 1: Design

## Visual Identity

- [x] App Icon
- [x] Color Palette
- [x] Typography
- [x] Design System
- [x] Spacing and Sizing System
- [x] Border Radius and Elevation
- [x] Light and Dark Theme Guidelines

## Components

- [x] Search Bar
- [x] Ideas List
- [x] Jobs List
- [x] Task Card
- [x] Job Card
- [x] Idea Card
- [x] Company Card
- [x] Buttons
- [x] Text Fields
- [x] Dialogs
- [x] Dropdown Menus
- [x] Navigation Sidebar
- [x] Navigation Items
- [x] Tabs
- [x] Cards
- [x] Tooltips
- [x] Empty States
- [x] Loading States
- [x] Error States
- [x] Confirmation Dialogs
- [x] Date and Time Pickers
- [x] Priority Indicators
- [x] Status Indicators
- [x] Filter Controls
- [x] Sorting Controls

## Icons

- [x] Menu (`ellipsis-vertical`)
- [x] Navigation Menu (`menu`)
- [x] Search (`search`)
- [x] Home (`house`)
- [x] Tasks (`list-checks`)
- [x] Ideas (`lightbulb`)
- [x] Jobs (`briefcase-business`)
- [x] Companies (`building-2`)
- [x] Calendar (`calendar-days`)
- [x] Notifications (`bell`)
- [x] Settings (`settings`)
- [x] Profile (`user-round`)
- [x] Add (`plus`)
- [x] Edit (`pencil`)
- [x] Delete (`trash-2`)
- [x] Filter (`list-filter`)
- [x] Sort (`arrow-up-down`)
- [x] Close (`x`)
- [x] Back (`arrow-left`)
- [x] Forward (`arrow-right`)
- [x] More Options (`ellipsis`)
- [x] Attachments (`paperclip`)
- [x] Time Tracking (`clock`)
- [x] Priority (`flag`)
- [x] Status (`circle-dot`)
- [x] Save (`save`)
- [x] Refresh (`refresh-cw`)
- [x] Export (`download`)
- [x] Import (`upload`)

## UIs

### Main Application

- [x] Main Dashboard
- [x] Home Screen
- [x] Navigation Sidebar
- [x] Search Screen
- [x] Notifications Screen

### Idea Management

- [x] Ideas Screen
- [x] Idea Details Screen
- [x] Add Idea Screen
- [x] Edit Idea Screen

### Task Management

- [x] Tasks Screen
- [x] Task Details Screen
- [x] Add Task Screen
- [x] Edit Task Screen
- [x] Task Filters
- [x] Task Sorting
- [x] Methodology Management
    - [x] Select a methodology for each task project
        - [x] Kanban
        - [x] Scrum
        - [x] Timeboxing
        - [x] GTD
        - [x] MoSCoW
        - [x] Eisenhower Matrix

### Job Management

- [x] Jobs Screen
- [x] Job Details Screen
- [x] Add Job Screen
- [x] Edit Job Screen

### Application Settings

- [x] Settings Screen
- [x] Appearance Settings
- [x] General Settings
- [x] Data Management Settings

### Additional UI States

- [x] Empty States
- [x] Loading States
- [x] Error States
- [x] Confirmation Dialogs
- [x] Context Menus
- [x] Responsive Layouts
- [x] Light Theme
- [x] Dark Theme
- [x] Language-Aware Digits — normalize Western/Persian/Eastern digits in text fields and saved user content, displaying
  Western digits in English and Eastern Arabic digits in Arabic.

---

# Phase 2: Architecture and Setup

## Project Architecture

- [x] Define Application Architecture
- [x] Define Project Modules
- [x] Define Module Responsibilities
- [x] Define Layer Responsibilities
- [x] Define Dependency Rules
- [x] Define Data Flow
- [x] Define Error Handling Strategy
- [x] Define Logging Strategy

## Project Setup

- [x] Configure Kotlin Multiplatform
- [x] Configure Compose Multiplatform
- [x] Configure Material 3
- [x] Configure Windows Desktop Target
- [x] Configure Linux Desktop Target
- [x] Configure Gradle — upgrade the wrapper to 9.9.4.
- [x] Organize Source Code Packages
- [x] Configure Application Entry Points
- [x] Configure Application Name and Metadata
- [x] Configure Application Icons
- [x] Configure Resource Management

## Navigation and Application Structure

- [x] Implement Application Navigation
- [x] Implement Navigation Sidebar
- [x] Implement Navigation Items
- [x] Define Navigation Routes
- [x] Implement Screen Structure
- [x] Implement Shared UI Components
- [x] Implement Theme Management
- [x] Implement Light and Dark Theme Switching

## Database and Data Layer Setup

- [x] Select Database Technology
- [x] Design Database Schema
- [x] Define Data Models
- [x] Configure Database Connection
- [x] Implement Database Initialization
- [x] Define Repository Interfaces
- [x] Define Data Access Strategy
- [x] Implement Database Migration Strategy
- [x] Define Data Validation Rules

---

# Phase 3: Core Development

## Front-End

### Application Layout

- [x] Implement Main Application Window
- [x] Implement Custom App-Matched Window Frame — undecorated rounded window frame with themed title bar, app icon,
  active route title, Thmanyah typography, RTL/LTR mirrored caption buttons, drag/double-click maximize,
  drag-to-unmaximize, 8-way resizing, minimum size, centered startup, taskbar-aware maximized bounds, and
  active/inactive styling.
- [x] Implement Navigation Sidebar
- [x] Implement Navigation Items
- [x] Implement Main Content Area
- [x] Implement Screen Navigation
- [x] Implement Window Resizing Behavior
- [x] Implement Responsive Layouts

### Design System and Shared Components

- [x] Implement Color System
- [x] Implement Typography
- [x] Implement Spacing System
- [x] Implement Buttons
- [x] Implement Text Fields
- [x] Implement Search Bar
- [x] Implement Cards
- [x] Implement Dialogs
- [x] Implement Dropdown Menus
- [x] Implement Tabs
- [x] Implement Tooltips
- [x] Implement Loading States
- [x] Implement Empty States
- [x] Implement Error States
- [x] Implement Confirmation Dialogs
- [x] Add subtle navigation, selection, card-layout, and button-loading motion, with visible custom scrollbars and
  enlarged drag targets for overflowing content.

### Dashboard

- [x] Implement Dashboard Screen
- [x] Display Task Summary
- [x] Display Upcoming Tasks
- [x] Display Recent Activities
- [x] Display Time Summary
- [x] Display Quick Actions

### Task Management

- [x] Implement Tasks Screen
- [x] Implement Task List
- [x] Implement Task Card
- [x] Implement Task Details Screen
- [x] Implement Add Task Form
- [x] Implement Edit Task Form
- [x] Implement Task Deletion Confirmation
- [x] Implement Task Search
- [x] Implement Task Filtering
- [x] Implement Task Sorting
- [x] Implement Task Priority Selection
- [x] Implement Task Status Selection
- [x] Implement Task Due Date Selection
- [x] Implement Task Categories
- [x] Implement task projects with persisted methodologies, task/project associations to companies and ideas, and
  project-reference validation.
- [x] Implement project-specific Kanban, Scrum, Timeboxing, GTD, MoSCoW, and Eisenhower boards, including drag-and-drop
  task organization.
- [x] Add an optional bilingual project lifecycle template with selectable phases and transactional batch task
  creation.

### Idea Management

- [x] Implement Ideas Screen
- [x] Implement Ideas List
- [x] Implement Idea Card
- [x] Implement Idea Details Screen
- [x] Implement Add Idea Form
- [x] Implement Edit Idea Form
- [x] Implement Idea Deletion
- [x] Implement Idea Search
- [x] Implement Idea Categories
- [x] Implement Idea Status Management

### Job Management

- [x] Implement Jobs Screen
- [x] Implement Jobs List
- [x] Implement Job Card
- [x] Implement Job Details Screen
- [x] Implement Add Job Form
- [x] Implement Edit Job Form
- [x] Implement Job Deletion
- [x] Implement Job Search
- [x] Implement Job Filtering
- [x] Implement Job Status Management
- [x] Implement Application Tracking

### Company Management

- [x] Implement Companies Screen
- [x] Implement Companies List
- [x] Implement Company Card
- [x] Implement Company Details Screen
- [x] Implement Add Company Form
- [x] Implement Edit Company Form
- [x] Implement Company Deletion
- [x] Implement Company Search
- [x] Implement Company Information Management
- [x] Associate Jobs with Companies
- [x] Associate Tasks with Companies

### Time Management

- [x] Implement Calendar Screen
- [x] Implement Calendar Navigation
- [x] Implement Daily View
- [x] Implement Weekly View
- [x] Implement Monthly View
- [x] Implement Time Tracking
- [x] Implement Time Entry Creation
- [x] Implement Time Entry Editing
- [x] Implement Time Entry Deletion
- [x] Associate Time Entries with Tasks
- [x] Display Time Summaries

### Search and Notifications

- [x] Implement Global Search Interface
- [x] Implement Search Results
- [x] Implement Search Filtering
- [x] Implement Notifications Screen
- [x] Implement Notification List
- [x] Implement Notification Read Status

### Application Settings

- [x] Implement Settings Screen
- [x] Implement General Settings
- [x] Implement Appearance Settings
- [x] Implement Theme Switching
- [x] Implement Language Settings
- [x] Implement Data Management Settings
- [x] Implement Application Preferences

### Data Presentation and User Experience

- [x] Implement Form Validation Feedback
- [x] Implement Success Messages
- [x] Implement Error Messages
- [x] Implement Keyboard Shortcuts
- [x] Implement Context Menus
- [x] Implement Accessibility Support

## Back-End and Data Layer

> In this desktop application, Back-End refers to the internal business logic, data management, persistence, and
> application services. It does not necessarily mean a separate remote server.

### Domain Models

- [x] Create Task Model
- [x] Create Task Project Model
- [x] Create Idea Model
- [x] Create Job Model
- [x] Create Company Model
- [x] Create Time Entry Model
- [x] Create Notification Model
- [x] Create Application Settings Model
- [x] Define Enums and Shared Types
- [x] Define Model Relationships

### Database and Persistence

- [x] Implement Database Initialization
- [x] Implement Database Connection Management
- [x] Implement Task Data Access
- [x] Implement Task Project Data Access
- [x] Implement Idea Data Access
- [x] Implement Job Data Access
- [x] Implement Company Data Access
- [x] Implement Time Entry Data Access
- [x] Implement Notification Data Access
- [x] Implement Settings Persistence
- [x] Implement Database Transactions
- [x] Implement Database Migrations
- [x] Implement Data Backup
- [x] Implement Data Restoration, including validation and restoration of task project records.

### Repositories

- [x] Create Task Repository
- [x] Create Task Project Repository
- [x] Create Idea Repository
- [x] Create Job Repository
- [x] Create Company Repository
- [x] Create Time Entry Repository
- [x] Create Notification Repository
- [x] Create Settings Repository
- [x] Implement CRUD Operations
- [x] Implement Search Operations
- [x] Implement Filtering Operations
- [x] Implement Sorting Operations

### Business Logic and Use Cases

- [x] Implement Create Task Use Case
- [x] Implement Update Task Use Case
- [x] Implement Delete Task Use Case
- [x] Implement Get Tasks Use Case
- [x] Implement Create Idea Use Case
- [x] Implement Update Idea Use Case
- [x] Implement Delete Idea Use Case
- [x] Implement Create Job Use Case
- [x] Implement Update Job Use Case
- [x] Implement Delete Job Use Case
- [x] Implement Create Company Use Case
- [x] Implement Update Company Use Case
- [x] Implement Delete Company Use Case
- [x] Implement Time Tracking Use Cases
- [x] Implement Dashboard Data Aggregation
- [x] Implement Search and Filtering Logic
- [x] Implement Input Validation
- [x] Implement Business Rules

### Application Services

- [x] Implement Task Service
- [x] Implement Task Project Service
- [x] Implement Idea Service
- [x] Implement Job Service
- [x] Implement Company Service
- [x] Implement Time Tracking Service
- [x] Implement Notification Service
- [x] Implement Settings Service
- [x] Implement Error Handling
- [x] Implement Logging

---

# Phase 4: Testing and Quality Assurance

## Unit Testing

- [x] Test Domain Models
- [x] Test Task Project Boards and Lifecycle Template Task Creation
- [x] Test Input Validation
- [x] Test Business Logic
- [x] Test Use Cases
- [x] Test Repository Implementations
- [x] Test Search and Filtering
- [x] Test Sorting Logic
- [x] Test Time Tracking Logic

## Integration Testing

- [x] Test Database Initialization
- [x] Test Database Operations
- [x] Test Repository Integration
- [x] Test Data Persistence
- [x] Test Database Migrations
- [x] Test Data Backup and Restoration, including task project records

## UI Testing

- [x] Test Application Navigation
- [x] Test Forms and Validation
- [x] Test Dialogs
- [x] Test Search and Filtering
- [x] Test Theme Switching
- [x] Test Responsive Layouts
- [x] Test Keyboard Shortcuts
- [x] Test Custom Window Frame and Controls — verified RTL/LTR layout mirroring, active route title display,
  maximize/restore toggle, and window control callbacks.

## Cross-Platform Testing

- [x] Test Application on Windows 11 x64 for this release candidate
- [ ] Test Application on Linux — all Linux platform testing is deferred to a future task; it is not required for the
  Windows-only `1.0.0` release. Earlier Ubuntu/WSL checks are historical results only.
- [x] Verify Database Compatibility
- [x] Verify File System Operations
- [x] Verify Application Startup
- [x] Verify Application Shutdown — verified clean exit via `WM_CLOSE` on Windows with JDK `25`.
- [x] Verify Window Behavior

## Quality Assurance

- [x] Perform Code Review
- [x] Check Code Formatting
- [x] Check Dependencies
- [x] Check Error Handling
- [x] Check Application Performance
- [x] Check Memory Usage
- [x] Check Security Considerations
- [x] Fix Critical Bugs
- [x] Fix High-Priority Bugs
- [x] Perform Regression Testing

---

# Phase 5: Release and Distribution

## Release Preparation

- [x] Finalize Release Scope — candidate scope documented for version 1.0.0.
- [x] Define Release Requirements — the selected target is a portable Windows 11 x64 application image with an EXE launcher and bundled runtime; Windows 11 image checks are recorded.
  Windows 10 and all Linux work are deferred; the project owner confirms email approval for the packaged font use.
  Gradle checks, portable image structure checks, and the portable launcher startup smoke test passed; the published release is recorded below.
- [x] Update Version Number — confirmed the configured target is already 1.0.0; no different target was supplied.
- [x] Update CHANGELOG.md — recorded the published 1.0.0 release.
- [x] Update README.md — replaced template text with verified project and setup information.
- [x] Update ROADMAP.md — recorded release scope, email approval, and current Windows publishing work.
- [x] Review Application Metadata — confirmed package names/vendor and updated the package description.
    - [x] Configure the verified maintainer email for future DEB builds in `gradle.properties`; the earlier candidate
      DEB still reports `Maintainer: Barmajaa <Unknown>` and must be rebuilt before any Linux distribution.
- [x] Review Application Icon — the previous MSI candidate's launcher has a 32×32 icon, and the DEB contains the generated 256×256
  PNG.
- [x] Verify License Information — the app uses only the Thmanyah Sans, Serif Display, and Serif Text families and their five weights. Ticket `539417` permits app use subject to the [official online license](https://font.thmanyah.com/licenses); no separate license file is required.
    - [x] Inspect current source and Compose font resources and compare historical font paths with commit `4937ce9`; no
      differences were found.
    - [x] Inspect the earlier MSI/DEB package contents and the historical OTF resources.
    - [x] Replace platform font families with the 15 packaged Thmanyah OTF variants used by Compose resources.
    - [x] Rebuild and inspect the release-version MSI and DEB; both 1.0.0 artifacts were rebuilt from the current source
      and their packaged Thmanyah resources were verified.
- [x] Use Official Font License Source — the [official website](https://font.thmanyah.com/licenses) is the authoritative
  reference; email approval for the packaged font use is confirmed by the project owner, and no duplicate local license
  notice is maintained.
- [x] Prepare and Publish Release Notes — release notes are published with the GitHub release and recorded under `releases/v1.0.0/`.

## Project and Contributor Documentation

- [x] Add contribution, development setup, and pull request guidance.
- [x] Add Code of Conduct, security, support, funding, and licensing guidance.
- [x] Add issue templates for bug reports, feature requests, and general feedback.
- [x] Document architecture, deprecation, FAQs, and project work status; link project guidance from the README.

## Build and Packaging

### Windows

- [x] Configure Windows Packaging — the portable app-image task and Windows icon are configured; no Windows installer target is selected.
- [x] Generate Windows Distribution — the Windows 1.0.0 portable application image was generated.
- [x] Verify Portable Application Image — the image contains the EXE launcher, application payload, and bundled `runtime` directory; the launcher is unsigned.
- [x] Record Historical MSI Installation Check — the previous per-user MSI installed in an isolated path and the existing user database remained unchanged; this does not validate the current portable distribution.
- [x] Record Historical MSI Launch Check — the previous installed launcher initialized an isolated 102,400-byte database without `DriverManager` errors; the current portable launcher was separately smoke-tested during release validation.
- [x] Record Historical MSI Uninstallation Check — the prior MSI test returned success and unregistered the product, but Windows Restart Manager/access errors left payload in the isolated path, which was cleaned manually; this is not a current release test.

## Release Verification

- [x] Record Historical Clean Installation — the previous MSI candidate passed; this does not apply to the current portable distribution.
- [x] Test Application Upgrade — the v1-to-v2 migration test preserves existing notifications.
- [x] Verify Data Persistence — tasks and settings remain available after closing and reopening a file-backed database.
- [x] Verify Default Settings — a fresh profile opens in Arabic on the home page with the system theme selected.
- [x] Verify Core Features — the complete `:shared:jvmTest` suite passes, including repository, use-case, and UI tests.
- [x] Verify Release Artifacts — the Windows portable image was generated and inspected for its EXE launcher and bundled runtime, then published as a complete ZIP archive. The MSI and DEB inspections are historical only.

## Publishing

The current release is Windows 11 x64 only, distributed as a portable application-image directory with an EXE launcher
and bundled runtime. Windows 10 and Linux release work remain deferred
separately. The image was built, its structure checked, startup smoke-tested, and published as a complete archive; the public download link was verified:

- [x] Run automated release checks and inspect the portable image — Gradle `check` and image generation passed, no public GitHub issues were found, and the EXE launcher is unsigned.
- [x] Smoke-test startup from the portable Windows application image.
- [x] Create and push Git release tag `v1.0.0`.
- [x] Create and publish the GitHub release.
- [x] Prepare and validate an archive of the complete portable Windows image.
- [x] Upload the archive and publish the release notes.
- [x] Verify the public download link — HTTP `200`; the complete archive is available.
- [x] Add the Windows release announcement to the README and prepare bilingual announcement copy in `releases/v1.0.0/ANNOUNCEMENT.md`; no external social-media post is claimed.

## Post-Release — Future Tasks

These post-release follow-up tasks have not yet been performed for `1.0.0`.

- [ ] Monitor Reported Issues
- [ ] Review User Feedback
- [ ] Document Known Issues
- [ ] Update Project Roadmap
- [ ] Plan the Next Release

---

# Future Development

Features that are not part of the initial release but may be considered later.

- [ ] User Authentication
- [ ] Cloud Synchronization
- [ ] Multi-Device Support
- [ ] Data Import and Export
- [ ] Advanced Reports and Analytics
- [ ] Calendar Integration
- [ ] External Service Integrations
- [ ] Collaboration Features
- [ ] Additional Languages
- [ ] Additional Platform Support

### Linux

All further Linux packaging, installation, launch, upgrade, uninstall, and distribution work is deferred to future tasks.
The completed DEB build and inspection below are historical work only and do not make Linux part of `1.0.0`.

- [x] Configure Linux Packaging — DEB target is configured.
- [x] Generate Linux Distribution — Linux x64 release DEB built with `appVersion=1.0.0` and inspected.
- [x] Select Supported Distribution — portable application image for the Windows 11 x64 `1.0.0` distribution; Windows 10 and Linux deferred. The DEB target remains historical and outside this release.
- [x] Verify Application Package — release DEB metadata, MIT copyright notice, generated icon, and Thmanyah font
  resources verified.
- [ ] Test Installation — deferred to future Linux work.
- [ ] Test Application Launch — deferred to future Linux work.
- [ ] Test Application Upgrade — deferred to future Linux work.
- [ ] Test Application Uninstallation — deferred to future Linux work.

### Windows 10

Windows 10 x64 support is outside the `1.0.0` release. Assess support separately and complete platform verification
before making a Windows 10 support commitment.

- [ ] Assess Windows 10 x64 compatibility and decide whether to support it.
- [ ] Test the portable application image, launch, and upgrade behavior on Windows 10 x64.
- [ ] Verify Windows 10-specific portable application-image and runtime behavior.

---

# Project Completion Criteria

A release can be considered ready when:

- [x] All planned release features are implemented.
- [x] Critical and high-priority tests pass — forced `:shared:jvmTest` runs passed with JDK `25` on Windows; the earlier
  Ubuntu/WSL run is historical and Linux testing is not required for this Windows-only release.
- [x] Complete final release-readiness review for the portable distribution — automated checks and startup smoke testing passed, the GitHub release and complete archive are published, the public download link was verified, and the EXE launcher is unsigned.
- [x] Windows portable image generation and structure are verified on Windows 11 x64; prior MSI installation and uninstallation checks are historical and do not verify the current portable distribution.
- [x] Windows 10 support and all Linux packaging and validation are outside `1.0.0`; Windows 10 testing remains future work.
- [x] Documentation is updated.
- [x] Release notes are prepared.
- [x] Release artifacts are published — the complete Windows portable application-image archive is attached to the [GitHub release](https://github.com/Barmajaa/MunazzimMeemAlef/releases/tag/v1.0.0).