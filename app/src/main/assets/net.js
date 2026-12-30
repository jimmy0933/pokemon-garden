'use strict';
// 同一個 Wi-Fi 的連線對戰。房主負責算戰局並廣播快照；加入的人只送操作、把快照補間成順暢畫面。
const NET = { v: 5, on: false, host: false, st: 'idle', msg: '', rooms: {}, num: '', cfg: null, sent: '', mid: 0, ev: [], buf: [], ct: null, tk: 0 };
const NLAG = .13, NRATE = 1 / 15;
const hasNet = () => typeof NativeNet !== 'undefined';
const vsCfg = () => NET.on && !NET.host ? NET.cfg : SAVE.vs;
const netRole = () => (vsCfg().flip === NET.host) ? 'z' : 'd'; // 房主坐左邊；flip＝房主當殭屍
const seatName = i => NET.on ? ((i === 0) === NET.host ? '你' : '對方') : '玩家 ' + (i + 1);
const roomNo = ip => +String(ip).split('.')[3] || 0;
const roomName = ip => ['鈴蘭', '荷葉', '薄荷', '蒲公英', '繡球', '檸檬', '燈籠草', '楓葉'][roomNo(ip) % 8] + '花園';
const nsend = o => { if (hasNet()) NativeNet.send(JSON.stringify(o, (k, v) => typeof v === 'number' ? Math.round(v * 100) / 100 : v)); };
const netLog = e => { if (NET.on && NET.host && S && S.vs && NET.ev.length < 240) NET.ev.push(e); };
const force = fn => { G.fade = { t: 0, fn }; }; // 對方觸發的換頁不能被自己的轉場擋掉
const int = (v, a, b) => Number.isInteger(v) && v >= a && v <= b, own = (o, k) => typeof k === 'string' && Object.prototype.hasOwnProperty.call(o, k);

function netReset(st, msg) { NET.on = false; NET.host = false; NET.st = st; NET.msg = msg || ''; NET.rooms = {}; NET.num = ''; NET.cfg = null; NET.sent = ''; NET.ev = []; NET.buf = []; }
function netLeave() { go(() => { if (hasNet()) NativeNet.close(); netReset('idle'); G.scr = 'net'; }); }
function netHost() { netReset('host'); NET.host = true; NET.ip = NativeNet.ip(); if (!NET.ip) return netReset('idle', '還沒連上 Wi-Fi，先連線或開熱點再試'); NativeNet.host(); }
function netFind() { netReset('find'); NET.ip = NativeNet.ip(); if (!NET.ip) return netReset('idle', '還沒連上 Wi-Fi，先連線再試'); NativeNet.find(); }
function netJoin(ip) { netReset('join'); NET.ip = ip; NativeNet.join(ip); }

function onNet(type, data) {
  if (type === 'ready') { NET.ip = data || NET.ip; return; }
  if (type === 'room') { if (NET.st === 'find') NET.rooms[data] = G.t; return; }
  if (type === 'err') return netReset('idle', data === 'join' ? '連不上這個房間，確認兩台在同一個 Wi-Fi、房號正確' : data === 'port' ? '開房失敗，請關掉 App 再試一次' : '找房間失敗，請檢查 Wi-Fi');
  if (type === 'open') { nsend({ t: 'hi', v: NET.v }); return; }
  if (type === 'close') {
    const was = NET.on; if (!NET.host) { if (NET.st === 'idle') return; if (hasNet()) NativeNet.close(); const m = NET.msg; netReset('idle', m || '連線中斷了'); }
    else { const ip = NET.ip, m = NET.msg; netReset('host', m || (was ? '對方離開了，等待重新加入' : '')); NET.host = true; NET.ip = ip; }
    if (was) { G.scr = 'net'; G.fade = { t: .2, fn: null }; if (S) { S = null; resize(); } } return; // 立刻離開戰場，不留半套狀態
  }
  if (type === 'msg') { let m; try { m = JSON.parse(data); } catch (e) { return; } if (m && typeof m === 'object') netMsg(m); }
}
function netMsg(m) {
  if (m.t === 'hi') {
    if (m.v !== NET.v) { NET.msg = '兩台的遊戲版本不同，請都更新到最新版'; if (!NET.host) { NativeNet.close(); netReset('idle', NET.msg); } return; }
    G.score = [0, 0]; if (NET.host) { NET.on = true; NET.msg = ''; NET.sent = ''; force(() => { G.scr = 'vs'; }); } else NET.st = 'hi'; return;
  }
  const play = NET.on && S && S.vs && G.scr === 'play';
  if (m.t === 'pause') { if (play && !S.over) S.paused = !!m.b; return; }
  if (NET.host) {
    if (!play) return;
    if (m.t === 'again') { if (S.over && !G.fade) netAgain(!!m.swap); return; }
    if (S.over || S.paused) return; const z = netRole() === 'd'; // 對方的角色
    if (z) { if (m.t === 'send' && (own(VCARD, m.k) || own(VSKILL, m.k)) && vsCan(m.k)) vsSend(m.k, int(m.r, 0, ROWS - 1) ? m.r : 2); return; }
    if (m.t === 'place') { if (own(TOWERS, m.k) && int(m.c, 0, COLS - 1) && int(m.r, 0, ROWS - 1) && canPlace(m.c, m.r) && S.sugar >= TOWERS[m.k].cost) place(m.k, m.c, m.r); return; }
    const w = S.tw.find(q => q.id === m.id); if (!w) return;
    if (m.t === 'up' && upCost(w) && S.sugar >= upCost(w)) upgrade(w); else if (m.t === 'sell') sell(w);
    return;
  }
  // 以下是加入者收到房主的訊息
  if (m.t === 'cfg' || m.t === 'start') {
    const c = m.c; if (!(NET.on || NET.st === 'hi') || !c || !int(c.lv, 0, LEVELS.length - 1) || !own(VMAP, String(c.min)) || !int(c.bal, 0, 2) || !int(c.amt, 0, 2)) return;
    const cfg = { lv: c.lv, min: c.min, bal: c.bal, amt: c.amt, flip: !!c.flip };
    if (m.t === 'start') { NET.on = true; force(() => { NET.cfg = cfg; NET.mid = m.m; startVersus(); }); return; }
    NET.cfg = cfg; if (!NET.on) { NET.on = true; force(() => { G.scr = 'vs'; }); } return;
  }
  if (m.t === 'lobby') { if (NET.on) force(() => { G.scr = 'vs'; }); return; }
  if (m.t === 's' && play && S.mid === m.m) { try { netApply(m); } catch (e) { /* 壞掉的封包直接略過 */ } }
}

// ---------- 房主 ----------
function netStart() { NET.mid++; const c = SAVE.vs; nsend({ t: 'start', m: NET.mid, c }); force(startVersus); }
function netAgain(swap) { if (!NET.host) return nsend({ t: 'again', swap }); if (swap) { SAVE.vs.flip = !SAVE.vs.flip; save(); } netStart(); }
function netLobby() { nsend({ t: 'lobby' }); go(() => { G.scr = 'vs'; }); }
function netTick(dt) {
  if (NET.st === 'find') for (const ip in NET.rooms) if (G.t - NET.rooms[ip] > 4) delete NET.rooms[ip];
  if (!NET.on || !NET.host) return;
  if (G.scr === 'vs') { const c = JSON.stringify(SAVE.vs); if (c !== NET.sent) { NET.sent = c; nsend({ t: 'cfg', c: SAVE.vs }); } return; }
  if (G.scr !== 'play' || !S || !S.vs || S.told || S.paused) return;
  NET.tk -= dt; if (NET.tk > 0 && !S.over) return; NET.tk = NRATE; if (S.over) S.told = true;
  const v = S.vs;
  nsend({ t: 's', m: S.mid, T: S.t, su: S.sugar, ck: S.cake, en: v.en, pr: v.prep, le: v.left, lv: v.lv, cd: v.cd, da: v.dash, ru: v.rush, se: v.sent, fe: v.fed,
    tw: S.tw.map(w => [w.id, T_ORDER.indexOf(w.k), w.c, w.r, w.lv, w.nap > 0 ? w.nap : 0, w.rec > 0 ? 1 : 0, w.boost ? 1 : 0, w.paid, Math.round(w.hp), w.bitten > 0 ? 1 : 0, TOWERS[w.k].trap ? w.cd : 0]),
    fo: S.fo.map(f => [f.id, F_ORDER.indexOf(f.k), f.d, f.off, f.hp, f.max, (f.slow > 0 ? 1 : 0) + (f.stun > 0 ? 2 : 0) + (f.mark > 0 ? 4 : 0) + (f.sh > 0 ? 8 : 0) + (f.fade ? 16 : 0) + (f.jt > 0 ? 32 : 0) + (f.eat > 0 ? 64 : 0), f.love > 0 ? 1 : 0, f.r]),
    ev: NET.ev, ov: S.over ? S.over.vs : 0, sc: G.score });
  NET.ev = [];
}

// ---------- 加入者 ----------
function netApply(m) {
  const v = S.vs, num = (x, a, b) => { if (typeof x !== 'number' || !isFinite(x)) throw 0; return clamp(x, a, b); };
  const T = num(m.T, 0, 1e5); S.sugar = num(m.su, 0, 1e7); const ck = num(m.ck, 0, 10);
  v.en = num(m.en, 0, VMAX); v.prep = num(m.pr, -9, 99); v.left = num(m.le, 0, 999); v.lv = num(m.lv, 0, 6); v.dash = num(m.da, -9, 9); v.rush = !!m.ru; v.sent = num(m.se, 0, 1e5); v.fed = num(m.fe, 0, 1e5);
  v.cd = {}; for (const k in m.cd) if (own(VCARD, k) || own(VSKILL, k)) v.cd[k] = num(m.cd[k], -9, 60);
  const old = new Map(S.tw.map(w => [w.id, w]));
  S.tw = m.tw.slice(0, 66).map(a => {
    const k = T_ORDER[num(a[1], 0, T_ORDER.length - 1)], c = num(a[2], 0, COLS - 1), r = num(a[3], 0, ROWS - 1), lv = num(a[4], 1, 3); let w = old.get(a[0]); if (!TOWERS[k]) throw 0;
    if (!w) w = { id: a[0], k, c, r, x: cellX(c), y: cellY(r), born: 0, rec: 0, lv }; if (w.lv !== lv) { w.lv = lv; w.born = 0; } w.nap = num(a[5], 0, 9); if (a[6]) w.rec = .2; w.boost = !!a[7]; w.paid = num(a[8], 0, 1e5); w.hp = num(a[9], 0, 1e5); w.bitten = a[10] ? .15 : 0; w.cd = num(a[11], -99, 99); return w;
  });
  if (S.sel && !S.tw.includes(S.sel)) S.sel = null;
  const fold = new Map(S.fo.map(f => [f.id, f])), at = new Map();
  S.fo = m.fo.slice(0, 400).map(a => {
    const k = F_ORDER[num(a[1], 0, F_ORDER.length - 1)], d = num(a[2], 0, 1e4), hp = num(a[4], 0, 1e6); let f = fold.get(a[0]); if (!FOES[k]) throw 0;
    if (!f) f = { id: a[0], k, r: num(a[8], 0, ROWS - 1), d, off: num(a[3], -9, 9), t: Math.random() * 9, hit: 0, love: 0, x: -99, y: -99, left: true, jt: 0, hp }; if (hp < f.hp) f.hit = .12; f.hp = hp; f.max = num(a[5], 1, 1e6); f.slow = a[6] & 1; f.stun = a[6] & 2; f.mark = a[6] & 4; f.sh = a[6] & 8; f.fade = !!(a[6] & 16); f.eat = a[6] & 64; if (a[6] & 32) { if (!(f.jt > 0)) f.jt = .7; } else f.jt = 0; if (a[7]) f.love = .3; at.set(f.id, d); return f;
  });
  NET.buf.push({ T, at }); if (NET.buf.length > 30) NET.buf.shift();
  const want = T - NLAG; NET.ct = NET.ct === null || Math.abs(want - NET.ct) > .5 ? want : NET.ct + (want - NET.ct) * .06;
  if (ck < S.cake) { S.shake = .3; S.bite = .5; } S.cake = ck;
  for (const e of m.ev.slice(0, 240)) {
    if (e[0] === 'x') sfxSafe(e[1]); else if (e[0] === 'n') S.banner = { t: num(e[1], 0, 2), s: String(e[2]).slice(0, 12) };
    else if (e[0] === 'p') pop(num(e[1], -99, 999), num(e[2], -99, 999), String(e[3]).slice(0, 12), String(e[4])); else if (e[0] === 'b') burst(num(e[1], -99, 999), num(e[2], -99, 999), String(e[3]), num(e[4], 0, 20), num(e[5], 0, 200));
    else if (e[0] === 's') { const q = e[1]; if (own(TOWERS, q[0])) { const x = num(q[1], -99, 999), y = num(q[2], -99, 999), r = num(q[3], 0, ROWS - 1), h = num(q[4], -99, 999) >= 0; S.sh.push({ k: q[0], r, x, y, sx: x, sy: y, gy: cellY(r) - 10, tx: h ? q[4] : 0, ty: num(q[5], -99, 999), id: q[6], home: h, dur: num(q[7], 0, 1), p: 0 }); } }
    else if (e[0] === 'r') { const q = e[1], r = num(q[2], 0, ROWS - 1); if (own(TOWERS, q[0])) S.sh.push({ k: q[0], roll: 1, r, x: num(q[1], -99, 999), y: cellY(r), gy: cellY(r) }); }
    else if (e[0] === 'f') { const o = e[1], kd = o.kind; if (!['sleep', 'ring', 'zap', 'beam'].includes(kd) || (kd === 'sleep' && !own(FOES, o.k))) continue; const f = { kind: kd, k: o.k, left: !!o.left, c: String(o.c), vx: 0, vy: 0, x: num(o.x, -99, 999), y: num(o.y, -99, 999), l: num(o.l, .05, 2), m: num(o.m, .05, 2) }; if (kd === 'ring') f.R = num(o.R, 1, 300); if (kd === 'zap' || kd === 'beam') { f.x2 = num(o.x2, -99, 999); f.y2 = num(o.y2, -99, 999); } S.fx.push(f); }
  }
  if (m.ov === 'd' || m.ov === 'z') { S.over = { vs: m.ov, st: 0, win: true }; S.overT = 0; S.sel = S.pick = S.drag = null; G.score = [num(m.sc[0], 0, 999), num(m.sc[1], 0, 999)]; }
}
function sfxSafe(k) { if (['place', 'up', 'sell', 'hit', 'full', 'boom', 'puff', 'bite', 'wave', 'win', 'crunch'].includes(k)) sfx(k); }
// 加入者每格：只做補間與特效，不計算勝負
function netStep(dt) {
  if (S.over) { S.overT += dt; stepFx(dt); return; }
  if (S.shake > 0) S.shake -= dt; if (S.bite > 0) S.bite -= dt; if (S.banner && (S.banner.t += dt) > 2) S.banner = null;
  for (const w of S.tw) { w.born += dt; w.rec -= dt; }
  const B = NET.buf; if (NET.ct !== null) NET.ct += dt; while (B.length > 2 && B[1].T <= NET.ct) B.shift();
  for (const f of S.fo) {
    f.t += dt; f.hit -= dt; f.love -= dt; const a = B[0] && B[0].at.get(f.id), b = B[1] && B[1].at.get(f.id);
    if (a !== undefined && b !== undefined) f.d = a + (b - a) * clamp((NET.ct - B[0].T) / Math.max(.01, B[1].T - B[0].T), 0, 1.5); else if (b !== undefined) f.d = b;
    if (f.jt > 0) f.jt = Math.max(.01, f.jt - dt); f.x = SPX - f.d; f.y = cellY(f.r) + f.off - (f.jt > 0 ? Math.sin(f.jt / .7 * Math.PI) * 62 : 0);
  }
  for (const b of S.sh) {
    if (b.roll) { flyMove(b, dt, 260); continue; }
    if (b.home) { const f = S.fo.find(q => q.id === b.id); if (f) { b.tx = f.x; b.ty = f.y; } b.dur ? lob(b, dt) : homing(b, dt); continue; }
    flyMove(b, dt, 430); if (S.fo.some(f => f.r === b.r && !f.fade && f.x > b.x - 26 && f.x < b.x + 14)) b.dead = true;
  }
  S.sh = S.sh.filter(b => !b.dead); stepFx(dt);
}

// ---------- 玩家操作：本機直接做，加入者送給房主 ----------
const isGuest = () => NET.on && !NET.host && S && S.vs;
function doPlace(k, c, r) { if (!isGuest()) return place(k, c, r); if (S.sugar < TOWERS[k].cost || !canPlace(c, r)) { sfx('no'); return false; } nsend({ t: 'place', k, c, r }); return true; }
function doUp(w) { if (!isGuest()) return upgrade(w); if (!upCost(w) || S.sugar < upCost(w)) return sfx('no'); nsend({ t: 'up', id: w.id }); }
function doSell(w) { if (!isGuest()) return sell(w); nsend({ t: 'sell', id: w.id }); S.sel = null; }
function doSend(k) { if (!isGuest()) return vsSend(k, S.zr); if (!vsCan(k)) return sfx('no'); nsend({ t: 'send', k, r: S.zr }); sfx('tap'); }
function doPause(b) { S.paused = b; if (NET.on && S.vs) nsend({ t: 'pause', b }); }

// ---------- 畫面 ----------
function drawVsMode() {
  drawNight(); topBar('雙人對戰', 'title'); const w = Math.min(380, (W - 90) / 2), h = 380, y = 110, ok = hasNet();
  [['同一台手機', '左右兩邊各坐一人，一起按', () => go(() => { G.score = [0, 0]; G.scr = 'vs'; }), '#ffe9c2'], ['Wi-Fi 連線', ok ? '兩台手機連同一個 Wi-Fi 或熱點' : '安裝 App 版才能連線', () => ok && go(() => { netReset('idle'); G.scr = 'net'; }), '#dbe9ff']].forEach((q, i) => {
    const x = i ? CX + 15 : CX - 15 - w, d = pressed(x, y, w, h) ? 4 : 0, m = x + w / 2; card(x, y + d, w, h, i && !ok ? '#b9aec4' : q[3]);
    const ph = (a, b, s) => { box(a - 62 * s, b - 36 * s, 124 * s, 72 * s, 12, '#3a2553', 5); box(a - 52 * s, b - 28 * s, 104 * s, 56 * s, 6, i ? '#8fb58a' : '#7d6bb5', 3); };
    if (!i) { ph(m, y + 130 + d, 1.9); drawTower('lily', m - 48, y + 128 + d, 1.25, { t: G.t, look: 2 }); drawFoe('cap', m + 48, y + 130 + d, 1.2, G.t, { left: 1 }); }
    else { ph(m - w * .25, y + 146 + d, 1.05); ph(m + w * .25, y + 146 + d, 1.05); drawTower('hydra', m - w * .25, y + 144 + d, .95, { t: G.t, look: 2 }); drawFoe('boss', m + w * .25, y + 146 + d, .95, G.t, { left: 1 }); wifi(m, y + 92 + d, 1); }
    text(q[0], m, y + 272 + d, 30, INK, 'center'); text(q[1], m, y + 318 + d, 16, '#6a567a', 'center'); hit(x, y, w, h, q[2]);
  });
}
function wifi(x, y, s) { const n = Math.floor(G.t * 2.5) % 4; at(x, y, s, () => { [10, 20, 30].forEach((r, i) => { arc(0, 0, r, Math.PI * 1.25, Math.PI * 1.75, INK, 10); arc(0, 0, r, Math.PI * 1.25, Math.PI * 1.75, i < n ? BUTTER : '#fff', 5); }); circ(0, 0, 5, BUTTER, 4); }); }
function drawNet() {
  drawNight(); topBar('Wi-Fi 對戰', 'vsmode'); hit(18, 14, 50, 44, NET.st === 'idle' ? to('vsmode') : netLeave);
  const w = Math.min(W - 60, 860), x = CX - w / 2, y = 92, h = 400; card(x, y, w, h);
  if (NET.st === 'idle') {
    if (NET.msg) { const q = textW(NET.msg, 16) + 36; box(CX - q / 2, y + 22, q, 36, 12, '#ffd0d0', 3.5); text(NET.msg, CX, y + 41, 16, INK, 'center'); }
    drawTower('lily', CX - w * .23, y + 146, 1.7, { t: G.t, look: 3 }); drawFoe('slipper', CX + w * .23, y + 146, 1.6, G.t, { left: 1 });
    btn(CX - w * .23 - 130, y + 220, 260, 70, '開房間', () => netHost(), BUTTER, { size: 28 }); btn(CX + w * .23 - 130, y + 220, 260, 70, '找房間', () => netFind(), MINT, { size: 28 });
    text('一台開房間，另一台找房間就會連上', CX, y + 330, 18, INK, 'center'); text('兩台要連同一個 Wi-Fi；沒有 Wi-Fi 時，一台開熱點給另一台連也可以', CX, y + 362, 15, '#6a567a', 'center'); return;
  }
  if (NET.st === 'host') {
    text(NET.msg || '等待對方加入' + '.'.repeat(1 + Math.floor(G.t * 2) % 3), CX, y + 44, 22, INK, 'center'); wifi(CX, y + 116, 1.2);
    box(CX - 170, y + 146, 340, 130, 18, BUTTER, 6); text(roomName(NET.ip), CX, y + 176, 20, INK, 'center'); text('房號 ' + roomNo(NET.ip), CX, y + 228, 50, INK, 'center');
    text('請對方按「找房間」，點你的房間；看不到就輸入房號', CX, y + 312, 17, INK, 'center'); text('連不上時：確認同一個 Wi-Fi，訪客網路常會擋手機互連，可改用熱點', CX, y + 346, 14, '#6a567a', 'center'); return;
  }
  if (NET.st === 'join' || NET.st === 'hi') { wifi(CX, y + 190, 2); text('連線中…', CX, y + 260, 28, INK, 'center'); return; }
  // 找房間：左邊清單、右邊輸入房號
  const lw = w * .54, rx = x + lw + 20, rw = w - lw - 44, ips = Object.keys(NET.rooms).sort(); text('附近的房間', x + 28, y + 34, 20, INK); wifi(x + lw - 26, y + 48, .7);
  if (!ips.length) { drawFoe('clock', x + lw / 2, y + 190, 1.6, G.t, {}); text('正在找' + '.'.repeat(1 + Math.floor(G.t * 2) % 3), x + lw / 2, y + 280, 19, '#6a567a', 'center'); }
  ips.slice(0, 4).forEach((ip, i) => btn(x + 26, y + 66 + i * 78, lw - 44, 60, roomName(ip) + '　房號 ' + roomNo(ip), () => netJoin(ip), MINT, { size: 21 }));
  box(rx, y + 18, rw, h - 40, 16, '#efe4ff', 4); text('或輸入房號', rx + rw / 2, y + 42, 17, INK, 'center'); box(rx + 24, y + 60, rw - 48, 46, 10, '#fff', 4); text(NET.num || '– – –', rx + rw / 2, y + 84, 28, NET.num ? INK : '#b9aec4', 'center');
  const bw = (rw - 48 - 16) / 3; '123456789←0→'.split('').forEach((c, i) => {
    const bx = rx + 24 + (i % 3) * (bw + 8), by = y + 120 + Math.floor(i / 3) * 62, okk = +NET.num >= 1 && +NET.num <= 254;
    btn(bx, by, bw, 46, c === '←' ? '刪' : c === '→' ? '加入' : c, () => { if (c === '←') NET.num = NET.num.slice(0, -1); else if (c === '→') { if (okk) netJoin(NET.ip.split('.').slice(0, 3).join('.') + '.' + +NET.num); } else if (NET.num.length < 3) NET.num += c; }, c === '→' ? BUTTER : c === '←' ? '#f7a8c4' : '#fff', { size: 19, off: c === '→' && !okk });
  });
}
