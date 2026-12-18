// App shell: screen navigation, asset preloading, select-screen previews, and the game loop.

// ---------- APP FRAME SIZING ----------
// The whole app (every screen, not just gameplay) lives inside a fixed-aspect portrait "device"
// frame instead of stretching edge-to-edge across the browser window — see #app-frame in
// style.css. It fills as much of the browser window as it can while keeping FRAME_ASPECT,
// letterboxing rather than stretching when the window's own ratio differs.
applyI18n();

const appFrame = document.getElementById('app-frame');

const FRAME_ASPECT = 9 / 16;

function resizeAppFrame() {
  const availW = window.innerWidth;
  const availH = window.innerHeight;
  let w = availW;
  let h = w / FRAME_ASPECT;
  if (h > availH) {
    h = availH;
    w = h * FRAME_ASPECT;
  }
  w = Math.round(w);
  h = Math.round(h);
  appFrame.style.width = w + 'px';
  appFrame.style.height = h + 'px';
  const canvas = document.getElementById('game-canvas');
  canvas.width = w;
  canvas.height = h;
}
window.addEventListener('resize', resizeAppFrame);
resizeAppFrame();

const HIGH_SCORE_KEY = 'yorijori_run_highway_high_score';

// The last city and character, so after the first run PLAY starts right away (mirrors KEY_CITY /
// KEY_CAR in GameSessionViewModel.kt).
const CITY_KEY = 'yorijori_run_last_city';
const CAR_KEY = 'yorijori_run_last_car';
const savedCity = CITIES.find(c => c.id === localStorage.getItem(CITY_KEY));
const savedCar = CARS.find(c => c.id === localStorage.getItem(CAR_KEY));

const state = {
  selectedCityId: (savedCity || CITIES[0]).id,
  selectedCarId: (savedCar || CARS[0]).id,
  hasSavedRide: localStorage.getItem(CITY_KEY) !== null && localStorage.getItem(CAR_KEY) !== null,
  highScore: Number(localStorage.getItem(HIGH_SCORE_KEY) || 0),
  // Today's challenge while one is being played (fixed city, character and dice), else null.
  daily: null,
};

// The city and character of the current run: the daily challenge's, or the ones picked on the select screens.
function currentCityId() { return state.daily ? state.daily.cityId : state.selectedCityId; }
function currentRideId() { return state.daily ? state.daily.rideId : state.selectedCarId; }

// ---------- DAILY CHALLENGE ----------
// Best score in today's challenge on this device; mirrors KEY_DAILY_DAY / KEY_DAILY_BEST in GameSessionViewModel.kt.
const DAILY_DAY_KEY = 'yorijori_run_daily_day';
const DAILY_BEST_KEY = 'yorijori_run_daily_best';
function todaysChallenge() { return dailyChallenge(utcDayKey(Date.now())); }
function dailyBest(dayKey) {
  return localStorage.getItem(DAILY_DAY_KEY) === dayKey ? Number(localStorage.getItem(DAILY_BEST_KEY) || 0) : 0;
}

// The current run's server id (leaderboard.js startRun); weekly and daily boards need it.
let currentRunId = null;
let runStartPromise = Promise.resolve(null);
function registerRun() {
  currentRunId = null;
  const ride = currentRideId();
  const day = state.daily ? state.daily.dayKey : null;
  const promise = startRun(ride, day);
  runStartPromise = promise;
  promise.then((id) => { if (runStartPromise === promise) currentRunId = id; });
}

// First-run tutorial (mirrors FirstRunTutorial in GameUi.kt).
const TUTORIAL_KEY = 'yorijori_run_tutorial_seen';

// Bump this whenever an asset file is replaced in place (same filename, new pixels) — the
// dev server sends no cache-control headers, so browsers otherwise keep serving stale
// bytes for a path they've already fetched, same issue as the JS/CSS ?v= busters.
const ASSET_VERSION = 6; // bump whenever a sprite, backdrop or other image under web/assets changes

const images = {};
function preloadImage(path) {
  if (images[path]) return images[path];
  const img = new Image();
  img.src = path + '?v=' + ASSET_VERSION;
  images[path] = img;
  return img;
}
[
  ...CITIES.map(c => c.sprite),
  ...CARS.map(c => c.rearSprite),
  ...CARS.filter(c => c.frontSprite).map(c => c.frontSprite), // character card front views
  ...Object.values(TRAFFIC_KINDS).map(k => k.sprite),
  ...Object.values(SPRITE_FRAME_B), // second animation frames (sprite-frames.js)
].forEach(preloadImage);

const audio = new AudioManager();

// ---------- VIBRATION ----------
// Short buzzes on crashes / pickups where the browser supports it (mostly Android Chrome);
// mirrors HapticsManager.kt. Silently does nothing elsewhere.
const VIBRATION_KEY = 'yorijori_run_vibration';
let vibrationEnabled = localStorage.getItem(VIBRATION_KEY) !== 'off';
const VIBRATION_MS = { CRASH: 220, FUEL_EMPTY: 120, NEAR_MISS: 25, COIN: 25, POWERUP: 25, SHIELD_HIT: 25 };

function vibrateFor(event) {
  const ms = VIBRATION_MS[event];
  if (!vibrationEnabled || !ms || !navigator.vibrate) return;
  navigator.vibrate(ms);
}

// Share links — keep in sync with GameUi.kt.
const WEB_PLAY_URL = 'https://khcompany.app/YorijoriRun/web/';
/** Opens straight into today's challenge (see the boot code at the bottom); the daily share text links here. */
const DAILY_PLAY_URL = WEB_PLAY_URL + '?daily=1';
const STORE_URL = 'https://play.google.com/store/apps/details?id=com.khcompany.yorijorirun';

// Completed runs today (resets at local midnight), shown on the game-over card.
const PLAYS_DAY_KEY = 'yorijori_run_plays_day';
const PLAYS_TODAY_KEY = 'yorijori_run_plays_today';

function todayKey() {
  const d = new Date();
  return `${d.getFullYear()}${String(d.getMonth() + 1).padStart(2, '0')}${String(d.getDate()).padStart(2, '0')}`;
}

function recordPlayAndGetToday() {
  const today = todayKey();
  const count = (localStorage.getItem(PLAYS_DAY_KEY) === today ? Number(localStorage.getItem(PLAYS_TODAY_KEY) || 0) : 0) + 1;
  localStorage.setItem(PLAYS_DAY_KEY, today);
  localStorage.setItem(PLAYS_TODAY_KEY, String(count));
  return count;
}

function showScreen(id) {
  document.querySelectorAll('.screen').forEach(el => el.classList.remove('active'));
  document.getElementById(id).classList.add('active');
}

// Best normal run per character (each one has its strengths, so each keeps a record); mirrors rideBests
// in GameSessionViewModel.kt. Runs from before this existed aren't split by character.
const RIDE_BESTS_KEY = 'yorijori_run_ride_bests';
function loadRideBests() {
  try {
    return JSON.parse(localStorage.getItem(RIDE_BESTS_KEY) || '{}') || {};
  } catch (e) {
    return {};
  }
}
let rideBests = loadRideBests();
function rideBest(rideId) { return Number(rideBests[rideId] || 0); }

// Best normal run this week (the weekly board's UTC week), for the "my rank" line.
const WEEK_KEY = 'yorijori_run_week';
const WEEK_BEST_KEY = 'yorijori_run_week_best';
function weeklyBest() {
  return localStorage.getItem(WEEK_KEY) === utcWeekKey(Date.now()) ? Number(localStorage.getItem(WEEK_BEST_KEY) || 0) : 0;
}

/** The player's best on a board on this device (0 = none); mirrors GameSessionViewModel.myBest. */
function myBestOn(board) {
  if (board.kind === 'WEEKLY') return board.key === utcWeekKey(Date.now()) ? weeklyBest() : 0;
  if (board.kind === 'DAILY') return dailyBest(board.key);
  return state.highScore;
}

function reportScore(score) {
  if (state.daily) {
    if (score > dailyBest(state.daily.dayKey)) {
      localStorage.setItem(DAILY_DAY_KEY, state.daily.dayKey);
      localStorage.setItem(DAILY_BEST_KEY, String(score));
    }
    return;
  }
  const ride = currentRideId();
  if (score > rideBest(ride)) {
    rideBests = { ...rideBests, [ride]: score };
    localStorage.setItem(RIDE_BESTS_KEY, JSON.stringify(rideBests));
  }
  if (score > weeklyBest()) {
    localStorage.setItem(WEEK_KEY, utcWeekKey(Date.now()));
    localStorage.setItem(WEEK_BEST_KEY, String(score));
  }
  if (score > state.highScore) {
    state.highScore = score;
    localStorage.setItem(HIGH_SCORE_KEY, String(score));
  }
}

// ---------- SOUND SETTINGS ----------
const settingsPanel = document.getElementById('settings-panel');
const bgmVolumeInput = document.getElementById('bgm-volume');
const sfxVolumeInput = document.getElementById('sfx-volume');
const bgmVolumeValue = document.getElementById('bgm-volume-value');
const sfxVolumeValue = document.getElementById('sfx-volume-value');

const vibrationToggle = document.getElementById('vibration-toggle');

function syncSettingsUI() {
  bgmVolumeInput.value = Math.round(audio.bgmVolume * 100);
  sfxVolumeInput.value = Math.round(audio.sfxVolume * 100);
  bgmVolumeValue.textContent = bgmVolumeInput.value;
  sfxVolumeValue.textContent = sfxVolumeInput.value;
  vibrationToggle.checked = vibrationEnabled;
}

vibrationToggle.addEventListener('change', () => {
  vibrationEnabled = vibrationToggle.checked;
  localStorage.setItem(VIBRATION_KEY, vibrationEnabled ? 'on' : 'off');
  if (vibrationEnabled && navigator.vibrate) navigator.vibrate(30);
});

document.getElementById('btn-settings').addEventListener('click', () => {
  audio.unlock();
  syncSettingsUI();
  settingsPanel.classList.remove('hidden');
});
document.getElementById('btn-settings-close').addEventListener('click', () => {
  settingsPanel.classList.add('hidden');
});

bgmVolumeInput.addEventListener('input', () => {
  audio.setBgmVolume(Number(bgmVolumeInput.value) / 100);
  bgmVolumeValue.textContent = bgmVolumeInput.value;
});
sfxVolumeInput.addEventListener('input', () => {
  audio.setSfxVolume(Number(sfxVolumeInput.value) / 100);
  sfxVolumeValue.textContent = sfxVolumeInput.value;
  audio.play('LANE_CHANGE'); // immediate preview so the change is audible
});

// ---------- TODAY'S GOAL AND STREAK (rules in goals.js, same as DailyGoals.kt) ----------
const GOAL_STATE_KEY = 'yorijori_run_goals';

function loadGoalState() {
  try {
    return { ...EMPTY_DAILY, ...JSON.parse(localStorage.getItem(GOAL_STATE_KEY) || '{}') };
  } catch (e) {
    return { ...EMPTY_DAILY };
  }
}
let goalState = loadGoalState();

/** Fills a goal line: "Today's goal: score 2000 in one run  320/2000", or "Today's goal complete!". */
function renderGoalLine(el, view, justDone) {
  const icon = document.createElement('span');
  icon.dataset.icon = view.done ? 'checkCircle' : 'flag';
  const text = document.createElement('span');
  text.textContent = view.done
    ? t('goal_done')
    : `${t('daily_goal', t('goal_' + view.goal.kind.toLowerCase(), view.goal.target))}  ${Math.min(view.progress, view.goal.target)}/${view.goal.target}`;
  el.replaceChildren(icon, text);
  hydrateIcons(el);
  el.classList.toggle('just-done', !!justDone);
}

function refreshHomeGoal() {
  const view = dailyView(goalState, localEpochDay());
  renderGoalLine(document.getElementById('home-goal'), view, false);
  const streakEl = document.getElementById('home-streak');
  if (view.streak >= 2) {
    streakEl.innerHTML = '<span data-icon="flame"></span>';
    streakEl.append(t('streak_days', view.streak));
    hydrateIcons(streakEl);
  } else {
    streakEl.replaceChildren();
  }
}

/** Call at every game over, after the run is counted for today. */
function recordGoalRun(playsToday) {
  const today = localEpochDay();
  const r = recordDailyRun(goalState, today, {
    score: engine.score,
    seconds: Math.floor(engine.elapsedSeconds),
    nearMisses: engine.nearMissCount,
    fuel: engine.fuelCollected,
    playsToday,
  });
  goalState = r.state;
  localStorage.setItem(GOAL_STATE_KEY, JSON.stringify(goalState));
  renderGoalLine(document.getElementById('gameover-goal'), dailyView(goalState, today), r.justDone);
}

// ---------- HOME ----------
function refreshHomeBest() {
  refreshHomeGoal();
  document.getElementById('home-best').textContent = state.highScore > 0 ? `BEST  ${state.highScore}` : '';
  const savedBest = state.hasSavedRide ? rideBest(state.selectedCarId) : 0;
  document.getElementById('home-ride-best').textContent =
    savedBest > 0 ? t('home_ride_best', t('ride_' + state.selectedCarId), savedBest) : '';
  const today = todaysChallenge();
  const best = dailyBest(today.dayKey);
  document.getElementById('daily-detail').textContent =
    `${t('city_' + today.cityId)} · ${t('ride_' + today.rideId)}` + (best > 0 ? '  ·  ' + t('daily_best', best) : '');
  document.getElementById('btn-change-ride').classList.toggle('hidden', !state.hasSavedRide);
}

// First time: pick a city and character. After that PLAY starts with the saved ones.
document.getElementById('btn-play').addEventListener('click', () => {
  audio.unlock();
  state.daily = null;
  if (state.hasSavedRide) startGame(); else showScreen('screen-city');
});

document.getElementById('btn-change-ride').addEventListener('click', () => {
  audio.unlock();
  state.daily = null;
  buildCityGrid();
  buildCarGrid();
  showScreen('screen-city');
});

document.getElementById('btn-daily').addEventListener('click', () => {
  audio.unlock();
  state.daily = todaysChallenge();
  startGame();
});

// ---------- CITY / CHARACTER SELECT ----------
// The pick cards are a radio group for keyboards and screen readers: Tab reaches the chosen card,
// arrows move the choice, Enter / Space picks the focused card (same as Lane Dash).
function makeRadio(card, checked) {
  card.setAttribute('role', 'radio');
  card.setAttribute('aria-checked', String(checked));
  card.tabIndex = checked ? 0 : -1;
  card.addEventListener('keydown', (e) => {
    if (e.key === 'Enter' || e.key === ' ') {
      e.preventDefault();
      card.click();
      return;
    }
    const step = { ArrowRight: 1, ArrowDown: 1, ArrowLeft: -1, ArrowUp: -1 }[e.key];
    if (!step) return;
    e.preventDefault();
    const cards = [...card.parentElement.children];
    cards[(cards.indexOf(card) + step + cards.length) % cards.length].click();
  });
}

function focusSelected(gridId) {
  const el = document.querySelector('#' + gridId + ' [aria-checked="true"]');
  if (el) el.focus();
}

function buildCityGrid() {
  const grid = document.getElementById('city-grid');
  grid.innerHTML = '';
  for (const city of CITIES) {
    const card = document.createElement('div');
    card.className = 'pick-card' + (city.id === state.selectedCityId ? ' selected' : '');
    makeRadio(card, city.id === state.selectedCityId);
    card.innerHTML = `
      <div class="thumb"><canvas width="300" height="231"></canvas></div>
      <p class="name">${t('city_' + city.id)}</p>
      ${I18N_LANG === 'ko' ? `<p class="name-en">${city.nameEn}</p>` : ''}
    `;
    card.addEventListener('click', () => {
      state.selectedCityId = city.id;
      buildCityGrid();
      focusSelected('city-grid');
    });
    grid.appendChild(card);

    const canvas = card.querySelector('canvas');
    const draw = () => {
      const ctx = canvas.getContext('2d');
      const w = canvas.width, h = canvas.height;
      const horizonY = h * 0.82;
      ctx.clearRect(0, 0, w, h);
      const drew = drawCitySkylineSprite(ctx, images[city.sprite], w, horizonY, 0, 1);
      if (!drew) {
        const grad = ctx.createLinearGradient(0, 0, 0, horizonY);
        grad.addColorStop(0, city.skyTop);
        grad.addColorStop(1, city.skyBottom);
        ctx.fillStyle = grad;
        ctx.fillRect(0, 0, w, horizonY);
      }
      ctx.fillStyle = city.roadColor;
      ctx.fillRect(0, horizonY, w, h - horizonY);
    };
    draw();
    images[city.sprite].addEventListener('load', draw, { once: true });
  }
}

document.getElementById('btn-city-next').addEventListener('click', () => {
  showScreen('screen-car');
});

// ---------- CAR SELECT ----------
/** One 1..5 stat as a label and five pips (the character screen; mirrors StatRow in CarSelectScreen.kt). */
function statRow(label, value) {
  let pips = '';
  for (let i = 0; i < 5; i++) pips += `<i class="${i < value ? 'on' : ''}"></i>`;
  return `<div class="stat" role="img" aria-label="${t('stat_value_desc', label, value)}"><span aria-hidden="true">${label}</span><span class="pips" aria-hidden="true">${pips}</span></div>`;
}

function buildCarGrid() {
  const grid = document.getElementById('car-grid');
  grid.innerHTML = '';
  for (const car of CARS) {
    const card = document.createElement('div');
    card.className = 'pick-card' + (car.id === state.selectedCarId ? ' selected' : '');
    makeRadio(card, car.id === state.selectedCarId);
    card.innerHTML = `
      <div class="thumb"><canvas width="300" height="231"></canvas></div>
      <p class="name">${t('ride_' + car.id)}</p>
      ${I18N_LANG === 'ko' ? `<p class="name-en">${car.nameEn}</p>` : ''}
      <div class="stats">${statRow(t('stat_speed'), car.stats.speed)}${statRow(t('stat_agility'), car.stats.agility)}${statRow(t('stat_stamina'), car.stats.stamina)}</div>
      <p class="trait plus">+ ${t('ride_' + car.id + '_strength')}</p>
      <p class="trait minus">− ${t('ride_' + car.id + '_weakness')}</p>
      ${rideBest(car.id) > 0 ? `<p class="ride-best">${t('ride_best', rideBest(car.id))}</p>` : ''}
    `;
    card.addEventListener('click', () => {
      state.selectedCarId = car.id;
      buildCarGrid();
      focusSelected('car-grid');
    });
    grid.appendChild(card);

    const canvas = card.querySelector('canvas');
    const cardSprite = car.frontSprite || car.rearSprite;
    const draw = () => {
      const ctx = canvas.getContext('2d');
      const w = canvas.width, h = canvas.height;
      ctx.clearRect(0, 0, w, h);
      // The rear view (or a front view where there is one), bottom-anchored, scaled to fit the card.
      drawFittedSprite(ctx, images[cardSprite], w / 2, h * 0.46, w * 0.8, h * 0.92);
    };
    draw();
    images[cardSprite].addEventListener('load', draw, { once: true });
  }
}

document.getElementById('btn-car-start').addEventListener('click', () => {
  localStorage.setItem(CITY_KEY, state.selectedCityId);
  localStorage.setItem(CAR_KEY, state.selectedCarId);
  state.hasSavedRide = true;
  startGame();
});

// ---------- GAME ----------
const canvas = document.getElementById('game-canvas');
const ctx = canvas.getContext('2d');
let engine = null;
let lastFrameTime = 0;
let rafId = null;
let lastNearMissCount = 0;
let lateToastShown = false;

function startGame() {
  document.querySelector('.controls-hint').style.opacity = '';
  showScreen('screen-game');
  document.getElementById('gameover-overlay').classList.add('hidden');
  document.getElementById('pause-overlay').classList.add('hidden');

  engine = new HighwayEngine((event) => {
    audio.play(event);
    vibrateFor(event);
  });
  audio.startBgm();
  if (!localStorage.getItem(TUTORIAL_KEY)) {
    // First run ever: the road waits behind the tutorial card until the player starts.
    document.getElementById('tutorial-overlay').classList.remove('hidden');
    if (rafId) cancelAnimationFrame(rafId);
    drawHighwayFrame(ctx, canvas.width, canvas.height, engine, cityById(currentCityId()), carById(currentRideId()), images);
    return;
  }
  restartRun();
}

document.getElementById('btn-tutorial-start').addEventListener('click', () => {
  localStorage.setItem(TUTORIAL_KEY, '1');
  document.getElementById('tutorial-overlay').classList.add('hidden');
  restartRun();
});

function loop(now) {
  const dt = Math.min(0.05, (now - lastFrameTime) / 1000);
  lastFrameTime = now;

  if (engine.status === 'RUNNING') {
    engine.tick(dt);
    if (!engine.paused) updateFxQuality(dt, engine.elapsedSeconds);
  }

  drawHighwayFrame(ctx, canvas.width, canvas.height, engine, cityById(currentCityId()), carById(currentRideId()), images);
  updateHud();

  if (engine.status === 'GAME_OVER') {
    showGameOver();
    return; // stop the loop; overlay buttons restart it
  }
  rafId = requestAnimationFrame(loop);
}

function setPowerupChip(id, timeLeft, label) {
  const el = document.getElementById(id);
  el.classList.toggle('hidden', timeLeft <= 0);
  if (timeLeft > 0) el.querySelector('.hud-powerup-text').textContent = t(label, Math.ceil(timeLeft));
}

function showToast(text) {
  const el = document.getElementById('hud-toast');
  el.textContent = text;
  el.classList.remove('show');
  void el.offsetWidth; // restart the CSS animation if it's already mid-flight
  el.classList.add('show');
}

function updateHud() {
  document.getElementById('hud-speed-text').textContent = `${Math.round(engine.speed * KMH_PER_UNIT)} KM/H`;
  document.querySelector('.controls-hint').style.opacity = engine.elapsedSeconds < 4 ? '1' : '0';
  setPowerupChip('hud-shield', engine.shieldTimeLeft, 'shield_seconds');
  setPowerupChip('hud-magnet', engine.magnetTimeLeft, 'magnet_seconds');
  // The engine's "fuel" is the runner's stamina, shown as 체력.
  const fuelPct = Math.max(0, Math.min(100, engine.fuel));
  const fuelBar = document.getElementById('fuel-bar');
  fuelBar.style.width = fuelPct + '%';
  fuelBar.style.background = fuelPct > 50 ? '#4CAF50' : fuelPct > 20 ? '#FFC93C' : '#E63946';
  if (engine.nearMissCount > lastNearMissCount) showToast(`NEAR MISS!  +${HW.NEAR_MISS_SCORE}`);
  lastNearMissCount = engine.nearMissCount;
  if (!lateToastShown && engine.late > 0) {
    lateToastShown = true;
    showToast(t('level_up'));
  }
  document.getElementById('btn-pause').classList.toggle('hidden', engine.status !== 'RUNNING' || engine.paused);
  document.getElementById('pause-overlay').classList.toggle('hidden', !(engine.status === 'RUNNING' && engine.paused));
  document.getElementById('hud-score').textContent = `SCORE ${engine.score}`;
  document.getElementById('hud-best').textContent = `BEST ${bestToBeat()}`;
}

// Score from the run that just ended, plus what (if anything) got submitted for it — lets
// the leaderboard screen highlight the player's own new row. Mirrors lastRunScore /
// justSubmittedName in GameSessionViewModel.kt.
let lastRunScore = 0;
let justSubmittedName = null;

/** The best to beat on screen: the high score, or today's best in the daily challenge. */
function bestToBeat() { return state.daily ? dailyBest(state.daily.dayKey) : state.highScore; }

/** The boards a finished run is ranked on (mirrors boardsForCurrentRun in GameSessionViewModel.kt). */
function boardsForCurrentRun() {
  return state.daily ? [dailyBoard(state.daily.dayKey)] : [BOARD_ALL_TIME, weeklyBoard()];
}

function showGameOver() {
  lastRunScore = engine.score;
  justSubmittedName = null;
  const bestBefore = bestToBeat();
  const rideBestBefore = state.daily ? null : rideBest(currentRideId());
  reportScore(engine.score);
  // Not an overall record, but this character's best.
  document.getElementById('gameover-ride-best').textContent =
    rideBestBefore != null && engine.score > rideBestBefore && engine.score < bestBefore ? t('ride_new_best', t('ride_' + currentRideId())) : '';
  document.getElementById('gameover-daily').classList.toggle('hidden', !state.daily);
  document.getElementById('gameover-reason').textContent =
    engine.gameOverReason === 'FUEL_EMPTY' ? t('gameover_stamina') : t('gameover_bumped');
  document.getElementById('gameover-score').textContent = `SCORE ${engine.score}`;
  document.getElementById('gameover-best').textContent =
    engine.score >= bestBefore ? 'NEW BEST!' : `BEST ${bestBefore}`;
  document.getElementById('gameover-stats').textContent =
    t('gameover_stats', Math.floor(engine.elapsedSeconds), engine.nearMissCount, engine.fuelCollected);
  const playsToday = recordPlayAndGetToday();
  document.getElementById('gameover-plays').textContent = t('plays_today', playsToday);
  recordGoalRun(playsToday);
  document.getElementById('gameover-top').textContent = '';
  document.getElementById('submit-error').textContent = '';

  const qualifyBlock = document.getElementById('gameover-qualify');
  qualifyBlock.classList.add('hidden');
  document.getElementById('score-name-input').value = '';
  const submitBtn = document.getElementById('btn-submit-score');
  submitBtn.disabled = false;
  submitBtn.textContent = t('submit');

  document.getElementById('gameover-overlay').classList.remove('hidden');
  renderRelatedGameLink(document.getElementById('gameover-related'));

  checkTopTen(engine.score);
}

// Each board's TOP 10; weekly and daily entries need the run registered on the server. When no list
// could be loaded it says so with a retry instead of quietly hiding the name field
// (HighwayRankSection in HighwayScreen.kt).
function checkTopTen(score) {
  const qualifyBlock = document.getElementById('gameover-qualify');
  const topLine = document.getElementById('gameover-top');
  topLine.textContent = '';
  const boards = boardsForCurrentRun();
  Promise.all(boards.map(b => fetchTopScores(b).catch(e => { console.error('fetchTopScores failed', e); return null; })))
    .then(async tops => {
      await runStartPromise;
      if (score !== lastRunScore) return; // a retry/new run started while this was in flight
      if (score > 0 && tops.every(top => top === null)) {
        const retry = document.createElement('button');
        retry.type = 'button';
        retry.className = 'link-btn';
        retry.textContent = t('rank_offline_retry');
        retry.addEventListener('click', () => checkTopTen(score));
        topLine.appendChild(retry);
        return;
      }
      const made = boards
        .filter((b, i) => tops[i] && qualifiesForTop(tops[i], score) && (currentRunId || b.kind === 'ALL_TIME'))
        .map(b => b.kind);
      if (made.length > 0) {
        document.getElementById('qualify-text').textContent =
          t(made.includes('DAILY') ? 'daily_top10_in' : made.includes('ALL_TIME') ? 'top10_in' : 'weekly_top10_in');
        qualifyBlock.classList.remove('hidden');
        audio.play('NEW_BEST');
      } else if (tops[0]) {
        const gap = pointsToTop(tops[0], score);
        if (gap !== null) topLine.textContent = t(state.daily ? 'daily_top10_gap' : 'top10_gap', gap);
      }
    });
}

/** Plain reason for a failed network call; the raw error only goes to the console. */
function networkErrorText(e) {
  const code = e && e.code;
  if (code === 'timeout' || code === 'deadline-exceeded') return t('error_timeout');
  if (!navigator.onLine || code === 'unavailable') return t('error_offline');
  return t('error_server');
}

function withTimeout(promise, ms) {
  return new Promise((resolve, reject) => {
    const timer = setTimeout(() => reject(Object.assign(new Error('timeout'), { code: 'timeout' })), ms);
    promise.then(v => { clearTimeout(timer); resolve(v); }, e => { clearTimeout(timer); reject(e); });
  });
}

// Offline, Firestore queues the write and sends it later: a retry of the same name and score
// waits for that send instead of sending it twice (pendingSubmit in GameSessionViewModel.kt).
let pendingSubmit = null;

document.getElementById('btn-share').addEventListener('click', async () => {
  const best = Math.max(state.highScore, lastRunScore);
  const car = carById(currentRideId());
  const cityName = t('city_' + currentCityId());
  const text = state.daily
    ? t('share_text_daily', lastRunScore, cityName, DAILY_PLAY_URL, STORE_URL)
    : t('share_text', lastRunScore, cityName, best, WEB_PLAY_URL, STORE_URL);
  const label = document.getElementById('btn-share').querySelector('.btn-label');
  try {
    const result = await shareScoreCard({
      score: lastRunScore,
      cityName,
      rideName: t('ride_' + car.id),
      daily: !!state.daily,
      riderSrc: (car.frontSprite || car.rearSprite) + '?v=' + ASSET_VERSION,
      logoSrc: I18N_LANG === 'en' ? 'assets/ui/title_logo_en.png?v=1' : 'assets/ui/title_logo.png?v=1',
      sceneSrc: 'assets/ui/home_portrait.png?v=6',
    }, text);
    if (result === 'copied') {
      label.textContent = t('copied');
      setTimeout(() => { label.textContent = t('share'); }, 1500);
    }
  } catch (e) {
    console.error('share failed', e);
  }
});

document.getElementById('btn-submit-score').addEventListener('click', () => {
  const submitBtn = document.getElementById('btn-submit-score');
  const name = document.getElementById('score-name-input').value;
  const score = lastRunScore;
  const errorLine = document.getElementById('submit-error');
  submitBtn.disabled = true;
  submitBtn.textContent = t('submitting');
  errorLine.textContent = '';
  if (!pendingSubmit || pendingSubmit.name !== name || pendingSubmit.score !== score) {
    const boards = boardsForCurrentRun();
    const ride = currentRideId();
    const entry = { name, score, done: false };
    entry.promise = runStartPromise
      .then(() => submitScore(name, score, ride, currentRunId, boards))
      .finally(() => { entry.done = true; });
    entry.promise.catch(() => {});
    pendingSubmit = entry;
  }
  const attempt = pendingSubmit;
  withTimeout(attempt.promise, 12000)
    .then(() => {
      pendingSubmit = null;
      justSubmittedName = cleanScoreName(name); // highlighted even if one board refused it
      document.getElementById('gameover-overlay').classList.add('hidden');
      showLeaderboardScreen(justSubmittedName, score);
    })
    .catch(e => {
      console.error('submitScore failed', e);
      if (attempt.done && pendingSubmit === attempt) pendingSubmit = null; // really failed: send anew next time
      if (score !== lastRunScore) return;
      submitBtn.disabled = false;
      submitBtn.textContent = t('retry');
      errorLine.textContent = t('submit_failed', networkErrorText(e));
    });
});

document.getElementById('btn-view-leaderboard').addEventListener('click', () => {
  justSubmittedName = null;
  document.getElementById('gameover-overlay').classList.add('hidden');
  showLeaderboardScreen(null, lastRunScore);
});

document.getElementById('btn-retry').addEventListener('click', () => {
  document.getElementById('gameover-overlay').classList.add('hidden');
  restartRun();
});

function restartRun() {
  engine.start(currentRideId(), state.daily ? state.daily.seed : null);
  registerRun();
  lastNearMissCount = 0;
  lateToastShown = false;
  lastFrameTime = performance.now();
  if (rafId) cancelAnimationFrame(rafId);
  rafId = requestAnimationFrame(loop);
}

// ---------- PAUSE ----------
function pauseGame() {
  if (!engine || engine.status !== 'RUNNING' || engine.paused) return;
  engine.pause();
  audio.pauseBgm();
}

function resumeGame() {
  if (!engine || !engine.paused) return;
  engine.resume();
  audio.resumeBgm();
  lastFrameTime = performance.now();
}

document.getElementById('btn-pause').addEventListener('click', pauseGame);
document.getElementById('btn-resume').addEventListener('click', resumeGame);
document.getElementById('btn-pause-restart').addEventListener('click', () => {
  document.getElementById('pause-overlay').classList.add('hidden');
  audio.resumeBgm();
  restartRun();
});
document.getElementById('btn-pause-home').addEventListener('click', goHome);

// A hidden tab throttles requestAnimationFrame, so pause instead of letting the run drift.
document.addEventListener('visibilitychange', () => {
  if (document.hidden) pauseGame();
});

document.getElementById('btn-gameover-home').addEventListener('click', goHome);

function goHome() {
  audio.stopBgm();
  if (rafId) cancelAnimationFrame(rafId);
  document.getElementById('gameover-overlay').classList.add('hidden');
  document.getElementById('pause-overlay').classList.add('hidden');
  refreshHomeBest();
  showScreen('screen-home');
}

// ---------- LEADERBOARD ----------
// Three tabs (all time, this week, today's challenge); rows show the character's face. Mirrors LeaderboardScreen.kt.
let leaderboardKind = 'ALL_TIME';
let leaderboardRequest = 0;
let leaderboardHighlight = { name: null, score: null, kind: null };

function showLeaderboardScreen(highlightName, highlightScore) {
  showScreen('screen-leaderboard');
  renderRelatedAppsSection(document.getElementById('leaderboard-related'));
  const kind = state.daily ? 'DAILY' : 'ALL_TIME';
  leaderboardHighlight = { name: highlightName, score: highlightScore, kind };
  renderLeaderboard(kind);
}

function renderLeaderboard(kind) {
  leaderboardKind = kind;
  document.querySelectorAll('.board-tab').forEach(tab => tab.setAttribute('aria-selected', String(tab.dataset.board === kind)));
  const today = todaysChallenge();
  document.getElementById('leaderboard-subtitle').textContent =
    kind === 'WEEKLY' ? t('weekly_subtitle')
      : kind === 'DAILY' ? t('daily_board_subtitle', t('city_' + today.cityId), t('ride_' + today.rideId))
        : t('leaderboard_title');
  const board = kind === 'WEEKLY' ? weeklyBoard() : kind === 'DAILY' ? dailyBoard(today.dayKey) : BOARD_ALL_TIME;
  const list = document.getElementById('leaderboard-list');
  list.innerHTML = '<div class="leaderboard-status">' + t('loading') + '</div>';
  const myRankLine = document.getElementById('leaderboard-myrank');
  myRankLine.classList.add('hidden');
  const request = ++leaderboardRequest;

  fetchTopScores(board)
    .then(entries => {
      if (request !== leaderboardRequest) return; // another tab was picked meanwhile
      // Outside the TOP 10: where the player's best on this board stands ("#57 overall · top 12%").
      const best = myBestOn(board);
      if (showsMyRank(entries, best)) {
        rankOnBoard(board, best)
          .then((r) => {
            if (request !== leaderboardRequest) return;
            const percent = topPercent(r);
            myRankLine.textContent = r.capped ? t('my_rank_capped', best, RANK_COUNT_CAP.toLocaleString('en-US'))
              : percent == null ? t('my_rank_no_percent', best, r.rank) : t('my_rank', best, r.rank, percent);
            myRankLine.classList.remove('hidden');
          })
          .catch((e) => console.warn('rank count failed', e));
      }
      if (entries.length === 0) {
        list.innerHTML = '<div class="leaderboard-status">' + t('leaderboard_empty') + '</div>';
        return;
      }
      list.innerHTML = '';
      const h = leaderboardHighlight;
      entries.forEach((entry, index) => {
        const rank = index + 1;
        const row = document.createElement('div');
        const highlighted = h.kind === kind && h.name != null && entry.name === h.name && entry.score === h.score;
        row.className = 'leaderboard-row' + (highlighted ? ' highlighted' : '');
        row.innerHTML = `
          <span class="leaderboard-rank${rank <= 3 ? ' rank-' + rank : ''}">#${rank}</span>
          <span class="leaderboard-face"></span>
          <span class="leaderboard-name"></span>
          <span class="leaderboard-score"></span>
        `;
        const car = entry.ride ? CARS.find(c => c.id === entry.ride) : null;
        const face = row.querySelector('.leaderboard-face');
        if (car) {
          face.style.backgroundImage = `url('${car.frontSprite || car.rearSprite}?v=${ASSET_VERSION}')`;
          face.setAttribute('role', 'img');
          face.setAttribute('aria-label', t('ride_' + car.id));
        }
        row.querySelector('.leaderboard-name').textContent = entry.name;
        row.querySelector('.leaderboard-score').textContent = entry.score;
        list.appendChild(row);
      });
    })
    .catch(e => {
      if (request !== leaderboardRequest) return;
      console.error('fetchTopScores failed', e);
      const status = document.createElement('div');
      status.className = 'leaderboard-status';
      status.textContent = t('leaderboard_failed_title') + '\n' + networkErrorText(e);
      const retry = document.createElement('button');
      retry.type = 'button';
      retry.className = 'btn btn-secondary leaderboard-retry';
      retry.textContent = t('retry');
      retry.addEventListener('click', () => renderLeaderboard(kind));
      status.appendChild(retry);
      list.innerHTML = '';
      list.appendChild(status);
    });
}

document.querySelectorAll('.board-tab').forEach(tab => {
  tab.addEventListener('click', () => renderLeaderboard(tab.dataset.board));
});

document.getElementById('btn-leaderboard-home').addEventListener('click', () => {
  refreshHomeBest();
  showScreen('screen-home');
});

// ---------- Controls: keyboard + on-screen buttons ----------
// The on-screen buttons and the arrow / A-D keys each move one lane per press.
document.getElementById('btn-lane-left').addEventListener('click', () => engine && engine.moveLane(-1));
document.getElementById('btn-lane-right').addEventListener('click', () => engine && engine.moveLane(1));

window.addEventListener('keydown', (e) => {
  if (!engine || document.getElementById('screen-game').classList.contains('active') === false) return;
  if (e.key === 'ArrowLeft' || e.key === 'a' || e.key === 'A') {
    e.preventDefault();
    if (!e.repeat) engine.moveLane(-1);
    return;
  }
  if (e.key === 'ArrowRight' || e.key === 'd' || e.key === 'D') {
    e.preventDefault();
    if (!e.repeat) engine.moveLane(1);
    return;
  }
  if (e.key === 'p' || e.key === 'P' || e.key === 'Escape') {
    e.preventDefault();
    if (engine.paused) resumeGame(); else pauseGame();
  }
});

// ---------- Boot ----------
hydrateIcons();
refreshHomeBest();
buildCityGrid();
buildCarGrid();
syncSettingsUI();
showScreen('screen-home');

// ?daily=1 (the link in a shared daily-challenge score) opens today's challenge straight away. A page load
// is no tap, so the browser keeps the sound off until one: a first-time player gets the tutorial card
// (its start button is the tap), anyone else the pause card (resume is the tap).
if (new URLSearchParams(location.search).get('daily') === '1') {
  const params = new URLSearchParams(location.search);
  params.delete('daily');
  const query = params.toString();
  history.replaceState(null, '', location.pathname + (query ? '?' + query : '') + location.hash);
  state.daily = todaysChallenge();
  startGame();
  pauseGame();
}
