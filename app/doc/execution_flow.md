# OpenWnn 한국어 키보드 실행 흐름

## 애플리케이션 초기화

1. **애플리케이션 설치**
   - Android 시스템에 IME 서비스 등록

2. **OpenWnnKOKR 서비스 시작**
   - `onCreate()`: 이벤트 버스 등록, 한자 변환 데이터베이스 복사
   - 필요한 엔진 초기화 (HangulEngine, TwelveHangulEngine 등)

3. **사용자 설정 로드**
   - 키보드 레이아웃 타입 (두벌식, 세벌식 등)
   - 테마 설정
   - 키보드 옵션 (모아치기, 진동 등)

## 키보드 활성화 및 입력 처리

1. **키보드 활성화**
   - 안드로이드 시스템에서 텍스트 입력 필드에 포커스가 가면 `onStartInput()` 호출
   - `onCreateInputView()`: 키보드 UI 생성
   - `onStartInputView()`: 현재 입력 필드 정보를 바탕으로 키보드 초기화

2. **키보드 입력 처리**
   - **하드웨어 키보드 입력**
     - `onKeyDown()` → `processKeyEvent()` → `inputChar()`
   
   - **소프트 키보드 입력**
     - 터치 이벤트 → `DefaultSoftKeyboardKOKR` 에서 처리
     - 이벤트 버스를 통해 이벤트 발송 → 해당 이벤트 핸들러에서 처리

3. **입력 이벤트 처리 순서**
   - **터치/키 입력 감지**
     - 터치 이벤트 → `onTouchEvent()`
     - 하드웨어 키 → `onKeyDown()`
   
   - **이벤트 생성 및 발송**
     - `InputCharEvent`, `InputKeyEvent`, `InputSoftKeyEvent` 등 생성
     - EventBus를 통해 발송
   
   - **입력 처리**
     - 특수 키 처리 (Shift, 언어 전환, 백스페이스 등)
     - 일반 문자 처리 → `HangulEngine`에 전달

## 한글 조합 처리

1. **한글 자모 입력**
   - 입력된 키 코드를 자모로 변환
   - `HangulEngine.inputCode()` → `inputJamo()`

2. **자모 조합 및 완성형 한글 생성**
   - 초성, 중성, 종성 조합
   - 모아치기 처리 (활성화된 경우)
   - 도깨비불 현상 처리 (예: 종성이 다음 음절의 초성으로 이동)

3. **조합 텍스트 표시**
   - `HangulEngine`에서 조합 문자열 생성
   - `SetComposingEvent` 이벤트 발생
   - 이벤트 리스너에서 `InputConnection.setComposingText()` 호출하여 화면에 표시

4. **텍스트 확정**
   - Enter, 스페이스 등 입력 시 현재 조합 중인 텍스트 확정
   - `CommitComposingTextEvent` 이벤트 발생
   - 이벤트 리스너에서 `InputConnection.commitText()` 호출

## 후보 단어 및 자동 완성

1. **후보 단어 검색**
   - 현재 입력된 텍스트에 기반하여 후보 단어 검색
   - `OpenWnnDictionaryImpl`을 통한 사전 검색

2. **후보 단어 표시**
   - `TextCandidatesViewManager`에서 후보 단어 목록 렌더링
   - 한자 변환의 경우 `HanjaConverter`에서 변환 후보 검색

3. **후보 단어 선택**
   - 사용자가 후보 단어 선택 시 `InputConnection.commitText()`로 텍스트 확정

## 키보드 모드 변경

1. **레이아웃 전환**
   - 언어 키 (한/영) 또는 기호 키 등을 통한 모드 전환
   - `EngineModeChangeEvent` 이벤트 발생
   - 현재 레이아웃에 따른 키보드 UI 갱신

2. **12키 / QWERTY 전환**
   - 사용자 설정 또는 화면 방향에 따른 레이아웃 전환
   - 해당 엔진으로 전환 (HangulEngine 또는 TwelveHangulEngine)

## 키보드 비활성화

1. **입력 완료 처리**
   - `onFinishInput()`: 현재 조합 상태 초기화, 리소스 정리
   - `onFinishInputView()`: 키보드 뷰 정리

2. **키보드 숨김**
   - `hideWindow()`: 키보드 UI 숨김
   - 종료 시 `onDestroy()`에서 이벤트 버스 등록 해제 