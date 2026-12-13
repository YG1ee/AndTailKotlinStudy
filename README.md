# KotlinStudy · AndTail로 배우는 Kotlin과 Android

[Phase별 요약](PHASES.md) · [교재와 진도표](CURRICULUM.md) · [첫 실습](01-search/README.md) · [Android CLI 가이드](android-cli.md)

12주 동안 앱 검색과 선택부터 설정 복원, 회귀 테스트, 실제 포크 변경과 릴리스 검증까지 진행한다. 마지막 13주차는 Android와 Go의 호출 관계를 읽는 선택 과정이다.

## Linux / WSL2에서 시작하기

각 환경에 Git과 [mise](https://mise.jdx.dev/)를 준비한다. GitHub에서 이 저장소를 clone한 뒤 저장소 루트에서 실행한다.

```bash
mise install java@temurin-17 kotlin@2.4.21
bash run.sh
```

첫 과제의 `TODO()`는 구현 전까지 `NotImplementedError`를 발생시킨다. 첫 실습에는 Android SDK나 원본 저장소가 필요 없다.

Android 없이 실행하는 단원은 `bash run.sh 01`(검색), `bash run.sh 02`(선택), `bash run.sh 07`(복원 정책)이다. 호출할 때마다 해당 단원의 `Main.kt`만 컴파일한다. 나머지는 단원별 문서에 있는 실습 앱 또는 원본 읽기 과제를 진행한다.

## 다른 기기에서 이어가기

작업 시작 전에 `git pull --ff-only`로 최신 상태를 받고, 끝날 때는 완료한 항목과 다음 할 일을 [진도표](CURRICULUM.md)에 기록한다.

```bash
git add -- .
git diff --cached
git commit -m "학습 진도와 실습 코드 업데이트"
git push
```

공개 커밋에는 작성자 이름과 이메일도 기록된다. 각 환경에서 첫 커밋 전에 `git var GIT_AUTHOR_IDENT`로 확인한다. 개인 주소를 숨기려면 GitHub **Settings → Emails**의 `noreply` 주소를 이 저장소의 `git config --local user.email`에 설정한다.

## 로컬 전용 자료

- 저장소 루트의 `.private/me.md`는 선택적인 개인 학습 프로필이다. 튜터는 파일이 있으면 참고하고 없으면 기본 규칙으로 진행한다. `.private/`는 Git에서 제외되므로 다른 환경에서도 필요하면 별도의 비공개 경로로 전송한다.
- `../AndTail/`은 별도 Git 저장소다. 교재의 원본 링크는 아래 커밋을 기준으로 한다. 로컬 원본이 없는 환경에서만 학습 저장소 루트에서 다음 명령을 실행한다.

```bash
git clone https://github.com/YG1ee/AndTail.git ../AndTail
git -C ../AndTail switch --detach f0984d33bf24859d688903975607eba030c49f51
```

새 단원은 `02-collections/`처럼 두 자리 숫자와 하이픈으로 시작하면 Git 추적 대상이 된다. 다른 루트 폴더는 기본적으로 제외된다.
