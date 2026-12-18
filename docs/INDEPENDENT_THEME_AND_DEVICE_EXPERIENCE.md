# C~GPT-LITE — Independent Theme & Device Experience Specification

**Status:** Approved product requirement; implementation NOT_STARTED.
**Target branch:** `audit/fix`
**Scope:** Android app-wide theming, typography, thermal/performance adaptation, accessibility.
**Principle:** Visual quality must not create avoidable device load. Never promise zero heat, zero battery use, or zero memory use.

## 1. Goals

1. Theme choice is independent from application features and business logic.
2. Users can choose a palette without changing app behavior or data.
3. Theme changes apply consistently to all five tabs and future screens.
4. The app remains comfortable and responsive during long sessions.
5. Expensive visual effects and nonessential work degrade gracefully on constrained or hot devices.
6. Every claim about resource use is supported by profiling on representative Android devices.

## 2. Theme architecture

Implement a single app-level theme system based on semantic design tokens. Screens must not hardcode palette colors.

Required semantic tokens:
- background, surface, elevatedSurface, surfaceVariant
- textPrimary, textSecondary, textDisabled
- accent, accentVariant, onAccent
- success, warning, error, info
- border, divider, focus, scrim
- chatUserBubble, chatAssistantBubble, codeSurface, citationSurface

Initial palettes:
- **Crimson/Emerald Dark:** near-black surfaces; emerald as primary interaction color; red as restrained secondary/action/error accent; white/off-white text.
- **Emerald Dark:** near-black surfaces; emerald accent; neutral white text.
- **Ocean Dark:** deep blue surfaces; cyan/blue accent.
- **Light Neutral:** warm-neutral light surfaces; accessible dark text and restrained green accent.
- **System:** follow Android system light/dark preference.

The user may select a palette and optionally select System. Persist the choice in app-private preferences/DataStore. Theme state must be observable and applied at the root Compose host so navigation and all destinations update together. Theme changes must not recreate repositories, ViewModels, database instances, or lose unsaved drafts.

Use Material 3 color schemes as the base, with app semantic tokens for custom surfaces. Validate WCAG contrast targets (at least 4.5:1 for normal text and 3:1 for large text and essential non-text UI where applicable). Never rely on red/green alone to communicate status; pair color with icon/text/shape.

## 3. Typography

- Define a typography system centrally, including display, headline, title, body, label, and code styles.
- SimSun (宋体) is the requested Chinese typeface. Do not assume it is installed on every Android device.
- Before bundling SimSun, verify redistribution/licensing rights and asset provenance. If no compliant font asset is available, use a documented CJK-capable Android/system fallback and preserve user font scaling.
- Avoid loading large font assets repeatedly; initialize/cache font resources through the normal Android resource pipeline.
- Test Chinese glyph coverage, punctuation, mixed Chinese/English text, fallback behavior, font scaling, and accessibility.

## 4. Visual performance rules

- Default to static gradients and simple shapes; do not use continuous particle fields, animated backgrounds, large blurred shadows, or full-screen real-time blur.
- Keep animation short, purposeful, and event-driven. Avoid infinite transitions unless they are essential and demonstrably cheap.
- Respect system animator duration scale and provide a reduced-motion option.
- Pause or remove nonessential animations when the app is backgrounded, the screen is not visible, or Battery Saver is enabled.
- Avoid repeatedly allocating brushes, paths, bitmaps, large collections, or expensive objects during Compose recomposition. Use stable state, remember appropriately, and use lazy containers for long lists.
- Avoid unnecessary nested scrolling and overdraw. Prefer simple layered surfaces and vector icons.
- Load images asynchronously with explicit size limits; avoid retaining full-resolution images when thumbnails suffice.
- Keep caches bounded and clearable. Do not cache unbounded conversation/file/image content in memory.
- Use lifecycle-aware collection and cancel obsolete coroutines/network requests when their owner leaves composition or work is superseded.
- Do not poll thermal state continuously. Register/unregister platform thermal listeners with lifecycle where supported.

## 5. Device health adaptation

Create a small, testable DeviceExperiencePolicy that consumes platform signals and returns presentation/work policy. It must not make claims that Android cannot support.

Inputs where available:
- Android thermal status/listener (API 29+); gracefully omit thermal-aware behavior on older API levels.
- Power Saver state.
- App foreground/background lifecycle.
- User-selected performance preference (Auto / Balanced / Battery Saver).
- Device memory class and runtime memory pressure signals, used conservatively.
- Reduced-motion and accessibility settings.

Policy behavior:
- **Normal:** standard restrained transitions and normal task concurrency.
- **Warm / constrained:** reduce or disable nonessential animation, glow, blur, image prefetch and background refresh; lower concurrency.
- **Severe thermal / critical:** stop nonessential background work and decorative effects; prioritize user input and safe cancellation. Never repeatedly restart work that worsens load.
- **Battery Saver:** pause nonessential animation/prefetch and defer optional background refresh.
- **Background:** pause UI animation and cancel screen-scoped work; persist user drafts safely.
- **Low memory:** release evictable caches and avoid eager loading; preserve durable user data.

Thermal status is a device-wide signal and not a precise temperature reading. Do not display a fabricated temperature or claim that the app can prevent device heating. Android thermal APIs are advisory; behavior must be graceful when unavailable.

## 6. User controls

Settings should eventually expose:
- Theme: System, Crimson/Emerald Dark, Emerald Dark, Ocean Dark, Light Neutral.
- Performance: Auto (recommended), Balanced, Battery Saver.
- Reduced motion: System / On / Off, with accessible default behavior.
- Typography: system font scaling; optional font choice only where a properly licensed font asset exists.

Controls must persist, provide immediate feedback, and never be decorative/inert.

## 7. Performance and reliability acceptance tests

Before marking this system VERIFIED:
1. Theme unit tests validate token completeness, light/dark mapping, contrast rules, and stable persisted selection.
2. Compose UI tests verify theme changes across all five tabs, process recreation persistence, and no loss of drafts/navigation state.
3. Typography tests cover Chinese/English mixed strings, missing glyph fallback, and font scaling.
4. Device policy unit tests cover each thermal/power/lifecycle/memory input combination and unsupported API behavior.
5. Instrumentation tests verify thermal listener registration/unregistration and lifecycle cleanup where the platform allows simulation.
6. Macrobenchmark startup, frame timing/jank, navigation, scrolling, and theme switching on representative low-, mid-, and high-tier devices.
7. Profile memory before/after repeated navigation, theme switching, long lists, and background/foreground cycles; inspect retained objects and leaks.
8. Measure CPU/GPU activity, battery impact, and thermal behavior during a repeatable workload. Record device model, OS build, ambient conditions where feasible, test duration, and baseline/comparison.
9. Test Battery Saver, reduced motion, low memory pressure, backgrounding, rotation/process recreation, and app resume.
10. Retain benchmark/profile evidence and regression thresholds. A test not run is NOT_TESTED, not PASS.

## 8. Required finding-to-fix traceability

Every discovered theme/performance defect must have a finding ID, reproduction/evidence, root cause (or explicitly unconfirmed hypothesis), severity, affected files, proposed fix, tests, actual results, recovery/rollback note, and final status. Do not mark an implementation VERIFIED based on compilation or screenshots alone.

## 9. Known limits and safety

- No app can guarantee zero RAM use, zero heat, zero battery drain, or immunity from Android/vendor thermal management.
- Thermal APIs do not provide universally available precise device temperature.
- Real-device profiling is mandatory; emulator results alone do not establish physical thermal/battery behavior.
- Do not silently delete user data, change database schemas, merge PRs, or deploy production as part of this work.
- The current application baseline is an early local-first scaffold. This specification does not mean the theme or device-adaptation features have already been implemented.
