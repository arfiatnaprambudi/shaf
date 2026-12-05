// Server uji Shaf untuk laptop. Meniru server mini di aplikasi Android TV.
// Jalankan: node dev/server.js   lalu buka http://localhost:8080 (layar) dan pindai QR dari HP.
// Tanpa dependensi. Data tersimpan di dev/data/state.json.
const http = require('http');
const fs = require('fs');
const path = require('path');
const os = require('os');
const crypto = require('crypto');

const PORT = +process.env.PORT || 8080;
const WEB = path.join(__dirname, '..', 'web');
const DATA = process.env.SHAF_DATA || path.join(__dirname, 'data');
const FILE = path.join(DATA, 'state.json');
fs.mkdirSync(DATA, { recursive: true });

let db = { rev: 0, state: {}, pinHash: null, salt: crypto.randomBytes(8).toString('hex') };
try { db = Object.assign(db, JSON.parse(fs.readFileSync(FILE, 'utf8'))); } catch (e) {}
const save = () => fs.writeFileSync(FILE, JSON.stringify(db));

const tokens = new Set();
let pair = null;          // { code, until, url }
let cmd = null;           // { id, mode, at }
let fails = 0, lockUntil = 0;
// Jam dari HP pengurus. Disimpan relatif ke waktu sejak server menyala, jadi tetap benar walau jam sistem salah.
// Hilang saat server dimatikan, sama seperti TV box yang menyala ulang.
let clock = null;         // { phoneMinusMono }
const mono = () => performance.now();
function setClock(n) { n = Number(n); if (n > 1.7e12 && n < 4e12) clock = { phoneMinusMono: n - mono() }; }
const clockFix = () => clock ? Math.round(clock.phoneMinusMono + mono() - Date.now()) : null;

const hash = (pin) => crypto.createHash('sha256').update(db.salt + ':' + pin).digest('hex');
function lanIp() {
  for (const list of Object.values(os.networkInterfaces())) {
    for (const a of list || []) if (a.family === 'IPv4' && !a.internal) return a.address;
  }
  return '127.0.0.1';
}
const MIME = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript', '.css': 'text/css', '.png': 'image/png',
  '.webp': 'image/webp', '.jpg': 'image/jpeg', '.svg': 'image/svg+xml', '.woff2': 'font/woff2', '.json': 'application/json', '.txt': 'text/plain' };

function send(res, code, obj) {
  res.writeHead(code, { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' });
  res.end(JSON.stringify(obj));
}
function body(req) {
  return new Promise((ok, bad) => {
    let n = 0; const chunks = [];
    req.on('data', (c) => { n += c.length; if (n > 20e6) { bad(new Error('too big')); req.destroy(); } else chunks.push(c); });
    req.on('end', () => { try { ok(chunks.length ? JSON.parse(Buffer.concat(chunks).toString('utf8')) : {}); } catch (e) { bad(e); } });
  });
}
const authed = (req) => tokens.has(String(req.headers.authorization || '').replace(/^Bearer /, ''));

http.createServer(async (req, res) => {
  const url = new URL(req.url, 'http://x');
  const p = url.pathname;
  try {
    if (p === '/api/state' && req.method === 'GET') {
      return send(res, 200, { rev: db.rev, state: db.state, cmd, clockFix: clockFix(), pair: pair && pair.until > Date.now() ? pair : null });
    }
    if (p === '/api/info') return send(res, 200, { hasPin: !!db.pinHash, name: db.state.name || '' });
    if (p === '/api/pair' && req.method === 'POST') {
      const code = String(crypto.randomInt(100000, 999999));
      pair = { code, until: Date.now() + 60000, url: `http://${lanIp()}:${PORT}/atur/?k=${code}` };
      return send(res, 200, pair);
    }
    if (p === '/api/auth' && req.method === 'POST') {
      if (Date.now() < lockUntil) return send(res, 429, { error: 'Terlalu banyak percobaan. Tunggu sebentar' });
      const b = await body(req);
      const pin = String(b.pin || '');
      if (!/^\d{4,6}$/.test(pin)) return send(res, 400, { error: 'PIN harus 4 sampai 6 angka' });
      if (!db.pinHash) {
        if (!pair || pair.code !== String(b.code) || pair.until < Date.now()) return send(res, 403, { error: 'Kode sambung tidak cocok atau sudah lewat. Panggil QR lagi di TV' });
        db.pinHash = hash(pin); save();
      } else if (db.pinHash !== hash(pin)) {
        if (++fails >= 5) { lockUntil = Date.now() + 60000; fails = 0; }
        return send(res, 403, { error: 'PIN salah' });
      }
      fails = 0; if (pair) pair.until = 0; setClock(b.now);
      const t = crypto.randomBytes(16).toString('hex'); tokens.add(t);
      return send(res, 200, { token: t });
    }
    if (p === '/api/state' && req.method === 'POST') {
      if (!authed(req)) return send(res, 401, { error: 'Perlu masuk lagi' });
      const b = await body(req);
      if (!b.state || typeof b.state !== 'object') return send(res, 400, { error: 'Data tidak valid' });
      db.state = b.state; db.rev++; save();
      return send(res, 200, { rev: db.rev });
    }
    if (p === '/api/clock' && req.method === 'POST') {
      if (!authed(req)) return send(res, 401, { error: 'Perlu masuk lagi' });
      setClock((await body(req)).now);
      return send(res, 200, { clockFix: clockFix() });
    }
    if (p === '/api/cmd' && req.method === 'POST') {
      if (!authed(req)) return send(res, 401, { error: 'Perlu masuk lagi' });
      const b = await body(req);
      cmd = { id: crypto.randomBytes(4).toString('hex'), mode: String(b.mode || ''), at: Date.now() };
      return send(res, 200, cmd);
    }
    if (p === '/api/pin' && req.method === 'POST') {
      if (!authed(req)) return send(res, 401, { error: 'Perlu masuk lagi' });
      const b = await body(req);
      if (!/^\d{4,6}$/.test(String(b.pin || ''))) return send(res, 400, { error: 'PIN harus 4 sampai 6 angka' });
      db.pinHash = hash(String(b.pin)); save(); tokens.clear();
      return send(res, 200, { ok: true });
    }
    // berkas statis
    let f = path.normalize(path.join(WEB, decodeURIComponent(p)));
    if (!f.startsWith(WEB)) { res.writeHead(403); return res.end(); }
    if (fs.existsSync(f) && fs.statSync(f).isDirectory()) f = path.join(f, 'index.html');
    if (!fs.existsSync(f)) { res.writeHead(404); return res.end('Tidak ada'); }
    res.writeHead(200, { 'Content-Type': MIME[path.extname(f)] || 'application/octet-stream' });
    fs.createReadStream(f).pipe(res);
  } catch (e) {
    send(res, 500, { error: 'Gagal memproses' });
  }
}).listen(PORT, '0.0.0.0', () => {
  console.log(`Shaf berjalan.\n  Layar TV : http://localhost:${PORT}\n  Dari HP  : http://${lanIp()}:${PORT}/atur/  (panggil QR: tahan Enter 3 detik di layar, atau buka http://localhost:${PORT}/?pair=1)`);
});
