[English](SOURCE_MAP.md) · 简体中文 · [README](../../README_ZH.md)

# 参考项目与移植来源

以下上游代码于 2026-10-05 核对。表中固定的提交哈希用于定位实际审读的源码，仅代表代码来源与接线核查，不等同于真机或视觉验收。

| 上游项目与固定提交 | 审读的文件 | 实际接入情况 |
| --- | --- | --- |
| [IntentX（`5870f2f`）](https://github.com/wxxsfxyzm/IntentX/tree/5870f2f849c4b17518444518f9bc8a8f7e2972e7) | `app/src/main/java/io/github/wxxsfxyzm/intentx/framework/intent/DocumentAccess.kt`、导入导出 ViewModel、`ui/animation/predictiveback/` | 按 GPL-3.0 移植 `DocumentAccess`，仅改包名、依赖注入、本地上限常量与缓存前缀；保留 8 KiB 分块读取、1 MiB 上限、UUID 暂存导出与自动清理。其预测返回策略依赖 `miuix-nav` 0.9.4，未移植到 Navigation Compose。 |
| [LibChecker（`d0d2f7b`）](https://github.com/LibChecker/LibChecker/tree/d0d2f7bc855f7d853d3d6773257a8eae8fa7d76c) | `app/src/main/kotlin/com/absinthe/libchecker/data/app/LocalPackageChangeObserver.kt`、快照处理与主题过渡 | 按 Apache-2.0 适配应用包变更广播接收器与 1 秒队列合并。生命周期从 Activity 改为应用进程，并区分覆盖安装移除与真正卸载；该观察器本身仅在应用进程存活时运行。 |
| [FuyaoPhotos（`eaf3172`）](https://github.com/skyrocketingHong/FuyaoPhotos/tree/eaf3172c1aecdd67df80bdec16f45a6d852bf8e4) | Android 端 `PhotoMotion.kt`、`ThemeReveal.kt`、`DissolvingRow.kt`、`ParticleMotion.kt`、`PhotoMotionTokens.kt`、`LensProfilesScreen.kt`、`EditorScreen.kt` | 按 AGPL-3.0-only 移植动效策略、粒子方程、参数、绘制与数值测试夹具，仅调整命名空间与偏好读取。圆形主题展开拆成捕获与展开两步以对接既有代次校验事务；详情转场保留 180 ms 淡化、300 ms 缩放与 0.96 比例，预测返回进度由 Navigation Compose 控制。 |

## 本项目中的接线方式

- **文档导入导出**：`data/system/DocumentAccess.kt` 负责有界文件传输，`ConfigurationsViewModel` 管理 IO 与暂存导出标识，既有 Store 继续负责校验和持久化。
- **动效与视觉效果**：`ui/designsystem/AppMotionPolicy.kt`、`AppThemeReveal.kt`、`motion/` 与 `ui/components/DissolvingRow.kt` 承载 FuyaoPhotos 的移植代码；玻璃 shader 与弹簧参数继续沿用此前来自 miuix 与 AndroidLiquidGlass 的移植。
- **包变更监听与语言守护**：`service/LocaleGuardPackageObserver.kt` 承载 LibChecker 适配代码；语言守护协调器与特权守护进程则基于既有 Shizuku / `libsu` 通道全新实现。
- **配置草稿机制**：草稿明确区分“显式跟随系统”与“不在配置内”，另存时生成新 ID，编辑期间不调用语言 Binder，有未保存修改离开前会弹出确认。
- **动效偏好开关**：常规动效、圆形主题展开、删除粒子与预测返回呈现各自独立开关，并实时响应系统动画设置；各原生控件的内部行为继续由对应组件库负责。

完整许可原文与上游归属见 [NOTICE](../../NOTICE)、[GPL-3.0](../../LICENSES/GPL-3.0.txt)、[Apache-2.0](../../LICENSES/Apache-2.0.txt) 与 [AGPL-3.0](../../LICENSE)。

## 运行边界

- 语言守护在特权守护进程内每 30 秒核对一次，不挂常驻通知；应用进程存活时，包变更广播会提前触发一次核对。
- Shizuku 停止、设备重启、本应用更新或 Root 服务断开后，需要重新打开应用连接；Root 授权只会在设置里主动点击连接入口时申请。
- 源码核查与本地构建无法替代真机测试，不能证明 OEM 后台保活率、前台应用识别、预测返回手势或实际视觉效果。
