# JARVIS PRO 2.0 — Project Status

Last updated: 2026-11-27

## Environment limits

- Java and Gradle are present. **No Android SDK** is installed, and **no Kotlin compiler** is available.
- Package installs are disabled for this account, so Android dependencies have not been downloaded.
- No physical device was available. Microphone, accessibility, background, and boot behavior are untested.

**Nothing has been compiled, no unit test has been executed, and no APK has been built.**
The only verification run so far is `static_check.py` (see "Static checks" below).

## Build pipeline: GitHub Actions (the target)

APK builds run in GitHub Actions, not in this environment. **The build is not verified until the
workflow runs green on GitHub.** Do not treat any build as successful until its run shows a passing job
and a downloadable APK artifact.

- Workflow: `.github/workflows/android-build.yml`
  - Triggers: `push`, `pull_request`, `workflow_dispatch`.
  - Runner: `ubuntu-24.04`, Temurin JDK 17, Android SDK packages `platforms;android-35`,
    `build-tools;35.0.0`, `platform-tools`.
  - Steps: validate the wrapper jar, set up Gradle caching, `chmod +x ./gradlew`,
    `./gradlew assembleDebug --stacktrace --console=plain`, upload `jarvis-debug-apk` (14 days).
  - On failure: uploads `build-reports-on-failure` (7 days). The failing step's log is in the Actions tab.
- Gradle wrapper: Gradle 8.10.2 (AGP 8.7.3 requires Gradle 8.9 or newer).
  - `gradle/wrapper/gradle-wrapper.jar`: the official wrapper jar, taken from the Gradle 8.14.3 install in this
    environment. The wrapper-validation step in CI checks it against Gradle's published checksums.
  - `gradlew` and `gradlew.bat`: **hand-written** launchers, because no launcher template exists in this
    environment. They run the same `GradleWrapperMain` entry point. If CI rejects them, regenerate with
    `gradle wrapper --gradle-version 8.10.2` on a machine with network access and commit the output.
- `.gitignore` excludes build output, local SDK paths, and signing keys.

### Fixes made in this session

- **Kotlin Android plugin was missing from every Android module.** Without `org.jetbrains.kotlin.android`, AGP 8.7
  does not compile Kotlin sources, so every module would have failed. Added to all seven Android modules; declared
  once in the root build file.
- **Library modules had no `AndroidManifest.xml`.** AGP requires one. Added minimal manifests to `core:data`,
  `core:design-system`, and the four feature modules.
- **`koin-android` was not declared directly.** `androidContext` in `JarvisApp` comes from it. Declared in `:app`
  and in the version catalog.
- **Gradle wrapper was missing.** Added as described above.
- **First CI run failed in `android-actions/setup-android@v3`.** The action runs `sdkmanager tools` internally,
  and that package no longer exists, so the step exited 1 before Gradle ran. The wrapper-validation step passed
  on that run. Fix: removed the action and call the runner's preinstalled `$ANDROID_HOME/cmdline-tools/latest`
  sdkmanager directly to accept licenses and install the three packages. **Not yet verified by a new run.**
- **Second CI run got past the SDK step and failed in Kotlin compilation.** Gradle ran `:core:design-system:compileDebugKotlin`
  and reported three `Unresolved reference 'clip'` errors in `Components.kt`. `clip` is in
  `androidx.compose.ui.draw`, not `androidx.compose.ui`. Fixed the import. Other modules have not been compiled yet,
  because the build stops at the first failing module. **Not yet verified by a new run.**
- **Third CI run compiled `:core:design-system` and failed in `:feature:home`.** `OrbCanvas.kt` used `by` delegates on
  `State` values without importing `androidx.compose.runtime.getValue`. Added the import. Checked all other files with
  `by` delegates: they already import it. **Not yet verified by a new run.**
- **Fourth CI run compiled every library and feature module** (`core:common`, `core:data`, `core:design-system`,
  `feature:chat`, `feature:models`, `feature:home`, `feature:settings`). It then failed at `:app:compileDebugKotlin`
  because Maven Central returned HTTP 429 (Too Many Requests) while resolving
  `kotlin-serialization-compiler-plugin-embeddable:2.0.21`. This is a transient network limit, not a code error.
  The fix is to re-run the job. **Not yet verified by a new run.**
- **Fifth CI run: all library and feature modules assembled (`assembleDebug`). The only error was in `:app`.**
  `JarvisRoot.kt` called `NavDestination.hasRoute(KClass)`, which does not resolve to a typed overload in
  navigation-compose 2.8.5. Replaced it with reified `hasRoute<T>()` checks, one per top-level tab, imported from
  `androidx.navigation`. **Not yet verified by a new run.** The next run will show whether `:app` and the APK succeed.

## Build risks to check first in the CI log

1. Dependency versions (AGP 8.7.3, Kotlin 2.0.21, Compose BOM 2024.12.01, Navigation 2.8.5, Koin 4.0.2,
   DataStore 1.1.2) were chosen from memory and have not been checked against the repositories.
2. `LifecycleEventEffect` (`lifecycle-runtime-compose`) and `NavDestination.hasRoute(KClass)` (navigation-compose).
3. Compose and Material 3 signatures in `OrbCanvas.kt`, `Components.kt`, and the screens.
4. The wrapper-validation step, if the wrapper jar or launcher is rejected.

## Milestone status

| # | Milestone | Status |
|---|-----------|--------|
| 1 | Foundation: Gradle, modules, design tokens, navigation shell | Source written, **not compiled** |
| 2 | Home, Chat, Models, Settings UI | Source written, **not compiled**. Scope below. |
| 3 | Six-step onboarding and permissions | Not started |
| 4 | AI provider integrations, encrypted API keys, connection tests | Not started |
| 5 | Chat streaming against a real provider, history persistence, personality | Not started |
| 6 | Memory architecture | Not started |
| 7 | Voice Studio, speech recognition, TTS | Not started |
| 8 | Offline wake word, background listening | Not started (see note below) |
| 9 | Accessibility and phone automation | Not started |
| 10 | Task engine and routines | Not started |
| 11 | Vision and screen understanding | Not started |
| 12 | Productivity, proactive features, special modes | Not started |
| 13 | Security, testing, optimization | Not started |
| 14 | Final APK | Not started |

## Module layout

```
:app                       JarvisApp (Koin startup), MainActivity, JarvisRoot (nav + bottom bar)
:core:common               Pure Kotlin. Models and repository/system interfaces. No Android imports.
:core:data                 Implementations: in-memory chat and model repositories, DataStore preferences,
                           ConnectivityManager observer, permission checker. Koin module.
:core:design-system        Theme, colors, dimensions, reusable components, ObserveAsEvents, reduced-motion check.
:feature:home              Home screen: orb, greeting, input bar, quick actions, recent conversations. MVI.
:feature:chat              Chat screen: bubbles, streaming state, stop, copy, retry, model selector. MVI.
:feature:models            Models screen: provider cards, add-key form, primary/backup selection. MVI.
:feature:settings          Settings screen: working General/AI/Permissions rows; other sections marked. MVI.
```

Dependency rules, checked by script: features depend only on `:core:common` and `:core:design-system`.
Features never import each other or `:core:data`. Only `:app` wires implementations to interfaces.

## Milestone 2 scope: what works and what does not

### Working in source (not yet run)

- **Home:** Animated orb with state-driven colour (idle, listening, thinking, speaking, error, offline) and
  continuous rotation and breathing. Online/offline chip from real connectivity. Current model chip from the model
  repository. Nickname greeting with a Gujarati/Hinglish line. **Sending works from Home without opening Chat.**
  The orb moves to thinking when a message is sent, to speaking when tokens arrive, and to error if the reply
  fails. The input bar shows Stop while a reply is running. Recent conversations list. Quick actions open Chat or
  show which milestone adds them.
- **Chat:** Bubbles for user and assistant. Input and send. Streaming state (a partial bubble that grows as tokens
  arrive). Stop cancels generation. Copy copies the reply to the clipboard. New conversation. Model selector
  (switches the primary model). Empty, loading, and error states. The error state explains that no provider is
  connected and links to Models.
- **Models:** Provider cards for all six providers in the spec, with configured counts. Add-key form with masked
  input and show/hide. Custom provider shows a base-URL field. Configured-model list with set primary and set
  backup. Primary and backup summary.
- **Settings:** Nickname (saved to DataStore and shown on Home). Personality (saved). Routing mode Auto/Online/Offline
  (saved). Microphone and notification permission status, refreshed when the screen resumes. Button to open
  Android app settings. Connection status. Android version.

### Present but not functional yet (shown disabled, labelled with the milestone)

- Voice engine, wake word, memory, phone control, routines (Settings).
- API key storage, Save key, Test connection (Models). Keys are kept in memory only and never saved or logged.
- Voice input button (shows "Voice input arrives in Milestone 7.").
- Open app, Create note, Set reminder, Run routine, Screen understanding (quick actions; each shows its milestone).
- Routing mode has no effect until providers exist (Milestone 4).
- Personality is saved but not yet used in replies (Milestone 5).

### Spec items not yet built in Milestone 2

- **Creating accounts.** The Models add-key form cannot save. `InMemoryModelRepository` starts empty, so the
  primary and backup selectors have nothing to choose from until Milestone 4. The UI is correct but cannot be
  exercised end to end yet.
- **Test connection.** The button is present but disabled.
- **Chat:** markdown rendering and code blocks, regenerate, conversation history, search, rename, and delete.
  The spec lists these under the Chat screen. Task 2 of this milestone did not require them.
- **Settings:** each section is a row or a disabled placeholder, not a detail screen. The "Providers and models" row
  is disabled and says to use the Models tab. Making it open Models is a small follow-up.
- **Home quick actions** other than Chat are disabled until their milestones.

### Known limitations and decisions to review

- **No AI provider exists yet.** `InMemoryChatRepository.generateReply` reports `NoProviderConfigured` and never
  produces text. No fake responses are generated anywhere.
- **Conversations are in memory only** and are lost when the app process ends. Room arrives in Milestone 5.
- **Home message handling.** Home now appends and streams replies in `HomeViewModel`. Chat does the same in
  `ChatViewModel`. The duplicated streaming logic should move to one shared use case before Milestone 5 adds
  real providers, so both screens cannot drift apart.
- **Process death.** Home no longer hands messages to Chat through navigation, so a message that is still streaming
  is lost if the process is killed. Persisting in-flight message IDs comes with Room in Milestone 5.
  `ChatRoute.initialMessage` still exists but nothing in the app sets it.
- **Orb states.** Thinking, speaking, error, idle, and offline are driven by real state. Listening depends on voice
  (Milestone 7) and is not triggered yet.
- **Strings are hardcoded in Compose.** The Android Compose guidance says to use string resources. This was not done
  in Milestone 2 to keep the first pass small. Move them to `strings.xml` per feature before any localisation work.
- **Gujarati and Hinglish** appear in one greeting line only. Gujarati offline speech recognition is not claimed.
- **Light theme** is not implemented. The spec lists it as optional.
- **Reduced motion.** The orb stops its idle motion when system animations are off. The colour transition still plays.
- **Design palette.** `ui-ux-pro-max`'s design-system search suggested a red and white Swiss palette. That conflicts with
  the spec's cyan palette, so the spec palette was used. Only its general checks were applied: 4.5:1 contrast, 48dp
  touch targets, vector icons rather than emoji, visible focus, and reduced motion.
- **Permissions are declared** in `AndroidManifest.xml` (microphone, notifications, network state) so the Settings
  status can read them. Runtime requests are Milestone 3.
- **Skill references.** The `android-error-handling` skill named by `android-data-layer` is not installed, so
  `DataError`/`Result` helpers were not used. Errors are plain sealed types in `:core:common`.

## Static checks (run in this session)

`static_check.py` in the session scratchpad. Last run after the Home changes:

- 39 Kotlin files scanned. Every `com.jarvispro.*` import resolves to a declared symbol. **0 problems.**
- Feature modules import no other feature and no `:core:data`. **0 violations.**
- `:core:common` imports no `android.*` or `androidx.*`. **0 violations.**
- Every `libs.*` and `libs.plugins.*` reference in Gradle files exists in `libs.versions.toml`. **0 unknown.**
- Every module with a build file is included in `settings.gradle.kts`, and every include exists. **0 mismatches.**
- Brackets and braces balance in every Kotlin file. **0 imbalances.**
- Unused-import heuristic: 7 warnings, all false positives. They are `runtime.getValue` and `runtime.setValue`,
  which Kotlin needs for `by` delegation.

This is not compilation. It cannot detect wrong parameter names, wrong types, missing overloads, or Compose API misuse.

### Manual review in this session

Read against the interfaces and the Compose and Koin APIs they use:

- `HomeViewModel`, `ChatViewModel`, `ModelsViewModel`, `SettingsViewModel`, and the Koin modules. Signatures match
  the `:core:common` interfaces.
- `OrbCanvas` and `Components`: every `JarvisDimens` and design-system member referenced from features exists.
- Build files: each feature declares the libraries its imports need (activity-compose in `feature:models` for
  `BackHandler`, lifecycle-runtime-compose for `collectAsStateWithLifecycle`, Koin for `koinViewModel`).

## Unit tests

- `feature/home/src/test/.../OrbStateTest.kt`: 5 tests for `deriveOrbState` priority. **Not executed.**
- No tests yet for the Home send flow. ViewModel tests need `kotlinx-coroutines-test` and Turbine, which are not in
  the version catalog.

## Risks to check first when Gradle runs

1. **Dependency versions** (`libs.versions.toml`) were chosen from memory and are unverified. Koin 4.0.2, DataStore 1.1.2,
   Compose BOM 2024.12.01, and Navigation 2.8.5 are the most likely to need adjustment.
2. **Koin API.** `viewModelOf`, `singleOf`, `bind`, and the `viewModel { params -> }` lambda form. Also
   `koinViewModel(parameters = ...)` in `ChatRoot`. `androidContext` comes from `koin-android`, which is not declared
   directly. It may arrive only through `koin-androidx-compose`; add it explicitly if the build can't find it.
3. **Navigation API.** `NavDestination.hasRoute(KClass)` in `JarvisRoot`, and `toRoute()` on `ChatRoute`.
4. **`LifecycleEventEffect`** in `SettingsRoot`. Confirm it exists in the pinned `lifecycle-runtime-compose`.
5. **Material 3 APIs** used: `TopAppBar`, `DropdownMenu`, `FilterChip`, `AssistChip`, `AlertDialog`. Confirm no
   experimental opt-in is required for the pinned version. `ChatTopBar` has `@OptIn(ExperimentalMaterial3Api)` as a precaution.
6. **Canvas drawing.** `drawArc` and `drawCircle` parameter names in `OrbCanvas.kt`.
7. **`Transition.animateColor`** import path (`androidx.compose.animation.animateColor`).
8. **Clipboard.** `ChatRoot` uses `ClipboardManager` directly. Android 13+ shows its own copy confirmation.

## Next steps

1. On a machine with the Android SDK: verify the versions, run `gradle wrapper`, and run `./gradlew :app:assembleDebug`.
   Record every compile error here.
2. Run `./gradlew :feature:home:testDebugUnitTest` and record the result.
3. Add ViewModel tests for the Home send flow (idle → thinking → speaking → idle, and the error path).
4. Run the app on a device or emulator. Check the Home orb and send/stop, Chat send/stop/copy, the Models add-key form,
   and the Settings nickname.
5. Move the duplicated send/stream logic from Home and Chat into one shared use case before Milestone 5.
6. Milestone 3: onboarding and runtime permission requests.
7. Milestone 4: provider adapters, encrypted key storage with Android Keystore, connection tests.
