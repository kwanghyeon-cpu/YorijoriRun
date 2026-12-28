# 요리조리 런

이름은 2026-11-20에 **요리조리 런**(코드 `YorijoriRun`, 패키지 `com.khcompany.yorijorirun`)으로 정했다. 임시 이름은 Path Dash였다. 프로젝트 폴더는 `C:\Users\innocean\AndroidStudioProjects\YorijoriRun`(2026-11-20에 `D:\Dev\PathDash`에서 옮김).

Lane Dash 3.0.5(`C:\Users\innocean\AndroidStudioProjects\LaneDash`, 별도로 운영 중인 앱)를 복제해 만든 **새 게임**. 게임 방식은 그대로 두고, 조종 대상을 자동차에서 조깅·자전거·인라인·킥보드 4종(앱 id `jogging`/`bicycle`/`inline`/`kickboard`)으로, 무대를 도로에서 산책로·자전거길 느낌의 "길"로 바꾸는 것이 목표다.

## 핵심 구조 (Lane Dash에서 그대로 가져옴)

- 세로 화면, 차 뒤에서 바라보는 의사 3D 5차선 길. 좌우 버튼으로 한 번에 한 차선씩 이동.
- 엔진은 순수 로직이고 앱과 웹이 같은 값을 쓴다: `app/.../game/highway/HighwayEngine.kt`·`HighwayRoad.kt` ↔ `web/js/highway-engine.js`. **숫자를 바꾸면 양쪽을 같이 바꾼다.**
- 렌더링: `ui/screens/HighwayScreen.kt`·`HighwayFx.kt` ↔ `web/js/highway-render.js`.
- 체력·생수병·방어막·자석(코드에서는 Lane Dash 이름 그대로 `fuel`/`FUEL`. 화면 문구와 그림만 체력·생수로 바꿨다), 근접 회피 보너스, 후반 난이도 상승(`late`), 게이트(한 차선만 비운 장애물 줄).
- 광고: 게임오버 전면광고(10판마다) + 보상형 이어하기 + 유럽·영국·스위스용 동의 화면(UMP, 일시정지 화면의 "광고 개인정보 설정"). 모두 Lane Dash와 같다. 순위표: Firestore `scores_yorijorirun`(전체), `weekly_yorijorirun/{월요일}/scores`(이번 주), `daily_yorijorirun/{날짜}/scores`(오늘의 도전). 1.1.2부터 판을 시작할 때 `runs_yorijorirun`에 판 시작 기록을 남기고, 점수 문서 id가 그 판의 id다. `firestore.rules`가 서버 시각으로 "플레이한 시간에 비해 점수가 너무 빠른지"(초당 250점+1000)를 본다. 날짜·주는 UTC 기준(한국 오전 9시에 바뀜).
- 오늘의 도전(1.1.2): 날짜(UTC)로 도시·캐릭터·장애물 주사위 씨앗을 정한다(앱 `game/DailyChallenge.kt` ↔ 웹 `web/js/daily.js`, FNV-1a + Mulberry32, 양쪽 테스트가 같은 값을 확인). 엔진은 `start(ride, seed)`로 씨앗을 받는다. 같은 플랫폼 안에서 같은 조작이면 같은 길이 나온다(앱 Float와 웹 double 차이로 두 플랫폼의 길이 똑같지는 않다).
- 오늘의 목표·연속 출석(2026-12, Lane Dash에서 가져옴): 앱 `game/DailyGoals.kt`(저장 `DailyPrefs`, 키 `goal_*`·`streak*`) ↔ 웹 `web/js/goals.js`(localStorage `yorijori_run_goals`). 기기 현지 날짜마다 목표 5가지(2000점·45초·아슬아슬 5번·생수 3개·3판) 중 하나, 같은 날 앱·웹 같은 목표. 홈과 게임오버에 표시. 목표 수치를 바꾸면 양쪽 테스트를 같이 맞춘다.
- 캐릭터별 최고 기록(2026-12): 일반 판만, 기기에 저장(앱 prefs `best_ride_<id>` ↔ 웹 `yorijori_run_ride_bests`). 캐릭터 카드·홈(저장된 캐릭터)·게임오버("조깅 신기록!")에 표시. 전체 BEST와 순위표는 그대로.
- 웹 `?daily=1`은 오늘의 도전으로 바로 들어간다(소리 때문에 튜토리얼 카드나 일시정지 카드에서 한 번 눌러 시작). 오늘의 도전 공유 글의 웹 링크가 이 주소다(앱 `DAILY_PLAY_URL` ↔ 웹 `DAILY_PLAY_URL`).
- 앱 전용: 오늘의 도전 알림(`reminder/DailyReminder.kt`, 홈 설정에서 켜야 동작, 기본 꺼짐, 켤 때 알림 권한 요청, 오후 7시쯤 부정확 알람, 오늘 도전을 했으면 안 울림, 앱을 켤 때마다 다시 예약)과 홈 화면 위젯 "오늘의 목표 · n일 연속"(`widget/DailyGoalWidget.kt`, RemoteViews, 판이 끝날 때와 자정 직후 갱신).
- 공유는 점수 카드 이미지(앱 `ShareCard.kt` ↔ 웹 `share-card.js`, 1080×1350) + 웹·Play 링크 글. 첫 판 전에는 한 번만 튜토리얼 카드가 나온다.

## 이 프로젝트에서 지켜야 할 것

- **Lane Dash의 계정 ID를 절대 다시 쓰지 않는다.** AdMob은 이 게임 전용 앱(`ca-app-pub-4172722948933624~3343896247`)의 ID를 쓴다(같은 AdMob 계정이라 게시자 번호만 Lane Dash와 같다). 디버그 빌드는 `AdManager`가 자동으로 Google 샘플 광고를 쓴다.
- `app/google-services.json`은 yorijori-run 프로젝트의 진짜 파일이지만 로컬 전용이다(gitignore, 저장소에 올리지 않음).
- 스토어에 올리기 전에 이름을 다시 바꿀 일이 생기면 `node tools/rename-project.cjs YorijoriRun <New> "요리조리 런" "<New Name>"` 한 번으로 패키지·클래스·표시 이름·저장 키·순위표 컬렉션을 바꾼다. 패키지명은 스토어에 올린 뒤에는 못 바꾼다.
- 사람·아기가 다치는 표현은 피한다(사람 장애물은 "피하는" 표현, 부딪히면 "부딪혔어요" 정도로).
- 아이콘은 Iconify에서 가져오고 세트별 라이선스를 확인한다(전역 지침).

## 검증

- 앱 테스트: `JAVA_HOME="C:\Program Files\Android\Android Studio\jbr" ./gradlew.bat :app:testDebugUnitTest`
- 웹 테스트: `node --test web/test/highway.test.mjs`
- 순위표 규칙 테스트(로컬 에뮬레이터, 배포 아님): `firebase emulators:exec --only firestore --project demo-yorijori "node tools/rules-test/test.mjs"` (JAVA_HOME은 Android Studio jbr, `firebase.json`은 에뮬레이터·규칙 경로용). 순위표 화면의 "내 순위"(TOP 10 밖일 때 기기의 내 최고 점수로 "전체 n위 · 상위 x%")는 count 집계를 쓰고, 규칙은 count를 목록처럼 보므로 `limit`이 정확히 1,000(`rankCap()`)일 때만 허락한다(넘으면 "1,000위 밖"). 웹은 compat SDK에 count가 없어 REST `:runAggregationQuery`를 쓴다.
- 난이도 측정: `node tools/difficulty-planner.mjs` (앞을 내다보는 봇으로 생존 시간 측정)
- 스토어 스크린샷 생성: `node tools/store-screenshots/serve.mjs` 후 `http://127.0.0.1:8145/shots.html?save=1` → `store-assets/screenshots-1.0/`(커밋 안 함). 스토어 문구 초안은 `store-listing.md`. 영어 스크린샷은 `shots.html?save=1&lang=en`(`en_` 붙여 저장). 피처 그래픽(1024×500)은 `node design/title-icon/make-feature-graphic.cjs` → `design/icon/feature_graphic.png`·영어 `feature_graphic_en.png`(타이틀 그림·탈것 그림·로고로 조합, 셋 중 하나가 바뀌면 다시 만든다). 기능을 바꾸면 문구와 `privacy-policy.md`도 맞춘다.
- 출시 자료: `:app:bundleRelease`와 스크린샷 뒤 `node tools/make-release-assets.cjs` → `store-assets/release-<버전>/`(커밋 안 함, 스크린샷은 Play 규격대로 투명 채널 없는 24비트 PNG로 바꿈). Play Console 올리는 순서는 `RELEASE.md`.
- 배경 가공: `design/city-backdrops/make-backdrops.cjs`, 제미나이 프롬프트 예시 `design/city-backdrops/gemini-prompts.md`
- **그림은 애니메이션 영화풍 3D다(2026-12-02, 그 전은 레트로 픽셀아트).** 캐릭터·장애물·캐릭터 앞모습·도시 배경·타이틀·앱 아이콘 모두 `node design/art-3d/make-art-3d.cjs`(`--dry` 가능) 하나로 가공한다. 프롬프트 `design/art-3d/gemini-prompts.md`(시범판 기록 `pilot-prompts.md`, 비교 그림 `compare/`), 원본 `design/art-3d/originals/`(커밋 안 함). 크림색 테두리 없이 가장자리의 분홍 기운만 걷어 내고, 도시 배경과 앞모습은 WebP다. 장애물 그림 크기(`drawHalfWidth`·`heightFactor`)는 새 그림 비율에 맞춰 사람 키가 예전과 같게 했다(충돌 폭은 그대로). 캐릭터 선택 카드는 앞모습(`car_front_N`, 앱 `CarOption.frontSpriteName` ↔ 웹 `frontSprite`)을 보여 준다. **이름으로 불러오는 그림은 `res/raw/keep.xml`에 넣어야 한다.** 빠뜨리면 출시 빌드의 리소스 줄이기가 지워서 카드에 색 상자만 나온다(1.1.0에서 앞모습이 이렇게 빠졌다).
- 픽셀아트 시절 가공 스크립트와 프롬프트(`design/sprites/`, `design/city-backdrops/`, `design/title-icon/`의 `gemini-prompts.md`, `make-sprites.cjs`)는 기록으로 남겨 둔다. `make-title-icon.cjs`는 3D 타이틀 가공에도 쓴다(`make-art-3d.cjs`가 부름).
- 타이틀·앱 아이콘 가공: `node design/title-icon/make-title-icon.cjs` (`--dry` 가능), 프롬프트 `design/title-icon/gemini-prompts.md`. 원본 `home_portrait.*`·`app_icon.*`은 `design/title-icon/gemini-originals/`(커밋 안 함). 스토어 아이콘은 `design/icon/store_icon_512.png`. `design/icon/make_icon.mjs`와 svg들은 Lane Dash 시절 자동차 아이콘용이라 쓰지 않는다.
- 소리 기본 음량은 배경음악·효과음 모두 50%다. 앱은 1.1.2부터 홈 화면 톱니바퀴와 일시정지 화면의 "사운드 설정"에서 바꾸고 `SoundSettings`에 저장한다. 웹은 설정 슬라이더의 처음 값이 50%이고 사용자가 바꾼 값은 저장된다.
- 효과음 합성: `node design/sounds/synth-sounds.cjs` (`--dry` 가능). 지금 소리 7개는 이 스크립트가 만든 칩튠이다(외부 음원 없음). 소리를 바꾸면 웹 `audio.js`의 `SOUND_VERSION`을 올린다. 최대 음량은 자리별 Lane Dash 소리에 맞췄다.
- 효과음 가공(무료 사이트 소리로 바꿀 때): `node design/sounds/make-sounds.cjs` (`--dry` 가능). 원본은 `design/sounds/originals/<파일 이름>.wav`(커밋 안 함), 출처·라이선스는 `design/sounds/SOURCES.md`, CC BY는 `NOTICE.md`에도 적는다. WAV는 바로 읽고 MP3·OGG는 ffmpeg가 필요한데 이 PC에는 없다. 음량은 자리별 Lane Dash 소리의 최대 음량(peak)에 맞춘다.

## 진행 상황

- 남은 계정 작업과 교체할 그림 목록은 `NEW_GAME_SETUP.md`.
- 그림(탈것 4종, 장애물, 타이틀 화면, 앱 아이콘)과 소리 7개는 모두 새것으로 교체함. Lane Dash에서 온 것은 도시 배경 그림뿐이다.
- 홈 화면은 앱·웹 모두 로고·부제·BEST를 위쪽 하늘에, 작은 PLAY 버튼(폭 50%)을 맨 아래 가까운 길 위에 두고, 그 사이는 타이틀 그림의 네 탈것이 보이게 비워 둔다.
- 제목은 글자가 아니라 디자인한 로고 그림 `title_logo.png`다. `design/title-icon/logo.html`의 C3 시안(한국어)과 C3EN(영어, YO·RI·JO·RI + RUN)으로 그린다(Black Han Sans, OFL). 앱은 영어가 `drawable-nodpi`, 한국어가 `drawable-ko-nodpi`, 웹은 `assets/ui/title_logo.png`(한국어)·`title_logo_en.png`. 다시 만들 때: `node tools/store-screenshots/serve.mjs <출력 폴더>` → `logo.html?c=C3&save=1`과 `?c=C3EN&save=1` → `node design/title-icon/make-logo.cjs <출력 폴더>`.
- 한국어·영어 두 언어다(2026-12-01). 영어가 기본이고 기기·브라우저 언어가 한국어면 한국어. 앱 문구는 `res/values/strings.xml`(영어)·`values-ko/strings.xml`, 웹은 `web/js/i18n.js`(`t()`, `data-i18n`, `?lang=ko|en`로 강제). **문구를 바꾸면 세 곳을 같이 바꾼다.** 영어 이름은 "Yorijori Run"(스토어 제목은 "Yorijori Run: Dodge & Dash"). 함께 쓰면 좋은 앱 목록은 영어일 때 `name_en`·`tagline_en`을 쓰고, 없으면 소개 문구를 숨긴다. 스토어 영어 문구는 `store-listing.md`, 개인정보처리방침은 같은 파일 아래쪽에 영문판.
- 장애물 종류 이름은 Lane Dash 그대로다: SEDAN=자전거 탄 사람, SUV=강아지 산책, BUS=러닝 크루, TRUCK=배달 오토바이, CONE=라바콘, BARRIER=포트홀. 그림 크기는 종류별 `drawHalfWidth`, 충돌 폭은 모든 장애물이 `OBSTACLE_HALF_WIDTH`(0.15) 하나다. 장애물은 늘 차선 한가운데 있어서 폭은 차선을 옮기는 중에만 의미가 있고, 그림과 상관없게 했다. **포트홀만 두 차선짜리**다(2026-12-02, `laneSpan` 2): 두 차선 사이 선 위에 놓이고 두 차선을 다 막는다(충돌 범위 `reach` = 0.15 + 차선 간격 절반). 공정성 검사(`requiredGapSeconds`)는 포트홀이 막는 두 차선 모두에 대해 하고, 게이트에서는 이웃한 막힌 두 칸을 50% 확률로 포트홀 하나로 채운다(나머지는 라바콘).
- 내 탈것은 모두 같은 높이 `PLAYER_DRAW_HEIGHT`(0.62)로 그리고, 가로로 넓은 그림은 폭이 `PLAYER_DRAW_MAX_WIDTH`(0.38, 한 차선 안)에서 멈춘다(비율 유지). 충돌은 모든 탈것이 `PLAYER_HALF_WIDTH`로 같다. 3번 탈것은 처음에 리어카였는데 넓은 그림이라 작게 보여서, 세로로 긴 배달 전동 카트로 바꿨다가, 2026-11-20에 인라인스케이트("인라인", id `inline`, 그림 파일은 그대로 `car_rear_3`)로 바꿨다. 인라인은 `SKATE` 움직임(좌우로 크게 기울며 다리 교대).
- 길에는 차선 점선을 그리지 않는다(산책로라서). 5칸은 게임 규칙에만 있다. 길과 연석은 띠마다 사각형을 쌓지 않고 띠 가운데를 잇는 매끈한 다각형으로 그리고, 줄무늬는 그 안에 잘라 넣는다(앱 `addRoadBand` ↔ 웹 `drawHighwayFrame`). 커브길 끝이 지평선 근처에서 옆으로 눕지 않게, 띠마다 옆으로 가는 양을 45도 기울기(`HW_BEND_MAX_SLOPE`)로 부드럽게 제한한다(Lane Dash 3ad2bf7과 같은 수정). 배경 스카이라인은 제한 없는 먼 끝(`farCenterX`)을 따라간다.
- 속도는 판 내내 일정하다(2026-11-20, Lane Dash처럼 빨라지지 않음): `CRUISE_SPEED`(28, 약 21km/h) × 캐릭터 `speedScale`. 난이도는 장애물 밀도·간격(`LATE_GAP_CUT`)·게이트로만 오른다. 2026-12-02에 "계속 쉽다"는 의견으로 두 번 고쳤다. 지금 값: `RAMP_SECONDS` 45, `LATE_START_SECONDS` 15, `LATE_RAMP_SECONDS` 140(155초에 최대), `LATE_GAP_CUT` 0.35, 그리고 `late`를 처음에 빨리 오르는 곡선(1-(1-x)²)으로 바꿨다. 막히는 차선 수/초가 15~30초 1.5 → 45~60초 1.9 → 90~105초 3.6으로 판 내내 오른다(테스트 "the road visibly fills up minute by minute"). 사람은 보통 1~2분 안에 끝나서, 그 안에 어려워지는 게 보여야 한다. 밀도는 방어막을 계속 주는 유령 판에서 구간별로 새로 나온 장애물이 막는 차선 수로 잰다(테스트 참고). 봇 생존 중앙값은 반응 0.1초 112초, 0.35초 78초, 0.5초 49초. 숫자를 바꾸면 `node tools/difficulty-planner.mjs`(`RIDES=all`이면 캐릭터별)로 확인한다. 봇은 빠른 속도를 어려워하지 않으니(눈으로 보고 반응하는 시간을 흉내 내지 않음) 속도는 감각으로 정한다.
- 화면에서는 "캐릭터"라고 부른다(탈것이라고 하지 않음, 조깅 때문에). 캐릭터마다 장단점이 있다: 엔진 `RideTraits.forRide`(앱) ↔ `RIDE_TRAITS`(웹), 선택 화면의 막대·문구는 `Model.kt`의 `RideStats` ↔ `catalog.js`의 `stats`. 조깅=좌우 빠름·체력 오래·가장 느림, 자전거=가장 빠름·좌우 무거움, 인라인=아슬아슬 보너스 2배(판정 폭은 옆 칸을 지나는 것이 잡히지 않게 0.115까지)·체력 빨리 줆, 킥보드=방어막·자석 1.6배·생수 회복 0.9배. 순위표가 하나라 봇 점수가 한쪽으로 쏠리지 않게 맞췄다.
- 캐릭터는 코드로 움직인다(종이인형처럼 미끄러지지 않게): 달리기는 걸음마다 튀고 착지 때 눌리며 좌우로 흔들리고, 자전거는 페달 박자로 흔들리고, 킥보드는 주기적으로 발을 구르고, 전동 탈것은 미세하게 떤다. 그리기 전용이라 엔진·충돌은 그대로다. 앱 `ui/screens/HighwayMotion.kt` ↔ 웹 `highway-render.js`의 `riderPose`, 숫자는 같이 바꾼다. 다리가 움직이는 6명(조깅·자전거·킥보드, 자전거 탄 사람·강아지 산책·러닝 크루)은 2프레임 그림을 걸음·페달 박자에 맞춰 번갈아 보여 줄 수 있다: 원본 `<이름>_frames.png`(왼쪽·오른쪽 반)를 `make-sprites.cjs`가 `<이름>.png`·`<이름>_b.png`로 나누고(같은 배율, 발밑 가운데 기준), 웹용 목록 `web/js/sprite-frames.js`를 만든다. `_b`가 없으면 한 장으로 그린다. 제미나이가 두 프레임에 같은 다리를 그린 경우 `MIRROR_LEGS`로 고친다: 조깅은 2프레임 = 1프레임의 허리 아래를 좌우로 뒤집은 것, 러닝 크루는 가운데·오른쪽 사람 다리만 그 자리에서 뒤집어 넣는다. 오른쪽 아래 구석의 제미나이 별 표시는 크기와 상관없이 지운다. 프롬프트는 `design/sprites/gemini-prompts.md` 7절.
- GitHub 공개 저장소 `kwanghyeon-cpu/YorijoriRun`(2026-11-20, origin). GitHub Pages가 master 루트를 배포한다(2026-12-10부터 회사 도메인 khcompany.app, 옛 github.io 주소는 301로 이어짐): 웹 게임 https://khcompany.app/YorijoriRun/web/ , 개인정보처리방침 https://khcompany.app/YorijoriRun/privacy-policy . master에 합친 뒤 푸시하면 바로 반영되니, 웹 파일을 바꾸면 `?v=` 캐시 번호를 꼭 올린다. Firebase는 이 게임 전용 새 프로젝트 `yorijori-run`이다(Lane Dash와 분리). 앱은 `app/google-services.json`(로컬 전용), 웹은 `web/js/leaderboard.js`의 설정(공개돼도 되는 값)을 쓴다. 규칙은 `firestore.rules`를 콘솔에 붙여 넣어 게시한다.
- 작업마다 새 `feature/...` 브랜치에서 한다. 커밋과 master 합치기(fast-forward)는 요청이 있을 때만.
- 태블릿·폴더블(2026-12): 세로 고정이지만 Android 16+ 큰 화면은 가로로도 돈다. 게임·홈은 폭/높이 0.625(10:16)보다 넓으면 가운데에 그 비율로 두고 양옆을 채운다(`ui/components/AdaptiveFrames.kt`의 `PlayFieldFrame`, 길이 늘어나거나 더 넓게 보이지 않게). 메뉴·선택·순위표는 최대 720dp 가운데, 선택 카드 열 수는 높이에 맞춰 2~4열. 판단은 `ui/AdaptiveLayout.kt`(테스트 `AdaptiveLayoutTest`), 휴대폰 화면은 그대로.
