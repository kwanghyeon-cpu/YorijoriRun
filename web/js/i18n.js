// Korean and English text for the web game. Mirrors app/src/main/res/values/strings.xml (English) and
// values-ko/strings.xml (Korean); keep the three in step. The language follows the browser
// (Korean browsers get Korean, everyone else English); ?lang=ko or ?lang=en overrides it.

const I18N_LANG = (() => {
  const forced = new URLSearchParams(location.search).get('lang');
  if (forced === 'ko' || forced === 'en') return forced;
  const langs = navigator.languages && navigator.languages.length ? navigator.languages : [navigator.language || ''];
  return String(langs[0]).toLowerCase().startsWith('ko') ? 'ko' : 'en';
})();

const I18N_STRINGS = {
  ko: {
    app_name: '요리조리 런',
    home_subtitle: '도시 산책로를 요리조리 달려요',
    city_seoul: '서울', city_tokyo: '도쿄', city_newyork: '뉴욕', city_paris: '파리',
    select_city: '도시 선택',
    next_select_character: '다음: 캐릭터 선택',
    ride_jogging: '조깅', ride_bicycle: '자전거', ride_inline: '인라인', ride_kickboard: '킥보드',
    ride_jogging_strength: '좌우로 재빨라요', ride_jogging_weakness: '가장 느려요',
    ride_bicycle_strength: '가장 빨라 점수 쑥쑥', ride_bicycle_weakness: '좌우 이동이 무거워요',
    ride_inline_strength: '아슬아슬 보너스 2배', ride_inline_weakness: '체력이 빨리 줄어요',
    ride_kickboard_strength: '방어막·자석이 오래가요', ride_kickboard_weakness: '생수 회복이 적어요',
    select_character: '캐릭터 선택',
    start_game: '게임 시작',
    stat_speed: '속도', stat_agility: '몸놀림', stat_stamina: '체력',
    hud_stamina: '체력',
    shield_seconds: '방어막 {0}초',
    magnet_seconds: '자석 {0}초',
    level_up: 'LEVEL UP!  더 촘촘해져요',
    lane_left: '왼쪽 차선', lane_right: '오른쪽 차선',
    controls_hint: '← / → 키나 버튼으로 한 차선씩 이동, P 키로 일시정지',
    pause_title: '일시정지',
    resume: '계속하기',
    restart: '다시 시작',
    gameover_stamina: '체력 소진',
    gameover_bumped: '부딪혔어요',
    gameover_stats: '생존 {0}초 · 근접 회피 {1}회 · 생수 {2}병',
    plays_today: '오늘 {0}번째 판',
    leaderboard: '순위표',
    share: '공유하기',
    share_text: '🏃💨 요리조리 런 — {1}에서 {0}점! (내 최고 {2}점)\n웹에서 바로 플레이 → {3}\nGoogle Play → {4}',
    copied: '복사됨!',
    top10_gap: 'TOP 10까지 {0}점!',
    top10_in: 'TOP 10 진입!',
    name_hint: '이름 입력',
    submit: '등록하기',
    submitting: '등록 중...',
    leaderboard_title: '전체 순위',
    loading: '불러오는 중...',
    leaderboard_failed_title: '순위표를 불러오지 못했어요.',
    home_change_ride: '도시·캐릭터 바꾸기',
    stat_value_desc: '{0} {1}/5',
    submit_failed: '점수를 보내지 못했어요. {0}',
    rank_offline_retry: '연결 안 됨 · 다시 시도',
    retry: '다시 시도',
    error_offline: '인터넷 연결을 확인해 주세요.',
    error_timeout: '연결 시간이 초과됐어요. 다시 시도해 주세요.',
    error_server: '일시적인 오류예요. 잠시 후 다시 시도해 주세요.',
    leaderboard_empty: '아직 기록이 없어요.\n첫 번째 기록을 남겨보세요!',
    go_home: '홈으로',
    sound_settings: '사운드 설정',
    bgm: '배경음악',
    sfx: '효과음',
    vibration: '진동',
    mobile_only: '모바일 브라우저에서만 동작',
    close: '닫기',
    related_title: '함께 쓰면 좋은 앱',
    related_try: '{0}도 달려 보기',
    daily_challenge: '오늘의 도전',
    daily_best: '오늘 최고 {0}점',
    daily_goal: '오늘의 목표: {0}',
    goal_score: '한 판에 {0}점', goal_survive: '{0}초 버티기', goal_near_miss: '한 판에 아슬아슬 {0}번',
    goal_fuel: '한 판에 생수 {0}개', goal_plays: '{0}판 달리기',
    goal_done: '오늘의 목표 달성!',
    streak_days: '{0}일 연속 출석',
    daily_board_subtitle: '오늘은 모두 같은 길: {0} · {1}. 매일 오전 9시(한국 시간)에 바뀌어요.',
    tab_all_time: '전체',
    tab_weekly: '이번 주',
    weekly_subtitle: '매주 월요일 오전 9시(한국 시간)에 새로 시작해요.',
    my_rank: '내 최고 {0}점 · 전체 {1}위 · 상위 {2}%',
    my_rank_capped: '내 최고 {0}점 · {1}위 밖',
    ride_best: '최고 {0}점', home_ride_best: '{0} 최고 {1}점', ride_new_best: '{0} 신기록!',
    weekly_top10_in: '이번 주 TOP 10 진입!',
    daily_top10_in: '오늘의 도전 TOP 10 진입!',
    daily_top10_gap: '오늘의 도전 TOP 10까지 {0}점!',
    share_text_daily: '🏃💨 요리조리 런 오늘의 도전({1}) — {0}점! 오늘은 모두 같은 길을 달려요. 이길 수 있나요?\n웹에서 같은 길 바로 도전 → {2}\nGoogle Play → {3}',
    share_card_footer: 'Google Play와 웹에서 무료로 플레이',
    tutorial_title: '이렇게 달려요',
    tutorial_move: '← → 키나 양옆 버튼으로 한 차선씩 옮겨요',
    tutorial_stamina: '체력이 계속 줄어요. 생수를 챙기세요',
    tutorial_near: '아슬아슬하게 비켜 가면 보너스 점수!',
    tutorial_items: '방어막은 부딪혀도 괜찮고, 자석은 생수를 끌어와요',
    tutorial_start: '알겠어요, 출발!',
  },
  en: {
    app_name: 'Yorijori Run',
    home_subtitle: 'Dodge your way along city trails',
    city_seoul: 'Seoul', city_tokyo: 'Tokyo', city_newyork: 'New York', city_paris: 'Paris',
    select_city: 'Choose a City',
    next_select_character: 'Next: Choose a Character',
    ride_jogging: 'Jogging', ride_bicycle: 'Bicycle', ride_inline: 'Inline Skates', ride_kickboard: 'Kickboard',
    ride_jogging_strength: 'Quick side steps', ride_jogging_weakness: 'Slowest of all',
    ride_bicycle_strength: 'Fastest, scores pile up', ride_bicycle_weakness: 'Heavy side steps',
    ride_inline_strength: '2× near-miss bonus', ride_inline_weakness: 'Stamina drains fast',
    ride_kickboard_strength: 'Shield & magnet last longer', ride_kickboard_weakness: 'Water restores less',
    select_character: 'Choose a Character',
    start_game: 'Start Game',
    stat_speed: 'Speed', stat_agility: 'Agility', stat_stamina: 'Stamina',
    hud_stamina: 'Stamina',
    shield_seconds: 'Shield {0}s',
    magnet_seconds: 'Magnet {0}s',
    level_up: 'LEVEL UP!  More crowded ahead',
    lane_left: 'Move left', lane_right: 'Move right',
    controls_hint: '← / → keys or the buttons move one lane, P pauses',
    pause_title: 'Paused',
    resume: 'Resume',
    restart: 'Restart',
    gameover_stamina: 'Out of stamina',
    gameover_bumped: 'Bumped!',
    gameover_stats: 'Survived {0}s · Near misses {1} · Water {2}',
    plays_today: 'Run #{0} today',
    leaderboard: 'Leaderboard',
    share: 'Share',
    share_text: '🏃💨 Yorijori Run — {0} points in {1}! (My best: {2})\nPlay on the web → {3}\nGoogle Play → {4}',
    copied: 'Copied!',
    top10_gap: '{0} more points to the TOP 10!',
    top10_in: 'You made the TOP 10!',
    name_hint: 'Your name',
    submit: 'Submit',
    submitting: 'Submitting...',
    leaderboard_title: 'Global Ranking',
    loading: 'Loading…',
    leaderboard_failed_title: "Couldn't load the leaderboard.",
    home_change_ride: 'Change city & character',
    stat_value_desc: '{0} {1} of 5',
    submit_failed: "Couldn't send your score. {0}",
    rank_offline_retry: 'Not connected · Retry',
    retry: 'Retry',
    error_offline: 'Please check your internet connection.',
    error_timeout: 'The connection timed out. Please try again.',
    error_server: 'Something went wrong. Please try again in a moment.',
    leaderboard_empty: 'No scores yet.\nBe the first!',
    go_home: 'Home',
    sound_settings: 'Sound settings',
    bgm: 'Music',
    sfx: 'Sound effects',
    vibration: 'Vibration',
    mobile_only: 'Mobile browsers only',
    close: 'Close',
    related_title: 'More apps you might like',
    related_try: 'Also try {0}',
    daily_challenge: 'Daily Challenge',
    daily_best: "Today's best {0}",
    daily_goal: "Today's goal: {0}",
    goal_score: 'score {0} in one run', goal_survive: 'last {0} seconds', goal_near_miss: '{0} near misses in one run',
    goal_fuel: '{0} water bottles in one run', goal_plays: 'play {0} runs',
    goal_done: "Today's goal complete!",
    streak_days: '{0} days in a row',
    daily_board_subtitle: 'Same road for everyone today: {0} · {1}. New one every day at 00:00 UTC.',
    tab_all_time: 'All time',
    tab_weekly: 'This week',
    weekly_subtitle: 'Starts over every Monday at 00:00 UTC.',
    my_rank: 'Your best {0} · #{1} overall · top {2}%',
    my_rank_capped: 'Your best {0} · outside the top {1}',
    ride_best: 'Best {0}', home_ride_best: '{0} best {1}', ride_new_best: 'New {0} best!',
    weekly_top10_in: "You made this week's TOP 10!",
    daily_top10_in: "TOP 10 in today's challenge!",
    daily_top10_gap: "{0} more points to today's TOP 10!",
    share_text_daily: '🏃💨 Yorijori Run Daily Challenge ({1}) — {0} points! Everyone runs the same road today. Can you beat me?\nRun the same road on the web → {2}\nGoogle Play → {3}',
    share_card_footer: 'Free on Google Play and the web',
    tutorial_title: 'How to play',
    tutorial_move: '← / → keys or the side buttons move one lane',
    tutorial_stamina: 'Stamina keeps dropping: grab water bottles',
    tutorial_near: 'Pass close by for a near-miss bonus',
    tutorial_items: 'A shield lets you bump through, a magnet pulls in water',
    tutorial_start: "Got it, let's run!",
  },
};

/** The text for `key` in the current language, with {0}, {1}… filled from `args`. */
function t(key, ...args) {
  const s = I18N_STRINGS[I18N_LANG][key] ?? I18N_STRINGS.ko[key] ?? key;
  return s.replace(/\{(\d+)\}/g, (m, i) => (args[i] !== undefined ? String(args[i]) : m));
}

/**
 * Fills the page's fixed text: data-i18n sets the text, data-i18n-attr="attr:key;attr:key" sets
 * attributes (placeholder, aria-label, alt). The Korean text written in index.html stays as the fallback.
 */
function applyI18n(root = document) {
  document.documentElement.lang = I18N_LANG;
  document.title = t('app_name');
  root.querySelectorAll('[data-i18n]').forEach((el) => { el.textContent = t(el.dataset.i18n); });
  root.querySelectorAll('[data-i18n-attr]').forEach((el) => {
    for (const pair of el.dataset.i18nAttr.split(';')) {
      const [attr, key] = pair.split(':');
      if (attr && key) el.setAttribute(attr.trim(), t(key.trim()));
    }
  });
  if (I18N_LANG === 'en') {
    root.querySelectorAll('img[data-src-en]').forEach((img) => { img.src = img.dataset.srcEn; });
  }
}
