# 11. 첫 원본 기능: 선택한 앱만 보기

[목차](../CURRICULUM.md) · [다음](../12-release/README.md)

**목표:** 체크한 앱이 긴 목록에 흩어져 있을 때 한곳에서 검토할 수 있게 한다. 보기 옵션을 켜고 끄는 동작만으로 저장된 패키지나 VPN 모드가 바뀌면 실패다.

## 먼저 사용자 동작을 정한다

실습 데이터는 `Mail/work`, `Mail/home`, `Maps/map` 세 행이며 `work`, `map`이 선택되어 있다. 이 단원의 보기 옵션은 **화면에서 체크된 행**을 기준으로 한다. Include와 Exclude의 네트워크 의미가 다르므로 ‘VPN을 사용하는 앱만’이라는 문구와 혼동하지 않는다.

| 입력 순서 | 예상 표시 | 전체 선택 수 |
|---|---|---:|
| 초기 | work, home, map | 2 |
| Mail 검색 | work, home | 2 |
| 선택한 앱만 켜기 | work | 2 |
| work 해제 | 검색 결과 없음 | 1 |
| 검색어 지우기 | map | 1 |
| 보기 옵션 끄기 | work, home, map | 1 |

표시 순서는 실습 입력 순서다. 원본의 정렬이나 변경할 수 없는 내장 항목은 그대로 존중한다. 실습 앱에서 먼저 완성하고, 원본에는 별도 브랜치에서 필요한 변경만 옮긴다.

## 원본을 읽는 순서

1. `K/MainActivity.kt`의 `composable<SplitTunnelingRoute>`에서 Picker에 전달하는 ViewModel의 소유자를 확인한다.
2. Picker의 `selectedPackageNames`, `searchQuery`, `filteredApps`와 `items`를 읽는다. 현재 `remember`가 가진 키를 적는다.
3. `isEnabled`, `builtInDisallowedPackageNames`, `isMdmManaged`를 따라가며 변경할 수 없는 행이 있는지 확인한다. 표시 필터가 권한 정책을 바꿔서는 안 된다.
4. PickerVM의 `performSelectionSwitch`가 조회하는 목록과 Picker에서 표시하는 목록을 비교한다. 모드 전환의 전체 선택 범위는 변경하지 않는다.

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | `../AndTail/`에서 `git status -sb`와 `git rev-parse --short HEAD`를 기록한다. [기준 빌드](../03-android/README.md#baseline)와 `make test` 결과를 먼저 확보한다. | 90–120 |
| 2 | 02와 10을 활용해 표의 전이를 연습 앱에서 검증한다. 동명 앱, 선택 0개, 옵션을 끈 상태를 포함한다. | 90 |
| 3 | 작업 트리가 준비되면 원본에 `study/selected-only` 브랜치를 만든다. Picker의 검색 영역에 보기 옵션을 배치하고 `android/src/main/res/values/strings.xml`에 문구를 둔다. | 120 |
| 4 | 원본의 `remember`가 어떤 변화에 반응해야 하는지 확인한다. 체크 해제, 회전, 검색 결과 없음, 목록 로딩을 각각 관찰한다. | 90 |
| 5 | 원본에서 `make test`, `make fmt-check`, `make tailscale-debug` 결과를 기준과 비교한다. `git diff --check`와 `git diff --stat`으로 무관한 변경을 찾는다. | 90–120 |

원본 지원 대상은 Android 13 이상 ARM64다. 원본과 같은 설치 ID를 가진 앱이 이미 있다면 서명 차이나 기존 데이터에 영향을 받지 않도록 별도 테스트 기기에서 검증한다. VPN·인증이 필요한 검증은 운영망과 분리된 환경에서 한다.

**힌트:** 검색어를 바꾸지 않고 체크만 해제했는데 행이 남아 있다. 목록 계산이 읽는 값과 그 계산을 다시 실행하는 조건을 나란히 적어 보자.

**제출물:** 요구사항 한 문단, 실패하던 입력 하나, 작은 diff, 통과한 테스트, 미검증 항목. 마지막으로 “옵션을 켰다가 꺼도 `App.updateUserSelectedPackages`가 호출되지 않는 이유”를 코드에서 설명한다.

[Compose 상태 저장](https://developer.android.com/develop/ui/compose/state-saving) · [문자열 리소스](https://developer.android.com/guide/topics/resources/string-resource) · [접근성](https://developer.android.com/develop/ui/compose/accessibility)
