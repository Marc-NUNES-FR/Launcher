# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | 🇩🇪 | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Android-Launcher (Kotlin + Jetpack Compose), auf Basis von
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), angepasst und erweitert.

## Funktionen (aus Launcher314 übernommen)

- Vollständig anpassbarer Startbildschirm und App-Drawer (Spalten, Zeilen, Symbolgröße, Schriftarten)
- Drawer-Modus scrollend oder seitenweise, Gruppierung, Suche
- Widgets, Verknüpfungen, Ordner
- Anpassung auf einem einzigen Bildschirm mit Vorschau vor dem Übernehmen
- Kompatibel mit Gesten- und Button-Navigation, minSdk 24 (Android 7+)

## Build

```bash
./gradlew assembleDebug
```

Die APK befindet sich in `app/build/outputs/apk/debug/`.

## Signierung

- Lokal: Datei `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
- CI: Umgebungsvariablen `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- Ohne beides: die Release-APK wird mit dem Debug-Schlüssel signiert (installierbar)

## CI

Workflows übernommen von [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera):

- `build-apk.yml` — Debug- + Release-APK-Build bei jedem Push/PR
- `release-apk.yml` — Release (APK + Archive) bei `v*`-Tags
- `backup-apk.yml` — nächtliches Backup der Debug-APK auf den Branch `backup`
- `night-maintenance.yml` — Orchestrierung der nächtlichen Aufgaben
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — benötigen eine `crowdin.yml` und `CROWDIN_PERSONAL_TOKEN` vor der Aktivierung

## Lizenz

GPL-3.0 — siehe [LICENSE](LICENSE). Basiert auf [Launcher314](https://github.com/bearinmindcat/Launcher314)
von bearinmindcat, lizenziert unter der GNU GPL v3.0.
