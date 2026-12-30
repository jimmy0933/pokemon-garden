'use strict';
// 雙人對戰：同一台手機，一人放植物、一人派殭屍。殭屍方吃光果子就贏，植物方撐到天亮就贏。
// 殭屍方自己選哪一排進攻，並從 17 種裡挑 8 種上場。
const VCARD = {}; F_ORDER.forEach(k => { if (k !== 'mini') VCARD[k] = FOES[k].big ? 230 : Math.round(FOES[k].w * 14); });
// 難度：越難，雙方能帶的角色越多；c 種類數、m 殭屍精神修正（由自動對戰校正）
const VAMT = [{ n: '簡單', c: 4, m: 1.06 }, { n: '一般', c: 8, m: .96 }, { n: '困難', c: 12, m: .92 }];
const VD0 = [['lily', 'lotus', 'taro', 'hydra'], ['lily', 'lotus', 'taro', 'mint', 'hydra', 'lemon', 'morning', 'bamboo'], ['lily', 'lotus', 'taro', 'mint', 'puff', 'hydra', 'lemon', 'lantern', 'morning', 'pomeg', 'mimosa', 'bamboo']];
const VZ0 = [['cap', 'slipper', 'blanket', 'boss'], ['cap', 'slipper', 'blanket', 'pillow', 'tramp', 'twins', 'cloud', 'boss'], ['cap', 'slipper', 'blanket', 'pillow', 'tramp', 'twins', 'bubble', 'umbrella', 'cloud', 'milk', 'music', 'boss']];
// 每種難度各記一套陣容
function vsDeck(z, a) {
  const D = z ? VCARD : TOWERS, all = SAVE[z ? 'vzd' : 'vpd'] || {}, own1 = a === 1 && !all[1] ? SAVE[z ? 'zdeck' : 'deck'] : all[a];
  const L = (Array.isArray(own1) ? own1 : []).filter((k, i, q) => Object.prototype.hasOwnProperty.call(D, k) && q.indexOf(k) === i).slice(0, VAMT[a].c); return L.length ? L : (z ? VZ0 : VD0)[a];
}
function vsOpenDeck(z) {
  const a = vsCfg().amt, n = VAMT[a].c, key = z ? 'vzd' : 'vpd'; openDeck({ z, n, vs: 1, sel: vsDeck(z, a).slice(), def: (z ? VZ0 : VD0)[a], avail: z ? Object.keys(VCARD) : T_ORDER, pool: z ? [] : vsDeck(1, a), title: VAMT[a].n + '：' + (z ? '殭屍方' : '植物方') + '選 ' + n + ' 種', back: 'vs', ok: '選好了', keep: L => { SAVE[key] = Object.assign({}, SAVE[key], { [a]: L }); }, fn: () => { G.scr = 'vs'; } });
}
const VSKILL = {
  dash:  { n: '快跑', cost: 40, cd: 18, d: '全體加速 5 秒' },
  nap:   { n: '催眠', cost: 55, cd: 24, d: '最強 3 個植物睡 5 秒' },
  wake:{ n: '提神', cost: 50, cd: 22, d: '全體恢復四成精神' },
  dream: { n: '造夢', cost: 45, cd: 0, d: '夢能量變快' }
};
const VBAL = [['幫植物方', .9], ['公平', 1], ['幫殭屍方', 1.12]], VMAX = 300, VPREP = 12;
// 殭屍精神倍率（由自動對戰校正，依對戰分鐘數）
const VMAP = { 2: 1.4, 3: .93, 5: .75 };
if (!SAVE.vs) SAVE.vs = { lv: 0, min: 3, bal: 1, flip: false, amt: 1 };
if (![0, 1, 2].includes(SAVE.vs.amt)) SAVE.vs.amt = 1;
G.score = [0, 0];

function startVersus() {
  const c = vsCfg(); startLevel(c.lv); S.deck = vsDeck(0, c.amt); S.zdeck = vsDeck(1, c.amt); S.rows = [0, 1, 2, 3, 4]; S.taken = new Set((LEVELS[c.lv].block || []).map(b => b.join(',')));
  S.d = { hp: 1, sp: 1.25, sugar: 1, cake: 10 }; S.cake = S.cakeMax = 10; S.sugar = 220; S.wave = S.waves = 1; S.tip = 0;
  S.vs = { flip: c.flip, dur: c.min * 60, left: c.min * 60, prep: VPREP, en: 40, lv: 0, cd: {}, dash: 0, sent: 0, fed: 0, trick: 0, rush: false, bal: VBAL[c.bal][1], map: VMAP[c.min] * VAMT[c.amt].m };
  S.banner = { t: 0, s: '準備時間' }; S.mid = NET.mid; NET.buf = []; NET.ev = []; NET.ct = null; resize();
}
// 平衡參數：en 能量基本速度、up 造夢加成、grow 隨時間成長、hp 每分鐘精神成長、gold 哄睡賺露珠倍率、sugar 植物方固定收入
const VT = { en: 6, up: 1.3, grow: .04, hp: .6, gold: .4, sugar: 5 };
const vsRate = v => (VT.en + v.lv * VT.up + (v.dur - v.left) * VT.grow) * v.bal * (v.rush ? 1.5 : 1);
const vsHp = v => v.map * (1 + (v.dur - v.left) / 60 * VT.hp);
const dreamCost = v => 45 + v.lv * 30;
const vsCost = (k, v) => k === 'dream' ? dreamCost(v) : VCARD[k] || VSKILL[k].cost;
function vsCan(k) { const v = S.vs; return !S.over && !S.paused && v.prep <= 0 && v.en >= vsCost(k, v) && !(v.cd[k] > 0) && !(k === 'dream' && v.lv >= 6) && !((k === 'dash' || k === 'wake') && !S.fo.length) && !(k === 'nap' && !S.tw.some(w => !TOWERS[w.k].gain)); }
function vsBan(t, s) { S.banner = { t, s }; netLog(['n', t, s]); }
function vsSend(k, r) {
  const v = S.vs; if (!vsCan(k)) { sfx('no'); return false; } v.en -= vsCost(k, v);
  if (VCARD[k]) { spawn(k, S.rows.includes(r) ? r : S.zr); v.sent++; v.cd[k] = v.cdm = FOES[k].big ? 25 : .5; sfx('tap'); return true; }
  v.cd[k] = VSKILL[k].cd;
  if (k === 'dream') v.lv++;
  if (k === 'dash') v.dash = 5;
  if (k === 'wake') for (const f of S.fo) { f.hp = Math.min(f.max, f.hp + f.max * .4); burst(f.x, f.y - 10, '#c3a8f5', 5, 60); }
  if (k === 'nap') S.tw.filter(w => !TOWERS[w.k].gain && !(w.nap > 0)).sort((a, b) => b.paid - a.paid).slice(0, 3).forEach(w => { w.nap = 5; burst(w.x, w.y, '#c3a8f5', 12, 90); });
  if (k !== 'dream') vsBan(.5, VSKILL[k].n + '！'); sfx(k === 'dream' ? 'up' : 'wave'); return true;
}
function vsStep(dt) {
  const v = S.vs; if (v.dash > 0) v.dash -= dt; for (const k in v.cd) if (v.cd[k] > 0) v.cd[k] -= dt;
  if (v.prep > 0) { v.prep -= dt; if (v.prep <= 0) { vsBan(0, '開始！'); sfx('wave'); } return; }
  v.left -= dt; v.en = Math.min(VMAX, v.en + vsRate(v) * dt);
  v.trick += dt * VT.sugar; if (v.trick >= 1) { const n = Math.floor(v.trick); S.sugar += n; v.trick -= n; }
  if (!v.rush && v.left <= 30) { v.rush = true; vsBan(0, '最後 30 秒！'); sfx('wave'); }
}
function vsEnd(who) {
  const v = S.vs; S.over = { vs: who, st: 0, win: true }; S.overT = 0; S.sel = S.pick = null; S.drag = null; v.left = Math.max(0, v.left);
  G.score[(who === 'd') === !v.flip ? 0 : 1]++; sfx('win');
}

// ---------- 畫面 ----------
const vsPanel = () => ({ w: Math.round(clamp(W * .165, 156, 204)), y: 64, h: 526 });
function vsLayout() {
  const p = vsPanel(), l = !NET.on || netRole() === 'd' ? p.w + 16 : 6, r = !NET.on || netRole() === 'z' ? p.w + 16 : 6, w = W - l - r; BS = Math.min(1.12, w / WORLD); BX = l + (w - WORLD * BS) / 2 + 66 * BS; BY = 66 + (524 - ROWS * CELL * BS) / 2;
}
function skillIcon(k) {
  if (k === 'dash') { [-9, 0, 9].forEach(a => { line([[a - 6, -9], [a + 3, 0], [a - 6, 9]], INK, 8); }); [-9, 0, 9].forEach(a => line([[a - 6, -9], [a + 3, 0], [a - 6, 9]], BUTTER, 4)); }
  if (k === 'nap') { text('Z', -6, 4, 24, '#fff', 'center', INK); text('Z', 9, -7, 16, '#fff', 'center', INK); }
  if (k === 'wake') { arc(10, 4, 5.5, -1.4, 1.6, INK, 7); arc(10, 4, 5.5, -1.4, 1.6, '#fff', 3); vol('#fff', 4, q => { q.moveTo(-12, -4); q.lineTo(9, -4); q.quadraticCurveTo(9, 13, -1.5, 13); q.quadraticCurveTo(-12, 13, -12, -4); }, { d: 3 }); ell(-1.5, -4, 9, 2.6, '#8a5136', 2.5); [-5, 2].forEach(a => arc(a, -12, 3, 1.8, 4.4, '#fff', 2.4)); }
  if (k === 'dream') { circ(-8, 3, 8.5, INK); circ(8, 3, 8.5, INK); circ(0, -4, 11, INK); circ(-8, 3, 6.5, '#c3a8f5'); circ(8, 3, 6.5, '#c3a8f5'); circ(0, -4, 9, '#d9c8fb'); star(0, -2, 6, BUTTER, 2.5); }
}
function energyIcon(s) { at(0, 0, s, () => { vol('#a884ec', 3, k => { k.arc(0, 0, 9, .9, 5.4); k.quadraticCurveTo(-3, -1, 5.6, 7); }, { d: 2 }); star(6, -3, 4, BUTTER, 2.2); }); }
function vsBadge(x, y, w, h, c) { box(x + 2, y + 5, w, h, 16, 'rgba(20,8,32,.4)'); box(x, y, w, h, 16, c, 5); }
function vsHud() {
  const v = S.vs, p = vsPanel(), me = NET.on ? netRole() : 'dz', dx = 10, zx = W - p.w - 10, t = G.t, MX = BX + COLS * CELL * BS / 2;
  const g = 8, cw = (p.w - g * 3) / 2, pr = Math.max(4, Math.ceil(S.deck.length / 2)), ch = (p.h - g * (pr + 1)) / pr, zr = Math.ceil(S.zdeck.length / 2), zq = Math.max(4, zr), cut = (n, h) => p.h - n * (h + g); // 角色少時面板縮短
  if (me.includes('d')) { // 植物方
  vsBadge(dx, p.y, p.w, cut(pr - Math.ceil(S.deck.length / 2), ch), '#c98a58'); box(dx, 10, p.w, 44, 13, CREAM, 5); at(dx + 24, 32, 1, () => ICON.dew(1)); text('' + Math.floor(S.sugar), dx + 44, 33, 22, INK); if (p.w > 170) text('植物方', dx + p.w - 12, 33, 14, '#a8683f', 'right');
  S.deck.forEach((k, i) => {
    const T = TOWERS[k], x = dx + g + (i % 2) * (cw + g), y = p.y + g + Math.floor(i / 2) * (ch + g), on = S.pick === k, ok = S.sugar >= T.cost;
    box(x, y, cw, ch, 12, on ? BUTTER : CREAM, on ? 6 : 4); const sm = ch < 100; drawTower(k, x + cw / 2, sm ? y + 25 : y + ch * .37, sm ? .56 : Math.min(1.02, cw / 70), { t: ok ? t + i : 0 }); if (T.fl) flavorIcon(T.fl, x + 15, y + 15, .66);
    text(T.n, x + cw / 2, y + ch - (sm ? 26 : 36), Math.min(sm ? 12.5 : 14, cw / (T.n.length + .7)), INK, 'center'); at(x + cw / 2 - 16, y + ch - (sm ? 11 : 15), sm ? .44 : .52, () => ICON.dew(1)); text('' + T.cost, x + cw / 2 - 5, y + ch - (sm ? 10 : 14), sm ? 14 : 16, ok ? INK : '#c23a4c'); if (!ok) box(x, y, cw, ch, 12, 'rgba(80,60,95,.42)');
    hit(x - 3, y - 3, cw + 6, ch + 6, id => { if (S.over || S.paused) return; if (S.sugar < T.cost) return sfx('no'); S.sel = null; S.pick = on ? null : k; S.drag = on ? null : id; sfx('tap'); }, true);
  });
  }
  if (me.includes('z')) { // 殭屍方
  const zh = (p.h - g * (zq + 3)) / (zq + 2) + (zq > 4 ? 3 : 6), sh = (p.h - g * (zq + 3) - zh * zq) / 2;
  vsBadge(zx, p.y, p.w, cut(zq - zr, zh), '#5a468f'); box(zx, 10, p.w, 44, 13, '#e4dcff', 5, 0); box(zx + 5, 44, Math.max(6, (p.w - 10) * v.en / VMAX), 6, 3, '#a884ec'); at(zx + 22, 29, 1, () => energyIcon(1)); text('' + Math.floor(v.en), zx + 40, 29, 21, INK); text('+' + vsRate(v).toFixed(p.w > 170 ? 1 : 0) + '/秒', zx + p.w - 10, 29, 13, '#6b4fb0', 'right');
  const zcard = (k, i, x, y, h) => {
    const c = vsCost(k, v), ok = vsCan(k), cd = v.cd[k] > 0 ? v.cd[k] / (VCARD[k] ? (FOES[k].big ? 25 : .5) : VSKILL[k].cd) : 0, dn = k === 'dream' && v.lv >= 6; box(x, y, cw, h, 12, VCARD[k] ? '#efe9ff' : k === 'dream' ? '#c9f0e2' : '#ffd9e4', 4);
    if (VCARD[k]) { drawFoe(k, x + cw * .4, y + h / 2 + 5, (['twins', 'bed', 'duke', 'clock'].includes(k) ? .7 : .8) * Math.min(1, cw / 84, h / 76), ok ? t + i : 0, { left: true }); flavorIcon(FOES[k].love, x + cw - 15, y + 17, .66); text('' + c, x + cw - 6, y + h - 15, 17, '#fff', 'right', INK); }
    else { at(x + cw * .27, y + h / 2, cw < 70 ? .8 : 1, () => skillIcon(k)); text(k === 'dream' ? '造夢' + (v.lv + 1) : VSKILL[k].n, x + cw - 6, y + h / 2 - 11, Math.min(15, cw / 6), INK, 'right'); text(dn ? '滿級' : '' + c, x + cw - 6, y + h / 2 + 12, 16, INK, 'right'); }
    if (cd > 0) { ctx.save(); ctx.beginPath(); ctx.rect(x, y + h * (1 - cd), cw, h * cd + 1); ctx.clip(); box(x, y, cw, h, 12, 'rgba(45,27,61,.5)'); ctx.restore(); } else if (!ok) box(x, y, cw, h, 12, 'rgba(45,27,61,.42)');
    hit(x - 3, y - 3, cw + 6, h + 6, () => { if (!S.over && !S.paused) doSend(k); }, 'z');
  };
  S.zdeck.forEach((k, i) => zcard(k, i, zx + g + (i % 2) * (cw + g), p.y + g + Math.floor(i / 2) * (zh + g), zh));
  Object.keys(VSKILL).forEach((k, i) => zcard(k, i, zx + g + (i % 2) * (cw + g), p.y + g + zr * (zh + g) + Math.floor(i / 2) * (sh + g), sh));
  }
  if (me.includes('z') && !S.over && !S.paused) S.rows.forEach(r => hit(BX + (COLS * CELL - 6) * BS, BY + r * CELL * BS, 78 * BS, CELL * BS, () => { S.zr = r; sfx('tap'); }, 'z')); // 點門選進攻的排
  // 中央：時間、果子、暫停
  const s = Math.ceil(v.prep > 0 ? v.prep : v.left), hot = v.prep <= 0 && v.left <= 30; box(MX - 150, 10, 300, 44, 13, hot ? '#ffb3b3' : CREAM, 5);
  text(v.prep > 0 ? '準備 ' + s : Math.floor(s / 60) + ':' + String(s % 60).padStart(2, '0'), MX - 92, 33, 23, INK, 'center'); at(MX - 14, 32, 1, () => ICON.fruit(.95)); text(S.cake + '/' + S.cakeMax, MX + 8, 33, 19, S.cake <= 3 ? '#c23a4c' : INK);
  btn(MX + 92, 14, 48, 32, '', () => { doPause(true); S.pick = null; }, BUTTER, { icon: ICON.pause });
  if (S.sel) towerMenu(S.sel);
  if (S.banner) { const a = S.banner.t; ctx.globalAlpha = clamp((2 - a) * 3, 0, 1); at(MX, 200, a < .3 ? back(a / .3) : 1, () => text(S.banner.s, 0, 0, 56, BUTTER, 'center', INK)); ctx.globalAlpha = 1; }
  if (v.prep > 0 && !S.pick && !S.over) { const q = Math.floor((VPREP - v.prep) / 2.4), sk = VSKILL[Object.keys(VSKILL)[q - 1]], m = sk ? '殭屍技能「' + sk.n + '」：' + sk.d : NET.on && netRole() === 'd' ? '先擺好陣型，每一排都要有人守！' : '殭屍方：點右邊的門選一排，再點卡片派出', w = textW(m, 18) + 40; box(MX - w / 2, 548, w, 36, 13, CREAM, 4); text(m, MX, 567, 18, INK, 'center'); }
  if (S.over) return vsResult(); if (S.paused) pause();
}
function vsResult() {
  veil(); const a = S.overT, v = S.vs, d = S.over.vs === 'd', left = d === !v.flip, s = back(clamp(a / .35, 0, 1)); ctx.save(); ctx.translate(CX, 300); ctx.scale(s, s); ctx.translate(-CX, -300);
  card(CX - 270, 84, 540, 432); text(NET.on ? (S.over.vs === netRole() ? '你贏了！' : '你輸了…') : d ? '植物方獲勝！' : '殭屍方獲勝！', CX, 128, 38, INK, 'center'); text(d ? '順利撐到天亮，果子還剩 ' + S.cake + ' 顆' : '果子被吃光光，還剩 ' + Math.ceil(v.left) + ' 秒', CX, 168, 17, '#6a567a', 'center');
  if (d) { drawTower('lily', CX - 90, 262, 1.35, { t: G.t, look: 3 }); drawTower('puff', CX, 258, 1.4, { t: G.t, look: 3 }); drawTower('lemon', CX + 90, 262, 1.35, { t: G.t, look: 3 }); } else { drawFoe('cap', CX - 95, 266, 1.3, G.t, {}); drawFoe('boss', CX, 262, 1.32, G.t, {}); drawFoe('ghost', CX + 95, 266, 1.3, G.t, { left: 1 }); }
  text('派出殭屍 ' + v.sent + '　　哄睡 ' + v.fed, CX, 324, 16, '#6a567a', 'center');
  [[seatName(0), -1], [seatName(1), 1]].forEach((q, i) => { const w = 190, x = CX + q[1] * 112 - w / 2, win = left === (i === 0); box(x, 346, w, 60, 14, win ? BUTTER : '#fff', win ? 6 : 4); text(q[0], x + 18, 377, 18, INK); text('' + G.score[i], x + w - 22, 377, 30, INK, 'right'); }); text(':', CX, 376, 28, INK, 'center');
  if (a > .8) { btn(CX - 246, 434, 154, 54, NET.on && !NET.host ? '離開' : '改設定', NET.on ? NET.host ? netLobby : netLeave : to('vs'), '#f7a8c4', { size: 19 }); btn(CX - 77, 434, 154, 54, '再來一場', () => NET.on ? netAgain(false) : go(startVersus), MINT, { size: 19 }); btn(CX + 92, 434, 154, 54, '交換角色', () => NET.on ? netAgain(true) : go(() => { SAVE.vs.flip = !SAVE.vs.flip; save(); startVersus(); }), BUTTER, { size: 19 }); }
  ctx.restore();
}
function drawVs() {
  drawNight(); topBar(NET.on ? 'Wi-Fi 對戰' : '雙人對戰', 'vsmode'); if (NET.on) hit(18, 14, 50, 44, netLeave); const locked = NET.on && !NET.host, keep = G.btns.slice(), c = vsCfg(), sw = Math.min(250, W * .24), y = 90, h = 392;
  text(NET.on ? locked ? '已連線！由房主選地圖和難度' : '已連線！選好就可以開始' : '同一台手機，植物坐左邊、殭屍坐右邊', CX, 70, 14, '#fff', 'center', INK);
  [0, 1].forEach(i => {
    const d = i === 0, x = i ? W - sw - 24 : 24; card(x, y, sw, h, d ? '#ffe9c2' : '#e4dcff'); text(seatName(d === !c.flip ? 0 : 1), x + sw / 2, y + 28, 17, '#7d6a88', 'center'); text(d ? '植物方' : '殭屍方', x + sw / 2, y + 60, 30, INK, 'center');
    if (d) { drawTower('hydra', x + sw / 2 - 48, y + 148, 1.4, { t: G.t, look: 2 }); drawTower('lily', x + sw / 2 + 44, y + 150, 1.4, { t: G.t + 1, look: 2 }); } else { drawFoe('pillow', x + sw / 2 - 48, y + 162, 1.25, G.t, {}); drawFoe('boss', x + sw / 2 + 40, y + 162, 1.25, G.t, {}); }
    const R = d ? ['用露珠種植物、升級', '18 種植物任選 ' + VAMT[c.amt].c + ' 種上場', '撐到天亮就獲勝'] : ['點夢境門選排，派出殭屍', '17 種殭屍任選 ' + VAMT[c.amt].c + ' 種上場', '吃光 10 顆果子就獲勝']; let ry = y + 226; R.forEach((s, j) => { star(x + 24, ry, 7, j === 2 ? JAM : BUTTER, 2.5); wrap(s, x + 38, ry + 1, sw - 52, 15, 20, INK); ry += textW(s, 15) > sw - 52 ? 56 : 40; });
  });
  const mx = 24 + sw + 22, mw = W - mx * 2; card(mx, y, mw, h); const L = LEVELS[c.lv], iw = Math.min(196, mw - 140), ih = miniMap(c.lv, CX - iw / 2, y + 18, iw);
  const mv = n => () => { c.lv = (c.lv + n + LEVELS.length) % LEVELS.length; save(); }; btn(mx + 16, y + 48, 46, 50, '', mv(-1), MINT, { icon: ICON.back }); btn(mx + mw - 62, y + 48, 46, 50, '', mv(1), MINT, { icon: () => { ctx.scale(-1, 1); ICON.back(); } }); text((c.lv + 1) + '. ' + L.n, CX, y + ih + 36, 20, INK, 'center');
  const row = (n, yy, opt, cur, fn) => { text(n, mx + 20, yy + 20, 16, INK); const ox = mx + 66, ow = (mw - 86) / opt.length; opt.forEach((s, i) => { const on = i === cur; box(ox + i * ow, yy, ow - 8, 40, 10, on ? BUTTER : '#fff', on ? 5 : 3.5); text(s, ox + i * ow + ow / 2 - 4, yy + 21, Math.min(16, ow / 5), INK, 'center'); hit(ox + i * ow, yy, ow - 8, 40, () => { fn(i); save(); }); }); };
  row('難度', y + 174, VAMT.map(a => a.n + ' ' + a.c + ' 種'), c.amt, i => c.amt = i); const mins = [2, 3, 5]; row('時間', y + 224, mins.map(m => m + ' 分鐘'), mins.indexOf(c.min), i => c.min = mins[i]); row('平衡', y + 274, VBAL.map(b => b[0]), c.bal, i => c.bal = i);
  const bw = (mw - 48) / 3, bx = n => mx + 16 + n * (bw + 8), pd = !NET.on || netRole() === 'd', pz = !NET.on || netRole() === 'z';
  const dk = () => { if (pd) go(() => vsOpenDeck(0)); }, zk = () => { if (pz) go(() => vsOpenDeck(1)); };
  btn(bx(0), y + 332, bw, 44, '交換角色', () => { c.flip = !c.flip; save(); }, '#f7a8c4', { size: 17 }); btn(bx(1), y + 332, bw, 44, '選植物', dk, LEAF, { size: 17, off: !pd }); btn(bx(2), y + 332, bw, 44, '選殭屍', zk, '#b79bf2', { size: 17, off: !pz });
  if (locked) { G.btns = keep; hit(bx(1), y + 332, bw, 44, dk); hit(bx(2), y + 332, bw, 44, zk); text('等房主開始' + '.'.repeat(1 + Math.floor(G.t * 2) % 3), CX, 536, 26, '#fff', 'center', INK); return; }
  btn(CX - 140, 502, 280, 68, '開始對戰', () => NET.on ? netStart() : go(startVersus), BUTTER, { size: 28 });
}
