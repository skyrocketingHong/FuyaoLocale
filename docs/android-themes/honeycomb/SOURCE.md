# Android 3.0 Honeycomb 资源来源

- **来源**：Google 官方 Android SDK Platform 3.0 revision 2（API 11）
- **下载地址**：https://dl.google.com/android/repository/android-3.0_r02-linux.zip
- **归档大小**：`104,513,908` 字节
- **归档 SHA-256**：`1cacae7b6e1b5a5d73c06f5d29d2ea92d16674df8fd5507681290e77d1647a1c`
- **版本确认**：归档内的 [source.properties](source.properties) 记录 `Platform.Version=3.0`、`Pkg.Revision=2`、`AndroidVersion.ApiLevel=11`

本项目仅使用归档内 `data/res` 下的原始 XML、位图与 9-patch 资源；该目录自带的 `NOTICE` 标明 AOSP 版权与 Apache License 2.0，原文保存在 [RESOURCE_NOTICE.txt](RESOURCE_NOTICE.txt)（该许可声明仅覆盖上述资源，不代表 SDK 内所有工具或系统映像使用同一许可）。

由于 AOSP 未公开 Android 3.0 完整的 `frameworks/base` 源码，这里直接以官方 API 11 SDK 原始资源为依据，不用 ICS 或 3.2 资源替代。本机未启动 3.0 系统映像，历史设备视觉对照仍待验证。
