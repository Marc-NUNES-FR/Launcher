# Launcher

> 🇫🇷 | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Launcher Android (Kotlin + Jetpack Compose), construit sur la base
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), personnalisé et adapté.

## Fonctionnalités (issues de la base Launcher314)

- Écran d'accueil et tiroir d'applications entièrement personnalisables (colonnes, lignes, taille d'icônes, polices)
- Mode tiroir défilant ou paginé, groupement, recherche
- Widgets, raccourcis, dossiers
- Personnalisation en un seul écran avec aperçus avant application
- Compatible navigation par gestes et par boutons, minSdk 24 (Android 7+)

## Build

```bash
./gradlew assembleDebug
```

L'APK se trouve dans `app/build/outputs/apk/debug/`.

## Signature

- Local : fichier `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
- CI : variables d'environnement `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- Sans les deux : l'APK release est signé avec la clé debug (installable)

## CI

Workflows repris de [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera) :

- `build-apk.yml` — build APK debug + release à chaque push/PR
- `release-apk.yml` — release (APK + archives) sur tag `v*`
- `backup-apk.yml` — sauvegarde nocturne de l'APK debug sur la branche `backup`
- `night-maintenance.yml` — orchestration des tâches de nuit
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — nécessitent un `crowdin.yml` et `CROWDIN_PERSONAL_TOKEN` avant activation

## Licence

GPL-3.0 — voir [LICENSE](LICENSE). Basé sur [Launcher314](https://github.com/bearinmindcat/Launcher314)
de bearinmindcat, sous licence GNU GPL v3.0.
