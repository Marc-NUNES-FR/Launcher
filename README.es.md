# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | 🇪🇸 | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Launcher para Android (Kotlin + Jetpack Compose), construido sobre
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), personalizado y adaptado.

## Funcionalidades (heredadas de Launcher314)

- Pantalla de inicio y cajón de aplicaciones totalmente personalizables (columnas, filas, tamaño de iconos, fuentes)
- Modo de cajón desplazable o paginado, agrupación, búsqueda
- Widgets, accesos directos, carpetas
- Personalización en una sola pantalla con vistas previas antes de aplicar
- Compatible con navegación por gestos y por botones, minSdk 24 (Android 7+)

## Compilación

```bash
./gradlew assembleDebug
```

El APK se encuentra en `app/build/outputs/apk/debug/`.

## Firma

- Local: archivo `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
- CI: variables de entorno `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- Sin ninguna de las dos: el APK release se firma con la clave debug (instalable)

## CI

Workflows tomados de [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera):

- `build-apk.yml` — compilación de APK debug + release en cada push/PR
- `release-apk.yml` — release (APK + archivos) en tags `v*`
- `backup-apk.yml` — copia de seguridad nocturna del APK debug en la rama `backup`
- `night-maintenance.yml` — orquestación de las tareas nocturnas
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — requieren un `crowdin.yml` y `CROWDIN_PERSONAL_TOKEN` antes de activarse

## Licencia

GPL-3.0 — ver [LICENSE](LICENSE). Basado en [Launcher314](https://github.com/bearinmindcat/Launcher314)
de bearinmindcat, bajo licencia GNU GPL v3.0.
