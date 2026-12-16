# Android 2.2 Froyo 与 2.0 Eclair 的差异

Froyo 固定在 AOSP `android-2.2_r1`（提交 `71beeab14a891297b6658c4aeb47557083091aa1`）。资源归档、SHA-256 与导入闭包见 [import-spec.json](import-spec.json) 和 [asset-manifest.json](asset-manifest.json)，逐项比对结果见 [eclair-comparison.json](eclair-comparison.json)。

## 与 Eclair 的实际差异

在本应用用到的 215 项框架资源中，有 201 项与 Eclair 逐字节相同；其余 14 项的差异如下：

- **7 份 XML**：仅存在 BOM 或格式空白差异。
- **1 份下拉按钮 selector**：新增了禁用、禁用且聚焦、非焦点窗口下禁用三个状态分支。
- **6 张横向不确定进度图片**：像素发生变化，`mdpi` 单帧宽度从 `33 px` 调整为 `36 px`。
- **字体**：两份 Droid Sans 字体与 Eclair 逐字节一致。

## 本项目处理方式

- Froyo 独立导入 `18` 个运行资源和 `10` 份原始参考（通过 `tools/import_android_theme.py --era froyo` 生成，不改动原位图），覆盖上述下拉按钮状态和进度动画差异。
- 其余已确认字节一致的布局、按钮、复选框、单选框、字体和窗口机制与 Eclair 共用经典后端；下拉选择器使用各自版本的原始下拉背景，活跃标签均采用经典 `TabHost` 橙黄焦点样式。

当前仅完成源码、资源与构建验证，真机与历史系统视觉对照尚未执行。

原始框架目录：[AOSP Froyo `core/res/res`](https://android.googlesource.com/platform/frameworks/base/+/71beeab14a891297b6658c4aeb47557083091aa1/core/res/res/)
