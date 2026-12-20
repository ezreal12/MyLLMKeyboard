# MyLLMKeyboard

Last updated: 2026-12-20

> **Fork note**: 이 저장소는 [hyegyulee/openwnn-korean](https://bitbucket.org/hyegyulee/openwnn-korean/src/master/)의 포크로 시작된 **Openwnn 한국어 키보드**(`io.rivmt.keyboard.openwnn`) 기반 Android 한글 입력기입니다. 원본의 자판·테마와 attribution을 유지하고, 이 포크에는 입력 기록, 클립보드 관리, LLM API 설정/로그 화면이 추가되어 있습니다.
>
> Openwnn Korean Keyboard — This project is a fork of [hyegyulee/openwnn-korean](https://bitbucket.org/hyegyulee/openwnn-korean/src/master/).

Android용 한글 입력기(IME)로, 다양한 한글 자판과 테마를 지원하며 입력 기록·클립보드 관리·LLM API 설정 및 로그 확인 화면을 포함합니다.

[![Google Play Link](https://lh3.googleusercontent.com/q1k2l5CwMV31JdDXcpN4Ey7O43PxnjAuZBTmcHEwQxVuv_2wCE2gAAQMWxwNUC2FYEOnYgFPOpw6kmHJWuEGeIBLTj9CuxcOEeU8UXyzWJq4NJM3lg=s0)](https://play.google.com/store/apps/details?id=io.rivmt.keyboard.openwnn)

## 주요 기능

### 한글 입력과 자판
- 두벌식, 세벌식 계열(공세벌식·신세벌식·모아치기 등), 단모음, 천지인, 나랏글 등 다양한 자판
- 12키 및 QWERTY 소프트 키보드, 하드웨어 키보드 입력
- 자모 조합·모아치기·도깨비불 처리, 자동 공백·빠른 마침표 등 입력 보조 기능, 후보 단어 표시
- 한글-한자 변환 (`app/src/main/assets/db/hanja.db`, `HanjaConverter`)
- 사용자 사전과 학습 사전 관리

### 테마와 키보드 설정
- White, Dark, Flat Dark, E-Ink 테마
- 키 높이, 좌우/하단 여백, 한 손 모드, 진동·키 소리, 키 미리보기 등 설정

### 이 포크에서 추가된 기능
- **입력 기록**: 입력이 끝난 텍스트와 앱 이름을 로컬 `SharedPreferences`에 최대 100개까지 저장하고, 키보드 메뉴에서 `InputHistoryActivity`로 확인·복사
- **클립보드 관리**: 시스템 클립보드의 텍스트를 최대 30개까지 저장(중복은 맨 앞으로 이동)하고, 키보드 메뉴의 클립보드 화면에서 선택해 입력창에 삽입
- **LLM API 설정/로그 화면**: 키보드 메뉴의 설정 버튼으로 `LlmLogViewerActivity`("LLM 로그 및 설정")를 열어 API 키·모델 저장, 모델 목록 조회, 연결/모델 테스트, 로그 확인
  - 기본 엔드포인트: `https://api.arliai.com/v1` (기본 모델 `Mistral-Nemo-12B-Instruct-2407`)
  - 로그는 앱 내부 `llm_logs` 디렉터리에 최대 10개 파일(파일당 최대 1MB)로 저장
  - `LlmApiClient`는 모델 목록 조회, 토큰화, 채팅 완료 호출을 제공하며, 현재 UI에서는 연결·모델 테스트와 로그 확인에 사용됩니다

## 사용법

### 빌드
```bash
./gradlew assembleDebug
# 연결된 기기에 설치
./gradlew installDebug
```

Android Studio에서 프로젝트를 열어 빌드·실행할 수도 있습니다. `app/build.gradle`은 `externalNativeBuild`의 `ndkBuild`로 `app/Android.mk`(`triedictionary-lib`)를 빌드합니다.

### 기기에서 활성화
1. 앱 설치 후 `설정 > 시스템 > 언어 및 입력 > 가상 키보드 > 키보드 관리`에서 `OpenWnn Korean` 활성화
2. 텍스트 입력란에서 입력기 전환 버튼을 눌러 `OpenWnn Korean` 선택
3. 키보드 설정 앱(`OpenWnnControlPanelKOKR`)에서 자판·테마·하드웨어 키보드 등 설정
4. 키보드 상단 메뉴 버튼 1·2·3으로 각각 입력 기록, 클립보드, LLM 로그 및 설정 화면 열기

## 저장소 구조

```text
MyLLMKeyboard/
├── app/
│   ├── build.gradle                  # 앱 모듈 설정 (applicationId: io.rivmt.keyboard.openwnn)
│   ├── Android.mk, Application.mk    # NDK 빌드 설정
│   ├── doc/                          # 프로젝트·API 문서
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml   # 실제 앱 매니페스트
│       │   ├── java/io/rivmt/keyboard/openwnn/
│       │   │   ├── KOKR/             # 한글 조합 엔진, 자판 레이아웃, 변환기, 설정
│       │   │   ├── clipboard/        # 클립보드 관리
│       │   │   ├── llm/              # LLM API 클라이언트, 로그, 설정 화면
│       │   │   └── event/            # 입력 이벤트 클래스
│       │   ├── cpp/                  # triedictionary-lib 네이티브 코드
│       │   ├── assets/               # 한자 DB, 단어 사전
│       │   └── res/                  # 레이아웃, 테마, 문자열, XML 자판 정의
│       └── test/                     # TrieTest
├── build.gradle, settings.gradle     # 루트 Gradle 설정 (include ':app')
├── gradle/wrapper/                   # Gradle wrapper 8.3
├── gradlew, gradlew.bat
├── PRIVACY.md                        # 개인정보처리방침
├── LICENSE                           # Apache License 2.0
└── AndroidManifest.xml, import-summary.txt  # 이전 Eclipse/ADT 구조에서 남은 파일
```

## 요구사항 및 주의사항

- **빌드 환경**: `app/build.gradle` 기준 `compileSdkVersion 33`, `buildToolsVersion '34.0.0'`, `minSdkVersion 14`, `targetSdkVersion 33`, Java 8 소스/타깃 호환. 네이티브 빌드를 위해 Android NDK가 필요합니다.
- **Gradle**: wrapper는 Gradle 8.3, 루트 `build.gradle`의 Android Gradle Plugin은 8.0.2입니다. 저장소 설정으로 `jcenter()`와 `google()`을 사용하므로 의존성 해석에 네트워크 연결이 필요합니다.
- **권한**: `VIBRATE`와 `INTERNET` 권한을 사용합니다(`app/src/main/AndroidManifest.xml`).
- **개인정보**: [PRIVACY.md](PRIVACY.md)는 앱이 개인정보를 수집하지 않고 사용자 입력을 로컬에서 처리한다고 명시합니다. 다만 LLM 설정 화면에서 API 키를 저장하고 연결/모델 테스트를 실행하면 해당 키와 요청 내용이 `https://api.arliai.com/v1`로 전송됩니다. API 키는 `SharedPreferences`의 `llm_api_key` 항목에 저장됩니다.
- **라이선스**: [LICENSE](LICENSE)의 Apache License 2.0을 따릅니다. 원본 OpenWnn 및 [hyegyulee/openwnn-korean](https://bitbucket.org/hyegyulee/openwnn-korean/src/master/) attribution을 보존합니다.
