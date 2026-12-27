English · [简体中文](BUILD_AND_ARCHITECTURE_ZH.md) · [README](../README.md)

# Build, Packaging, and Architecture

This document covers local builds, APK naming, build numbers, signing variants, technology stack, and runtime architecture.

## Prerequisites and Build Command

- JDK 21
- Android SDK with platforms 37.0 and 37.2 (`compileSdk = 37`, `compileSdkMinor = 2`, `targetSdk = 37`, `minSdk = 33`)

Place FuyaoUI 27.2.1 next to this checkout. Publish its local Maven artifacts before the first build and after library changes. If the artifacts already exist, skip the first command and pass `-PfuyaoRepository=<repository URI>` to the app build.

```bash
(cd ../FuyaoUI && ./gradlew :core:publishReleasePublicationToStagingRepository :ui:publishReleasePublicationToStagingRepository :liquidglass:publishReleasePublicationToStagingRepository)
./gradlew :app:assembleDebug
```

Use signed Beta APKs (the Gradle debug variant) for local development. Select Release explicitly for production builds. Pushes to `main`, `beta`, `beta/**` or `vY.M.P-beta…` tags build only signed, debuggable Beta APKs as Actions artifacts. Only stable `vY.M.P` tags enter the release workflow.

Beta APKs are written to `app/build/outputs/apk/debug/`. For a production package, run `./gradlew :app:assembleRelease`.

## APK Naming and ABI Splits

Both signed build types follow one filename format:

```text
FuyaoLocale-<applicationId>-<marketingVersion>(<buildNumber>)-<abi>-<variant>.apk
```

- Example version segment: `27.3(1D2)`. Android `versionName` and `versionCode` stay inside the APK and `output-metadata.json`.
- Each build type produces five APKs: `universal` (all four ABIs) plus `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`. Building both channels outputs 10 APKs.
- Fields are separated by hyphens, while ABI names keep their official spelling (including the underscore in `x86_64`).

### Build numbers

The FuyaoUI plugin uses `build-baseline.properties` and the local counter. Beta keeps its 9 marker. The APK stores the build number in versionName and uses versionCode for update ordering.

### Release baseline checks

From the repository root, use the FuyaoUI revision pinned in the workflow. Sign in with GitHub CLI. The first command checks the latest stable release tag, both sets of assets and their SHA-256 manifest. After building signed Beta and Release APKs together, run the second command to check identities, build numbers, signatures and debug flags across ABIs.

```bash
python3 ../FuyaoUI/tools/android_ci.py baseline FuyaoLocale .
python3 ../FuyaoUI/tools/android_ci.py check FuyaoLocale . both
```

The minor version selects the release letter (0 = A, 25 = Z, 26 = AA). Correcting the letter preserves patch numbering. Require a strictly higher versionCode for each package ID. On failure, stop publication and keep the local counter. After publication, verify the certificates and asset digests, then append `--write` to the first command. Review and commit the four fields for version, build number, counter and versionCode. A tag or a local build alone cannot establish a release baseline.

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
| `debug` | `ing.fuyaoskyrocket.applocale.beta` | Fuyao Locale Beta | `:app:installDebug` | Local development build |


## Tech Stack

| Area | Stack |
| --- | --- |
| Language & build | Kotlin 2.4.21, Java 21, AGP 9.5.3, KSP 2.3.10 |
| UI | FuyaoUI 27.2.1, Jetpack Compose, Material 3, Material 2, Material 3 Adaptive, miuix (`0.9.5-rc06`), edge-to-edge system bars |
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
