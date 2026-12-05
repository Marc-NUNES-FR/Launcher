# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | 🇧🇷 | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | [🇰🇷](README.ko.md) | [🇺🇦](README.uk.md)

Launcher Android (Kotlin + Jetpack Compose), construído com base no
[Launcher314](https://github.com/bearinmindcat/Launcher314) (GPL-3.0), personalizado e adaptado.

## Funcionalidades (herdadas do Launcher314)

- Tela inicial e gaveta de aplicativos totalmente personalizáveis (colunas, linhas, tamanho dos ícones, fontes)
- Modo de gaveta rolável ou paginada, agrupamento, pesquisa
- Widgets, atalhos, pastas
- Personalização em uma única tela com pré-visualizações antes de aplicar
- Compatível com navegação por gestos e por botões, minSdk 24 (Android 7+)

## Build

```bash
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/`.

## Assinatura

- Local: arquivo `keystore.properties` (storeFile, storePassword, keyAlias, keyPassword)
- CI: variáveis de ambiente `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- Sem nenhuma das duas: o APK release é assinado com a chave debug (instalável)

## CI

Workflows retirados de [Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera):

- `build-apk.yml` — build de APK debug + release a cada push/PR
- `release-apk.yml` — release (APK + arquivos) em tags `v*`
- `backup-apk.yml` — backup noturno do APK debug na branch `backup`
- `night-maintenance.yml` — orquestração das tarefas noturnas
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — exigem um `crowdin.yml` e `CROWDIN_PERSONAL_TOKEN` antes da ativação

## Licença

GPL-3.0 — veja [LICENSE](LICENSE). Baseado no [Launcher314](https://github.com/bearinmindcat/Launcher314)
de bearinmindcat, sob licença GNU GPL v3.0.
