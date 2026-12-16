# Material 系列主题对照与实现

| 主题家族 | 参考时期 | 本应用实现方式 | 稳定标识 |
| --- | --- | --- | --- |
| Material Design（Android 5.0–8.1） | 2014 年初代 Material，覆盖 Android 5–8 时期 | 固定 Android 5.0 框架资源、靛蓝主色与深色系统栏、纸面阴影、初代涟漪、Toolbar 与顶部标签 | `MATERIAL_LOLLIPOP` |
| Material Design 2 Rounded（Android 9–11） | Android 9–11 时期圆润风格的 Material 2 应用 | 原生 `androidx.compose.material` `1.11.4`，固定蓝色强调、中性明暗表面、圆润搜索框、胶囊按钮、`BottomNavigation` 与 `NavigationRail` | `MATERIAL_ROUNDED` |
| Material You / Material Design 3（Android 12–15） | 常规 Material 3，覆盖 Android 12–15 时期 | 壁纸动态取色、色调表面、标准 `MaterialTheme` 与 `standard` `MotionScheme` | `MATERIAL_YOU` |
| Material Design 3 Expressive（Android 16+） | Material 3 Expressive，覆盖 Android 16 及以后 | `MaterialExpressiveTheme`、弹性 `MotionScheme`、强调排版、形变按钮、`LoadingIndicator` 与 `ShortNavigationBar` | `MATERIAL3_EXPRESSIVE` |

表中的版本范围指代对应设计语言的代表时期，不意味着该时期所有 Android 应用都长成完全相同的样子。“Material Rounded”是本项目的命名，具体圆角与配色属于应用级视觉配置；miuix 作为独立的扩展家族继续接入原生主题。

## 依赖版本与隔离

- Material 2 由当前 Compose BOM（`2026.06.01`）解析到 `1.11.4`；Material 3 独立固定在 `1.5.0-alpha27`，底层 Compose 解析到 `1.12.0-beta01`。
- Material 2 与 Material 3 各自安装原生主题，共用中立的 `App*` 组件契约，Material 2 路径不会混用 Material 3 的默认控件。
- 初代 Material 的应用主色声明在 `material_classic_profile.xml`：主色 `#3F51B5`、深色 `#303F9F`，控件强调色沿用固定 5.0 资源，导入的 AOSP 原始文件保持原字节不动。Toolbar 与顶部标签使用白色前景，Popup 和对话框会清除顶栏颜色上下文以恢复正文配色。卡片/分组、顶栏、菜单、对话框分别使用 `2 / 4 / 8 / 24 dp` 层级阴影；普通业务列表与关于页分节保持连续，不包逐行卡片。
- 所有主题家族共享同一个 `NavController` 和固定栏位的 `HorizontalPager` 正文分页，各页面的模型 key、预览状态、返回处理与一次性事件边界彼此独立。

## 参考资料

- [Material 2 与 Material 3 对照](https://developer.android.com/develop/ui/compose/designsystems/material2-material3)
- [Material 形状系统](https://developers.googleblog.com/en/building-the-shape-system-for-material-design/)
- [2014 年 Material Design 发布说明](https://developers.googleblog.com/en/this-is-material-design/)
- [`MaterialExpressiveTheme` API 文档](https://developer.android.com/reference/kotlin/androidx/compose/material3/MaterialExpressiveTheme.composable)

架构边界见[主题家族与组件契约](DESIGN_SYSTEM.md)，构建与测试记录见[验收记录](ACCEPTANCE.md)。编译和资源校验不替代真机及视觉验收。
