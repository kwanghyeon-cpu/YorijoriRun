// Usage: node design/art-3d/make-art-3d.cjs [--dry]   (needs ImageMagick `magick`)
// Turns the animated-3D Gemini images (design/art-3d/originals, see gemini-prompts.md) into the game's
// art for the app (res/drawable-nodpi) and the web build (web/assets/...), under the same names the
// code already uses, plus the character front views (car_front_N). The title background goes
// through design/title-icon/make-title-icon.cjs; the app icon is made here (no cream outline).
// Only files present in originals/ are processed. --dry writes everything to a temp folder.
//
// Differences from the pixel-art scripts (design/sprites/make-sprites.cjs and friends):
//   - no cream outline: the magenta key leaves a pink fringe, which is pulled back to neutral only
//     in a thin band along the edge (a whole-image despill would turn pink shoes brown), and the
//     edge gets a soft feather instead of a hard pixel edge
//   - Gemini's ✦ mark is cleared by blanking a small bottom-right corner of each image
//   - backdrops and front views are lossy WebP (q90): a 3D backdrop is ~2MB as PNG and ~0.2MB as
//     WebP, and a palette (the old 160 colors) bands its gradients
const fs = require('fs');
const os = require('os');
const path = require('path');
const { execFileSync } = require('child_process');

const ROOT = path.join(__dirname, '..', '..');
const SRC = path.join(__dirname, 'originals');
const dry = process.argv.includes('--dry');
const TMP = path.join(os.tmpdir(), 'yorijorirun-art-3d');
const DRY_OUT = path.join(os.tmpdir(), 'yorijorirun-art-3d-out');
const RES = dry ? DRY_OUT : path.join(ROOT, 'app/src/main/res/drawable-nodpi');
const WEB = (sub) => (dry ? DRY_OUT : path.join(ROOT, 'web/assets', sub));
for (const d of [TMP, RES, WEB('rear'), WEB('front'), WEB('cities')]) fs.mkdirSync(d, { recursive: true });

const magick = (...a) => execFileSync('magick', a, { maxBuffer: 1 << 28 }).toString().trim();
const size = (f) => magick('identify', '-format', '%w %h', f).split(' ').map(Number);
const src = (name) => path.join(SRC, name + '.png');
const has = (name) => fs.existsSync(src(name));

/** How far from pure magenta still counts as background. */
const FUZZ = '24%';
/** Islands lying entirely inside this share of the bottom-right corner are dropped (Gemini puts its ✦ at ~95%). */
const CORNER = 0.15;
/** Islands smaller than this share of the image are dropped. */
const SPECK = 0.0008;
/** Width of the edge band (px, at the output size) where the pink fringe is neutralized. */
const SPILL_BAND = 3;

/**
 * Keys out the magenta of `file`, drops specks and Gemini's ✦, then takes the `crop` (a frame of a
 * sheet) if any and trims. The ✦ sits in the bottom-right corner of the whole image (inside the
 * right half of a sheet) and is larger than a speck there, so any island lying entirely inside the
 * last CORNER share of the width and height is cleared too; a subject is never that small and
 * tucked into the corner.
 */
function cutOut(file, tag, crop) {
  const keyed = path.join(TMP, `${tag}-keyed.png`);
  const mask = path.join(TMP, `${tag}-mask.png`);
  const out = path.join(TMP, `${tag}.png`);
  const [W, H] = size(file);
  magick(file, '-alpha', 'set', '-fuzz', FUZZ, '-transparent', '#FF00FF',
    // Shaded magenta (seen through spokes and between thin tubes, darker than the flat background)
    // goes too: red and blue level, green far below them. Pink shoes keep red well above blue.
    '-channel', 'A', '-fx', '(abs(r-b) < 0.12 && g < min(r,b) * 0.55 && min(r,b) > 0.2) ? 0 : a', '+channel',
    // one pixel off the silhouette takes most of the fringe with it
    '-channel', 'A', '-morphology', 'Erode', 'Disk:1', '+channel', keyed);
  magick(keyed, '-alpha', 'extract', '-threshold', '50%',
    '-define', `connected-components:area-threshold=${Math.round(W * H * SPECK)}`,
    '-define', 'connected-components:mean-color=true', '-connected-components', '8', mask);
  const listing = execFileSync('magick', [mask, '-define', 'connected-components:verbose=true',
    '-connected-components', '8', 'null:'], { maxBuffer: 1 << 26 }).toString();
  for (const line of listing.split('\n')) {
    // e.g. "  12: 40x38+2410+1460 2430.1,1479.2 1180 gray(255)"
    const m = line.match(/^\s*\d+:\s+(\d+)x(\d+)\+(\d+)\+(\d+)\s.*(gray\(255\)|white|srgb\(255,255,255\))/);
    if (!m) continue;
    const [w, h, x, y] = m.slice(1, 5).map(Number);
    if (x >= W * (1 - CORNER) && y >= H * (1 - CORNER)) {
      magick(mask, '-fill', 'black', '-draw', `rectangle ${x},${y} ${x + w},${y + h}`, mask);
    }
  }
  magick(keyed, mask, '-compose', 'CopyOpacity', '-composite',
    ...(crop ? ['-crop', crop, '+repage'] : []), '-trim', '+repage', out);
  for (const f of [keyed, mask]) fs.rmSync(f);
  return out;
}

/**
 * Softens the edge and pulls the magenta cast out: where red and blue both rise above green, both
 * drop by that much. Everywhere the cast is magenta-like (red and blue level: thin bike tubes and
 * spokes blended with the background), and anywhere in a thin band along the edge. Pink parts of
 * the subject (a runner's pink shoes) have red well above blue, so away from the edge they keep
 * their color.
 */
function finishEdges(file) {
  const despilled = path.join(TMP, 'despilled.png');
  const band = path.join(TMP, 'band.png');
  magick(file, '-channel', 'A', '-blur', '0x0.6', '-level', '15%,100%', '+channel', file);
  magick(file, '-channel', 'RB', '-fx', 'u - (abs(r-b) < 0.15 ? max(0, min(r,b) - g) : 0)', '+channel', file);
  magick(file, '-channel', 'RB', '-fx', 'u - max(0, min(r,b) - g)', '+channel', despilled);
  magick(file, '-alpha', 'extract', '-threshold', '1%', '(', '+clone', '-morphology', 'Erode', `Disk:${SPILL_BAND}`, ')',
    '-compose', 'Difference', '-composite', band);
  magick(file, despilled, band, '-composite', '-strip', '-define', 'png:compression-level=9', `PNG32:${file}`);
  fs.rmSync(despilled); fs.rmSync(band);
}

const toWeb = (file, sub, name) => { if (!dry) fs.copyFileSync(file, path.join(WEB(sub), name)); };
const ratio = (f) => { const [w, h] = size(f); return h / w; };
const report = [];

/**
 * A rear sprite: `name` at `width` px. From `<name>_frames` (two halves, same scale, bottom-center
 * anchored) or a single image (`single`, default `<name>`). `firstOnly` keeps just frame 1 (frame 2 =
 * frame 1), for a sheet whose second frame came back wrong.
 */
function rear(name, width, { firstOnly = false, single } = {}) {
  const sheet = has(`${name}_frames`) && !single ? src(`${name}_frames`) : null;
  const one = sheet ? null : src(single || name);
  if (!sheet && !fs.existsSync(one)) return;
  const outA = path.join(RES, `${name}.png`), outB = path.join(RES, `${name}_b.png`);
  let cuts;
  if (sheet) {
    const [W, H] = size(sheet);
    const half = Math.floor(W / 2);
    cuts = [cutOut(sheet, `${name}-a`, `${half}x${H}+0+0`)];
    if (!firstOnly) cuts.push(cutOut(sheet, `${name}-b`, `${W - half}x${H}+${half}+0`));
  } else {
    cuts = [cutOut(one, name)];
  }
  const dims = cuts.map(size);
  const boxW = Math.max(...dims.map((d) => d[0])), boxH = Math.max(...dims.map((d) => d[1]));
  const scale = width / boxW, outH = Math.round(boxH * scale);
  const place = (cut, out) => {
    magick(cut, '-resize', `${(100 * scale).toFixed(3)}%`, '-background', 'none', '-gravity', 'south',
      '-extent', `${width}x${outH}`, `PNG32:${out}`);
    finishEdges(out);
  };
  place(cuts[0], outA);
  if (cuts[1]) place(cuts[1], outB);
  else if (sheet) fs.copyFileSync(outA, outB);
  else for (const d of [RES, WEB('rear')]) fs.rmSync(path.join(d, `${name}_b.png`), { force: true });
  for (const c of cuts) fs.rmSync(c);
  toWeb(outA, 'rear', `${name}.png`);
  if (fs.existsSync(outB) && (sheet)) toWeb(outB, 'rear', `${name}_b.png`);
  report.push(`${name}: ${width}x${outH} (세로/가로 ${(outH / width).toFixed(2)})` +
    (sheet ? (firstOnly ? ', 2프레임 = 1프레임' : ', 2프레임') : ', 한 장'));
}

// Rear sprites (widths as before; heroes are drawn by height, obstacles by drawHalfWidth).
rear('car_rear_1', 384);
rear('car_rear_2', 384);
rear('car_rear_3', 384);
rear('car_rear_4', 384);
rear('traffic_rear_sedan', 332);
// 2026-12-02: still the pilot sheet, whose frame 2 has the dog on the other side.
rear('traffic_rear_suv', 332, { firstOnly: true });
rear('traffic_rear_bus', 332);
// Saved as _frames but drawn as one scooter (no legs to animate).
rear('traffic_rear_truck', 332, { single: has('traffic_rear_truck') ? undefined : 'traffic_rear_truck_frames' });
rear('hw_barrier', 444);
rear('hw_cone', 357);

// Front views for the character cards.
for (let n = 1; n <= 4; n++) {
  const name = `car_front_${n}`;
  if (!has(name)) continue;
  const cut = cutOut(src(name), name);
  const png = path.join(TMP, `${name}-512.png`);
  magick(cut, '-resize', '512x', `PNG32:${png}`);
  fs.rmSync(cut);
  finishEdges(png);
  const out = path.join(RES, `${name}.webp`);
  magick(png, '-quality', '90', '-define', 'webp:alpha-quality=100', out);
  fs.rmSync(png);
  toWeb(out, 'front', `${name}.webp`);
  report.push(`${name}: 512x${Math.round(512 * ratio(out))}, ${(fs.statSync(out).size / 1e3).toFixed(0)}KB`);
}

// Backdrops: same layout treatment as design/city-backdrops/make-backdrops.cjs (flat grass strip
// matching the game's grass, left/right seam cross-faded), at the current backdrop width.
const HAZE = { seoul: '#D39A8E', tokyo: '#A3B8DA', newyork: '#9DCBE6', paris: '#2B556B' };
const mix = (a, b, t) => {
  const pa = parseInt(a.slice(1), 16), pb = parseInt(b.slice(1), 16);
  const c = (s) => Math.round(((pa >> s) & 255) * (1 - t) + ((pb >> s) & 255) * t);
  return '#' + [16, 8, 0].map((s) => c(s).toString(16).padStart(2, '0')).join('');
};
for (const [id, haze] of Object.entries(HAZE)) {
  const name = `city_${id}`;
  if (!has(name)) continue;
  const scaled = path.join(TMP, `${name}.png`);
  magick(src(name), '-resize', '1952x', scaled);
  const [W, H] = size(scaled);
  const raw = execFileSync('magick', [scaled, '-depth', '8', 'rgb:-'], { maxBuffer: 1 << 28 });
  const px = (x, y) => { const o = (y * W + x) * 3; return [raw[o], raw[o + 1], raw[o + 2]]; };
  const flat = px(10, H - 4);
  const near = (p) => Math.abs(p[0] - flat[0]) + Math.abs(p[1] - flat[1]) + Math.abs(p[2] - flat[2]) <= 24;
  let g = H - 1;
  for (; g > H / 2; g--) {
    let same = 0, total = 0;
    for (let x = 0; x < W - 160; x += 4) { total++; if (near(px(x, g))) same++; }
    if (same / total < 0.97) break;
  }
  const STRIP = 56, SEAM = 48;
  const grass = mix('#2E7D32', haze, 0.2);
  const keep = g + 1 + STRIP;
  const t = (n) => path.join(TMP, `${id}-${n}.png`);
  magick(scaled, '-crop', `${W}x${keep}+0+0`, '+repage', '-fill', grass, '-draw', `rectangle 0,${g + 1} ${W},${keep}`, t('trim'));
  magick(t('trim'), '-crop', `${SEAM}x${keep}+${W - SEAM}+0`, '+repage', t('tail'));
  magick(t('trim'), '-crop', `${SEAM}x${keep}+0+0`, '+repage', t('head'));
  magick(t('trim'), '-crop', `${W - 2 * SEAM}x${keep}+${SEAM}+0`, '+repage', t('mid'));
  magick(t('tail'), t('head'), '(', '-size', `${keep}x${SEAM}`, 'gradient:black-white', '-rotate', '-90', ')', '-compose', 'over', '-composite', t('blend'));
  const out = path.join(RES, `${name}.webp`);
  magick(t('blend'), t('mid'), '+append', '+repage', '-strip', '-quality', '90', out);
  // The PNG it replaces would clash with the .webp as the same Android resource.
  if (!dry) for (const d of [RES, WEB('cities')]) fs.rmSync(path.join(d, `${name}.png`), { force: true });
  for (const n of ['trim', 'tail', 'head', 'mid', 'blend']) fs.rmSync(t(n));
  fs.rmSync(scaled);
  toWeb(out, 'cities', `${name}.webp`);
  report.push(`${name}: ${W - SEAM}x${keep}, 땅 줄 ${g}, 잔디 ${grass}, ${(fs.statSync(out).size / 1e3).toFixed(0)}KB`);
}

// Title background: the title script crops it to 1:2 and clears the ✦ (it only reads home_portrait here).
if (has('home_portrait')) {
  const only = path.join(TMP, 'title-src');
  fs.mkdirSync(only, { recursive: true });
  fs.copyFileSync(src('home_portrait'), path.join(only, 'home_portrait.png'));
  const out = execFileSync('node', [path.join(ROOT, 'design/title-icon/make-title-icon.cjs'), '--src', only, ...(dry ? ['--dry'] : [])]).toString().trim();
  report.push(out.split('\n')[0]);
  fs.rmSync(only, { recursive: true, force: true });
}

// App icon: the adaptive-icon foreground fitted into the safe circle, and the 512px store icon on
// the existing purple background (same fitting as make-title-icon.cjs, without the cream outline).
if (has('app_icon')) {
  const ICON = 512, SAFE_RADIUS = 154;
  const cut = cutOut(src('app_icon'), 'icon');
  const [cw, ch] = size(cut);
  const alpha = execFileSync('magick', [cut, '-alpha', 'extract', '-depth', '8', 'gray:-'], { maxBuffer: 1 << 28 });
  let reach = 0;
  for (let y = 0; y < ch; y++) for (let x = 0; x < cw; x++) {
    if (alpha[y * cw + x] > 127) reach = Math.max(reach, Math.hypot(x + 0.5 - cw / 2, y + 0.5 - ch / 2));
  }
  const scale = SAFE_RADIUS / reach;
  const fg = path.join(RES, 'ic_launcher_foreground.png');
  magick(cut, '-resize', `${Math.round(cw * scale)}x${Math.round(ch * scale)}!`, '-background', 'none', '-gravity', 'center',
    '-extent', `${ICON}x${ICON}`, `PNG32:${fg}`);
  fs.rmSync(cut);
  finishEdges(fg);
  const store = dry ? path.join(DRY_OUT, 'store_icon_512.png') : path.join(ROOT, 'design/icon/store_icon_512.png');
  magick(path.join(ROOT, 'app/src/main/res/drawable-nodpi/ic_launcher_background.png'), '-resize', `${ICON}x${ICON}!`, fg, '-composite',
    '-strip', '-define', 'png:compression-level=9', store);
  report.push('app_icon: 적응형 아이콘 그림 512x512, 스토어 아이콘 512x512');
}

// The web build reads the list of second frames from this generated file.
if (!dry) {
  const webRear = WEB('rear');
  const pairs = fs.readdirSync(webRear).filter((f) => f.endsWith('_b.png')).sort()
    .map((f) => `  'assets/rear/${f.replace('_b.png', '.png')}': 'assets/rear/${f}',`);
  fs.writeFileSync(path.join(ROOT, 'web/js/sprite-frames.js'),
    '// GENERATED by design/art-3d/make-art-3d.cjs — do not edit by hand.\n' +
    '// Sprite path -> its second animation frame (two-frame riders; see design/art-3d/gemini-prompts.md).\n' +
    `const SPRITE_FRAME_B = {\n${pairs.join('\n')}${pairs.length ? '\n' : ''}};\n`);
  report.push(`web/js/sprite-frames.js: 2프레임 ${pairs.length}개`);
}
fs.rmSync(TMP, { recursive: true, force: true });
console.log(report.join('\n') + (dry ? `\n(미리보기: ${DRY_OUT})` : ''));
