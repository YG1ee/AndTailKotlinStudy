# 01. Kotlin으로 앱 검색하기

[학습 목차](../CURRICULUM.md) · [실습 코드](Main.kt)

| 일차 | 실습과 확인 | 분 |
|---|---|---:|
| 1 | `main()`의 입력 5개를 손으로 풀고 실행한다. 예외에서 직접 작성할 함수 위치를 찾는다. | 60 |
| 2 | TS 객체 한 개를 Kotlin 생성자 호출로 바꾼다. 잘못된 타입을 넣었을 때 컴파일 오류와 실행 예외의 차이를 확인한다. | 60 |
| 3 | 숫자 `filter`를 두 람다 표기로 써 보고 앱 이름 검색을 구현한다. | 75 |
| 4 | 패키지명과 공백 처리를 추가하고 `google`과 빈 문자열을 실험한다. | 75 |
| 5 | 원본 검색과 `git -C ../AndTail show bc673c9`를 비교한다. 검색 조건 하나를 바꾸고 바뀔 결과만 예측한다. | 90 |

Android 도구가 이미 준비됐다면 [03의 원본 기준 빌드](../03-android/README.md#baseline)를 앞당겨도 된다. [Kotlin 기본 문법](https://kotlinlang.org/docs/basic-syntax.html) · [다음: 선택](../02-selection/README.md)

**오늘의 목표:** `searchApps`에 앱 목록과 `"  yOuT "`를 전달하면 YouTube만 남도록 만들자. [Main.kt](Main.kt)의 기본 검증 5개를 통과하고, 직접 고른 검색어 하나의 결과까지 예측해 맞히면 완료다.

## 1. 실행하고 시작점 찾기

저장소 루트에서 다음을 실행한다.

```bash
bash run.sh
```

`run.sh`는 `mise`로 Java 17과 Kotlin 2.4.21을 선택한다. `kotlinc`가 소스를 실행 가능한 JAR 파일로 컴파일하고, `java -jar`가 그 안의 `main()`을 실행한다. `main()`은 예제 앱을 만든 뒤 여러 검색어로 `searchApps()`를 호출한다.

첫 실행에서 `NotImplementedError: ... 검색을 구현해 보세요`가 보이면 실행 환경은 동작한 것이다. `TODO()`는 주석이 아니라 **실행하면 예외를 던지는 함수**다. 오늘 바꿀 곳은 `searchApps()` 안의 `TODO()` 한 곳이다.

## 2. `const`와 `let`에서 `val`과 `var`로

```js
const name = "YouTube";
let isSelected = false;
isSelected = true;
```

```kotlin
val name = "YouTube"
var isSelected = false
isSelected = true
```

`val`은 한 번 값을 정하면 다시 대입할 수 없다. `var`는 다시 대입할 수 있다. Kotlin의 `val`은 JS의 `const`처럼 객체 내부까지 얼려 주지는 않는다. 우선 `val`로 선언하고, 값 자체를 바꿀 때만 `var`를 쓰자.

타입을 생략해도 Kotlin 컴파일러는 `name`이 `String`, `isSelected`가 `Boolean`임을 추론한다. `var`라고 해서 나중에 `isSelected = "yes"`처럼 타입까지 바꿀 수는 없다.

## 3. 앱 하나를 표현하기

TypeScript에서는 이런 모양을 정의할 수 있다.

```ts
type AppInfo = { name: string; packageName: string };
const app: AppInfo = { name: "Chrome", packageName: "com.android.chrome" };
```

Kotlin에서는 이렇게 작성한다.

```kotlin
data class AppInfo(val name: String, val packageName: String)
val app = AppInfo(name = "Chrome", packageName = "com.android.chrome")
println(app.name) // Chrome
```

TS의 `type`은 실행할 때 사라진다. Kotlin의 `AppInfo`는 실제로 호출할 수 있는 생성자가 있는 클래스다. `data class`는 값 비교, 출력, 일부 값만 바꾼 복사본을 만드는 `copy()` 등을 제공한다. `name =`처럼 인자 이름을 적으면 문자열 두 개의 순서를 헷갈릴 일이 줄어든다.

`name`은 사용자가 보는 이름이고 `packageName`은 Android에서 앱을 구분하는 식별자다. 예를 들어 YouTube의 이름에는 `google`이 없지만 패키지명 `com.google.android.youtube`에는 들어 있다. 그래서 두 필드를 모두 검색해야 한다.

## 4. 함수 선언 읽기

```kotlin
fun searchApps(apps: List<AppInfo>, query: String): List<AppInfo> {
    TODO("검색을 구현해 보세요")
}
```

- `fun`은 함수 선언의 시작이다. `apps`와 `query`가 매개변수다.
- `List<AppInfo>`는 `AppInfo`를 순서대로 읽을 수 있는 목록이다. 이 타입으로는 `add`나 `remove`를 호출할 수 없다.
- 닫는 괄호 뒤의 `: List<AppInfo>`가 반환 타입이다. 이름 문자열만 뽑아 반환하면 화면에서 패키지명을 쓸 수 없게 된다.
- 이 함수처럼 본문을 `{ ... }`로 감싼 일반 함수는 결과를 `return`으로 돌려준다. 아래 람다의 마지막 식과 구분하자.

## 5. `filter`와 람다

먼저 앱 대신 숫자로 연습해 보자. 다음 코드의 결과를 실행 전에 예상해 보자.

```js
const numbers = [1, 2, 3, 4, 5];
const result = numbers.filter(number => number > 2);
```

```kotlin
val numbers = listOf(1, 2, 3, 4, 5)
val result = numbers.filter { number -> number > 2 }
```

두 결과 모두 `[3, 4, 5]`다. `filter`는 각 원소를 조건에 넣고 `true`인 원소만 원래 순서대로 새 목록에 담는다.

Kotlin에서 함수의 마지막 인자가 람다라면 괄호 밖에 쓸 수 있다. 다른 인자가 없다면 빈 괄호도 생략한다. 아래 세 줄은 같은 뜻이다.

```kotlin
numbers.filter({ number -> number > 2 })
numbers.filter { number -> number > 2 }
numbers.filter { it > 2 }
```

`it`은 인자가 하나인 람다에서 이름을 생략했을 때 붙는 이름이다. 숫자 목록에서는 숫자 하나, 앱 목록에서는 `AppInfo` 하나를 가리킨다. 처음에는 `app ->`처럼 이름을 직접 붙여도 좋다.

## 6. 직접 구현하기

| 입력 | 기대 결과 | 확인하는 동작 |
|---|---|---|
| `"  yOuT "` | YouTube | 앞뒤 공백과 대소문자 무시 |
| `"GOOGLE"` | YouTube | 패키지명에서도 검색 |
| `"android"` | Chrome, YouTube | 여러 결과의 원래 순서 유지 |
| `"   "` | Chrome, YouTube, Discord | 공백뿐이면 전체 표시 |
| `"없는 앱"` | 빈 목록 | 일치하는 앱이 없음 |

**힌트:** JS의 `str.includes("abc")`에 해당하는 Kotlin 함수는 `str.contains("abc")`다. `trim()`은 두 언어 모두 문자열 양끝의 공백을 제거한다.

수정한 뒤 `bash run.sh`를 다시 실행한다. `예상: ... / 실제: ...`가 나오면 처음 실패한 검색어부터 살펴보자. 다섯 개가 통과하면 `cases`에 직접 사례 하나를 추가한다. 예를 들어 앱 이름과 패키지명에 모두 일치하면 같은 앱이 몇 번 나와야 할까?

## 7. 구현한 뒤 원본 읽기

[AndTail 검색 코드 82–89행](https://github.com/YG1ee/AndTail/blob/f0984d33bf24859d688903975607eba030c49f51/android/src/main/java/com/tailscale/ipn/ui/view/SplitTunnelAppPickerView.kt#L82-L89)을 열자. 원본은 검색 계산을 `remember(installedApps, searchQuery)`로 감싼다. React의 `useMemo`처럼 입력이 그대로이면 이전 계산 결과를 재사용한다. 우리가 작성한 함수는 Compose 없이도 실행된다.

**복습 질문:** 검색 결과를 별도의 상태로 저장하면 설치 앱 목록이 바뀔 때 어떤 문제가 생길 수 있을까?
