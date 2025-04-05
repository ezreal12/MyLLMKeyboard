# OpenWnn 한국어 키보드 기능별 파일 매핑

## 한글 입력 및 조합 기능

### 한글 조합 엔진
- **주요 기능**: 한글 자모를 조합하여 완성형 한글로 변환
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/HangulEngine.java`: 한글 조합 엔진 코어
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/TwelveHangulEngine.java`: 12키 한글 조합 엔진
  - `app/src/main/java/io/rivmt/keyboard/openwnn/ComposingText.java`: 조합 중인 텍스트 관리

### 다양한 한글 입력 방식
- **주요 기능**: 다양한 한글 자판 입력 방식 지원
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/layout/LayoutDubul.java`: 두벌식 레이아웃
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/layout/LayoutShinSebul.java`: 신세벌식 레이아웃
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/layout/LayoutGongSebul.java`: 공세벌식 (나랏글) 레이아웃
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/layout/LayoutMoachigiSebul.java`: 모아치기 세벌식 레이아웃
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/layout/Layout12KeyDubul.java`: 12키 두벌식 레이아웃
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/layout/Layout12KeySebul.java`: 12키 세벌식 레이아웃
  - `app/src/main/res/xml/keyboard_dubul.xml`: 두벌식 키보드 레이아웃 정의 XML
  - `app/src/main/res/xml/keyboard_sebul.xml`: 세벌식 키보드 레이아웃 정의 XML

### 한자 변환 기능
- **주요 기능**: 한글을 한자로 변환
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/converter/HanjaConverter.java`: 한자 변환기
  - `app/src/main/assets/hanja.db`: 한자 변환용 데이터베이스

## 키보드 인터페이스 및 입력 처리

### IME 서비스
- **주요 기능**: 안드로이드 시스템과의 연동 및 입력 서비스 제공
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/OpenWnn.java`: 기본 IME 서비스 클래스
  - `app/src/main/java/io/rivmt/keyboard/openwnn/OpenWnnKOKR.java`: 한국어 IME 서비스 구현
  - `app/src/main/AndroidManifest.xml`: IME 서비스 등록 및 애플리케이션 설정
  - `app/src/main/res/xml/method_ko.xml`: 키보드 메소드 정의

### 키보드 UI 및 입력 처리
- **주요 기능**: 키보드 UI 렌더링 및 터치 입력 처리
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/DefaultSoftKeyboard.java`: 기본 소프트 키보드 클래스
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/DefaultSoftKeyboardKOKR.java`: 한국어 소프트 키보드 구현
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/DefaultSoftKeyboardViewKOKR.java`: 한국어 소프트 키보드 뷰
  - `app/src/main/java/io/rivmt/keyboard/openwnn/Key.java`: 키 객체 정의
  - `app/src/main/java/io/rivmt/keyboard/openwnn/ModifierKey.java`: 특수 키 (Shift, Alt 등) 정의
  - `app/src/main/res/layout/keyboard_view.xml`: 키보드 뷰 레이아웃

### 후보 단어 및 자동 완성
- **주요 기능**: 후보 단어 목록 표시 및 자동 완성 처리
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/CandidatesViewManager.java`: 후보 단어 뷰 관리 인터페이스
  - `app/src/main/java/io/rivmt/keyboard/openwnn/TextCandidatesViewManager.java`: 텍스트 후보 단어 뷰 구현
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/CandidatesViewManagerKOKR.java`: 한국어 후보 단어 뷰 구현
  - `app/src/main/res/layout/candidate_view.xml`: 후보 단어 뷰 레이아웃

## 이벤트 처리 시스템

### 이벤트 클래스
- **주요 기능**: 키보드 내 다양한 이벤트 정의 및 처리
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/OpenWnnEvent.java`: 이벤트 기본 클래스
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/InputCharEvent.java`: 문자 입력 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/InputKeyEvent.java`: 키 입력 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/InputSoftKeyEvent.java`: 소프트 키 입력 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/SoftKeyFlickEvent.java`: 소프트 키 플릭 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/SoftKeyGestureEvent.java`: 소프트 키 제스처 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/SoftKeyLongPressEvent.java`: 소프트 키 길게 누름 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/EngineModeChangeEvent.java`: 엔진 모드 변경 이벤트
  - `app/src/main/java/io/rivmt/keyboard/openwnn/event/CommitComposingTextEvent.java`: 조합 텍스트 확정 이벤트

## 사용자 설정 및 환경설정

### 설정 UI
- **주요 기능**: 키보드 설정 UI 및 설정 저장/로드
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/OpenWnnControlPanelKOKR.java`: 설정 UI 액티비티
  - `app/src/main/res/xml/preference.xml`: 설정 화면 XML 정의
  - `app/src/main/res/xml/advanced_preference.xml`: 고급 설정 화면 XML 정의

### 특수 설정 구현
- **주요 기능**: 특수 설정 기능 구현
- **관련 파일**:
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/preference/KeystrokePreference.java`: 키스트로크 설정
  - `app/src/main/java/io/rivmt/keyboard/openwnn/KOKR/ListLangKeyActionDialogActivity.java`: 언어 키 액션 설정 다이얼로그

## 테마 및 스타일링

### 테마 및 스타일 리소스
- **주요 기능**: 키보드 테마 및 스타일 정의
- **관련 파일**:
  - `app/src/main/res/values/styles.xml`: 스타일 정의
  - `app/src/main/res/values/colors.xml`: 색상 정의
  - `app/src/main/res/values/dimens.xml`: 크기 정의
  - `app/src/main/res/values-night/colors.xml`: 야간 모드 색상 정의
  - `app/src/main/res/drawable/`: 키보드 배경 및 키 그래픽

## 네이티브 코드 및 성능 최적화

### 네이티브 코드
- **주요 기능**: C/C++ 네이티브 코드 구현
- **관련 파일**:
  - `app/src/main/cpp/`: 네이티브 코드 디렉토리
  - `app/src/main/cpp/openwnndic-korean.cpp`: 한국어 사전 관련 네이티브 코드
  - `app/src/main/java/io/rivmt/keyboard/openwnn/OpenWnnDictionaryImplJni.java`: 네이티브 코드 JNI 인터페이스 