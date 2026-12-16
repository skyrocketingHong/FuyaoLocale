# Android 4.4 KitKat 与 4.0 ICS 的复用边界

资源固定在 AOSP `frameworks/base` `android-4.4_r1`（提交 `1aed5ea2dcf7cb0bf35635f378b2326461ba0df0`）。原始位图、9-patch 与 Roboto 字体均按原字节导入，资源名和 XML 引用统一加 `kitkat_` 前缀；清单与重建配置见 [asset-manifest.json](asset-manifest.json) 和 [import-spec.json](import-spec.json)。

## 与 ICS 的对照与分工

| 范围 | 4.4 资源与实现 | 与 ICS 的边界 |
| --- | --- | --- |
| 按钮、CheckBox、Radio 与 Switch | 使用原版 4.4 selector、各密度位图与状态顺序；按钮 `64×48 dp`，Switch 宽 `96 dp` | 共用 Holo 同族布局与状态机，所有绘制位点只解析 4.4 资源 |
| 列表 | `Theme.Holo` 规格：`48 / 64 / 80 dp` 行高、`8 dp` 边距、对话框 `16 dp` | 共用度量与既有业务行状态，不复制业务页 |
| Action Bar | 采用原版 `Dark.Solid` 资源，浅色正文搭配 `DarkActionBar`；高 `48 dp`（横屏 `40 dp`、`sw600dp` `56 dp`） | 4.4 独立资源，固定顶栏与分页正文分离 |
| 强调色 | 按用户选定的 KitKat 视觉方向，采用白色选中指示与灰阶高亮；浅色正文配可读的深灰强调 | 仅 `KitKatControlPalette` 作用于 4.4 强调控件，不影响 ICS 和 Honeycomb |
| 窗口背景 | 深色从纯黑渐变到 `#272d33`，浅色从 `#e8e8e8` 渐变到纯白（原 gradient XML） | 普通平面容器保持透明以呈现连续渐变；ICS 原背景各自独立 |
| 字体 | 4.4 原版 Roboto Regular/Bold（独立文件哈希） | 不复用 4.0 字体文件 |
| Dialog / Popup / 进度 | 4.4 原版资产与动画结构，关闭完成复用单次回调事务 | 窗口状态机共用，绘制资源独立 |

## 隔离机制与现代适配

- 共享渲染器以既有 Holo 资源 ID 作为兼容键，`KitKatResources` 对每个键显式返回对应的 `kitkat_` 资源，不回退到 ICS 解析器，遇到未知键直接报错；每个 Drawable 绘制点由 legacy 层独立 `mutate()`，资源与字体随 `CompositionLocal` 切换。
- 原始 XML 参考涵盖 `themes`、`styles`、`colors`、`dimens`、相关布局和动画。
- Android 13+ 适配项包括：`48 dp` 触控目标、TalkBack 与键盘导航、RTL、系统字体缩放、现代返回取消、窄屏下可横向滚动的顶部标签，以及不透明黑色系统栏安全区（不复刻旧系统栏或强制壁纸透明）。

## 白色强调色说明

AOSP 4.4 框架的 Holo 控件本身仍包含蓝色资源，同版本 Dialer 源码也混用了白、灰、蓝三色。本应用按用户指定的 KitKat 白灰风格，通过 `KitKatControlPalette` 在绘制层调整指定控件的颜色，原始资源文件、透明通道、边框与状态几何全部保留原样：暗色顶栏用白色强调，浅色正文用深灰保证对比度，错误语义色不参与着色调整。标题栏和标签栏采用原版暗色实体 Action Bar 资源，防止浅色正文透出导致白字难以辨认。该着色处理只限 KitKat，不影响 Eclair、Honeycomb、ICS 或 Material Design。

参考源码：[AOSP 4.4 主题定义](https://android.googlesource.com/platform/frameworks/base/+/1aed5ea2dcf7cb0bf35635f378b2326461ba0df0/core/res/res/values/themes.xml) · [AOSP 4.4 Dialer 颜色](https://android.googlesource.com/platform/packages/apps/Dialer/+/android-4.4_r1/res/values/colors.xml)

## 验证状态

独立 Debug 控件页（`1B97`）、完整页面接入（`1B98`）、资源隔离回归与 Release 打包（`1B99`）均已通过；真机交互与历史系统像素对照仍为 `UNVERIFIED`。
