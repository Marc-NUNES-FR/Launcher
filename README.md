# Launcher

Launcher Android (Kotlin, AGP 9, Gradle 9.8.2) au style MIUI, développé pas à pas.

## Fonctionnalités

- Vrai launcher : demande du rôle HOME au premier lancement, répond à la touche accueil (retour à la première page, tiroir fermé), compatible navigation par gestes et par boutons (insets edge-to-edge, IME géré)
- Écran d'accueil : grille d'icônes sur badge blanc squircle, étiquettes semi-transparentes, pages horizontales avec indicateurs, fond d'écran système
- Dossiers : aperçu 2×2 des apps contenues, clic pour ouvrir, ajout/retrait d'apps, renommage, suppression
- Dock translucide en bas (ajout/retrait d'apps par appui long)
- Tiroir d'applications : balayage vers le haut, grille 4 colonnes, recherche en bas, **regroupement par couleur** (bouton à gauche de la recherche)
- Appui long sur une app : ouvrir, infos, dock, dossier, écran d'accueil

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
