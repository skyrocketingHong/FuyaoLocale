<p align="center">English · <a href="README_ZH.md">简体中文</a></p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/icon_dark_512.png" />
    <source media="(prefers-color-scheme: light)" srcset="docs/icon_light_512.png" />
    <img src="docs/icon_light_512.png" width="128" height="128" alt="Fuyao Locale" />
  </picture>
</p>

<h1 align="center">Fuyao Locale</h1>

<p align="center">
  View, change, back up, and guard Android per-app languages on Android 13+.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android 13 or later">
  <img src="https://img.shields.io/badge/version-27.3-4F6B00" alt="Version 27.3">
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin 2.4.21">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0--only-blue" alt="AGPL-3.0-only license"></a>
</p>

Fuyao Locale gives you a full manager for Android's built-in per-app language feature on Android 13 and later—handy when your ROM hides the system per-app language picker, or when you want batch changes, saved JSON presets, and background language guarding.

It does not translate apps. It asks Android to switch an app to a language that the app already includes.

## Statement on the One-China Principle and Regional Display / 关于一个中国原则及地区显示的声明

Fuyao Locale and its developer uphold the One-China principle. If references to the Taiwan region or associated flag symbols appear in the app, the regional names are supplied by Android's locale data, while flag symbols are generated from region codes using standard Unicode sequences and rendered by the device's system fonts. These names and flag graphics are not individually authored or designed by the developer for that region. Their appearance reflects the device's system data and rendering support and does not imply any change in, or departure from, this position.

Fuyao Locale 及其开发者坚持一个中国原则。应用中如出现台湾地区相关名称或旗帜符号，其地区名称来源于 Android 系统的区域设置数据，旗帜符号则由通用逻辑依据地区代码生成标准 Unicode 字符序列，并由设备系统字库渲染，并非开发者针对该地区单独编写名称或设计、绘制旗帜图案。上述显示仅反映设备系统的数据及渲染支持情况，不代表本应用及开发者立场的改变或偏离。

## Features

- **Per-app and system languages**: View user and system apps with their real effective locale (resolving "System default" to the device's active locale), change one app or batch-edit via long-press multi-select, and manage the device's ordered system language list. Search by app or package name, filter modified or system apps, and sort by name, package, locale, state, or type.
- **Runtime language directory**: Built directly from Android's `Locale.getAvailableLocales()`, grouped by language with script/region BCP 47 variants (such as `zh`, `zh-CN`, `zh-Hans`, `zh-Hans-CN`). Shows names in both the UI language and each language's own name, supports pinning and optional emoji flags, and adapts automatically when future Android updates add locales.
- **Saved configurations and Language Guard**: Save non-default app languages as reusable presets, review differences before applying, edit entries in a safe draft without touching live apps, and import/export portable JSON files via the Android file picker. Turn on **Language Guard** to have the Shizuku or Root daemon re-check guarded apps every 30 seconds without a persistent notification. See [Configuration Format and Language Guard](docs/CONFIGURATION_FORMAT.md).
- **Quick Settings tile**: Jump straight into the language screen for whichever app is currently on screen.
- **Themes and adaptive UI**: FuyaoUI provides 11 selectable themes spanning Classic Android (Eclair / Froyo / Gingerbread), Honeycomb, Holo (Ice Cream Sandwich / KitKat), Material Design, Material Design 2 Rounded, Material You (Material 3), Material 3 Expressive, and miuix—with independent light/dark/system modes, optional era fonts, adaptive list-detail layouts, edge-to-edge bars, predictive back, and English / Simplified Chinese / Japanese / Brazilian Portuguese UI. See [Material Generations](docs/android-themes/MATERIAL_GENERATIONS.md) and [Theme Validation](docs/android-themes/ACCEPTANCE.md).

## Requirements

- Android 13 (API 33) or later.
- [Shizuku](https://shizuku.rikka.app/) running and authorized for Fuyao Locale, or a rooted device authorized via **Settings -> Language guard -> Connect Root service**.
- A target app that supports the locale you select.

Changing system apps or picking an unsupported locale can cause unexpected app behavior; Fuyao Locale asks for confirmation before batch-editing system apps.

## Quick Start

1. Start Shizuku (or prepare Root access on a rooted device).
2. Open Fuyao Locale and tap to grant Shizuku permission—or connect the Root service from **Settings -> Language guard**. Permission prompts only run when you explicitly request them.
3. Find an app via search, filters, or sorting, tap it to pick a language, or long-press rows to batch-apply one language.
4. Open **Configurations** to save your current setup, inspect differences, edit drafts, or import/export JSON backups.
5. Optionally add the **Quick Settings tile** for one-tap access to the foreground app, or enable **Settings -> Language guard** to keep languages locked across app updates.

## Build and Install

Install JDK 21 and Android SDK platforms 37.0 and 37.2.

Place FuyaoUI 27.0.0 next to this checkout. Publish its local Maven artifacts before the first build and after library changes. If the artifacts already exist, skip the first command and pass `-PfuyaoRepository=<repository URI>` to the app build.

```bash
(cd ../FuyaoUI && ./gradlew :core:publishReleasePublicationToStagingRepository :ui:publishReleasePublicationToStagingRepository :liquidglass:publishReleasePublicationToStagingRepository)
./gradlew :app:assembleRelease
```

APKs are written to `app/build/outputs/apk/release/` (one `universal` APK plus four ABI splits). To sign Release builds with your own key, copy `signing.properties.example` to the gitignored `signing.properties` and fill in your keystore values; without it, local Release builds fall back to the debug keystore for testing only.

For APK naming, `1D` build numbers, all four build variants, the `output-metadata.json` install command, tech stack, and architecture details, see [Build, Packaging, and Architecture](docs/BUILD_AND_ARCHITECTURE.md).

## Documentation and Project Structure

| Document | Contents |
| --- | --- |
| [Configuration Format & Language Guard](docs/CONFIGURATION_FORMAT.md) | JSON v1/v2 schema, validation rules, draft editing, and guard behavior |
| [Build, Packaging & Architecture](docs/BUILD_AND_ARCHITECTURE.md) | APK naming, `1D` build train, signing variants, install command, tech stack, architecture |
| [Reference Source Map](docs/reference-ports/SOURCE_MAP.md) | Upstream repositories inspected, ported code, and runtime boundaries |
| [Theme Design System](docs/android-themes/DESIGN_SYSTEM.md) | Theme families, tokens, component contracts, and boundary rules (Chinese) |
| [Material Generations](docs/android-themes/MATERIAL_GENERATIONS.md) | How Material 1 / 2 Rounded / 3 / Expressive map to libraries and assets (Chinese) |
| [Theme Validation](docs/android-themes/ACCEPTANCE.md) | Source provenance, per-era coverage, and manual check checklist (Chinese) |
| [Changelog](CHANGELOG.md) | Release history since the original Language Selector baseline |

```text
app/
├── src/main/aidl/           Privileged service AIDL contract
├── src/main/java/.../
│   ├── data/                Local stores, system data sources, repositories, use cases
│   ├── di/                  Hilt modules
│   ├── model/               Immutable app, locale, query, and configuration models
│   ├── service/             Shizuku/libsu privileged service bridge and Language Guard
│   └── ui/                  Screens, components, and multi-era design system
└── src/main/res/            Localized strings, launcher assets, and framework theme assets
hidden_api/                  Compile-only Android hidden API stubs
docs/                        Guides, source maps, and theme validation records
gradle/                      Version catalog and Gradle Wrapper
signing.properties.example   Private signing template
```

## Lineage and License

Fuyao Locale is a Kotlin and Jetpack Compose rewrite inspired by [VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector). It keeps the goal of managing Android per-app locales through a privileged service while replacing the product identity, architecture, UI, and configuration workflow.

Fuyao Locale as a whole is licensed under [AGPL-3.0-only](LICENSE). Upstream notices and licenses are preserved in [NOTICE](NOTICE), [LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt), and [LICENSES/GPL-3.0.txt](LICENSES/GPL-3.0.txt).

## AI-Assisted Development

This project was developed with assistance from generative AI.

[![Vibe PR](https://raw.githubusercontent.com/fenxer/llm-things/main/stickers/vibe-pr.svg)](https://github.com/fenxer/llm-things/blob/main/stickers/vibe-pr.svg)
