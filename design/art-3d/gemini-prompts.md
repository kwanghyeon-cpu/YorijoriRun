# 애니메이션 영화풍 3D 그림 전체 — 제미나이 프롬프트

2026-12-02 시범판(`pilot-prompts.md`, 조깅·강아지 산책·서울 배경·조깅 앞모습)을 보고 **모든 그림을 이 스타일로 바꾸기로** 했습니다.
이 문서는 나머지 그림 전부의 프롬프트입니다. 프롬프트 본문은 영어, 설명은 한국어입니다.
픽셀아트 시절 프롬프트(`design/sprites/`, `design/city-backdrops/`, `design/title-icon/`의 `gemini-prompts.md`)는 기록으로 남겨 둡니다.

## 0. 원칙 (시범판에서 정한 것)

- **뒷모습에서 귀엽게:** 머리·모자가 조금 큰 장난감 같은 비율, 두툼한 신발, 큰 색 덩어리 두세 개, 과장된 동작. 작은 무늬·글자·장신구는 뺍니다.
- **주인공 4명은 같은 팀 색:** 빨간 모자·헬멧 + 하늘색 상의. 장애물 속 사람들은 채도를 조금 낮춘 평범한 옷.
- **같은 조명:** 밝고 중립적인 스튜디오 조명(왼쪽 위). 도시 분위기는 코드가 더합니다.
- **스타일 기준 그림:** 시범판의 조깅 뒷모습(`originals/car_rear_1_frames.png`)을 **모든 그림에 참고 이미지로 첨부**합니다. 앞모습은 시범판의 `originals/car_front_1.png`도 함께 첨부합니다.
- **게임 쪽 규칙:** 바로 뒤에서 본 모습, 바닥·그림자 없음, 단색 마젠타 배경, 두 프레임은 한 장에 나란히 그리고 다리만 다르게, 글자·로고 없음, 사람이 다치는 표현 없음, 기존 영화·게임 캐릭터를 닮지 않게.

## 1. 그림 목록 (모두 `design/art-3d/originals/`에 이 이름으로 저장)

| 이름 | 내용 | 블록 | 이미 있음 |
|---|---|---|---|
| `car_rear_1_frames` | 조깅 뒷모습 2프레임 | — | ✅ 시범판 |
| `car_front_1` | 조깅 앞모습 | — | ✅ 시범판 |
| `car_rear_2_frames` | 자전거 뒷모습 2프레임 | A + 2-1 | |
| `car_rear_3_frames` | 인라인 뒷모습 2프레임 | A + 2-2 | |
| `car_rear_4_frames` | 킥보드 뒷모습 2프레임 | A + 2-3 | |
| `car_front_2` | 자전거 앞모습 | B + 3-1 | |
| `car_front_3` | 인라인 앞모습 | B + 3-2 | |
| `car_front_4` | 킥보드 앞모습 | B + 3-3 | |
| `traffic_rear_sedan_frames` | 자전거 탄 사람 2프레임 | A + 4-1 | |
| `traffic_rear_suv_frames` | 강아지 산책 2프레임 (**다시**: 강아지가 두 프레임 모두 오른쪽) | A + 4-2 | 시범판 것은 2프레임이 좌우 반대 |
| `traffic_rear_bus_frames` | 러닝 크루 2프레임 | A + 4-3 | |
| `traffic_rear_truck` | 배달 오토바이 (한 장) | C + 4-4 | |
| `hw_barrier` | 포트홀 (한 장) | C + 4-5 | |
| `hw_cone` | 라바콘 (한 장) | C + 4-6 | |
| `city_seoul` | 서울 배경 | — | ✅ 시범판 |
| `city_tokyo` | 도쿄 배경 | 5 (D + 도시) | |
| `city_newyork` | 뉴욕 배경 | 5 (D + 도시) | |
| `city_paris` | 파리 배경 (밤) | 5 (D + 도시) | |
| `home_portrait` | 타이틀 화면 (세로) | 6 | |
| `app_icon` | 앱 아이콘 그림 | 7 | |

**입력 방법:** 그림별 블록을 먼저 쓰고, 그 뒤에 표의 공통 블록(A·B·C·D)을 이어 붙여 넣습니다. 해상도는 가장 높게 선택합니다.
**권장 순서:** 주인공 뒷모습 → 주인공 앞모습 → 장애물 → 배경 → 타이틀 → 아이콘. 타이틀은 주인공 4명이 다 나온 뒤에 만들어야 같은 얼굴·옷으로 그려집니다.

## 2. 공통 블록

### A. 뒷모습 2프레임

```text
Create a 2-frame animation sprite sheet for a mobile running game, aspect ratio 16:9 (wide), highest resolution.

STYLE REFERENCE: match the attached 3D jogger sprite sheet exactly — same polished 3D animated feature film style, same toy-like proportions (head and cap or helmet a little oversized, short body, chunky shoes), same soft matte materials, same lighting and render quality — so every character looks like it comes from the same film. Use any attached pixel-art sprite only for outfit colors and layout, never for its style.

STYLE: appealing stylized proportions, soft rounded shapes, smooth matte materials with subtle texture, soft global illumination. Exaggerated, bouncy, energetic pose. NOT realistic, NOT pixel art, NOT flat 2D, NOT a photograph. Must read at small size: strong clear silhouette, two or three big bold color blocks, no tiny patterns, no small accessories. Original design — do not resemble any existing movie or game character.

VIEW: straight-on REAR view from directly behind, at eye level, no perspective tilt, no three-quarter angle. Moving away from the camera.

LAYOUT: exactly two frames side by side. The LEFT HALF is frame 1, the RIGHT HALF is frame 2. Each frame shows the same subject in the SAME arrangement (whatever is on the left in frame 1 is on the left in frame 2), centered in its own half, filling about 80% of the half's height, with empty space between the frames. Same size and the same ground height in both frames.

CONSISTENCY (most important): between the two frames ONLY the legs (pedals, kicking foot, paws) and the arm swing change. Heads, hair, torsos, clothes, vehicles, colors and lighting are identical.

LIGHTING: bright, even, neutral studio light from the upper left, soft fill from the right, a subtle cool rim light on heads and shoulders. The background does NOT emit or reflect light onto the subject: no pink or purple tint anywhere on the subject.

BACKGROUND: one perfectly flat solid magenta color #FF00FF everywhere, no gradient, no texture, no vignette, no studio floor. Do not use magenta, pink or purple anywhere on the subject. Do NOT draw any ground, floor, ground line, shadow or reflection.

DO NOT INCLUDE: any text, letters, numbers, labels, arrows, logos, brand marks, license plates, watermarks, borders, dividing lines, extra characters.
```

### B. 앞모습 (주인공 카드·타이틀용)

```text
Create a single character portrait, aspect ratio 1:1, highest resolution.

STYLE REFERENCE: the attached 3D sprite sheet shows this character from behind, and the attached 3D jogger portrait shows how a hero looks from the front. Show THIS character from the FRONT in exactly the same polished 3D animated feature film style, proportions, materials, lighting and render quality as the jogger portrait. Same outfit and colors as the back view. Original design — do not resemble any existing movie or game character.

POSE AND VIEW: coming toward the camera mid-motion with a big friendly confident smile and bright expressive eyes; full body visible from head to the ground contact (feet or wheels), centered, filling about 85% of the image height; front view at eye level, very slightly from below for a heroic feel.

LIGHTING: bright, even, neutral studio light from the upper left, soft fill from the right. No pink or purple tint on the subject.

BACKGROUND: one perfectly flat solid magenta color #FF00FF everywhere, no gradient, no texture, no floor. Do not use magenta, pink or purple anywhere on the subject. No ground, no shadow.

DO NOT INCLUDE: any text, letters, numbers, logos, brand marks, watermarks, borders, extra characters.
```

### C. 한 장짜리 (움직임이 없는 것)

```text
Create a single game sprite, aspect ratio 1:1, highest resolution.

STYLE REFERENCE: match the attached 3D jogger sprite sheet exactly — same polished 3D animated feature film style, soft rounded shapes, smooth matte materials, lighting and render quality — so it belongs to the same film. Toy-like and slightly chunky, readable at small size: clear silhouette, big bold color blocks, no tiny details. NOT realistic, NOT pixel art, NOT a photograph.

VIEW: straight-on REAR view from directly behind, at eye level, no perspective tilt, nearly left-right symmetric.

FRAMING: exactly one subject, centered, filling about 85% of the image width. The lowest point of the subject is near the bottom edge. Do NOT draw any ground, floor, ground line, shadow or reflection around it.

LIGHTING: bright, even, neutral studio light from the upper left, soft fill from the right. No pink or purple tint on the subject.

BACKGROUND: one perfectly flat solid magenta color #FF00FF everywhere, no gradient, no texture, no vignette. Do not use magenta, pink or purple anywhere on the subject.

DO NOT INCLUDE: any text, letters, numbers, logos, brand names, license plates, watermarks, borders, extra characters.
```

## 3. 주인공

참고 이미지: 시범판 조깅 뒷모습(`originals/car_rear_1_frames.png`) + 지금 픽셀아트 그림(`web/assets/rear/car_rear_N.png`, 옷 색·배치 참고).

### 2-1 `car_rear_2_frames` — 자전거

```text
SUBJECT: the hero cyclist on a sturdy, rounded city bicycle with a small front basket, riding away from the camera: a cheerful young rider in a big glossy bright red helmet, sky-blue cycling jersey, black backpack, black shorts, chunky white sneakers; both hands on the handlebar whose ends stick out on both sides; the rear wheel centered with a small red rear reflector.
FRAME 1: left pedal at the bottom with the left leg extended, right knee raised.
FRAME 2: right pedal at the bottom with the right leg extended, left knee raised. The bicycle itself does not move or change between frames.
```

### 2-2 `car_rear_3_frames` — 인라인스케이트

```text
SUBJECT: the hero inline skater skating away from the camera: a cheerful young skater in a big glossy bright red helmet, sky-blue long-sleeve top, black leggings, chunky black knee pads, chunky black-and-white inline skates with four red wheels in a row. Slim and upright, about as tall as the jogger. No backpack.
FRAME 1: pushing with the left skate out to the side and back, the right skate gliding straight under the body with the knee slightly bent; the body leans a little to the right; the arms swing wide for balance.
FRAME 2: the mirror stride: pushing with the right skate out to the side and back, the left skate gliding under the body; the body leans a little to the left.
```

### 2-3 `car_rear_4_frames` — 킥보드

```text
SUBJECT: the hero kick-scooter rider gliding away from the camera on a non-electric kick scooter with two small wheels and a tall T-shaped handlebar: a cheerful young rider in a big glossy bright red helmet, sky-blue hoodie, black backpack, dark pants, chunky white sneakers; both hands on the grips which stick out on both sides; a small red light on the rear fender.
FRAME 1: gliding: both feet on the narrow deck, one in front of the other.
FRAME 2: pushing off: the left foot stays on the deck, the right foot is down beside the scooter touching the ground mid-push. The scooter itself does not move between frames.
```

### 3-1 `car_front_2` / 3-2 `car_front_3` / 3-3 `car_front_4` — 앞모습

각 주인공의 **뒷모습 결과**와 시범판 조깅 앞모습(`originals/car_front_1.png`)을 첨부합니다.

```text
SUBJECT: the hero cyclist from the attached back view, riding the same city bicycle with the front basket toward the camera, both hands on the handlebar.
```

```text
SUBJECT: the hero inline skater from the attached back view, skating toward the camera mid-stride with arms swinging for balance.
```

```text
SUBJECT: the hero kick-scooter rider from the attached back view, riding the same kick scooter toward the camera, both hands on the handlebar, one foot pushing off.
```

## 4. 장애물

참고 이미지: 시범판 조깅 뒷모습 + 지금 픽셀아트 그림(`web/assets/rear/<이름>.png`). 장애물 속 사람은 주인공보다 채도를 조금 낮춘 평범한 이웃입니다.

### 4-1 `traffic_rear_sedan_frames` — 자전거 탄 사람

```text
SUBJECT: an ordinary friendly commuter riding a city bicycle away from the camera: gray helmet, olive-green jacket, dark backpack, rear rack with a small basket, the rear wheel centered with a red rear reflector. Calm, everyday background character, slightly less saturated than the heroes.
FRAME 1: left pedal at the bottom with the left leg extended, right knee raised.
FRAME 2: right pedal at the bottom with the right leg extended, left knee raised. The bicycle itself does not move between frames.
```

### 4-2 `traffic_rear_suv_frames` — 강아지 산책 (다시)

시범판 결과(`originals/traffic_rear_suv_frames.png`)도 첨부하면 같은 사람·강아지로 다시 그려집니다.

```text
SUBJECT: the same person and dog as the attached dog-walker image: an ordinary friendly person in a mustard-yellow knit cardigan and blue jeans holding a red leash, and a happy fluffy golden dog with big floppy ears and a raised wagging tail, walking away from the camera. The PERSON IS ON THE LEFT AND THE DOG IS ON THE RIGHT IN BOTH FRAMES — never swap them. The dog's fur is soft rounded clumps with a clean outline (no thin stray hairs).
FRAME 1: the person's left foot forward; the dog's front-left and back-right legs forward; tail toward the left.
FRAME 2: the person's right foot forward; the dog's front-right and back-left legs forward; tail toward the right.
```

### 4-3 `traffic_rear_bus_frames` — 러닝 크루

```text
SUBJECT: a running crew of three friendly runners side by side jogging away from the camera, shoulder to shoulder in a tight row that spans the whole width of each frame: matching teal-green crew T-shirts with one plain white stripe (no text), black shorts, colorful chunky running shoes, different hairstyles and heights. The same three people in the same order in both frames.
FRAME 1: the left and right runners have their left foot forward, the middle runner has the right foot forward (so the group doesn't look like marching soldiers).
FRAME 2: every runner on the opposite foot.
```

### 4-4 `traffic_rear_truck` — 배달 오토바이 (한 장)

```text
SUBJECT: a delivery rider on a small rounded scooter-type motorbike riding away from the camera: rider in a white helmet and dark navy jacket, a tall plain orange insulated delivery box mounted on the back (no text, no logo), a round red tail light under the box, the rear wheel centered, mirrors sticking out on both sides.
```

### 4-5 `hw_barrier` — 포트홀 (한 장)

```text
SUBJECT: a pothole in a paved park path, seen from behind at a low angle so it appears as a wide, flat, irregular dark hole with rounded broken pavement edges, a few loose chunks around it and a little muddy water at the bottom. Short and wide — about four times wider than tall. Two short, chunky yellow-and-black striped A-frame safety barriers stand at its left and right ends.
```

### 4-6 `hw_cone` — 라바콘 (한 장)

```text
SUBJECT: a single chunky orange traffic cone with two white reflective stripes on a square black rubber base, seen from directly behind. No light on top.
```

## 5. 도시 배경

참고 이미지: 시범판 서울 배경(`originals/city_seoul.png`, 스타일·배치 기준) + 시범판 조깅 뒷모습.
도시 블록을 먼저 쓰고 공통 블록 D를 이어 붙입니다. 하늘·잔디 색은 게임 코드의 값과 맞춘 것입니다(픽셀아트 배경과 같음).

### D. 배경 공통 블록

```text
Create a wide horizontal panorama, aspect ratio 16:9 (the widest available), highest resolution.

STYLE REFERENCE: same stylized 3D animated-film look, layout and level of detail as the attached Seoul skyline, so all four cities belong to the same film.

STYLE: stylized 3D animated-film city skyline — soft rounded simplified buildings, gentle shapes, smooth matte materials, soft atmospheric haze toward the horizon, cinematic color grading. Charming and slightly toy-like, NOT realistic, NOT pixel art, NOT a photograph. Softer contrast and saturation than the characters so bright foreground characters stand out. A straight-on side view from far away at ground level, exactly at the horizon line.

COMPOSITION (very important):
- Seamless horizontal tiling: the far-left edge continues naturally into the far-right edge (same skyline height, same sky colors, no landmark cut in half at the borders).
- ALL buildings and landmarks stay in the LOWER 55% of the image. The UPPER 45% is sky only.
- Around 25%-50% of the width keep the skyline LOW and SIMPLE — a path will visually run into the city here.
- The BOTTOM 8% is a plain, perfectly flat horizontal strip of one solid green (given below). Nothing crosses it.
- Nothing in the foreground: no road, no cars, no people, no animals, no lamp posts, no fences.

DO NOT INCLUDE: any readable text, signage letters, logos, watermarks, UI, borders, people, vehicles, birds close to the camera, lens flare.
```

### `city_tokyo` — 도쿄, 맑은 오후

```text
CITY: Tokyo, Japan, clear late afternoon.
SKY: calm light-blue gradient, deeper blue at the top fading to pale blue-white at the horizon (horizon color about #9EC4E6), a few soft puffy white clouds.
GROUND STRIP (bottom 8%): flat fresh green #448B56.
HERO (15%-30% width): Tokyo Tower — rounded red-orange and white lattice tower with two observation decks.
SECONDARY (55%-70% width): a tall slim silver broadcast tower (Skytree-like) and a cluster of rounded modern glass towers; a soft pale snow-capped Mount Fuji far away, low between buildings.
FILL: rounded medium-height Japanese city blocks, a small pagoda roof and a few pale-pink cherry trees in the low middle section (25%-50% width).
```

### `city_newyork` — 뉴욕, 맑은 낮

```text
CITY: New York City, USA, clear sunny day.
SKY: bright blue gradient, deeper at the top to a light cyan-blue at the horizon (horizon color about #8EBDE8), a few soft puffy white clouds.
GROUND STRIP (bottom 8%): flat green #418A56.
HERO (15%-30% width): the Empire State Building (stepped Art Deco tower with a spire) with the Chrysler Building's silver sunburst crown just behind it, both softly rounded.
SECONDARY (55%-70% width): a tall tapered glass tower with a spire (One World Trade Center-like) among rounded glass towers; at the far right edge the stone towers and cables of the Brooklyn Bridge, low and simple.
FILL: rounded brownstone row houses and brick mid-rises with rooftop water towers in the low middle section (25%-50% width), a few round puffy trees.
```

### `city_paris` — 파리, 밤

```text
CITY: Paris, France, at night.
SKY: deep night gradient from dark navy at the top to dark blue-teal at the horizon (horizon color about #1B2641), small soft stars in the upper half, a thin crescent moon, a few faint dark clouds.
GROUND STRIP (bottom 8%): flat deep green #2A6C35.
HERO (15%-30% width): the Eiffel Tower lit warm gold with a soft glow, lattice simplified and rounded.
SECONDARY (55%-70% width): the Arc de Triomphe lit from below, and the twin towers of Notre-Dame cathedral at the far right edge, low and simple.
FILL: rounded cream Haussmann-style apartment buildings with gray mansard roofs, many small warm lit windows, a low row of round street trees in the low middle section (25%-50% width). Cozy, not neon.
```

## 6. 타이틀 화면 `home_portrait`

참고 이미지: 주인공 4명의 **앞모습 결과**(또는 뒷모습) + 시범판 서울 배경.
배치 규칙은 픽셀아트 타이틀(`design/title-icon/gemini-prompts.md`)과 같습니다: 위쪽은 로고 자리, 맨 아래는 PLAY 버튼 자리입니다.

```text
Create a tall vertical mobile game title screen background, aspect ratio 9:16 (portrait), highest resolution.

STYLE: polished 3D animated feature film style key art, warm and cheerful, matching the attached 3D characters and Seoul skyline exactly (same characters, outfits, proportions, materials and render quality). NOT pixel art, NOT a photograph.

SCENE: a warm sunset over a city riverside walking path, seen from behind and slightly above. The path runs straight away from the viewer to a vanishing point: a plain red-brown rubber jogging track with NO lane lines and no markings, pale stone curbs, soft green grass and round bushes beside it, short park lamps with round glowing globes. Far away on the horizon the soft Seoul skyline from the attached image, under a warm violet-to-orange sky with a few puffy clouds.

THE FOUR HERO CHARACTERS from the attached references, all seen from directly behind, moving away from the viewer side by side, each in its own part of the path, all about the same height, energetic and playful, nobody falling: the jogger (red cap, sky-blue T-shirt), the cyclist (red helmet, sky-blue jersey, city bicycle with a front basket), the inline skater (red helmet, sky-blue long-sleeve top) and the kick-scooter rider (red helmet, sky-blue hoodie).

COMPOSITION (very important, vertical positions from the top of the image):
- 0%-40%: sky and the far skyline only, calm and simple, horizon at about 40%. Leave it open: the game logo will be drawn on top of it later.
- 40%-48%: the far part of the path, empty.
- 48%-84%: the four characters, their feet at about 80%-84%.
- 84%-100%: just the near path, empty and plain: a button will be drawn on top of it later.
- Keep everything important within the central 88% of the width.

DO NOT INCLUDE: any text, letters, numbers, logos, titles, signage letters, watermarks, UI, buttons, borders; cars or other traffic; lane lines; anyone falling or getting hurt.
```

## 7. 앱 아이콘 `app_icon`

참고 이미지: 시범판 조깅 앞모습(`originals/car_front_1.png`).
적응형 아이콘의 그림 층입니다. 배경 층(보라색 그라데이션)은 그대로 쓰고, 기기가 가운데 원만 보여 줍니다.

```text
Create a single app icon character illustration, aspect ratio 1:1, highest resolution.

SUBJECT: the hero jogger from the attached portrait, dashing and dodging toward the viewer in a quick zig-zag side-step, big friendly grin, red cap, sky-blue T-shirt; a few short bold warm-yellow (#FFC93C) speed streaks behind to show the dodge.

STYLE: the same polished 3D animated feature film style as the attached portrait, simplified to read at very small sizes: a bold compact silhouette, few large color areas, the face and cap large in the frame.

FRAMING: the character and streaks form one compact shape, centered, filling about 70% of the image. Nothing touches the edges.

BACKGROUND: one perfectly flat solid magenta color #FF00FF everywhere, no gradient, no texture, no shadow, no ground. Do not use magenta, pink or purple anywhere on the subject.

DO NOT INCLUDE: any text, letters, numbers, logos, watermarks, borders, rounded-square icon backgrounds, extra characters.
```

## 8. 결과 점검표

- [ ] 시범판 조깅과 같은 영화 속 그림처럼 보인다 (비율·재질·조명)
- [ ] 뒷모습 그림은 정면 뒷모습이고, 두 프레임에서 **배치가 같고 다리만** 다르다
- [ ] 배경이 평평한 마젠타 한 가지 색이고, 몸에 분홍·보라 빛이 비치지 않는다 (배경·타이틀 제외)
- [ ] 바닥·그림자·반사·바닥선이 없다 (배경·타이틀 제외)
- [ ] 글자·숫자·로고·번호판이 없다 (배달 상자, 러닝 크루 티셔츠 포함)
- [ ] 주인공 4명은 빨간 모자·헬멧과 하늘색 상의다
- [ ] 유명한 영화·게임 캐릭터와 닮지 않았다
- [ ] 이미지 뷰어에서 작게 줄여도 누가 무엇을 하는지 보인다
- [ ] (배경) 건물은 아래 55% 안, 맨 아래 8%는 평평한 초록 한 가지 색, 가운데(25~50%)는 낮고 단순하다
- [ ] (타이틀) 위쪽 40%는 하늘과 먼 도시뿐, 맨 아래 16%는 빈 길이다

어긋나면 그 항목 한 줄만 프롬프트 끝에 덧붙여 다시 생성하는 편이 효과적입니다.
예) `The person is on the left and the dog is on the right in both frames.`

## 9. 받은 뒤 제가 할 일

- 그림을 가공해 앱(`res/drawable-nodpi`)과 웹(`web/assets/...`)의 지금 그림을 **같은 파일 이름으로** 바꿉니다. 3D용 가공(크림색 테두리 대신 분홍 기운 걷어 내기, 부드러운 가장자리)으로 `make-sprites.cjs`·`make-backdrops.cjs`·`make-title-icon.cjs`를 고칩니다.
- 장애물 그림 크기(`drawHalfWidth`)를 새 그림 비율에 맞춰 앱·웹 같이 고칩니다. 충돌 범위는 그대로라 난이도는 바뀌지 않습니다.
- 캐릭터 선택 화면에 앞모습을 넣습니다(앱·웹).
- 길과 가로등의 계단 같은 가장자리를 매끈하게 그리도록 렌더링 코드를 고칩니다(앱·웹). 눈 피로 기준(깜빡임 없음)은 지킵니다.
- 스토어 스크린샷·피처 그래픽·스토어 문구의 "레트로 픽셀아트" 표현을 새 스타일에 맞춰 바꿉니다.
