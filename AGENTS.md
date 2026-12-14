# FuyaoLocale 项目交接与工作约定

本文件是 FuyaoLocale 的项目级上下文，供后续 agent 在修改代码前读取。它记录了本项目长期有效的决策、当前架构、已踩坑和验证边界。真实源码和当前构建状态优先于本文件中的旧描述。

## 专项规则

- 界面、主题、资源、布局或组件工作先读[主题与组件约定](agent-guides/主题与组件约定.md)。涉及参考图、配置、切换和 Holo 时并读[交互约定](agent-guides/交互约定.md)。
- 第 1 节的版本与构建规则、第 22 节的打包细则及第 30 至 34 节的最新约定优先于历史实现记录。

## 版本号与升级规则

- 先核对真实版本和改动归属。产品 `Y.M.P` 为年度标识、年内大版本、该大版本补丁，十进制无前导零。
- 按项目阶段、成熟度、现有功能、累计未发布改动、实际代码与行为、架构、数据格式、兼容性、影响范围、风险及验证综合判定，不按行数、文件数、提交数或标签机械升级。
- 新项目 Y 取目标公历年加一的简写（2026 用 27）。既有项目仅用户明确要求首段加一、年度升级或指定新标识才改，跨年、重构、拆仓、依赖或破坏性变更均不触发。指定版本照办，年度加一默认 M、P 归零，不按日期重算。
- 需升 M 时先完成可审查工作，说明现版、拟版、项目与代码依据、变化及影响并提问。明确同意才 M 加一、P 归零，已指定升段或目标不重问。未获同意可继续授权开发和验证，保留版本，不转为补丁绕过。
- 可交付小修（缺陷、局部界面或文案、小范围性能和稳定性改进）自主 P 加一，项目明定例外优先。低段递增不改高段，9 后为 10。
- 每批按最高级别只升一次，编辑、提交、构建、测试和重试不单独计。仅开发文档、注释、格式、测试或规则变化且交付行为未改时不升。
- 权威版本文件保留三段，通过既有命令和单一源同步清单、锁和派生文件。旧脚本或 CI 强制升级、按提交数派生时先说明并按授权调整，不能代替确认。
- Build Number、Build Train、源码构建标识、versionCode、协议、API、词库、内容和依赖版本独立维护，不随产品升段重置或迁移。
- 对外仅 P 为零可省末段（27.3.0 可展示为 27.3，27.3.1 须写全）。新更新日志、Release 名称和发布提交统一展示，标签数字对应正式版本，不批量改写已发布历史。
- 交付说明“原版本 → 新版本”、升级类别、授权或自主判断依据及同步验证结果，未改明示。

## 1. 项目身份与发布约定

- 从实际仓库根目录修改，旧副本仅用于追溯。
- 应用名：`Fuyao Locale`
- 正式包名：`ing.fuyaoskyrocket.applocale`
- 品牌类名：`FuyaoLocaleApplication`、`LocaleQuickSettingsTile`；`MainActivity` 保留。
- 产品版本以 `app/build.gradle.kts` 的三段式 `appVersion` 为准，`appMarketingVersion` 仅省略为零的补丁段。例如 `27.3.0` 对外显示为 `27.3`。下述为 `1D` 的计数约定。以累计构建 137（27.2 / 1C101）为基线，根 `.build-counter` 保留累计计数，序号为累计次数减 137。每次真实 Gradle 构建增加累计次数，各变体及 ABI 共用同一序号。失败或中断不退号，help、同步、dry-run 不计数。新工作区没有计数文件时从基线初始化再分配序号 1。`versionName` 为 `1D` 拼接不补零的序号（非 Release 保留后缀），`versionCode` 为营销基数 `273` 拼接至少三位序号，如 1D2 对应 `273002`。没有明确迁移要求时保留 `appBuildTrain` 和 `appBuildSequenceOffset`。
- 更新启动图标时按 Android 资源名和限定符检查旧文件，避免同密度 PNG 与 WebP 重名或旧矢量前景残留。商店图标沿用 `app/src/main/ic_launcher-playstore.png`，中英文 README 共用 `docs/icon_light_512.png` 和 `docs/icon_dark_512.png`。
- 许可证：`AGPL-3.0-only`。原 VegaBobo/Language-Selector 的 Apache-2.0 条款必须继续保留在 `LICENSES/Apache-2.0.txt` 和 `NOTICE` 中，不要删除上游归属。
- 上游参考：<https://github.com/VegaBobo/Language-Selector>
- 项目仓库：<https://github.com/skyrocketingHong/FuyaoLocale>
- README 入口为英文 `README.md`，中文 companion 为 `README_ZH.md`；不要把临时调试过程写进 CHANGELOG。
- CHANGELOG 只记录面向用户的功能新增、优化和修复，不加入“以上记录当前代码实现”“仍需真机验证”等制作或验收说明；验证状态保留在本地执行记录和任务交付中。
- GitHub Release 发布说明默认采用简体中文与英文双语，围绕功能更新并保留完整双语更新日志链接；正文不列安装包参数或校验值。
- 发布日志以指定的上一正式标签为比较基准；同一版本开发中的新增、改名和返修合并为最终功能，不把尚未发布的新功能的中途缺陷写成对上一版本的修复。保留既有正式版本历史；提交说明、双语CHANGELOG和Release摘要使用同一范围。

### Build 类型

`app/build.gradle.kts` 当前约定为四种构建配置：

- `release`：正式包名和正式应用名，不加后缀，用于发布。
- `releaseUnsigned`：正式包名加 `.unsigned`，应用名/版本名带 unsigned，用于无签名产物。
- `debug`：包名加 `.debug`，应用名为 Debug，用于开发。
- `debugUnsigned`：包名加 `.debug.unsigned`，应用名为 Debug Unsigned。

真实签名信息只放在被忽略的 `signing.properties`；仓库只保留 `signing.properties.example`。不要把私钥路径、密码、别名或令牌写进源码、文档、日志或记忆。

## 3. 代码分层

### 特权服务与数据层

- AIDL：`app/src/main/aidl/ing/fuyaoskyrocket/applocale/IUserService.aidl`
- 特权服务：`service/UserService.kt`
- 客户端：`service/PrivilegedServiceClient.kt`
- 特权 locale 数据源：`data/system/PrivilegedLocaleDataSource.kt`
- locale 仓库：`data/repository/LocaleRepository.kt`
- locale 目录与显示名称：`data/system/LocaleManager.kt`
- 系统 locale 管理必须通过 Repository/DataSource 访问，Compose UI 不得直接接触 Binder 或隐藏 API。

### 语言选择器

- 通用状态：`ui/languagepicker/LocalePickerViewModel.kt`
- UI 状态和排序枚举：`LocalePickerUiState.kt`
- 通用内容：`LanguagePickerContent.kt`
- 批量设置 sheet：`BatchLanguageSheet.kt`
- 系统语言添加 sheet：`ui/systemlanguages/SystemLanguagePickerSheet.kt`
- 旧的 `BatchLanguagePickerViewModel.kt` 已由通用 `LocalePickerViewModel` 替代；不要重新引入两个重复的语言目录 ViewModel。

## 4. 系统语言 Tab 的实现事实

本次 MultiLocale 功能整合的目标是编辑 Android 全局语言顺序，而不是编辑某一个 app 的语言。

- 页面：`ui/systemlanguages/SystemLanguagesScreen.kt`
- 状态：`SystemLanguagesViewModel.kt`
- 系统语言选择器复用现有语言目录、搜索、排序、locale 名称和国旗/字母徽章。
- 当前系统语言读取路径：特权服务通过隐藏的 `IActivityManager.getConfiguration().locales` 读取 `Configuration.locales`。
- 保存路径：复制当前 `Configuration`，调用 `setLocales()`，标记 `userSetLocale = true`，优先调用 `updatePersistentConfigurationWithAttribution()`，旧系统再回退到 `updatePersistentConfiguration()`。
- AIDL 新增事务号：`getSystemLocales() = 2002` 保持原号，`setSystemLocales() = 2005`。不要修改已经发布过的事务号。
- 系统语言页的修改先保存在 ViewModel，点击保存才写入系统；拖动、添加、删除不应触发多次 Binder 写入。
- 删除操作至少保留一个 locale；这是业务约束，不要把它扩展成大范围安全检查。
- 列表第一项代表 Android 的首选语言。长按拖动调整顺序，页头的保存操作写回全局配置。

## 5. `zh-CN` 缺失问题与正确处理方式

MultiLocale 直接依赖 `Locale.getAvailableLocales()`，在部分 Xiaomi/HyperOS 构建上可能没有精确的 `zh-CN`，即使系统设置中存在该区域。

FuyaoLocale 的处理方式：

1. 先读取系统当前 `Configuration.locales`。
2. 把系统 locale 的精确 BCP-47 tag 作为目录种子。
3. 再合并 `Locale.getAvailableLocales()` 运行时目录。
4. 通过 `LocaleManager.expandedVariants()` 补充已有的语言、脚本、地区和脚本-地区别名。
5. 以 `languageTag` 去重，并保持系统来源优先。

因此，系统当前配置中已有的 `zh-CN` 不会被运行时 locale 目录覆盖或丢失。Android 没有稳定的公开 API 用来读取 OEM Settings 页面展示的“全部候选 locale 清单”；当前实现读取的是系统配置中已启用且有顺序的 locale，并以运行时目录作为补充。不要声称已经读取到 HyperOS Settings 的完整候选数据库，除非有真机证据。

语言显示模型位于 `model/LocaleModel.kt`：

- `displayName`：语言自称/本地名称。
- `localizedDisplayName`：当前 Fuyao Locale 界面语言中的名称。
- 列表通常主文本显示当前界面语言名称，副文本显示 `tag · 自称`；不要把两者顺序随意调换。
- `Locale.ROOT` 用于不受设备语言影响的 tag 比较和 lowercase。

## 6. 国旗与 Unicode 坑

- 语言徽章统一复用 `ui/components/LocaleBadge`，不要在页面中重复实现国旗逻辑。
- 有地区码时使用 Unicode Regional Indicator 组合生成国旗；没有可映射地区时回退到语言字母徽章。
- 不要把 emoji 图片或字体文件打包进 APK。Android 系统字库负责渲染 emoji；空白问题通常是错误的 Unicode 转换、只取了前两个字符或把 `zh-CN` 当成普通文本，而不是简单地缺少图片资源。
- 三字母语言代码不能截断为两个字符；字母徽章应按完整语言代码或已有统一缩略策略显示。
- 国旗显示必须在真机上验证；本项目曾在 HyperOS 截图中出现空白国旗，但 Rime 输入法能显示，说明不能直接归因于系统屏蔽 emoji。

## 7. 关键踩坑记录

- `EntryPointAccessors` 必须从 `dagger.hilt.android.EntryPointAccessors` 导入；不要使用不存在的旧包名。
- `UserService` 获取当前用户应使用现有的隐藏 API 反射 `getCurrentUserId()`；不要调用不存在的 `getCurrentUser()`。
- Compose Material 3 `SearchBarDefaults.InputField` 的参数随库版本变化。当前项目应按编译器提供的签名使用 `TextFieldState`/`SearchBarState` 或匹配的 query overload，不能混用旧版 `query + expanded` 参数。
- `stringResource()` 不能在 `Flow.collect` 的协程上下文中直接调用；先拿 `LocalContext.current`，在协程中使用 `context.getString()`。
- 同一个事件 Channel 不要设置两个 collectors，否则事件会被分流，Snackbar 可能丢失或显示空文本。
- Compose 当前依赖版本中不要盲目导入不存在的 `PointerInputChange.consume` 扩展；拖动手势先确认实际 API。`GraphicsLayerScope` 中的 `shape = shape` 可能因同名局部变量导致 `val cannot be reassigned`，此类属性应显式使用正确 receiver 或直接交给外层 `Surface` 裁剪。
- `MaterialTheme.shapes.full` 不是所有 Material 3 版本都存在；优先使用已有 shape 或不额外裁剪。
- 资源新增文案必须同步 `values/`、`values-zh-rCN/`、`values-ja/`、`values-pt-rBR/` 四套 strings，避免 Release 资源缺失。
- AIDL 新方法改动后必须执行至少一次 Release 编译，不能只看 Kotlin 编辑器无错误。
- 旋转和语言切换不应重新弹 Shizuku 授权或无条件刷新全局 app 列表；服务客户端需保持应用级生命周期，刷新只由明确事件触发。
- HyperOS 手势线、Shizuku 授权窗口和系统语言写回由用户实机验收。缺少对应设备证据时标为“未在设备验证”。

- `app/build.gradle.kts` 内不要声明顶层 `fun`：脚本顶层函数会把脚本内声明的任务类（如 ReserveBuildNumber）编译成非静态内部类，`tasks.register` 抛 `Could not create task ... non-static inner class`；需要复用的表达式在各使用点内联。
- `:app` 的自定义构建类型（debugUnsigned/releaseUnsigned）必须带 `matchingFallbacks`（debug/release）：`hidden_api` 等纯库模块只发布内置构建类型，否则多变体同调时依赖解析失败（No matching variant）。
- `versionCode` 由营销基数与至少三位的序号拼接。累计计数上限为 `1_000_000`，调整公式时一并核对任务内的上限检查和 Android 整数范围。
- 本项目不要用 `const val Alias = R.drawable.xxx` 或 `R.color.xxx` 建立资源别名：已确认 Holo 的编译产物会把编译期 R 桩的 0 内联，运行时报 `Resources$NotFoundException: Resource ID #0x0`。使用带 `@get:DrawableRes`/`@get:ColorRes` 的 `val ...: Int get() = R...` 保留链接后的字段读取；普通动画时长常量不受此限制。`HoloResourceIdsTest` 覆盖图像、命名图标和颜色别名，既检查字段也检查getter，防止退回const后漏测。

## 8. 验证方式

避免与改动无关的扫描或测试。默认执行与改动风险匹配的检查：

```bash
./gradlew :app:assembleRelease --no-daemon
git diff --check
```

Release APK位于 `app/build/outputs/apk/release/`，实际文件名以该目录 `output-metadata.json` 的 `elements[].outputFile` 为准，不再使用固定 `app-release.apk`。构建成功只证明源码、AIDL、资源和 Release 打包通过，不等于 HyperOS 真机行为已验证。

真机回归重点：

1. Shizuku 已授权后进入「系统语言」，当前系统语言列表能加载。
2. 当前系统的 `zh-CN`（若存在）仍显示，且位于系统顺序对应的位置。
3. 添加、长按拖动、删除、保存后，系统设置和 Fuyao Locale 的列表一致。
4. 返回手势在语言组、搜索和添加 sheet 中先返回上一级状态。
5. 横竖屏切换、系统语言切换不会重复弹授权或无意义刷新。

## 9. 当前工作区边界

- 不要替用户 commit、push 或修改 GitHub 远端，除非用户明确授权。
- 修改前先检查 `git status --short`，只处理当前任务范围；不要回滚用户已有改动。
- 不要把 `build/`、APK、签名文件、`local.properties` 或其他生成物当作源码提交。
- 私人计划、执行日志和设备验收记录不入库。

## 10. 项目说明

- Android 应用独立语言管理工具，沿用项目许可证和上游归属，仅请求系统设置目标应用已支持的语言，不翻译应用内容。
- 对外发布仓库 README 惯例：英文 `README.md` + 简体中文 `README_ZH.md`，顶部语言切换行、居中标题、shields.io 徽章行；中英文信息范围、章节结构和技术结论必须一致。
- Android `versionName` 按第 1 节使用 Build Number，由 Build Train 拼接十进制构建序号，不补前导零。产品版本和构建编号独立。
- 安全红线：私钥路径、密码、别名、令牌等敏感信息不得写进源码、文档、日志或长期记忆。
- 顶栏与过滤栏以同级 `FuyaoColorPicker` 为参照基线，修改时注意两项目一致性。

## 22. APK文件命名（2026-09-08）

- 四种构建类型统一为 `<应用名>-<实际包名>-<营销版本>(<BuildNumber>)-<ABI>-<variant>.apk`，版本段如 `27.2(1C82)`，字段分隔使用连字符。版本合并展示，不再在文件名重复列bn/vn/vc；APK内部versionName/versionCode规则不变。应用名前缀取rootProject.name（FuyaoLocale），包名保留变体自身后缀。
- 通过AGP公开 `VariantOutput.outputFileName` 和惰性Provider设置；metadata与打包任务共享文件名，不用doLast/mv事后改名。包名来自variant.applicationId，营销版本来自appMarketingVersion，BuildNumber使用既有同次构建序号；help/配置不能分配新编号。
- 使用android.splits.abi生成arm64-v8a、armeabi-v7a、x86、x86_64四个独立APK并保留universal；每种构建类型5包，四种类型共20包。output.filters保留Android正式ABI标识；文件名也保留x86_64正式拼写；字段分隔符使用连字符，ABI名称中的下划线不替换。其他split过滤条件追加标识以避免文件名冲突。
- 取产物或安装时读取当前output-metadata.json；需要通用包时按空filters选择universal，不能默认取elements[0]。不用固定app-release.apk或可能匹配多个旧包的glob；含括号的路径在shell中加引号。四变体及其ABI包在同次构建中共用编号，不单独分配ABI版本码。

- 重建历史提交并发布APK时，使用独立detached worktree和该提交自己的构建配置；历史构建计数只在隔离副本中按已核实的版本恢复，不改当前开发工作区或主计数器。发布标签必须指向构建所用完整提交SHA。原始产物可复制为规范下载名称，但必须核对SHA-256一致，不将当前构建脚本回填到历史源码。 GitHub上传会将括号规范化为点，发布附件采用独立的ASCII连字符文件名（如27.1-1B36），保留本地构建文件名并核对两者SHA-256相同。
- SDK工具输出可能随版本调整：aapt2 37的最低SDK字段为`minSdkVersion`（旧版为`sdkVersion`）；apksigner可用`V2 Signer: certificate SHA-256 digest`，不能固定匹配`Signer #1`。签名检查及证书比较应解析实际字段，不因检查脚本格式不兼容重编APK；不在日志打印签名别名或其他凭据。

## 30. 参考移植、语言守护与配置草稿（2026-10-05）

- 动效与设计语言以 FuyaoPhotos 的已有源码为对齐依据。移植须记录固定提交、路径、许可证和实际适配；优先整段复用或调用原库，不以自行重画、跨框架公式仿制冒充原样移植。已有 miuix 玻璃实现保留，年代后端与现代后端边界不变。
- 主题展开和删除粒子沿用 FuyaoPhotos 的参数与算法；主题展开对接既有 appearance generation 事务，语言切换仍走原配置重建链路。截图失败回退现有淡入淡出，不跳过真实写入。关闭应用动态效果或系统动画时停止应用过渡，原生控件仍由各自库处理。
- 配置详情默认选中“有差异”；每个源配置独立保存筛选和编辑草稿。修改语言与移除条目先改草稿，明确另存后生成新 ID 并保留原配置；不因草稿编辑写入实际应用语言。空配置不保存。返回、切换配置、切换主标签或外部入口离开前，有未保存更改必须提示保存、放弃或继续编辑；取消预测返回手势不修改草稿。
- 删除粒子仅暂留不可交互的视觉副本，有数量上限和到期清理；真实删除不等待动画回调，失败保持原条目可操作。JSON 导出在打开系统选择器前暂存快照，取消清理暂存；导入沿用 V1/V2 既有语义，不能把缺失条目转成跟随系统。
- 语言守护不得通过常驻通知实现。使用现有 Shizuku 或 libsu 独立 daemon，在特权服务内每30秒核对成功设置过的应用语言；应用进程内包变化事件只用于提前检查，不宣称其能独立于进程长期运行。设备、Shizuku或特权服务重启后需重新连接，设备行为与 OEM 存活率以真机验收为准。
- 守护目标只来自成功语言写入，显式跟随系统也可守护；后台核对与手动修改串行，防止旧目标覆盖新选择。无连接、持久化失败或待关闭状态必须如实展示；未确认 daemon 停止前不得显示已关闭。Root 授权只从用户明确点击入口触发，不在后台自动弹出新授权。
- 手动写语言前先持久化按包的未完成标记，预写失败不得执行Binder；成功目标与清除标记同次提交。重启发现未完成标记时暂停守护，不能用旧目标覆盖已生效的新选择；对应应用再次明确设置成功后才清除。daemon守护直接使用所捕获用户ID，不能在校验与写入之间重新取活动用户。暂时缺包跳过并保留目标，不将权限失败混为缺包。
- 快捷设置磁贴点击后收起控制中心，进入当前前台应用在 FuyaoLocale 中的语言详情，不循环切换置顶语言。复用特权任务读取，过滤本应用与 SystemUI，支持冷启动与现有 Activity 的新 Intent；API34以上使用 PendingIntent 的 startActivityAndCollapse。

## 31. 设置分类与页面对齐（2026-10-05）

- 设置按语言、语言守护、应用列表、外观、动态效果和浏览操作六类呈现，并以一个「关于」选项集中承载版本和项目资料。手机使用二级目的地，宽屏采用 280dp 分类栏与内容并排，阈值 840dp，宽度上限 1120dp，大字号回单栏。
- 分类目的地接现有唯一NavController，不另建业务树或导航控制器；重复点击不堆叠同级页面，返回回到设置首页。设置仍即时保存，不引入照片编辑器的保存草稿语义；配置编辑继续遵循第30节独立草稿约定。
- 设置表单分组和宽屏导航沿用 FuyaoPhotos 的布局来源，主题适配集中在设计系统。页头、分类和正文复用对应主题的外边距，实际业务状态与操作保持可达。
- Material顶栏保持48dp基准，Expressive保留64dp基准，大字号按真实标题行高增高；状态栏和桌面captionBar取并集。应用名称和包名完整换行，不为压缩条目截断身份信息。

## 32. Fuyao UI 重制的页面与几何契约（2026-10-19）

- 界面重制按 `fuyao-app-ui` 的任务结构和原生控件规范推进，保留现有主题后端、导航、即时偏好与配置草稿语义；不得以统一视觉为由将年代或 miuix 后端换成 Material 控件。
- 常态根页使用 `AppPageHeading` 保留标题和实际操作，免去装饰性卡片及重复说明。应用详情由常驻工具栏管理返回、搜索和应用操作，正文保留真实身份及当前语言。搜索、多选和原生弹层按各自状态呈现。`AppFormSection` 保留一层对应后端的原生分组。
- 宽屏应用工作区的固定栏位与滚动正文统一复用 `AppListDetailRow`，共用主列表列宽和分隔线占位，不在固定栏另加 paneOuterInset 或 paneGap。
- 长应用名、包名、语言名和标签允许完整换行；应用类型元信息不放在图标下的窄槽。系统语言真实行与拖动副本复用同一内容和尾部操作槽，修改任一几何时同步核对另一层。

- 去掉常态原栏后，由 `AppPageHeaderInset` 统一提供现代状态栏与 captionBar 的并集，年代 Scaffold 自己处理系统栏。不要在应用详情列表再插一份顶部安全区；宽屏固定栏与正文共用宿主 padding。
- 校准 FuyaoPhotos 风格时须完整读相关页面及共享组件，确认标题、卡片背景、动作、工作分组和状态，不只复制 token 或抽象口号；原项目局部重复标题不能作为继续重复的依据。

## 33. 连续转场的状态归属

- 首页搜索的页头按钮与输入框分别属于滚动正文和固定栏，过渡在两者共同的 Pager 宿主测量。保留唯一可编辑输入框；触发器离屏、进入多选或窗口尺寸变化时及时释放绘制层。
- 单栏从应用行进入详情时，使用该行真实包名、图标和标题作共享身份。快捷磁贴不借用其他入口的来源；返回只向当次仍可见的原行恢复焦点。列表/详情及宽屏设置继续共用一个 NavHost，预测返回沿用其进度。
- 玻璃指示器绘制读取连续页坐标，选中语义和草稿提交仍取已确认的业务状态。系统语言拖动使用原行尺寸判定换位，抓点缩放只作用于浮层，取消手势保留当前草稿。
- Holo 菜单沿用原 9-patch 边框、内距和上下翻转定位，开合只变换绘制层；收拢阶段立即释放窗口输入，让后续操作获得焦点。
- Holo 和 Lollipop 锚定菜单的触摸命中跟随实际绘制缩放，条目完全显示后才接收新触摸按压。键盘和读屏继续使用原有的焦点及激活路径。关闭应用或系统动效时，年代菜单和对话框直接完成开合。
- 圆角按实际邻接关系核对。分组行的交互反馈随父面板裁切，文字缩进留在反馈以内；玻璃采样层和胶囊共用像素内缩；年代面板沿用原始九宫格的逐角边缘。各层形状来源及独立控件规则见 `docs/android-themes/DESIGN_SYSTEM.md` 第 6 节。

## 34. 页面操作归属与连续过渡

- 首页系统应用显隐归入应用筛选，继续使用原设置值；应用详情的返回、搜索和应用操作由一条常驻工具栏提供。配置行的操作菜单承载导出、删除，长按导出继续可用，删除沿用草稿保护。
- 页切换使用同一 Pager 当前位置，选页语义与配置草稿仍依据实际已确认状态。语言与配置列表的行位置沿稳定标识交接，保留目录、结果和子层各自的滚动位置。语言组共用标题，普通切换由目标层接收输入，预测手势取消不提交。
- 不支持下拉的年代主题保留显式刷新。支持下拉的主题保留手势、键盘和无障碍等价路径。旧式弹层和应用自定义转场按共享动态效果策略降级，原生窗口沿用各后端。
- 搜索清除、筛选图标与计数、未保存提示和忙碌按钮在共享控件内稳定测量。隐藏操作退出点击、键盘及读屏路径。多选复选槽只在转场及选择态占位。顶部、底部栏位和正文让位使用同一动效策略，系统安全区按现有宿主规则消费。
- 对同一配置重新比较时保留上一份成功结果、行键和滚动锚点。刷新或失败期间暂停基于旧结果的行编辑，失败时标明结果状态并允许保留草稿重试。切换配置时按实际配置 ID 隔离结果。

## 规则维护

- 只记录可公开的项目约定，使用仓库相对路径和脱敏示例。个人设置、真实设备标识、凭据、内部地址及现场运维记录留在仓库外。提交前核对差异及引用文件，保留必要的验证与安全约束。
