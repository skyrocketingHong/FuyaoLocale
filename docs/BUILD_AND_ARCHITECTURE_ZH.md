[English](BUILD_AND_ARCHITECTURE.md) · 简体中文 · [README](../README_ZH.md)

# 构建、打包与架构说明

本文记录 Fuyao Locale 的本地构建方式、APK 命名与构建编号规则、四种签名变体、技术栈以及运行时架构。

## 构建环境与命令

- JDK 21
- 包含 Platform 37.0、37.2 的 Android SDK（`compileSdk = 37`, `compileSdkMinor = 2`、`targetSdk = 37`、`minSdk = 33`）

将 FuyaoUI 27.0.0 与本仓库放在同一父目录。首次构建或修改公共库后，先生成本地 Maven 制品，再构建应用。如果已有这组制品，可跳过第一条命令，在应用构建时用 `-PfuyaoRepository=<仓库 URI>` 指定位置。

```bash
(cd ../FuyaoUI && ./gradlew :core:publishReleasePublicationToStagingRepository :ui:publishReleasePublicationToStagingRepository :liquidglass:publishReleasePublicationToStagingRepository)
./gradlew :app:assembleRelease
```

每种类型提供四个架构包及一个通用包，用 `output-metadata.json` 选择 APK。GitHub 版本标签构建同时提供 Release 和 Debug，分别验证发布证书与开发证书。Debug 和 Debug Unsigned 带右上角标及异常报告。未签名包仅供单独构建。签名配置见 FuyaoUI 的 `docs/Integration_ZH.md`。

Release 产物输出在 `app/build/outputs/apk/release/`。

## APK 命名与分包

四种构建类型统一采用同一套命名：

```text
FuyaoLocale-<包名>-<营销版本>(<BuildNumber>)-<架构>-<构建类型>.apk
```

- 版本段示例：`27.3(1D2)`。Android 的 `versionName` 和 `versionCode` 保留在 APK 清单和 `output-metadata.json` 里，不重复拼进文件名。
- 每种构建类型输出五个 APK：包含全部四种架构的 `universal`，以及 `arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64` 四个分包；四种类型全部打包共 20 个 APK。
- 各段以连字符分隔，架构名保留官方拼写（包括 `x86_64` 的下划线）。

### 构建编号（`1D` 系列）

`27.3` 使用 `1D` 构建系列，以上一个已提交正式版 `27.2 / 1C101` 的累计构建数 `137` 为基线继续累加：

- 例如累计第 `139` 次构建对应序号 `2`，构建编号为 `1D2`，`versionCode` 为 `273002`。
- 根目录被忽略的 `.build-counter` 持续记录累计次数，切换版本系列不会清零。
- 单次 Gradle 调用中同时构建的所有变体共用同一个序号；构建失败同样消耗已分配的编号。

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
| `releaseUnsigned` | `ing.fuyaoskyrocket.applocale.unsigned` | Fuyao Locale Release Unsigned | `:app:assembleReleaseUnsigned` | 用于检查的未签名 Release 包 |
| `debug` | `ing.fuyaoskyrocket.applocale.debug` | Fuyao Locale Debug | `:app:installDebug` | 日常开发包 |
| `debugUnsigned` | `ing.fuyaoskyrocket.applocale.debug.unsigned` | Fuyao Locale Debug Unsigned | `:app:assembleDebugUnsigned` | 用于检查的未签名开发包 |

未签名 APK 无法直接安装。

## 技术栈

| 模块 | 主要技术 |
| --- | --- |
| 语言与构建 | Kotlin 2.4.21、Java 21、AGP 9.5.3、KSP 2.3.10 |
| 界面 | FuyaoUI 27.0.0、Jetpack Compose、Material 3、Material 2、Material 3 Adaptive、miuix（`0.9.5-rc06`）、Edge-to-Edge 系统栏 |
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
