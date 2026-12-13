# 06. 앱이 없을까, 아직 읽지 못했을까?

[목차](../CURRICULUM.md) · [다음](../07-import/README.md)

**목표:** 조회 중·정상 목록·빈 결과·오류를 구별하고, 회전 뒤에도 선택을 유지한다. 가짜 데이터로 네 상태를 검증한 다음 실제 `PackageManager`로 바꾼다.

## 관찰과 조회를 분리하기

`StateFlow.value`는 지금 값 한 번을 읽는다. Compose의 `collectAsState()`는 Flow를 수집해 UI가 관찰할 수 있는 `State`로 바꾼다. Redux의 `getState()`와 구독의 차이를 떠올려 보자. 단, ViewModel은 전역 저장소가 아니다. 같은 클래스여도 Activity와 Navigation 엔트리 등 소유자가 다르면 인스턴스가 다를 수 있다.

일반 `flow {}`는 수집할 때 생산 코드가 실행되는 cold flow다. PickerVM은 `installedApps`를 `flowOn(Dispatchers.IO)`와 `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), …)`으로 공유한다. 5000은 **마지막 구독자가 없어지고 생산을 중단하기까지의 유예 시간**이다. 주기적인 앱 새로고침이나 캐시 만료 시간이 아니다.

실습 앱에는 `androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0`과 `androidx.lifecycle:lifecycle-runtime-compose:2.11.0`을 추가한다. 노출할 상태와 변경 권한을 나누는 문법부터 익힌다.

```kotlin
private val _count = MutableStateFlow(0)
val count: StateFlow<Int> = _count.asStateFlow()
```

`StateFlow`는 같은 값의 연속 변경을 다시 알리지 않는다. 같은 `MutableList`를 내부에서 바꾸고 그대로 대입하면 구독자가 변경을 알아채기 어렵다. 02의 새 상태 반환이 여기서 유용하다.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | 실습용 `PickerState`를 `Loading`, `Ready(apps)`, `Failed(message)`로 나눈다. `sealed interface`는 가능한 상태를 제한한다. `when`이 한 분기를 빠뜨리면 어떻게 되는지 본다. | 75 |
| 2 | `viewModel()`로 화면의 ViewModel을 얻고 `collectAsStateWithLifecycle()`로 표시한다. 가짜 조회가 빈 목록을 반환해도 스피너가 멈춰야 한다. | 90 |
| 3 | 선택 집합을 ViewModel로 옮긴다. 회전 전후 선택과 생성 횟수를 확인한다. 앱 프로세스를 새로 시작해도 보존되는지 별도로 기록한다. | 90 |
| 4 | `K/ui/util/InstalledAppsManager.kt`의 `fetchInstalledApps`와 `appIsIncluded`를 읽는다. 실습에서는 `PackageManager`를 받는 조회 함수를 만들고 `withContext(Dispatchers.IO)`에서 실행한다. | 120 |
| 5 | 실제 조회와 예외를 내는 가짜 조회를 교체한다. 재시도 후 성공, 검색 결과만 0개, 설치 목록 자체가 0개인 화면을 비교한다. | 90 |

원본은 자기 앱을 제외하고 `INTERNET` 권한을 확인한 뒤 표시 이름으로 정렬한다. Manifest의 `QUERY_ALL_PACKAGES`도 확인하자. 실습에서는 먼저 **현재 앱에 보이는 범위**만 사용한다. `adb shell pm list packages`의 결과와 다르다고 해서 필터가 틀린 것은 아니다.

**심화:** `git -C ../AndTail show fccf85e`에서 프리셋 UI가 값을 읽던 방식을 비교한다. 이후 `ce1bfb2`로 되돌린 과거 기능이다. 현재 앱에서 프리셋 메뉴를 찾을 필요는 없다.

**완료 질문:** 원본 Picker의 `installedApps.isEmpty()` 조건이 구분하지 못하는 두 상태는 무엇인가? 실습 화면의 어느 타입이 이를 해결했는가?

[StateFlow와 SharedFlow](https://developer.android.com/kotlin/flow/stateflow-and-sharedflow) · [ViewModel](https://developer.android.com/topic/libraries/architecture/viewmodel) · [패키지 가시성](https://developer.android.com/training/package-visibility)
