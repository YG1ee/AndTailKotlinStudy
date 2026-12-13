# 03. CLI에서 첫 화면까지

[목차](../CURRICULUM.md) · [기기 연결](../android-cli.md) · [다음](../04-compose/README.md)

**목표:** 원본과 다른 ID로 설치한 연습 앱에서 `Text` 한 줄을 바꿔 보고, 실행한 Activity를 찾는다. 이번 주는 네트워크 엔진이 필요 없다.

## Android가 앱을 여는 순서

웹에서는 HTML에 JS 번들을 연결하지만 Android는 설치된 APK의 Manifest를 읽는다. `MAIN`과 `LAUNCHER`가 붙은 Activity가 런처 진입점이다. 시스템이 Activity를 만들고 `onCreate`를 호출하면 `setContent`로 Compose 트리를 시작한다. `onCreate`는 Kotlin의 `main()`처럼 한 번만 실행된다는 보장이 없다. 회전 때 다시 만들어질 수 있다.

`settings.gradle.kts`는 프로젝트 구조와 플러그인 저장소, `build.gradle.kts`는 빌드 규칙과 의존성을 선언한다. Gradle Wrapper는 Gradle 자체 버전을 고정한다. pnpm의 lockfile처럼 모든 라이브러리 버전을 고정하지는 않는다.

| 일차 | 직접 할 일 → 확인 | 분 |
|---|---|---:|
| 1 | 원본 `android/src/main/AndroidManifest.xml`에서 `.App`, `MainActivity`, `.IPNService`를 찾는다. `K/MainActivity.kt`의 `onCreate`에서 `setContent`까지 호출 순서를 그린다. | 60 |
| 2 | 아래 SDK와 Wrapper를 준비한다. `./gradlew --version`에서 Gradle 실행 JVM과 버전을 확인한다. | 90–120 |
| 3 | 실습용 설정과 Manifest를 작성한다. `./gradlew tasks --all`에서 `assembleDebug`와 `installDebug`를 찾는다. | 90 |
| 4 | 최소 Activity를 작성하고 빌드·설치한다. 런처에서 앱을 열고 문자열 한 글자를 바꿔 재설치한다. | 90–120 |
| 5 | `onCreate`에 임시 로그를 넣고 회전 전후를 관찰한다. 앱 ID와 클래스 경로를 각각 설명한다. | 75 |

## 실습용 뼈대 만들기

아래는 **새 프로젝트용 예시**다. 원본을 복사해 패키지명만 바꾸면 Go 산출물과 버전 파일 의존성도 따라온다. 빈 `../AndTailClone/`에 단일 루트 모듈을 만든다. 기존 작업물이 있다면 덮어쓰지 않는다.

1. [Command-line Tools](https://developer.android.com/tools/sdkmanager)를 설치한 환경에서 `ANDROID_HOME`이 SDK 루트를 가리키는지 확인한다. `cmdline-tools/latest/bin`과 `platform-tools`를 PATH에 둔다. `sdkmanager --list`에서 원본의 `android/gradle.properties`에 적힌 패키지 이름을 확인한다. 해당 버전이 보이면 `sdkmanager "platform-tools" "platforms;android-37.0" "build-tools;36.0.0"`으로 준비한다. 목록에 없다면 SDK 채널과 프로젝트 버전부터 대조한다.
2. 원본 `android/`의 `gradlew`, `gradle/wrapper/`만 같은 상대 경로로 복사한다. CLI에서 Gradle을 실행할 JDK와 `JAVA_HOME`을 준비한다. 원본 CI는 JDK 21, Kotlin 실습은 JDK 17이다. `mise exec java@temurin-21 -- ./gradlew --version`처럼 설치한 JDK를 명시할 수 있다. Gradle 실행 JDK와 앱의 JVM 바이트코드 목표는 별개다.
3. 다음 두 파일을 만든다. AGP 9의 내장 Kotlin을 사용하며, 버전은 교재의 원본 기준이다.

`settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories { google(); mavenCentral(); gradlePluginPortal() }
}
dependencyResolutionManagement {
    repositories { google(); mavenCentral() }
}
rootProject.name = "AndTailClone"
```

`build.gradle.kts`:

```kotlin
plugins {
    id("com.android.application") version "9.4.1"
    id("org.jetbrains.kotlin.plugin.compose") version "2.4.21"
}
android {
    namespace = "study.picker"
    compileSdk = 37
    defaultConfig {
        applicationId = "study.picker"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "0.1"
    }
    buildFeatures { compose = true }
}
dependencies {
    implementation(platform("androidx.compose:compose-bom:2026.09.00"))
    implementation("androidx.activity:activity-compose:1.13.0")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.foundation:foundation")
}
```

`src/main/AndroidManifest.xml`:

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application android:label="Picker Study">
        <activity android:name=".MainActivity" android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

`src/main/java/study/picker/MainActivity.kt`:

```kotlin
package study.picker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { Text("Picker Study") }
    }
}
```

`:` 뒤의 `ComponentActivity()`는 상위 클래스 생성자 호출이다. `override`는 부모가 제공한 콜백을 재정의한다. `Bundle?`의 `?`는 복원할 상태가 없을 수도 있다는 뜻이다.

프로젝트 루트에서 `./gradlew assembleDebug` → `adb devices` → `./gradlew installDebug` → `adb shell am start -n study.picker/.MainActivity`. `android.util.Log.d("Study", "created")`를 넣었다면 `adb logcat -s Study:D`로 확인한다. 첫 글자가 상태 표시줄에 겹치면 04의 `Scaffold` 안쪽 여백을 적용한다.

**막히면:** 플러그인 해석 실패는 저장소·버전, SDK 위치 오류는 `ANDROID_HOME` 또는 로컬 `sdk.dir`, 설치 실패는 `adb devices`와 해당 기기의 API 수준부터 확인한다. 기기를 바꾸면 기존 앱과 debug 서명이 다를 수도 있다.

<a id="baseline"></a>
## 선택: 원본 기준 빌드

원본 `README.md`의 준비 조건과 `Makefile`의 `androidsdk`, `tailscale-debug`를 먼저 읽는다. SDK·NDK와 Go 도구를 준비한 별도 환경의 `../AndTail/`에서 `make tailscale-debug`를 실행해 **수정 전** 성공 여부와 첫 실패 태스크를 기록한다. 실습 앱의 `assembleDebug`만으로는 원본이 요구하는 AAR까지 만들지 않는다. 연습용 브랜치가 준비됐다면 표시 문자열 하나만 바꾸고 diff와 빌드 결과를 확인해도 좋다.

**완료 질문:** `applicationId`만 바꾸면 `study.picker.MainActivity`의 Kotlin `package`도 바꿔야 할까? 원본 `android/build.gradle.kts`의 `namespace`와 비교한다.

[Gradle Wrapper](https://docs.gradle.org/current/userguide/gradle_wrapper.html) · [Activity 생명주기](https://developer.android.com/guide/components/activities/activity-lifecycle) · [CLI 빌드](https://developer.android.com/build/building-cmdline)
