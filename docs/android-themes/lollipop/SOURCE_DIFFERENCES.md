# Android 5.0 Lollipop：资源来源与适配边界

资源基准为 AOSP `frameworks/base` `android-5.0.0_r1`（提交 `ba35a77c7c4494c9eb74e87d8eaa9a7205c426d2`）。原始资源包、单文件 SHA-256、字体与转换规则见 [import-spec.json](import-spec.json)、[asset-manifest.json](asset-manifest.json) 和 [FONT_NOTICE.txt](FONT_NOTICE.txt)；`Ripple`、`RippleBackground`、`RippleDrawable`、`Switch` 与 `ViewConfiguration` 的上游源码及哈希见 [framework-sources.json](framework-sources.json)。

## 1. 原始框架配色与第十一轮应用配色

AOSP 5.0 默认框架色表如下（原版纹理与逐帧图片按原字节保留，XML 仅做前缀、属性命名空间与状态 ID 适配；字体使用同提交的 Roboto Regular/Medium/Bold，中文等缺字走运行系统字体回退）：

| 角色 | 浅色（Light） | 深色（Dark） | AOSP 依据 |
| --- | --- | --- | --- |
| 页面背景 | `#EEEEEE` | `#303030` | `background_material_*` |
| 框架默认顶栏主色 | `#BDBDBD` | `#212121` | `primary_material_*` |
| 框架默认系统栏深色 | `#757575` | `#000000` | `primary_dark_material_*` |
| 强调色 | `material_deep_teal_500` | `material_deep_teal_200` | `accent_material_*` |
| 浮动对话框背景 | `#EEEEEE` | `#424242` | `Theme.Material[.Light].BaseDialog` |
| Ripple 资源色 | `#40000000` | `#40FFFFFF` | `ripple_material_*` |

**第十一轮应用级配色覆盖**：在不改动任何固定 5.0 原始文件的前提下，本应用通过自有的 `material_classic_profile.xml` 为初代 Material 主题指定了靛蓝主色 `#3F51B5` 与深色状态栏 `#303F9F`（替代上表默认的灰色顶栏），控件强调继续沿用 5.0 原版资源。Toolbar 与顶部标签使用白色文字与图标，搜索与命名图标跟随栏内前景色；打开菜单和对话框时恢复正文前景色。纸面层级由 `ThemeSpec` 声明：卡片/分组 `2 dp`、顶栏 `4 dp`、菜单 `8 dp`、对话框 `24 dp`（覆盖默认框架的 `16 dp`），普通应用/语言/配置列表与关于页分节保持连续，不包逐行卡片。

## 2. 控件与状态动画

- **按钮**：按 `Widget.Material.Button` 保持 `48 dp` 最小高度、`88 dp` 最小宽度、`4 dp / 6 dp` 背景内缩与 `2 dp` 圆角；静止阴影 `1 dp`，按下抬升 `2 dp`（`100 ms` 过渡、抬起延迟 `100 ms`）；文字按钮为 `14 sp` Medium 大写。
- **复选框、单选框与开关**：复选框和单选框保留 `32 dp` 原图与 `16` 帧（每帧 `15 ms`）状态动画；开关保留 `12` 帧图像并沿用 `Switch.java` 的 `250 ms` 滑块平移动画，几何边界按原图 padding 和 `opticalInsets` 计算，支持点击、拖动、RTL 与取消（取消不提交状态）。手势由 Compose 识别。
- **私有属性与状态 ID 处理**：`colorSwitchThumbNormal` 属于私有框架属性，运行资源改为应用内 `lollipop_colorSwitchThumbNormal` 并继续绑定原版 Light/Dark selector。原开关的 `disabled-off` 与 `normal-off` 共用 `off` 状态 ID，因此仅对该 `animated-selector` 局部忽略不适用的 `DuplicateIds` 静态检查，原文与转换过程均保存在清单中。
- **进度条与输入框**：进度指示使用原版 vector、animator、`pathInterpolator` 与水平层列表，交由当前 Android 系统解析调度。输入框使用原版未激活/激活下划线图片、`18 sp` 文字和强调色光标，文本编辑、选区、IME 与无障碍由 Compose 管理。

## 3. Ripple 移植

`LollipopRipple` 从固定的 `Ripple.java` 和 `RippleBackground.java` 移植而来：

- 保留 `80 ms` 进入延迟、基于半径与密度的加速度方程、`333 ms` 透明度退出、对数退出曲线与背景透明度阶段。
- 热点随指针位置更新并限制在目标圆内，绘制层按原逻辑取资源 alpha 的一半。
- 指针监听不消费业务手势，取消触摸不会误触发点击；每次按压独立保留一个波纹（最多 `10` 个），节点移出时自动取消动画任务。
- 底层通过 Compose `Canvas` 与 Compose 生命周期驱动（不调用现代 `RippleDrawable`），减弱动效随 Compose 动画时钟缩放。原版 RenderThread、GPU 混合及逐帧视觉一致性尚未在 API 21 设备上对照。

## 4. 页面栏位、弹窗与适配

- **顶栏与标签**：顶栏高度按原版限定符解析（标准 `56 dp`），顶部标签按 `Widget.Material.ActionBar.TabText` 使用 `12 sp` 粗体，与现有导航及回顶状态共用；宽屏主从共用一套标签，缩窄后保留已选详情。
- **无障碍调整**：原版 `20 dp` Toolbar 标题按 `20 sp` 处理以响应系统字体缩放，长标题和长标签允许换行；导航图标触控区域不小于 `48 dp`。
- **对话框与菜单**：对话框采用 `2 dp` 圆角、`24 dp` 横向留白、`18 dp` 顶部留白，按钮顺序为“左取消、右确认”，大字号下允许换行；动效沿用 `Animation.Material.Dialog` 实际引用的 `popup_enter/exit_material`（`150 ms` 三次减速淡入淡出，不叠加 Holo 缩放）。Popup 使用 `2 dp` 圆角与 `48 dp` 菜单行，由 Compose `Popup` 提供现代焦点与屏边避让。
- **消息反馈、图标与滚动条**：反馈采用 5.0 的 `toast_frame` 与文字样式在应用内排队展示，同时保留页面持久的重试和错误入口。Search、Back、Overflow、Refresh、SelectAll 等通用命令和设置/增删/排序等操作均取自同提交的框架图标并统一着色（收藏使用 Material 星形），完整映射见 `LollipopIcons.kt`。滚动条沿用全年代一致的 `300 ms` 停留 + `250 ms` 淡出参数；共享 Drawable 绘制器在外部合成 alpha，不通过 `setAlpha(255)` 冲掉原始状态子项的透明度。

## 5. 验证边界

源码、资源链接、专项测试与打包记录见同目录 [ACCEPTANCE.md](ACCEPTANCE.md) 及上级[验收记录](../ACCEPTANCE.md)。真机体验、历史系统、字体缩放、RTL、输入法、窗口缩放与动态像素对照均为 `UNVERIFIED`；Debug 构建内的 Theme Gallery 仅用于辅助人工核查。
