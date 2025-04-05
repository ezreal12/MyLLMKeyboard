# OpenWnn 한국어 키보드 프로젝트 구조

## 디렉토리 구조

```
OpenWnn-korean-custom/
├── app/                         # 앱 소스 코드
│   ├── build/                   # 빌드 결과물
│   ├── src/                     # 소스 코드
│   │   ├── main/               # 메인 소스 코드
│   │   │   ├── java/           # Java 소스 코드
│   │   │   │   └── io/rivmt/keyboard/openwnn/  # 메인 패키지
│   │   │   │       ├── event/  # 이벤트 관련 클래스
│   │   │   │       ├── KOKR/   # 한국어 입력 관련 클래스
│   │   │   │       │   ├── converter/  # 변환기 (한자 등)
│   │   │   │       │   ├── layout/     # 키보드 레이아웃
│   │   │   │       │   ├── preference/ # 설정 관련
│   │   │   │       │   └── trie/       # 단어 사전 관련
│   │   │   ├── res/            # 리소스 파일
│   │   │   ├── cpp/            # 네이티브 코드
│   │   │   └── assets/         # 에셋 파일
│   │   └── test/               # 테스트 소스 코드
│   ├── build.gradle            # 앱 레벨 Gradle 설정
│   └── Android.mk              # NDK 빌드 설정
├── gradle/                     # Gradle 래퍼
├── .gradle/                    # Gradle 캐시
├── .idea/                      # IDE 설정 (IntelliJ/Android Studio)
├── build.gradle                # 프로젝트 레벨 Gradle 설정
└── settings.gradle             # Gradle 설정
```

## 핵심 패키지 구조

### io.rivmt.keyboard.openwnn
이 패키지는 OpenWnn 키보드의 기본 클래스들을 포함합니다.

- `OpenWnn.java`: 기본 IME(Input Method Editor) 클래스
- `OpenWnnKOKR.java`: 한국어 키보드 IME 구현
- `CandidatesViewManager.java`: 후보 단어 관리
- `ComposingText.java`: 조합 중인 텍스트 관리
- `DefaultSoftKeyboard.java`: 기본 소프트 키보드 구현

### io.rivmt.keyboard.openwnn.event
이벤트 기반 아키텍처를 위한 이벤트 클래스들을 포함합니다.

- `CommitComposingTextEvent.java`: 조합 텍스트 커밋 이벤트
- `EngineModeChangeEvent.java`: 엔진 모드 변경 이벤트
- `InputCharEvent.java`: 문자 입력 이벤트
- `InputKeyEvent.java`: 키 입력 이벤트
- `SoftKeyFlickEvent.java`: 소프트 키 플릭 이벤트

### io.rivmt.keyboard.openwnn.KOKR
한국어 특화 구현을 담당하는 패키지입니다.

- `HangulEngine.java`: 한글 조합 엔진
- `TwelveHangulEngine.java`: 12키 한글 조합 엔진
- `EngineMode.java`: 입력 엔진 모드 관리
- `DefaultSoftKeyboardKOKR.java`: 한국어 키보드 구현

### io.rivmt.keyboard.openwnn.KOKR.layout
다양한 키보드 레이아웃 구현을 담당합니다.

- `LayoutDubul.java`: 두벌식 레이아웃
- `LayoutShinSebul.java`: 신세벌식 레이아웃
- `Layout12KeyDubul.java`: 12키 두벌식 레이아웃
- `Layout12KeySebul.java`: 12키 세벌식 레이아웃

### io.rivmt.keyboard.openwnn.KOKR.converter
문자 변환을 담당하는 클래스들을 포함합니다.

- `HanjaConverter.java`: 한자 변환기

### io.rivmt.keyboard.openwnn.KOKR.preference
설정 관리를 위한 클래스들을 포함합니다.

- `KeystrokePreference.java`: 키스트로크 설정

### io.rivmt.keyboard.openwnn.KOKR.trie
단어 사전을 위한 트라이(Trie) 구조 관련 클래스들을 포함합니다. 