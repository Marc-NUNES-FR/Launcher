# Launcher

> [🇫🇷](README.md) | [🇬🇧](README.en.md) | [🇪🇸](README.es.md) | [🇧🇷](README.pt.md) | [🇩🇪](README.de.md) | [🇨🇳](README.zh.md) | [🇸🇪](README.sv.md) | 🇰🇷 | [🇺🇦](README.uk.md)

Android 런처(Kotlin + Jetpack Compose), [Launcher314](https://github.com/bearinmindcat/Launcher314)(GPL-3.0)를 기반으로 커스터마이징하여 개조했습니다.

## 기능 (Launcher314에서 계승)

- 홈 화면과 앱 서랍 완전 커스터마이징 가능 (열, 행, 아이콘 크기, 글꼴)
- 스크롤 또는 페이지 방식의 앱 서랍, 그룹화, 검색
- 위젯, 바로가기, 폴더
- 적용 전 미리보기가 가능한 단일 화면 커스터마이징
- 제스처 내비게이션 및 버튼 내비게이션 호환, minSdk 24 (Android 7+)

## 빌드

```bash
./gradlew assembleDebug
```

APK는 `app/build/outputs/apk/debug/`에 생성됩니다.

## 서명

- 로컬: `keystore.properties` 파일 (storeFile, storePassword, keyAlias, keyPassword)
- CI: 환경 변수 `SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`
- 둘 다 없을 경우: release APK는 debug 키로 서명됩니다 (설치 가능)

## CI

[Marc-Camera](https://github.com/Marc-NUNES-FR/Marc-Camera)에서 가져온 워크플로:

- `build-apk.yml` — 모든 push/PR마다 debug + release APK 빌드
- `release-apk.yml` — `v*` 태그에서 릴리스 (APK + 아카이브)
- `backup-apk.yml` — 매일 밤 debug APK를 `backup` 브랜치에 백업
- `night-maintenance.yml` — 야간 작업 오케스트레이션
- `cleanup-workflow-runs.yml` / `cleanup-merged-pr-branches.yml` / `greetings.yml`
- `crowdin-sync.yml` / `crowdin-unapprove.yml` — 활성화 전에 `crowdin.yml`과 `CROWDIN_PERSONAL_TOKEN` 필요

## 라이선스

GPL-3.0 — [LICENSE](LICENSE) 참고. bearinmindcat의 [Launcher314](https://github.com/bearinmindcat/Launcher314)를
기반으로 하며 GNU GPL v3.0에 따라 라이선스가 부여됩니다.
