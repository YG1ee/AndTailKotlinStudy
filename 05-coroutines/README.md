# 05. 마지막으로 체크한 값은 언제 저장될까?

[목차](../CURRICULUM.md) · [다음](../06-flow/README.md)

**목표:** 0ms, 150ms, 300ms에 연속으로 선택을 바꾸면 화면은 세 번 반응하지만 가짜 저장소에는 마지막 상태만 한 번 기록되게 한다. 실제 VPN은 사용하지 않는다.

## 두 개의 시계

PickerVM의 `select`와 `deselect`는 선택 목록을 먼저 바꾸고 `debounceSave()`를 부른다. 이 함수는 이전 `Job`을 취소한 뒤 `viewModelScope.launch`에서 `delay(500)` 후 `App.updateUserSelectedPackages`를 호출한다. App은 `SharedPreferences`를 갱신하고 `restartVPN()`을 부른다. 따라서 저장 빈도를 줄이는 것은 디스크 쓰기 이상의 의미가 있다.

JS `async` 호출은 Promise를 반환한다. `suspend fun read(): String`의 호출 결과는 `String`이며 코루틴 안에서 기다릴 수 있다는 뜻이다. **`suspend`만으로 다른 스레드로 옮겨지지는 않는다.** `launch`는 완료·취소를 추적하는 `Job`을 반환한다. `delay`는 실행 스레드를 막지 않고 취소에 협조하지만 임의의 블로킹 함수가 자동으로 멈추지는 않는다.

```kotlin
// 실습용: 화면에서 얻은 CoroutineScope 안의 이벤트 처리 예
val task = scope.launch {
    delay(200)
    println("기다림 끝")
}
```

실습 앱 `dependencies`에 `implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.11.0")`을 추가한다. `rememberCoroutineScope()`는 Composable에서 얻고, 버튼 콜백 안에서 `launch`한다. `Job`은 일반 지역 변수로 두면 재구성 시 잃는다. 작은 실습용 `FakeWriter` 객체를 `remember`하고 기록 목록과 대기 작업을 보관해 보자.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | `delay(200)` 앞뒤와 버튼 콜백 마지막에 서로 다른 로그를 찍어 순서를 예측한다. | 60 |
| 2 | 지연 없이 매번 저장하는 가짜 저장소를 만든다. 세 번 탭해 세 기록이 남는 기준 동작을 확보한다. | 75 |
| 3 | 이전 예약을 취소하도록 변경한다. 300ms의 마지막 탭 이후 약 500ms가 지나야 기록 하나가 남는지 본다. | 90 |
| 4 | 저장 전에 화면을 제거한다. 화면 수명에 묶인 작업의 취소와 06에서 사용할 ViewModel 수명의 차이를 적는다. | 75 |
| 5 | PickerVM `performSelectionSwitch`, `onImportFileSelected`, `onExportFileSelected`를 비교한다. 각 경로의 `saveJob` 취소 여부와 읽는 값의 출처를 표로 쓴다. | 90 |

**실험:** 선택 직후 가짜 저장소를 읽은 값과 화면 값을 비교한다. 원본은 내보내기 버튼을 누른 시점과 문서 URI가 돌아온 시점이 다르다. 실제로 오래된 값이 내보내진다고 결론 내리려면 어느 시각을 측정해야 할까?

**완료 기준:** 연속 입력과 입력 간격이 충분한 경우의 저장 횟수를 구별하고, 취소된 작업에서 저장 성공 메시지를 남기면 안 되는 이유를 설명한다.

[Coroutine 기본](https://kotlinlang.org/docs/coroutines-basics.html) · [취소](https://kotlinlang.org/docs/cancellation-and-timeouts.html) · [Compose Effect](https://developer.android.com/develop/ui/compose/side-effects)
