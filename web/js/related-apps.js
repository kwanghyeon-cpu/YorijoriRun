// KH Company's other apps, for the game-over link and the "함께 쓰면 좋은 앱" section under the leaderboard.
// The list is a shared file (https://khcompany.app/related-apps.json, kept in the
// kwanghyeon-cpu.github.io repo). It is fetched at most once a day; the copy below is used offline or when
// the fetch fails. Mirrors game/RelatedApps.kt. To refresh the copy, paste the current file over it.

const RELATED_APPS_SELF = 'yorijorirun';
const RELATED_APPS_URL = 'https://khcompany.app/related-apps.json';
const RELATED_APPS_KEY = 'yorijori_run_related_apps';
const RELATED_APPS_DAY_MS = 24 * 60 * 60 * 1000;
const RELATED_APPS_FALLBACK = {
  "version": 1,
  "updated": "2026-12-10",
  "about": "KH Company 앱끼리 서로 소개하기 위한 목록. 앱과 웹은 이 파일을 읽어 '함께 쓰면 좋은 앱'을 보여 준다. 관리: kwanghyeon-cpu.github.io 저장소.",
  "developerPage": "https://play.google.com/store/apps/dev?id=5023880941396464177",
  "portfolio": "https://khcompany.app/",
  "groups": [
    {
      "id": "racing",
      "title": "레이싱 게임",
      "apps": [
        "lanedash",
        "yorijorirun"
      ]
    },
    {
      "id": "ip",
      "title": "IP 비즈니스",
      "apps": [
        "ipscout",
        "ipspark"
      ]
    },
    {
      "id": "temple",
      "title": "불교·사찰",
      "apps": [
        "sutra",
        "jeolttara"
      ]
    },
    {
      "id": "family",
      "title": "가족의 기록",
      "apps": [
        "naite",
        "jaramalbum",
        "onepagelife"
      ]
    },
    {
      "id": "birthday",
      "title": "날짜·운세",
      "apps": [
        "birthdaytwin",
        "trifortune",
        "dreamtarot"
      ]
    },
    {
      "id": "walk",
      "title": "걷기·지도",
      "apps": [
        "footprintmap",
        "jeolttara"
      ]
    },
    {
      "id": "fun",
      "title": "직장인·관계 유머",
      "apps": [
        "hanmadi",
        "survivalkit",
        "uselessdamoa",
        "miyong",
        "wheretomeet"
      ]
    },
    {
      "id": "journal",
      "title": "기록 습관",
      "apps": [
        "fivelines",
        "onepagelife"
      ]
    },
    {
      "id": "relation",
      "title": "직장인·관계",
      "apps": [
        "geonneo",
        "gyeongjo"
      ]
    }
  ],
  "apps": {
    "lanedash": {
      "name": "Lane Dash",
      "tagline": "레트로 픽셀아트 도시를 달리며 전 세계 랭킹에 도전해요.",
      "name_en": "Lane Dash",
      "tagline_en": "Dodge traffic through retro pixel cities and race for the worldwide top 10.",
      "package": "com.khcompany.lanedash",
      "public": true,
      "web": "https://khcompany.app/LaneDash/web/",
      "icon": "https://khcompany.app/icons/lanedash.png"
    },
    "yorijorirun": {
      "name": "요리조리 런",
      "tagline": "도시 산책로를 좌우로 요리조리 달리며 자전거와 강아지를 피해요.",
      "name_en": "Yorijori Run",
      "tagline_en": "Dodge bikes and dogs as you weave down a city trail.",
      "package": "com.khcompany.yorijorirun",
      "public": true,
      "web": "https://khcompany.app/YorijoriRun/web/",
      "icon": "https://khcompany.app/icons/yorijorirun.png"
    },
    "ipscout": {
      "name": "IP Scout",
      "tagline": "급상승 원작 IP와 콜라보·굿즈·공시 딜을 매일 아침 한눈에 정리해 줘요.",
      "package": "com.khcompany.ipscout",
      "public": true,
      "web": "https://ipscout-753254765631.asia-northeast3.run.app/",
      "icon": "https://khcompany.app/icons/ipscout.png"
    },
    "ipspark": {
      "name": "IP Spark",
      "tagline": "IP Scout가 찾은 IP로 부가사업 아이디어 카드와 기획서를 만들어 줘요.",
      "package": "com.khcompany.ipspark",
      "public": false,
      "web": "https://ip-spark-848458054369.asia-northeast3.run.app/",
      "icon": "https://khcompany.app/icons/ipspark.png"
    },
    "sutra": {
      "name": "경전함",
      "tagline": "반야심경·천수경·금강경 등 25가지 경전을 읽고, 듣고, 사경해요.",
      "name_en": "Sutra Box",
      "tagline_en": "Read, chant and trace 25 Buddhist sutras, from the Heart Sutra to the Dhammapada.",
      "package": "com.khcompany.sutra",
      "public": true,
      "web": "https://khcompany.app/gyeongjeonham/",
      "icon": "https://khcompany.app/icons/sutra.png"
    },
    "jeolttara": {
      "name": "절따라",
      "tagline": "전국 사찰 1,004곳과 절로 이어지는 걷기 코스를 사진·소개 글과 함께 보여 줘요.",
      "name_en": "Jeolttara",
      "tagline_en": "1,004 Korean temples and the walks that lead to them, with distance and time.",
      "package": "com.khcompany.templetrail",
      "public": true,
      "web": "https://khcompany.app/jeolttara-web/",
      "icon": "https://khcompany.app/icons/jeolttara.png"
    },
    "naite": {
      "name": "나이테",
      "tagline": "생신마다 가족이 함께 한 편씩, 사진·영상편지·부모님 이야기로 생신 영상을 만들어요.",
      "package": "com.khcompany.naite",
      "public": false,
      "web": null,
      "icon": "https://khcompany.app/icons/naite.png"
    },
    "jaramalbum": {
      "name": "아이연대기",
      "tagline": "갤러리 사진을 생후 개월별로 정리해 아기 성장 앨범으로 만들어 줘요.",
      "package": "com.khcompany.jaramalbum",
      "public": false,
      "web": null,
      "icon": "https://khcompany.app/icons/jaramalbum.png"
    },
    "onepagelife": {
      "name": "인생 한 장",
      "tagline": "한 칸에 한 주씩, 질문에 답하며 내 인생을 한 장에 모아 봐요.",
      "package": "com.khcompany.onepagelife",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/icons/onepagelife.png"
    },
    "birthdaytwin": {
      "name": "날짜도감",
      "tagline": "같은 날 태어난 사람과 그날 일어난 일을 도감처럼 모아 보여 줘요.",
      "name_en": "DateBook",
      "tagline_en": "Who was born on your birthday, what happened that day, and the weather.",
      "package": "com.khcompany.birthdaytwin",
      "public": true,
      "web": "https://khcompany.app/datebook/",
      "icon": "https://khcompany.app/icons/birthdaytwin.png"
    },
    "trifortune": {
      "name": "교집합 운세",
      "tagline": "점성술·자미두수·사주가 공통으로 가리키는 이야기만 골라 풀이해 줘요.",
      "name_en": "TriFortune",
      "tagline_en": "Astrology, Zi Wei Dou Shu and BaZi read together, focused on where all 3 agree.",
      "package": "com.khcompany.trifortune",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/icons/trifortune.png"
    },
    "footprintmap": {
      "name": "발자국지도",
      "tagline": "걸은 곳만 안개가 걷히는 지도로 우리 동네 탐험률을 보여 줘요.",
      "name_en": "Footprint Map",
      "tagline_en": "Fog clears only where you walk, so you can see how much of your town you've explored.",
      "package": "com.khcompany.fogmap",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/icons/footprintmap.png"
    },
    "hanmadi": {
      "name": "오늘의 한마디",
      "tagline": "퇴근·월급날 D-day와 직장인 응원 한마디를 홈 화면 위젯으로 보여 줘요.",
      "package": "com.khcompany.hanmadi",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/icons/hanmadi.png"
    },
    "survivalkit": {
      "name": "생존키트",
      "tagline": "아내·팀장님·애인에게 쓸 그럴듯한 변명과 핑계를 AI가 써 주고 생존 확률까지 계산해 줘요.",
      "name_en": "K-Excuse",
      "tagline_en": "Korean-style AI excuses with approval stamps, apology letters and survival odds.",
      "package": "com.khcompany.survivalkit",
      "public": true,
      "web": "https://survivalkit-f00fa.web.app/",
      "icon": "https://khcompany.app/icons/survivalkit.png"
    },
    "uselessdamoa": {
      "name": "쓸모없음 다모아",
      "tagline": "돌 키우기처럼 쓸모없지만 자꾸 열게 되는 기능 10가지를 모았어요.",
      "name_en": "Useless Collection",
      "tagline_en": "Pet a rock or press a button that does nothing: 10 useless things in one app.",
      "package": "com.khcompany.uselessdamoa",
      "public": true,
      "web": "https://khcompany.app/uselessdamoa/",
      "icon": "https://khcompany.app/icons/uselessdamoa.png"
    },
    "miyong": {
      "name": "그만 삐지고 화해하기",
      "tagline": "싸우고 서먹할 때 사과 문구부터 화해 미션까지 함께 챙겨 줘요.",
      "package": "com.khcompany.miyong",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/miyong-icon.png"
    },
    "fivelines": {
      "name": "30자기록",
      "tagline": "하루 30자와 사진 한 장으로 인증샷 일기를 남기고, 사진을 AI 스타일로 바꿔 봐요.",
      "name_en": "THIRTY LOG",
      "tagline_en": "One line and one photo a day, turned into a card and restyled with AI.",
      "package": "com.khcompany.fivelines",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/icons/fivelines.png"
    },
    "bookfinder": {
      "name": "책길",
      "tagline": "읽고 싶은 책의 도서관 대출 가능 여부와 서점 가격을 한 번에 알려 줘요.",
      "package": "com.khcompany.bookfinder",
      "public": true,
      "web": null,
      "icon": "https://khcompany.app/icons/bookfinder.png"
    },
    "geonneo": {
      "name": "건너건너",
      "tagline": "연락처만 허용하면 누가 누구와 아는 사이인지 인맥 지도로 그려 줘요.",
      "name_en": "Geonneo",
      "tagline_en": "Allow contacts and see who knows whom on a relationship map.",
      "package": "com.khcompany.geonneo",
      "public": false,
      "web": null,
      "icon": "https://khcompany.app/icons/geonneo.png"
    },
    "gyeongjo": {
      "name": "경조사 장부",
      "tagline": "축의금·조의금, 누구에게 얼마 받고 보냈는지 바로 찾아 주는 경조사 기록장이에요.",
      "package": "com.khcompany.gyeongjo",
      "public": false,
      "web": null,
      "icon": "https://khcompany.app/icons/gyeongjo.png"
    },
    "dreamtarot": {
      "name": "꿈결 타로",
      "tagline": "타로 카드를 뽑거나 간밤의 꿈을 적으면 AI가 다정하게 풀이해 줘요.",
      "name_en": "Dream Tarot",
      "tagline_en": "Draw tarot cards and explore your dreams with warm, easy-to-read AI readings.",
      "package": "com.khcompany.dreamtarot",
      "public": false,
      "web": null,
      "icon": "https://khcompany.app/icons/dreamtarot.png"
    },
    "wheretomeet": {
      "name": "어디서볼까",
      "tagline": "인원·예산·룸 조건으로 모임 장소를 찾고, 다녀온 곳은 내 평가로 기억해요.",
      "package": "com.khcompany.wheretomeet",
      "public": false,
      "web": null,
      "icon": "https://khcompany.app/icons/wheretomeet.png"
    }
  },
  "rules": {
    "show": "같은 묶음 안의 다른 앱만 보여 준다(자기 자신 제외). 묶음이 없는 앱은 portfolio 링크 하나만 보여 준다.",
    "link": "public이 true면 Play 스토어(market://details?id=package, 안 되면 https://play.google.com/store/apps/details?id=package). 설치돼 있으면 그 앱을 바로 연다. public이 false면 web이 있을 때만 web으로, 둘 다 없으면 카드에서 뺀다.",
    "cache": "하루에 한 번만 다시 받고, 실패하면 앱에 넣어 둔 기본 사본을 쓴다.",
    "english": "name_en·tagline_en은 영어판이 있는 앱에만 있다. 영어 화면에서는 name_en과 tagline_en이 둘 다 있는 앱만 보여 주고, 나머지는 뺀다. 없어도 앱은 그대로 동작한다."
  }
};

/** The other apps in any group selfId belongs to, without repeats, keeping only ones with somewhere to go. */
function relatedSiblings(catalog, selfId = RELATED_APPS_SELF) {
  const ids = [];
  for (const group of catalog.groups || []) {
    if (!(group.apps || []).includes(selfId)) continue;
    for (const id of group.apps) if (id !== selfId && !ids.includes(id)) ids.push(id);
  }
  return ids
    .map((id) => Object.assign({ id }, (catalog.apps || {})[id]))
    .filter((app) => app.name && relatedHref(app));
}

/** On the web: a public app's Play page, else its web version, else nothing. */
function relatedHref(app) {
  if (app.public && app.package) return 'https://play.google.com/store/apps/details?id=' + encodeURIComponent(app.package);
  return app.web || null;
}

/** Resolves to the catalog: today's saved copy, else a fresh download, else the last copy, else the built-in one. */
async function loadRelatedApps() {
  let saved = null;
  try { saved = JSON.parse(localStorage.getItem(RELATED_APPS_KEY) || 'null'); } catch (e) { saved = null; }
  if (saved && saved.catalog && Date.now() - saved.at < RELATED_APPS_DAY_MS) return saved.catalog;
  try {
    const res = await fetch(RELATED_APPS_URL, { cache: 'no-cache' });
    if (!res.ok) throw new Error('HTTP ' + res.status);
    const catalog = await res.json();
    try { localStorage.setItem(RELATED_APPS_KEY, JSON.stringify({ at: Date.now(), catalog })); } catch (e) { /* private mode */ }
    return catalog;
  } catch (e) {
    // Try again in an hour rather than on every visit.
    const catalog = (saved && saved.catalog) || RELATED_APPS_FALLBACK;
    try { localStorage.setItem(RELATED_APPS_KEY, JSON.stringify({ at: Date.now() - RELATED_APPS_DAY_MS + 3600000, catalog })); } catch (e2) { /* ignore */ }
    return catalog;
  }
}

function relatedLink(app, className, inner) {
  const a = document.createElement('a');
  a.className = className;
  a.href = relatedHref(app);
  a.target = '_blank';
  a.rel = 'noopener';
  a.innerHTML = inner;
  return a;
}

/** One quiet line to the first sibling game on the game-over card (no popup, no reward). */
/**
 * An app's name or tagline in the page language: Korean uses the list's own text; English uses
 * name_en / tagline_en, else the plain name and no tagline (better none than one the reader can't read).
 */
function relatedText(app, field) {
  if (I18N_LANG === 'ko') return app[field] || '';
  return app[field + '_en'] || (field === 'name' ? app.name : '');
}

async function renderRelatedGameLink(container) {
  const app = relatedSiblings(await loadRelatedApps())[0];
  container.innerHTML = '';
  if (!app) return;
  const link = relatedLink(app, 'related-game-link', iconSvg('flagCheckered') + '<span></span>');
  link.querySelector('span').textContent = t('related_try', relatedText(app, 'name'));
  container.appendChild(link);
}

/** The "함께 쓰면 좋은 앱" section: icon, name and one-line pitch per sibling app. */
async function renderRelatedAppsSection(container) {
  const apps = relatedSiblings(await loadRelatedApps());
  container.innerHTML = '';
  container.classList.toggle('hidden', apps.length === 0);
  if (apps.length === 0) return;
  const title = document.createElement('p');
  title.className = 'related-title';
  title.textContent = t('related_title');
  container.appendChild(title);
  for (const app of apps) {
    const row = relatedLink(app, 'related-row',
      '<span class="related-icon"></span><span class="related-text"><b></b><small></small></span>' + iconSvg('openExternal'));
    if (app.icon) {
      const img = document.createElement('img');
      img.src = app.icon;
      img.alt = '';
      img.loading = 'lazy';
      img.onerror = () => { img.replaceWith(document.createRange().createContextualFragment(iconSvg('flagCheckered'))); };
      row.querySelector('.related-icon').appendChild(img);
    } else {
      row.querySelector('.related-icon').innerHTML = iconSvg('flagCheckered');
    }
    row.querySelector('b').textContent = relatedText(app, 'name');
    row.querySelector('small').textContent = relatedText(app, 'tagline');
    container.appendChild(row);
  }
}
