# Contributing to C~GPT-LITE

Thank you for helping improve C~GPT-LITE. Read `AGENTS.md` and `docs/REPOSITORY_STRUCTURE.md` before making changes.

## Before editing

1. Confirm the current branch and latest PR head.
2. Read the acceptance criteria and current findings in `docs/FINAL_ACCEPTANCE_AND_REMEDIATION.md` and `docs/MASTER_AUDIT_AND_APP_TREE.md`.
3. Create or reference a finding ID for defects and fixes.
4. Check whether existing files, APIs, database records, or product decisions depend on the proposed change.

## Change scope

- Keep commits focused and easy to review.
- Preserve existing behavior and data unless a reviewed migration explicitly changes it.
- Do not introduce empty modules or speculative abstractions.
- Do not delete tracked files without reference/history checks and a documented reason.
- Never commit secrets, local databases, generated APKs, build outputs, or machine-specific configuration.
- Keep mocks and prototypes clearly distinguished from production behavior.

## Validation

Run the narrowest relevant tests first, then broader regression tests.

Backend:
```bash
cd backend
pip install -r requirements-dev.txt
PYTHONPATH=. pytest -q
```

Android:
- Use the CI workflow until the authentic Gradle Wrapper is added and verified.
- Run debug build, JVM tests and emulator instrumentation tests.
- Record physical-device checks separately; emulator CI is not device QA.

For each test, report the exact command and actual result. A test not run must be marked NOT RUN.

## Pull requests

- Explain the user problem, evidence and root cause.
- List affected modules, APIs and data schemas.
- State behavior changes and compatibility/migration impact.
- Include tests run, results, screenshots/logs where relevant, and known limitations.
- Include rollback/recovery considerations for data or infrastructure changes.
- Keep the PR Draft until all applicable acceptance gates are satisfied.
- Do not merge to `main`, deploy production, or perform destructive operations without explicit approval.

## Commit messages

Use concise, action-oriented messages, for example:
- `fix(android): preserve draft when local save fails`
- `test(backend): cover mission pagination bounds`
- `docs: update repository handoff`


## Current project-specific entry points

The standalone Android Gradle project is rooted in `android/`; the app module is `:app`. Once the authentic wrapper is committed under `android/gradle/wrapper/`, use:

```bash
cd android
./gradlew :app:assembleDebug :app:testDebugUnitTest
./gradlew :app:connectedDebugAndroidTest
```

The canonical Android workflow is `.github/workflows/android.yml`; backend CI is `.github/workflows/backend-ci.yml`.

For Termux Kotlin/JVM tooling, run `bash scripts/termux-kotlin-setup.sh` from the repository root. This does not install the Android SDK or replace emulator/desktop builds.

Current Settings supports validated local JSON backup import/restore: Merge preserves local rows and skips ID collisions; Replace requires a second confirmation and writes an app-private safety snapshot before its SQLite transaction. Do not weaken those data-safety guarantees.

**Product boundary:** provider choices in AI Hub are preferences only; R&D entries are local plans; no live provider adapter or BOT executor is available yet. The backend is a shared-token prototype and must not be exposed as a public multi-user service.
