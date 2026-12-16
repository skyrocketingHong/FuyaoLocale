# 主题家族与组件契约

Fuyao Locale 提供七个 Android 时代设计语言家族和一个 miuix 扩展家族，共 8 个一级选项、11 个稳定变体。浅色、深色与跟随系统模式独立于主题。家族决定整体设计语言，变体区分同家族内不同版本资源，后端负责实际控件呈现。

## 1. 主题目录与持久化

| 家族 | 默认变体 | 兼容变体 | 控件后端 |
| --- | --- | --- | --- |
| 经典 Android | `GINGERBREAD` | `ECLAIR`、`FROYO` | Classic（内部 `AppControlFamily.Eclair`） |
| Honeycomb | `HOLO_HONEYCOMB` | 无 | Holo 共用机制，使用独立 Android 3.0 SDK 资源 |
| Holo | `HOLO_ICS` | `HOLO_KITKAT` | Holo 共用机制，各版本资源独立映射 |
| Material | `MATERIAL_LOLLIPOP` | 无 | Lollipop，固定 5.0 框架资源加应用主色配置 |
| Material Rounded | `MATERIAL_ROUNDED` | 无 | 原生 Material 2 |
| Material You | `MATERIAL_YOU` | 无 | 常规 Material 3 |
| Expressive | `MATERIAL3_EXPRESSIVE` | 无 | 原生 Material 3 Expressive |
| miuix | `MIUIX` | 无 | 原生 miuix |

- **向后兼容的存储键**：`ThemeVariant` 是 `AppThemeStyle` 的类型别名，`ThemeBackend` 是 `AppControlFamily` 的类型别名；原有枚举名与九个旧存储字符串保持不变。`app_theme` / `style` 是当前变体的唯一持久化键，所属家族由目录映射反推。遇到未知值时界面回退到 Material You，初始化阶段不改写磁盘原值。
- **家族记忆与排序**：`last_variant.FAMILY` 记录每个家族上次使用的变体。切换主题时会在同一次编辑中同时写入离开与进入家族的变体，确保从未写过新键的旧安装也能恢复原本的 Froyo 或 KitKat。界面排序独立于当前选中项：Android 家族按参考版本升序排列，家族内变体同样按版本升序，miuix 作为扩展风格单独分组。选中当前家族时保留当前变体，切换到其他家族时优先恢复有效历史记录（跨家族错误记录会在读取时丢弃），首次进入才落到默认变体。
- **选择器与事务**：设置里按“早期 Android / Material 体系 / 扩展风格”分组，只有经典 Android 和 Holo 显示二级细节入口。外观事务在选择窗口完全关闭后再提交；如果提交失败，界面收敛回磁盘实际保存的状态，同时保留两项独立效果的最新设置。

## 2. 八类主题规格

`AppThemeProvider` 是唯一的生产主题分发入口。各原生主题通过 `AppUiThemeValues` 生成一份 `ThemeSpec`，业务页面只通过 `AppUiTheme` 读取中立令牌：

| 规格 | 数据类型与用途 |
| --- | --- |
| Color | `AppPalette`：文字、选中状态、表面、警告色及对应前景色 |
| Typography | `AppTextStyles`：标题、正文、元信息与标签字号，兼容系统字体开关 |
| Shape | `AppShapeTokens`：行、分组、卡片、按钮、输入框与对话框圆角；胶囊按高度比例解析，miuix 保留连续曲率（squircle），复古控件读取原框架资源 |
| Spacing | `AppSpacingTokens`、`AppUiMetrics`：内容边距、行外距、分组间距、图标槽、标题与标签高度、主从栏间距 |
| Elevation | `AppElevationTokens`：Material 纸面层级与 M2 原生 Surface，现代主题按自身表面规则呈现 |
| Motion | `AppMotionTokens`：选中反馈、批量栏入场与选择窗口动画；复古窗口曲线来自固定版本框架，M2/M3/miuix 保留原生动效 |
| Icon | `AppIconTokens`：命名图标来源与动作、标签、身份图标尺寸；应用列表中的真实图标由业务层提供 |
| Component | `AppComponentTokens`：工具栏操作、筛选、多选及其他控件表现策略 |

`ThemeSpec` 只存纯数据。Drawable、交互源、动画状态和回调都留在具体控件实例内管理。复古年代缺少对应图标时，按既有的文字动作或菜单规则处理，不从其他年代借用资源。

## 3. 十二类统一组件与页面接线

| 组件类别 | 统一入口与实现说明 |
| --- | --- |
| 按钮 / 图标按钮 | `AppControls`、`AppToolbarIconButton`；按原生 M2/M3/miuix 与各复古后端穷尽分发 |
| 输入框 / 搜索栏 | `AppSearchField`、`AppSearchableTopAppBar`；M2 使用独立中性圆润输入面 |
| 布尔设置 / 开关 | `AppBooleanPreference`；整行无障碍语义与 Checkbox/Switch 同步适配 |
| 复选框 / 单选框 / 选项行 | `AppCheckbox`、`AppRadioButton`、`AppLocaleChoiceRow`、`AppChoicePreference` |
| 表面 / 卡片 / 分组 | `AppSurface`、`AppCard`、`AppPanel`、`AppSectionSurface`；普通业务列表保持连续 |
| 列表行 | `AppListRow`、`AppSettingsRow`、`AppReorderRow`；业务层只传入应用数据、语言状态与回调 |
| 顶栏 / 工具栏操作 | `AppTopAppBar`、`AppToolbarActions`、`AppSelectionScaffold`；业务页不直接判断后端类型 |
| 导航栏 / 侧边导航 | `AppNavigationBar`、`AppNavigationRail` 自行判断是否适用，共享唯一导航状态 |
| 顶部标签 | `EclairTopTabs`、`HoloTopTabs`、`LollipopTopTabs`；栏位固定，共用同一分页状态 |
| 对话框 / 弹层 / 菜单 | `AppAlertDialog`、`AppModalBottomSheet`、`AppDropdownMenu`；关闭完成后再提交选择 |
| 提示条 / 消息反馈 | `AppSnackbarHostState`、`AppSnackbarHost`；走原生 M2/M3/miuix 或复古消息队列 |
| 进度指示器 | `AppCircularProgressIndicator`、`AppLinearProgressIndicator`；使用复古原资源或现代/Expressive 组件 |

- `AppListDetailLayout` 只接收列表与详情内容槽，负责对齐主从两栏和共用标签，页面模型和业务操作留在业务层。
- `AppInfoSection` 承载设置页中「关于」的连续分节；`AppDragSurface` 只负责系统语言拖动时的副本外观，排序状态、坐标、尺寸与草稿仍由系统语言页持有。
- 业务行组件只向通用行传入文字、图标和回调。排序同时提供循环切换与直接选择回调，由设计系统决定显示为筛选标签还是菜单。传统窗口通过工具栏提供可见刷新入口，现代后端保留原生下拉刷新。

## 4. 状态隔离与架构边界

- 全应用共用一个 `NavController`；`HorizontalPager` 只滑动正文内容，固定顶栏和导航栏保持不动。
- 页面模型继续按页面、模型类型与自定义 key 隔离；相邻页可以预览状态，但返回手势和一次性 UI 事件只交给当前活动页。
- 切换主题不会重建业务 ViewModel、不会重新弹权限框、不会重扫应用列表，也不会清空系统语言草稿。
- Material 2 弹层使用原生 `ModalBottomSheetLayout`，关闭动画期间保持窗口挂载；如果中途重新打开则取消旧关闭，关闭完成回调只在彻底隐藏后触发。
- 运行 `python3 tools/verify_theme_boundaries.py` 可静态核对业务页面没有按主题后端做分支判断或直接依赖原生控件库，且设计系统层没有反向依赖业务 ViewModel。窗口尺寸查询（Jetpack Adaptive）属于导航布局输入，允许在页面层使用；设置里的效果可用性提示属于真实产品状态。

最新测试与构建结果见[验收记录](ACCEPTANCE.md)，真机与视觉核对项见[手动验收清单](MANUAL_CHECKS.md)。

## 5. 控件细则（六项反馈修订后）

- **版本标注**：所有主题和变体的名称与说明都标明完整名称和 Android 版本（如 Ice Cream Sandwich，不缩写为 ICS）。miuix 不对应某个历史 Android 版本，标注的 `Android 13+` 指本应用的最低系统要求。
- **底栏形态切换**：玻璃底栏与普通底栏切换时，`BottomDockFormState` 会保留正在退场的旧底栏，等它完全滑出后再切换后端并滑入新底栏；连续反向切换会立即更新目标，退场过程中玻璃采样保持到动画结束，页面内容树不重复创建。
- **开关拖动与点击**：设置行将真实状态回调直接交给滑块，并去掉子控件多余的无障碍节点和焦点，整行依然可点击。M2 和 miuix 使用原生拖动，Lollipop 使用复古后端拖动；Holo 与 M3 共用连续拖动、松手提交和取消复位逻辑。Holo 滑块按文字与 9-patch 内边距测量并用同一边界绘制。由于 AndroidX Material 3 `1.5.0-alpha27` 的 `Switch` 源码尚未补齐 `Swipeable`，本应用在其 52×32 dp 轨道、状态色和 `MotionScheme` 基础上补充了连续拖动。
- **页边距统一**：各主题内容边界以 `AppUiTheme.spacing.contentInset` 为准——经典 Android `15 dp`、Honeycomb `6 dp`、Holo `8 dp`、Material 系列与 miuix `16 dp`。普通行的外距加内距等于内容边界，分类标题与关于正文共用同一基准；弹窗保留各自窗口的内距，不与页面外距重复叠加。
- **页面标题与工具栏**：常规根页面使用 `AppPageHeading` 承载标题与必要操作；应用详情页由一条常驻工具栏管理返回、搜索和应用操作，正文只展示应用信息、当前语言和目录。四个主页面共用分页，「关于」作为设置内的子页呈现。

## 6. 嵌套轮廓与圆角规则

处理圆角时先区分三种情况：同一表面的多层绘制、等距嵌套的表面、以及独立控件。同一表面的背景、选中反馈、裁切和阴影共用同一轮廓；等距嵌套的内外表面用外半径减去实际内缩距离，再套用组件最小半径；与外框接触方式不同的四个角分别计算。

| 场景 | 外轮廓与内缩 | 四角处理与边界 |
| --- | --- | --- |
| 设置分组 | M3 分组取主题的 `shapes.large`，M2 取分组令牌；行反馈到分组边缘的内缩为 `0 dp`，`4 dp` 水平留白属于行内容。 | 由父表面统一裁切。首行受上两角约束，末行受下两角约束，单行受四角约束；中间行与独立普通设置行可用直角。 |
| 独立列表行 | 应用列表、语言选项与系统语言拖动副本取主题的 `shapes.row`，同一行的填充、反馈与拖动阴影共用边界（内缩 `0 dp`）。 | 四角统一取行圆角令牌。miuix 使用库自带连续曲线及系统回退；复古列表由原始 selector 绘制。行内应用图标保持原图形状，徽章保持自身形状。 |
| 玻璃底栏 | 静态外框高 `64 dp`，采样层与选中胶囊四边内缩 `4 dp`；首末标签按实际像素宽度定位，RTL 下左右镜像。 | 四角为胶囊轮廓，常规宽度下外半径 `32 dp`、内半径 `28 dp`，无额外固定下限，尺寸缩小时随短边自适应；中间标签与独立胶囊按自身边界绘制。 |
| 搜索转场 | 过渡外壳与输入框图层之间内缩为 `0 dp`，共用当前帧的裁切路径，首末帧分别由真实按钮和输入框绘制。 | M3 与 miuix 输入框按实际高度取胶囊形，M2 取输入形状令牌，复古输入框保留框架资源，无额外最小半径。 |
| 窗口与面板 | 原生对话框与底部面板沿用各后端外框；复古窗口按原始 9-patch 边框与内距确定内容区域。 | Holo 全框对话框按 Drawable 圆角裁切。使用不对称 9-patch 的菜单和旧式弹窗分片，只在均匀内区画正文底色和行反馈，由原图负责边带颜色和透明度。贴底 M2 面板只保留两个上圆角，底角为 `0 dp`。 |
