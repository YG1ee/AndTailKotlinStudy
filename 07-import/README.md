# 07. 앱 두 개를 복원했는데 Exit Node가 없다면?

[목차](../CURRICULUM.md) · [실습](Main.kt) · [다음](../08-documents/README.md)

**목표:** “가져오기 실패” 한 문장으로는 사용자가 무엇을 다시 해야 할지 알 수 없다. 파일 자체가 잘못된 경우, 일부 앱이 없는 경우, 앱은 반영할 수 있지만 노드를 적용할 수 없는 경우를 모델링한다. `bash run.sh 07`로 검증한다.

## TS의 union에서 Kotlin의 sealed 타입으로

```ts
type Lookup = { kind: "found"; title: string } | { kind: "missing" };
```

```kotlin
sealed interface Lookup {
    data class Found(val title: String) : Lookup
    data object Missing : Lookup
}
fun describe(value: Lookup): String = when (value) {
    is Lookup.Found -> value.title
    Lookup.Missing -> "찾지 못함"
}
```

TS는 객체의 모양과 판별 필드를 본다. Kotlin에서는 해당 타입을 구현해야 한다. `is` 검사 후에는 컴파일러가 안전한 범위에서 타입을 좁힌다. `when`을 식으로 쓰고 `else`를 생략하면 새로운 경우가 생겼을 때 빠진 처리를 발견할 수 있다.

`String?`은 `null`을 허용하지만 공백까지 구분하지 않는다. `?.`는 값이 있을 때만 다음 연산을 수행한다. `?:`는 왼쪽이 `null`일 때만 오른쪽을 평가하므로 JS의 `??`와 가깝다. `""`도 `false`도 자동으로 대체되지 않는다.

## 실습 계약

실습의 `Preview`는 **저장 전 예측**이다. 원본 `ImportResult`는 이미 실행한 작업의 결과다. 같은 클래스로 착각하지 말자.

1. 버전 1, 모드 `include` 또는 `exclude`, 공백뿐인 패키지 항목 없음. 하나라도 어기면 `Invalid`다. 빈 목록은 유효하다.
2. 설치된 항목만 원본 순서와 중복을 보존해 남긴다. 누락 항목 수를 기록한다. 미설치 앱만으로 `Partial`이 되지는 않는다.
3. 노드 ID가 없거나 공백이면 노드 변경을 요청하지 않은 것이다. ID가 있지만 일치하는 peer가 없으면 `NOT_FOUND`, 존재하지만 Exit Node를 제공하지 않으면 `UNAVAILABLE`이다. 이 두 경우에도 앱 결과는 유지한다.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | `Backup`과 `Preview`를 읽고 각 테스트의 예상 분기를 가린 채 직접 적는다. TS union으로도 표현한다. | 60 |
| 2 | 잘못된 입력 판정을 별도 함수로 만든다. `K/ui/model/SplitTunnelExportPayload.kt`의 `validate()`는 왜 타입이 맞는 데이터를 다시 검사할까? | 75 |
| 3 | `Ready`를 작성한다. `K/ui/util/SplitTunnelImportFilter.kt`의 `filterToInstalled`와 `App.applyImportedPackages`의 `toSet()`을 비교해 중복이 사라지는 단계를 찾는다. | 75 |
| 4 | `Partial` 처리를 추가한다. `K/ui/util/ExitNodeClassifier.kt`의 `classifyExitNode`와 비교하고 `when`으로 결과별 문구를 작성한다. | 90 |
| 5 | `T/SplitTunnelImportExportTest.kt`에서 `classifyExitNodeUnavailable`과 `filterToInstalledAllMissing`을 찾는다. 테스트에 없는 입력 하나를 추가하고 조건을 일부러 깨 실패를 확인한다. | 90 |

**힌트:** `firstOrNull`로 찾은 결과가 없다는 것과 찾은 객체의 Boolean이 `false`라는 사실은 다르다.

**심화:** 현재 `classifyExitNode`는 peer를 찾은 뒤 `isExitNode`를 검사한다. 과거 패치 `32e0890`은 `Online == true`도 요구했다. 현재 브랜치 밖의 패치라 clone 환경에 없을 수 있다. `true / false / null`에서 정책 차이를 표로 비교한다.

**완료 질문:** 앱 설정은 정상 반영됐지만 `Client.editPrefs`가 실패했다. 사용자가 다시 적용해야 하는 부분은 무엇일까? PickerVM의 `applyImport` 호출 순서로 설명한다.

[Null safety](https://kotlinlang.org/docs/null-safety.html) · [Sealed 타입](https://kotlinlang.org/docs/sealed-classes.html) · [확장 함수](https://kotlinlang.org/docs/extensions.html)
