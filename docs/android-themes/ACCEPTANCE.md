# Android 主题实现与验收记录

当前代码包含 8 个主题家族、11 个稳定变体；应用、系统语言、配置、设置四个主页面使用固定栏位的正文分页，「关于」收敛在设置中。本文按迭代轮次保留源码、测试与打包记录。当前组件规格见[主题家族与组件契约](DESIGN_SYSTEM.md)，真机与视觉核对见[手动验收清单](MANUAL_CHECKS.md)。

## 第十轮验证记录（历史基线）

| 检查项 | 结果 |
| --- | --- |
| 主题专项 JVM 测试 | **PASS**：34 项全部通过（0 失败 / 0 错误），覆盖资源 ID、主题目录、外观事务、窗口取消、消息队列释放、主从布局与 Lollipop 动画 |
| 离线资源导入测试 | **PASS**：6 项通过，覆盖路径边界、DTD 拒绝、public 声明、私有属性、旋转转换及共享 selector 状态 ID |
| 完整 JVM 测试 | `1B114` 曾 69 项全通；`1B115` 复跑为 68/69 通过，既有配置保存并发用例复现失败（见下文） |
| 四种构建类型 | 产物详情见下方 `1B117` 历史记录 |
| 资源完整性 | **PASS**：Eclair `218 + 17`、Honeycomb `347 + 27`、KitKat `683 + 93`、Lollipop `588 + 165`（运行资源 + 原始参考），全部文件 SHA-256 与清单一致 |
| 修改边界 | **PASS**：相对第十轮初始快照，非 UI 业务文件及 ViewModel 未做改动 |
| 真机与历史原版对照 | **UNVERIFIED**：未连接设备、未运行历史版本 Android；源码与打包结果不代表逐像素、真实语言写入或 OEM 行为验收 |

源码范围、资源核对与产物详情记录在本地 `plans/round-10/` 下的 `scope-validation.json`、`resource-validation.json` 与 `delivery-build-result.json`（仅作本地执行记录，不参与应用运行）。

### 分年代独立覆盖矩阵

- [Android 2.0 Eclair](eclair/ACCEPTANCE.md)：经典标题栏、TabWidget、立体按钮、Checkbox 设置项、可见菜单与底部多选面板。
- [Android 3.0 Honeycomb](honeycomb/ACCEPTANCE.md)：API 11 原始 Holo 资源、独立字体/度量/窗口、平板主从与共用标签（手机布局为现代适配）。
- [Android 4.4 KitKat](kitkat/ACCEPTANCE.md)：固定 4.4 资源、Roboto 字体与渐变背景，复用 Holo 机制但资源映射独立。
- [Android 5.0 Lollipop](lollipop/ACCEPTANCE.md)：初代 Material 配色、逐帧控件、Ripple、Toolbar、顶部标签与淡入淡出弹窗。

每个年代各自填写 `C01–C17`、`O01–O07`、`P01–P10`，合计 136 项记录，源码/构建状态与真机/原版视觉状态分开标注，不从旧主题或历史轮次继承设备验收结论。

### 既有并发测试不稳定项

`ConfigurationEditCoordinatorTest.saveFailureKeepsPendingAndRetrySavesOnlyWithoutReapplying` 在完整测试中出现过保存次数超额：Eclair 阶段出现“预期 1、实际 2”，`1B115` 复跑出现“预期 2、实际 3”。原因是构造时恢复 pending 与随后提交存在并发调度，可能重复进入保存流程。`ConfigurationEditCoordinator` 及该测试与第十轮初始快照完全一致，未改策略也未放宽断言；因此完整测试不记为稳定全绿，主题专项测试与打包结果分开记录。

### 后续设备检查入口

Debug 构建内置了 Theme Gallery，用于在不修改生产外观偏好或设备语言的前提下，集中检查各主题的明暗模式、文案、启用/禁用、按压/焦点、选择控件、输入框、菜单、对话框、长目录和消息反馈（同时保留原 Holo 与 KitKat 调试入口）。

100%/200% 字体缩放、RTL、窄屏/横屏/宽屏、主从窗口缩放、IME、按下后拖出取消、开关拖动/取消、键盘操作和减弱动效仍待实机核查；真实的单应用/批量语言设置、系统语言草稿与配置操作需在主应用内验证。与历史系统做视觉对照时，应保持相同内容、逻辑尺寸和屏幕密度，并单列系统栏、中文字体回退及 Compose 宿主差异。

### 第十轮首次完整产物（`1B117`）

- 版本与数量：营销版本 `27.1`，构建号 `1B117`，`versionCode` `271117`。四种构建类型全部成功，共 20 个 APK（10 个签名包通过 `apksigner` 校验，10 个 Unsigned 包确认为未签名）。
- ABI 分包：每种类型包含 `universal`、`arm64-v8a`、`armeabi-v7a`、`x86`、`x86_64` 五包；文件名保留 `x86_64` 下划线。原生 ELF 架构逐包匹配，同组五包 DEX 内容一致，当时 Release `universal` 包大小为 `9,106,721` 字节。项目没有自有 NDK 源码，按 ABI 分包的是依赖自带的 `libandroidx.graphics.path.so`，因此同组各包体积接近。
- 构建命令：`./gradlew :app:assembleRelease :app:assembleReleaseUnsigned :app:assembleDebug :app:assembleDebugUnsigned --no-daemon`。主题专项测试在 `1B116` 通过，之后仅补齐 Eclair 确定进度条和调试示例，并在 `1B117` 重出四套包。最终产物路径与校验值均从各变体的 `output-metadata.json` 读取。

## 用户反馈修订（`27.2 / 1C86`）

2026-09-08，根据七张反馈截图与后续要求完成八项调整：系统字体与字重兼容、复古窗口不透明内容与原生边框内距、单行顶部标签、Eclair 标题栏菜单、五主页面横滑、应用设置持久化、去除重复的关于页标题，以及四语言关于文案整理。前述“ViewModel 未变化”仅针对第十轮初始验收；本轮 `MainViewModel` 接入了系统应用筛选偏好的读写，语言写入与配置协调逻辑保持不变。

新增八项设置开关，分别控制：复古主题使用系统字体、显示系统应用、显示包名、显示应用类型、显示地区旗帜、横滑切页、双击标签回顶、记住上次页面。关闭双击只停用触摸手势，无障碍和键盘回顶入口继续保留。关于页的项目链接、一个中国原则声明和许可归属保持不变。

- **专项 JVM 测试**：51 项全部通过（0 失败 / 0 错误 / 0 跳过），覆盖主题资源/生命周期、偏好持久化、切页方向/首尾/RTL/启动恢复规则和双击检测。
- **Release 打包**：成功产出 `27.2` / `1C86` / `versionCode 272086`，`universal` 与四个 ABI 共 5 包全部通过签名校验（其余三种构建类型未重打）。
- **资源与格式**：四语言 XML 解析与重名检查、`git diff --check` 均通过。`1C85` 完成 51 项专项测试，随后整理关于页缩进与四语言地区显示声明，并在 `1C86` 重新打 Release，逻辑未再变更。
- **未覆盖项**：本轮未跑完整 JVM 套件（前述配置并发不稳定项状态不变），也未做真机或视觉验收（按要求由用户自行检查）。

测试与构建命令：

```bash
./gradlew :app:testDebugUnitTest \
  --tests '*TopLevelNavigationRulesTest' \
  --tests '*UserPreferencesStoreTest' \
  --tests '*TabDoubleTapDetectorTest' \
  --tests 'ing.fuyaoskyrocket.applocale.ui.designsystem.*' \
  :app:assembleRelease --no-daemon
```

最后更新文案后单独执行 `./gradlew :app:assembleRelease --no-daemon` 产出 `1C86`，并重新核对签名与四语言资源。

## 九主题与正文分页修订（`27.2 / 1C90`）

- **KitKat**：改为白色选中指示与灰阶强调，明亮正文搭配原暗色实体顶栏；原始 4.4 框架蓝色资源原样保留，仅在绘制层对指定控件做白灰调整。
- **Eclair / Froyo**：激活标签使用原橙黄焦点资源；单击立即切页，双击由不消费事件的观察器识别并保留无障碍回顶。Froyo 独立导入 18 项运行资源（主要是下拉按钮禁用/焦点状态与进度动画，两版 Droid Sans 字体相同），详见[Froyo 差异说明](froyo/SOURCE_DIFFERENCES.md)。
- **Material 系列**：初代 Material Design、Material You 与 Expressive 各自对应不同主题与组件策略，详见[Material 系列说明](MATERIAL_GENERATIONS.md)。Expressive 使用官方 `1.5.0-alpha27`（底层 Compose `1.12.0-beta01`）。
- **正文分页**：`HorizontalPager` 与固定栏位分离，移除旧整页 `NavHost` 横移动画，保留唯一 `NavController` 管理主宿主与详情页。各页模型 key 独立，允许预览数据更新，隐藏页不处理返回和一次性事件；宽屏标题与提示按主从两栏展示。
- **系统语言草稿**：初次读取保持幂等，重进页面不会覆盖已有数据和草稿，读取完成时也会保留等待期间的编辑。

验证结果：

1. 49 项专项 JVM 测试全部通过（0 失败 / 0 错误 / 0 跳过），覆盖主题资源/窗口契约、九主题目录、明暗模式、偏好、双击、启动页、分页模型 key 与生命周期边界。该测试在 `1C89` 执行，之后仅补齐系统语言初次读取完成时的草稿保护，再出最终 Release。
2. Release `1C90` / `versionCode 272090` 构建成功，5 个 APK 全部通过签名校验（未重打其余三种变体）。
3. Eclair（218）、Froyo（18）、Honeycomb（347）、KitKat（683）、Lollipop（588）运行资源的 SHA-256、四语言 XML、文档及 diff 格式检查均通过。
4. 未执行设备、模拟器、视觉检查或完整 JVM 套件，前述配置并发不稳定项状态不变。

备注：本机拉取新依赖时遇到全局 Aliyun 镜像证书不匹配，单次构建使用临时 `-I /tmp/fuyao-official-repositories.gradle` 排除该镜像并直连 Google 官方源（未关闭 TLS 校验，未修改全局配置）。专项命令：

```bash
./gradlew -I /tmp/fuyao-official-repositories.gradle :app:testDebugUnitTest \
  --tests '*PageScopingTest' \
  --tests '*TopLevelNavigationRulesTest' \
  --tests '*UserPreferencesStoreTest' \
  --tests '*TabDoubleTapDetectorTest' \
  --tests 'ing.fuyaoskyrocket.applocale.ui.designsystem.*' \
  :app:assembleRelease --no-daemon
```

补齐草稿保护后单独重新执行 `:app:assembleRelease`。

## 第十一轮设计语言家族（`27.2 / 1C98`）

2026-09-09，按获批的 A–E 方案完成分类兼容、八类主题规格、共用语义组件、Gingerbread、Material Rounded 及全家族收敛：

- **目录与兼容**：确立 8 个一级家族、11 个变体；9 个旧存储键原样兼容，经典 Android 默认 Gingerbread，Holo 保留 ICS 蓝色与 KitKat 灰白。离开和进入家族时都会记下有效变体，明暗和动效设置独立保存。
- **职责边界**：业务页面的列表、筛选、工具栏、多选、关于分节、拖动外观和主从布局统一收口到设计系统；架构边界检查通过，本轮开始时已有的 6 个业务 ViewModel 逐字节未变，权限与语言业务逻辑沿用原实现。
- **新增年代与后端**：Gingerbread 固定在 `2.3.7_r1`（319 个运行文件、20 个参考文件、独立字体）；Material Rounded 接入原生 Material 2 `1.11.4`；初代 Material 更新应用配色与纸面层级，原始 AOSP 资源文件未动。
- **测试与资源校验**：55 项专项 JVM 测试全部通过（0 失败 / 0 错误 / 0 跳过，含 6 项新家族/兼容测试），离线资源导入器 6 项测试通过。7 份主题清单合计 2,655 个运行文件与 332 个参考文件全部通过 SHA-256 校验；四语言新增文案、XML 结构与重名检查通过。
- **最终产物**：Release `1C98` / `versionCode 272098` 构建成功，5 个 APK 逐包通过签名、包名/版本/最低 API、ZIP 完整性、原生 ELF 架构与同组 DEX 一致性校验（记录在本地 `plans/round-11/delivery-verification.json`）。Debug 主题图库参与编译验证，其余三种变体未重打。
- **修正与限制**：初次专项测试中旧 Lollipop 系统栏断言仍按灰色检查，已按本轮靛蓝主色更新为 `#303F9F` 并保留浅色图标断言；依赖拉取同样通过 `-I` 临时脚本绕开本机证书异常的 Aliyun 镜像。本轮未跑完整 JVM 套件、未跑设备/模拟器或视觉检查，手动验收项见[手动验收清单](MANUAL_CHECKS.md)。

## 六项反馈修订（`27.2 / 1C100`）

- 主题与变体改为按参考 Android 版本排序，默认值与历史选择不变；四语言全部 19 个目录项都写出完整名称与版本（如 Ice Cream Sandwich），miuix 明确标注 `13+` 为应用运行要求。
- 玻璃/普通底栏切换改为等旧底栏彻底退场后再滑入新底栏，快速反向切换保留最新目标。
- 设置开关行恢复真实回调；Holo 统一滑块测量与填充边界，并补齐连续拖动和松手/取消复位动画；Material 3 基于官方尺寸、配色与 `MotionScheme` 补齐连续拖动；M2、miuix、Lollipop 继续走各自后端。
- 精简关于页文案，保留核心功能、使用条件、地区声明、项目链接与许可；统一同一主题下各页面内容边界与分类/正文对齐，消除重复边距。
- **验证结果**：60 项专项 JVM 测试全部通过；Release `1C100` / `versionCode 272100` 构建成功，5 包签名、版本、原生 ABI、ZIP 与同组 DEX 校验通过；四语言文案、源码边界与 diff 检查通过，6 个业务 ViewModel 保持不变。

真实触摸、动画手感与视觉对齐由用户按[手动验收清单](MANUAL_CHECKS.md)复查。本轮未重跑完整 JVM 套件，前述配置并发不稳定项状态不变；详细记录见本地 `plans/round-11/FEEDBACK_EXECUTION.md` 与 `feedback-delivery.json`。
