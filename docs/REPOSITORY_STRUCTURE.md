# Repository Structure & Maintenance Guide

**Repository:** `casanovad112233-coder/C-GPT-LITE`  
**Working branch:** `audit/fix`  
**Last audited:** 2026-12-18  
**Purpose:** Keep the source tree understandable, safe to edit, testable, and easy to hand off between developers and AI coding agents.

## 1. Root layout

```text
C-GPT-LITE/
├── .github/
│   └── workflows/
│       ├── android-ci.yml
│       └── backend-ci.yml
├── android/
│   └── app/
│       ├── build.gradle.kts
│       └── src/
│           ├── main/
│           │   ├── AndroidManifest.xml
│           │   ├── java/com/cgptlite/app/
│           │   │   ├── MainActivity.kt
│           │   │   ├── AppNavigation.kt
│           │   │   ├── CgptLiteTheme.kt
│           │   │   ├── data/
│           │   │   │   ├── WorkspaceRepository.kt
│           │   │   │   └── local/LocalWorkspaceDatabase.kt
│           │   │   ├── home/
│           │   │   │   ├── HomeScreen.kt
│           │   │   │   ├── HomeViewModel.kt
│           │   │   │   └── WorkspaceModels.kt
│           │   │   ├── settings/
│           │   │   │   ├── ControlScreens.kt
│           │   │   │   └── ProviderPreferenceStore.kt
│           │   │   └── workspace/
│           │   │       ├── WorkspaceScreens.kt
│           │   │       └── WorkspaceViewModel.kt
│           │   └── res/values/styles.xml
│           ├── test/java/com/cgptlite/app/home/
│           │   └── HomeTaskValidationTest.kt
│           └── androidTest/java/com/cgptlite/app/
│               ├── LocalDatabaseMigrationTest.kt
│               └── MainNavigationTest.kt
├── backend/
│   ├── cgpt_api/
│   │   ├── __init__.py
│   │   └── main.py
│   ├── tests/test_api.py
│   ├── requirements.txt
│   └── requirements-dev.txt
├── docs/
│   ├── ANDROID_LOCAL_WORKFLOWS.md
│   ├── ARCHITECTURE.md
│   ├── FINAL_ACCEPTANCE_AND_REMEDIATION.md
│   ├── INDEPENDENT_THEME_AND_DEVICE_EXPERIENCE.md
│   ├── MASTER_AUDIT_AND_APP_TREE.md
│   ├── PRODUCT_STRATEGY.md
│   ├── REPOSITORY_STRUCTURE.md
│   └── SESSION_HANDOFF.md
├── .gitignore
├── AGENTS.md
├── README.md
├── build.gradle.kts
├── gradle.properties
└── settings.gradle.kts
```

This is the audited source layout, not a promise that every planned product module exists. Update this tree whenever files or module boundaries change.

## 2. Module ownership

| Area | Owns | Must not own |
|---|---|---|
| `MainActivity.kt` | Android lifecycle host | Feature logic, navigation policy, data access |
| `AppNavigation.kt` | Top-level destination selection and screen wiring | Business rules or SQL |
| `home/` | Home presentation and task workflow state | Direct SQLite schema management |
| `workspace/` | R&D and Knowledge presentation/workflow state | Direct SQL or provider secrets |
| `settings/` | Settings/AI Hub presentation and local preferences | Provider network calls or plaintext secrets |
| `data/` | Repository contracts and data coordination | Compose UI |
| `data/local/` | Local database schema, migrations, queries | UI state and navigation |
| `backend/cgpt_api/` | HTTP API and server-side prototype logic | Android UI |
| `docs/` | Human/agent-readable design, audit, operations, handoff | Runtime application code |

As the product grows, introduce domain/use-case and remote/data-source packages only when there is real behavior to own. Avoid speculative empty packages and premature micro-modules.

## 3. File placement rules

- One clear responsibility per source file; split files when ownership or change cadence diverges.
- Keep Compose screens in their feature package; keep reusable design-system components in a dedicated UI/design-system package once at least two features genuinely share them.
- Keep models/contracts separate from screen implementation when they are shared or independently tested.
- Keep database schema and migrations in the local data layer. Every schema version change needs migration and preservation tests.
- Keep provider adapters, auth, network clients, and credential handling out of Compose screens.
- Keep tests parallel to production package structure where practical.
- Put CI workflows only in `.github/workflows/`.
- Put architecture decisions, feature specifications, audits, and handoffs in `docs/`; avoid creating multiple competing copies of the same status register.

## 4. Keep / do not commit

### Keep
- Source code and Android manifest/resources.
- Build scripts, version catalogs when introduced, Gradle Wrapper once authentically generated.
- Dependency manifests/lock files where applicable.
- Unit, instrumentation, integration, security, and regression tests.
- CI workflows and repository instructions.
- Current architecture, product decisions, acceptance criteria, audit findings, and session handoff documents.

### Never commit
- `.gradle/`, `.idea/`, `**/build/`, generated APK/AAB/test reports.
- `local.properties`, machine-specific IDE files, temporary logs, caches, Python virtual environments, `__pycache__/`, `.pytest_cache/`.
- Local databases and user exports (unless a synthetic fixture is deliberately created and reviewed).
- `.env`, signing keys, keystores, credentials, API tokens, private certificates, or secrets in any form.

The current `.gitignore` already excludes the main local build, IDE, database, Python cache, environment, and signing-key patterns. Extend it when a new tool introduces generated files; do not add broad ignore rules that hide source or required configuration.

## 5. Deletion policy

A tracked file is not "unnecessary" merely because it is old, short, duplicated in appearance, or not currently imported by one source file.

Before deleting or moving any tracked file:

1. Search source, build scripts, CI, docs, links, reflection/resource references, and tests for references.
2. Inspect Git history and determine whether the file records a product decision or migration.
3. Confirm no build, runtime, release, onboarding, recovery, or audit workflow depends on it.
4. If documentation is superseded, add a clear replacement pointer before removal.
5. Prefer archive/history or consolidation over irreversible loss of useful context.
6. Make the change on a working branch, run affected tests, and record the finding and reason.

**Audit result (2026-12-18):** no obvious generated build outputs, local machine files, secrets, APKs, or cache directories were present in the audited tracked tree. No tracked files were deleted in this cleanup pass. Existing documentation files contain architecture decisions, product requirements, acceptance gates, audit history, and handoff context; deleting them without a full content migration would lose important project knowledge.

## 6. Reproducible development entry points

### Backend
```bash
cd backend
python -m venv .venv
. .venv/bin/activate
pip install -r requirements-dev.txt
PYTHONPATH=. pytest -q
```

### Android
The current Android workflow installs Gradle 9.6.0 directly. A Gradle Wrapper is absent from the audited tree. Add the authentic wrapper (scripts, wrapper JAR, properties, pinned distribution and checksum) and verify a clean checkout before documenting `./gradlew` as the supported local command.

### CI
- Android: `.github/workflows/android-ci.yml`
- Backend: `.github/workflows/backend-ci.yml`

Always evaluate CI for the exact commit under review. A previous commit's green check is not evidence for the current head.

## 7. Current known structural gaps

- Gradle Wrapper is missing, reducing clean-checkout reproducibility.
- No root-level `CONTRIBUTING.md` or issue/PR templates currently exist; add them when contributor workflow is ready.
- Android code is feature-organized but still small; do not create empty packages for every future subsystem.
- Theme implementation is currently a single fixed Material 3 dark color scheme; independent theme selection is specified but not implemented.
- Backend is a prototype with shared-token authentication and no tenant isolation; keep it private/non-production.
- Railway account discovery returned no accessible projects in this session; no Railway project/service was modified or deployed.

## 8. Change checklist

- [ ] Finding ID, evidence, root cause and acceptance criteria recorded.
- [ ] Correct package/file ownership selected.
- [ ] Existing data/API behavior preserved or migration documented.
- [ ] Tests added/updated and actually run.
- [ ] Android emulator/device tests run when applicable.
- [ ] Recovery/rollback behavior checked where applicable.
- [ ] README, architecture, audit and handoff updated as needed.
- [ ] Changed files read back from GitHub.
- [ ] Commit and PR head verified.
- [ ] No merge, production deployment, or destructive action without explicit approval.
