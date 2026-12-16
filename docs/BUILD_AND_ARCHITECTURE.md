English · [简体中文](BUILD_AND_ARCHITECTURE_ZH.md) · [README](../README.md)

# Build, Packaging, and Architecture

This document covers local builds, APK naming, build numbers, signing variants, technology stack, and runtime architecture.

## Prerequisites and Build Command

- JDK 21
- Android SDK with platforms 37.0 and 37.2 (`compileSdk = 37`, `compileSdkMinor = 2`, `targetSdk = 37`, `minSdk = 33`)

Place FuyaoUI 27.0.0 next to this checkout. Publish its local Maven artifacts before the first build and after library changes. If the artifacts already exist, skip the first command and pass `-PfuyaoRepository=<repository URI>` to the app build.

```bash
(cd ../FuyaoUI && ./gradlew :core:publishReleasePublicationToStagingRepository :ui:publishReleasePublicationToStagingRepository :liquidglass:publishReleasePublicationToStagingRepository)
./gradlew :app:assembleRelease
```

Each build type produces four ABI splits and one universal APK. Select files using `output-metadata.json`. GitHub tag builds include signed Release and Debug APKs with separate verified certificates. Debug and Debug Unsigned include the ribbon and error dialog. Unsigned APKs are separate build options. See `docs/Integration.md` in FuyaoUI for signing configuration.

Release outputs are written to `app/build/outputs/apk/release/`.

## APK Naming and ABI Splits

All four build types follow one filename format:

```text
FuyaoLocale-<applicationId>-<marketingVersion>(<buildNumber>)-<abi>-<variant>.apk
```

- Example version segment: `27.3(1D2)`. Android `versionName` and `versionCode` stay inside the APK and `output-metadata.json`.
- Each build type produces five APKs: `universal` (all four ABIs) plus `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`. Building all four build types outputs 20 APKs.
- Fields are separated by hyphens, while ABI names keep their official spelling (including the underscore in `x86_64`).

### Build Numbers (`1D` Train)

Version `27.3` uses build train `1D`, counting build reservations after cumulative build `137` (the previous committed release `27.2 / 1C101`):

- Cumulative build `139` becomes sequence `2` -> build number `1D2` and `versionCode` `273002`.
- The gitignored root file `.build-counter` keeps the lifetime count across trains.
- All variants built in one Gradle invocation share the same sequence number; failed builds still consume their reserved number.

## Installing the Current Release APK

Select the current `universal` Release APK from `output-metadata.json` so older APKs in the output directory are ignored:

```bash
FUYAO_LOCALE_APK="$(python3 -c 'import json,pathlib; p=pathlib.Path("app/build/outputs/apk/release"); m=json.loads((p/"output-metadata.json").read_text()); print(p/next(e["outputFile"] for e in m["elements"] if not e.get("filters")))')"
adb install -r "$FUYAO_LOCALE_APK"
```

Run from the repository root after `:app:assembleRelease`. `-r` keeps existing app data, and a successful install prints `Success`.

## Signing and Build Variants

Copy `signing.properties.example` to the gitignored root file `signing.properties` and set `storeFile`, `storePassword`, `keyAlias`, and `keyPassword`.

- When all four values are present, `:app:assembleRelease` signs with your private keystore.
- If `signing.properties` is missing or incomplete, Release falls back to the local debug keystore so local installs still work. Do not distribute debug-signed Release builds.

| Variant | Application ID | App label | Gradle task | Use |
| --- | --- | --- | --- | --- |
| `release` | `ing.fuyaoskyrocket.applocale` | Fuyao Locale | `:app:installRelease` | Standard release build (publish only when privately signed) |
| `releaseUnsigned` | `ing.fuyaoskyrocket.applocale.unsigned` | Fuyao Locale Release Unsigned | `:app:assembleReleaseUnsigned` | Unsigned release inspection build |
| `debug` | `ing.fuyaoskyrocket.applocale.debug` | Fuyao Locale Debug | `:app:installDebug` | Local development build |
| `debugUnsigned` | `ing.fuyaoskyrocket.applocale.debug.unsigned` | Fuyao Locale Debug Unsigned | `:app:assembleDebugUnsigned` | Unsigned development inspection build |

Unsigned APKs cannot be installed directly.

## Tech Stack

| Area | Stack |
| --- | --- |
| Language & build | Kotlin 2.4.21, Java 21, AGP 9.5.3, KSP 2.3.10 |
| UI | FuyaoUI 27.0.0, Jetpack Compose, Material 3, Material 2, Material 3 Adaptive, miuix (`0.9.5-rc06`), edge-to-edge system bars |
| State & navigation | ViewModel, Kotlin Flow, Navigation Compose, predictive back |
| Dependency injection | Hilt |
| Privileged bridge | Shizuku UserService, `libsu` Root service, AIDL, `hidden_api` stubs, HiddenApiBypass |
| Storage | SharedPreferences (pinned locales, app preferences, saved JSON configurations) |

## Architecture and Performance

```text
PackageManager / Android locale services
                  │
                  ▼
 PackageDataSource + PrivilegedLocaleDataSource
                  │
                  ▼
 Repositories + focused application/configuration use cases
                  │
                  ▼
       Hilt ViewModels + immutable UI state
                  │
                  ▼
       Theme-agnostic App* Compose components
```

- **No Binder calls in UI**: Privileged IPC runs outside composables. Installed apps render first, then all locale tags load in a single batched Binder call, and the snapshot stays cached across Activity recreation (rotation or interface language switches).
- **Predictable list updates**: Search, filtering, and sorting happen before keyed `LazyColumn` composition. Locale ordering uses a `Collator` matched to Fuyao Locale's active interface language. App icons live in a bounded memory cache, and locale edits refresh only the affected rows.
- **Theme isolation**: FuyaoUI supplies shared views, themes and settings. The adapters in `ui/designsystem/` connect the app’s preferences and specialized interactions. FuyaoUI owns vintage resources, digests and conversion tools. See [app-specific sources](reference-ports/SOURCE_MAP.md).
