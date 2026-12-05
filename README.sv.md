# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | 🇸🇪 | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Android-launcher (Kotlin + Jetpack Compose), byggd på
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), anpassad och modifierad.

## Funktioner (ärvda från Launcher314)

- Helt anpassningsbar startskärm och applåda (kolumner, rader, ikonstorlek, typsnitt)
- Rullande eller sidindelad applåda, gruppering, sökning
- Widgets, genvägar, mappar
- Anpassning på en enda skärm med förhandsvisning innan tillämpning
- Kompatibel med navigering via gester och knappar, minSdk 24 (Android 7+)

## Bygga

```bash
./gradlew assembleDebug
```

APK-filen finns i `app/build/outputs/apk/debug/`.

## Signering

- Lokalt: filen `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
- CI: miljövariablerna `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- Utan någon av dem: release-APK:n signeras med debug-nyckeln (installerasbar)

## CI

Workflows hämtade från [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera):

- `build-apk.yml` — bygger debug + release APK vid varje push/PR
- `release-apk.yml` — release (APK + arkiv) vid `v*`-taggar
- `backup-apk.yml` — nattlig säkerhetskopiering av debug-APK:n till grenen `backup`
- `night-maintenance.yml` — orkestrering av nattliga uppgifter
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — kräver en `crowdin.yml` och `CROWDIN_PERSONAL_TOKEN` före aktivering

## Licens

GPL-3.0 — se [LICENSE](LICENSE). Baserad på [Launcher314](https://github.com/bearinmindcat/Launcher314)
av bearinmindcat, licensierad under GNU GPL v3.0.
