# AndTail 학습 로드맵 · Phase별 요약

정규 12주 + 선택 심화 1주 · 주 5일, 하루 1~2시간  
주차별 링크에서 일일 과제를 확인하고 [진도표](CURRICULUM.md#12주-진도표)에 완료한 단원을 표시한다.

## Phase 1 — Kotlin과 Android 입문

| 주차 | 교재 | 핵심 학습 내용 |
|---|---|---|
| 01 | [앱 검색](01-search/README.md) | Kotlin 기초 문법, 람다, 컬렉션 |
| 02 | [선택 상태 관리](02-selection/README.md) | 불변성, `Set`, `copy`, 동등성 |
| 03 | [Android 첫 실행](03-android/README.md) | SDK, Gradle, Manifest, Activity |

**완료 기준:** 검색 결과가 바뀌어도 선택을 유지하는 Kotlin 함수를 직접 작성하고, CLI로 실습 앱을 빌드해 기기에서 실행한다.

## Phase 2 — Compose와 애플리케이션 구조

| 주차 | 교재 | 핵심 학습 내용 |
|---|---|---|
| 04 | [Compose UI](04-compose/README.md) | Recomposition, State Hoisting, Modifier |
| 05 | [Coroutines](05-coroutines/README.md) | `suspend`, `Job`, 비동기 처리와 취소 |
| 06 | [ViewModel과 Flow](06-flow/README.md) | `StateFlow`, `PackageManager`, 생명주기 |

**완료 기준:** 실제 앱 목록을 검색·선택하는 화면을 만들고, 화면 회전과 연속 입력이 선택 상태와 저장 시점에 미치는 영향을 설명한다.

## Phase 3 — 실제 AndTail 기능 재구현

| 주차 | 교재 | 핵심 학습 내용 |
|---|---|---|
| 07 | [설정 복원 정책](07-import/README.md) | Null Safety, sealed 타입, 부분 성공 |
| 08 | [JSON과 문서 선택](08-documents/README.md) | Serialization, SAF, `ContentResolver` |
| 09 | [노드와 화면 이동](09-nodes/README.md) | Navigation Compose, 검색, 정렬, 즐겨찾기 |

**완료 기준:** 설정 복원 시 취소·실패·부분 성공을 구분하고, 노드 이름이 바뀌어도 같은 기기의 상세 정보를 표시한다.

## Phase 4 — 독립적인 포크 유지보수

| 주차 | 교재 | 핵심 학습 내용 |
|---|---|---|
| 10 | [회귀 테스트](10-regression/README.md) | JUnit, Coroutine 테스트, 버그 재현 |
| 11 | [AndTail 기능 추가](11-feature/README.md) | 원본에 ‘선택한 앱만 보기’ 구현 |
| 12 | [포크 유지보수](12-release/README.md) | 빌드, 서명, CI/CD, upstream 반영 |
| 13 · 선택 | [Android와 Go 연동](13-bridge/README.md) | `VpnService`, gomobile, AAR |

**정규 과정 완료 기준:** AI 없이 원본에서 수정할 파일을 찾아 기능을 구현하고, upstream 반영 전후에 같은 회귀 테스트로 동작을 검증한다.

**선택 심화:** 앱 선택 설정이 Android의 VPN 구성에 반영되는 경로를 그리고 Go에서 Kotlin을 호출하는 지점을 짚는다.
