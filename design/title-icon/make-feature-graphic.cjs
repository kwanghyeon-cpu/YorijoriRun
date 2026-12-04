// Usage: node design/title-icon/make-feature-graphic.cjs   (needs ImageMagick `magick`)
// Builds the Play Store feature graphic (1024x500) from assets already in the app:
//   background  the sunset sky, skyline and horizon band of the title art (home_portrait.png)
//   right       the four rides' rear sprites (car_rear_1..4), same height, with ground shadows
//   left        the title logo (title_logo.png) on a soft dark wash so it reads on the bright sky
// Play shows it at other ratios too: the developer page fills a 16:9 card (object-fit: cover), which
// crops ~68px off each side, so the logo and riders stay inside a 100px side margin (only the background
// runs to the edges). Writes design/icon/feature_graphic.png (Korean logo)
// and feature_graphic_en.png (English logo, for the en-US store listing).
const fs = require('fs');
const os = require('os');
const path = require('path');
const { execFileSync } = require('child_process');

const ROOT = path.join(__dirname, '..', '..');
const RES = path.join(ROOT, 'app/src/main/res/drawable-nodpi');
const LOGOS = [
  { logo: path.join(ROOT, 'app/src/main/res/drawable-ko-nodpi/title_logo.png'), out: path.join(ROOT, 'design/icon/feature_graphic.png') },
  { logo: path.join(RES, 'title_logo.png'), out: path.join(ROOT, 'design/icon/feature_graphic_en.png') },
];
const TMP = path.join(os.tmpdir(), 'yorijorirun-feature');
fs.mkdirSync(TMP, { recursive: true });
const magick = (...a) => execFileSync('magick', a, { maxBuffer: 1 << 28 }).toString().trim();

const W = 1024, H = 500;
// The title art's riders stand right on its horizon, so the banner is built in two parts: the sky
// and skyline just above the horizon (the ground starts ~51.5% down the 2160px art), and the empty
// near path at the very bottom of the art (kept free for the PLAY button, from ~86% down),
// softened into a foreground for the sprites to stand on.
const TITLE_W = 1080, TITLE_H = 2160, HORIZON = 0.515;
const GROUND_FROM = 0.86; // the empty near path at the bottom of the title art
const SKY_SHARE = 0.5; // the horizon sits halfway down the banner
const horizonY = Math.round(TITLE_H * HORIZON);
const groundY = Math.round(TITLE_H * GROUND_FROM);
const skyH = Math.round(H * SKY_SHARE * TITLE_W / W);
const bg = path.join(TMP, 'bg.png');
magick(
  '(', path.join(RES, 'home_portrait.png'), '-crop', `${TITLE_W}x${skyH}+0+${horizonY - skyH}`, '+repage',
  '-resize', `${W}x${Math.round(H * SKY_SHARE)}!`, ')',
  '(', path.join(RES, 'home_portrait.png'), '-crop', `${TITLE_W}x${TITLE_H - groundY}+0+${groundY}`, '+repage',
  '-resize', `${W}x${H - Math.round(H * SKY_SHARE)}!`, '-blur', '0x2', ')', // soft, like near ground
  '-append', '+repage',
  // a soft dark wash on the left half for the logo
  '(', '-size', `${H}x${W}`, 'gradient:rgba(18,11,34,0.55)-rgba(18,11,34,0)', '-rotate', '-90', ')',
  '-compose', 'over', '-composite', bg);

// Riders: jogger, cyclist, kick scooter, inline skater — staggered like the title art.
const RIDER_H = 290; // the 3D riders are chunkier than the pixel ones were; 330 clipped a skate at the bottom
const riders = [
  { sprite: 'car_rear_1', x: 590, bottom: 470 },
  { sprite: 'car_rear_2', x: 675, bottom: 445 },
  { sprite: 'car_rear_4', x: 760, bottom: 455 },
  { sprite: 'car_rear_3', x: 840, bottom: 472 },
];
const args = [bg];
for (const r of riders) {
  const [sw, sh] = magick('identify', '-format', '%w %h', path.join(RES, r.sprite + '.png')).split(' ').map(Number);
  const w = Math.round(sw * RIDER_H / sh);
  const left = Math.round(r.x - w / 2);
  const top = r.bottom - RIDER_H;
  // ground shadow under the feet/wheels
  args.push('(', '-size', `${Math.round(w * 1.1)}x22`, 'xc:none', '-fill', 'rgba(20,10,30,0.45)',
    '-draw', `ellipse ${Math.round(w * 0.55)},11 ${Math.round(w * 0.5)},9 0,360`, '-blur', '0x3', ')',
    '-geometry', `+${Math.round(r.x - w * 0.55)}+${r.bottom - 12}`, '-composite');
  args.push('(', path.join(RES, r.sprite + '.png'), '-resize', `x${RIDER_H}`, ')',
    '-geometry', `+${left}+${top}`, '-composite');
}
// Logo, left side, centered on the same line (y 242) whatever its height.
const LOGO_W = 400, LOGO_X = 112;
for (const { logo, out } of LOGOS) {
  const [lw, lh] = magick('identify', '-format', '%w %h', logo).split(' ').map(Number);
  const top = Math.round(242 - (lh * LOGO_W / lw) / 2);
  magick(...args, '(', logo, '-resize', `${LOGO_W}x`, ')', '-geometry', `+${LOGO_X}+${top}`, '-composite',
    '-strip', '-define', 'png:compression-level=9', `PNG24:${out}`);
  console.log(`${path.basename(out)} ${magick('identify', '-format', '%wx%h', out)} -> ${path.relative(ROOT, out)}`);
}
fs.rmSync(TMP, { recursive: true, force: true });
