# 선택 13. 체크한 패키지명이 VPN 설정에 도달하기까지

[목차](../CURRICULUM.md)

**목표:** 화면에서 체크한 이름이 언제 Android `VpnService.Builder`에 전달되는지, Go에서 Kotlin을 호출하는 지점은 어디인지 소스만으로 설명한다. 연결을 만들거나 엔진을 변경할 필요가 없다.

## 한 방향으로만 읽으면 놓치는 호출

화면에서 `select`를 호출했다고 그 자리에서 Go 함수에 패키지명을 전달하는 것은 아니다. 먼저 **설정을 쓰는 쪽**을 찾는다. PickerVM의 `debounceSave` → `K/App.kt`의 `updateUserSelectedPackages` → `restartVPN()`까지 따라간다. 이후에는 **설정을 다시 읽는 쪽**에서 역으로 찾는다.

`K/IPNService.kt`는 Android의 `VpnService`를 상속하고 `libtailscale.IPNService`를 구현한다. `libtailscale/interfaces.go`의 `IPNService` 인터페이스에 `NewBuilder()`가 있고 `libtailscale/net.go`에서 `vpnService.service.NewBuilder()`를 호출한다. Kotlin 구현은 `newBuilder()`다. 언어가 다르더라도 호출자가 요구하는 계약과 그 계약을 구현하는 객체를 구분하면 된다.

| 일차 | 읽고 직접 할 일 | 분 |
|---|---|---:|
| 1 | Manifest의 서비스 선언과 Activity의 `vpnPermissionLauncher`를 읽는다. 사용자 동의와 서비스 바인딩 권한을 서로 다른 문장으로 설명한다. | 60 |
| 2 | `IPNService.onStartCommand`, `showForegroundNotification`, `onRevoke`, `onDestroy`를 찾는다. 화면을 닫는 것과 VPN 권한이 철회되는 것의 차이를 그린다. | 90 |
| 3 | `newBuilder`에서 관리 정책과 사용자 설정 중 어느 쪽을 읽는지 분기표를 만든다. `packagesForVpnBuilder`의 입력과 출력을 손으로 계산한다. | 75 |
| 4 | `T/IPNServiceTest.kt`와 대조한다. `Makefile`의 `gomobile bind`가 생성하는 AAR과 `interfaces.go` → `net.go` → Kotlin 구현의 연결을 설명한다. | 90 |
| 5 | 설정 저장 경로와 서비스 쪽 읽기 경로를 한 장으로 합친다. 실제로 확인한 호출은 실선, 비동기 연결을 아직 확인하지 못한 부분은 점선으로 표시한다. | 75 |

**독해 문제:** 가상의 앱 `a`, `b`, 자기 앱 `self`, 내장 제외 `b`를 둔다. `allowPackages=true`에서 입력이 빈 경우와 `[a, self]`인 경우, `false`에서 `[a, b]`인 경우를 비교한다. 함수가 반환한 빈 목록만으로 실제 네트워크 동작을 단정하지 말고 호출부에서 어떤 Builder 메서드가 실행되는지 확인한다.

**후속 과제:** Android 알림 상태, 사용자 지정 Control Server UX, Exit Node 상태 표시 중 한 가지를 고른다. 먼저 원본의 현재 동작을 확인하고 10의 재현 양식과 11의 완료 기준을 재사용한다. 실제 VPN·로그인 실험은 별도 테스트 환경에서 진행한다.

[Android VPN 가이드](https://developer.android.com/develop/connectivity/vpn) · [VpnService](https://developer.android.com/reference/android/net/VpnService) · [gomobile](https://pkg.go.dev/golang.org/x/mobile/cmd/gomobile)
