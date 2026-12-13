# 09. 목록을 연 뒤 기기 이름이 바뀌었다

[목차](../CURRICULUM.md) · [다음](../10-regression/README.md)

**목표:** 가짜 노드 3개를 검색하고 즐겨찾기에 올린다. 상세 화면이 열린 상태에서 노드가 바뀌거나 사라져도 다른 기기의 정보를 표시하지 않는다.

## 보여 주는 이름과 주소의 역할

Next.js에서 `/devices/[id]`로 이동한 뒤 최신 데이터를 조회하듯, 원본 Activity는 `PeerDetailsRoute(it.StableID)`로 이동한다. 대상은 `entry.toRoute<PeerDetailsRoute>()`에서 ID를 읽고 `PeerDetailsView`에 `nodeId`를 전달한다. Navigation Compose는 앱 안의 back stack을 관리한다. 경로를 선언했다고 서버에서 데이터가 로드되거나 웹 URL이 자동 생성되지는 않는다.

08의 Serialization 플러그인을 유지하고 `implementation("androidx.navigation:navigation-compose:2.10.2")`를 추가한다. 실습용 경로 선언은 `@Serializable data object ListRoute`와 `@Serializable data class DetailRoute(val id: String)`로 시작한다. `rememberNavController`, `NavHost`, `composable<…>`을 Activity에서 찾아 호출 관계부터 적어 보자.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | 이름이 같은 두 노드와 주소 목록이 빈 노드 하나를 만든다. `id`, `name`, `addresses`, `online: Boolean?`을 갖는 실습용 타입을 선언한다. 상태 미상을 오프라인과 구별한다. | 60 |
| 2 | 이름·주소 검색과 정렬을 만든다. `K/ui/util/PeerHelper.kt`의 `PeerCategorizer.groupedAndFilteredPeers`에서 그룹 제목이 맞을 때와 노드 하나만 맞을 때를 비교한다. | 90 |
| 3 | 즐겨찾기 ID 입력을 `b, b, gone, a`로 둔다. `withPinnedSection`의 `distinct`, `mapNotNull`, `filterNot`을 읽고 예상 섹션과 중복 여부를 확인한다. | 75 |
| 4 | 목록 → 상세 → 뒤로 이동을 구현한다. 상세에서 이름을 바꾸고 목록에도 반영되는지 확인한다. 두 화면이 다른 ViewModel을 생성하지 않았는지 점검한다. | 120 |
| 5 | 상세 화면에서 노드 제거를 시뮬레이션한다. “찾을 수 없음”에서 뒤로 갈 수 있어야 한다. 검색어를 늘렸다 줄이고 전체 목록을 처음부터 검색한 결과와 비교한다. | 90 |

**힌트:** `mapNotNull`은 변환 결과가 `null`인 항목을 제거한다. `PeerHelper.kt`의 `nodeSort`는 단순 문자열 정렬보다 먼저 검사하는 조건이 있다. 이를 전부 연습 앱에 옮기기 전에 요구사항 차이를 적는다.

**확장:** 앱을 완전히 종료한 뒤에도 즐겨찾기를 보존하려면 실습에서만 DataStore를 검토한다. `localStorage`와 달리 데이터 읽기와 갱신이 비동기이며, 즐겨찾기는 표시 이름보다 안정적인 ID로 저장한다. 원본이 DataStore를 쓴다는 의미는 아니다.

**완료 질문:** 상세 경로에 노드 객체의 JSON 전체를 넣었을 때와 ID만 넣었을 때, 이름이 바뀌면 어떤 차이가 생기는가?

[Navigation Compose](https://developer.android.com/develop/ui/compose/navigation) · [DataStore](https://developer.android.com/topic/libraries/architecture/datastore) · [Collection 변환](https://kotlinlang.org/docs/collection-transformations.html)
