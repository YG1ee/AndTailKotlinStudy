# React에서 AndTail로

[Phase별 요약과 완료 기준](PHASES.md)

목표: AndTail에서 변경할 화면을 찾고, 상태를 추적하고, 직접 기능을 추가한 뒤 검증한다.

## 어디서 시작할까?

1. **[첫 수업: Kotlin으로 앱 검색하기](01-search/README.md)** — JS와 Kotlin을 나란히 읽고 [Main.kt](01-search/Main.kt)의 한 함수를 완성해 보자. Android SDK나 스마트폰은 아직 필요 없다.
2. **[React에서 Compose로: UI와 CLI 개발 환경](android-cli.md)** — JSX와 Compose로 같은 앱 행을 만들어 비교한다. 화면을 확인하는 방법과 빌드 명령도 여기서 찾을 수 있다.
3. **[AndTail 원본 안내](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/README.md)** — 원본을 빌드하거나 포크에서 추가된 기능을 확인할 때 참고한다.

## 왜 앱 검색부터 시작할까?

AndTail은 Tailscale Android 클라이언트의 포크다. 앱마다 VPN을 사용할지 선택하는 기능을 **분할 터널링(Split Tunneling)**이라고 한다. AndTail은 이 화면에 앱 검색, 행 전체를 눌러 선택하기, 설정을 JSON으로 저장하고 복원하기 등을 추가했다.

React로 이 화면을 만든다고 생각해 보자. 검색창에 글자를 입력하면 표시할 앱이 바뀐다. 검색 결과에서 사라진 앱도 체크 상태는 유지해야 한다. 그렇다면 원본 목록, 검색어, 선택한 앱, 검색 결과 중 어떤 값을 따로 저장해야 할까? 이 질문이 첫 두 과제를 관통한다.

먼저 이 저장소에서 화면 없이 동작을 검증한다. 이후 `../AndTailClone/`에 화면을 만들고, 마지막에 `../AndTail/` 원본과 비교한다. 원본의 모든 의존성을 먼저 빌드할 필요 없이 매 단계에서 작동하는 결과를 볼 수 있다.

## 원본에서 길 찾기

아래 파일은 `../AndTail/android/src/main/java/com/tailscale/ipn/` 아래에 있다.

| 궁금한 점 | 먼저 읽을 파일 |
|---|---|
| 앱이 어떤 화면을 띄울까? | [MainActivity.kt](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/MainActivity.kt) |
| 검색어를 입력하면 어떤 목록이 표시될까? | [SplitTunnelAppPickerView.kt](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/ui/view/SplitTunnelAppPickerView.kt) |
| 설치된 앱과 선택한 패키지명은 어디에서 올까? | [SplitTunnelAppPickerViewModel.kt](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/ui/viewModel/SplitTunnelAppPickerViewModel.kt) |
| 내보내는 JSON은 어떤 구조일까? | [SplitTunnelExportPayload.kt](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/ui/model/SplitTunnelExportPayload.kt) |
| Android 쪽 VPN 서비스는 어디에 있을까? | [IPNService.kt](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/IPNService.kt) |

한 단원마다 **동작 예상 → 직접 구현 → 실행 → 원본과 비교 → 차이를 한 문장으로 기록** 순서로 진행하자. 막히면 작성한 코드와 실제 출력, 예상한 결과를 함께 놓고 비교해 보자.

## 12주 진도표

주 5회, 한 번에 60~120분을 잡는다. 처음 만드는 Android 환경에서 막히면 3주차를 한 주 더 써도 된다. 각 단원의 일차별 표에서 시간은 분 단위다. 첫 10분에는 **재현 순서 → 기대 → 실제**를 적고, 마지막 10분에는 바꾼 조건 하나와 관찰한 결과를 기록한다. 표의 과제는 연습용 시나리오이며 검증 전에는 원본 버그로 단정하지 않는다.

- [ ] [01 검색](01-search/README.md) — 검색 조건을 Kotlin으로 표현하고 결과를 예측한다.
- [ ] [02 선택](02-selection/README.md) — 검색으로 숨긴 행의 선택을 보존한다.
- [ ] [03 Android 첫 실행](03-android/README.md) — CLI로 별도 앱을 빌드하고 실행 경로를 설명한다.
- [ ] [04 Compose](04-compose/README.md) — 검색·체크·회전을 한 화면에서 검증한다.
- [ ] [05 Coroutine](05-coroutines/README.md) — 연속 탭과 저장 사이의 시간차를 재현한다.
- [ ] [06 ViewModel과 Flow](06-flow/README.md) — 설치 앱 조회와 화면 상태를 연결한다.
- [ ] [07 설정 복원 정책](07-import/README.md) — 누락, 실패, 부분 성공을 구분한다.
- [ ] [08 JSON과 문서 선택](08-documents/README.md) — 취소와 재저장까지 검증한다.
- [ ] [09 노드와 화면 이동](09-nodes/README.md) — 식별자로 상세 화면을 열고 뒤로 돌아온다.
- [ ] [10 회귀 테스트](10-regression/README.md) — 증상 하나를 재현 가능한 테스트로 고정한다.
- [ ] [11 AndTail 변경](11-feature/README.md) — ‘선택한 앱만 보기’를 작은 변경으로 구현한다.
- [ ] [12 포크 유지보수](12-release/README.md) — upstream 반영부터 배포 후보 검증까지 연습한다.
- [ ] [선택 13 Android ↔ Go](13-bridge/README.md) — VPN 설정이 언어 경계를 넘는 지점을 찾는다.

**이어하기 기록:** 다음 세션의 첫 동작 / 마지막으로 확인한 결과 / 아직 설명하지 못하는 한 가지. 공개 저장소에는 가상의 앱·기기 이름만 쓴다. `../AndTailClone/`은 이 Git 저장소에 포함되지 않으므로 두 기기에서 같은 Android 실습을 하려면 별도 저장소로 동기화한다.

## 원본을 읽는 기준

교재 기준은 `downstream`의 `v1.10.4` (`f0984d3`)다. 단원에서 `K/`는 `../AndTail/android/src/main/java/com/tailscale/ipn/`, `T/`는 `../AndTail/android/src/test/kotlin/com/tailscale/ipn/`을 뜻한다. 그 밖의 원본 경로는 `../AndTail/` 기준이다. `../AndTailClone/`에 새로 만들 클래스는 **실습용**이다.

| 보고 싶은 동작 | 읽는 순서와 질문 |
|---|---|
| 앱 시작과 화면 이동 | `android/src/main/AndroidManifest.xml` → `K/App.kt`의 `onCreate` → `K/MainActivity.kt`의 `setContent`, `NavHost`, `composable<SplitTunnelingRoute>`. Android가 생성하는 객체와 Compose 함수는 어떻게 다른가? |
| 선택 저장 | `K/ui/view/SplitTunnelAppPickerView.kt`의 `onToggle` → `K/ui/viewModel/SplitTunnelAppPickerViewModel.kt`의 `select`/`deselect` → `debounceSave` → `K/App.kt`의 `updateUserSelectedPackages`. 어디서 저장과 VPN 재시작이 일어나는가? |
| 복원 결과 | `MainActivity`의 `importListLauncher` → `onImportFileSelected` → `validate` → `applyImport` → `classifyExitNode` → `importResult` → 화면의 `LaunchedEffect`. 어떤 실패가 앱 목록 적용보다 늦게 일어나는가? |
| 배포 | `Makefile`, `android/build.gradle.kts`, `make-apks.sh`, `make-apk.sh`, `.github/workflows/android.yml`. 로컬 산출물 생성과 CI에서 자동으로 하는 일은 어떻게 다른가? |

이후 단원에서는 위의 긴 이름을 각각 **Picker**, **PickerVM**, **App**, **Activity**로 줄여 쓴다. 원본은 단일 Android 프로젝트이며 Kotlin `2.4.21`, AGP `9.4.1`, Gradle `9.8.2`, Compose BOM `2026.09.00`, Coroutines `1.11.0`, Serialization `1.12.0`을 기준으로 읽는다. 버전은 `android/gradle/libs.versions.toml`과 `android/gradle/wrapper/gradle-wrapper.properties`에서 확인한다.

## 수업 진행 기준

1. 도움 없이 먼저 증상과 기대 동작을 쓴다. 원본 구현을 펼치기 전에 실패할 입력 하나를 고른다.
2. 막힌 부분을 **Kotlin 표현 / Android 동작 / AndTail 고유 정책** 중 하나로 분류한다. 힌트는 하나씩 사용한다.
3. 원본과 결과가 다르면 어느 쪽이 요구사항에 맞는지 설명한다. 과거 커밋과 현재 코드가 다를 수도 있다.
4. 단원 체크는 코드를 닫고 데이터 흐름을 설명한 뒤, 조건 하나를 직접 바꾸고 검증했을 때 한다. 빌드·설치 명령은 해당 환경에서 실행하기로 결정한 뒤 사용한다.

## 01 · 앱 검색

저장소 루트에서 `bash run.sh`로 시작한다. 첫 실행은 미구현 상태를 알려 준다. `01-search/Main.kt`의 `searchApps`만 바꾸고 다시 실행한다.

React에서 `apps.filter(app => ...)`로 화면에 표시할 목록을 계산하듯, 여기서는 입력 목록과 검색어로 새 결과를 계산한다. UI나 상태 저장은 아직 필요 없다.

- `data class`는 데이터를 담는 클래스다. 생성자의 `val` 프로퍼티는 다시 대입할 수 없다.
- `fun 이름(인자: 타입): 반환타입`으로 함수를 선언한다. `List<AppInfo>`는 읽기 전용 목록이다.
- `apps.filter { app -> 조건식 }`에서 마지막 식이 `true`인 항목만 남는다. JS 화살표 함수와 달리 중괄호 안에 `return`이 필요 없다.

**과제**: 검색어 양끝 공백을 제거한다. 앱 이름 또는 패키지명에 검색어가 포함되면 대소문자 구분 없이 남긴다. 공백뿐이면 전체를 반환하고, 원래 순서를 지킨다.

**완료 조건**: 기본 검증을 모두 통과하고 직접 고른 검색어 하나의 예상 결과와 실제 결과를 비교한다.

그다음 [원본 검색 코드](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/ui/view/SplitTunnelAppPickerView.kt#L82-L89)를 읽는다. `remember`는 React의 `useMemo`와 비슷하게 계산 결과를 재사용한다. 원본에서 어디까지가 순수 Kotlin이고 어디부터가 Compose인지 짚어 보자.
