// Local, throwaway server for the Instagram cards: serves web/ under /web/, design/ under /design/,
// the card page at /cards.html, and takes PNG uploads (POST /save?name=ko/01_cover.png) into
// promo/instagram/<lang>/.
// Usage: node promo/instagram/serve.mjs, then open
//   http://127.0.0.1:8147/cards.html?lang=ko&save=1   (and lang=en; add &set=dev for the dev-story cards)
import http from 'node:http'; import fs from 'node:fs'; import path from 'node:path';
import { fileURLToPath } from 'node:url';
const here = path.dirname(fileURLToPath(import.meta.url));
const root = path.resolve(here, '..', '..');
const roots = { '/web/': path.join(root, 'web'), '/design/': path.join(root, 'design') };
const types = { '.html': 'text/html', '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png', '.webp': 'image/webp', '.jpg': 'image/jpeg' };
http.createServer((q, r) => {
  const url = new URL(q.url, 'http://x');
  if (q.method === 'POST' && url.pathname === '/save') {
    const m = /^(ko|en)\/([a-z0-9_]+\.png)$/.exec(url.searchParams.get('name') || '');
    if (!m) { r.statusCode = 400; return r.end('bad name'); }
    const dir = path.join(here, m[1]);
    fs.mkdirSync(dir, { recursive: true });
    const chunks = [];
    q.on('data', (c) => chunks.push(c));
    q.on('end', () => { fs.writeFileSync(path.join(dir, m[2]), Buffer.concat(chunks)); r.end('saved ' + m[0]); });
    return;
  }
  if (url.pathname === '/cards.html') { r.setHeader('content-type', 'text/html'); return r.end(fs.readFileSync(path.join(here, 'cards.html'))); }
  const p = decodeURIComponent(url.pathname);
  const prefix = Object.keys(roots).find((k) => p.startsWith(k));
  if (!prefix) { r.statusCode = 404; return r.end('nf'); }
  const base = roots[prefix], f = path.join(base, p.slice(prefix.length));
  if (!f.startsWith(base) || !fs.existsSync(f) || fs.statSync(f).isDirectory()) { r.statusCode = 404; return r.end('nf'); }
  r.setHeader('content-type', types[path.extname(f)] || 'application/octet-stream'); r.end(fs.readFileSync(f));
}).listen(8147, '127.0.0.1');
console.log('cards server on http://127.0.0.1:8147/cards.html?lang=ko&save=1 -> ' + here);
