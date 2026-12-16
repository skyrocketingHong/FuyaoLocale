# FuyaoLocale 项目交接与工作约定

按下列主题先读[专项约定](agent-guides/topics.md)相关二级节，含调用方、测试和构包。Android 实现查易错项，UI 加查第 31 至 34 节，版本和构建加查第 22 节。
- 语言选择、系统语言、特权服务、中文与 Unicode
- Compose、AIDL、资源与构建易错项
- APK 命名、构建与历史版本
- 分类、页面几何、菜单、转场和操作归属

本文件是 FuyaoLocale 的项目级上下文，供后续 agent 在修改代码前读取。它记录了本项目长期有效的决策、当前架构、已踩坑和验证边界。真实源码和当前构建状态优先于本文件中的旧描述。

## 专项规则

- 界面、主题、资源、布局或组件工作先读[主题与组件约定](agent-guides/主题与组件约定.md)。涉及参考图、配置、切换和 Holo 时并读[交互约定](agent-guides/交互约定.md)。
- 第 1 节的版本与构建规则、第 22 节的打包细则及第 30 至 34 节的最新约定优先于历史实现记录。

## 版本号与升级规则
Verify baseline, batch & repo exceptions. Explicit target wins. Unpadded decimal Y.M.P. New Y=(target year+1)%100. Existing Y changes only by explicit annual/target request. Annual +1 resets M,P. Judge maturity, cumulative unreleased behavior, architecture/data compatibility, impact, risk & checks, never counts/labels.
M: present reviewable changes, old/new, basis & impact. Ask unless preapproved. Only with approval M+1,P=0. Pending: continue authorized work without bump or patch substitution. Small deliverable fix: auto P+1. Highest bump once/batch, higher fields unchanged, 9→10. No bumps for builds, retries, commits or non-product changes.
Sync manifests/locks via canonical tools. Flag conflicting automation, never bypass approval. Keep build counters/trains, versionCode, protocol/API, content and dependency versions independent. Align new release titles/commits/logs and tags. Display may omit only zero P. Preserve history. Report before/after or unchanged, authority/rationale & verification.

## 1. 项目身份与发布约定

- 从实际仓库根目录修改，旧副本仅用于追溯。
- 应用名：`Fuyao Locale`
- 正式包名：`ing.fuyaoskyrocket.applocale`
- 品牌类名：`FuyaoLocaleApplication`、`LocaleQuickSettingsTile`；`MainActivity` 保留。
- 产品版本以 `app/build.gradle.kts` 的三段式 `appVersion` 为准，`appMarketingVersion` 仅省略为零的补丁段。例如 `27.3.0` 对外显示为 `27.3`。下述为 `1D` 的计数约定。以累计构建 137（27.2 / 1C101）为基线，根 `.build-counter` 保留累计计数，序号为累计次数减 137。每次真实 Gradle 构建增加累计次数，各变体及 ABI 共用同一序号。失败或中断不退号，help、同步、dry-run 不计数。新工作区没有计数文件时从基线初始化再分配序号 1。`versionName` 为 `1D` 拼接不补零的序号（非 Release 保留后缀），`versionCode` 为营销基数 `273` 拼接至少三位序号，如 1D2 对应 `273002`。没有明确迁移要求时保留 `appBuildTrain` 和 `appBuildSequenceOffset`。
- 更新启动图标时按 Android 资源名和限定符检查旧文件，避免同密度 PNG 与 WebP 重名或旧矢量前景残留。商店图标沿用 `app/src/main/ic_launcher-playstore.png`，中英文 README 共用 `docs/icon_light_512.png` 和 `docs/icon_dark_512.png`。
- 许可证：`AGPL-3.0-only`。原 VegaBobo/Language-Selector 的 Apache-2.0 条款必须继续保留在 `LICENSES/Apache-2.0.txt` 和 `NOTICE` 中，不要删除上游归属。
- 上游参考：<https://github.com/VegaBobo/Language-Selector>
- 项目仓库：<https://github.com/skyrocketingHong/FuyaoLocale>
- README 入口为英文 `README.md`，中文 companion 为 `README_ZH.md`；不要把临时调试过程写进 CHANGELOG。
- CHANGELOG 只记录面向用户的功能新增、优化和修复，不加入“以上记录当前代码实现”“仍需真机验证”等制作或验收说明；验证状态保留在本地执行记录和任务交付中。
- GitHub Release 发布说明默认采用简体中文与英文双语，围绕功能更新并保留完整双语更新日志链接；正文不列安装包参数或校验值。
- 发布日志以指定的上一正式标签为比较基准；同一版本开发中的新增、改名和返修合并为最终功能，不把尚未发布的新功能的中途缺陷写成对上一版本的修复。保留既有正式版本历史；提交说明、双语CHANGELOG和Release摘要使用同一范围。

### Build 类型

`app/build.gradle.kts` 当前约定为四种构建配置：

- `release`：正式包名和正式应用名，不加后缀，用于发布。
- `releaseUnsigned`：正式包名加 `.unsigned`，应用名/版本名带 unsigned，用于无签名产物。
- `debug`：包名加 `.debug`，应用名为 Debug，用于开发。
- `debugUnsigned`：包名加 `.debug.unsigned`，应用名为 Debug Unsigned。

真实签名信息只放在被忽略的 `signing.properties`；仓库只保留 `signing.properties.example`。不要把私钥路径、密码、别名或令牌写进源码、文档、日志或记忆。

## 8. 验证方式

避免与改动无关的扫描或测试。默认执行与改动风险匹配的检查：

```bash
./gradlew :app:assembleRelease --no-daemon
git diff --check
```

Release APK位于 `app/build/outputs/apk/release/`，实际文件名以该目录 `output-metadata.json` 的 `elements[].outputFile` 为准，不再使用固定 `app-release.apk`。构建成功只证明源码、AIDL、资源和 Release 打包通过，不等于 HyperOS 真机行为已验证。

真机回归重点：

1. Shizuku 已授权后进入「系统语言」，当前系统语言列表能加载。
2. 当前系统的 `zh-CN`（若存在）仍显示，且位于系统顺序对应的位置。
3. 添加、长按拖动、删除、保存后，系统设置和 Fuyao Locale 的列表一致。
4. 返回手势在语言组、搜索和添加 sheet 中先返回上一级状态。
5. 横竖屏切换、系统语言切换不会重复弹授权或无意义刷新。

## 9. 当前工作区边界

- 不要替用户 commit、push 或修改 GitHub 远端，除非用户明确授权。
- 修改前先检查 `git status --short`，只处理当前任务范围；不要回滚用户已有改动。
- 不要把 `build/`、APK、签名文件、`local.properties` 或其他生成物当作源码提交。
- 私人计划、执行日志和设备验收记录不入库。

## 10. 项目说明

- Android 应用独立语言管理工具，沿用项目许可证和上游归属，仅请求系统设置目标应用已支持的语言，不翻译应用内容。
- 对外发布仓库 README 惯例：英文 `README.md` + 简体中文 `README_ZH.md`，顶部语言切换行、居中标题、shields.io 徽章行；中英文信息范围、章节结构和技术结论必须一致。
- Android `versionName` 按第 1 节使用 Build Number，由 Build Train 拼接十进制构建序号，不补前导零。产品版本和构建编号独立。
- 安全红线：私钥路径、密码、别名、令牌等敏感信息不得写进源码、文档、日志或长期记忆。
- 顶栏与过滤栏以同级 `FuyaoColorPicker` 为参照基线，修改时注意两项目一致性。

## 30. 参考移植、语言守护与配置草稿（2026-10-05）

- 动效与设计语言以 FuyaoPhotos 的已有源码为对齐依据。移植须记录固定提交、路径、许可证和实际适配；优先整段复用或调用原库，不以自行重画、跨框架公式仿制冒充原样移植。已有 miuix 玻璃实现保留，年代后端与现代后端边界不变。
- 主题展开和删除粒子沿用 FuyaoPhotos 的参数与算法；主题展开对接既有 appearance generation 事务，语言切换仍走原配置重建链路。截图失败回退现有淡入淡出，不跳过真实写入。关闭应用动态效果或系统动画时停止应用过渡，原生控件仍由各自库处理。
- 配置详情默认选中“有差异”；每个源配置独立保存筛选和编辑草稿。修改语言与移除条目先改草稿，明确另存后生成新 ID 并保留原配置；不因草稿编辑写入实际应用语言。空配置不保存。返回、切换配置、切换主标签或外部入口离开前，有未保存更改必须提示保存、放弃或继续编辑；取消预测返回手势不修改草稿。
- 删除粒子仅暂留不可交互的视觉副本，有数量上限和到期清理；真实删除不等待动画回调，失败保持原条目可操作。JSON 导出在打开系统选择器前暂存快照，取消清理暂存；导入沿用 V1/V2 既有语义，不能把缺失条目转成跟随系统。
- 语言守护不得通过常驻通知实现。使用现有 Shizuku 或 libsu 独立 daemon，在特权服务内每30秒核对成功设置过的应用语言；应用进程内包变化事件只用于提前检查，不宣称其能独立于进程长期运行。设备、Shizuku或特权服务重启后需重新连接，设备行为与 OEM 存活率以真机验收为准。
- 守护目标只来自成功语言写入，显式跟随系统也可守护；后台核对与手动修改串行，防止旧目标覆盖新选择。无连接、持久化失败或待关闭状态必须如实展示；未确认 daemon 停止前不得显示已关闭。Root 授权只从用户明确点击入口触发，不在后台自动弹出新授权。
- 手动写语言前先持久化按包的未完成标记，预写失败不得执行Binder；成功目标与清除标记同次提交。重启发现未完成标记时暂停守护，不能用旧目标覆盖已生效的新选择；对应应用再次明确设置成功后才清除。daemon守护直接使用所捕获用户ID，不能在校验与写入之间重新取活动用户。暂时缺包跳过并保留目标，不将权限失败混为缺包。
- 快捷设置磁贴点击后收起控制中心，进入当前前台应用在 FuyaoLocale 中的语言详情，不循环切换置顶语言。复用特权任务读取，过滤本应用与 SystemUI，支持冷启动与现有 Activity 的新 Intent；API34以上使用 PendingIntent 的 startActivityAndCollapse。

Public-safe rules only: relative paths, sanitized examples. Keep personal settings, credentials, device IDs, internal endpoints and ops notes out. Check diff and references before commit. Preserve safety checks.
