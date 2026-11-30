// Usage: node design/title-icon/make-logo.cjs <folder with logo_C3.png and logo_C3EN.png>   (needs ImageMagick `magick`)
// Trims the transparent margin off the logos drawn by logo.html (concept C3 in Korean, C3EN in English)
// and writes them as title_logo.png:
//   app: res/drawable-nodpi (English, the default) and res/drawable-ko-nodpi (Korean)
//   web: web/assets/ui/title_logo.png (Korean) and title_logo_en.png (English)
const fs = require('fs');
const path = require('path');
const { execFileSync } = require('child_process');

const ROOT = path.join(__dirname, '..', '..');
const dir = path.resolve(process.argv[2] || '.');
const jobs = [
  { src: 'logo_C3.png', app: 'app/src/main/res/drawable-ko-nodpi/title_logo.png', web: 'web/assets/ui/title_logo.png' },
  { src: 'logo_C3EN.png', app: 'app/src/main/res/drawable-nodpi/title_logo.png', web: 'web/assets/ui/title_logo_en.png' },
];
for (const job of jobs) {
  const src = path.join(dir, job.src);
  if (!fs.existsSync(src)) {
    console.error(`${job.src}가 없습니다: ${src}\nlogo.html?save=1 로 먼저 저장하세요.`);
    process.exit(1);
  }
}
for (const job of jobs) {
  const app = path.join(ROOT, job.app);
  fs.mkdirSync(path.dirname(app), { recursive: true });
  // A few pixels of padding keep the drop shadow and rim from touching the edge.
  execFileSync('magick', [path.join(dir, job.src), '-trim', '+repage', '-bordercolor', 'none', '-border', '6', '-strip',
    '-define', 'png:compression-level=9', `PNG32:${app}`]);
  fs.copyFileSync(app, path.join(ROOT, job.web));
  const size = execFileSync('magick', ['identify', '-format', '%wx%h', app]).toString();
  console.log(`${job.src} ${size} -> ${job.app}, ${job.web}`);
}
