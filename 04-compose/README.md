# 04. 행은 사라져도 선택은 남도록

[목차](../CURRICULUM.md) · [JSX와 Compose 비교](../android-cli.md) · [다음](../05-coroutines/README.md)

**목표:** 03의 앱에 01의 검색과 02의 선택을 연결한다. 이름이 같은 두 행을 구분하고, 한 번 누르면 한 번만 토글되며, 회전해도 검색어를 복원한다.

## 그리는 코드와 상태를 바꾸는 코드

`@Composable` 함수는 호출될 때마다 새 View 객체를 반환하는 함수가 아니다. Compose는 관찰한 상태가 달라지면 영향을 받는 부분을 다시 실행할 수 있다. 그러므로 함수 본문에서 바로 파일을 쓰거나 선택을 바꾸면 화면을 다시 그리는 일이 또 다른 변경을 일으킨다. 입력은 값으로 받고 변경은 이벤트 콜백으로 위에 전달한다.

```kotlin
var label by rememberSaveable { mutableStateOf("") }
```

`mutableStateOf`는 관찰 가능한 값을 만들고 `by`는 `getValue`·`setValue`에 접근을 위임한다. `androidx.compose.runtime.getValue`, `setValue`, `androidx.compose.runtime.saveable.rememberSaveable`을 확인한다. `remember`는 해당 Composition에서 값을 유지하고, `rememberSaveable`은 저장 가능한 값의 복원까지 지원한다. 둘 다 장기 설정 저장소는 아니다.

React의 `useMemo`처럼 계산을 줄이려면 먼저 계산이 어떤 값에 의존하는지 알아야 한다. 처음에는 매번 필터를 계산해도 좋다. 이후 `remember`로 감싸고 키 하나를 일부러 빼서 어떤 입력에서 결과가 오래 남는지 관찰한다.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | 실습 앱에 `AppInfo`를 하나만 정의하고 01·02의 함수를 옮긴다. `Scaffold`의 `innerPadding`을 콘텐츠에 적용하고 `LazyColumn`에 가짜 앱 3개를 표시한다. | 90 |
| 2 | `items`의 `key`를 패키지명으로 정한다. `AppRow(app, checked, onToggle)`를 만들고 행과 체크박스 영역을 각각 눌러 횟수를 센다. | 90 |
| 3 | `TextField`로 검색한다. 전체 선택 수와 지금 보이는 선택 수가 다른 예를 만든다. 검색어를 지워도 동명 앱 중 하나만 체크되어야 한다. | 90 |
| 4 | 일반 지역 변수, `remember`, `rememberSaveable` 순으로 검색어를 보관한다. 입력·회전·화면 재진입 결과를 구분한다. 선택 집합은 아직 별도 복원 정책이 없음을 기록한다. | 75 |
| 5 | Picker의 `filteredApps`, `items`, `Modifier.toggleable`과 비교한다. `git -C ../AndTail show a314bd5`에서 클릭을 누가 처리하는지 찾는다. | 75 |

**힌트:** 행 전체가 체크 동작을 담당한다면 안쪽 체크박스가 동일 이벤트를 별도로 처리할 필요가 있을까? 키는 행을 식별하지만 화면 밖으로 나간 행의 임의 상태를 영구 보존해 주지는 않는다.

**완료 질문:** 검색 결과 0개와 앱 조회 중을 같은 `emptyList()` 하나로 표현하면 어떤 문구를 보여 줘야 할지 어떻게 알 수 있을까?

[상태와 State Hoisting](https://developer.android.com/develop/ui/compose/state) · [목록과 키](https://developer.android.com/develop/ui/compose/lists) · [Modifier 순서](https://developer.android.com/develop/ui/compose/modifiers)
