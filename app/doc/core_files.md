# OpenWnn 한국어 키보드 핵심 파일

## 핵심 Java 파일

| 파일명 | 설명 | 중요도 |
|--------|------|--------|
| `OpenWnnKOKR.java` | 키보드 IME 서비스 구현의 메인 클래스 | ★★★★★ |
| `HangulEngine.java` | 한글 조합 엔진 구현 | ★★★★★ |
| `DefaultSoftKeyboardKOKR.java` | 한국어 소프트 키보드 UI 및 처리 구현 | ★★★★★ |
| `DefaultSoftKeyboardViewKOKR.java` | 한국어 소프트 키보드 뷰 구현 | ★★★★ |
| `EngineMode.java` | 입력 엔진 모드 관리 | ★★★★ |
| `OpenWnnControlPanelKOKR.java` | 키보드 설정 UI 구현 | ★★★★ |
| `TwelveHangulEngine.java` | 12키 한글 조합 엔진 | ★★★ |
| `OpenWnnDictionaryImpl.java` | 사전 구현 | ★★★ |
| `TextCandidatesViewManager.java` | 후보 단어 뷰 관리 | ★★★ |
| `ComposingText.java` | 조합 중인 텍스트 관리 | ★★★ |

## 키보드 레이아웃 파일

| 파일명 | 설명 | 중요도 |
|--------|------|--------|
| `LayoutDubul.java` | 두벌식 키보드 레이아웃 | ★★★★ |
| `LayoutShinSebul.java` | 신세벌식 키보드 레이아웃 | ★★★★ |
| `LayoutGongSebul.java` | 공세벌식 키보드 레이아웃 | ★★★ |
| `Layout12KeyDubul.java` | 12키 두벌식 레이아웃 | ★★★ |
| `Layout12KeySebul.java` | 12키 세벌식 레이아웃 | ★★★ |
| `LayoutMoachigiSebul.java` | 모아치기 세벌식 레이아웃 | ★★★ |
| `LayoutAlphabet.java` | 영문 키보드 레이아웃 | ★★★ |
| `LayoutSymbol.java` | 기호 키보드 레이아웃 | ★★★ |

## 이벤트 관련 파일

| 파일명 | 설명 | 중요도 |
|--------|------|--------|
| `InputCharEvent.java` | 문자 입력 이벤트 | ★★★★ |
| `InputKeyEvent.java` | 키 입력 이벤트 | ★★★★ |
| `EngineModeChangeEvent.java` | 엔진 모드 변경 이벤트 | ★★★★ |
| `CommitComposingTextEvent.java` | 조합 텍스트 확정 이벤트 | ★★★★ |
| `SoftKeyFlickEvent.java` | 소프트 키 플릭 이벤트 | ★★★ |
| `SoftKeyGestureEvent.java` | 소프트 키 제스처 이벤트 | ★★★ |
| `SoftKeyLongPressEvent.java` | 소프트 키 길게 누름 이벤트 | ★★★ |
| `InputTimeoutEvent.java` | 입력 타임아웃 이벤트 | ★★★ |

## 변환기 관련 파일

| 파일명 | 설명 | 중요도 |
|--------|------|--------|
| `HanjaConverter.java` | 한자 변환기 | ★★★ |

## 설정 관련 파일

| 파일명 | 설명 | 중요도 |
|--------|------|--------|
| `KeystrokePreference.java` | 키스트로크 설정 | ★★★ |

## 리소스 및 설정 파일

| 파일명 | 설명 | 중요도 |
|--------|------|--------|
| `AndroidManifest.xml` | 앱 매니페스트 | ★★★★★ |
| `app/build.gradle` | 앱 빌드 설정 | ★★★★ |
| `build.gradle` | 프로젝트 빌드 설정 | ★★★★ |
| `app/src/main/res/xml/method_ko.xml` | 키보드 입력기 설정 | ★★★★ |
| `app/src/main/res/values/strings.xml` | 문자열 리소스 | ★★★★ |
| `app/src/main/res/xml/keyboard_dubul.xml` | 두벌식 키보드 레이아웃 정의 | ★★★ |
| `app/src/main/res/xml/keyboard_sebul.xml` | 세벌식 키보드 레이아웃 정의 | ★★★ | 