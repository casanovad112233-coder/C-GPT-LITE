# Android local workflows and data contract

**Status:** implementation added; GitHub CI and device verification pending.  
**Branch:** `audit/fix`

## Implemented local workflows

| Tab | User action | Persisted data | Honest limitation |
|---|---|---|---|
| Home | Create, complete, refresh and confirmed-delete a task | `home_tasks` | Not an AI chat; no model request is sent |
| AI Hub | Choose a preferred provider | App-private SharedPreferences | Preference only; no adapter, API key or connection |
| R&D | Create and delete a research mission plan | `research_missions` | Status is `PLANNED`; no BOT execution, scheduling or backend submission |
| Knowledge | Create and delete a note | `knowledge_notes` | Local notes only; no cloud indexing, RAG or source verification |
| Settings | Inspect storage/privacy/network status and export local data to a user-selected JSON file | Versioned JSON snapshot of tasks, research plans and notes | Import/restore, account, sync and remote connection are not implemented |

## Local database

- Database file: `cgpt_home.db`
- Engine: Android SQLiteOpenHelper (app-private storage).
- Schema version: 2.
- Version 1 table `home_tasks` is retained as-is.
- Version 2 adds `research_missions` and `knowledge_notes`.
- Upgrade is additive and uses `CREATE TABLE IF NOT EXISTS`; it does not drop/recreate the existing task table.
- Database calls are routed through `WorkspaceRepository` and run on `Dispatchers.IO`.
- ViewModels expose StateFlow state for loading, saving, error and notice feedback.

SQLite is intentionally retained for this migration because the current app already has user task data in `cgpt_home.db`. Replacing it with Room before a migration test would add risk without immediate user value. Room can be introduced later with an explicit, tested migration from this schema.

## Recovery and offline behavior

- Local task, mission-plan and note operations do not require network access.
- Loading and empty states are rendered per local workflow.
- Read failures show a retry action.
- Write failures retain the current in-memory list and show an error; existing records are not deliberately cleared.
- Drafts are cleared only after a successful local write; failed writes keep the user's input available for retry. The app does not currently have a remote service, so there is no misleading "online" indicator or fake offline-to-online retry.
- Do not uninstall or clear app storage while relying on these records. Export/restore is not implemented.

## Automated test coverage added

- JVM unit tests: Home task title validation (4 cases).
- Android instrumentation: all five navigation destinations.
- Android instrumentation: Home task capture.
- Android instrumentation: R&D mission creation.
- Android instrumentation: Knowledge note creation.
- Android instrumentation: provider preference selection.
- Android instrumentation: v1→v2 SQLite migration retains a pre-existing Home task and creates the new tables.
- CI runs `assembleDebug`, `testDebugUnitTest`, and `connectedDebugAndroidTest` on an API 35 emulator.

## Remaining release gates

1. Confirm Android CI build, unit tests and emulator tests all pass.
2. Run on a physical Android phone; inspect keyboard, scrolling, font scaling, navigation and lifecycle.
3. Add automated ViewModel error/retry tests and database restart/reopen tests.
4. Implement and test JSON import/restore with conflict preview before advertising the local store as fully recoverable.
5. Implement real AI chat only after a secure provider connection path exists.
6. Keep backend/BOT execution disabled until authentication, ownership, permissions and audit are implemented.
