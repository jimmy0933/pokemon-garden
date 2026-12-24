'use strict';
const G = { scr: 'title', t: 0, btns: [], mx: -9, my: -9, down: null, fade: null, dexTab: 0, dexSel: [0, 0], dexLv: 1, dexAct: 0, from: 'title', toast: null, ask: false };
let S = null;
const cellX = c => c * CELL + CELL / 2, cellY = r => r * CELL + CELL / 2;

function buildPath(lv) {
  const p = LEVELS[lv].path.map(q => [cellX(q[0]), cellY(q[1])]), seg = []; let len = 0;
  for (let i = 1; i < p.length; i++) { const d = Math.abs(p[i][0] - p[i-1][0]) + Math.abs(p[i][1] - p[i-1][1]); seg.push({ a: p[i-1], b: p[i], d, s: len }); len += d; }
  return { p, seg, len };
}
function posAt(path, d) {
  d = clamp(d, 0, path.len); const s = path.seg.find(q => d <= q.s + q.d) || path.seg[path.seg.length - 1], f = (d - s.s) / s.d;
  return { x: s.a[0] + (s.b[0] - s.a[0]) * f, y: s.a[1] + (s.b[1] - s.a[1]) * f, dx: Math.sign(s.b[0] - s.a[0]) };
}
function roadCells(lv) {
  const set = new Set(), p = LEVELS[lv].path;
  for (let i = 1; i < p.length; i++) { let [x, y] = p[i-1]; const [a, b] = p[i]; set.add(x + ',' + y); while (x !== a || y !== b) { x += Math.sign(a - x); y += Math.sign(b - y); set.add(x + ',' + y); } }
  return set;
}
const towersFor = lv => T_ORDER.slice(0, UNLOCK[lv]);

function startLevel(lv) {
  const d = Object.assign({}, diffNow()), taken = roadCells(lv); LEVELS[lv].block.forEach(b => taken.add(b.join(',')));
  S = { lv, d, diff: SAVE.diff, t: 0, path: buildPath(lv), taken, sugar: Math.round((170 + lv * 12) * d.sugar), cake: d.cake, cakeMax: d.cake, wave: 0, waves: LEVELS[lv].waves,
    next: 14, queue: [], qT: 0, tw: [], fo: [], sh: [], fx: [], pops: [], pick: null, drag: null, vs: null, nid: 0, sel: null, speed: 1, paused: false, over: null, overT: 0, tip: 9, banner: null, shake: 0, bite: 0 };
  G.scr = 'play';
}
function waveList(lv, w) {
  const L = LEVELS[lv], n = Math.round(5 + w * 1.25 + lv * .5), out = [];
  // 新的殭屍種類隨波次逐步加入
  const open = L.pool.slice(0, Math.max(1, Math.ceil(L.pool.length * Math.min(1, (w + 1) / (L.waves * .6)))));
  if (w > 0 && !open.includes(L.pool[L.pool.length - 1]) && w >= 1) open.push(L.pool[L.pool.length - 1]);
  for (let i = 0; i < n; i++) out.push(open[Math.floor(Math.random() * open.length)]);
  if (L.boss && w === L.waves - 1) for (let i = 0; i < L.boss; i++) out.splice(Math.floor(n * (i + 1) / (L.boss + 1)), 0, 'boss');
  return out;
}
function callWave() {
  if (!S || S.over || S.wave >= S.waves || S.queue.length) return;
  if (S.wave > 0 && S.next > 1) { const b = Math.round(S.next * 1.5); S.sugar += b; pop(COLS * CELL / 2, 60, '提早開始 +' + b, BUTTER); }
  S.queue = waveList(S.lv, S.wave); S.wave++; S.qT = 0; S.next = 0; S.banner = { t: 0, s: S.wave === S.waves ? '最後一波！' : '第 ' + S.wave + ' 波' }; sfx('wave');
}
function spawn(k, d) {
  const F = FOES[k], hp = F.hp * S.d.hp * (S.vs ? vsHp(S.vs) : 1 + (S.wave - 1) * .1 + S.lv * .06);
  S.fo.push({ id: ++S.nid, k, d: d || 0, hp, max: hp, slow: 0, t: Math.random() * 9, hit: 0, left: false, x: -99, y: -99, off: (Math.random() - .5) * 12 });
  if (!S.vs && !SAVE.dex[k]) { SAVE.dex[k] = 1; save(); G.toast = { k, t: 3 }; }
}
function pop(x, y, s, c) { netLog(['p', x, y, s, c]); S.pops.push({ x, y, s, c, l: 1 }); }
function addFx(o) { netLog(['f', o]); S.fx.push(o); }
function burst(x, y, c, n, v) { netLog(['b', x, y, c, n, v]); for (let i = 0; i < n; i++) { const a = Math.random() * TAU, q = v * (.4 + Math.random()); S.fx.push({ x, y, vx: Math.cos(a) * q, vy: Math.sin(a) * q, l: .5, m: .5, c, r: 2 + Math.random() * 4 }); } }
function feed(f, dmg, fl) {
  if (f.hp <= 0) return; const F = FOES[f.k], love = fl === F.love;
  if (F.armor) dmg = Math.max(dmg * .25, dmg - F.armor);
  f.hp -= dmg * (love ? 1.5 : 1); f.hit = .12; f.love = love ? .4 : f.love;
  if (f.hp <= 0) {
    const g = Math.max(1, Math.round(F.gold * S.d.sugar * (S.vs ? VT.gold : 1))); S.sugar += g; pop(f.x, f.y - 30, '+' + g, '#fff'); sfx('full'); if (S.vs) S.vs.fed++; else SAVE.fed[f.k] = (SAVE.fed[f.k] || 0) + 1;
    addFx({ kind: 'sleep', k: f.k, x: f.x, y: f.y, l: 1.1, m: 1.1, left: f.left, vx: 0, vy: 0 });
    if (F.split) { spawn('mini', Math.max(0, f.d - 14)); spawn('mini', f.d + 10); }
  }
}
const rangeOf = w => (TOWERS[w.k].range || 0) * LV_RANGE[w.lv - 1];
const upCost = w => w.lv >= 3 ? 0 : Math.round(TOWERS[w.k].cost * (w.lv === 1 ? .9 : 1.5) / 5) * 5;
const sellVal = w => Math.round(w.paid * .7);
function canPlace(c, r) { return c >= 0 && r >= 0 && c < COLS && r < ROWS && !S.taken.has(c + ',' + r) && !S.tw.some(w => w.c === c && w.r === r); }
function place(k, c, r) {
  const T = TOWERS[k]; if (S.sugar < T.cost || !canPlace(c, r)) { sfx('no'); return false; }
  S.sugar -= T.cost; S.tw.push({ id: ++S.nid, k, c, r, x: cellX(c), y: cellY(r), lv: 1, paid: T.cost, cd: T.every ? T.every : .3, born: 0, rec: 0 }); burst(cellX(c), cellY(r) + 18, '#fff', 8, 80); sfx('place'); return true;
}
function upgrade(w) { const c = upCost(w); if (!c || S.sugar < c) { sfx('no'); return; } S.sugar -= c; w.paid += c; w.lv++; w.born = 0; burst(w.x, w.y, BUTTER, 16, 120); sfx('up'); }
function sell(w) { S.sugar += sellVal(w); pop(w.x, w.y - 20, '+' + sellVal(w), BUTTER); S.tw.splice(S.tw.indexOf(w), 1); S.sel = null; sfx('sell'); }

function step(dt) {
  if (!S || S.paused) return; if (NET.on && !NET.host && S.vs) return netStep(dt);
  if (S.over) { S.overT += dt; stepFx(dt); return; }
  S.t += dt; S.tip -= dt; if (S.shake > 0) S.shake -= dt; if (S.bite > 0) S.bite -= dt; if (S.banner && (S.banner.t += dt) > 2) S.banner = null;
  // 波次
  if (S.vs) vsStep(dt);
  else if (S.queue.length) { S.qT -= dt; if (S.qT <= 0) { const k = S.queue.shift(); spawn(k); S.qT = (k === 'boss' ? 2.2 : Math.max(.55, 1.15 - S.lv * .04)) / S.d.sp; if (!S.queue.length) S.next = 16; } }
  else if (S.wave < S.waves) { S.next -= dt; if (!S.fo.length && S.wave > 0) S.next = Math.min(S.next, 5); if (S.next <= 0) callWave(); }
  // 殭屍
  for (const f of S.fo) {
    const F = FOES[f.k]; f.t += dt; f.hit -= dt; f.slow -= dt; f.love -= dt;
    let v = F.sp * S.d.sp * (f.slow > 0 ? .5 : 1) * (S.vs && S.vs.dash > 0 ? 1.55 : 1);
    if (!F.haste && S.fo.some(o => FOES[o.k].haste && o.hp > 0 && Math.hypot(o.x - f.x, o.y - f.y) < 95)) v *= 1.4;
    if (f.push > 0) { const m = Math.min(f.push, 170 * dt); f.push -= m; f.d = Math.max(0, f.d - m); } else f.d += v * dt;
    const p = posAt(S.path, f.d); f.x = p.x; f.y = p.y + f.off; if (p.dx) f.left = p.dx < 0;
    if (f.d >= S.path.len - 18) { f.gone = true; S.cake -= F.bite || 1; S.shake = .3; S.bite = .5; burst(f.x, f.y, '#ffe3a8', 12, 120); sfx('bite'); }
  }
  // 甜點
  for (const w of S.tw) {
    const T = TOWERS[w.k]; w.born += dt; w.rec -= dt; if (w.nap > 0) { w.nap -= dt; continue; } if (T.boost) continue;
    if (T.gain) { if (S.wave > 0 && (w.cd -= dt) <= 0) { w.cd = T.every; const g = Math.round(T.gain * [1, 1.7, 2.6][w.lv - 1] * S.d.sugar); S.sugar += g; w.rec = .2; pop(w.x, w.y - 30, '+' + g, '#fff'); } continue; }
    let b = 1; for (const o of S.tw) if (o.k === 'candle' && !(o.nap > 0) && Math.hypot(o.x - w.x, o.y - w.y) < rangeOf(o)) b = Math.max(b, 1 + TOWERS.candle.boost * o.lv);
    w.boost = b > 1; w.cd -= dt * b; if (w.cd > 0) continue;
    const R = rangeOf(w), inR = S.fo.filter(f => f.hp > 0 && !f.gone && f.d > 20 && Math.hypot(f.x - w.x, f.y - w.y) < R); if (!inR.length) { w.cd = 0; continue; }
    inR.sort((a, c) => c.d - a.d); const dmg = T.dmg * LV_DMG[w.lv - 1]; w.cd = T.rate; w.rec = .2;
    if (T.push) { addFx({ kind: 'ring', x: w.x, y: w.y, R, l: .4, m: .4, c: '#fbd0e8', vx: 0, vy: 0 }); sfx('puff'); for (const f of inR) { feed(f, dmg, T.fl); if (!FOES[f.k].immune) f.push = Math.max(f.push || 0, FOES[f.k].big ? 6 : T.push + w.lv * 5); } }
    else if (T.chain) { let cur = inR[0], from = w; const done = new Set(); for (let i = 0; i < T.chain + w.lv - 1 && cur; i++) { addFx({ kind: 'zap', x: from.x, y: from.y - 6, x2: cur.x, y2: cur.y, l: .22, m: .22, vx: 0, vy: 0 }); feed(cur, dmg * Math.pow(.85, i), T.fl); done.add(cur); from = cur; cur = S.fo.filter(f => !done.has(f) && f.hp > 0 && f.d > 20 && Math.hypot(f.x - from.x, f.y - from.y) < 95)[0]; } sfx('hit'); }
    else S.sh.push({ k: w.k, x: w.x, y: w.y - 10, sx: w.x, sy: w.y - 10, f: inR[0], tx: inR[0].x, ty: inR[0].y, dmg, T, lv: w.lv, p: 0, dur: T.splash ? .6 : 0 }), netLog(['s', [w.k, w.x, w.y - 10, inR[0].x, inR[0].y, inR[0].id, T.splash ? .6 : 0]]);
  }
  // 飛行中的點心
  for (const b of S.sh) {
    if (b.f.hp > 0 && !b.f.gone) { b.tx = b.f.x; b.ty = b.f.y; }
    if (b.dur) { b.p += dt / b.dur; const q = Math.min(1, b.p); b.x = b.sx + (b.tx - b.sx) * q; b.y = b.sy + (b.ty - b.sy) * q - Math.sin(q * Math.PI) * 70; if (b.p < 1) continue; b.dead = true; const r = b.T.splash * (1 + (b.lv - 1) * .15); for (const f of S.fo.slice()) if (!f.gone && Math.hypot(f.x - b.tx, f.y - b.ty) < r) feed(f, b.dmg, b.T.fl); addFx({ kind: 'ring', x: b.tx, y: b.ty, R: r, l: .3, m: .3, c: '#fff', vx: 0, vy: 0 }); burst(b.tx, b.ty, '#fff', 10, 120); sfx('boom'); continue; }
    const a = Math.atan2(b.ty - b.y, b.tx - b.x), m = 430 * dt; if (Math.hypot(b.tx - b.x, b.ty - b.y) > m + 8) { b.x += Math.cos(a) * m; b.y += Math.sin(a) * m; continue; }
    b.dead = true; if (b.f.hp > 0 && !b.f.gone) { feed(b.f, b.dmg, b.T.fl); if (b.T.slow && !FOES[b.f.k].immune) b.f.slow = b.T.slow + b.lv * .4; burst(b.tx, b.ty, { pudding: '#c26f38', ice: '#8fd6f5', popcorn: '#ffeeb0' }[b.k], 4, 80); sfx('hit'); }
  }
  S.sh = S.sh.filter(b => !b.dead); S.fo = S.fo.filter(f => f.hp > 0 && !f.gone); stepFx(dt);
  if (S.vs) { if (S.cake <= 0) { S.cake = 0; vsEnd('z'); } else if (S.vs.left <= 0) vsEnd('d'); }
  else if (S.cake <= 0) { S.cake = 0; end(false); } else if (S.wave >= S.waves && !S.queue.length && !S.fo.length) end(true);
}
function stepFx(dt) {
  for (const f of S.fx) { f.l -= dt; f.x += f.vx * dt; f.y += f.vy * dt; } S.fx = S.fx.filter(f => f.l > 0);
  for (const p of S.pops) { p.l -= dt; p.y -= 28 * dt; } S.pops = S.pops.filter(p => p.l > 0);
}
function end(win) {
  S.overT = 0; S.sel = S.pick = null; const st = !win ? 0 : S.cake === S.cakeMax ? 3 : S.cake >= S.cakeMax / 2 ? 2 : 1;
  S.over = { win, st, unlock: null }; sfx(win ? 'win' : 'lose'); save(); if (!win) return;
  if (S.lv + 1 > SAVE.cleared) { SAVE.cleared = S.lv + 1; if (S.lv + 1 < LEVELS.length && UNLOCK[S.lv + 1] > UNLOCK[S.lv]) S.over.unlock = T_ORDER[UNLOCK[S.lv + 1] - 1]; }
  const m = SAVE.stars[S.diff] = SAVE.stars[S.diff] || {}; m[S.lv] = Math.max(m[S.lv] || 0, st); save();
}
