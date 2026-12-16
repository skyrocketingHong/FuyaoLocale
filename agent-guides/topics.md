# FuyaoLocale 专项约定

路径相对仓库根。各节为项目约束，任务跨主题时合并适用。

## 语言选择、系统语言、特权服务、中文与 Unicode

### 3. 特权服务与数据层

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

### 4. 系统语言 Tab 的实现事实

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

### 5. `zh-CN` 缺失问题与正确处理方式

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

### 6. 国旗与 Unicode 坑

- 语言徽章统一复用 `ui/components/LocaleBadge`，不要在页面中重复实现国旗逻辑。
- 有地区码时使用 Unicode Regional Indicator 组合生成国旗；没有可映射地区时回退到语言字母徽章。
- 不要把 emoji 图片或字体文件打包进 APK。Android 系统字库负责渲染 emoji；空白问题通常是错误的 Unicode 转换、只取了前两个字符或把 `zh-CN` 当成普通文本，而不是简单地缺少图片资源。
- 三字母语言代码不能截断为两个字符；字母徽章应按完整语言代码或已有统一缩略策略显示。
- 国旗显示必须在真机上验证；本项目曾在 HyperOS 截图中出现空白国旗，但 Rime 输入法能显示，说明不能直接归因于系统屏蔽 emoji。

## Compose、AIDL、资源与构建易错项

### 7. 关键踩坑记录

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

## APK 命名、构建与历史版本

### 22. APK文件命名（2026-09-08）

- 四种构建类型统一为 `<应用名>-<实际包名>-<营销版本>(<BuildNumber>)-<ABI>-<variant>.apk`，版本段如 `27.2(1C82)`，字段分隔使用连字符。版本合并展示，不再在文件名重复列bn/vn/vc；APK内部versionName/versionCode规则不变。应用名前缀取rootProject.name（FuyaoLocale），包名保留变体自身后缀。
- 通过AGP公开 `VariantOutput.outputFileName` 和惰性Provider设置；metadata与打包任务共享文件名，不用doLast/mv事后改名。包名来自variant.applicationId，营销版本来自appMarketingVersion，BuildNumber使用既有同次构建序号；help/配置不能分配新编号。
- 使用android.splits.abi生成arm64-v8a、armeabi-v7a、x86、x86_64四个独立APK并保留universal；每种构建类型5包，四种类型共20包。output.filters保留Android正式ABI标识；文件名也保留x86_64正式拼写；字段分隔符使用连字符，ABI名称中的下划线不替换。其他split过滤条件追加标识以避免文件名冲突。
- 取产物或安装时读取当前output-metadata.json；需要通用包时按空filters选择universal，不能默认取elements[0]。不用固定app-release.apk或可能匹配多个旧包的glob；含括号的路径在shell中加引号。四变体及其ABI包在同次构建中共用编号，不单独分配ABI版本码。

- 重建历史提交并发布APK时，使用独立detached worktree和该提交自己的构建配置；历史构建计数只在隔离副本中按已核实的版本恢复，不改当前开发工作区或主计数器。发布标签必须指向构建所用完整提交SHA。原始产物可复制为规范下载名称，但必须核对SHA-256一致，不将当前构建脚本回填到历史源码。 GitHub上传会将括号规范化为点，发布附件采用独立的ASCII连字符文件名（如27.1-1B36），保留本地构建文件名并核对两者SHA-256相同。
- SDK工具输出可能随版本调整：aapt2 37的最低SDK字段为`minSdkVersion`（旧版为`sdkVersion`）；apksigner可用`V2 Signer: certificate SHA-256 digest`，不能固定匹配`Signer #1`。签名检查及证书比较应解析实际字段，不因检查脚本格式不兼容重编APK；不在日志打印签名别名或其他凭据。

## 分类、页面几何、菜单、转场和操作归属

### 31. 设置分类与页面对齐（2026-10-05）

- 设置按语言、语言守护、应用列表、外观、动态效果和浏览操作六类呈现，并以一个「关于」选项集中承载版本和项目资料。手机使用二级目的地，宽屏采用 280dp 分类栏与内容并排，阈值 840dp，宽度上限 1120dp，大字号回单栏。
- 分类目的地接现有唯一NavController，不另建业务树或导航控制器；重复点击不堆叠同级页面，返回回到设置首页。设置仍即时保存，不引入照片编辑器的保存草稿语义；配置编辑继续遵循第30节独立草稿约定。
- 设置表单分组和宽屏导航沿用 FuyaoPhotos 的布局来源，主题适配集中在设计系统。页头、分类和正文复用对应主题的外边距，实际业务状态与操作保持可达。
- Material顶栏保持48dp基准，Expressive保留64dp基准，大字号按真实标题行高增高；状态栏和桌面captionBar取并集。应用名称和包名完整换行，不为压缩条目截断身份信息。

### 32. Fuyao UI 重制的页面与几何契约（2026-10-19）

- 界面重制按 `fuyao-app-ui` 的任务结构和原生控件规范推进，保留现有主题后端、导航、即时偏好与配置草稿语义；不得以统一视觉为由将年代或 miuix 后端换成 Material 控件。
- 常态根页使用 `AppPageHeading` 保留标题和实际操作，免去装饰性卡片及重复说明。应用详情由常驻工具栏管理返回、搜索和应用操作，正文保留真实身份及当前语言。搜索、多选和原生弹层按各自状态呈现。`AppFormSection` 保留一层对应后端的原生分组。
- 宽屏应用工作区的固定栏位与滚动正文统一复用 `AppListDetailRow`，共用主列表列宽和分隔线占位，不在固定栏另加 paneOuterInset 或 paneGap。
- 长应用名、包名、语言名和标签允许完整换行；应用类型元信息不放在图标下的窄槽。系统语言真实行与拖动副本复用同一内容和尾部操作槽，修改任一几何时同步核对另一层。

- 去掉常态原栏后，由 `AppPageHeaderInset` 统一提供现代状态栏与 captionBar 的并集，年代 Scaffold 自己处理系统栏。不要在应用详情列表再插一份顶部安全区；宽屏固定栏与正文共用宿主 padding。
- 校准 FuyaoPhotos 风格时须完整读相关页面及共享组件，确认标题、卡片背景、动作、工作分组和状态，不只复制 token 或抽象口号；原项目局部重复标题不能作为继续重复的依据。

### 33. 连续转场的状态归属

- 首页搜索的页头按钮与输入框分别属于滚动正文和固定栏，过渡在两者共同的 Pager 宿主测量。保留唯一可编辑输入框；触发器离屏、进入多选或窗口尺寸变化时及时释放绘制层。
- 单栏从应用行进入详情时，使用该行真实包名、图标和标题作共享身份。快捷磁贴不借用其他入口的来源；返回只向当次仍可见的原行恢复焦点。列表/详情及宽屏设置继续共用一个 NavHost，预测返回沿用其进度。
- 玻璃指示器绘制读取连续页坐标，选中语义和草稿提交仍取已确认的业务状态。系统语言拖动使用原行尺寸判定换位，抓点缩放只作用于浮层，取消手势保留当前草稿。
- Holo 菜单沿用原 9-patch 边框、内距和上下翻转定位，开合只变换绘制层；收拢阶段立即释放窗口输入，让后续操作获得焦点。
- Holo 和 Lollipop 锚定菜单的触摸命中跟随实际绘制缩放，条目完全显示后才接收新触摸按压。键盘和读屏继续使用原有的焦点及激活路径。关闭应用或系统动效时，年代菜单和对话框直接完成开合。
- 圆角按实际邻接关系核对。分组行的交互反馈随父面板裁切，文字缩进留在反馈以内；玻璃采样层和胶囊共用像素内缩；年代面板沿用原始九宫格的逐角边缘。各层形状来源及独立控件规则见 `docs/android-themes/DESIGN_SYSTEM.md` 第 6 节。

### 34. 页面操作归属与连续过渡

- 首页系统应用显隐归入应用筛选，继续使用原设置值；应用详情的返回、搜索和应用操作由一条常驻工具栏提供。配置行的操作菜单承载导出、删除，长按导出继续可用，删除沿用草稿保护。
- 页切换使用同一 Pager 当前位置，选页语义与配置草稿仍依据实际已确认状态。语言与配置列表的行位置沿稳定标识交接，保留目录、结果和子层各自的滚动位置。语言组共用标题，普通切换由目标层接收输入，预测手势取消不提交。
- 不支持下拉的年代主题保留显式刷新。支持下拉的主题保留手势、键盘和无障碍等价路径。旧式弹层和应用自定义转场按共享动态效果策略降级，原生窗口沿用各后端。
- 搜索清除、筛选图标与计数、未保存提示和忙碌按钮在共享控件内稳定测量。隐藏操作退出点击、键盘及读屏路径。多选复选槽只在转场及选择态占位。顶部、底部栏位和正文让位使用同一动效策略，系统安全区按现有宿主规则消费。
- 对同一配置重新比较时保留上一份成功结果、行键和滚动锚点。刷新或失败期间暂停基于旧结果的行编辑，失败时标明结果状态并允许保留草稿重试。切换配置时按实际配置 ID 隔离结果。
