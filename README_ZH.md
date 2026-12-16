<p align="center"><a href="README.md">English</a> · 简体中文</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/icon_dark_512.png" />
    <source media="(prefers-color-scheme: light)" srcset="docs/icon_light_512.png" />
    <img src="docs/icon_light_512.png" width="128" height="128" alt="Fuyao Locale" />
  </picture>
</p>

<h1 align="center">Fuyao Locale</h1>

<p align="center">
  面向 Android 13+ 的应用独立语言管理工具，支持批量设置、配置备份与后台语言守护。
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android 13 或更高版本">
  <img src="https://img.shields.io/badge/version-27.3-4F6B00" alt="版本 27.3">
  <img src="https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin 2.4.21">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0--only-blue" alt="AGPL-3.0-only 许可证"></a>
</p>

Fuyao Locale 为 Android 13 及以上系统的“应用独立语言”提供集中管理界面。如果你的系统固件隐藏了自带的应用语言入口，或者你需要批量改语言、导出 JSON 配置以及后台锁定语言，都可以直接用它处理。

本应用不会翻译其他应用，只是调用系统接口把目标应用切到它本身已经内置的语言。

## 关于一个中国原则及地区显示的声明 / Statement on the One-China Principle and Regional Display

Fuyao Locale 及其开发者坚持一个中国原则。应用中如出现台湾地区相关名称或旗帜符号，其地区名称来源于 Android 系统的区域设置数据，旗帜符号则由通用逻辑依据地区代码生成标准 Unicode 字符序列，并由设备系统字库渲染，并非开发者针对该地区单独编写名称或设计、绘制旗帜图案。上述显示仅反映设备系统的数据及渲染支持情况，不代表本应用及开发者立场的改变或偏离。

Fuyao Locale and its developer uphold the One-China principle. If references to the Taiwan region or associated flag symbols appear in the app, the regional names are supplied by Android's locale data, while flag symbols are generated from region codes using standard Unicode sequences and rendered by the device's system fonts. These names and flag graphics are not individually authored or designed by the developer for that region. Their appearance reflects the device's system data and rendering support and does not imply any change in, or departure from, this position.

## 特性

- **应用语言与系统语言管理**：列出用户应用和系统应用的实际生效语言（把“系统默认”解析为设备当前真实语言），支持单应用修改、长按多选批量设置，以及调整设备系统语言列表顺序。支持按名称或包名搜索、筛选已修改或系统应用，以及按名称、包名、语言、状态、类型升降序排列。
- **动态语言目录**：运行时直接从 Android 的 `Locale.getAvailableLocales()` 生成，按语言分组并展开文字/地区 BCP 47 变体（如 `zh`、`zh-CN`、`zh-Hans`、`zh-Hans-CN`）。同时显示当前界面语言名称与语言自称，支持常用置顶与可选地区旗帜；系统更新新增 Locale 后无需更新内置词库即可生效。
- **保存配置与语言守护**：把当前所有非默认语言保存为可复用配置，应用前先看差异，可在草稿里编辑而不立即改动真实应用语言，并通过系统文件选择器导入/导出 JSON。开启**语言守护**后，由 Shizuku 或 Root 守护进程每 30 秒核对一次，不挂常驻通知。详见[配置文件格式与语言守护说明](docs/CONFIGURATION_FORMAT_ZH.md)。
- **快捷设置磁贴**：点击控制中心磁贴直接跳进当前前台应用的语言设置页。
- **多年代主题与自适应布局**：通过 FuyaoUI 提供 11 套可直接切换的主题，包括经典 Android（Eclair / Froyo / Gingerbread）、Honeycomb、Holo（Ice Cream Sandwich / KitKat）、Material Design、Material Design 2 Rounded、Material You（Material 3）、Material 3 Expressive 与 miuix；浅色/深色/跟随系统独立切换，支持年代原版字体开关、宽屏列表—详情布局、全面屏 Edge-to-Edge、预测性返回，并提供英文、简体中文、日文、巴西葡萄牙文界面。详见[Material 系列说明](docs/android-themes/MATERIAL_GENERATIONS.md)和[Android 主题验证记录](docs/android-themes/ACCEPTANCE.md)。

## 使用条件

- Android 13（API 33）或更高版本。
- 已运行并授权给 Fuyao Locale 的 [Shizuku](https://shizuku.rikka.app/)，或在已 Root 的设备上通过**设置 -> 语言守护 -> 连接 Root 服务**完成授权。
- 目标应用本身支持你要切换的语言。

修改系统应用或设置目标应用不支持的语言可能导致异常表现；批量操作包含系统应用前，应用会先弹窗确认。

## 快速开始

1. 启动 Shizuku（或在已 Root 的设备上准备 Root 权限）。
2. 打开 Fuyao Locale 并主动点击申请 Shizuku 授权，或在**设置 -> 语言守护**里连接 Root 服务。应用不会在后台自动弹授权窗。
3. 在应用列表里搜索、筛选或排序，点按单个应用选语言，或长按多选批量应用同一种语言。
4. 进入**配置**页保存当前修改、对比差异、编辑草稿，或导入/导出 JSON 备份。
5. 按需添加**快捷设置磁贴**快速进入前台应用，或在**设置 -> 语言守护**开启守护，防止应用更新把语言改回去。

## 构建与安装

构建需要 JDK 21 和 Android SDK 37.0、37.2。

将 FuyaoUI 27.0.0 与本仓库放在同一父目录。首次构建或修改公共库后，先生成本地 Maven 制品，再构建应用。如果已有这组制品，可跳过第一条命令，在应用构建时用 `-PfuyaoRepository=<仓库 URI>` 指定位置。

```bash
(cd ../FuyaoUI && ./gradlew :core:publishReleasePublicationToStagingRepository :ui:publishReleasePublicationToStagingRepository :liquidglass:publishReleasePublicationToStagingRepository)
./gradlew :app:assembleRelease
```

产物输出在 `app/build/outputs/apk/release/`（包含一个 `universal` 全架构包和四个 ABI 分包）。如需用自己的私钥签名，将 `signing.properties.example` 复制为已被忽略的 `signing.properties` 并填入密钥信息；未配置时，本地 Release 会回退到 debug 密钥，仅供本机测试，不要对外分发。

APK 命名规则、`1D` 构建编号、四种构建变体、按 `output-metadata.json` 安装的命令、技术栈与架构说明见[构建、打包与架构说明](docs/BUILD_AND_ARCHITECTURE_ZH.md)。

## 文档与仓库结构

| 文档 | 内容 |
| --- | --- |
| [配置文件格式与语言守护说明](docs/CONFIGURATION_FORMAT_ZH.md) | JSON v1/v2 格式、校验规则、草稿编辑与语言守护行为 |
| [构建、打包与架构说明](docs/BUILD_AND_ARCHITECTURE_ZH.md) | APK 命名、`1D` 构建号、签名变体、安装命令、技术栈与架构 |
| [参考项目与移植来源](docs/reference-ports/SOURCE_MAP_ZH.md) | 审读过的上游项目、移植代码与运行边界 |
| [主题家族与组件契约](docs/android-themes/DESIGN_SYSTEM.md) | 主题家族、设计规格、组件契约与边界规则 |
| [Material 系列说明](docs/android-themes/MATERIAL_GENERATIONS.md) | Material 1 / 2 Rounded / 3 / Expressive 与组件库和资源的对应 |
| [Android 主题验证记录](docs/android-themes/ACCEPTANCE.md) | 资源出处、各年代覆盖矩阵与手动验收清单 |
| [更新日志](CHANGELOG_ZH.md) | 相对最初 Language Selector 基线的版本变化 |

```text
app/
├── src/main/aidl/           特权服务 AIDL 接口
├── src/main/java/.../
│   ├── data/                本地存储、系统数据源、Repository 与用例
│   ├── di/                  Hilt 依赖注入模块
│   ├── model/               应用、Locale、查询与配置不可变模型
│   ├── service/             Shizuku / libsu 特权桥接与语言守护
│   └── ui/                  业务页面、通用组件与多年代设计系统
└── src/main/res/            多语言文案、启动图标与各年代框架资源
hidden_api/                  仅编译期使用的 Android hidden API stubs
docs/                        使用说明、移植来源与主题验收文档
gradle/                      Version Catalog 与 Gradle Wrapper
signing.properties.example   私钥签名配置模板
```

## 来源与许可

Fuyao Locale 受 [VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector) 启发，以 Kotlin 和 Jetpack Compose 大幅重写。项目保留了通过特权服务管理应用独立语言的核心目的，重新构建了产品标识、架构、界面与配置管理流程。

项目整体采用 [AGPL-3.0-only](LICENSE) 许可，上游归属与保留许可证见 [NOTICE](NOTICE)、[LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt) 与 [LICENSES/GPL-3.0.txt](LICENSES/GPL-3.0.txt)。

## AI 辅助开发

本项目在开发过程中使用生成式 AI 协助编码。

[![Vibe PR](https://raw.githubusercontent.com/fenxer/llm-things/main/stickers/vibe-pr.svg)](https://github.com/fenxer/llm-things/blob/main/stickers/vibe-pr.svg)
