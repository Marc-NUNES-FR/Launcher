# Launcher

Launcher Android minimal (Kotlin, AGP 9, Gradle 9.8.2), développé pas à pas.
Écran d'accueil avec grille des applications installées, fond d'écran système et lancement au clic.

## Build

```bash
./gradlew assembleDebug
```

L'APK se trouve dans `app/build/outputs/apk/debug/`.

## CI

Les workflows de [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera) sont repris :

- `build-apk.yml` — build APK debug + release à chaque push/PR
- `release-apk.yml` — release (APK + archives) sur tag `v*`
- `backup-apk.yml` — sauvegarde nocturne de l'APK debug sur la branche `backup`
- `night-maintenance.yml` — orchestration des tâches de nuit (2h00 UTC)
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` — nettoyage
- `greetings.yml` — message de bienvenue aux nouveaux contributeurs
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — traductions Crowdin (nécessitent un `crowdin.yml` et le secret `CROWDIN_PERSONAL_TOKEN` avant activation)
