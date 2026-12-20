# C-GPT-LITE — AI request-bound remediation

**Review branch:** `fix/ai-request-bounds-v0.2.1`  
**Parent:** provider adapter branch `feat/deepseek-zai-provider-adapters` at `0230ebafee5b6786843061b55d8e7b4c93bb9325`  
**Scope:** Android client-side request limits and bounded response reading.

## Findings

### F-055 — Knowledge context could exceed the backend aggregate limit

**Evidence:** the backend accepts at most five Knowledge items, 4,000 characters per item, and 12,000 aggregate title-plus-content characters. The Android client previously applied only the five-item count and could send up to approximately 20,000 content characters. A valid local note selection could therefore be rejected by the backend with HTTP 422.

**Correction:** `AiRequestBounds.knowledge` now applies the backend's item, title, count and aggregate limits before serialization. It truncates only the outbound context copy; saved local notes are not modified. The conversation UI now lists the bounded note set actually sent, not the larger pre-bounded retrieval set.

### F-056 — Conversation history could exceed the backend aggregate limit

**Evidence:** the backend accepts up to 32 messages and 48,000 aggregate message characters. The Android client retained up to 30 previous turns plus the current prompt, but did not bound their combined length. A long session could therefore be rejected even when every individual message met the 16,000-character limit.

**Correction:** `AiRequestBounds.messages` keeps the newest contiguous turns within all backend limits and preserves the current prompt. It does not alter saved notes or rewrite the user's stored session content.

### F-057 — Response size was checked only after unbounded allocation

**Evidence:** the Android client previously called `readText()` and checked the 1,000,000-character limit after the complete response had already been allocated.

**Correction:** the client now reads incrementally and stops once the configured response limit is exceeded.

### F-058 — Repository agent instructions described a stale implementation boundary

**Evidence:** `AGENTS.md` still said AI Hub had no provider connection and described only local task workflows, although the current provider branch includes a backend-backed chat panel and three server-side provider adapters. It also named an old remediation branch as the current branch.

**Correction:** the repository instructions now describe the current feature boundary and remove the stale branch-specific instruction. They explicitly retain the shared-token/no-tenant security warning and distinguish workflow state from actual BOT execution.

## Changed files

- `AGENTS.md`
- `android/app/src/main/java/com/cgptlite/app/ai/AiChatClient.kt`
- `android/app/src/main/java/com/cgptlite/app/ai/AiConversationViewModel.kt`
- `android/app/src/test/java/com/cgptlite/app/ai/AiRequestBoundsTest.kt`

## Verification

- **PARTIALLY VERIFIED:** an isolated Kotlin/JVM compile and executable smoke checks passed for the request-bound and bounded-response helper logic. This is not a Gradle project build and does not execute the four JUnit regression tests.
- **IMPLEMENTED / NOT TESTED:** the fixes and four JVM regression tests are committed to this review branch.
- **NOT RUN:** full Android compilation, JUnit tests, lint, emulator instrumentation and physical-device QA. GitHub Actions jobs on the parent provider branch failed before any steps were exposed; the current failure cause is unknown.
- **NOT CLAIMED:** live provider connectivity, production readiness, multi-user backend security or BOT execution.

## Next acceptance commands

From the `android/` directory:

```bash
./gradlew :app:testDebugUnitTest
./gradlew :app:lintDebug :app:assembleDebug
./gradlew :app:connectedDebugAndroidTest
```

Keep this work on a review branch. Do not merge to `main`, deploy the shared-token backend, or publish an APK until the required build, security and device gates pass.
