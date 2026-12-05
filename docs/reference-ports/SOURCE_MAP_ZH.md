# 参考项目与移植来源

[English](SOURCE_MAP.md)

以下源码于 2026-10-05 核对。固定提交用于定位实际审读的代码，不表示已完成设备或视觉验收。

| 来源与固定提交 | 核对的实现 | 接入情况 |
| --- | --- | --- |
| [Nagram，b8db62a](https://github.com/NextAlone/Nagram/tree/b8db62a65e1e4dee34d92bff412548ef628ddb06) | `TMessagesProj/src/main/java/org/telegram/ui/Components/SnowflakesEffect.java`、`FireworksEffect.java`；`tw/nekomimi/nekogram/settings/NekoGeneralSettingsActivity.java` | 已审读。Java View/Canvas 实现依赖 Telegram 专有绘制与工具类，未自行绘制 Compose 仿品。 |
| [Nagram-iOS，5b72e0f](https://github.com/NextAlone/Nagram-iOS/tree/5b72e0fb7dcbc762568f567c823485e42d32e4d7) | `Nagram/Settings/NagramBottomBarSettings.swift`、`Nagram/SettingsUI/NagramBottomBarSettingsController.swift`、`submodules/ConfettiEffect/Sources/ConfettiView.swift` | 已审读。UIKit、CALayer 及 Telegram Display 不是 Android 组件；所核对源码树未提供根许可证，未复制项目自有代码。 |
| [Telegram Desktop，d8594c0](https://github.com/telegramdesktop/tdesktop/tree/d8594c011756265de4385408540bd9f7c787a003) | `Telegram/SourceFiles/ui/effects/drifting_particles.cpp`、`settings/sections/settings_chat.cpp`、`window/themes/window_theme.cpp` | 已审读。未将 C++、Qt 粒子和桌面主题机制自行改写为 Compose 仿品。 |
| [FlClash，4b59eca](https://github.com/chen08209/FlClash/tree/4b59eca853778d4e7be3de26589252889c899bc5) | `lib/common/backup.dart`、`lib/providers/actions/backup.dart`、`lib/providers/actions/profiles.dart`、`lib/views/theme.dart` | 已审读。Flutter、Riverpod、ZIP 备份及数据库格式与语言 JSON 不同，保留既有 V1/V2 严格校验语义。 |
| [AppMarket，af34ee9](https://github.com/YXBwbWFya2V0/AppMarket/tree/af34ee9c3b3c8794b27536ae680f4dc3f335f9a9) | `app/shared/src/commonMain/kotlin/com/app/market/ui/component/SegmentedCard.kt`、`ui/screen/ThemeSettingsScreen.kt`、`ui/navigation/MainScreen.kt` | 已审读。固定源码树没有根 LICENSE，未复制项目自有组件；继续使用已有许可明确的 miuix 组件及连续列表。 |
| [IntentX，5870f2f](https://github.com/wxxsfxyzm/IntentX/tree/5870f2f849c4b17518444518f9bc8a8f7e2972e7) | `app/src/main/java/io/github/wxxsfxyzm/intentx/framework/intent/DocumentAccess.kt`、导入导出 ViewModel、`ui/animation/predictiveback/` | 按 GPL-3.0 移植 DocumentAccess，仅调整包名、注入、上限常量与缓存前缀。保留 8 KiB 分块读取、1 MiB 上限、UUID 暂存导出与清理。其预测返回策略依赖 miuix-nav 0.9.4，不将其描述为可直接放入 Navigation Compose 的移植。 |
| [LibChecker，d0d2f7b](https://github.com/LibChecker/LibChecker/tree/d0d2f7bc855f7d853d3d6773257a8eae8fa7d76c) | `app/src/main/kotlin/com/absinthe/libchecker/data/app/LocalPackageChangeObserver.kt`、快照处理和主题过渡 | 按 Apache-2.0 适配包事件接收与一秒队列合并。生命周期归属改为应用进程，并区分更新中的移除与卸载；该观察器本身不能在进程退出后继续工作。 |
| [FuyaoPhotos，eaf3172](https://github.com/skyrocketingHong/FuyaoPhotos/tree/eaf3172c1aecdd67df80bdec16f45a6d852bf8e4) | Android 的 `PhotoMotion.kt`、`ThemeReveal.kt`、`DissolvingRow.kt`、`ParticleMotion.kt`、`PhotoMotionTokens.kt`、`LensProfilesScreen.kt`、`EditorScreen.kt` | 按 AGPL-3.0-only 移植动态偏好、粒子方程、参数、绘制与数值夹具，仅调整命名空间和偏好读取。圆形主题展开拆成捕获与展开两步，对接已有带代次校验的事务。详情转场保留 180ms 淡化、300ms 缩放及 0.96 比例，预测进度由 Navigation Compose 控制。 |

## 本项目接线

- 设置与页面布局以相同提交的 `FuyaoPage.kt`、`FuyaoFormSection.kt`、`FuyaoDesign.kt`、`FuyaoAdaptivePage.kt` 和 `SettingsScreen.kt` 为来源。保留 20dp 现代内容边界、280dp 分类栏、840dp 双栏阈值及 1120dp 设置宽度上限；FuyaoLocale 保留真正的顶部任务卡，由卡片承载唯一标题、说明和真实操作，移除重复原始顶栏；功能标志适配语言业务，工作列表保持连续，表单由各主题原生容器呈现。这些页面结构是面向语言管理的适配，不是原页面的逐项复制。现有唯一 NavController、即时偏好和独立配置草稿语义继续保留。
- `data/system/DocumentAccess.kt` 负责有界文件传输，`ConfigurationsViewModel` 持有 IO 与暂存导出标识，既有 Store 继续负责配置校验和持久化。
- `ui/designsystem/AppMotionPolicy.kt`、`AppThemeReveal.kt`、`motion/` 与 `ui/components/DissolvingRow.kt` 保存 FuyaoPhotos 移植。已有玻璃 shader 和弹簧参数继续来自此前的 miuix 与 AndroidLiquidGlass 移植。
- `service/LocaleGuardPackageObserver.kt` 保存 LibChecker 适配。语言守护协调器与 daemon 通过既有 Shizuku、libsu 特权入口实现，这部分是新的业务功能，不宣称为上游 UI 原码。
- 配置草稿区分显式跟随系统与不纳入配置。另存产生新 ID，编辑不调用语言 Binder；有修改离开前必须明确处理。
- 界面动态效果、主题展开、删除粒子和预测返回呈现分别设置，实时响应系统动画设置；原生控件内部行为仍由对应组件库负责。

完整许可与归属见 [NOTICE](../../NOTICE)、[GPL-3.0](../../LICENSES/GPL-3.0.txt)、[Apache-2.0](../../LICENSES/Apache-2.0.txt) 和 [AGPL-3.0](../../LICENSE)。

## 运行边界

无通知语言守护在特权 daemon 内每 30 秒核对一次。应用进程存活时，包变化广播可提前触发核对。Shizuku 停止、设备重启、本应用更新或 Root 连接不可用时需要重新连接。Root 授权仅从设置中的明确操作发起。源码与构建检查不能证明 OEM 后台存活率、前台任务识别、预测手势或视觉一致性。
