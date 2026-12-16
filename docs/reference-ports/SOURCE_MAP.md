English · [简体中文](SOURCE_MAP_ZH.md) · [README](../../README.md)

# Reference Source Map

Upstream repositories reviewed on 2026-10-05. Each entry pins the exact commit inspected; code review confirms source provenance and integration only, not device or visual verification.

| Upstream & Commit | Files Reviewed | How It Was Used |
| --- | --- | --- |
| [IntentX (`5870f2f`)](https://github.com/wxxsfxyzm/IntentX/tree/5870f2f849c4b17518444518f9bc8a8f7e2972e7) | `app/src/main/java/io/github/wxxsfxyzm/intentx/framework/intent/DocumentAccess.kt`, import/export ViewModels, `ui/animation/predictiveback/` | Ported `DocumentAccess` under GPL-3.0, changing only the package name, DI wiring, local size-limit constant, and cache prefix. Keeps the upstream 8 KiB read buffer, 1 MiB cap, UUID-staged export, and cleanup. Its predictive-back policies depend on `miuix-nav` 0.9.4 and were not ported to Navigation Compose. |
| [LibChecker (`d0d2f7b`)](https://github.com/LibChecker/LibChecker/tree/d0d2f7bc855f7d853d3d6773257a8eae8fa7d76c) | `app/src/main/kotlin/com/absinthe/libchecker/data/app/LocalPackageChangeObserver.kt`, snapshot processing, theme transition | Adapted the package-change receiver and 1-second queue coalescing under Apache-2.0. Lifecycle ownership moved from Activity to the app process, and package-replacement removals are separated from real uninstalls. On its own, the observer only runs while the app process is alive. |
| [FuyaoPhotos (`eaf3172`)](https://github.com/skyrocketingHong/FuyaoPhotos/tree/eaf3172c1aecdd67df80bdec16f45a6d852bf8e4) | Android `PhotoMotion.kt`, `ThemeReveal.kt`, `DissolvingRow.kt`, `ParticleMotion.kt`, `PhotoMotionTokens.kt`, `LensProfilesScreen.kt`, `EditorScreen.kt` | Ported motion policy, particle equations, tokens, rendering, and numeric test fixtures under AGPL-3.0-only, updating only namespaces and preference reads. Circular theme reveal is split into capture and reveal steps to fit the existing generation-checked transaction. Detail transitions keep 180 ms fade, 300 ms scale, and 0.96 scale, with Navigation Compose driving predictive-back progress. |

## How These Pieces Fit Together

- **Document import/export**: `data/system/DocumentAccess.kt` handles bounded file I/O, `ConfigurationsViewModel` owns transfer state and staged export IDs, and the existing store handles configuration validation and persistence.
- **Motion & visual effects**: `ui/designsystem/AppMotionPolicy.kt`, `AppThemeReveal.kt`, `motion/`, and `ui/components/DissolvingRow.kt` host the FuyaoPhotos ports. Existing glass shaders and spring parameters stay from the earlier miuix / AndroidLiquidGlass port.
- **Package observation & Language Guard**: `service/LocaleGuardPackageObserver.kt` hosts the LibChecker adaptation. The locale guard coordinator and privileged daemon are original implementations built on the existing Shizuku and `libsu` paths.
- **Configuration drafts**: Draft editing distinguishes an explicit "System default" entry from an omitted app, generates a new ID on save, never calls the locale Binder while editing, and prompts before leaving unsaved edits.
- **Motion preferences**: General motion, circular theme reveal, deletion particles, and predictive-back presentation each have their own setting and react live to system animation settings. Native library controls keep their own internal behavior.

Full license texts and upstream credits are kept in [NOTICE](../../NOTICE), [GPL-3.0](../../LICENSES/GPL-3.0.txt), [Apache-2.0](../../LICENSES/Apache-2.0.txt), and [AGPL-3.0](../../LICENSE).

## Runtime Boundaries

- Language Guard runs a 30-second check loop inside the privileged daemon without showing a persistent notification; while the app process is alive, package-change broadcasts trigger an earlier check.
- Reconnection is required after Shizuku stops, the device reboots, the app updates, or the Root service drops. Root authorization is requested only when triggered explicitly from Settings.
- Source and build checks do not verify OEM background survival, foreground-app detection, predictive-back gestures, or visual parity on devices.
