// Run with: node --test web/test/highway.test.mjs
// Mirrors app/src/test/.../highway/HighwayTest.kt and HighwayBalanceTest.kt. Pure simulation:
// time only advances through tick(dt), and the random source is seeded.
import { test, beforeEach } from 'node:test';
import assert from 'node:assert/strict';
import vm from 'node:vm';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const jsDir = path.join(path.dirname(fileURLToPath(import.meta.url)), '..', 'js');

function loadApi() {
  // daily.js first: the engine's seeded runs use its seededRandom.
  const src = fs.readFileSync(path.join(jsDir, 'daily.js'), 'utf8') + '\n' + fs.readFileSync(path.join(jsDir, 'highway-engine.js'), 'utf8');
  const ctx = vm.createContext({ Math, console });
  vm.runInContext(
    src + '\n;globalThis.__api = { utcDayKey, utcWeekKey, fnv1a, seededRandom, dailyChallenge, HighwayEngine, RoadStrips, HW, TRAFFIC_KINDS, HW_PLAYER_DZ, HW_LANE_CENTERS, HW_LANE_SPACING, HW_HORIZON_FRACTION, curveAt, requiredGapSeconds, skylineScroll, tForDz, dzForT, roadHalfWidth, fadeForDz, patternBlur, HW_BLUR_START_HZ, HW_PLAYER_T, HW_DRAW_DISTANCE, HW_FADE_DISTANCE, HW_BEND_MAX_SLOPE };',
    ctx,
  );
  return ctx.__api;
}

const { utcDayKey, utcWeekKey, fnv1a, seededRandom, dailyChallenge, HighwayEngine, RoadStrips, HW, TRAFFIC_KINDS, HW_PLAYER_DZ, HW_LANE_CENTERS, HW_LANE_SPACING, HW_HORIZON_FRACTION, curveAt, requiredGapSeconds, skylineScroll, tForDz, dzForT, roadHalfWidth, fadeForDz, patternBlur, HW_BLUR_START_HZ, HW_PLAYER_T, HW_DRAW_DISTANCE, HW_FADE_DISTANCE, HW_BEND_MAX_SLOPE } = loadApi();

/** The lanes an obstacle blocks (a two-lane pothole sits on the line between two lanes). */
function lanesOf(c) {
  const near = (x) => HW_LANE_CENTERS.reduce((b, v, i) => (Math.abs(v - x) < Math.abs(HW_LANE_CENTERS[b] - x) ? i : b), 0);
  return (c.kind.laneSpan || 1) === 1 ? [near(c.lx)] : [near(c.lx - HW_LANE_SPACING / 2), near(c.lx + HW_LANE_SPACING / 2)];
}
const laneGap = (a, b) => Math.min(...lanesOf(a).flatMap((x) => lanesOf(b).map((y) => Math.abs(x - y))));

/** Small seeded PRNG so every run is reproducible. */
function mulberry32(seed) {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6D2B79F5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

// ---------- road ----------
const W = 1080, H = 2220, ROW = 12;
const horizon = H * HW_HORIZON_FRACTION;
function strips(cameraZ = 100) {
  const s = new RoadStrips();
  s.compute(cameraZ, W, horizon, H, ROW, 4);
  return s;
}

test('strips run from the bottom edge up to the horizon and shrink with distance', () => {
  const s = strips();
  assert.ok(s.count > 50);
  assert.equal(s.yBottom[0], H);
  assert.ok(s.yTop[s.count - 1] > horizon);
  for (let i = 1; i < s.count; i++) {
    assert.ok(s.yBottom[i] < s.yBottom[i - 1], 'rows go up the screen');
    assert.ok(s.halfWidth[i] < s.halfWidth[i - 1], 'road narrows with distance');
    assert.ok(s.dz[i] > s.dz[i - 1], 'depth grows');
  }
});

test('the projection is its own inverse and puts the car where it belongs', () => {
  assert.ok(Math.abs(tForDz(HW_PLAYER_DZ) - HW_PLAYER_T) < 1e-4);
  for (const dz of [1.3, 3, 9, 30, 60]) assert.ok(Math.abs(dzForT(tForDz(dz)) - dz) < 1e-3);
  const s = strips();
  for (let i = 0; i < s.count; i++) assert.ok(Math.abs(dzForT(tForDz(s.dz[i])) - s.dz[i]) < 1e-2);
});

test('the game keeps getting harder after the ramp at one steady speed: tighter gaps, fuel and standing obstacles', () => {
  const eng = new HighwayEngine(() => {}, mulberry32(3));
  eng.start();
  let earlyTop = 0, lateTop = 0;
  for (let tick = 0; tick < 300 * 20; tick++) { // 300 s ghost run: no obstacles in the way, kept fueled
    eng.traffic.length = 0;
    eng.items.length = 0;
    if (eng.fuel < 50) eng.items.push({ id: -1, lx: eng.playerX, z: eng.z + HW_PLAYER_DZ + eng.speed * 0.05, type: 'FUEL' });
    eng.tick(0.05);
    if (tick === 60 * 20) earlyTop = eng.speed;
    lateTop = Math.max(lateTop, eng.speed);
  }
  assert.ok(Math.abs(eng.late - 1) < 1e-4, 'late is full 155 s in');
  assert.equal(earlyTop, HW.CRUISE_SPEED, 'cruising at 60 s');
  assert.equal(lateTop, HW.CRUISE_SPEED, 'and never faster');
  assert.ok(requiredGapSeconds(1, 1, 1) < requiredGapSeconds(1, 1, 0), 'late gaps are tighter');
});

test('the road visibly fills up minute by minute', () => {
  // Lanes blocked per second (a pothole counts twice) in three windows of a shielded ghost run.
  const windows = [[15, 30], [45, 60], [90, 105]];
  const blocked = windows.map(() => 0);
  for (let seed = 1; seed <= 6; seed++) {
    const e = new HighwayEngine(() => {}, mulberry32(seed));
    e.start();
    const seen = new Set();
    for (let tick = 0; tick < 20 * 105; tick++) {
      if (e.shieldTimeLeft < 1) e.items.push({ id: -2, lx: e.playerX, z: e.z + HW_PLAYER_DZ + e.speed * 0.05, type: 'SHIELD' });
      if (e.fuel < 50) e.items.push({ id: -1, lx: e.playerX, z: e.z + HW_PLAYER_DZ + e.speed * 0.05, type: 'FUEL' });
      e.tick(0.05);
      for (const c of e.traffic) {
        if (seen.has(c.id)) continue;
        seen.add(c.id);
        windows.forEach(([a, b], i) => { if (e.elapsedSeconds >= a && e.elapsedSeconds < b) blocked[i] += c.kind.laneSpan || 1; });
      }
    }
  }
  const rate = blocked.map((n, i) => n / 6 / (windows[i][1] - windows[i][0]));
  console.log('DENSITY lanes blocked/s ' + rate.map((r) => r.toFixed(2)).join(' -> '));
  assert.ok(rate[1] > rate[0] * 1.15, 'denser at 1 min than at 20 s');
  assert.ok(rate[2] > rate[1] * 1.4, 'much denser at 1.5 min than at 1 min');
});

test('late in the run: more standing obstacles, and gates that always leave a lane open', () => {
  let gates = 0, earlyStatic = 0, earlyTotal = 0, lateStatic = 0, lateTotal = 0;
  for (let seed = 1; seed <= 8; seed++) {
    const e = new HighwayEngine(() => {}, mulberry32(seed));
    e.start();
    const seen = new Set();
    for (let tick = 0; tick < 20 * 330; tick++) { // 330 s ghost run: shielded and fueled
      if (e.shieldTimeLeft < 1) e.items.push({ id: -2, lx: e.playerX, z: e.z + HW_PLAYER_DZ + e.speed * 0.05, type: 'SHIELD' });
      if (e.fuel < 50) e.items.push({ id: -1, lx: e.playerX, z: e.z + HW_PLAYER_DZ + e.speed * 0.05, type: 'FUEL' });
      e.tick(0.05);
      const fresh = e.traffic.filter((c) => c.z - e.z > HW_DRAW_DISTANCE - 5 && !seen.has(seed * 100000 + c.id));
      fresh.forEach((c) => seen.add(seed * 100000 + c.id));
      const early = e.elapsedSeconds < 60, late = e.elapsedSeconds > 280;
      for (const c of fresh) {
        if (early) { earlyTotal++; if (c.speed === 0) earlyStatic++; }
        if (late) { lateTotal++; if (c.speed === 0) lateStatic++; }
      }
      const row = new Set(fresh.filter((c) => c.speed === 0).flatMap(lanesOf));
      if (late && row.size >= 3) {
        gates++;
        assert.ok(row.size < HW_LANE_CENTERS.length, 'a gate always leaves a lane open');
      }
    }
  }
  const earlyShare = earlyStatic / earlyTotal, lateShare = lateStatic / lateTotal;
  console.log('LATE static share early=' + earlyShare.toFixed(2) + ' late=' + lateShare.toFixed(2) + ', gates=' + gates);
  assert.ok(lateShare > earlyShare + 0.2, 'standing obstacles are a bigger share late');
  assert.ok(gates > 5, 'gates show up late: ' + gates);
});

test('the road nearly fills the screen at the car and keeps a width at the horizon', () => {
  const atCar = roadHalfWidth(HW_PLAYER_T, W) * 2 / W;
  assert.ok(atCar >= 0.92 && atCar <= 1.02, 'spans ' + atCar + ' of the width at the car');
  const atHorizon = roadHalfWidth(0, W) * 2 / W;
  assert.ok(atHorizon >= 0.25 && atHorizon <= 0.5, 'is ' + atHorizon + ' of the width at the horizon, not a point');
});

test('an approaching car moves smoothly down the screen', () => {
  // At 60 fps and a closing speed of 24 u/s no frame may jump a car more than a few percent of the road height.
  let dz = HW_DRAW_DISTANCE, worst = 0;
  while (dz > HW_PLAYER_DZ) {
    const next = Math.max(HW_PLAYER_DZ, dz - 24 / 60);
    worst = Math.max(worst, tForDz(next) - tForDz(dz));
    dz -= 24 / 60;
  }
  assert.ok(worst < 0.07, 'worst frame moves a car ' + worst + ' of the road height');
});

test('road patterns blend only when they would flicker', () => {
  assert.equal(patternBlur(5 * 6, 6), 0); // 5 Hz: crisp
  assert.equal(patternBlur(12 * 6, 6), 1); // 12 Hz: fully blended
  const mid = patternBlur(8.5 * 6, 6);
  assert.ok(mid > 0.4 && mid < 0.6);
  // The renderer's light+dark band cycle is 6 units (HW_STRIPE_LENGTH 3): even the fastest ride's steady
  // speed keeps the bands under the flicker range, so they stay crisp all run.
  const e = new HighwayEngine(() => {}, mulberry32(1));
  e.start('bicycle');
  assert.ok(e.speed / 6 < HW_BLUR_START_HZ, 'bands pass ' + e.speed / 6 + ' times a second');
});

test('things fade in over the last stretch before the draw distance', () => {
  assert.ok(Math.abs(fadeForDz(HW_DRAW_DISTANCE)) < 1e-4);
  assert.ok(Math.abs(fadeForDz(HW_DRAW_DISTANCE - HW_FADE_DISTANCE) - 1) < 1e-4);
  assert.equal(fadeForDz(5), 1);
  const half = fadeForDz(HW_DRAW_DISTANCE - HW_FADE_DISTANCE / 2);
  assert.ok(half > 0.4 && half < 0.6);
});

test('centerXAt interpolates between strips', () => {
  const s = strips(130);
  const mid = s.yBottom[5] - ROW / 2;
  assert.ok(Math.abs(s.centerXAt(mid, H, ROW) - s.centerX[5]) < 0.01);
  assert.ok(Math.abs(s.centerXAt(mid - ROW / 2, H, ROW) - (s.centerX[5] + s.centerX[6]) / 2) < 0.01);
});

test('the bottom of the road stays fixed whatever the bend', () => {
  let widest = 0;
  for (let z = 0; z < 3000; z += 7) {
    const s = strips(z);
    assert.ok(Math.abs(s.centerX[0] - W / 2) < 0.001, 'bottom strip centered at z=' + z);
    widest = Math.max(widest, Math.abs(s.centerX[s.count - 1] - W / 2));
  }
  assert.ok(widest > 40, 'the bend still shows at the far end: ' + widest);
});

test('the far end of a curve never lies flat', () => {
  for (let z = 0; z < 4000; z += 5) {
    const s = strips(z);
    for (let i = 1; i < s.count; i++) {
      assert.ok(Math.abs(s.centerX[i] - s.centerX[i - 1]) <= HW_BEND_MAX_SLOPE * ROW + 1e-3, 'z=' + z + ' strip ' + i);
    }
  }
});

test('indexForY maps rows to strips and clamps', () => {
  const s = strips();
  assert.equal(s.indexForY(H, H, ROW), 0);
  assert.equal(s.indexForY(0, H, ROW), s.count - 1);
  assert.equal(s.indexForY(H - 30, H, ROW), 2);
});

test('the skyline leans against the bend and never drifts far', () => {
  let right = false, left = false, widest = 0;
  for (let z = 0; z < 4000; z += 5) {
    const s = strips(z);
    const scroll = skylineScroll(s, W);
    const farOffset = s.farCenterX - W / 2;
    if (Math.abs(farOffset) > 40) assert.equal(scroll > 0, farOffset > 0, 'scrolls the way the road bends at z=' + z);
    if (scroll > 10) right = true;
    if (scroll < -10) left = true;
    widest = Math.max(widest, Math.abs(scroll));
  }
  assert.ok(right && left, 'road bending right pushes the skyline left, and the other way round');
  assert.ok(widest < W * 0.08, 'stays a slight shift: ' + widest + ' px of ' + W);
});

test('curvature stays gentle', () => {
  for (let z = 0; z < 2000; z += 3) assert.ok(Math.abs(curveAt(z)) < 0.02);
});

// ---------- engine ----------
let engine;
let sfx;
let nextId;

beforeEach(() => {
  sfx = [];
  nextId = 500;
  engine = new HighwayEngine((e) => sfx.push(e), mulberry32(7));
  engine.start();
});

function addTraffic(lx, relativeZ, speed = 8, kind = TRAFFIC_KINDS.SEDAN) {
  const car = { id: nextId++, lx, z: engine.z + HW_PLAYER_DZ + relativeZ, speed, kind, passed: false };
  engine.traffic.push(car);
  return car;
}

function addItem(type, lx, relativeZ) {
  const item = { id: nextId++, lx, z: engine.z + HW_PLAYER_DZ + relativeZ, type };
  engine.items.push(item);
  return item;
}

/** Runs the road with a "ghost" player: nothing can end the run (fuel is kept full and a crash is undone). */
function ghostRun(seed, seconds, onTick) {
  const e = new HighwayEngine(() => {}, mulberry32(seed));
  e.start();
  for (let i = 0; i < seconds * 60; i++) {
    if (e.status !== 'RUNNING') { e.status = 'RUNNING'; e.gameOverReason = null; }
    e.fuel = HW.MAX_FUEL;
    e.tick(1 / 60);
    onTick(e, i / 60);
  }
}

function tickUntilPassed(car) {
  let guard = 0;
  while (!car.passed && engine.status === 'RUNNING' && guard++ < 400) engine.tick(0.016);
}

test('starts running forward at the cruising speed', () => {
  assert.equal(engine.status, 'RUNNING');
  for (let i = 0; i < 20; i++) engine.tick(0.05);
  assert.ok(engine.z > 0);
  assert.equal(engine.speed, HW.CRUISE_SPEED);
});

test('colliding with traffic in your lane ends the run', () => {
  addTraffic(engine.playerX, 0);
  engine.tick(0.016);
  assert.equal(engine.status, 'GAME_OVER');
  assert.deepEqual(sfx, ['CRASH']);
});

test('traffic in another lane is harmless', () => {
  addTraffic(0.8, 0);
  engine.tick(0.016);
  assert.equal(engine.status, 'RUNNING');
});

test('pause freezes the simulation', () => {
  engine.tick(0.05);
  const z = engine.z;
  engine.pause();
  engine.tick(0.05);
  assert.equal(engine.z, z);
  engine.resume();
  engine.tick(0.05);
  assert.ok(engine.z > z);
});

test('traffic spawns ahead and is removed once behind', () => {
  for (let i = 0; i < 40; i++) engine.tick(0.05);
  assert.ok(engine.traffic.length > 0);
  engine.traffic.length = 0;
  addTraffic(0.8, -HW.REMOVE_BEHIND - 1);
  engine.tick(0.016);
  assert.ok(engine.traffic.every((c) => c.lx !== 0.8));
});

test('restart resets the run', () => {
  for (let i = 0; i < 10; i++) engine.tick(0.05);
  engine.start();
  assert.equal(engine.z, 0);
  assert.equal(engine.traffic.length, 0);
  assert.equal(engine.score, 0);
});

test('passing close to a car earns a near-miss bonus', () => {
  const car = addTraffic(0.3, 1); // not touching (0.275), but inside the near-miss margin
  tickUntilPassed(car);
  assert.equal(engine.status, 'RUNNING');
  assert.equal(engine.score, Math.floor(engine.z * HW.SCORE_PER_UNIT) + HW.NEAR_MISS_SCORE);
  assert.equal(engine.nearMissCount, 1);
  assert.ok(sfx.includes('NEAR_MISS'));
});

test('passing far from a car earns nothing extra', () => {
  const car = addTraffic(0.95, 1);
  tickUntilPassed(car);
  assert.equal(engine.score, Math.floor(engine.z * HW.SCORE_PER_UNIT));
  assert.equal(engine.nearMissCount, 0);
});

test('a near miss flashes briefly then fades', () => {
  tickUntilPassed(addTraffic(0.3, 1));
  assert.ok(Math.abs(engine.nearMissFlash - HW.NEAR_MISS_FLASH_SECONDS) < 0.05);
  for (let i = 0; i < 70; i++) { engine.traffic.length = 0; engine.tick(0.016); }
  assert.equal(engine.nearMissFlash, 0);
});

test('starts in the middle lane of five', () => {
  assert.equal(HW_LANE_CENTERS.length, 5);
  assert.equal(engine.laneIndex, 2);
  assert.ok(Math.abs(engine.playerX) < 1e-4);
});

test('the car leans into a move, then settles', () => {
  assert.equal(engine.steerLean, 0);
  engine.moveLane(1);
  engine.tick(0.016);
  assert.ok(engine.steerLean > 0.3);
  for (let i = 0; i < 60; i++) engine.tick(0.016);
  assert.ok(Math.abs(engine.steerLean) < 0.05);
  engine.moveLane(-1);
  engine.tick(0.016);
  assert.ok(engine.steerLean < -0.3);
});

test('a tap glides to the next lane fast enough to dodge, and settles on its center', () => {
  engine.moveLane(1);
  assert.equal(engine.laneIndex, 3);
  let seconds = 0;
  while (engine.playerX < HW_LANE_CENTERS[3] - 0.04 && seconds < 2) { engine.tick(0.016); seconds += 0.016; }
  assert.ok(seconds < 0.3, 'a lane takes ' + seconds + 's');
  for (let i = 0; i < 60; i++) engine.tick(0.016);
  assert.ok(Math.abs(engine.playerX - HW_LANE_CENTERS[3]) < 0.02);
});

test('taps stack up to cross several lanes, and stop at the road edges', () => {
  engine.moveLane(1); engine.moveLane(1);
  assert.equal(engine.laneIndex, 4);
  for (let i = 0; i < 10; i++) engine.moveLane(1);
  assert.equal(engine.laneIndex, HW_LANE_CENTERS.length - 1);
  for (let i = 0; i < 10; i++) engine.moveLane(-1);
  assert.equal(engine.laneIndex, 0);
});

test('moves are ignored while paused', () => {
  engine.pause();
  engine.moveLane(1);
  assert.equal(engine.laneIndex, 2);
});

test('road bends push the car but it stays in its lane', () => {
  let widest = 0;
  for (let i = 0; i < 20 * 60; i++) {
    engine.traffic.length = 0;
    engine.items.length = 0;
    engine.fuel = HW.MAX_FUEL;
    engine.tick(1 / 60);
    widest = Math.max(widest, Math.abs(engine.playerX - HW_LANE_CENTERS[engine.laneIndex]));
  }
  assert.ok(widest > 0.005 && widest < HW_LANE_SPACING / 2, 'pushed ' + widest + ' off the lane center');
});

test('traffic is spawned fairly: never a wall nobody could dodge', () => {
  const seen = new Set();
  for (let step = 0; step < 6000; step++) { // 100 s at 60 fps, steering nothing
    engine.traffic = engine.traffic.filter((c) => c.z >= engine.z + HW_PLAYER_DZ - 1);
    engine.tick(1 / 60);
    if (engine.status !== 'RUNNING') engine.start();
    const difficulty = Math.min(1, Math.max(0, engine.elapsedSeconds / HW.RAMP_SECONDS));
    const passIn = (c) => (c.z - engine.z - HW_PLAYER_DZ) / Math.max(1, engine.speed - c.speed);
    for (const fresh of engine.traffic.filter((c) => !seen.has(c.id))) {
      seen.add(fresh.id);
      for (const other of engine.traffic) {
        if (other === fresh || other.id > fresh.id || other.passed) continue;
        const needed = requiredGapSeconds(laneGap(fresh, other), difficulty);
        assert.ok(Math.abs(passIn(fresh) - passIn(other)) >= needed - 0.05, `cars ${other.id}/${fresh.id} pass too close together`);
      }
    }
  }
  assert.ok(seen.size > 20);
});

test('a pothole spans two lanes: it blocks both, and only those two', () => {
  const e = new HighwayEngine(() => {}, mulberry32(9));
  e.start();
  const lx = (HW_LANE_CENTERS[1] + HW_LANE_CENTERS[2]) / 2;
  for (const [lane, hit] of [[0, false], [1, true], [2, true], [3, false]]) {
    e.start();
    e.laneIndex = lane;
    e.playerX = HW_LANE_CENTERS[lane];
    e.traffic = [{ id: 1, lx, z: e.z + HW_PLAYER_DZ + 0.2, speed: 0, kind: TRAFFIC_KINDS.BARRIER, passed: false }];
    e.items = [];
    e.tick(1 / 60);
    assert.equal(e.status === 'GAME_OVER', hit, 'lane ' + lane);
  }
  assert.equal(TRAFFIC_KINDS.BARRIER.laneSpan, 2);
  assert.ok(TRAFFIC_KINDS.BARRIER.drawHalfWidth > HW_LANE_SPACING * 0.9, 'drawn about two lanes wide');
});

test('five lanes, and every car fits its lane', () => {
  assert.equal(HW_LANE_CENTERS.length, 5);
  assert.ok(HW.PLAYER_HALF_WIDTH + HW.OBSTACLE_HALF_WIDTH < HW_LANE_SPACING, 'an adjacent-lane obstacle never touches');
  assert.ok(HW.PLAYER_DRAW_MAX_WIDTH < HW_LANE_SPACING, 'a drawn ride fits inside a lane');
});

test('the speed stays the same for the whole run', () => {
  for (let i = 0; i < 100 * 20; i++) { // 100 s, no obstacles
    engine.traffic.length = 0;
    engine.items.length = 0;
    engine.fuel = HW.MAX_FUEL;
    engine.tick(0.05);
  }
  assert.equal(engine.speed, HW.CRUISE_SPEED);
});

test('rides: the bicycle is fastest and the jogger slowest', () => {
  const speedOf = (ride) => { const e = new HighwayEngine(() => {}, mulberry32(1)); e.start(ride); return e.speed; };
  assert.ok(speedOf('bicycle') > speedOf('inline') && speedOf('inline') > speedOf('jogging'));
  assert.equal(speedOf('kickboard'), HW.CRUISE_SPEED);
});

test('rides: the jogger reaches the next lane sooner than the cyclist', () => {
  const timeToLane = (ride) => {
    const e = new HighwayEngine(() => {}, mulberry32(1));
    e.start(ride);
    e.moveLane(1);
    const target = HW_LANE_CENTERS[e.laneIndex];
    let t = 0;
    while (Math.abs(target - e.playerX) > 0.02 && t < 2) { e.traffic.length = 0; e.items.length = 0; e.tick(1 / 120); t += 1 / 120; }
    return t;
  };
  assert.ok(timeToLane('jogging') < timeToLane('kickboard'));
  assert.ok(timeToLane('kickboard') < timeToLane('bicycle'));
});

test('rides: inline skates double the near-miss bonus, but a pass in the next lane still is no near miss', () => {
  engine.start('inline');
  tickUntilPassed(addTraffic(0.3, 1));
  assert.equal(engine.score, Math.floor(engine.z * HW.SCORE_PER_UNIT) + 2 * HW.NEAR_MISS_SCORE);
  engine.start('inline');
  tickUntilPassed(addTraffic(HW_LANE_SPACING, 1));
  assert.equal(engine.nearMissCount, 0);
});

test('rides: stamina drains slower jogging, faster on inline skates', () => {
  const drained = (ride) => {
    const e = new HighwayEngine(() => {}, mulberry32(1));
    e.start(ride);
    for (let i = 0; i < 60; i++) { e.traffic.length = 0; e.items.length = 0; e.tick(1 / 60); }
    return HW.MAX_FUEL - e.fuel;
  };
  assert.ok(drained('jogging') < drained('bicycle') && drained('bicycle') < drained('inline'));
});

test('rides: the kickboard keeps a shield longer and refills less from a bottle', () => {
  engine.start('kickboard');
  engine.fuel = 50;
  addItem('SHIELD', engine.playerX, 0.1);
  addItem('FUEL', engine.playerX, 0.1);
  engine.tick(0.01);
  assert.ok(Math.abs(engine.shieldTimeLeft - HW.SHIELD_DURATION_SECONDS * 1.6) < 0.05);
  assert.ok(engine.fuel < 50 + HW.FUEL_REFILL_AMOUNT * 0.95);
});

test('fuel drains, and an empty tank ends the run', () => {
  for (let i = 0; i < 60 * 30 && engine.status === 'RUNNING'; i++) { engine.traffic.length = 0; engine.items.length = 0; engine.tick(1 / 60); }
  assert.equal(engine.status, 'GAME_OVER');
  assert.equal(engine.gameOverReason, 'FUEL_EMPTY');
  assert.ok(sfx.includes('FUEL_EMPTY'));
  assert.ok(sfx.includes('FUEL_LOW_WARNING'));
});

test('a fuel can refuels you and scores', () => {
  engine.fuel = 50;
  addItem('FUEL', engine.playerX, 0);
  engine.tick(0.016);
  assert.ok(engine.fuel > 50 + HW.FUEL_REFILL_AMOUNT - 1);
  assert.equal(engine.fuelCollected, 1);
  assert.equal(engine.items.length, 0);
  assert.ok(sfx.includes('COIN'));
  assert.ok(engine.score >= HW.ITEM_SCORE_BONUS);
});

test('a pickup in another lane is left alone', () => {
  engine.fuel = 50;
  addItem('FUEL', HW_LANE_CENTERS[4], 0);
  engine.tick(0.016);
  assert.equal(engine.fuelCollected, 0);
});

test('the shield lets you plow through an obstacle, and then wears off', () => {
  addItem('SHIELD', engine.playerX, 0);
  engine.tick(0.016);
  assert.ok(Math.abs(engine.shieldTimeLeft - HW.SHIELD_DURATION_SECONDS) < 0.05);
  addTraffic(engine.playerX, 0);
  engine.tick(0.016);
  assert.equal(engine.status, 'RUNNING');
  assert.equal(engine.traffic.length, 0, 'the obstacle is smashed');
  assert.ok(sfx.includes('SHIELD_HIT'));
  for (let i = 0; i < 60 * 6.2; i++) { engine.traffic.length = 0; engine.items.length = 0; engine.fuel = HW.MAX_FUEL; engine.tick(1 / 60); }
  assert.equal(engine.shieldTimeLeft, 0);
  addTraffic(engine.playerX, 0);
  engine.tick(0.016);
  assert.equal(engine.status, 'GAME_OVER');
});

test('the magnet reels fuel cans in from other lanes', () => {
  addItem('MAGNET', engine.playerX, 0);
  engine.tick(0.016);
  assert.ok(engine.magnetTimeLeft > 7.9);
  engine.fuel = 40;
  addItem('FUEL', HW_LANE_CENTERS[4], 6); // two lanes' width away and still ahead
  for (let i = 0; i < 40 && engine.fuelCollected === 0; i++) engine.tick(1 / 60);
  assert.equal(engine.fuelCollected, 1);
});

test('without the magnet that far lane stays out of reach', () => {
  engine.fuel = 40;
  addItem('FUEL', HW_LANE_CENTERS[4], 6);
  for (let i = 0; i < 60 && engine.items.length > 0; i++) engine.tick(1 / 60);
  assert.equal(engine.fuelCollected, 0);
});

test('a near miss tops up a little fuel', () => {
  engine.fuel = 50;
  const car = addTraffic(0.3, 1);
  const before = engine.fuel;
  tickUntilPassed(car);
  const drained = HW.FUEL_DRAIN_PER_SECOND * engine.elapsedSeconds;
  assert.ok(Math.abs(engine.fuel - (before - drained + HW.NEAR_MISS_FUEL)) < 0.01);
});

test('the road is as busy as the classic mode: dense obstacles from early on, with pickups mixed in', () => {
  const obstacles = {}; const pickups = {};
  const seen = new Set(); const seenItems = new Set();
  const kinds = new Set(); let staticSpeeds = 0;
  for (let seed = 1; seed <= 20; seed++) {
    ghostRun(seed, 60, (e, t) => {
      const w = Math.floor(t / 20);
      for (const c of e.traffic) {
        const key = seed + ':' + c.id;
        if (!seen.has(key)) { seen.add(key); obstacles[w] = (obstacles[w] || 0) + 1; kinds.add(c.kind.name); if (c.speed === 0) staticSpeeds++; }
      }
      for (const c of e.items) {
        const key = seed + ':' + c.id;
        if (!seenItems.has(key)) { seenItems.add(key); pickups[w] = (pickups[w] || 0) + 1; }
      }
    });
  }
  const perSecond = (w) => obstacles[w] / 20 / 20;
  console.log('DENSITY obstacles/s by 20 s block: ' + [0, 1, 2].map((w) => perSecond(w).toFixed(2)).join(', ') +
    ' | pickups/s: ' + [0, 1, 2].map((w) => (pickups[w] / 20 / 20).toFixed(2)).join(', '));
  assert.ok(perSecond(0) >= 0.85, 'first 20 s: ' + perSecond(0));
  assert.ok(perSecond(1) >= 1.15, 'second 20 s: ' + perSecond(1));
  assert.ok(perSecond(2) >= 1.25, 'third 20 s: ' + perSecond(2));
  const share = (pickups[1] + pickups[2]) / (pickups[1] + pickups[2] + obstacles[1] + obstacles[2]);
  assert.ok(share > 0.12 && share < 0.32, 'pickup share ' + share);
  assert.ok(kinds.has('CONE') && kinds.has('BARRIER'), 'cones and barriers appear');
  assert.ok(staticSpeeds > 0, 'and they stand still');
});

// ---------- balance: scripted players with different reaction times ----------
// Targets (median survival): casual (0.5 s) 20-80 s, average (0.3 s) 60-150 s, and even the
// expert (0.15 s) should usually die before 5 minutes. The bots are steadier than people.
function makeBot(eng, reaction, safeSeconds = 1.6) {
  const pending = [];
  let target = HW_LANE_CENTERS.length >> 1;
  let nextLook = 0;
  let nextTap = 0;
  const TAP_INTERVAL = 0.14; // a finger can't tap faster than about this
  const CROSSING_SECONDS_PER_LANE = 0.2;
  const timeToImpact = (lane) => {
    let best = 99;
    const playerZ = eng.z + HW_PLAYER_DZ;
    for (const car of eng.traffic) {
      if (Math.abs(car.lx - HW_LANE_CENTERS[lane]) > HW_LANE_SPACING / 2) continue;
      const gap = car.z - playerZ;
      if (gap < -1) continue;
      const closing = eng.speed - car.speed;
      const t = gap <= 0 ? 0 : closing > 0.1 ? gap / closing : 99;
      if (t < best) best = t;
    }
    return best;
  };
  const lanes = HW_LANE_CENTERS.map((_, i) => i);
  const laneClearFor = (here, lane) => {
    for (let l = Math.min(here, lane); l <= Math.max(here, lane); l++) {
      if (l !== here && !(timeToImpact(l) > Math.abs(l - here) * CROSSING_SECONDS_PER_LANE + 0.3)) return false;
    }
    return true;
  };
  /** The lane of a pickup worth steering to (fuel when running low, power-ups always), if it can be reached safely. */
  const pickupLane = (here) => {
    const playerZ = eng.z + HW_PLAYER_DZ;
    let best = null;
    for (const item of eng.items) {
      const wanted = item.type === 'FUEL' ? eng.fuel < 85 : true;
      const gap = item.z - playerZ;
      if (!wanted || gap < 0 || gap > eng.speed * 3.2) continue;
      const lane = laneIndexOfX(item.lx);
      const arrival = gap / eng.speed;
      if (Math.abs(lane - here) * CROSSING_SECONDS_PER_LANE + 0.2 > arrival) continue;
      if (!laneClearFor(here, lane) || timeToImpact(lane) < arrival + 0.5) continue;
      if (!best || arrival < best.arrival) best = { lane, arrival };
    }
    return best ? best.lane : null;
  };
  const laneIndexOfX = (x) => lanes.reduce((b, i) => (Math.abs(HW_LANE_CENTERS[i] - x) < Math.abs(HW_LANE_CENTERS[b] - x) ? i : b), 0);
  const chooseTarget = () => {
    // Judge from the lane already commanded (the car follows within ~0.15 s) so decisions don't flip mid-move.
    const here = eng.laneIndex;
    const hereTime = timeToImpact(here);
    if (hereTime >= safeSeconds) {
      const lane = pickupLane(here);
      return lane === null ? here : lane;
    }
    let best = here;
    let bestScore = hereTime;
    for (const candidate of lanes) {
      if (candidate === here) continue;
      let clear = true;
      for (let lane = Math.min(here, candidate); lane <= Math.max(here, candidate); lane++) {
        if (lane !== here && !(timeToImpact(lane) > Math.abs(lane - here) * CROSSING_SECONDS_PER_LANE + 0.3)) clear = false;
      }
      const score = timeToImpact(candidate) - Math.abs(candidate - here) * 0.2;
      if (clear && score > bestScore) { best = candidate; bestScore = score; }
    }
    return best;
  };
  return (now) => {
    if (now >= nextLook) {
      nextLook = now + 0.1;
      pending.push([now + reaction, chooseTarget()]);
    }
    while (pending.length && pending[0][0] <= now) target = pending.shift()[1];
    if (target !== eng.laneIndex && now >= nextTap) {
      eng.moveLane(target > eng.laneIndex ? 1 : -1);
      nextTap = now + TAP_INTERVAL;
    }
  };
}

function medianSurvival(reaction, runs = 120, cap = 300) {
  const seconds = [];
  const reasons = { COLLISION: 0, FUEL_EMPTY: 0, alive: 0 };
  for (let seed = 1; seed <= runs; seed++) {
    const eng = new HighwayEngine(() => {}, mulberry32(seed));
    eng.start();
    const act = makeBot(eng, reaction);
    let now = 0;
    while (eng.status === 'RUNNING' && now < cap) {
      act(now);
      eng.tick(1 / 60);
      now += 1 / 60;
    }
    seconds.push(now);
    reasons[eng.status === 'RUNNING' ? 'alive' : eng.gameOverReason]++;
  }
  seconds.sort((a, b) => a - b);
  const median = seconds[runs >> 1];
  console.log(`BALANCE reaction=${reaction} p10=${seconds[runs / 10 | 0].toFixed(0)}s p50=${median.toFixed(0)}s p90=${seconds[runs * 9 / 10 | 0].toFixed(0)}s deaths: collision=${reasons.COLLISION} fuel=${reasons.FUEL_EMPTY} alive=${reasons.alive}`);
  return median;
}

test('a slower player survives less, and nobody is immortal or doomed', () => {
  const expert = medianSurvival(0.15);
  const average = medianSurvival(0.30);
  const casual = medianSurvival(0.50);
  // The bots plan one move ahead, so the two quicker ones end up close together; only the slow one
  // clearly falls behind.
  assert.ok(casual <= average && casual < expert, 'a slow reaction survives least');
  assert.ok(casual >= 8 && casual <= 60, `casual median ${casual}s`);
  assert.ok(average >= 10 && average <= 100, `average median ${average}s`);
  assert.ok(expert >= 12 && expert < 300, `expert median ${expert}s`);
});

// ---------- Daily challenge (mirrors DailyChallengeTest.kt; the pinned values must match there) ----------

const SAMPLE_CITIES = ['seoul', 'tokyo', 'newyork', 'paris'];
const SAMPLE_RIDES = ['jogging', 'bicycle', 'inline', 'kickboard'];

test('day and week keys are UTC calendar days, weeks keyed by their Monday', () => {
  assert.equal(utcDayKey(Date.UTC(2026, 11, 15, 23, 59)), '20261215');
  assert.equal(utcWeekKey(Date.UTC(2026, 11, 15, 10)), '20261214'); // Tuesday
  assert.equal(utcWeekKey(Date.UTC(2026, 11, 14, 0)), '20261214'); // Monday itself
  assert.equal(utcWeekKey(Date.UTC(2026, 11, 13, 10)), '20261207'); // Sunday belongs to the week before
  assert.equal(utcWeekKey(Date.UTC(2027, 0, 1)), '20261228'); // across the new year
});

test('the daily pick and the seeded dice match the app', () => {
  assert.equal(fnv1a('20261215'), 2136891270);
  assert.equal(fnv1a('20270101'), -1951959464);
  const pick = dailyChallenge('20261215', SAMPLE_CITIES, SAMPLE_RIDES);
  assert.equal(pick.cityId, 'newyork');
  assert.equal(pick.rideId, 'kickboard');
  assert.equal(pick.seed, 2136891270);
  const next = dailyChallenge('20270101', SAMPLE_CITIES, SAMPLE_RIDES);
  assert.equal(next.cityId, 'seoul');
  assert.equal(next.rideId, 'inline');
  const r = seededRandom(12345);
  assert.ok(Math.abs(r() - 0.9797282677609473) < 1e-6);
  assert.ok(Math.abs(r() - 0.3067522644996643) < 1e-6);
  assert.ok(Math.abs(r() - 0.484205421525985) < 1e-6);
});

/** Plays 40 s with a fixed input pattern and returns the obstacles and pickups that appeared. */
function seededLayout(seed, base = Math.random) {
  const e = new HighwayEngine(() => {}, base);
  e.start('kickboard', seed);
  const seen = [];
  for (let i = 0; i < 40 * 60 && e.status === 'RUNNING'; i++) {
    if (i % 90 === 0) e.moveLane(i % 180 === 0 ? 1 : -1);
    e.shieldTimeLeft = 1; // keep the run going so the whole layout gets generated
    e.fuel = HW.MAX_FUEL;
    e.tick(1 / 60);
    for (const c of e.traffic) if (!seen.some((s) => s.id === c.id)) seen.push({ id: c.id, lx: c.lx, z: Math.round(c.z * 100), kind: c.kind.sprite });
  }
  return seen.map(({ lx, z, kind }) => `${kind}@${lx.toFixed(3)}:${z}`).join(' ');
}

test('a daily seed gives the same road every time, and a different day a different road', () => {
  const a = seededLayout(2136891270);
  assert.ok(a.split(' ').length > 30);
  assert.equal(seededLayout(2136891270), a);
  assert.notEqual(seededLayout(-1951959464), a);
});

test('a normal run after a daily one goes back to the engine\'s own dice', () => {
  let calls = 0;
  const base = () => { calls++; return 0.5; };
  const e = new HighwayEngine(() => {}, base);
  e.start('jogging', 99);
  for (let i = 0; i < 120; i++) e.tick(1 / 60);
  assert.equal(calls, 0);
  e.start('jogging');
  for (let i = 0; i < 120; i++) e.tick(1 / 60);
  assert.ok(calls > 0);
});

// ---------- daily goals (web/js/goals.js; same cases as DailyGoalsTest.kt) ----------
function loadGoals() {
  const src = fs.readFileSync(path.join(jsDir, 'goals.js'), 'utf8');
  const ctx = vm.createContext({ Math, Date });
  vm.runInContext(src + '\n;globalThis.__api = { DAILY_GOALS, bestStreakOf, localEpochDay, goalForDay, dailyView, recordDailyRun, EMPTY_DAILY };', ctx);
  return ctx.__api;
}
const goals = loadGoals();
const DAY = 20437; // 2025-12-15
const goalRun = (o = {}) => ({ score: 0, seconds: 0, nearMisses: 0, fuel: 0, playsToday: 1, ...o });

test('daily goals take turns by day', () => {
  assert.deepEqual({ ...goals.goalForDay(0) }, { kind: 'SCORE', target: 2000 });
  assert.deepEqual({ ...goals.goalForDay(4) }, { kind: 'PLAYS', target: 3 });
  assert.equal(goals.goalForDay(DAY), goals.goalForDay(DAY + goals.DAILY_GOALS.length));
  assert.equal(goals.goalForDay(-1), goals.goalForDay(4));
  assert.equal(goals.localEpochDay(new Date(2025, 11, 15, 23, 59)), DAY);
});

test('the best run counts and completes the goal once', () => {
  let r = goals.recordDailyRun(goals.EMPTY_DAILY, 0, goalRun({ score: 400 }));
  assert.equal(r.justDone, false);
  assert.equal(goals.dailyView(r.state, 0).progress, 400);
  r = goals.recordDailyRun(r.state, 0, goalRun({ score: 200 }));
  assert.equal(r.state.best, 400);
  r = goals.recordDailyRun(r.state, 0, goalRun({ score: 2100 }));
  assert.equal(r.justDone, true);
  assert.equal(goals.dailyView(r.state, 0).done, true);
  r = goals.recordDailyRun(r.state, 0, goalRun({ score: 3000 }));
  assert.equal(r.justDone, false);
});

test('the plays goal uses runs today; progress resets on a new day', () => {
  const r = goals.recordDailyRun(goals.EMPTY_DAILY, 4, goalRun({ playsToday: 3 }));
  assert.equal(r.justDone, true);
  const big = goals.recordDailyRun(goals.EMPTY_DAILY, DAY, goalRun({ score: 5000, seconds: 99, nearMisses: 9, fuel: 9, playsToday: 9 }));
  const tomorrow = goals.dailyView(big.state, DAY + 1);
  assert.equal(tomorrow.progress, 0);
  assert.equal(tomorrow.done, false);
});

test('the streak counts days in a row', () => {
  let s = goals.recordDailyRun(goals.EMPTY_DAILY, DAY, goalRun()).state;
  assert.equal(goals.dailyView(s, DAY).streak, 1);
  s = goals.recordDailyRun(s, DAY, goalRun()).state;
  assert.equal(s.streak, 1);
  s = goals.recordDailyRun(s, DAY + 1, goalRun()).state;
  assert.equal(s.streak, 2);
  assert.equal(goals.dailyView(s, DAY + 2).streak, 2);
  assert.equal(goals.dailyView(s, DAY + 3).streak, 0);
  s = goals.recordDailyRun(s, DAY + 3, goalRun()).state;
  assert.equal(s.streak, 1);
});


test('the best streak outlives a broken streak', () => {
  let s = goals.recordDailyRun(goals.EMPTY_DAILY, DAY, goalRun()).state;
  s = goals.recordDailyRun(s, DAY + 1, goalRun()).state;
  s = goals.recordDailyRun(s, DAY + 5, goalRun()).state;
  assert.equal(s.streak, 1);
  assert.equal(s.bestStreak, 2);
  assert.equal(goals.bestStreakOf(s), 2);
});

// ---------- my rank outside the TOP 10 (web/js/leaderboard.js; same cases as LeaderboardTest.kt) ----------
function loadBoardRules() {
  const src = fs.readFileSync(path.join(jsDir, 'daily.js'), 'utf8') + '\n' + fs.readFileSync(path.join(jsDir, 'leaderboard.js'), 'utf8');
  const firebase = { initializeApp() {}, firestore: () => ({}) };
  const ctx = vm.createContext({ Math, Date, console, firebase });
  vm.runInContext(src + '\n;globalThis.__api = { RANK_COUNT_CAP, rankFrom, topPercent, showsMyRank, boardPath, weeklyBoard, dailyBoard, BOARD_ALL_TIME };', ctx);
  return ctx.__api;
}
const boards = loadBoardRules();
const topOf = (...scores) => scores.map((score) => ({ name: 'A', score }));

test('rank comes from the scores above; the percent rounds up', () => {
  const r = boards.rankFrom(56, 470);
  assert.equal(r.rank, 57);
  assert.equal(r.total, 470);
  assert.equal(r.capped, false);
  assert.equal(boards.topPercent(r), 13);
  assert.equal(boards.topPercent(boards.rankFrom(0, 999)), 1);
  // The board count stops at the cap: no share then, it would be inflated.
  assert.equal(boards.topPercent(boards.rankFrom(0, 1000)), null);
  assert.equal(boards.topPercent(boards.rankFrom(499, 1000)), null);
  // The player's own entry may not be on the board yet: total is at least the rank.
  assert.equal(boards.rankFrom(9, 5).total, 10);
  assert.equal(boards.topPercent(boards.rankFrom(9, 5)), 100);
  assert.equal(boards.rankFrom(boards.RANK_COUNT_CAP, boards.RANK_COUNT_CAP).capped, true);
  assert.equal(boards.rankFrom(boards.RANK_COUNT_CAP - 1, 5000).capped, false);
  assert.equal(boards.RANK_COUNT_CAP, 1000);
});

test('the my-rank line shows only for a best below a full TOP 10', () => {
  const full = topOf(1000, 900, 800, 700, 600, 500, 400, 300, 200, 100);
  assert.equal(boards.showsMyRank(full, 50), true);
  assert.equal(boards.showsMyRank(full, 100), false);
  assert.equal(boards.showsMyRank(full, 0), false);
  assert.equal(boards.showsMyRank(topOf(1000, 900), 50), false);
});

test('board paths match the app and firestore.rules', () => {
  assert.equal(boards.boardPath(boards.BOARD_ALL_TIME), 'scores_yorijorirun');
  assert.equal(boards.boardPath(boards.dailyBoard('20261217')), 'daily_yorijorirun/20261217/scores');
  assert.equal(boards.boardPath(boards.weeklyBoard(Date.UTC(2026, 11, 17))), 'weekly_yorijorirun/20261214/scores');
});
