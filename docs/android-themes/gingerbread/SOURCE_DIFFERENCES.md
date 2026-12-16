# Android 2.3 Gingerbread：资源来源与适配

## 固定来源

- **代码基线**：AOSP `frameworks/base` `android-2.3.7_r1`（提交 `3f2821425f1ab6eddb76a8725e3f2c3edb5d8b07`）
- **资源路径**：控件资源来自 `core/res/res`，字体来自 `data/fonts` 中的 `DroidSans.ttf` 与 `DroidSans-Bold.ttf`
- **归档 SHA-256**：`627da3793259dc352bd418ae20d92e106beda242661938471cdbfb3cd119dd61`
- **导入与许可**：通过 `tools/import_android_theme.py` 导入，配置与单文件哈希见 [import-spec.json](import-spec.json) 和 [asset-manifest.json](asset-manifest.json)，许可原文见 [FONT_NOTICE.txt](FONT_NOTICE.txt) 与根目录 [NOTICE](../../../NOTICE)

参考链接：[AOSP 2.3.7 源码树](https://android.googlesource.com/platform/frameworks/base/+/3f2821425f1ab6eddb76a8725e3f2c3edb5d8b07/core/res/res/) · [Android 2.3 官方介绍](https://developer.android.com/about/versions/android-2.3-highlights)

## 资源与控件

- 独立导入 `319` 个运行文件和 `20` 个参考文件，资源依赖闭包覆盖 `141` 个资源键。两份 Droid Sans 字体与 Eclair 字节不同，因此单独导入，不复用旧版字体文件。
- Gingerbread 与 Eclair/Froyo 共用经典控件的绘制与窗口机制，但按钮、复选框、单选框、输入框、标题栏、菜单、标签、列表选择器、分隔线、对话框、Toast、进度条以及字体和窗口底色均通过 `ClassicResources` 独立解析 2.3 原版文件。
- 2.3 的黑色对话框正文、灰色按钮表面与暗色菜单配色均直接使用原始 9-patch 与状态资源，原位图和证据文件未改像素。

## 现代适配

- 经典 Android 家族默认选用 Gingerbread；旧安装里已选的 Eclair / Froyo 保持不变。
- Android 2.3 尚未推出公开的 `Switch` 控件，布尔设置继续使用复选框，并保持整行可点击语义。
- 沿用经典橙黄活跃标签；触控目标至少 `48 dp`。系统字体兼容默认开启以保证中文与 OEM 字体显示，关闭后切回 2.3 原版字体。
- 浅色/深色模式、预测返回、键盘焦点、权限逻辑与正文分页由应用通用机制提供，运行环境为 Android 13+。中文字形、9-patch 边缘、按压手感和窗口动效需在真机上手动确认。
