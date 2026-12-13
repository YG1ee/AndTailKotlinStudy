# 12. 다음 upstream 업데이트에서도 내 변경을 지키기

[목차](../CURRICULUM.md) · [선택 심화](../13-bridge/README.md)

**목표:** 11의 변경이 포함된 빌드 후보를 식별하고, upstream 반영 전후에 같은 테스트를 실행하며, 공개 배포 없이 릴리스 노트를 쓴다.

## 무엇의 버전인가?

웹 서비스에서는 서버를 교체해도 사용자가 같은 URL에 접근한다. Android에서는 새 APK를 기존 앱 위에 설치할 수 있는지가 별도 문제다. 아래 표를 보고 변경 한 건마다 어떤 값이 바뀌는지 먼저 예측한다.

| 값 | 원본 위치 | 질문 |
|---|---|---|
| `applicationId` / `namespace` | `android/build.gradle.kts` | 설치된 앱의 ID와 코드·리소스의 이름이 왜 다른가? `db4d9e2`의 ADB 테스트 변경과 비교한다. |
| `versionCode` / `versionName` | `computeVersionCode()`, `ANDTAIL_VERSION`, `getVersionProperty` | 업데이트 순서와 사용자에게 보이는 문자열은 어떻게 다른가? |
| 엔진 의존성 | `go.mod`, `go.sum` | 포크 버전을 바꾸면 Tailscale 버전도 바뀌는가? |
| 서명 인증서 / APK SHA-256 | `make-apk.sh` | 같은 키로 서로 다른 빌드에 서명하면 어떤 값이 같고 어떤 값이 달라질까? |

`../AndTail/`에서 다음 읽기 명령으로 시작한다.

```bash
git show --stat f0984d3
git diff 65a473a^1 65a473a -- go.mod go.sum
git show --remerge-diff 65a473a
```

첫 번째는 포크의 버전 변경, 두 번째는 병합 전 포크와 병합 결과의 차이, 세 번째는 Git이 재구성한 병합과 실제 결과의 차이다. 커밋 메시지에 언급된 모든 기능이 그 커밋 안에서 구현됐다고 결론 내리지 않는다.

## 일주일간의 릴리스 연습

| 일차 | 실습과 검증 | 분 |
|---|---|---:|
| 1 | 위 세 명령과 `android/build.gradle.kts`를 읽고 “어떤 릴리스에 무엇을 반영했나”를 두 문장으로 쓴다. | 75 |
| 2 | `Makefile`의 `build-unstripped-aar`, `tailscale-debug`, `test`와 `make-apks.sh` → `make-apk.sh`를 추적한다. 입력·중간 산출물·최종 파일을 구분한다. | 90 |
| 3 | 실습 앱의 APK에 아래 검증을 수행한다. 별도 연습용 키로 서명할 경우 인증서가 바뀌는 이유를 설명한다. | 90 |
| 4 | 원본의 `.github/workflows/android.yml`, `integration-test.yml`, `smoke-test.yml`을 비교한다. 실습 저장소용 CI 초안은 테스트 실패 시 산출물이 릴리스 단계로 넘어가지 않게 설계한다. | 90 |
| 5 | 임시 브랜치나 별도 worktree에서 업데이트 후보와 11의 변경을 함께 검토한다. 동일한 회귀 표를 실행하고 채택·보류 결정을 내린다. | 120 |

### 서명 연습과 확인

먼저 실습 앱의 `./gradlew assembleDebug` 결과로 연습한다. Android SDK Build Tools 경로가 PATH에 있다고 가정한다. `APK`에는 실제 생성된 테스트 APK 경로를 지정한다.

```bash
apksigner verify --verbose --print-certs "$APK"
sha256sum "$APK"
```

다음으로 실습 앱에서 `./gradlew assembleRelease`의 서명되지 않은 APK를 찾는다. [공식 서명 절차](https://developer.android.com/build/building-cmdline#sign_cmdline)에 따라 **연습용 키**를 저장소 밖에 만들고 정렬 → 서명 → 검증 순서로 진행한다. `make-apk.sh`의 `zipalign`, `apksigner sign`, `verify`, `sha256sum` 순서와 비교한다. 체크섬은 동일 바이트인지, 서명 검증은 어느 인증서로 서명된 APK가 무결한지를 확인한다. 신뢰하는 인증서의 지문은 별도로 비교해야 한다.

### CI와 upstream

원본 `android.yml`은 Java 21 설정, 포맷 검사, Go 테스트, APK 빌드, Android 테스트와 lint를 포함한다. 이것만으로 GitHub Release 게시까지 자동이라고 볼 수 없다. 실습용 자동화는 **PR에서 테스트 → 태그에서만 별도 빌드 → 검증 성공 시 비공개 초안 생성**으로 설계한다. 테스트 단계에는 서명 키가 필요 없어야 한다. PR 실패와 잘못된 태그를 넣었을 때 게시 단계가 실행되지 않는지 표로 확인한다.

업데이트 후보가 로컬에 있으면 `git log --oneline HEAD..후보참조`와 `git diff HEAD...후보참조 -- android/ go.mod`에서 `후보참조`를 실제 ref로 바꿔 사용한다. 후보가 없으면 `65a473a`의 두 부모로 병합 검토만 재현한다. 충돌이 없어도 검색과 선택의 의미가 바뀔 수 있으므로 11의 테스트 표를 다시 쓴다.

**최종 완료 기준:** AI 없이 변경 파일을 찾고, 변경 의도와 회귀 사례를 설명하고, 직접 작성한 코드와 검증 결과를 연결한다. 릴리스 노트에는 기준 커밋, 사용자에게 달라진 점, 검증한 환경, 미검증 범위, 보류하거나 이전 소스로 돌아갈 조건을 남긴다. APK 다운그레이드와 소스 되돌리기는 별도 문제다.

[앱 버전 관리](https://developer.android.com/studio/publish/versioning) · [apksigner](https://developer.android.com/tools/apksigner) · [GitHub Actions](https://docs.github.com/en/actions)
