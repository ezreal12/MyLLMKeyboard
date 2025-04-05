# OpenWnn 한국어 키보드 핵심 모듈

## 1. 입력 서비스 모듈 (Input Service)

### OpenWnnKOKR.java
- **역할**: 안드로이드 IME(Input Method Editor) 서비스 구현, 전체 키보드의 진입점
- **주요 기능**:
  - 입력 이벤트 처리
  - 키보드 상태 관리
  - 다른 모듈과의 통합
  - 안드로이드 IME 인터페이스 구현
- **의존성**: HangulEngine, DefaultSoftKeyboardKOKR, 다양한 이벤트 처리 클래스

## 2. 한글 조합 엔진 모듈 (Hangul Composition Engine)

### HangulEngine.java
- **역할**: 한글 자모를 조합하여 완성형 한글로 변환
- **주요 기능**:
  - 초성, 중성, 종성 조합
  - 모아치기 기능 (자모 순서에 상관없이 조합)
  - 백스페이스 처리
  - 자모 조합 기록 유지
- **관련 클래스**: TwelveHangulEngine (12키 입력을 위한 확장)

## 3. 키보드 레이아웃 모듈 (Keyboard Layout)

### DefaultSoftKeyboardKOKR.java
- **역할**: 키보드 UI 관리 및 입력 처리
- **주요 기능**:
  - 키보드 레이아웃 렌더링
  - 터치 이벤트 처리
  - 키 입력 이벤트 생성
  - 키보드 모드 전환

### 레이아웃 클래스
- **역할**: 다양한 한글 입력 방식 레이아웃 정의
- **종류**:
  - `LayoutDubul.java`: 두벌식 키보드 레이아웃
  - `LayoutShinSebul.java`: 신세벌식 키보드 레이아웃
  - `Layout12KeyDubul.java`: 12키 두벌식 레이아웃
  - `Layout12KeySebul.java`: 12키 세벌식 레이아웃
  - `LayoutGongSebul.java`: 공세벌식 키보드 레이아웃
  - `LayoutMoachigiSebul.java`: 모아치기 세벌식 레이아웃
  - `LayoutAlphabet.java`: 영문 키보드 레이아웃
  - `LayoutSymbol.java`: 기호 키보드 레이아웃

## 4. 이벤트 처리 모듈 (Event Handling)

### 이벤트 클래스
- **역할**: 키보드 내 다양한 이벤트 정의 및 처리
- **주요 이벤트**:
  - `InputCharEvent.java`: 문자 입력 이벤트
  - `InputKeyEvent.java`: 키 입력 이벤트
  - `InputSoftKeyEvent.java`: 소프트 키 입력 이벤트
  - `SoftKeyFlickEvent.java`: 소프트 키 플릭 이벤트
  - `SoftKeyGestureEvent.java`: 소프트 키 제스처 이벤트
  - `SoftKeyLongPressEvent.java`: 소프트 키 길게 누름 이벤트
  - `EngineModeChangeEvent.java`: 엔진 모드 변경 이벤트
  - `CommitComposingTextEvent.java`: 조합 텍스트 확정 이벤트

## 5. 후보 단어 및 예측 모듈 (Candidates & Prediction)

### TextCandidatesViewManager.java
- **역할**: 사용자 입력에 기반한 후보 단어 목록 표시 및 관리
- **주요 기능**:
  - 후보 단어 목록 렌더링
  - 후보 단어 선택 처리
  - 페이지 네비게이션

### CandidatesViewManagerKOKR.java
- **역할**: 한국어 특화 후보 단어 관리

## 6. 사전 및 변환 모듈 (Dictionary & Conversion)

### OpenWnnDictionaryImpl.java
- **역할**: 사전 데이터 관리 및 검색

### HanjaConverter.java
- **역할**: 한글을 한자로 변환
- **주요 기능**: 
  - 한자 사전 검색
  - 한글-한자 변환 처리

## 7. 설정 모듈 (Preferences)

### OpenWnnControlPanelKOKR.java
- **역할**: 키보드 설정 UI 구현
- **주요 기능**:
  - 사용자 설정 표시 및 저장
  - 키보드 레이아웃 선택
  - 테마 선택
  - 고급 설정 관리

### KeystrokePreference.java
- **역할**: 특수 키 할당 및 관리 