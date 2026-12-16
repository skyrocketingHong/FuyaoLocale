# Android 3.0 Honeycomb：版本差异与适配

资源取自官方 Android SDK Platform 3.0 revision 2（API 11，构建 `HONEYCOMB 104254`），来源、许可与哈希记录见 [SOURCE.md](SOURCE.md)、[RESOURCE_NOTICE.txt](RESOURCE_NOTICE.txt) 和 [asset-manifest.json](asset-manifest.json)。共用 Holo 控件通过 `HoloAsset` 语义键请求资源，再由 `HoneycombAssets.kt` 直接映射到 3.0 原版文件，不回退到 ICS 资源。

## 与 ICS 分开实现的部分

- **字体**：Droid Sans Regular/Bold 取自该 SDK 的 `data/fonts`（虽然哈希与 Android 2.0 字体相同，但仍独立带本主题前缀，不引用 Roboto）。
- **窗口与 Action Bar**：`Theme.Holo` / `Theme.Holo.Light` 使用原版文字状态色表和硬件加速窗口背景纹理。3.0 的 Action Bar 背景为 `@null`，因此保持透明以透出窗口纹理，不套用 ICS 的实色顶栏。
- **尺寸与标签**：Action Bar 高 `56 dp`，ActionButton 最小宽 `64 dp`、左右内边距 `16 dp`；顶部标签用 `tab_indicator_holo` 和 `18 sp` 常规字重（不同于 ICS 的 `12 sp` 粗体）。
- **列表与设置行**：两行列表按 `simple_list_item_2.xml` 保持 `64 dp` 最小高度、`22 sp` 标题、`14 sp` 摘要和 `6 dp` 起始边距；设置行按 `preference.xml` 用 `15 dp` 起始边距；分类标题保留原大小写、`14 sp` 粗体和 `5 sp` 起始内边距。
- **复选框而非开关**：虽然 3.0 SDK 内部带了未公开的 Switch 资源，但公开 `android.jar` 还没有 `android.widget.Switch`，因此设置项继续使用该年代公开的 `CheckBoxPreference`。
- **进度、输入与 CAB**：圆形进度旋转周期为 `3500 ms`；输入框、菜单和对话框按钮用 `18 sp`。CAB 使用 3.0 原版背景与有状态关闭图标，并为关闭动作提供本地化无障碍标签。
- **弹窗与动效**：`AlertDialog` 采用 `60 dp` 标题区、`32 dp` 内容边距、`4 dp` 强分隔线、`54 dp` 按钮栏，按钮顺序为“左确认、右取消”。目录选择器保留 3.0 明暗样式与 `18 sp`、`16 dp` 左右留白；进出场动画沿用原 XML 的 `220 ms` 缩放、`150 ms` 透明度与减速曲线。

## 平板主从与现代窗口适配

- 应用与配置页复用既有主从业务状态。宽屏下左右两栏共用一套顶部标签，并按两栏实际标题高度对齐内容，窗口背景跨两栏统一铺开，不额外引入现代侧栏或液态玻璃底栏。当前选中的应用状态提升到自适应导航外层，窗口缩窄后仍停留在同一应用详情；列表滚动与双击标签回顶继续由原页面处理。
- 手机窄屏布局、现代返回手势、`48 dp` 最小触控目标、长文案自动增高、业务图标以及应用内消息队列属于现代 Android 13+ 运行适配；系统状态栏和导航栏由当前系统接管，不自绘 3.0 系统栏。

## 验证范围

资源清单完整保留原图、原始 XML、字体、来源和 SHA-256。编译、资源隔离、窗口与布局几何测试及 Release 打包已完成（详见[验收记录](../ACCEPTANCE.md)）；真机重排、触控、TalkBack、截图以及与 Android 3.0 原版的逐项视觉对照尚未执行。
