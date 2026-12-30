'use strict';
const G = { scr: 'title', t: 0, btns: [], mx: -9, my: -9, down: null, fade: null, dexTab: 0, dexSel: [0, 0], dexLv: 1, dexAct: 0, from: 'title', toast: null, ask: false };
let S = null;
const cellX = c => c * CELL + CELL / 2, cellY = r => r * CELL + CELL / 2;

const SPX = COLS * CELL + 44, LANE = SPX + 24, PORTAL = COLS * CELL + 38, TREE_X = -34; // 夢境門、果樹的位置
const rowsOf = lv => LEVELS[lv].rows || [0, 1, 2, 3, 4];

const towersFor = lv => T_ORDER.slice(0, UNLOCK[lv]);

// 每關的殭屍種類隨難度增減：角色數量 4 時最多 4 種，超過 8 時每多 2 種角色就多混進 1 種已登場的殭屍
function poolOf(lv, amt) {
  const P = LEVELS[lv].pool; if (amt < 8) { const top = P.filter(k => firstLv(k) === lv + 1).concat(P.filter(k => firstLv(k) !== lv + 1)).slice(0, amt); return P.filter(k => top.includes(k)); }
  return P.concat(F_ORDER.filter(k => k !== 'mini' && !FOES[k].big && !P.includes(k) && firstLv(k) <= lv + 1).sort((a, b) => firstLv(b) - firstLv(a)).slice(0, Math.floor((amt - 8) / 2)));
}
function startLevel(lv) {
  const d = Object.assign({}, diffNow()), taken = new Set((LEVELS[lv].block || []).map(b => b.join(','))), rows = rowsOf(lv);
  for (let r = 0; r < ROWS; r++) if (!rows.includes(r)) for (let c = 0; c < COLS; c++) taken.add(c + ',' + r);
  S = { lv, d, diff: SAVE.diff, t: 0, taken, rows, last: [], sugar: Math.round((175 + lvPow(lv) * 9) * d.sugar), drip: 0, cake: d.cake, cakeMax: d.cake, wave: 0, waves: LEVELS[lv].waves,
    deck: deckFor(towersFor(lv), d.amt), pool: poolOf(lv, d.amt), next: 20, queue: [], qT: 0, tw: [], fo: [], sh: [], fx: [], pops: [], pick: null, drag: null, vs: null, zr: 2, nid: 0, sel: null, speed: 1, paused: false, over: null, overT: 0, tip: 10, banner: null, shake: 0, bite: 0 };
  SP.clear(); G.scr = 'play';
}
// 第二章的成長放緩，靠更多殭屍種類提高變化
const lvPow = lv => lv < 10 ? lv : 7 + (lv - 10) * .45;
function waveList(lv, w) {
  const L = LEVELS[lv], out = []; let b = BAL.base + w * BAL.wave + lvPow(lv) * BAL.lv; if (w === L.waves - 1) b *= 1.3;
  // 新的殭屍種類隨波次逐步加入
  const P = S.pool, open = P.slice(0, Math.max(1, Math.ceil(P.length * Math.min(1, (w + 1) / (L.waves * .55)))));
  while (b > .3) { const k = open[Math.floor(Math.random() * open.length)]; out.push(k); b -= FOES[k].w; }
  if (L.boss && w === L.waves - 1) L.boss.forEach((k, i) => out.splice(Math.floor(out.length * (i + 1) / (L.boss.length + 1)), 0, k));
  return out;
}
const BAL = { base: 2, wave: 1.15, lv: .55, hpw: .09, hpl: .05, drip: 2.4 };
// 輪流出現在不同排，避免全擠在同一條
function freeRow() { const c = S.rows.filter(r => !S.last.includes(r)), r = c[Math.floor(Math.random() * c.length)]; S.last.push(r); if (S.last.length > S.rows.length - 2) S.last.shift(); return r; }
function callWave() {
  if (!S || S.over || S.wave >= S.waves || S.queue.length) return;
  if (S.wave > 0 && S.next > 1) { const b = Math.round(S.next * 1.5); S.sugar += b; pop(COLS * CELL / 2, 40, '提早開始 +' + b, BUTTER); }
  S.queue = waveList(S.lv, S.wave); S.wave++; S.qT = 0; S.next = 0; S.banner = { t: 0, s: S.wave === S.waves ? '最後一波！' : '第 ' + S.wave + ' 波' }; sfx('wave');
}
function spawn(k, r, d) {
  const F = FOES[k], m = S.d.hp * (S.vs ? vsHp(S.vs) : (1 + (S.wave - 1) * BAL.hpw + lvPow(S.lv) * BAL.hpl) * (LEVELS[S.lv].hp || 1)), hp = F.hp * m;
  const f = { id: ++S.nid, k, r, d: d || 0, hp, max: hp, sh: (F.shield || 0) * m, slow: 0, t: Math.random() * 9, age: 0, act: (F.nap || F.heal || F.call || 0) * .6, hit: 0, mark: 0, markV: 1, stun: -9, jt: 0, eat: 0, left: true, x: SPX - (d || 0), y: cellY(r), off: (Math.random() - .5) * 10 };
  S.fo.push(f); if (!S.vs && !SAVE.dex[k]) { SAVE.dex[k] = 1; save(); G.toast = { k, t: 3.5 }; } return f;
}
function pop(x, y, s, c) { netLog(['p', x, y, s, c]); S.pops.push({ x, y, s, c, l: 1 }); }
function addFx(o) { netLog(['f', o]); S.fx.push(o); }
function burst(x, y, c, n, v) { netLog(['b', x, y, c, n, v]); for (let i = 0; i < n; i++) { const a = Math.random() * TAU, q = v * (.4 + Math.random()); S.fx.push({ x, y, vx: Math.cos(a) * q, vy: Math.sin(a) * q, l: .5, m: .5, c, r: 2 + Math.random() * 4 }); } }
// thru：1 無視枕頭和雨傘、2 只繞過雨傘
function feed(f, dmg, fl, thru) {
  if (f.hp <= 0 || f.fade) return; const F = FOES[f.k], love = fl === F.love;
  if (f.mark > 0) dmg *= f.markV; if (love) { dmg *= 1.5; f.love = .4; }
  if (F.armor && thru !== 1) dmg = Math.max(dmg * .25, dmg - F.armor);
  f.hit = .12; if (f.sh > 0 && !thru) { f.sh -= dmg; if (f.sh <= 0) { f.sh = 0; burst(f.x - 20, f.y - 10, '#ffd95e', 14, 130); sfx('boom'); } return; }
  f.hp -= dmg;
  if (f.hp <= 0) {
    let luck = 1; for (const w of S.tw) if (w.k === 'clover' && !(w.nap > 0) && w.r === f.r) luck = Math.max(luck, 1 + TOWERS.clover.luck * (1 + (w.lv - 1) * .5));
    const g = Math.max(1, Math.round(F.gold * S.d.sugar * (S.vs ? VT.gold : 1) * luck)); S.sugar += g; pop(f.x, f.y - 30, '+' + g, '#fff'); sfx('full'); if (S.vs) S.vs.fed++; else SAVE.fed[f.k] = (SAVE.fed[f.k] || 0) + 1;
    addFx({ kind: 'sleep', k: f.k, x: f.x, y: f.y, l: 1.1, m: 1.1, left: true, vx: 0, vy: 0 });
    if (F.split) { spawn('mini', f.r, Math.max(0, f.d - 16)); spawn('mini', f.r, f.d + 12); }
  }
}
const hpMax = w => (TOWERS[w.k].hp || T_HP) * LV_HP[w.lv - 1];
const rangeOf = w => TOWERS[w.k].range ? TOWERS[w.k].range * LV_RANGE[w.lv - 1] : 9999;
const upCost = w => w.lv >= 3 ? 0 : Math.round(TOWERS[w.k].cost * (w.lv === 1 ? .9 : 1.5) / 5) * 5;
const sellVal = w => Math.round(w.paid * .7);
function canPlace(c, r) { return c >= 0 && r >= 0 && c < COLS && r < ROWS && !S.taken.has(c + ',' + r) && !S.tw.some(w => w.c === c && w.r === r); }
function place(k, c, r) {
  const T = TOWERS[k]; if (S.sugar < T.cost || !canPlace(c, r)) { sfx('no'); return false; }
  S.sugar -= T.cost; S.tw.push({ id: ++S.nid, k, c, r, x: cellX(c), y: cellY(r), lv: 1, hp: T.hp || T_HP, paid: T.cost, cd: T.every ? T.every * .6 : T.trap ? 1 : .3, bitten: 0, born: 0, rec: 0 }); burst(cellX(c), cellY(r) + 18, '#fff', 8, 80); sfx('place'); return true;
}
function upgrade(w) { const c = upCost(w); if (!c || S.sugar < c) { sfx('no'); return; } S.sugar -= c; w.paid += c; w.lv++; w.hp = hpMax(w); w.born = 0; burst(w.x, w.y, BUTTER, 16, 120); sfx('up'); }
function sell(w) { S.sugar += sellVal(w); pop(w.x, w.y - 20, '+' + sellVal(w), BUTTER); S.tw.splice(S.tw.indexOf(w), 1); S.sel = null; sfx('sell'); }

function shoot(w, T, r, dmg, f) { // f 有值時追著牠飛（拋物線、狙擊）
  const y = w.y - 10, dur = T.splash ? .85 : 0; S.sh.push({ k: w.k, r, x: w.x + 16, y, sx: w.x + 16, sy: y, gy: cellY(r) - 10, f, tx: f ? f.x : 0, ty: f ? f.y : 0, dmg, T, lv: w.lv, p: 0, dur });
  netLog(['s', [w.k, w.x + 16, y, r, f ? f.x : -1, f ? f.y : 0, f ? f.id : 0, dur]]);
}
const flyMove = (b, dt, sp) => { b.x += sp * dt; b.y += (b.gy - b.y) * Math.min(1, dt * 9); if (b.x > PORTAL) b.dead = true; };
const seen = f => f.hp > 0 && !f.gone && !f.fade && f.d > 26;
const BURST = { lily: '#fff', mint: '#a5ead0', foxtail: '#ffe08a', pomeg: '#ff5f7d', lavender: '#b39af5', clover: '#b5ec9a', euca: '#c9ebe0', bamboo: '#a5d468' };
function hitFoe(b, f) {
  const T = b.T, F = FOES[f.k]; if (T.mark) { f.markV = Math.max(f.mark > 0 ? f.markV : 1, 1 + T.mark + b.lv * .05); f.mark = 3; }
  const shut = f.sh > 0 && !T.snipe;
  if (T.stun && !shut && !F.immune && f.stun < -1.6) f.stun = (T.stun + b.lv * .25) * (F.big ? .4 : 1);
  if (T.slow && !shut && !F.immune) f.slow = T.slow + b.lv * .4;
  feed(f, b.dmg, T.fl, T.snipe); burst(f.x - 8, b.y, BURST[b.k] || '#fff', 4, 80); sfx('hit');
}
function foeStep(f, dt) {
  const F = FOES[f.k]; f.t += dt; f.age += dt; f.hit -= dt; f.slow -= dt; f.love -= dt; f.mark -= dt; f.stun -= dt; f.eat -= dt;
  if (F.fade) f.fade = f.age > 2.5 && f.age % 6 < 2.2;
  const dash = S.vs && S.vs.dash > 0 ? 1.55 : 1; let v = F.sp * S.d.sp * (f.slow > 0 ? .5 : 1) * dash;
  if (!F.haste && S.fo.some(o => FOES[o.k].haste && o.hp > 0 && Math.hypot(o.x - f.x, o.y - f.y) < 125)) v *= 1.4;
  if (f.stun <= 0) {
    let w = null; if (!F.fly && !(f.jt > 0)) for (const q of S.tw) if (q.r === f.r && f.x - q.x < 50 && f.x - q.x > -14 && (!w || q.x > w.x)) w = q;
    if (f.push > 0) { const m = Math.min(f.push, 170 * dt); f.push -= m; f.d = Math.max(0, f.d - m); }
    else if (f.jt > 0) { f.jt -= dt; f.d += 112 / .7 * dt; }
    else if (w && F.jump && !f.jumped) { f.jumped = 1; f.jt = .7; sfx('puff'); }
    else if (w) { w.hp -= (F.eat || 24) * dt * (f.slow > 0 ? .6 : 1) * dash; w.bitten = .15; f.eat = .2; f.crT = (f.crT || 0) - dt; if (f.crT <= 0) { f.crT = .55; sfx('crunch'); } }
    else f.d += v * dt;
    // 特殊能力
    if (f.d > 60 && (F.nap || F.heal || F.call) && (f.act -= dt) <= 0) {
      f.act = F.nap || F.heal || F.call;
      if (F.nap) { const c = S.tw.filter(q => !(q.nap > 0) && !TOWERS[q.k].wall && (F.big ? 1 : q.r === f.r && f.x - q.x > -10 && f.x - q.x < CELL * 4)).sort((a, b) => F.big ? Math.random() - .5 : b.x - a.x).slice(0, F.big ? 2 : 1); c.forEach(q => { q.nap = 3; burst(q.x, q.y, '#c3a8f5', 8, 80); }); if (c.length) { addFx({ kind: 'ring', x: f.x, y: f.y - 10, R: 70, l: .5, m: .5, c: '#c3a8f5', vx: 0, vy: 0 }); sfx('puff'); } }
      if (F.heal) { addFx({ kind: 'ring', x: f.x, y: f.y, R: 135, l: .5, m: .5, c: '#fff', vx: 0, vy: 0 }); for (const o of S.fo) if (Math.hypot(o.x - f.x, o.y - f.y) < 135) o.hp = Math.min(o.max, o.hp + Math.min(120, o.max * .16)); }
      if (F.call && S.fo.length < 60) { const rs = S.rows.filter(r => Math.abs(r - f.r) <= 1); spawn('mini', rs[Math.floor(Math.random() * rs.length)], Math.max(0, f.d - 20)); if (F.big) spawn('mini', f.r, f.d + 20); addFx({ kind: 'ring', x: f.x, y: f.y, R: 60, l: .4, m: .4, c: '#ffe08a', vx: 0, vy: 0 }); }
    }
  }
  f.x = SPX - f.d; f.y = cellY(f.r) + f.off - (f.jt > 0 ? Math.sin(f.jt / .7 * Math.PI) * 62 : 0);
  if (f.d >= LANE) { f.gone = true; S.cake -= F.bite || 1; S.shake = .3; S.bite = .5; S.biteR = f.r; burst(f.x, f.y, '#ff8f6b', 12, 120); sfx('bite'); }
}
function towerStep(w, dt) {
  const T = TOWERS[w.k]; w.born += dt; w.rec -= dt; w.bitten -= dt; if (w.nap > 0) { w.nap -= dt; return; } if (T.boost || T.wall) return;
  if (T.gain) { if ((S.wave > 0 || S.vs) && (w.cd -= dt) <= 0) { w.cd = T.every; const g = Math.round(T.gain * [1, 1.7, 2.6][w.lv - 1] * S.d.sugar); S.sugar += g; w.rec = .2; pop(w.x, w.y - 30, '+' + g, '#fff'); } return; }
  let b = 1; for (const o of S.tw) if (o.k === 'lantern' && !(o.nap > 0) && Math.hypot(o.x - w.x, o.y - w.y) < rangeOf(o)) b = Math.max(b, 1 + TOWERS.lantern.boost * o.lv);
  w.boost = b > 1; w.cd -= dt * b; if (w.cd > 0) return;
  const R = rangeOf(w), reach = T.multi ? 1 : 0, inR = S.fo.filter(f => seen(f) && (T.area ? Math.hypot(f.x - w.x, f.y - w.y) < R : Math.abs(f.r - w.r) <= reach && f.x > w.x - 16 && f.x - w.x < R)); if (!inR.length) { w.cd = 0; return; }
  inR.sort((a, c) => a.x - c.x); const dmg = T.dmg * LV_DMG[w.lv - 1], first = inR[0]; w.cd = T.rate; w.rec = .2;
  if (T.trap) { addFx({ kind: 'ring', x: first.x, y: first.y, R: 60, l: .4, m: .4, c: '#ffb3d0', vx: 0, vy: 0 }); burst(first.x, first.y - 8, '#ff9cc4', 14, 130); feed(first, dmg, T.fl, 1); sfx('boom'); }
  else if (T.beam) { const x2 = Math.min(PORTAL, w.x + R); addFx({ kind: 'beam', x: w.x + 20, y: w.y - 6, x2, y2: w.y - 6, l: .4, m: .4, c: '#ffe08a', vx: 0, vy: 0 }); sfx('puff'); inR.forEach(f => feed(f, dmg, T.fl, 2)); }
  else if (T.pulse) { addFx({ kind: 'ring', x: w.x, y: w.y, R, l: .5, m: .5, c: '#dff6ff', vx: 0, vy: 0 }); sfx('puff'); for (const f of inR) { feed(f, dmg, T.fl); if (!FOES[f.k].immune) f.slow = Math.max(f.slow, T.pulse + w.lv * .3); } }
  else if (T.push) { addFx({ kind: 'beam', x: w.x + 16, y: w.y - 4, x2: w.x + R, y2: w.y - 4, l: .45, m: .45, c: '#f2ffe6', vx: 0, vy: 0 }); sfx('puff'); for (const f of inR) { feed(f, dmg, T.fl); if (!FOES[f.k].immune) f.push = Math.max(f.push || 0, FOES[f.k].big ? 8 : (T.push + w.lv * 8) * (FOES[f.k].heavy ? .5 : 1)); } }
  else if (T.multi) S.rows.forEach(r => { if (Math.abs(r - w.r) <= 1) shoot(w, T, r, dmg); });
  else if (T.roll) { S.sh.push({ k: w.k, roll: 1, r: w.r, x: w.x + 20, y: w.y, gy: w.y, done: new Set(), dmg, T }); netLog(['r', [w.k, w.x + 20, w.r]]); sfx('place'); }
  else if (T.snipe) shoot(w, T, w.r, dmg, inR.reduce((a, c) => c.hp > a.hp ? c : a));
  else if (T.splash) shoot(w, T, w.r, dmg, first);
  else if (T.chain) { let cur = first, from = { x: w.x, y: w.y }; const done = new Set(); for (let i = 0; i < T.chain + w.lv - 1 && cur; i++) { addFx({ kind: 'zap', x: from.x, y: from.y - 6, x2: cur.x, y2: cur.y, l: .22, m: .22, vx: 0, vy: 0 }); feed(cur, dmg * Math.pow(.85, i), T.fl, 2); done.add(cur); from = cur; cur = S.fo.filter(f => !done.has(f) && seen(f) && Math.hypot(f.x - from.x, f.y - from.y) < 125)[0]; } sfx('hit'); }
  else shoot(w, T, w.r, dmg);
}
function shotStep(b, dt) {
  if (b.roll) { flyMove(b, dt, 260); for (const f of S.fo.slice()) if (f.r === b.r && seen(f) && !b.done.has(f.id) && Math.abs(f.x - b.x) < 32) { b.done.add(f.id); feed(f, b.dmg, b.T.fl, 2); burst(f.x, f.y, '#ffe14a', 5, 90); sfx('boom'); } return; }
  if (b.f && b.f.hp > 0 && !b.f.gone) { b.tx = b.f.x; b.ty = b.f.y; }
  if (b.dur) { lob(b, dt); if (!b.dead) return; const r = b.T.splash * (1 + (b.lv - 1) * .12); for (const f of S.fo.slice()) if (!f.gone && Math.hypot(f.x - b.tx, f.y - b.ty) < r) feed(f, b.dmg * (f.r === b.r ? 1 : .6), b.T.fl, 2); addFx({ kind: 'ring', x: b.tx, y: b.ty, R: r, l: .3, m: .3, c: '#fff', vx: 0, vy: 0 }); burst(b.tx, b.ty, '#fff', 10, 120); sfx('boom'); return; }
  if (b.f) { if (!homing(b, dt)) return; if (b.f.hp > 0 && !b.f.gone) hitFoe(b, b.f); return; }
  flyMove(b, dt, 430); let t = null; for (const f of S.fo) if (f.r === b.r && seen(f) && f.x > b.x - 26 && f.x < b.x + 14 && (!t || f.x < t.x)) t = f;
  if (t) { b.dead = true; hitFoe(b, t); }
}
function lob(b, dt) { b.p += dt / b.dur; const q = Math.min(1, b.p); b.x = b.sx + (b.tx - b.sx) * q; b.y = b.sy + (b.ty - b.sy) * q - Math.sin(q * Math.PI) * 95; if (b.p >= 1) b.dead = true; }
function homing(b, dt) { const a = Math.atan2(b.ty - 8 - b.y, b.tx - b.x), m = 760 * dt; if (Math.hypot(b.tx - b.x, b.ty - 8 - b.y) > m + 8) { b.x += Math.cos(a) * m; b.y += Math.sin(a) * m; return false; } b.dead = true; return true; }
function step(dt) {
  if (!S || S.paused) return; if (NET.on && !NET.host && S.vs) return netStep(dt);
  if (S.over) { S.overT += dt; stepFx(dt); return; }
  S.t += dt; S.tip -= dt; if (S.shake > 0) S.shake -= dt; if (S.bite > 0) S.bite -= dt; if (S.banner && (S.banner.t += dt) > 2) S.banner = null;
  if (S.vs) vsStep(dt);
  else {
    if (S.wave > 0) { S.drip += dt * BAL.drip * S.d.sugar; if (S.drip >= 1) { S.sugar += Math.floor(S.drip); S.drip %= 1; } } // 夜裡慢慢凝結的露珠
    if (S.queue.length) { S.qT -= dt; if (S.qT <= 0) { const k = S.queue.shift(); spawn(k, freeRow()); S.qT = (FOES[k].big ? 4 : Math.max(1.3, 2.8 - lvPow(S.lv) * .1 - S.wave * .08)) / S.d.sp; if (!S.queue.length) S.next = 20; } }
    else if (S.wave < S.waves) { S.next -= dt; if (!S.fo.length && S.wave > 0) S.next = Math.min(S.next, 5); if (S.next <= 0) callWave(); }
  }
  for (const f of S.fo.slice()) foeStep(f, dt);
  S.tw = S.tw.filter(w => { if (w.hp > 0) return true; burst(w.x, w.y, '#8fdc78', 16, 130); pop(w.x, w.y - 24, '被吃掉了', '#ffd0d0'); sfx('bite'); if (S.sel === w) S.sel = null; return false; });
  for (const w of S.tw) towerStep(w, dt);
  for (const b of S.sh) shotStep(b, dt);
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
