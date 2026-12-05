# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | 🇨🇳 | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Android 启动器（Kotlin + Jetpack Compose），基于
[Launcher314](https://github.com/bearinmindcat/Launcher314)（GPL-3.0）定制和改编。

## 功能（继承自 Launcher314）

- 完全可自定义的主屏幕和应用抽屉（列数、行数、图标大小、字体）
- 抽屉支持滚动或分页模式、分组、搜索
- 小部件、快捷方式、文件夹
- 单屏自定义，应用前可预览
- 兼容手势导航和按键导航，minSdk 24（Android 7+）

## 构建

```bash
./gradlew assembleDebug
```

APK 位于 `app/build/outputs/apk/debug/`。

## 签名

- 本地：`keystore.properties` 文件（storeFile、storePassword、keyAlias、keyPassword）
- CI：环境变量 `SIGNING_KEYSTORE_BASE64`、`SIGNING_KEYSTORE_PASSWORD`、`SIGNING_KEY_ALIAS`、`SIGNING_KEY_PASSWORD`
- 两者都没有时：release APK 将使用 debug 密钥签名（可安装）

## CI

工作流取自 [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera)：

- `build-apk.yml` — 每次推送/PR 时构建 debug + release APK
- `release-apk.yml` — 在 `v*` 标签上发布（APK + 归档）
- `backup-apk.yml` — 每晚将 debug APK 备份到 `backup` 分支
- `night-maintenance.yml` — 夜间任务编排
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — 激活前需要 `crowdin.yml` 和 `CROWDIN_PERSONAL_TOKEN`

## 许可证

GPL-3.0 — 参见 [LICENSE](LICENSE)。基于 bearinmindcat 的
[Launcher314](https://github.com/bearinmindcat/Launcher314)，遵循 GNU GPL v3.0 许可。
