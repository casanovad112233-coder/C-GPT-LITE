# Android local workflows and data contract

**Status:** local workflow implementation is present in the remediation source; GitHub CI and device verification pending.  
**Current source baseline:** `fix/p0-completion` at `58ab7cf26fee99d3cb08c15e16f48599856f1057` (recheck before use).  
**Canonical status:** [PROJECT_HANDOFF.md](PROJECT_HANDOFF.md)

## Implemented local workflows

| Tab | User action | Persisted data | Honest limitation |
|---|---|---|---|
| Home | Create, complete, refresh and confirmed-delete a task | `home_tasks` | Not an AI chat; no model request is sent |
| AI Hub | Choose a preferred provider | App-private SharedPreferences | Preference only; no adapter, API key or connection |
| R&D | Create and delete a research mission plan | `research_missions` | Status is `PLANNED`; no BOT execution, scheduling or backend submission |
| Knowledge | Create and delete a note | `knowledge_notes` | Local notes only; no cloud indexing, RAG or source verification |
| Settings | Theme selection, storage/privacy/network status, JSON export, and validated JSON import/restore | Versioned JSON snapshot of tasks, research plans and notes | No account, cloud sync, remote connection, or cloud-data restore |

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

## Backup import/restore

Settings can import only the version-1 `cgpt-lite-local-workspace` JSON format produced by this app.

- The document picker reads at most 5 MiB; the parser also caps each collection at 10,000 rows.
- The entire JSON document is validated before any database write: format/version, field types, ID uniqueness, title/body lengths, timestamps, completion booleans, and the local `PLANNED` mission status.
- A preview displays task, research-plan and note counts before the user applies anything.
- **Merge** preserves existing rows and their IDs. Imported rows whose primary keys collide are skipped and reported; there is no silent overwrite.
- **Replace** requires a second confirmation. An app-private safety snapshot is written to `filesDir/workspace-backups` before the change. The three local workspace tables are then replaced in a single SQLite transaction; an exception rolls the transaction back.
- The restore path preserves imported IDs. It does not import provider preferences, credentials, future AI conversations, user accounts or cloud data.
- Safety snapshots remain app-private and are not automatically uploaded or exposed by the app. Users should still export an external copy before uninstalling or clearing application storage.

The merge/replace and invalid-input instrumentation test sources have been added. They remain **NOT RUN** until Android CI or a device run executes them.

## Recovery and offline behavior

- Local task, mission-plan and note operations do not require network access.
- Loading and empty states are rendered per local workflow.
- Read failures show a retry action.
- Write failures retain the current in-memory list and show an error; existing records are not deliberately cleared.
- Drafts are cleared only after a successful local write; failed writes keep the user's input available for retry. The app does not currently have a remote service, so there is no misleading "online" indicator or fake offline-to-online retry.
- Do not uninstall or clear app storage while relying on these records. Local import/restore is implemented in source, but its instrumentation and physical-device recovery behavior remain unverified; export an external copy before uninstalling or clearing app storage.

## Automated test coverage added

- JVM unit tests: Home task title validation (4 cases).
- Android instrumentation: all five navigation destinations.
- Android instrumentation: Home task capture.
- Android instrumentation: R&D mission creation.
- Android instrumentation: Knowledge note creation.
- Android instrumentation: provider preference selection.
- Android instrumentation: v1→v2 SQLite migration retains a pre-existing Home task and creates the new tables.
- Android instrumentation (added, execution pending): backup merge preserves existing rows and skips ID collisions; replace preserves imported IDs and creates a private safety backup; invalid schema does not change existing rows; duplicate IDs and oversize backups are rejected.
- Android instrumentation (added, execution pending): theme preference persists and unknown values fall back to SYSTEM.
- CI runs `assembleDebug`, `testDebugUnitTest`, and `connectedDebugAndroidTest` on an API 35 emulator.

## Remaining release gates

1. Confirm Android CI build, unit tests and emulator tests all pass.
2. Run on a physical Android phone; inspect keyboard, scrolling, font scaling, navigation and lifecycle.
3. Add automated ViewModel error/retry tests and database restart/reopen tests.
4. Execute the new JSON import/restore instrumentation suite on API 35 and at least one physical Android device; test process death/restart after a successful restore and confirm the internal safety copy can be exported for manual recovery if required.
5. Implement real AI chat only after a secure provider connection path exists.
6. Keep backend/BOT execution disabled until authentication, ownership, permissions and audit are implemented.
