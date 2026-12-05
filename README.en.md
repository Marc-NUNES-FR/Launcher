# Launcher

> [🇫🇷](README.md) | 🇬🇧 | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Android launcher (Kotlin + Jetpack Compose), built on top of
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), customized and adapted.

## Features (inherited from Launcher314)

- Fully customizable home screen and app drawer (columns, rows, icon size, fonts)
- Scrolling or paged drawer mode, grouping, search
- Widgets, shortcuts, folders
- Single-screen customization with previews before applying
- Compatible with gesture and button navigation, minSdk 24 (Android 7+)

## Build

```bash
./gradlew assembleDebug
```

The APK is located in `app/build/outputs/apk/debug/`.

## Signing

- Local: `keystore.properties` file (storeFile, storePassword, keyAlias, keyPassword)
- CI: environment variables `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- Without either: the release APK is signed with the debug key (installable)

## CI

Workflows taken from [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera):

- `build-apk.yml` — debug + release APK build on every push/PR
- `release-apk.yml` — release (APK + archives) on `v*` tags
- `backup-apk.yml` — nightly backup of the debug APK to the `backup` branch
- `night-maintenance.yml` — orchestration of nightly tasks
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — require a `crowdin.yml` and `CROWDIN_PERSONAL_TOKEN` before activation

## License

GPL-3.0 — see [LICENSE](LICENSE). Based on [Launcher314](https://github.com/bearinmindcat/Launcher314)
by bearinmindcat, licensed under the GNU GPL v3.0.
