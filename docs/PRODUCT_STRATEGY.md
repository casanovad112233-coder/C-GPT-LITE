# C~GPT-LITE — Product Strategy & Market Review

**Status:** Proposed product direction; not a claim that the features below are implemented.  
**Review date:** 2026-12-18  
**Product principle:** Commercially useful, technically trustworthy. Never trade correctness, privacy, safety, or reliability for feature count.

## 1. Product thesis

C~GPT-LITE should not compete as another generic chatbot or a thin wrapper around several model APIs.

**Positioning:** A trustworthy AI workbench for people who need to ask, research, compare, create, remember, and complete work—with control over sources, model choice, data, permissions, and cost.

The differentiated loop is:

1. **Ask** — text, voice, image, file, or a reusable task template.
2. **Choose** — select a provider/model or let a transparent router recommend one.
3. **Work** — quick answer, deep research, document analysis, creation, or an approved workflow.
4. **Verify** — citations, source excerpts, uncertainty, and model disagreement.
5. **Keep** — save selected results to user-controlled memory/knowledge.
6. **Act** — execute only allowlisted actions, with approval gates and an audit trail.

The current product motto remains **Reason → Execute → Audit**. The user should see a concise rationale/plan, execution status, evidence, and outcome—not hidden chain-of-thought.

## 2. What market evidence suggests

These sources are directional, not universal truth. Most quantitative consumer studies below are U.S.-based; they must not be treated as Bangladesh demand estimates.

- Menlo Ventures' 2026 survey of 5,067 U.S. adults found AI use crossing majority penetration in writing, coding, assignments, image creation, presentations, and game creation. Research, learning, and everyday work are also meaningful use cases. Source: https://menlovc.com/perspective/2026-the-state-of-consumer-ai/
- ACSI's 2026 U.S. survey reports common use for research/information/general questions (56%), advice/recommendations (45%), writing, and document summarization. Source: https://theacsi.com/wp-content/uploads/2026/04/AI-Survey-Report_ACSI_2026.pdf
- a16z's 2026 consumer AI analysis highlights a gap between broad adoption and daily habit; the highest spenders over-index toward coding, productivity, creative tools, and getting work done. This suggests a focused prosumer product is more commercially credible than promising everything to everyone. Source: https://a16z.com/100-gen-ai-apps-7/
- TELUS Digital's 2025 survey reported convenience, speed, and better user experience as reasons people replace some app tasks with AI assistants. This reinforces low-friction capture and task completion. Source: https://www.telusdigital.com/about/newsroom/telus-digital-survey-finds-ai-assistants-emerging-as-rival-to-traditional-apps
- RevenueCat's 2026 analysis of 3,519 AI apps found stronger monetization per payer but faster churn on average; higher-retention products focus on sustained value and may combine subscriptions with consumable usage. Source: https://www.revenuecat.com/blog/growth/ai-app-retention-study
- Android's official quality guidance emphasizes core value, UX, technical quality, privacy/security, adaptive layouts, startup responsiveness, frame performance, and minimum permissions. Source: https://developer.android.com/docs/quality-guidelines/core-app-quality

### Product implications

1. Make everyday useful tasks obvious: ask a question, summarize a file, draft/edit, translate, research a topic, compare options, analyze data.
2. Make multimodal input discoverable: voice, camera/image, and document upload should live near the composer, but each permission is requested only when needed.
3. Make deep research a deliberate mode, not the default for every prompt. It should return a source-backed report, not a long unverified answer.
4. Make trust visible: evidence links, source snippets, uncertainty labels, model/version, and a clear distinction between verified facts and inference.
5. Create repeat-use value through projects, saved sources, user-approved memory, reusable workflows, and resumable tasks.
6. Keep the first-run experience simple. Advanced agent controls belong behind progressive disclosure.
7. Treat cost and latency as user-facing product quality: show estimated/actual usage where provider data permits; never invent token or currency costs.

## 3. Recommended target users

### Primary: practical power users / prosumers
People who regularly research, write, study, code, analyze documents, build content, or manage complex work. They value model choice, file handling, source-backed answers, reusable context, and reliable execution.

### Secondary: everyday AI users
People who need fast answers, translation, voice input, rewriting, recommendations, and help understanding images/documents. They need a clean default mode and should not be forced to understand agents or model routing.

### Later: teams and organizations
Shared workspaces, role-based access, policy controls, shared knowledge, audit exports, admin billing, and enterprise deployment. Do not build this before single-user isolation and security are proven.

## 4. Feature portfolio

### P0 — Required for a credible first release

- A fast, polished chat workspace with conversation history, rename, search, delete/export, copy/share, regenerate, stop generation, and retry.
- Composer supports text first, with optional voice, image, and file attachments.
- Clear model/provider selector and a small set of task presets: Quick Answer, Research, Write/Edit, Explain, Compare, Analyze File.
- Streaming response UI with cancellation, retry, offline/error states, and visible provider status.
- Source/citation rendering for research and document-grounded responses; clearly label unsupported claims.
- User-controlled project context and memory: inspect, edit, disable, export, and delete; never silently promote uncertain claims into durable memory.
- Local persistence for drafts, conversation metadata, saved outputs, and offline reading.
- Privacy dashboard: what is local, what is sent to a provider, retention controls, and cloud consent.
- Usage transparency: provider, model, estimated/actual cost when available, and user-configurable spend limits.
- Accessibility: scalable text, semantic labels, sufficient contrast, keyboard/switch support, and localization.
- A real onboarding path: try a demo without keys, explain BYOK vs hosted service, connect one provider, and complete one successful task.

### P1 — Differentiators after P0 is stable

- Deep Research: source discovery, deduplication, evidence extraction, claim-to-source mapping, contradiction detection, and export to Markdown/PDF.
- Compare Models: send the same prompt to selected models, normalize outputs, show differences and citations; user chooses what to keep.
- Document workspace: PDF/text/CSV ingestion, summaries, question-answering with page/row citations, and source library.
- Project spaces with scoped context and user-controlled memory.
- Task automation with schedules, pause/resume, run history, explicit approval gates, and audit logs.
- Knowledge graph as an inspectable navigation layer over saved sources and entities—not a magical hidden memory.
- Prompt/workflow templates that users can edit and share.
- Optional local model adapter after device capability detection and benchmarking.

### P2 — Only after product/market evidence

- Cross-agent research teams and specialist bots.
- Team collaboration and shared knowledge.
- Browser/desktop automation and external integrations.
- Advanced agent builder and user-defined tool plugins.
- Fine-tuning pipelines for eligible models and curated datasets.
- Community template gallery, with moderation, provenance, and safe import controls.

### Explicit non-goals for early releases

- No unrestricted autonomous computer/shell access.
- No claim that the app can run powerful local models on every Android phone.
- No unlimited-cost AI plan without provider cost controls.
- No social feed or gamification that distracts from useful work.
- No ads inside private conversations or influence over model answers.
- No automatic creation of new bots; this remains an unresolved product decision.

## 5. Five-tab information architecture

Keep the agreed five top-level destinations, but make each purposeful:

1. **Home** — continue recent work, quick actions, projects, pinned tasks, and service/usage status.
2. **AI Hub** — model/provider connections, model comparison, capability/price/latency information, routing preferences.
3. **R&D** — Quick Research, Deep Research, mission queue, agent runs, schedules, approvals, execution audit.
4. **Knowledge** — projects, files, sources, saved answers, memory controls, graph, exports.
5. **Settings** — account, privacy, permissions, local/cloud mode, provider credentials, usage/budget, accessibility, diagnostics.

The primary chat composer should be reachable from Home and remain the dominant everyday interaction. Do not make users navigate to AI Hub before they can ask a question.

## 6. Commercial model

Start with two clear routes:

- **Bring Your Own Key (BYOK):** user connects their own provider credentials; C~GPT-LITE charges for premium workspace features, not hidden model markup. Clearly explain that provider billing remains separate.
- **Hosted credits:** optional prepaid/consumable usage for users who do not want to manage API keys. Show model, unit, estimated cost, and confirmation before expensive operations.

Possible tiers to validate—not final prices:
- **Free:** local workspace, limited hosted trial credits, basic models where commercially feasible, limited saved projects.
- **Plus:** more projects, higher limits, deep research allowance, file workflows, compare models, advanced export.
- **Pro:** higher usage, premium models, automation, advanced research, local/cloud routing and richer audit.
- **Team:** later, only after organization-level isolation, RBAC, billing, and admin controls exist.

Do not promise unlimited generations. Set per-model cost ceilings, user budgets, rate limits, abuse controls, and transparent usage history. Do not introduce a paywall before the user experiences a successful core task.

## 7. Trust, safety, and quality requirements

- Keep provider secrets out of the APK, source control, logs, analytics, and crash reports. Use backend secret management for hosted mode; if BYOK is later supported, use Android Keystore-backed encryption and disclose the local threat model.
- Separate authentication, authorization, user/tenant ownership, and provider credentials. A single shared bearer token is prototype-only and is not acceptable for a public multi-user service.
- Treat web pages, files, retrieved content, and model outputs as untrusted input. Tool permissions must be enforced by code outside model prompts.
- Every consequential external action requires a preview and explicit user approval. Support cancel, timeout, retry, idempotency, and audit.
- Add pagination, quotas, rate limits, request size limits, retention/deletion, backups, and database migration strategy before public backend exposure.
- Use a local source of truth for saved data and resilient network synchronization. Offline mode should at least read saved content and preserve drafts.
- Use layered Android architecture, repositories, ViewModels/StateFlow, dependency injection, structured concurrency, and testable provider interfaces.
- Test unit, repository, API contract, Compose UI/navigation, integration, accessibility, startup, rendering, memory, battery, and network-loss behavior.
- Keep a release gate: no release if critical security findings, data-loss bugs, crashes/ANRs, broken billing, or unverified provider costs remain.

## 8. Success metrics

Measure outcomes, not vanity feature counts:

- Activation: first successful answer/task, time-to-first-value, provider setup completion.
- Habit: weekly active users, meaningful tasks per active user, D1/D7/D30 retention.
- Quality: citation correctness, answer correction rate, task completion, retry rate, model disagreement resolution, user-reported trust.
- Reliability: crash-free users/sessions, ANR rate, startup latency, streaming failure rate, sync conflicts.
- Economics: inference cost per task, gross margin by model/tier, free-to-paid conversion, refund rate, first renewal, churn.
- Safety: blocked unauthorized actions, approval coverage, secret leakage tests, data deletion completion.

Do not optimize for time-in-app. Optimize for useful tasks completed accurately and efficiently.

## 9. Research limitations and validation plan

- U.S. consumer surveys and global app rankings do not prove what Bangladesh users will pay for.
- Before setting final prices or prioritizing localization, run a small Bangladesh-focused discovery study with students, freelancers, creators, developers, and office workers.
- Interview 12–20 target users; observe 5–8 real tasks; test three prototypes; measure successful task completion and willingness to pay.
- Compare BYOK and hosted-credit onboarding. Test low-bandwidth behavior and Bengali/English mixed-language prompts.
- Keep findings, sample sizes, dates, and raw anonymized observations so product decisions can be revisited.

## 10. Immediate implementation order

1. Release engineering: publish a downloadable debug artifact from CI; add wrapper and reproducible local build instructions; verify build on a real Android device.
2. App architecture: extract navigation/screens into modules/packages, introduce ViewModels and repository interfaces, add navigation/UI tests.
3. Core chat: provider abstraction, streaming, cancel/retry, conversation persistence, error states, model picker.
4. Trust layer: source/citation UI, project-scoped memory controls, privacy and usage display.
5. Multimodal input and document workflow.
6. Backend hardening and real user/tenant auth before any public deployment.
7. Research orchestration and agent execution only after approval/audit infrastructure is tested.

**Decision rule:** A feature enters the release only when its user value is clear, implementation is testable, data handling is documented, cost is bounded, and failure behavior is designed.
