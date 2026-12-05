# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | 🇺🇦

Android-лаунчер (Kotlin + Jetpack Compose), створений на основі
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), налаштований та адаптований.

## Функції (успадковані від Launcher314)

- Повністю налаштовувані головний екран і панель застосунків (стовпці, рядки, розмір іконок, шрифти)
- Режим панелі з прокручуванням або сторінками, групування, пошук
- Віджети, ярлики, папки
- Налаштування на одному екрані з попереднім переглядом перед застосуванням
- Сумісність із навігацією жестами та кнопками, minSdk 24 (Android 7+)

## Збірка

```bash
./gradlew assembleDebug
```

APK знаходиться в `app/build/outputs/apk/debug/`.

## Підпис

- Локально: файл `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
- CI: змінні середовища `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- За відсутності обох: release-APK підписується ключем debug (можна встановити)

## CI

Робочі процеси взято з [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera):

- `build-apk.yml` — збірка debug + release APK при кожному push/PR
- `release-apk.yml` — реліз (APK + архіви) на тегах `v*`
- `backup-apk.yml` — нічне резервне копіювання debug-APK у гілку `backup`
- `night-maintenance.yml` — оркестрація нічних завдань
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — потребують `crowdin.yml` і `CROWDIN_PERSONAL_TOKEN` перед активацією

## Ліцензія

GPL-3.0 — дивіться [LICENSE](LICENSE). Засновано на [Launcher314](https://github.com/bearinmindcat/Launcher314)
від bearinmindcat, ліцензовано за GNU GPL v3.0.
