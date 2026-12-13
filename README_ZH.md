<p align="center">
  <a href="README.md">English</a> | 简体中文
</p>

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/icon_dark_512.png" />
    <source media="(prefers-color-scheme: light)" srcset="docs/icon_light_512.png" />
    <img src="docs/icon_light_512.png" width="128" height="128" alt="Fuyao Locale" />
  </picture>
</p>

<h1 align="center">Fuyao Locale</h1>

<p align="center">
  用于查看、管理和保存 Android 应用独立语言配置的工具
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Android-13%2B-3DDC84?logo=android&amp;logoColor=white" alt="Android 13 或更高版本">
  <img src="https://img.shields.io/badge/version-27.3-4F6B00" alt="版本 27.3">
  <img src="https://img.shields.io/badge/Kotlin-2.4.10-7F52FF?logo=kotlin&amp;logoColor=white" alt="Kotlin 2.4.10">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-AGPL--3.0--only-blue" alt="AGPL-3.0-only 许可证"></a>
</p>

Fuyao Locale 面向 Android 13 及以上版本，为系统应用独立语言能力提供集中管理界面。它既适用于固件没有提供合适“应用语言”入口的设备，也补充了系统界面通常缺少的批量操作和可复用语言配置。

本应用不会翻译其他应用，而是请求 Android 为目标应用应用其已经支持的语言。

## 关于一个中国原则及地区显示的声明 / Statement on the One-China principle and regional display

Fuyao Locale 及其开发者坚持一个中国原则。应用中如出现台湾地区相关名称或旗帜符号，其地区名称来源于 Android 系统的区域设置数据，旗帜符号则由通用逻辑依据地区代码生成标准 Unicode 字符序列，并由设备系统字库渲染，并非开发者针对该地区单独编写名称或设计、绘制旗帜图案。上述显示仅反映设备系统的数据及渲染支持情况，不代表本应用及开发者立场的改变或偏离。

Fuyao Locale and its developer uphold the One-China principle. If references to the Taiwan region or associated flag symbols appear in the app, the regional names are supplied by Android's locale data, while flag symbols are generated from region codes using standard Unicode sequences and rendered by the device's system fonts. These names and flag graphics are not individually authored or designed by the developer for that region. Their appearance reflects the device's system data and rendering support and does not imply any change in, or departure from, this position.

## 项目脉络

Fuyao Locale 是基于 [VegaBobo/Language-Selector](https://github.com/VegaBobo/Language-Selector) 思路和功能进行的 Kotlin 与 Jetpack Compose 大幅重写。项目保留了通过特权服务管理 Android 应用独立语言的核心用途，同时重新构建了产品标识、代码架构、界面、列表数据流和配置保存流程。

应用内和仓库中均保留原项目署名。Fuyao Locale 整体采用 [GNU Affero General Public License v3 only](LICENSE)（`AGPL-3.0-only`）。源自 Language Selector 的部分继续保留 Apache-2.0 许可证与署名；上游许可证存放于 [LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt)，项目来源与修改说明见 [NOTICE](NOTICE)。

## 核心功能

### 应用语言管理

- 展示已安装的用户应用和系统应用，包括应用名称、包名、修改状态和实际 Locale。
- 将“系统默认”解析为设备当前使用的真实 Locale，而不是展示不明确的空状态。
- 为单个应用设置语言，或恢复为系统默认语言。
- 长按应用进入多选模式，可选择当前可见的全部结果，并批量应用同一种语言。
- 在应用详情页打开应用、强制停止应用或进入系统应用设置页。
- 语言修改后仅刷新受影响的列表项目，保证返回首页后状态及时更新。

### 搜索、筛选和排序

- 按应用名称或包名直接筛选首页主列表，不创建独立的搜索结果列表。
- 仅展示已设置非默认语言的应用。
- 显示或隐藏系统应用；默认展示，筛选选择会保存并与设置页同步。
- 支持按应用名称、包名、Locale、修改状态和应用类型排序，并可切换升序或降序。
- 通过下拉刷新重新读取应用和 Locale 快照。

### 语言目录

- 运行时从 Android 的 `Locale.getAvailableLocales()` 构建语言目录。
- 按语言分组，并根据系统数据补全语言、书写系统、地区及书写系统—地区 BCP 47 变体，例如 `zh`、`zh-CN`、`zh-Hans` 和 `zh-Hans-CN`。
- 同时展示当前 Fuyao Locale 界面语言中的名称和语言自称。
- 默认将目标应用当前实际使用的语言置顶，其余语言按当前 Fuyao Locale 界面语言中的名称排序；使用“系统默认”的应用以设备当前系统 Locale 作为实际语言。
- 语言组支持按推荐顺序、界面语言名称、语言自称、语言标签和变体数量排序；语言变体及搜索结果支持按推荐顺序、界面语言名称、语言自称、语言标签和标签层级排序，两级列表均可切换升序或降序。
- 可选通过系统 Emoji 渲染器展示地区旗帜；关闭后显示地区或文字代码，没有对应旗帜时保留语言/书写系统标识。
- 支持搜索语言目录、置顶常用语言。点击快捷设置磁贴可直接打开当前应用的语言设置。
- 语言目录、搜索结果和语言变体子列表分别保存独立的滚动位置；切换排序方式时只将当前列表返回起始位置。

可用语言目录跟随设备 Android 运行时数据。未来系统更新加入或调整 Locale 后，Fuyao Locale 无需更新内置语言数据库即可读取对应变化。

### 配置保存

- 将当前所有使用非默认 Locale 的应用保存为可复用配置。
- 打开配置时默认展示“有差异”，也可切换为全部条目；区分需要修改、应用缺失以及仅存在于当前设备的额外修改。
- 在草稿中修改语言或移除条目，然后另存为新配置，保留原配置。未保存修改离开前需选择保存或放弃；编辑草稿不会修改实际应用语言。
- 支持应用、刷新或删除已保存配置。
- 通过 Android 标准系统文件选择器导入和导出应用原生 JSON 配置格式。
- 从配置行的操作菜单选择导出，或长按该行。两种方式均打开 Android 文档选择器。
- 紧凑屏幕使用独立详情页，宽屏使用列表—详情布局。

### 界面主题与自适应交互

- 八个一级主题家族：经典 Android（Android 2.0–2.3）、Honeycomb（Android 3.0–3.2）、Holo（Android 4.0–4.4）、Material Design（Android 5.0–8.1）、Material Design 2 Rounded（Android 9–11）、Material You / Material Design 3（Android 12–15）、Material Design 3 Expressive（Android 16+）及 miuix 扩展风格（本应用运行于 Android 13+）。经典 Android 默认 Gingerbread，并保留 Eclair、Froyo；Holo 保留 ICS 蓝色与 KitKat 灰白变体，共 11 个稳定变体。
- Material 使用固定主色、纸面阴影和初代涟漪；Material Rounded 使用原生 Material 2、中性表面和固定蓝色强调；Material You 使用壁纸配色与常规 Material 3；Expressive 使用弹性动效、强调排版、形变按钮、动态加载指示和紧凑导航栏。详见[Material 系列说明](docs/android-themes/MATERIAL_GENERATIONS.md)。
- 明亮、深色、跟随系统三种显示模式独立于主题。主题家族与细节变体分开选择，按 Android 版本排序并显示完整名称；保留旧选择，记住各家族上次使用的变体。复古主题使用固定年代的框架资源；默认使用系统字体兼容中文与字重，也可切回年代原版字体。
- 圆形主题展开、配置删除粒子和预测性返回过渡复用 FuyaoPhotos 的动效组件，可在设置中分别控制，并遵循系统动画设置。玻璃底栏继续使用现有 miuix 上游移植实现。
- 设置按语言、语言守护、应用列表、外观、动态效果和浏览操作分组，并提供「关于」选项，集中显示版本、使用条件和项目归属。手机分别打开各分类，宽屏并排展示分类与内容。设置即时保存，复古主题保留已保存的现代效果偏好，并禁用当前不可用的控件。
- 页头和操作按各主题的内容边界对齐，设置表单保留原生分组，应用名称和包名支持完整换行。
- 应用、系统语言、配置、设置共四个一级页面。现代主题在紧凑屏幕使用底部导航，宽屏使用 Navigation Rail。复古主题使用各年代的顶部标签栏。
- 横滑正文或点按标签可切换页面，导航栏保持固定。各页独立保留搜索、筛选、滚动和草稿。双击标签回顶，并有键盘和无障碍等价入口。
- KitKat采用白色选中指示与灰阶强调，经典2.x采用原始橙黄焦点样式；Froyo另行保留2.2的下拉状态和进度资源。
- 展开窗口使用列表—详情布局，并限制正文最大宽度以保证可读性。
- 标题栏、搜索、菜单和多选操作按各年代呈现，保留相同的应用操作。
- 应用详情和语言项目使用带稳定 key 的惰性列表，按主题设置间距并支持长标签。
- 支持包括 HyperOS 在内的全面屏手势和 Edge-to-Edge 绘制。
- 为页面导航、搜索、多选、Bottom Sheet、语言变体层级和宽屏详情状态提供预测性返回。
- Fuyao Locale 自身支持英文、简体中文、日文和巴西葡萄牙文界面。

资源出处、各主题实现覆盖和仍需进行的设备／历史原版检查见[Android 主题验证记录](docs/android-themes/ACCEPTANCE.md)。构建结果不代表与历史 Android 系统逐像素一致。

## 使用条件

- Android 13（API 33）或更高版本。
- 已运行并向 Fuyao Locale 授权的 [Shizuku](https://shizuku.rikka.app/)，或在已 Root 的设备上通过设置连接并授权 Root 服务。
- 目标应用实际支持所选语言。

修改系统应用，或为目标应用选择其不支持的语言，可能产生不可预期的结果。Fuyao Locale 保留系统应用操作能力，但批量选择中包含系统应用时会先显示确认提示。

## 使用方式

1. 安装并启动 Shizuku。
2. 打开 Fuyao Locale，主动请求 Shizuku 权限。已 Root 的设备也可通过“设置 → 语言守护 → 连接 Root 服务”授权连接。
3. 通过搜索、筛选或排序找到目标应用。
4. 点击单个应用后搜索或排序语言目录并选择 Locale；也可以在首页长按应用，为多个应用批量设置同一种语言。
5. 打开“配置”，保存当前已修改应用、导入 JSON 配置、查看差异或一键应用已保存配置。
6. 添加快捷设置磁贴，点击后直接进入当前前台应用的语言设置页。
7. 在“设置 → 语言守护”中开启保持应用语言。Shizuku 或 Root 独立服务每 30 秒核对在 Fuyao Locale 中成功设置的语言，不显示 Fuyao Locale 常驻通知。更新或其他入口造成的语言变化会被恢复；如需在其他地方修改，请先关闭守护。设备或特权服务重启后需重新连接。

权限窗口只会由用户主动操作触发。横竖屏切换和 Fuyao Locale 自身界面语言切换会复用进程缓存和特权连接，不会重新请求权限或重新扫描全部应用。

## 配置文件格式

导入和导出使用可移植 JSON 数组格式，每份文件上限为 1 MiB。导出使用第 2 版格式，仍可读取第 1 版。`localeTag` 为 BCP 47 语言标签，`createdAt` 为毫秒级 Unix 时间戳；导入时，相同配置 ID 会替换本地旧版本。导出内容在打开文件选择器前暂存，后续编辑不会改变已选快照。

~~~json
[
  {
    "schemaVersion": 2,
    "id": "example-configuration-id",
    "createdAt": 1786608000000,
    "entries": [
      {
        "packageName": "com.example.app",
        "label": "Example App",
        "mode": "locale",
        "localeTag": "zh-CN"
      }
    ]
  }
]
~~~

每个导入配置必须包含非空 `id`、大于零的 `createdAt` 和至少一个有效应用条目。重复 ID、重复包名、未知版本或含义矛盾的模式会使整份导入失败。显式跟随系统使用 `"mode": "systemDefault"` 和空 `localeTag`；不存在的条目表示不纳入配置。

## 构建与安装

请使用 JDK 21，以及包含 Platform 37 的 Android SDK。

~~~bash
./gradlew :app:assembleRelease
~~~

Release APK 输出到 `app/build/outputs/apk/release/`，四种构建类型统一采用以下文件名：

~~~text
FuyaoLocale-<包名>-<营销版本>(<BuildNumber>)-<架构>-<构建类型>.apk
~~~

版本部分合并显示营销版本与构建标识，例如 `27.3(1D2)`。Android versionName 和 versionCode 仍保留在 APK 及构建元数据中，不再重复写入文件名。每种构建类型生成五个 APK：包含全部四种架构的 `universal`，以及独立的 `arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64` 分包。字段统一使用连字符分隔，架构名称保留正式拼写，包括 `x86_64` 中的下划线。构建类型为 `release`、`debug`、`releaseUnsigned` 或 `debugUnsigned`，包名自动包含该变体的后缀；同时构建四种类型时共生成 20 个 APK。


27.3 使用 `1D` 构建系列，以此前已提交版本的累计构建 137（27.2 / 1C101）为基线，统计之后的编译预约次数。因此累计第 139 次构建对应 `1D2`，Android versionCode 为 `273002`。根目录已忽略的 `.build-counter` 继续保存累计次数，不因迁移而清零；同次调用的所有变体共用序号，失败构建仍消耗已分配编号。

从构建元数据获取当前 universal Release APK，再安装到已连接设备：

~~~bash
FUYAO_LOCALE_APK="$(python3 -c 'import json,pathlib; p=pathlib.Path("app/build/outputs/apk/release"); m=json.loads((p/"output-metadata.json").read_text()); print(p/next(e["outputFile"] for e in m["elements"] if not e.get("filters")))')"
adb install -r "$FUYAO_LOCALE_APK"
~~~

在仓库根目录完成构建后执行。即使目录留有旧 APK，也会按元数据选择当前产物。缺少元数据时先完成 Release 构建；安装成功应显示 `Success`，`-r` 保留已有应用数据。这个 shell 变量无需额外清理。

### 签名与构建变体

将 `signing.properties.example` 复制为项目根目录下已被 Git 忽略的 `signing.properties`，再填写自己的 `storeFile`、`storePassword`、`keyAlias` 与 `keyPassword`。四项均存在时，标准 Release 会使用私钥签名；否则仅为保持本机安装可用而回退至 debug 密钥，不应分发该回退产物。

| 变体 | 应用 ID | 应用名称 | 任务 | 用途 |
| :--- | :--- | :--- | :--- | :--- |
| Release | `ing.fuyaoskyrocket.applocale` | Fuyao Locale | `:app:installRelease` | 配置私钥后用于标准安装和发布 |
| Release Unsigned | `ing.fuyaoskyrocket.applocale.unsigned` | Fuyao Locale Release Unsigned | `:app:assembleReleaseUnsigned` | 用于检查的未签名 Release 产物 |
| Debug | `ing.fuyaoskyrocket.applocale.debug` | Fuyao Locale Debug | `:app:installDebug` | 开发安装 |
| Debug Unsigned | `ing.fuyaoskyrocket.applocale.debug.unsigned` | Fuyao Locale Debug Unsigned | `:app:assembleDebugUnsigned` | 用于检查的未签名开发产物 |

未签名 APK 不能直接安装。

## 技术栈

| 范围 | 主要技术 |
| :--- | :------- |
| 语言与构建 | Kotlin 2.4.10、Java 21、AGP 9.2.1、KSP |
| UI | Jetpack Compose、Material 3、Material 3 Adaptive、Edge-to-Edge 系统栏 |
| 状态与导航 | ViewModel、Kotlin Flow、Navigation Compose、预测性返回 |
| 依赖注入 | Hilt |
| 特权桥接 | Shizuku UserService、AIDL、hidden API stubs |
| 本地存储 | 基于 SharedPreferences 的置顶语言和 JSON 配置存储 |

## 架构与性能

~~~text
PackageManager / Android Locale 服务
                  │
                  ▼
 PackageDataSource + PrivilegedLocaleDataSource
                  │
                  ▼
       Repository + 聚焦的应用/配置用例
                  │
                  ▼
       Hilt ViewModel + 不可变 UI 状态
                  │
                  ▼
       可复用 Compose Material 3 组件
~~~

重写后的实现不会在 Composable 中执行特权 Binder 操作。应用基础列表先行展示，随后通过单次批量 Binder 调用读取 Locale，并在 Activity 重建时复用完整进程缓存。搜索、筛选和稳定排序在带 key 的 `LazyColumn` 组合前完成。语言排序集中在共享选择器中，并使用与当前 Fuyao Locale 界面语言对应的 `Collator`；应用图标使用有界内存缓存，语言操作只更新受影响的项目。

## 项目结构

~~~text
app/
├── src/main/aidl/           特权服务接口
├── src/main/java/.../
│   ├── data/                本地存储、系统数据源、Repository 与用例
│   ├── model/               应用、Locale、查询与配置不可变模型
│   ├── service/             特权服务桥接与 AIDL 实现
│   └── ui/                  Material 3 页面、可复用组件与设计 Token
└── src/main/res/            多语言文本、启动图标、XML 主题与元数据
hidden_api/                  仅编译期使用的 Android hidden API stubs
gradle/                      Version Catalog 与 Gradle Wrapper 配置
signing.properties.example   私钥签名配置模板
README.md                    英文文档
README_ZH.md                 简体中文文档
CHANGELOG.md                 英文更新日志
CHANGELOG_ZH.md              简体中文更新日志
LICENSE                      GNU AGPL v3 许可证全文
LICENSES/Apache-2.0.txt      保留的上游 Apache-2.0 许可证
NOTICE                       项目来源与修改说明
~~~

## 更新日志

版本级变化请参阅 [CHANGELOG_ZH.md](CHANGELOG_ZH.md)。该日志只汇总当前版本相对最初 Language Selector 基线的最终差异。

## 许可证

Fuyao Locale 采用 [GNU Affero General Public License v3 only](LICENSE)（`AGPL-3.0-only`）。源自 Language Selector 的代码仍须保留其 Apache-2.0 许可证与署名，详见 [LICENSES/Apache-2.0.txt](LICENSES/Apache-2.0.txt) 和 [NOTICE](NOTICE)。

## AI 辅助开发

本项目在开发过程中使用生成式 AI 协助编码。

[![Vibe PR](https://raw.githubusercontent.com/fenxer/llm-things/main/stickers/vibe-pr.svg)](https://github.com/fenxer/llm-things/blob/main/stickers/vibe-pr.svg)
