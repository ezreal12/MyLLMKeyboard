# OpenWnn 한국어 키보드 시작하기

## 개발 환경 설정

### 필수 요구사항
- Android Studio 4.1 이상
- JDK 8 이상
- Android SDK API 레벨 21 이상
- Android NDK (네이티브 코드 빌드용)
- Git

### 프로젝트 복제 및 설정
1. 프로젝트 리포지토리 복제:
   ```bash
   git clone https://github.com/username/Openwnn-korean-custom.git
   cd Openwnn-korean-custom
   ```

2. Android Studio에서 프로젝트 열기:
   - Android Studio 실행
   - `File` > `Open...` 선택
   - 복제한 프로젝트 디렉토리 선택 후 `OK` 클릭

3. 프로젝트 동기화:
   - Android Studio에서 자동으로 Gradle 동기화 진행
   - 필요한 SDK 컴포넌트가 있다면 설치 진행

## 프로젝트 빌드 및 실행

### 빌드 방법
1. Android Studio에서 빌드:
   - `Build` > `Make Project` 선택
   - 또는 단축키 `Ctrl+F9` (Windows/Linux) / `Cmd+F9` (macOS) 사용

2. 명령줄에서 빌드:
   ```bash
   ./gradlew assembleDebug
   ```

### 앱 설치 및 테스트
1. 안드로이드 기기 또는 에뮬레이터 연결

2. 앱 설치:
   - Android Studio에서: `Run` > `Run 'app'` 선택
   - 또는 명령줄에서: 
     ```bash
     ./gradlew installDebug
     ```

3. 키보드 활성화:
   - 기기의 `설정` > `시스템` > `언어 및 입력` > `가상 키보드` > `키보드 관리` 이동
   - `OpenWnn 한국어 키보드` 활성화

4. 키보드 선택:
   - 텍스트 입력 필드 터치
   - 키보드 전환 버튼을 통해 `OpenWnn 한국어 키보드` 선택

## 개발 시작하기

### 프로젝트 구조 이해
- 주요 파일 및 디렉토리에 대한 자세한 내용은 [프로젝트 구조](project_structure.md) 문서 참조
- 핵심 클래스 및 구성 요소는 [핵심 모듈](core_modules.md) 문서 참조

### 코드 수정 및 기능 추가
1. 소스 코드는 `app/src/main/java/io/rivmt/keyboard/openwnn/` 디렉토리에 위치

2. 한글 관련 코드는 주로 `KOKR` 패키지에 있음:
   - 한글 조합 엔진: `KOKR/HangulEngine.java`
   - 키보드 레이아웃: `KOKR/layout/` 디렉토리

3. 레이아웃 및 리소스:
   - XML 레이아웃: `app/src/main/res/xml/` 및 `app/src/main/res/layout/`
   - 문자열 리소스: `app/src/main/res/values/strings.xml`

4. 설정 관련:
   - 설정 UI: `OpenWnnControlPanelKOKR.java`
   - 설정 XML: `app/src/main/res/xml/preference.xml`

### 디버깅 및 테스트
1. 로그 확인:
   - LogCat 사용: Android Studio의 `View` > `Tool Windows` > `Logcat` 선택
   - 필터링: `io.rivmt.keyboard.openwnn` 태그로 필터링하여 관련 로그만 확인

2. 디버깅:
   - 중단점 설정: 코드 라인 번호 왼쪽 여백 클릭
   - 디버그 모드로 실행: `Run` > `Debug 'app'` 선택

## 기여 방법

### 코드 스타일 및 가이드라인
- 자바 코드 스타일 가이드 준수
- 모든 새로운 코드에 적절한 주석 추가
- 이슈 번호를 커밋 메시지에 포함

### 풀 리퀘스트 제출
1. 포크 및 브랜치 생성:
   - 리포지토리 포크
   - 새 기능 브랜치 생성: `git checkout -b feature/new-feature`

2. 변경 사항 커밋:
   - 변경사항 커밋: `git commit -am "Add new feature"`
   - 포크에 푸시: `git push origin feature/new-feature`

3. 풀 리퀘스트 생성:
   - GitHub UI를 통해 원본 리포지토리로 풀 리퀘스트 생성
   - 변경 사항 설명 및 관련 이슈 언급

## 문제 해결

### 일반적인 빌드 문제
- **Gradle 빌드 실패**: `File` > `Invalidate Caches / Restart` 실행 후 재시도
- **SDK 관련 오류**: Android Studio의 SDK Manager를 통해 필요한 SDK 패키지 설치
- **NDK 관련 오류**: Android Studio의 SDK Manager에서 NDK 설치 확인

### 런타임 문제
- **IME 서비스 로드 실패**: 기기의 입력 방법 설정에서 OpenWnn이 활성화되어 있는지 확인
- **한글 조합 문제**: `HangulEngine.java` 디버깅을 통해 자모 조합 로직 확인

## 추가 문서
- [프로젝트 개요](project_overview.md)
- [핵심 파일 목록](core_files.md)
- [핵심 설정](core_settings.md)
- [실행 흐름](execution_flow.md)
- [기능 목록](project_features.md)
- [기능별 파일 매핑](feature_files_mapping.md) 