# OpenWnn 한국어 키보드 핵심 설정

## 빌드 설정

### build.gradle (프로젝트 레벨)
```gradle
// Top-level build file
buildscript {
    repositories {
        google()
        jcenter()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:4.1.0'
    }
}

allprojects {
    repositories {
        google()
        jcenter()
    }
}
```

### app/build.gradle (앱 레벨)
```gradle
apply plugin: 'com.android.application'

android {
    compileSdkVersion 30
    defaultConfig {
        applicationId "io.rivmt.keyboard.openwnn"
        minSdkVersion 21
        targetSdkVersion 30
        versionCode 23080924
        versionName "23080924"
        externalNativeBuild {
            cmake {
                cppFlags ""
            }
        }
    }
    
    // 서명 설정
    signingConfigs {
        release {
            // 키스토어 정보
        }
    }
    
    buildTypes {
        release {
            minifyEnabled false
            proguardFiles getDefaultProguardFile('proguard-android.txt'), 'proguard-rules.pro'
            signingConfig signingConfigs.release
        }
    }
    
    // NDK 설정
    externalNativeBuild {
        cmake {
            path "src/main/cpp/CMakeLists.txt"
        }
    }
}

dependencies {
    implementation 'androidx.appcompat:appcompat:1.2.0'
    implementation 'org.greenrobot:eventbus:3.2.0'
}
```

## AndroidManifest.xml 설정

### 주요 설정 요소

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android"
    package="io.rivmt.keyboard.openwnn"
    android:versionCode="23080924"
    android:versionName="23080924">
    
    <!-- 진동 권한 -->
    <uses-permission android:name="android.permission.VIBRATE" />
    
    <application
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:allowBackup="true"
        android:fullBackupContent="true">
        
        <!-- 키보드 IME 서비스 등록 -->
        <service
            android:id="@+id/openwnn_korean"
            android:name="io.rivmt.keyboard.openwnn.OpenWnnKOKR"
            android:label="@string/ime_name"
            android:permission="android.permission.BIND_INPUT_METHOD"
            android:exported="true">
            <intent-filter>
                <action android:name="android.view.InputMethod" />
            </intent-filter>
            
            <meta-data
                android:name="android.view.im"
                android:resource="@xml/method_ko" />
        </service>
        
        <!-- 설정 액티비티 -->
        <activity
            android:name="io.rivmt.keyboard.openwnn.OpenWnnControlPanelKOKR"
            android:label="@string/preference_ime_setting_app"
            android:taskAffinity=""
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
        
        <!-- E-Ink용 아이콘 설정 액티비티 -->
        <activity-alias
            android:name="io.rivmt.keyboard.openwnn.OpenWnnControlPanelKOKREink"
            android:label="@string/preference_ime_setting_app"
            android:taskAffinity=""
            android:exported="true"
            android:enabled="false"
            android:icon="@mipmap/ic_launcher_eink"
            android:targetActivity="io.rivmt.keyboard.openwnn.OpenWnnControlPanelKOKR">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity-alias>
        
        <!-- 언어 키 액션 다이얼로그 -->
        <activity android:name="io.rivmt.keyboard.openwnn.KOKR.ListLangKeyActionDialogActivity"
            android:theme="@android:style/Theme.Translucent.NoTitleBar"
            android:launchMode="singleInstance"
            android:excludeFromRecents="true"
            android:windowSoftInputMode="stateVisible"/>
    </application>
</manifest>
```

## 키보드 메소드 설정 (app/src/main/res/xml/method_ko.xml)

```xml
<?xml version="1.0" encoding="utf-8"?>
<input-method xmlns:android="http://schemas.android.com/apk/res/android"
    android:settingsActivity="io.rivmt.keyboard.openwnn.OpenWnnControlPanelKOKR">
    <subtype
        android:label="@string/ime_name"
        android:imeSubtypeLocale="ko_KR"
        android:imeSubtypeMode="keyboard" />
</input-method>
```

## 중요 설정 프로퍼티

### SharedPreferences 키

| 설정 키 | 설명 | 기본값 |
|---------|------|--------|
| `keyboard_layout_ko` | 키보드 레이아웃 (두벌식, 세벌식 등) | `dubul` |
| `keyboard_theme` | 키보드 테마 | `default` |
| `hangul_compound_moachigi` | 모아치기 기능 활성화 여부 | `false` |
| `full_moachigi` | 완전 모아치기 기능 활성화 여부 | `true` |
| `keyboard_vibration` | 키보드 진동 활성화 여부 | `true` |
| `keyboard_vibration_duration` | 키보드 진동 시간 | `20` |
| `auto_space` | 자동 공백 기능 활성화 여부 | `false` |
| `quick_period` | 빠른 마침표 입력 기능 활성화 여부 | `true` |
| `space_reset_johab` | 스페이스로 조합 초기화 여부 | `true` |
| `standard_jamo` | 표준 자모 사용 여부 | `false` |
| `lang_key_action` | 언어 키 액션 | `switch_kor_eng` |
| `lang_key_long_action` | 언어 키 길게 누름 액션 | `list_actions` |
| `long_press_delay` | 길게 누름 인식 시간 | `500` |
| `flick_action_up` | 위로 플릭 액션 | `shift` |
| `flick_action_down` | 아래로 플릭 액션 | `symbol` |

## 변경 가능한 키보드 레이아웃 종류

| 레이아웃 ID | 설명 | 클래스 |
|------------|------|--------|
| `dubul` | 두벌식 (표준 한국어 쿼티) | `LayoutDubul` |
| `sebul` | 세벌식 | `LayoutShinSebul` |
| `sebul_390` | 세벌식 390 | `LayoutShinSebul` |
| `sebul_391` | 세벌식 391 | `LayoutShinSebul` |
| `sebul_393` | 세벌식 393 (최종) | `LayoutShinSebul` |
| `naratgeul` | 나랏글 | `LayoutGongSebul` |
| `moachigi_sebul` | 모아치기 세벌식 | `LayoutMoachigiSebul` |
| `dubul_12key` | 12키 두벌식 | `Layout12KeyDubul` |
| `sebul_12key` | 12키 세벌식 | `Layout12KeySebul` |

## 테마 설정 옵션

| 테마 ID | 설명 |
|---------|------|
| `default` | 기본 테마 (밝은 테마) |
| `dark` | 어두운 테마 |
| `flat_dark` | 플랫 디자인 어두운 테마 |
| `eink` | E-Ink 디바이스용 테마 | 