# OpenWnn 한국어 키보드 화면 목록

## 1. 메인 키보드 화면

### 한글 두벌식 키보드
- **화면 ID**: `keyboard_dubul`
- **관련 클래스**: `LayoutDubul.java`, `DefaultSoftKeyboardKOKR.java`
- **설명**: 표준 두벌식 한글 키보드 화면
- **주요 기능**:
  - 한글 입력
  - 특수문자 입력
  - Shift 키를 통한 대문자 전환
  - 숫자 키보드로 전환
  - 언어 전환

### 한글 세벌식 키보드
- **화면 ID**: `keyboard_sebul`
- **관련 클래스**: `LayoutShinSebul.java`, `DefaultSoftKeyboardKOKR.java`
- **설명**: 세벌식 한글 키보드 화면
- **주요 기능**:
  - 한글 입력 (세벌식)
  - 특수문자 입력
  - 다양한 세벌식 자판 지원 (최종, 390, 391, 393)

### 12키 한글 키보드
- **화면 ID**: `keyboard_12key`
- **관련 클래스**: `Layout12KeyDubul.java`, `Layout12KeySebul.java`
- **설명**: 전화기 형태의 12키 한글 키보드 화면
- **주요 기능**:
  - 한글 입력 (두벌식 또는 세벌식)
  - 플릭 입력 지원
  - 길게 눌러 추가 문자 입력

### 영문 키보드
- **화면 ID**: `keyboard_alphabet`
- **관련 클래스**: `LayoutAlphabet.java`
- **설명**: 영문 입력을 위한 키보드 화면
- **주요 기능**:
  - 영문 입력
  - 특수문자 입력
  - Shift 키를 통한 대문자 전환

### 숫자/기호 키보드
- **화면 ID**: `keyboard_symbol`
- **관련 클래스**: `LayoutSymbol.java`
- **설명**: 숫자 및 기호 입력을 위한 키보드 화면
- **주요 기능**:
  - 숫자 입력
  - 특수 기호 입력
  - 이모티콘 입력

## 2. 후보 단어 화면

### 후보 단어 목록
- **화면 ID**: `candidates_view`
- **관련 클래스**: `TextCandidatesViewManager.java`, `CandidatesViewManagerKOKR.java`
- **설명**: 입력 중인 텍스트에 대한 후보 단어를 표시하는 화면
- **주요 기능**:
  - 후보 단어 목록 표시
  - 후보 단어 선택 처리
  - 페이지 이동

### 한자 변환 후보 목록
- **화면 ID**: `hanja_candidates_view`
- **관련 클래스**: `TextCandidatesViewManager.java`, `HanjaConverter.java`
- **설명**: 한글을 한자로 변환할 때 후보 한자를 표시하는 화면
- **주요 기능**:
  - 한자 후보 목록 표시
  - 한자 선택 처리
  - 페이지 이동

## 3. 설정 관련 화면

### 설정 메인 화면
- **화면 ID**: `settings_main`
- **관련 클래스**: `OpenWnnControlPanelKOKR.java`
- **설명**: 키보드 설정을 위한 메인 화면
- **주요 기능**:
  - 한글 입력 방식 선택
  - 테마 선택
  - 진동 설정
  - 고급 설정으로 이동

### 고급 설정 화면
- **화면 ID**: `settings_advanced`
- **관련 클래스**: `OpenWnnControlPanelKOKR.java`
- **설명**: 고급 키보드 설정을 위한 화면
- **주요 기능**:
  - 모아치기 설정
  - 자동 공백 설정
  - 플릭 액션 설정
  - 길게 누름 동작 설정

### 언어 키 액션 선택 대화상자
- **화면 ID**: `lang_key_action_dialog`
- **관련 클래스**: `ListLangKeyActionDialogActivity.java`
- **설명**: 언어 키 동작을 선택하기 위한 대화상자
- **주요 기능**:
  - 언어 키 동작 목록 표시
  - 언어 키 동작 선택

## 4. 테마별 키보드 화면

### 밝은 테마 키보드
- **테마 ID**: `default`
- **설명**: 기본 밝은 테마가 적용된 키보드 화면

### 어두운 테마 키보드
- **테마 ID**: `dark`
- **설명**: 어두운 테마가 적용된 키보드 화면

### 플랫 어두운 테마 키보드
- **테마 ID**: `flat_dark`
- **설명**: 플랫 디자인 어두운 테마가 적용된 키보드 화면

### E-Ink 테마 키보드
- **테마 ID**: `eink`
- **설명**: E-Ink 디바이스용 테마가 적용된 키보드 화면 