# 애니메이션 영화풍 3D 시범판 — 제미나이 프롬프트

지금의 레트로 픽셀아트를 **애니메이션 영화 같은 3D 캐릭터 디자인**으로 바꿀 수 있는지 보려는 시범판입니다.
(2026-12-02에 실사풍 3D를 먼저 검토했는데 어색해서 이 방향으로 바꿨습니다.)
그림 4장으로 시작합니다. 결과를 웹 버전에서 지금 화면과 나란히 비교한 뒤, 계속할지 정합니다.
프롬프트 본문은 영어로 두었고(이미지 생성 품질이 더 안정적), 설명은 한국어입니다.

| 순서 | 원본 파일 이름 | 내용 | 시험하려는 것 |
|---|---|---|---|
| 1 | `car_rear_1_frames.png` | 내 캐릭터: 조깅, 뒷모습 2프레임 | **스타일 기준 그림**. 뒷모습만으로 귀여운지, 두 프레임이 같은지 |
| 2 | `car_front_1.png` | 내 캐릭터: 조깅, 앞모습 | 얼굴이 보이는 곳(캐릭터 선택·타이틀·스토어)에 쓸 그림 |
| 3 | `traffic_rear_suv_frames.png` | 장애물: 강아지 산책, 뒷모습 2프레임 | 1번과 같은 게임 그림으로 보이는지, 털 가장자리 오려 내기 |
| 4 | `city_seoul.png` | 서울 배경 | 배경과 캐릭터의 어울림, 길(코드가 그림)과의 어울림 |

## 0. 왜 이렇게 썼나

### 뒷모습에서 매력이 나와야 합니다

게임 중에는 캐릭터를 **늘 바로 뒤에서** 봅니다. 애니메이션 캐릭터의 매력은 보통 얼굴에서 나오지만 여기서는 얼굴이 안 보이므로,
뒷모습만으로 귀엽게 읽히도록 다음을 요구했습니다.

- **과장된 장난감 같은 비율:** 머리(와 모자·헬멧)가 조금 크고, 몸이 짧고, 신발이 두툼합니다.
- **또렷한 실루엣:** 휴대폰에서 높이 300px 안팎, 멀리 있는 장애물은 수십 px로 작아져도 무엇인지 보이게.
- **큰 색 덩어리:** 작은 무늬·글자·장신구 대신 선명한 옷 색 두세 가지.
- **동작의 과장:** 걷고 뛰는 자세를 크게, 통통 튀는 느낌으로(코드가 주는 튀기·흔들기와 잘 맞습니다).

얼굴은 앞모습 그림(2번)에서 보여 줍니다. 시범판이 괜찮으면 캐릭터 선택 화면과 타이틀에 앞모습을 넣는 것을 검토합니다.

### 게임 쪽 규칙 (픽셀아트 프롬프트와 같음)

| 사실 | 프롬프트에 반영한 것 |
|---|---|
| 카메라가 **바로 뒤에서** 봅니다. | `straight-on rear view, eye level`, 비스듬한 각도 금지 |
| 배경이 투명해야 하는데 제미나이는 투명 배경을 못 만듭니다. | **단색 마젠타(#FF00FF) 배경**. 매끈한 3D는 배경색이 몸에 비쳐 들기 쉬워서, 배경이 빛을 내거나 반사되지 않게 따로 적었습니다. |
| 캐릭터 그림 한 벌을 **서울·도쿄·뉴욕·파리(밤)** 모든 도시에서 씁니다. | 한 도시에만 맞는 노을빛이 아니라 **밝고 중립적인 스튜디오 조명**으로 통일합니다. 도시 분위기는 코드가 그림자·안개색으로 더합니다. |
| 두 프레임을 따로 만들면 얼굴·옷이 달라져 깜빡여 보입니다. | **한 장에 두 프레임을 나란히** 그리고, 다리만 바뀌게 합니다. |
| 그림자는 코드가 그립니다. | 바닥·그림자·바닥선은 그리지 않습니다. |
| 사람이 다치는 표현은 피합니다. | 장애물 속 사람은 평범하게 앞으로 가는 모습만 그립니다. |
| 특정 작품·회사의 캐릭터를 따라 하면 안 됩니다. | 회사·작품 이름을 쓰지 않고 `3D animated feature film style` 같은 일반 표현만 씁니다. 결과가 유명 캐릭터와 너무 닮았으면 다시 만듭니다. |

## 1. 사용 방법

1. **1번(조깅 뒷모습)을 먼저** 만듭니다. 마음에 드는 결과가 그 뒤 모든 그림의 **스타일 기준**이 됩니다.
2. 2~4번을 만들 때는 1번 결과를 **참고 이미지로 첨부**하고, 블록 첫 줄의 `STYLE REFERENCE`를 그대로 둡니다.
3. 해상도는 가장 높게 선택합니다. 비율은 블록마다 적어 두었습니다.
4. 결과를 `design/art-3d/originals/`에 **위 표의 파일 이름 그대로** 저장합니다(png, webp, jpg 모두 가능). 이 폴더는 커밋하지 않습니다.
5. 저장했다고 알려 주시면 제가 배경을 지우고 크기를 맞춰 **웹 버전에서만** 지금 그림과 바꿔 보이게 하고, 나란히 비교한 화면을 보여 드립니다. 앱과 지금 그림은 건드리지 않습니다.

## 2. 캐릭터 공통 스타일 블록 (1~3번은 그림별 블록 **뒤에** 이 블록을 이어 붙입니다)

```text
STYLE: polished 3D animated feature film style character render — appealing stylized proportions, soft rounded shapes, smooth matte materials with subtle texture (soft fabric, rubber soles, glossy cap), warm friendly look, clean subsurface-scattered skin, soft global illumination. Toy-like, slightly chibi proportions: the head (and cap or helmet) a little oversized, short body, chunky shoes, clear readable hands. Exaggerated, bouncy, energetic pose. NOT realistic, NOT pixel art, NOT flat 2D, NOT a photograph. Must read at small size: strong clear silhouette, two or three big bold color blocks, no tiny patterns, no small accessories. Original character design — do not resemble any existing movie or game character.

LIGHTING: bright, even, neutral studio light from the upper left, soft fill from the right, a subtle cool rim light on the head and shoulders so the silhouette reads against any background. The background does NOT emit or reflect light onto the subject: no pink or purple tint anywhere on the subject.

BACKGROUND: one perfectly flat solid magenta color #FF00FF everywhere, no gradient, no texture, no vignette, no studio floor. Do not use magenta, pink or purple anywhere on the subject.

Do NOT draw any ground, floor, ground line, shadow, reflection or scenery.

DO NOT INCLUDE: any text, letters, numbers, labels, arrows, logos, brand marks on shoes or clothes, watermarks, borders, dividing lines, extra characters.
```

## 3. 그림별 블록 (공통 블록 **앞에** 붙입니다)

### 1번 `car_rear_1_frames` — 내 캐릭터: 조깅, 뒷모습 2프레임 (스타일 기준)

지금 그림(`web/assets/rear/car_rear_1.png`)을 참고 이미지로 첨부하면 옷 색이 맞춰집니다.

```text
Create a 2-frame animation sprite sheet for a mobile running game, aspect ratio 16:9 (wide), highest resolution.

SUBJECT: the hero jogger, re-imagined as an appealing 3D animated-film character: a cheerful young runner with short dark hair sticking out under a big bright red running cap, a sky-blue running T-shirt, black running shorts, chunky white running shoes with neon-yellow soles, a small water bottle on a black waist belt. Use the attached reference only for the outfit colors — not for its pixel-art style.

VIEW: straight-on REAR view from directly behind, at eye level, no perspective tilt, no three-quarter angle, nearly left-right symmetric. Running away from the camera.

LAYOUT: exactly two frames side by side. The LEFT HALF is frame 1, the RIGHT HALF is frame 2. Each frame shows the same character, centered in its own half, filling about 80% of the half's height, with empty space between the frames. Same size and same foot height in both frames.

FRAME 1: left foot forward and planted, right foot kicked high up behind with the chunky sole showing; right arm swinging forward, left arm back; body bouncing.
FRAME 2: the mirror stride: right foot forward and planted, left foot kicked high up behind with the sole showing; left arm forward, right arm back.

CONSISTENCY (most important): between the two frames ONLY the legs and arm swing change. Cap, hair, head, torso, clothes, colors and lighting are identical.
```

### 2번 `car_front_1` — 내 캐릭터: 조깅, 앞모습

1번 결과를 참고 이미지로 첨부합니다.

```text
STYLE REFERENCE: the attached sprite sheet shows this exact character from behind. Show the SAME character (same cap, hair, outfit, colors, proportions and render style) from the FRONT.

Create a single character portrait, aspect ratio 1:1, highest resolution.

SUBJECT: the hero jogger running toward the camera with a big friendly confident smile and bright expressive eyes, mid-stride, one arm forward, full body visible from cap to shoes, centered, filling about 85% of the image height. Lively, likable, clearly the hero of the game.

VIEW: front view at eye level, very slightly from below for a heroic feel, nearly symmetric.
```

### 3번 `traffic_rear_suv_frames` — 장애물: 강아지 산책, 뒷모습 2프레임

1번 결과를 참고 이미지로 첨부합니다. 지금 그림(`web/assets/rear/traffic_rear_suv.png`)도 함께 첨부하면 옷 색과 배치가 맞춰집니다.

```text
STYLE REFERENCE: match the render style, proportions, lighting and color treatment of the attached 3D jogger exactly, so both look like they come from the same animated film.

Create a 2-frame animation sprite sheet for a mobile running game, aspect ratio 16:9 (wide), highest resolution.

SUBJECT: an ordinary friendly person walking a medium-size dog away from the camera: the person (left part of each frame) in a mustard-yellow knit cardigan and blue jeans, holding a red leash; a happy, fluffy golden dog (right part of each frame) with big floppy ears and a raised, wagging tail, trotting beside them. A calm background character, slightly less saturated than the hero. The dog's fur is drawn as soft rounded clumps with a clean outline against the background (no thin stray hairs sticking out).

VIEW: straight-on REAR view from directly behind, at eye level, no perspective tilt. Walking away from the camera.

LAYOUT: exactly two frames side by side. The LEFT HALF is frame 1, the RIGHT HALF is frame 2. Each frame shows the same person and dog, centered in its own half, filling about 80% of the half's height, with empty space between the frames. Same size and same foot height in both frames.

FRAME 1: the person's left foot forward; the dog's front-left and back-right legs forward; tail toward the left.
FRAME 2: the person's right foot forward; the dog's front-right and back-left legs forward; tail toward the right.

CONSISTENCY (most important): between the two frames ONLY the legs and the dog's tail change.
```

### 4번 `city_seoul` — 서울 배경

이 블록은 **혼자 씁니다**(캐릭터 공통 블록을 붙이지 않습니다). 1번 결과를 참고 이미지로 첨부합니다(색감·질감 기준).
배치 규칙은 픽셀아트 배경(`design/city-backdrops/gemini-prompts.md`)과 같습니다.

```text
Create a wide horizontal panorama, aspect ratio 16:9 (the widest available), highest resolution.

STYLE REFERENCE: same 3D animated feature film look as the attached jogger, so the backdrop and the characters belong to the same film.

STYLE: stylized 3D animated-film city skyline — soft rounded simplified buildings, gentle shapes, smooth matte materials, soft atmospheric haze toward the horizon, warm cinematic color grading. Charming and slightly toy-like, NOT realistic, NOT pixel art, NOT a photograph. Softer contrast and saturation than the characters so bright foreground characters stand out. A straight-on side view from far away at ground level, exactly at the horizon line.

CITY: Seoul, South Korea, at sunset.
SKY: warm dusk gradient from soft violet-blue at the top, through coral, to a salmon-orange glow at the horizon (horizon color about #D58E86). A few soft puffy clouds lit warmly from below.
HERO (15%-30% width): Namsan hill with N Seoul Tower and its round observation deck on top, as a softer darker silhouette against the glow.
SECONDARY (55%-70% width): Lotte World Tower — very tall, slender, gently tapering tower catching the sunset — beside a few rounded mid-rise towers; far right edge: the tiered roof of a traditional gate (Sungnyemun/Namdaemun style) with upswept eaves.
FILL: rounded Korean apartment blocks with tiny warm lit windows, low hanok houses with dark curved tile roofs in the low middle section (25%-50% width), a few round puffy trees.

COMPOSITION (very important):
- Seamless horizontal tiling: the far-left edge continues naturally into the far-right edge (same skyline height, same sky colors, no landmark cut in half at the borders).
- ALL buildings and landmarks stay in the LOWER 55% of the image. The UPPER 45% is sky only.
- Around 25%-50% of the width keep the skyline LOW and SIMPLE — a path will visually run into the city here.
- The BOTTOM 8% is a plain, perfectly flat horizontal strip of one solid green #4F8043. Nothing crosses it.
- Nothing in the foreground: no road, no cars, no people, no animals, no lamp posts, no fences.

DO NOT INCLUDE: any readable text, signage letters, logos, watermarks, UI, borders, people, vehicles, birds close to the camera, lens flare.
```

## 4. 결과 점검표

캐릭터(1~3번)
- [ ] 뒷모습만 봐도 귀엽고 누가 무엇을 하는지 보인다 (이미지 뷰어에서 작게 줄여서 확인)
- [ ] 정면 뒷모습이고, 두 프레임에서 **다리(와 팔 흔들기, 강아지 꼬리)만** 다르다
- [ ] 두 프레임의 크기와 발 높이가 같다
- [ ] 배경이 평평한 마젠타 한 가지 색이고, 몸에 분홍·보라 빛이 비치지 않는다
- [ ] 바닥·그림자·반사가 없다
- [ ] 신발·옷에 로고나 글자가 없다
- [ ] 유명한 영화·게임 캐릭터와 닮지 않았다
- [ ] (2번) 1번과 같은 사람으로 보인다
- [ ] (3번) 1번과 같은 영화 속 그림처럼 보인다

배경(4번)
- [ ] 건물이 아래 55% 안에 있고, 맨 아래 8%가 평평한 초록 한 가지 색이다
- [ ] 가운데(25~50%)가 낮고 단순하다
- [ ] 글자·사람·자동차가 없다
- [ ] 좌우 끝의 하늘색과 건물 높이가 비슷하다

한 번에 마음에 드는 결과가 안 나오면, 어긋난 항목 한 줄만 프롬프트 끝에 덧붙여 다시 생성하는 편이 효과적입니다.
예) `Only the legs change between the two frames; everything else is identical.`

## 5. 받은 뒤 제가 할 일 (참고)

- 지금 `make-sprites.cjs`는 가장자리의 분홍 기운을 **크림색 테두리**로 덮습니다. 픽셀아트에는 맞지만 3D 그림에는 어색하므로, 시범판은 테두리 대신 가장자리의 분홍 기운만 걷어 내는 방식으로 가공합니다.
- 털 가장자리가 지저분하면 3번만 다시 요청드릴 수 있습니다.
- 서울 배경은 픽셀아트 배경과 같은 방식으로 3:1로 잘라 이음매를 섞습니다.
- 앞모습(2번)은 시범판 비교 화면에서 캐릭터 선택 카드 자리에 넣어 보여 드립니다.
- 길(코드가 그림)은 시범판에서 손대지 않습니다. 그림만 바꿨을 때 얼마나 어울리는지 먼저 보고, 길 색과 그림자를 바꿀지 정합니다.
