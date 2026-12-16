# C~GPT-LITE — initial architecture

## Product modules
- Android client: Home, AI Hub, R&D, Knowledge, Settings.
- API backend: authenticated provider registry and persistent research-mission queue.
- Provider adapters: separate adapter per vendor; credentials remain server-side.
- Research orchestrator: planned next layer for mission scheduling, agent execution and supervision.
- Knowledge pipeline: RAG → long-term memory → knowledge graph → fine-tuning → evaluation loop → agentic workflow. Retrieval and memory do not update model weights; fine-tuning requires curated datasets and evaluation.

## Initial implementation boundary
This 0.1.0 scaffold is not a complete multi-provider chat application and does not run research bots. The provider registry returns `adapter_pending`; mission endpoints store queued missions but do not execute them. Android Settings is session-only and there is no credential entry UI.

## Security decisions
- API endpoints except `/health` require a bearer token.
- The backend refuses protected API calls when `CGPT_LITE_API_TOKEN` is unset.
- Provider API keys must be stored only on the backend, never embedded in the APK or committed to Git.
- Android secure token storage and TLS connection verification are required before enabling remote access.
- Mission text is data, not executable instructions. No shell or arbitrary tool execution is implemented.

## Build validation
Android build is not yet verified in this environment. Confirm Android Gradle Plugin, Gradle, Kotlin and SDK compatibility against current official release documentation before the first Android build.
