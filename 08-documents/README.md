# 08. 같은 파일에 더 짧은 설정을 저장하면?

[목차](../CURRICULUM.md) · [다음](../09-nodes/README.md)

**목표:** 연습 앱의 가짜 설정을 JSON으로 내보내고 다시 읽는다. 취소·깨진 JSON·유효하지 않은 설정은 기존 선택을 바꾸지 않아야 한다. 실제 VPN 설정은 적용하지 않는다.

## 파일 선택과 데이터 검증은 다른 문제다

브라우저 파일 선택처럼 사용자가 문서를 고른다. Android의 Storage Access Framework는 보통 파일 경로 대신 `content://` URI를 돌려준다. 문서가 로컬 디스크에 있으리란 보장이 없다. `ContentResolver`로 스트림을 열고 `use` 블록에서 닫는다. URI를 받아도 실제 열기가 실패할 수 있다.

읽기 경로를 **선택 → 읽기 → 디코딩 → 정책 검사 → 반영**으로 나누자. TS의 `JSON.parse(...) as Backup`은 형식을 검증하지 않는다. Kotlin Serialization은 필수 필드와 자료형을 확인하지만 `mode`가 의미상 유효한지까지 판단하지 않는다.

실습 앱 `plugins`에 `id("org.jetbrains.kotlin.plugin.serialization") version "2.4.21"`, `dependencies`에 `implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.12.0")`을 추가한다. `@Serializable`은 `kotlinx.serialization.Serializable`이다. 07의 `exitId`와 원본의 `exitNode`는 이름이 다르므로 파일용 타입과 실습용 모델 사이의 변환을 명시한다.

```json
{"version":1,"mode":"include","packages":["demo.work","demo.unknown"],"exitNode":"demo-node"}
```

## 원본 추적

- **요청:** PickerVM `onImportRequested` → Activity `ensureSplitTunnelLaunchersBound`의 수집기 → `importListLauncher.launch` → `OpenDocument`. Activity `onCreate`에서 결과 콜백을 등록한다. Picker와 콜백이 `splitTunnelViewModel()`로 같은 상태를 사용하는지 확인한다.
- **수신:** 결과 `Uri?`가 `null`이면 Activity가 ViewModel을 호출하지 않는다. `onImportFileSelected`는 읽은 문자열을 디코딩하고 `validate()`한 뒤 앱을 반영한다. 그 뒤에 노드가 실패하면 `PartialSuccess`일 수 있다.
- **쓰기:** `onExportFileSelected`는 내장 제외 항목을 제거하고 JSON을 인코딩한 뒤 `"rwt"`로 출력 스트림을 연다. 과거 `73930d0`의 변경 전후를 비교한다.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | 파일용 데이터 클래스를 만들고 `Json.encodeToString` → `decodeFromString` 왕복을 확인한다. 문자열 순서 대신 복원된 객체를 비교한다. | 75 |
| 2 | 필드 생략, 명시적 `null`, 알 수 없는 필드, 버전 2를 넣어 디코딩과 정책 검사 중 어디서 멈추는지 기록한다. 기본 `Json`과 `ignoreUnknownKeys`를 비교한다. | 90 |
| 3 | `rememberLauncherForActivityResult`와 `CreateDocument("application/json")`로 내보내기를 붙인다. 취소, 정상 저장, 쓰기 실패를 구분한다. I/O는 메인 스레드 밖에서 수행한다. | 120 |
| 4 | `OpenDocument`로 선택하고 07의 미리보기를 표시한다. 확인 버튼 전까지 기존 상태를 유지한다. 깨진 파일과 취소를 각각 시도한다. | 120 |
| 5 | 일회용 문서의 **동일한 URI**에 긴 JSON 다음 짧은 JSON을 쓴다. 다시 읽은 UTF-8 바이트 수와 디코딩 결과를 함께 검사한다. | 90 |

**함정:** `CreateDocument`를 두 번 열어 같은 이름을 입력하면 새 이름이 붙은 별개 문서가 생길 수 있다. 한 번 받은 쓰기 가능한 URI를 같은 세션에서 재사용한다. `"rwt"`는 읽기·쓰기와 기존 내용 잘라내기를 요청하지만 제공자가 지원하지 않을 수도 있다. 실패 메시지도 검증 대상이다.

**완료 질문:** 선택기 취소, 읽기 실패, 유효하지 않은 모드, 노드만 적용 실패가 모두 같은 오류 토스트를 쓰면 어떤 정보가 사라질까?

[Serialization](https://kotlinlang.org/docs/serialization.html) · [문서 접근](https://developer.android.com/training/data-storage/shared/documents-files) · [ContentResolver](https://developer.android.com/reference/android/content/ContentResolver)
