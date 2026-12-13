# React에서 Compose로: UI와 CLI 개발 환경

[학습 목차](CURRICULUM.md) · [첫 수업](01-search/README.md)

**Android Studio 없이도 AndTail과 같은 방식으로 UI를 작성할 수 있다.** Jetpack Compose는 JSX처럼 코드로 화면을 선언한다. Android Studio의 장점은 드래그로 배치하는 기능보다 Preview, Live Edit, Layout Inspector를 통해 결과를 빠르게 확인할 수 있다는 점이다.

## 1. 같은 앱 행을 두 방식으로 읽기

왼쪽에는 앱 이름과 패키지명을 세로로 놓고, 오른쪽에는 스위치를 놓아 보자.

```text
┌─────────────────────────────────────┐
│ YouTube                       [ ON ]│
│ com.google.android.youtube          │
└─────────────────────────────────────┘
```

React와 Tailwind에서는 다음과 같이 표현할 수 있다. `Switch`는 값과 변경 콜백을 받는 컴포넌트라고 가정한다.

```jsx
function AppItem({ checked, onChange }) {
  return (
    <div className="flex items-center justify-between p-4">
      <div className="flex flex-col">
        <span>YouTube</span>
        <span>com.google.android.youtube</span>
      </div>
      <Switch checked={checked} onCheckedChange={onChange} />
    </div>
  );
}
```

같은 구조를 Compose로 표현하면 다음과 같다. 아래 코드는 3단계 Android 프로젝트용 예시다. 첫 수업의 `Main.kt`는 Android 라이브러리를 사용하지 않는다.

```kotlin
@Composable
fun AppItem(checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("YouTube")
            Text("com.google.android.youtube")
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
```

바깥 `Row`의 자식은 `Column`과 `Switch` 두 개다. `Column`에 `weight(1f)`를 주면 스위치가 차지한 부분을 제외한 너비를 텍스트에 배정한다. 긴 패키지명으로 바꿔 보면 왜 필요한지 알 수 있다.

`(Boolean) -> Unit`은 JS에서 `(nextChecked) => { ... }` 형태로 전달하던 콜백의 타입이다. 스위치를 누르면 콜백이 새 값을 부모에 알린다. 부모가 바뀐 `checked`를 다시 넘겨야 화면도 바뀐다. React의 제어 컴포넌트와 같은 방식이다.

## 2. 익숙한 개념으로 찾기

| React / CSS | Compose에서 먼저 살펴볼 것 |
|---|---|
| 컴포넌트와 props | `@Composable` 함수와 매개변수 |
| 가로·세로 flex, 요소 겹치기 | `Row`, `Column`, `Box` |
| `width: 100%`, 안쪽 여백 | `Modifier.fillMaxWidth().padding(16.dp)` |
| `gap`, `justify-content: space-between` | `Arrangement.spacedBy(8.dp)`, `Arrangement.SpaceBetween` |
| 긴 목록의 가상 스크롤 | `LazyColumn` |
| `useState` | `remember { mutableStateOf(...) }` |
| `useMemo` | `remember(key) { ... }` |
| 비동기 작업을 시작하는 `useEffect` | `LaunchedEffect(key)` |
| 화면 단위의 외부 상태 저장소 | `ViewModel`이 노출하는 `StateFlow` |

이 표는 개념을 찾는 출발점이다. `dp`는 화면 밀도를 고려한 단위이며 물리 픽셀과 다르다. CSS 클래스와 달리 `Modifier`는 적용 순서가 중요하다. 예를 들어 `clickable` 뒤에 `padding`을 붙이면 여백도 클릭 영역에 포함되고, 순서를 바꾸면 바깥 여백은 제외된다.

또한 `remember`는 해당 UI가 화면 구성에서 빠지면 값을 잊는다. 화면 회전으로 Activity가 다시 만들어져도 검색어를 복원하고 싶다면 `rememberSaveable`을 검토한다. 설치 앱 목록처럼 화면 로직과 연결된 값은 이후 `ViewModel`에서 관리해 본다.

## 3. CLI로 화면을 확인하는 과정

첫 수업에서는 `kotlinc`와 Java만 사용한다. **3단계부터** Android SDK Command-line Tools를 설치하고 `sdkmanager`로 플랫폼과 빌드 도구, `platform-tools`를 준비한다. `platform-tools`에 포함된 `adb`가 PC와 기기의 통신을 담당한다. 프로젝트가 제공하는 `gradlew`를 쓰므로 Gradle을 전역 설치할 필요는 없다.

Android Studio 없이 작업할 때는 Vite의 HMR 대신 **수정 → 빌드·설치 → 기기에서 실행 → 로그 확인**을 반복한다. 검색이나 선택 로직을 화면과 분리해 두면 작은 변경은 기기 없이 빠르게 검사할 수 있다.

### 실행 환경 선택

실기기를 사용하면 에뮬레이터 없이 진행할 수 있다. Kotlin 문법 실습은 세 환경 모두에서 저장소 루트의 `bash run.sh`로 진행할 수 있다. Java와 Kotlin은 실행하는 환경에 각각 준비한다.

| 환경 | 추천 흐름 |
|---|---|
| Linux 데스크톱 | 실기기를 연결할 수 있다면 USB 디버깅 → `adb devices` → `./gradlew installDebug`. PC에서 기기를 조작하고 싶을 때만 `scrcpy`를 실행한다. |
| WSL2 | WSL에서 빌드하고 같은 네트워크의 기기에 무선 ADB로 연결한다. Windows에 연결한 USB 기기가 WSL에 자동으로 보이지 않을 수 있다. |
| 원격 서버 | 서버에서 테스트와 `assembleDebug`를 실행한다. APK를 기기가 연결된 PC로 복사한 뒤 그 PC에서 `adb install -r app-debug.apk`로 설치한다. |

`./gradlew installDebug`는 **Gradle을 실행하는 환경**에서 기기가 보여야 한다. 예를 들어 Windows에서 기기가 보여도 WSL 안의 `adb devices`가 비어 있다면 WSL에서 직접 설치할 수 없다. 이때는 무선으로 연결하거나, WSL에서 빌드한 APK만 Windows로 복사해 Windows의 `adb`로 설치한다.

서버에서 빌드했다면 `find . -path '*/build/outputs/apk/debug/*.apk'`로 실제 파일을 찾는다. 아래는 로컬 Debian 터미널에서 다운로드하고 설치하는 예시다. `user@server`와 원격 경로를 실제 값으로 바꾼다.

```bash
scp user@server:/path/to/app-debug.apk ./app-debug.apk
adb install -r ./app-debug.apk
```

### 기기 연결

- **USB:** 개발자 옵션에서 USB 디버깅을 켜고 데이터 케이블로 연결한다. 스마트폰에서 디버깅 허용 요청을 승인한다.
- **무선:** Android 11 이상에서 PC와 스마트폰을 같은 네트워크에 연결하고 개발자 옵션의 무선 디버깅을 켠다. ‘페어링 코드로 기기 페어링’ 화면의 주소로 `adb pair IP:페어링포트`를 실행하고 코드를 입력한다. 자동 연결되지 않으면 무선 디버깅 기본 화면의 주소로 `adb connect IP:연결포트`를 실행한다. 두 포트는 다를 수 있다.

`adb devices`에서 기기 옆에 `device`가 표시되면 준비된 것이다. `unauthorized`라면 스마트폰의 승인 창을 확인한다. UI는 스마트폰에서 직접 보거나, 그래픽 환경이 있다면 `scrcpy`로 PC에 미러링할 수 있다.

### 학습용 Android 프로젝트

3단계에서 만들 `../AndTailClone/` 루트에서 실행하는 명령이다.

```bash
./gradlew test           # JVM 단위 테스트
./gradlew assembleDebug  # 설치하지 않고 디버그 APK만 빌드
./gradlew installDebug   # 빌드 후 연결된 기기에 설치
adb logcat               # 기기 로그 보기 (Ctrl+C로 종료)
```

`installDebug`는 앱을 설치한다. 설치한 뒤 기기에서 앱 아이콘을 눌러 실행한다. 매번 `assembleDebug`와 `installDebug`를 연달아 실행할 필요는 없다.

### AndTail 원본

원본은 Go 라이브러리 연동도 포함한다. [원본 README의 빌드 안내](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/README.md#L126)를 먼저 읽고 `../AndTail/`에서 `make androidsdk`, `make tailscale-debug` 등의 작업을 확인한다. 원본이 명시한 지원 대상은 **Android 13 이상 ARM64**다. 이 제약을 첫 Kotlin 과제나 학습용 Compose 화면에 그대로 적용할 필요는 없다.
