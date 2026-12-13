# 02. 검색어를 지웠더니 체크도 사라진다면?

[목차·경로 약어](../CURRICULUM.md) · [실습](Main.kt) · [다음](../03-android/README.md)

**목표:** 이름이 같은 Mail 두 개 중 하나만 체크한다. Maps를 검색했다가 지워도 처음 택한 Mail만 체크되어야 한다. `bash run.sh 02`로 확인한다.

## 표시와 선택은 수명이 다르다

React에서 `filteredRows`를 매번 새로 만든다고 생각하자. 그 배열에만 체크 값을 기록하면 검색으로 사라진 행의 정보를 복구하기 어렵다. 여기서는 전체 목록, 검색어, 선택한 패키지명 집합을 입력으로 둔다. 화면에 보이는 체크 행은 이 셋으로부터 계산한다. **필터는 선택을 변경할 권한이 없다.**

```kotlin
data class Shelf(val title: String, val tags: Set<String>)
val old = Shelf("책장", setOf("읽음"))
val renamed = old.copy(title = "서재")
println(old.tags == renamed.tags)
```

TS에서 `{ ...old, title: "서재" }`를 쓰던 자리다. `copy`는 얕은 복사다. `val`은 재대입만 막고 `Set`은 읽기 전용 인터페이스다. 다른 곳에서 같은 `MutableSet`을 수정하면 복사본에서도 바뀔 수 있다. `==`는 값 동등성, `===`는 같은 인스턴스인지 묻는다. JS의 객체 `===`와 달리 Kotlin `data class`는 주 생성자 프로퍼티로 값 비교를 제공한다.

| 일차 | 직접 할 일 → 확인 | 분 |
|---|---|---:|
| 1 | 두 Mail의 이름과 패키지명을 표로 쓴다. 이름이나 목록 인덱스를 키로 쓰면 실패하는 예를 만든다. | 60 |
| 2 | `toggle`을 구현한다. 취소 후 시작 상태와 `==`가 되는지 확인한다. | 75 |
| 3 | `visibleSelected`를 구현한다. 체크 순서를 뒤집어도 원래 목록 순서가 유지되어야 한다. | 75 |
| 4 | 01의 검색 결과를 이 함수의 첫 인자로 넘긴다. 검색 결과가 0개인 동안에도 선택 개수는 유지되는지 테스트 하나를 추가한다. | 90 |
| 5 | Picker의 `items`와 PickerVM의 `select`, `deselect`, `performSelectionSwitch`를 읽는다. 원본의 `List<String>`과 실습의 `Set`이 중복을 다루는 차이를 설명한다. | 75 |

**힌트:** `x in collection`은 포함 여부다. `+`와 `-`의 결과를 새 변수로 받아 보기 전후에 원본을 출력해 보자.

**완료 질문:** ‘전체 선택’이 검색 결과 전체인지 설치 앱 전체인지 어디서 결정되는가? 원본의 모드 전환과 검색 필터를 구분해 답한다.

[Collections](https://kotlinlang.org/docs/collections-overview.html) · [Data classes](https://kotlinlang.org/docs/data-classes.html)
