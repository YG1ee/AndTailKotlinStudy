# 10. “가끔 안 돼요”를 다시 실행할 수 있는 테스트로

[목차](../CURRICULUM.md) · [다음](../11-feature/README.md)

**목표:** 05의 빠른 연속 선택, 07의 부분 복원, 08의 덮어쓰기 중 하나를 고른다. 의도적으로 잘못된 구현에서 실패하고 정상 구현에서 통과하는 검증을 만든다.

## 검증할 위치를 먼저 정한다

| 증상 | 가장 작은 관찰 지점 | 이유 |
|---|---|---|
| 미설치 앱이 복원됨 | 로컬 JVM에서 필터의 반환값 | Android API 없이 재현할 수 있다. |
| 예약한 쓰기가 여러 번 실행됨 | 가짜 저장소의 호출 목록과 가상 시간 | 실제 500ms를 기다릴 이유가 없다. |
| 스크롤 뒤 다른 행에 체크가 보임 | Compose UI의 행 식별자와 체크 상태 | 순수 함수가 맞아도 UI 연결이 틀릴 수 있다. |
| 재저장한 문서에 잔여 바이트가 있음 | 실기기 문서 제공자에서 같은 URI 재읽기 | 메모리 스트림만으로 제공자의 동작을 증명할 수 없다. |

실습 앱의 `dependencies`에 `testImplementation("junit:junit:4.13.2")`와 `testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")`을 추가한다. `src/test/java/study/picker/`에 `*Test.kt`를 만든다. Kotlin에서는 백틱으로 문장형 함수 이름을 지을 수 있다.

```kotlin
import org.junit.Assert.assertEquals
import org.junit.Test

class LabelTest {
    @Test fun `앞뒤 공백만 제거한다`() {
        assertEquals("work mail", "  work mail ".trim())
    }
}
```

이는 JUnit 문법 예시다. 직접 작성할 테스트는 표준 라이브러리가 아니라 **내 코드의 계약**을 검증한다. `src/test`는 호스트 JVM에서, `src/androidTest`는 Android 기기에서 실행한다. 전자는 일반적으로 실제 `ContentResolver`에 접근하지 못한다.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | 증상을 “준비 → 한 동작 → 확인할 값” 세 줄로 줄인다. 정상 사례를 하나 붙여 항상 실패하는 테스트를 피한다. | 60 |
| 2 | 07의 `Main.kt`에서 모델과 함수만 실습 앱에 옮기고 `check` 두 개를 JUnit으로 바꾼다. `./gradlew testDebugUnitTest`로 확인한다. | 75 |
| 3 | 잘못된 조건 하나를 잠시 넣어 실패 메시지가 원인을 가리키는지 확인하고 복구한다. 원본 `T/SplitTunnelImportExportTest.kt`의 `validateUnknownVersion`, `exportLegacyRoundTrip`과 비교한다. | 75 |
| 4 | 05의 가짜 저장소에 외부 `CoroutineScope`를 전달한다. `runTest` 안에서 마지막 탭 후 499ms와 500ms의 기록 수를 따로 관찰한다. | 105 |
| 5 | 실기기에서 UI 또는 파일 사례를 한 번 재현한다. 자동 검증이 다룬 범위와 기기에서만 본 범위를 분리해 기록한다. | 90 |

**시간 힌트:** `advanceTimeBy(500)`은 목표 시각에 정확히 예약된 작업까지 실행했다는 의미가 아니다. `runCurrent()`로 그 시각의 작업을 실행한다. `Dispatchers.IO`에 고정된 작업에는 테스트 스케줄러가 적용되지 않는다. Jest의 fake timer처럼 보이지만 스케줄러를 공유하는 범위가 중요하다.

**보고 양식:** 가상 입력 / 시작 상태 / 재현 동작 / 기대 / 실제 / 실패한 최소 테스트 / 수정 후 관찰 / 아직 모르는 점. 기기 로그 전체 대신 필요한 이벤트 순서만 적는다.

**완료 질문:** `filterToInstalled`가 통과해도 파일 가져오기 후 아무 메시지가 안 뜬다면 다음에 어떤 이벤트를 관찰할까?

[로컬 테스트](https://developer.android.com/training/testing/local-tests) · [Coroutine 테스트](https://developer.android.com/kotlin/coroutines/test) · [Compose 테스트](https://developer.android.com/develop/ui/compose/testing)
