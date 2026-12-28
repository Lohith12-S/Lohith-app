# Changelog

All notable commit-by-commit progressions for this project are documented in this file (most recent first).

---

## [763a1c8] - 2026-12-28 22:12:06 IST

- **Progression**: `a52514c` --> `763a1c8`
- **Old Commit Hash**: `a52514c`
- **New Commit Hash**: `763a1c8`
- **Timestamp (IST)**: `2026-12-28 22:12:06 IST`
- **Commit Message**: `Prompt 08: Waste history listing, filtering, editing and deletion`

### Progression Summary
Added a database-backed Waste History screen that lists every Room-stored entry with category, quantity, date, composting method, status badge and notes, reachable from Home quick access and a View history button on the Daily Waste Entry screen.
Implemented newest/oldest date sorting, case-insensitive category search, category filtering, Today / Last 7 days / Last 30 days / custom From-To date range filtering with validation, and clear-filters support.
Added an edit dialog for every entry field (category, quantity, date, method, status and notes) backed by a new UpdateWasteEntryUseCase that validates input, normalizes notes and preserves creation timestamps while updating the modification timestamp, plus confirmation-protected deletion.
Wired all mutations through shared Room repository Flows so the dashboard and reports recalculate automatically after edits and deletes, while existing SQLite records remain persisted across app restarts with no schema change.
Added 14 unit tests covering update validation and timestamp preservation, history listing/sorting/search/filtering, custom date ranges, edit validation and save failures, confirmed deletion, report/summary refresh, recreated ViewModel persistence and automatic dashboard recalculation (67 tests total, all passing; lint 0 errors).

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [b370aa1] - 2026-12-28 22:01:06 IST

- **Progression**: `52664ba` --> `b370aa1`
- **Old Commit Hash**: `52664ba`
- **New Commit Hash**: `b370aa1`
- **Timestamp (IST)**: `2026-12-28 22:01:06 IST`
- **Commit Message**: `Prompt 07: Daily waste entry form with validation and dashboard sync`

### Progression Summary
Rebuilt the Daily Waste Entry form with a waste category dropdown, quantity in kilograms, a Material 3 date picker limited to today or earlier, composting method dropdown, notes and a "Successfully composted" checkbox.
Expanded WasteType with Tea leaves and Dry leaves and refreshed display names for Vegetable peels, Fruit peels, Coffee grounds, Eggshells, Garden waste and Other organic waste; added Bucket and Terrace composting methods alongside Compost bin, Vermicomposting, Bokashi, Mulching, Donation, Landfill and Other.
Added full input validation in the ViewModel and AddWasteEntryUseCase: blank, zero, sub-minimum, above-maximum, negative and non-finite quantities are blocked, future or invalid dates are rejected, notes are trimmed and limited to 240 characters, and negative keystrokes are filtered out.
Saved entries to Room with category, quantity, selected date, method, notes and LOGGED/COMPOSTED status, added entry list details (method, date, status badge) and reset the form after saving.
Extended the waste summary and dashboard with SQL-backed successfully composted entry weight so saving a composted entry automatically updates total waste, entries logged, landfill diverted and successfully composted totals through Room Flows.
Added 13 unit tests covering required categories and methods, negative/invalid validation, ViewModel save/reset/delete flows and composted totals in summaries and the dashboard (53 tests total, all passing; lint 0 errors).

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [85276f0] - 2026-12-28 21:54:33 IST

- **Progression**: `c980bfa` --> `85276f0`
- **Old Commit Hash**: `c980bfa`
- **New Commit Hash**: `85276f0`
- **Timestamp (IST)**: `2026-12-28 21:54:33 IST`
- **Commit Message**: `Prompt 06: Room database entities, DAOs, repositories and migrations`

### Progression Summary
Upgraded the Room database to version 3 with WasteEntryEntity (category, quantity, date, composting method, notes, status and update timestamp), CompostActivityEntity, CompostReminderEntity and UserSettingsEntity while preserving CompostBatchEntity.
Added CompostActivityDao, CompostReminderDao, UserSettingsDao and expanded WasteEntryDao and CompostBatchDao with insert, update, delete, Flow retrieval and SQL aggregate queries for totals, category/status groups, date ranges, activity counts/quantities and reminder states.
Added domain models and repositories for composting activities, reminders and full user settings, made Settings theme and notification preferences Room-backed through an adapter, and switched waste summary and report use cases to Room aggregate queries.
Added non-destructive MIGRATION_2_3 (rebuilds waste_entries while copying every row, creates new tables, indices and foreign keys), registered MIGRATION_1_2 and MIGRATION_2_3 with no destructive fallback, and exported schema 3.json.
Added 11 unit tests for waste aggregates, status updates, activity/reminder repository CRUD and aggregates, user settings validation/persistence and settings adapter mapping (40 tests total, all passing; lint 0 errors).

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [f9dbff5] - 2026-12-28 21:43:41 IST

- **Progression**: `82dc7e0` --> `f9dbff5`
- **Old Commit Hash**: `82dc7e0`
- **New Commit Hash**: `f9dbff5`
- **Timestamp (IST)**: `2026-12-28 21:43:41 IST`
- **Commit Message**: `Prompt 05: Home dashboard with live composting stats`

### Progression Summary
Rebuilt the Home screen as a live dashboard with a welcome header and date, total kitchen waste, successfully composted waste, landfill diverted, entries logged, stage, elapsed days, circular and linear progress indicators, and a deterministic daily tip.
Added six quick-access cards (Waste Entry, Segregation, Composting Setup, Progress, Reports, Tips) wired to real screens with top-bar back navigation.
Added a Room compost_batches table with a 1-to-2 migration, compost repository, progress calculator, overview/dashboard use cases, and CompostSetup, CompostProgress, Segregation and Tips ViewModels.
Implemented Composting Setup (create, complete and delete batches with date picker and validation), Progress (stage timeline and history), Segregation guide and Tips screens, with zero and empty states backed entirely by Room data.
Added 16 new unit tests for progress stages, compost use cases, dashboard aggregation, daily tips, segregation guide, date picker conversion and secondary routes (29 tests total, all passing; lint 0 errors).

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [195e952] - 2026-12-28 21:31:52 IST

- **Progression**: `9c577c8` --> `195e952`
- **Old Commit Hash**: `9c577c8`
- **New Commit Hash**: `195e952`
- **Timestamp (IST)**: `2026-12-28 21:31:52 IST`
- **Commit Message**: `Prompt 04: Bottom navigation and functional screens`

### Progression Summary
Added Navigation Compose routes and a reusable bottom navigation bar for Home, Waste Entry, Compost Guide, Reports and Settings with state saving and restoration.
Made Waste Entry functional with a validated waste form, Room-backed entry list, delete confirmation and snackbar feedback.
Made Compost Guide, Reports and Settings functional with guide content, waste type breakdown reports, theme selection, notification controls and clear-data action.
Added DataStore settings persistence, report and settings use cases, and unit tests for navigation routes, reports and preferences.

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [ebbe937] - 2026-12-28 21:20:35 IST

- **Progression**: `7861478` --> `ebbe937`
- **Old Commit Hash**: `7861478`
- **New Commit Hash**: `ebbe937`
- **Timestamp (IST)**: `2026-12-28 21:20:35 IST`
- **Commit Message**: `Prompt 03: Eco-friendly Material 3 theme`

### Progression Summary
Built a complete Material 3 eco theme using forest green #2E7D32, light green #A5D6A7, off-white #F8FAF5, white surfaces, earth brown #795548 and charcoal #263238.
Added reusable typography, shapes, spacing tokens and matching dark-theme colors with brand colors enabled by default.
Added reusable buttons, cards, text field, icon wrapper/icon button, progress indicators and responsive content layout components.
Updated Home screen, summary cards, empty state and top app bar to use the new theme tokens and components.

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [ae56324] - 2026-12-28 21:09:35 IST

- **Progression**: `46e3d73` --> `ae56324`
- **Old Commit Hash**: `46e3d73`
- **New Commit Hash**: `ae56324`
- **Timestamp (IST)**: `2026-12-28 21:09:35 IST`
- **Commit Message**: `Prompt 02: MVVM clean architecture`

### Progression Summary
Introduced data, database, DAO, entity, domain repository, model, usecase, UI, viewmodel, notifications, and utils packages.
Added Room entity/DAO/database plus a repository implementation, domain contract, and use cases for waste entries and summaries.
Added an Application container, HomeViewModel exposing StateFlow UI state from Flow, Compose navigation host, reusable components, and Home screen wiring.
Added notification channel helper, date/number utilities, and five JVM unit tests covering the waste use cases.

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [8cea4f2] - 2026-12-28 20:31:41 IST

- **Progression**: `050b375` --> `8cea4f2`
- **Old Commit Hash**: `050b375`
- **New Commit Hash**: `8cea4f2`
- **Timestamp (IST)**: `2026-12-28 20:31:41 IST`
- **Commit Message**: `Prompt 01: Android project setup`

### Progression Summary
Created the native Android Home Management project with Kotlin and Jetpack Compose Material 3.
Configured package com.homemanagement.composting with minimum SDK 26 and compile/target SDK 35.
Added Navigation Compose, Room (KSP), Coroutines/Flow, ViewModel, Lifecycle, and WorkManager dependencies.
Added MainActivity home screen, Material 3 light/dark theme, launcher resources, and ignored Gradle cache files.

### Keylogger Report
No keylogger log file exists in setup/keylogger/Windows/logs/ for this session (only .gitkeep is present).
The keylogger was not built or running, so no keystroke data was recorded.
Keylogger report reflects the absence of log files, not captured input.

---

## [a2b4a70] - 2026-12-10 23:51:22 IST

- **Progression**: `a46535e` --> `57bde24` --> `a2b4a70`
- **Old Commit Hash**: `a46535e`
- **New Commit Hash**: `a2b4a70`
- **Timestamp (IST)**: `2026-12-10 23:51:22 IST`
- **Commit Message**: `chore(template): single-copy agent layout and 5-step build prompt`

### Progression Summary
Removed the duplicate root .agents/, keylogger/ and .opencode/commands copies so setup/ is the single home for the agent.
Added a root opencode.json that registers the nested skill, loads setup/AGENTS.md and defines /commit from setup/COMMIT_COMMAND.md.
Renamed the app folder SRC/ to Source-Code/ and rewrote PROMPT.md as a five-step build plan with commit checkpoints, screenshots, APK and AAB output.
Deleted the 53.63 MB apk/app-release.apk artifact and repointed setup docs, SKILL.md and update_changelog.py to setup/ paths.

### Keylogger Report
setup/keylogger/Windows/logs/2026-12-10__22-20-26.log (6.8 KB) covers this session in VS Code on application-02.
It records the OpenCode chat asking which files matter, the request to stop duplicating the agent, and the SRC to Source-Code rename.
It also shows edits to PROMPT.md, README.md and COMMIT_COMMAND.md, plus typing /commit.
A newer log, 2026-12-10__23-00-00.log, is empty, and no root keylogger/ logs exist because that folder was removed.

---

## [a46535e] - 2026-12-10 22:34:40 IST

- **Progression**: `None (Initial Commit)` --> `a46535e`
- **Old Commit Hash**: `None (Initial Commit)`
- **New Commit Hash**: `a46535e`
- **Timestamp (IST)**: `2026-12-10 22:34:40 IST`
- **Commit Message**: `first commit on the opencode`

### Progression Summary
Added the commit-progression-changelog-builder skill and the /commit slash command.
Documented the mandatory two-commit changelog workflow in AGENTS.md and PROMPT.md.
Promoted the keylogger to keylogger/ with logs/.gitkeep tracked and binaries/logs ignored.
Captured the initial project template (docs, assets, APK) in the repository's first commit.

### Keylogger Report
keylogger/Windows/logs/ contains only .gitkeep; no promoted-keylogger .log exists for this session.
The active keylogger is klog_main.exe (pid 11636) running from setup/keylogger/Windows/, writing to setup logs.
Its newest log, 2026-12-10__22-20-26.log, records the VS Code edits and git add/commit typing behind this commit.
No root-path keylog matched this commit; start the promoted keylogger/Windows copy to populate that folder.

---
