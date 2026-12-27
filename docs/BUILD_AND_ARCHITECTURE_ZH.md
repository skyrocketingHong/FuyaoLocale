[English](BUILD_AND_ARCHITECTURE.md) · 简体中文 · [README](../README_ZH.md)

# 构建、打包与架构说明

本文记录 Fuyao Locale 的本地构建方式、APK 命名与构建编号规则、两种签名变体、技术栈以及运行时架构。

## 构建环境与命令

- JDK 21
- 包含 Platform 37.0、37.2 的 Android SDK（`compileSdk = 37`, `compileSdkMinor = 2`、`targetSdk = 37`、`minSdk = 33`）

将 FuyaoUI 27.2.1 与本仓库放在同一父目录。首次构建或修改公共库后，先生成本地 Maven 制品，再构建应用。如果已有这组制品，可跳过第一条命令，在应用构建时用 `-PfuyaoRepository=<仓库 URI>` 指定位置。

```bash
(cd ../FuyaoUI && ./gradlew :core:publishReleasePublicationToStagingRepository :ui:publishReleasePublicationToStagingRepository :liquidglass:publishReleasePublicationToStagingRepository)
./gradlew :app:assembleDebug
```

本地默认打包签名 Beta（Gradle 的 debug 变体），仅按明确要求或正式发布流程构建 Release。推送到 `main`、`beta`、`beta/**` 或推送 `vY.M.P-beta…` 标签时，GitHub Actions 仅打包可调试的签名 Beta，产物保存在 Actions，不创建 Release。只有正式版本标签 `vY.M.P` 进入发布流程。

Beta 产物输出在 `app/build/outputs/apk/debug/`。正式包请用 `./gradlew :app:assembleRelease`。

## APK 命名与分包

两种签名构建类型统一采用同一套命名：

```text
FuyaoLocale-<包名>-<营销版本>(<BuildNumber>)-<架构>-<构建类型>.apk
```

- 版本段示例：`27.3(1D2)`。Android 的 `versionName` 和 `versionCode` 保留在 APK 清单和 `output-metadata.json` 里，不重复拼进文件名。
- 每种构建类型输出五个 APK：包含全部四种架构的 `universal`，以及 `arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64` 四个分包；两个渠道共 10 个 APK。
- 各段以连字符分隔，架构名保留官方拼写（包括 `x86_64` 的下划线）。

### 构建编号

FuyaoUI 插件以 `build-baseline.properties` 和本机累计计数分配构建号。Beta 保留数字标记 9，APK 的 versionName 保存构建号，versionCode 仅用于判断升级顺序。

### 发布基线校验

在仓库根目录使用工作流固定的 FuyaoUI 版本。用 GitHub CLI 登录后，第一条命令读取最近一次正式发布的标签、两种渠道的附件及 SHA-256 清单。完成同一批签名 Beta 和 Release 构建后，运行第二条命令核对各 ABI 的包名、构建号、签名和调试状态。

```bash
python3 ../FuyaoUI/tools/android_ci.py baseline FuyaoLocale .
python3 ../FuyaoUI/tools/android_ci.py check FuyaoLocale . both
```

次版本号决定正式构建字母（0 对应 A，25 对应 Z，26 对应 AA）。校正字母时保留补丁序号。按包名分别检查 versionCode 严格递增。核验不通过时停止发布，保留本地计数器。新版本正式发布后，确认签名和附件摘要，再给第一条命令追加 `--write`，复查版本、构建号、累计计数和安装版本码的差异后提交。单独的标签或试包不能作为发布回执。

## 安装当前 Release APK

直接从 `output-metadata.json` 取出当前构建的 `universal` 包并安装，避免目录里残留的旧 APK 干扰：

```bash
FUYAO_LOCALE_APK="$(python3 -c 'import json,pathlib; p=pathlib.Path("app/build/outputs/apk/release"); m=json.loads((p/"output-metadata.json").read_text()); print(p/next(e["outputFile"] for e in m["elements"] if not e.get("filters")))')"
adb install -r "$FUYAO_LOCALE_APK"
```

在仓库根目录完成 `:app:assembleRelease` 后运行。`-r` 会保留现有应用数据，安装成功会输出 `Success`。

## 签名与构建变体

将 `signing.properties.example` 复制为已被 Git 忽略的 `signing.properties`，填入自己的 `storeFile`、`storePassword`、`keyAlias` 和 `keyPassword`。

- 四项齐全时，`:app:assembleRelease` 自动使用私钥签名。
- 缺少或配置不完整时，Release 会回退到本机 debug 密钥以便本地安装测试，但不要对外分发这类回退包。

| 变体 | 包名 | 应用名称 | Gradle 任务 | 用途 |
| --- | --- | --- | --- | --- |
| `release` | `ing.fuyaoskyrocket.applocale` | Fuyao Locale | `:app:installRelease` | 标准正式包（私钥签名后可发布） |
| `debug` | `ing.fuyaoskyrocket.applocale.beta` | Fuyao Locale Beta | `:app:installDebug` | 日常开发包 |


## 技术栈

| 模块 | 主要技术 |
| --- | --- |
| 语言与构建 | Kotlin 2.4.21、Java 21、AGP 9.5.3、KSP 2.3.10 |
| 界面 | FuyaoUI 27.2.1、Jetpack Compose、Material 3、Material 2、Material 3 Adaptive、miuix（`0.9.5-rc06`）、Edge-to-Edge 系统栏 |
| 状态与导航 | ViewModel、Kotlin Flow、Navigation Compose、预测性返回 |
| 依赖注入 | Hilt |
| 特权桥接 | Shizuku UserService、`libsu` Root 服务、AIDL、`hidden_api` stubs、HiddenApiBypass |
| 本地存储 | SharedPreferences（置顶语言、应用偏好与 JSON 配置） |

## 架构与性能

```text
PackageManager / Android Locale 服务
                  │
                  ▼
 PackageDataSource + PrivilegedLocaleDataSource
                  │
                  ▼
        Repository + 应用与配置用例
                  │
                  ▼
        Hilt ViewModel + 不可变 UI 状态
                  │
                  ▼
        与主题解耦的 App* Compose 组件
```

- **UI 层不做特权调用**：Binder 通信全部放在数据层。应用基础列表先展示，再用单次批量 Binder 调用补齐语言标签；横竖屏切换或切界面语言时复用进程缓存和特权连接，不重复扫包也不重弹授权。
- **可控的列表刷新**：搜索、筛选和排序在带稳定 key 的 `LazyColumn` 组合前完成。语言排序使用与 Fuyao Locale 当前界面语言对应的 `Collator`；应用图标使用有界内存缓存，修改语言后只刷新受影响的行。
- **主题隔离**：通用界面、主题和设置由 FuyaoUI 提供。`ui/designsystem/` 连接应用的外观偏好和专用交互。年代素材、校验清单和转换工具由 FuyaoUI 维护。应用独有的来源见[参考移植来源](reference-ports/SOURCE_MAP_ZH.md)。
