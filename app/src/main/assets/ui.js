'use strict';
// 版面：高度固定 600，寬度跟著手機比例延伸
let W = 960, H = 600, K = 1, CX = 480, BX = 84, BY = 70, board = null, night = null;
let BS = .985; // 棋盤縮放
function resize() {
  const vw = innerWidth, vh = innerHeight, a = clamp(vw / vh, 1.5, 2.3); W = Math.round(H * a);
  const s = Math.min(vw / W, vh / H); cv.style.width = W * s + 'px'; cv.style.height = H * s + 'px';
  const dpr = Math.min(2.5, devicePixelRatio || 1); cv.width = Math.round(W * s * dpr); cv.height = Math.round(H * s * dpr); K = cv.width / W;
  CX = W / 2; BS = .985; BY = 70; BX = CX - COLS * CELL * BS / 2; if (S && S.vs) vsLayout(); board = night = null; SP.clear();
}
addEventListener('resize', resize); resize();
function offscreen(fn) { const c = document.createElement('canvas'); c.width = cv.width; c.height = cv.height; const o = ctx; ctx = c.getContext('2d'); ctx.setTransform(K, 0, 0, K, 0, 0); fn(); ctx = o; return c; }
const inR = (b, x, y) => x >= b.x && x <= b.x + b.w && y >= b.y && y <= b.y + b.h;
function hit(x, y, w, h, fn, now) { G.btns.push({ x, y, w, h, fn, now }); }
const PTR = new Map(); // 每根手指各自記錄，兩個人可以同時按
function pressed(x, y, w, h) { const b = { x, y, w, h }; for (const p of PTR.values()) if (inR(b, p.x, p.y) && inR(b, p.cx, p.cy)) return true; return false; }
// 餅乾按鈕：平塗＋粗外框，按下會沉
function btn(x, y, w, h, s, fn, c, o) {
  o = o || {}; const d = pressed(x, y, w, h) ? 4 : 0; box(x, y + 5, w, h, 14, INK, 5); box(x, y + d, w, h, 14, o.off ? '#cfc5d6' : c || BUTTER, 5); ctx.fillStyle = 'rgba(255,255,255,.35)'; ctx.fillRect(x + 12, y + d + 5, w - 24, 3);
  if (o.icon) at(x + (s ? 26 : w / 2), y + h / 2 + d, 1, () => o.icon(o.is || 1)); if (s) text(s, x + w / 2 + (o.icon ? 13 : 0), y + h / 2 + d + 1, o.size || 21, INK, 'center'); hit(x, y, w, h, fn);
}
function card(x, y, w, h, c) { box(x + 3, y + 7, w, h, 20, 'rgba(20,8,32,.45)'); box(x, y, w, h, 20, c || CREAM, 6); }
function go(fn) { if (!G.fade) G.fade = { t: 0, fn }; }
const to = s => () => go(() => { G.scr = s; G.ask = false; });

function drawNight() {
  if (!night) night = offscreen(() => {
    const g = ctx.createLinearGradient(0, 0, 0, H); g.addColorStop(0, '#2a1f57'); g.addColorStop(.7, '#6b4a8f'); g.addColorStop(1, '#c9748f'); ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);
    for (let i = 0; i < 70; i++) circ((i * 197) % W, (i * 83) % 380, 1 + i % 3 * .6, 'rgba(255,255,255,.7)');
    circ(W - 130, 110, 52, '#ffe9a8'); circ(W - 148, 98, 9, '#f3d684'); circ(W - 112, 126, 13, '#f3d684');
    // 遠山、樹叢與發光的花
    [['#4d3370', 150, 34, 210], ['#3d3a6e', 110, 26, 160], ['#2f4a5e', 74, 16, 120]].forEach((h, n) => { ctx.fillStyle = h[0]; ctx.beginPath(); ctx.moveTo(0, H); for (let x = 0; x <= W + 20; x += 20) ctx.lineTo(x, H - h[1] - Math.sin(x / h[3] + n * 2) * h[2]); ctx.lineTo(W + 20, H); ctx.fill(); if (n < 2) for (let i = 0; i < W / 90; i++) { const x = 30 + i * 90 + n * 40, y = H - h[1] - Math.sin(x / h[3] + n * 2) * h[2]; circ(x, y - 12, 20 + i % 3 * 5, h[0]); circ(x + 18, y - 4, 15, h[0]); } });
    for (let i = 0; i < W / 34; i++) { const x = 12 + i * 34, y = H - 40 + (i * 23) % 34, c = ['#ffe08a', '#f7a8c4', '#b79bf2', '#8fe3cb'][i % 4]; ctx.globalAlpha = .22; circ(x, y - 8, 13, c); ctx.globalAlpha = .9; line([[x, y + 10], [x, y - 4]], '#4c7a5e', 2.4); circ(x, y - 8, 4.4, c); circ(x, y - 8, 1.6, '#fff'); ctx.globalAlpha = 1; }
  });
  ctx.drawImage(night, 0, 0, W, H);
}
function topBar(s, back) { btn(18, 14, 50, 44, '', to(back), CREAM, { icon: ICON.back }); text(s, CX, 38, 30, '#fff', 'center', INK); }

function drawTitle() {
  drawNight(); const t = G.t;
  text('晚安花園', CX, 122 + Math.sin(t * 1.6) * 4, 96, BUTTER, 'center', INK);
  text('用花草的香氣，哄夢遊殭屍回去睡覺', CX, 206, 22, '#fff', 'center', INK);
  ['cap', 'slipper', 'pillow', 'clock'].forEach((k, i) => { const p = (t * 32 + i * 130) % (CX - 110); drawFoe(k, p - 20, 520, 1.35, t + i, {}); });
  T_ORDER.slice(0, 5).forEach((k, i) => drawTower(k, CX + 190 + i * Math.min(74, (W - CX - 220) / 5), 520 + i % 2 * 10, 1.25, { t: t + i }));
  drawTree(CX, 552, 1, t);
  btn(CX - 130, 240, 260, 66, '開始守夜', () => go(() => { G.page = SAVE.cleared >= 10 ? 1 : 0; G.scr = 'map'; }), BUTTER, { size: 29 });
  btn(CX - 130, 320, 260, 54, '雙人對戰', () => go(() => { G.score = [0, 0]; G.scr = 'vsmode'; }), '#b79bf2', { size: 23 });
  [['設定', to('set'), MINT], ['圖鑑', to('dex'), '#f7a8c4'], ['角色', () => go(() => { G.scr = 'intro'; G.who = G.who || 'lily'; G.whoT = G.t; }), '#8fc7ee']].forEach((q, i) => btn(CX - 130 + i * 89, 388, 82, 48, q[0], q[1], q[2], { size: 19 }));
  text('目前難度：' + DIFFS[SAVE.diff].n, CX, 460, 16, '#fff', 'center', INK);
}

function miniMap(i, x, y, mw, dim) {
  const th = TH[LEVELS[i].th], s = mw / (COLS * CELL), mh = ROWS * CELL * s; ctx.save(); box(x, y, mw, mh, 8, th.bg, 4); ctx.beginPath(); ctx.rect(x, y, mw, mh); ctx.clip(); ctx.translate(x, y); ctx.scale(s, s);
  const pts = buildPath(i).p; line(pts, th.edge, 62); line(pts, th.road, 46); if (dim) { ctx.fillStyle = 'rgba(45,27,61,.6)'; ctx.fillRect(0, 0, 900, 500); } ctx.restore(); return mh;
}
function drawMap() {
  const pg = G.page || 0; drawNight(); topBar(pg ? '第二章　遠方的花園' : '第一章　花園的夜晚', 'title');
  [0, 1].forEach(i => { if (i !== pg) btn(i ? W - 58 : 14, 290, 44, 70, '', () => { G.page = i; }, i && SAVE.cleared < 10 ? '#cfc5d6' : BUTTER, { icon: () => { ctx.scale(i ? -1 : 1, 1); ICON.back(); } }); circ(CX + (i ? 12 : -12), 78, 5, i === pg ? BUTTER : '#8a78a8', 3); });
  const D = DIFFS[SAVE.diff]; btn(W - 228, 14, 210, 44, '難度：' + D.n, () => go(() => { G.from = 'map'; G.scr = 'set'; }), D.c, { size: 18, icon: ICON.gear });
  const cw = Math.min(196, (W - 150) / 5 - 12), ch = 206, x0 = CX - (cw * 5 + 48) / 2;
  LEVELS.forEach((L, i) => {
    if (Math.floor(i / 10) !== pg) return; const x = x0 + (i % 5) * (cw + 12), y = 96 + Math.floor(i % 10 / 5) * (ch + 24), open = i <= SAVE.cleared, d = open && pressed(x, y, cw, ch) ? 4 : 0;
    card(x, y + d, cw, ch, open ? CREAM : '#9d8fae');
    // 小地圖：真的關卡路線
    const mh = miniMap(i, x + 12, y + 12 + d, cw - 24, !open);
    if (!open) at(x + cw / 2, y + 12 + mh / 2, 1.5, () => { circ(0, 0, 18, CREAM, 4); ICON.lock(); });
    text((i + 1) + '. ' + L.n, x + cw / 2, y + mh + 36 + d, Math.min(17, cw / 8.4), INK, 'center');
    if (L.boss) at(x + cw - 24, y + 24 + d, .5, () => drawFoe('boss', 0, 0, 1, 0, {}));
    if (open) { const n = starsOf(i); for (let j = 0; j < 3; j++) star(x + cw / 2 + (j - 1) * 32, y + mh + 72 + d, 13, j < n ? BUTTER : '#e2d3bd', 4); hit(x, y, cw, ch, () => go(() => enterLevel(i))); }
  });
}

function pips(x, y, v, set) { ['關', '小', '大'].forEach((s, i) => { const on = v === i; box(x + i * 58, y, 52, 38, 10, on ? BUTTER : '#fff', 4); text(s, x + i * 58 + 26, y + 20, 17, INK, 'center'); hit(x + i * 58, y, 52, 38, () => { set(i); save(); sfx('tap'); }); }); }
function drawSettings() {
  drawNight(); topBar('設定', G.from === 'map' ? 'map' : 'title');
  const w = Math.min(W - 60, 1000), x = CX - w / 2; card(x, 74, w, 366);
  text('難易度', x + 28, 104, 22, INK); text('過關星星會依難度分開記錄，下一次開始關卡時生效', x + 112, 105, 14, '#7d6a88');
  const ks = Object.keys(DIFFS), cw = (w - 56 - 48) / 5;
  ks.forEach((k, i) => {
    const D = DIFFS[k], on = SAVE.diff === k, cx = x + 28 + i * (cw + 12), y = 126; box(cx, y, cw, 140, 14, on ? D.c : '#fff', on ? 7 : 4);
    if (k === 'custom') at(cx + cw / 2, y + 32, 1.5, () => ICON.gear(1)); else for (let j = 0; j <= i; j++) drawFoe('cap', cx + cw / 2 + (j - i / 2) * 24, y + 36, .62, on ? G.t + j : j, {});
    text(D.n, cx + cw / 2, y + 74, 21, INK, 'center'); wrap(D.d, cx + cw / 2, y + 98, cw - 14, 13, 17, INK, 'center'); if (on) star(cx + cw - 14, y + 12, 11, BUTTER, 4);
    hit(cx, y, cw, 140, () => { SAVE.diff = k; save(); sfx('up'); });
  });
  const cur = diffNow(), cus = SAVE.diff === 'custom', bw = (w - 56 - 36) / 4;
  CUSTOM.forEach((c, i) => {
    const bx = x + 28 + i * (bw + 12), y = 282; box(bx, y, bw, 72, 12, cus ? '#efe4ff' : '#f4e6cc', 4); text(c.n, bx + bw / 2, y + 20, 15, '#6a567a', 'center'); text(c.f(cur[c.k]), bx + bw / 2, y + 48, 21, INK, 'center');
    if (cus) [-1, 1].forEach(s => { const ax = s < 0 ? bx + 8 : bx + bw - 44; box(ax, y + 30, 36, 34, 9, GRAPE, 4); text(s < 0 ? '－' : '＋', ax + 18, y + 48, 18, INK, 'center'); hit(ax - 6, y + 24, 48, 46, () => { const n = clamp(c.v.indexOf(SAVE.custom[c.k]) + s, 0, c.v.length - 1); SAVE.custom[c.k] = c.v[n]; save(); sfx('tap'); }); });
  });
  text('音樂', x + 28, 396, 18, INK); pips(x + 76, 376, SAVE.music, v => SAVE.music = v);
  text('音效', x + 270, 396, 18, INK); pips(x + 318, 376, SAVE.sfx, v => SAVE.sfx = v);
  text('畫面震動', x + 512, 396, 18, INK); box(x + 594, 376, 60, 38, 10, SAVE.shake ? MINT : '#fff', 4); text(SAVE.shake ? '開' : '關', x + 624, 396, 17, INK, 'center'); hit(x + 594, 376, 60, 38, () => { SAVE.shake = !SAVE.shake; save(); sfx('tap'); });
  btn(x + w - 162, 372, 134, 42, G.ask ? '確定清除？' : '清除進度', () => { if (!G.ask) { G.ask = true; return; } SAVE.cleared = 0; SAVE.stars = {}; SAVE.dex = {}; SAVE.fed = {}; SAVE.deck = null; G.ask = false; save(); }, G.ask ? JAM : '#e2d3bd', { size: 16 });
  F_ORDER.slice(0, 6).forEach((k, i) => drawFoe(k, CX - 300 + i * 120, 530, 1.25, G.t + i, {}));
}

// 圖鑑：左邊書櫃，右邊大圖詳情（點大圖會有反應）
const dexOpen = (tab, i) => tab ? !!SAVE.dex[F_ORDER[i]] : i < UNLOCK[Math.min(SAVE.cleared, LEVELS.length - 1)];
function drawDex() {
  drawNight(); topBar('圖鑑', 'title'); const tab = G.dexTab, list = tab ? F_ORDER : T_ORDER, t = G.t;
  ['植物夥伴', '夢遊殭屍'].forEach((s, i) => btn(W - 292 + i * 140, 14, 130, 44, s, () => { G.dexTab = i; G.dexAct = 0; G.dexLv = 1; }, tab === i ? BUTTER : CREAM, { size: 17 }));
  const w = Math.min(W - 40, 1120), x0 = CX - w / 2, lw = Math.round(w * .45), y0 = 76, h = 506, cols = tab ? 3 : 4, rows = tab ? 3 : 4, sel = G.dexSel[tab];
  // 木書櫃
  box(x0 + 3, y0 + 7, lw, h, 18, 'rgba(20,8,32,.45)'); box(x0, y0, lw, h, 18, '#a8683f', 6); box(x0 + 12, y0 + 12, lw - 24, h - 58, 10, '#6e3f2b', 4);
  const cw = (lw - 24) / cols, ch = (h - 58) / rows;
  for (let r = 0; r < rows; r++) { const y = y0 + 12 + (r + 1) * ch - 13; ctx.fillStyle = INK; ctx.fillRect(x0 + 13, y - 2, lw - 26, 13); ctx.fillStyle = '#c98a58'; ctx.fillRect(x0 + 13, y, lw - 26, 8); }
  list.forEach((k, i) => {
    const cx = x0 + 12 + (i % cols + .5) * cw, y = y0 + 12 + Math.floor(i / cols) * ch, base = y + ch - 15, ok = dexOpen(tab, i), on = i === sel, big = tab ? (k === 'boss' ? 1.15 : k === 'twins' ? 1 : 1.2) : 1.08, sy = base - 28 * big;
    if (on) { ctx.globalAlpha = .4; ell(cx, sy, cw * .42, ch * .42, '#ffd98a'); ctx.globalAlpha = 1; }
    const tx = cx, f = () => tab ? drawFoe(k, tx, sy, big, on ? t : i, {}) : drawTower(k, tx, sy, big, { t: on ? t : i }); ok ? f() : drawShade(k, tab, tx, sy, big);
    if (!tab) text(ok ? TOWERS[k].n : '？？？', cx, base + 5, Math.min(14, cw / 5.4), on ? BUTTER : '#fff', 'center', INK);
    hit(cx - cw / 2, y, cw, ch, () => { G.dexSel[tab] = i; G.dexAct = 0; G.dexLv = 1; });
  });
  const got = list.filter((k, i) => dexOpen(tab, i)).length, by = y0 + h - 29; text('收集', x0 + 22, by, 16, '#fff', 'left', INK); box(x0 + 66, by - 8, lw - 150, 15, 7, '#6e3f2b', 4); if (got) box(x0 + 66, by - 8, (lw - 150) * got / list.length, 15, 7, BUTTER); text(got + '/' + list.length, x0 + lw - 20, by, 16, '#fff', 'right', INK);
  // 詳情頁
  const k = list[sel], ok = dexOpen(tab, sel), px = x0 + lw + 16, pw = w - lw - 16, ip = px + 22, iw = pw - 44; card(px, y0, pw, h);
  const T = TOWERS[k], F = FOES[k], fl = tab ? F.love : T.fl, tint = fl ? FLAVORS[fl][1] : '#a884ec', sh = 204, sy = y0 + 18;
  ctx.save(); box(px + 16, sy, pw - 32, sh, 14, tab ? '#4a3a7d' : '#cdeab5', 4); ctx.beginPath(); pBox(px + 16, sy, pw - 32, sh, 14)(ctx); ctx.clip(); const mx = px + pw / 2;
  if (tab) { for (let i = 0; i < 16; i++) star(px + 30 + (i * 97) % (pw - 60), sy + 14 + (i * 41) % 110, 2 + i % 3, 'rgba(255,255,255,.55)'); circ(px + pw - 66, sy + 46, 26, '#ffe9a8'); circ(px + pw - 76, sy + 40, 22, '#4a3a7d'); ell(mx, sy + sh + 20, pw * .6, 62, '#7d6bb5'); }
  else { ctx.save(); ctx.translate(mx, sy + 104); ctx.rotate(t * .12); for (let i = 0; i < 12; i++) { ctx.rotate(TAU / 12); poly([[0,0],[-46,-420],[46,-420]], 'rgba(255,255,255,.28)'); } ctx.restore(); ctx.fillStyle = '#6fae58'; ctx.fillRect(px, sy + sh - 40, pw, 44); for (let i = 0; i < pw / 22; i++) circ(px + i * 22, sy + sh - 40, 11, '#86c46c'); }
  const act = G.dexAct ? t - G.dexAct : 9, ay = sy + 118;
  const pic = () => { if (!tab) { const jump = act < .5 ? Math.sin(act / .5 * Math.PI) * 26 : 0; drawTower(k, mx, ay - jump, 2.35, { t, look: G.dexLv, rec: act < .7 ? .2 : 0 }); if (act < 1) for (let i = 0; i < 8; i++) { const a = i * TAU / 8; ctx.globalAlpha = 1 - act; star(mx + Math.cos(a) * (70 + act * 70), ay - 10 + Math.sin(a) * (50 + act * 50), 7, '#fff', 3); } ctx.globalAlpha = 1; }
    else { const zz = act < 2.2, s = k === 'boss' ? 2.2 : k === 'twins' ? 1.95 : 2.15; ctx.save(); ctx.translate(mx, ay + 56); if (zz) ctx.rotate(-Math.min(1, act * 3, (2.2 - act) * 3) * 1.3); drawFoe(k, 0, -56, s, zz ? 0 : t, {}); ctx.restore(); if (zz) for (let i = 0; i < 3; i++) text('Z', mx + 40 + i * 24, ay - 30 - i * 24 - act * 8, 22 + i * 6, '#fff', 'left', INK); } };
  ok ? pic() : drawShade(k, tab, mx, tab ? ay : ay, tab ? 1.95 : 2.35); ctx.restore(); if (ok) hit(px + 16, sy, pw - 32, sh, () => { G.dexAct = G.t; sfx(tab ? 'full' : 'up'); });
  let y = sy + sh + 28; text((tab ? 'Z' : 'P') + '-' + String(sel + 1).padStart(2, '0'), px + pw - 30, sy + 18, 14, tab ? '#fff' : '#5a7a4a', 'right'); if (ok) btn(px + pw - 114, y - 18, 94, 34, '聽介紹', () => go(() => { G.scr = 'intro'; introGo(k, true); }), '#8fc7ee', { size: 15 });
  if (!ok) { text('？？？', ip, y, 27, INK); wrap(tab ? '還沒遇到這位客人，繼續往下一座花園看看。' : '通過第 ' + (UNLOCK.findIndex(n => n > sel)) + ' 關後就會加入。', ip, y + 42, iw, 16, 24, '#6a567a'); return; }
  text(tab ? F.n : T.n, ip, y, 27, INK); const nx = ip + textW(tab ? F.n : T.n, 27) + 14;
  if (fl) { const s = (tab ? '最愛' : '') + FLAVORS[fl][0] + '香', q = textW(s, 14) + 44; box(nx, y - 14, q, 27, 13, tint, 3.5); flavorIcon(fl, nx + 18, y, .72); text(s, nx + 34, y + 1, 14, INK); } else { box(nx, y - 14, 54, 27, 13, '#cbb9e8', 3.5); text('輔助', nx + 27, y + 1, 14, INK, 'center'); }
  wrap(STORY[k], ip, y + 34, iw, 15, 21, '#6a567a'); if (!tab) { at(px + pw - 128, sy + sh - 20, .8, () => ICON.dew(1)); text('' + T.cost, px + pw - 114, sy + sh - 19, 20, '#fff', 'left', INK); } y += 90;
  const lv = G.dexLv - 1, bar = (i, n, v, s) => { const bx = ip + (i % 2) * (iw / 2 + 6), yy = y + Math.floor(i / 2) * 28, bw = iw / 2 - 6; text(n, bx, yy, 14, INK); const a = bx + 38, z = bw - 92; box(a, yy - 6, z, 11, 5.5, '#ead9b8', 3); box(a, yy - 6, Math.max(8, z * clamp(v, 0, 1)), 11, 5.5, tint); text(s, bx + bw, yy, 13, INK, 'right'); };
  const r1 = v => String(Math.round(v * 10) / 10);
  if (tab) {
    bar(0, '精神', Math.sqrt(F.hp / 1300), F.hp + ''); bar(1, '速度', F.sp / 74, F.sp + ''); bar(2, '獎勵', Math.sqrt(F.gold / 80), F.gold + ' 滴'); bar(3, '破壞', (F.bite || 1) / 5, (F.bite || 1) + ' 顆'); y += 62;
    wrap(F.d, ip, y, iw - 176, 14, 20, INK); box(px + pw - 178, y - 18, 158, 66, 12, '#fff', 4); text('推薦夥伴', px + pw - 168, y - 2, 13, '#7d6a88'); const rec = T_ORDER.filter(q => TOWERS[q].fl === F.love).slice(0, 3); rec.forEach((q, i) => drawTower(q, px + pw - 146 + i * 46, y + 26, .56, { t })); text('已哄睡 ' + (SAVE.fed[k] || 0) + ' 次', ip, y + 46, 14, '#a8683f');
  } else {
    if (T.gain) { bar(0, '露珠', [1, 1.7, 2.6][lv] / 2.6, '+' + Math.round(T.gain * [1, 1.7, 2.6][lv])); bar(1, '間隔', .5, T.every + ' 秒'); }
    else if (T.boost) { bar(0, '加速', (lv + 1) / 3, '+' + T.boost * 100 * (lv + 1) + '%'); bar(1, '範圍', T.range * LV_RANGE[lv] / 262, Math.round(T.range * LV_RANGE[lv]) + ''); }
    else { bar(0, '香氣', Math.sqrt(T.dmg * LV_DMG[lv] / 134), r1(T.dmg * LV_DMG[lv])); bar(1, '範圍', T.range * LV_RANGE[lv] / 262, Math.round(T.range * LV_RANGE[lv]) + ''); bar(2, '手速', .3 / T.rate + .15, r1(1 / T.rate) + '/秒'); bar(3, '總量', Math.sqrt(T.dmg * LV_DMG[lv] / T.rate / 78), r1(T.dmg * LV_DMG[lv] / T.rate)); }
    y += 50; [1, 2, 3].forEach(i => { const bw = (iw - 20) / 3, bx = ip + (i - 1) * (bw + 10), on = G.dexLv === i; box(bx, y, bw, 74, 12, on ? BUTTER : '#fff', on ? 6 : 4); drawTower(k, bx + bw / 2 - 20, y + 39, .82, { t, look: i }); for (let j = 0; j < i; j++) star(bx + bw - 18, y + 18 + j * 19, 7, on ? '#fff' : BUTTER, 3); hit(bx, y, bw, 74, () => { G.dexLv = i; G.dexAct = G.t; }); });
    text('能力：' + T.d, ip, y + 94, 15, '#a8683f');
  }
}

// ---------- 遊戲畫面 ----------
function drawBoard() {
  const L = LEVELS[S.lv], th = TH[L.th], key = S.lv + (S.vs ? 'v' : ''); if (board && board.key === key) return ctx.drawImage(board, 0, 0, W, H);
  board = offscreen(() => {
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W, H);
    for (let i = 0; i < 90; i++) ell((i * 211) % W, (i * 97) % H, 5 + i % 4 * 2, 3, 'rgba(255,255,255,.07)');
    ctx.save(); ctx.translate(BX, BY); ctx.scale(BS, BS);
    for (let r = 0; r < ROWS; r++) for (let c = 0; c < COLS; c++) box(c * CELL + 4, r * CELL + 4, CELL - 8, CELL - 8, 14, th.tile);
    // 路線延伸到畫面外
    const p = S.path.p.map(q => q.slice()), a = LEVELS[S.lv].path; if (a[0][0] < 0) p[0][0] = -600; if (a[0][0] >= COLS) p[0][0] = COLS * CELL + 600; if (a[0][1] < 0) p[0][1] = -300; if (a[0][1] >= ROWS) p[0][1] = ROWS * CELL + 300;
    drawRoad(p, th, 40); ctx.setLineDash([2, 22]); line(p, 'rgba(45,27,61,.16)', 6); ctx.setLineDash([]);
    L.block.forEach(b => drawProp(th.prop, cellX(b[0]), cellY(b[1]) - 2)); ctx.restore();
    for (let i = 0; i < 6; i++) { const r = 1.05, m = BX / 2; if (m > 40 && !S.vs) [m - 4, W - m + 4].forEach((x, j) => { const y = 120 + i * 78 + j * 20, py = (y - BY) / BS, on = S.path.p[0]; if (Math.abs(py - on[1]) > 62) at(x + (i % 2 ? 14 : -14), y, r, () => drawProp(th.prop, 0, 0)); }); }
  });
  board.key = key; ctx.drawImage(board, 0, 0, W, H);
}
const TRAY_Y = 508, traySlot = () => { const n = S.deck.length, w = Math.min(98, (W - 40) / n - 8); return { n, w, x0: CX - (n * (w + 8) - 8) / 2 }; };
function boardPos(x, y) { return [(x - BX) / BS, (y - BY) / BS]; }
function drawPlay() {
  const t = G.t; ctx.save(); if (S.shake > 0 && SAVE.shake) ctx.translate((Math.random() - .5) * 9, (Math.random() - .5) * 9); drawBoard(); ctx.translate(BX, BY); ctx.scale(BS, BS);
  const [bx, by] = boardPos(G.mx, G.my), hc = Math.floor(bx / CELL), hr = Math.floor(by / CELL);
  if (S.pick) { for (let r = 0; r < ROWS; r++) for (let c = 0; c < COLS; c++) if (canPlace(c, r)) box(c * CELL + 6, r * CELL + 6, CELL - 12, CELL - 12, 13, 'rgba(255,255,255,' + (.2 + Math.sin(t * 5) * .06) + ')');
    if (hc >= 0 && hr >= 0 && hc < COLS && hr < ROWS) { const ok = canPlace(hc, hr), x = cellX(hc), y = cellY(hr); if (TOWERS[S.pick].range) circ(x, y, TOWERS[S.pick].range, ok ? 'rgba(255,255,255,.2)' : 'rgba(239,91,107,.25)'); ctx.globalAlpha = .75; if (ok) drawTower(S.pick, x, y, .98, { t }); ctx.globalAlpha = 1; } }
  if (S.sel) { const w = S.sel, R = rangeOf(w); if (R) { circ(w.x, w.y, R, 'rgba(255,255,255,.18)'); ctx.setLineDash([8, 9]); arc(w.x, w.y, R, 0, TAU, '#fff', 3); ctx.setLineDash([]); } }
  const e = S.path.p[S.path.p.length - 1], it = [{ y: e[1], f: () => at(e[0], e[1] - 4, S.bite > 0 ? 1.12 : 1, () => drawTree(0, 0, S.cake / S.cakeMax, t)) }];
  S.tw.forEach(w => it.push({ y: w.y, f: () => { if (w.boost) circ(w.x, w.y + 2, 32, 'rgba(255,201,74,.28)'); drawTower(w.k, w.x, w.y - 3, w.born < .3 ? back(w.born / .3) : 1, { t: t + w.c, lv: w.lv, rec: w.rec }); if (w.nap > 0) { circ(w.x, w.y, 32, 'rgba(90,70,143,.45)'); text('Z', w.x + 10, w.y - 26 + Math.sin(t * 4) * 3, 24, '#fff', 'center', INK); text('Z', w.x + 26, w.y - 42 + Math.sin(t * 4 + 1) * 3, 17, '#fff', 'center', INK); } } }));
  S.fo.forEach(f => it.push({ y: f.y, f: () => {
    const s = f.k === 'boss' ? 1.55 : 1; drawFoe(f.k, f.x, f.y - 8 - (s - 1) * 26, s * (f.hit > 0 ? 1.07 : 1), f.t, { left: f.left, slow: f.slow > 0 });
    if (f.hp < f.max) { const w = f.k === 'boss' ? 70 : 36, y = f.y - (f.k === 'boss' ? 94 : f.k === 'twins' ? 74 : 60); box(f.x - w / 2, y, w, 6, 3, '#fff', 3.5); box(f.x - w / 2, y, Math.max(3, w * (1 - f.hp / f.max)), 6, 3, MINT); } // 睡意條
    if (f.stun > 0) { text('Z', f.x + 14, f.y - 50 + Math.sin(t * 6) * 3, 20, '#d9c8fb', 'center', INK); text('z', f.x + 27, f.y - 62 + Math.sin(t * 6 + 1) * 3, 15, '#d9c8fb', 'center', INK); }
    if (f.mark > 0) circ(f.x - 20, f.y - 34, 5.5, '#aedccd', 3.4);
    if (f.love > 0) { const y = f.y - 74; circ(f.x - 4, y, 5, JAM); circ(f.x + 4, y, 5, JAM); poly([[f.x - 9, y + 2], [f.x + 9, y + 2], [f.x, y + 12]], JAM); } } }));
  S.fx.filter(f => f.kind === 'sleep').forEach(f => it.push({ y: f.y, f: () => { ctx.save(); ctx.globalAlpha = Math.min(1, f.l * 2); ctx.translate(f.x, f.y + 12); ctx.rotate((f.left ? 1 : -1) * Math.min(1, (f.m - f.l) * 4) * 1.4); drawFoe(f.k, 0, -20, f.k === 'boss' ? 1.4 : .95, 0, { left: f.left }); ctx.restore(); for (let i = 0; i < 2; i++) text('Z', f.x + 12 + i * 13, f.y - 24 - (f.m - f.l) * 34 - i * 14, 15 + i * 5, '#fff', 'center', INK); } }));
  it.sort((a, b) => a.y - b.y).forEach(q => q.f());
  for (const b of S.sh) { if (b.roll) { ell(b.x, b.y + 15, 16, 5, 'rgba(45,27,61,.3)'); ctx.save(); ctx.translate(b.x, b.y - 3); ctx.rotate(b.d / 17); vol('#e3e06a', 5, pCirc(0, 0, 16), { d: 5 }); [[-6, -5], [6, -3], [0, 7]].forEach(q => circ(q[0], q[1], 1.8, 'rgba(120,130,20,.5)')); leaf(0, -15, 10, 5, -.4, LEAF, 0); ctx.restore(); } else if (b.k === 'pomeg') circ(b.x, b.y, 5, '#ff5f7d', 3.6); else if (b.k === 'lavender') { circ(b.x, b.y, 8, '#c9b6fa', 4); text('z', b.x, b.y, 12, '#fff', 'center', INK); } else if (b.k === 'clover') at(b.x, b.y, .5, () => [0, 1, 2, 3].forEach(i => { const a = i * 1.571 + b.x / 20; circ(Math.cos(a) * 7, Math.sin(a) * 7, 7, '#8fdc78', 4); })); else if (b.k === 'euca') circ(b.x, b.y, 6.5, '#aedccd', 4); else if (b.k === 'bamboo') { const a = Math.atan2(b.ty - b.y, b.tx - b.x); ctx.save(); ctx.translate(b.x, b.y); ctx.rotate(a); line([[-22, 0], [-6, 0]], 'rgba(255,255,255,.6)', 4); leaf(-12, 0, 28, 6, 0, '#a5d468'); ctx.restore(); } else if (b.k === 'lily') bell(b.x, b.y, .42, '#fff', b.x / 30); else if (b.k === 'mint') leaf(b.x - 8, b.y, 17, 7, .3, '#a5ead0', 0); else if (b.k === 'foxtail') ell(b.x, b.y, 5.5, 3.6, '#ffe08a', 3.2); else { ell(b.tx, b.ty + 16, 10, 4, 'rgba(45,27,61,.3)'); flower(b.x - 6, b.y, 1.3, '#a59bf0'); flower(b.x + 6, b.y - 2, 1.3, '#aac8ff'); flower(b.x, b.y + 6, 1.3, '#f7b6d6'); } }
  for (const f of S.fx) { const a = f.l / f.m; if (f.kind === 'beam') { const an = Math.atan2(f.y2 - f.y, f.x2 - f.x), len = Math.hypot(f.x2 - f.x, f.y2 - f.y); ctx.globalAlpha = Math.min(1, a * 1.6); for (let i = 0; i < 4; i++) { const q = (1 - a) * .8 + i * .16; if (q > 1) continue; arc(f.x + Math.cos(an) * len * q, f.y + Math.sin(an) * len * q, 13 + q * 13, an - .9, an + .9, INK, 8); arc(f.x + Math.cos(an) * len * q, f.y + Math.sin(an) * len * q, 13 + q * 13, an - .9, an + .9, f.c, 4.5); } } else if (f.kind === 'ring') { ctx.globalAlpha = a; arc(f.x, f.y, f.R * (1 - a * .7), 0, TAU, f.c, 7); } else if (f.kind === 'zap') { ctx.globalAlpha = a; const mx = (f.x + f.x2) / 2, my = (f.y + f.y2) / 2 - 16; line([[f.x, f.y], [mx, my], [f.x2, f.y2]], INK, 9); line([[f.x, f.y], [mx, my], [f.x2, f.y2]], '#e8f26a', 5); circ(f.x2, f.y2, 9, '#fff'); } else if (!f.kind) { ctx.globalAlpha = a; circ(f.x, f.y, f.r, f.c); } } ctx.globalAlpha = 1;
  for (const p of S.pops) { ctx.globalAlpha = Math.min(1, p.l * 2); text(p.s, p.x, p.y, 17, p.c, 'center', INK); } ctx.globalAlpha = 1; ctx.restore();
  hud();
}
function chip(x, w, icon, s, c) { box(x, 10, w, 42, 13, c || CREAM, 5); at(x + 24, 31, 1, () => icon(.95)); text(s, x + 44, 32, 20, INK); }
function hud() {
  if (S.vs) return vsHud();
  const L = LEVELS[S.lv]; chip(16, 112, ICON.dew, '' + Math.floor(S.sugar)); chip(138, 118, ICON.fruit, S.cake + '/' + S.cakeMax, S.cake <= S.cakeMax * .3 ? '#ffb3b3' : CREAM);
  const lw = 270; box(CX - lw / 2, 10, lw, 42, 13, CREAM, 5); text(L.n, CX - lw / 2 + 16, 32, 16, INK); const dn = DIFFS[S.diff]; box(CX - 4, 19, 46, 24, 8, dn.c, 3); text(dn.n, CX + 19, 32, 13, INK, 'center'); text(S.wave + '/' + S.waves + ' 波', CX + lw / 2 - 12, 32, 16, INK, 'right');
  if (!S.over && !S.queue.length && S.wave < S.waves) btn(W - 292, 10, 158, 40, (S.wave ? '下一波 ' : '入夜 ') + Math.ceil(S.next), callWave, MINT, { size: 17 });
  btn(W - 124, 10, 50, 40, '×' + S.speed, () => { S.speed = S.speed % 3 + 1; }, S.speed > 1 ? BUTTER : CREAM, { size: 17 }); btn(W - 64, 10, 48, 40, '', () => { S.paused = true; S.pick = null; }, CREAM, { icon: ICON.pause });
  // 菜單列
  box(-20, TRAY_Y, W + 40, 130, 0, '#8a5136', 6); ctx.fillStyle = '#a8683f'; ctx.fillRect(0, TRAY_Y + 3, W, 8);
  const q = traySlot(); S.deck.forEach((k, i) => {
    const T = TOWERS[k], x = q.x0 + i * (q.w + 8), on = S.pick === k, y = TRAY_Y + (on ? 6 : 16), ok = S.sugar >= T.cost; box(x, y, q.w, 70, 12, on ? '#fff' : CREAM, on ? 7 : 5); if (T.fl) flavorIcon(T.fl, x + 17, y + 16, .72);
    drawTower(k, x + q.w / 2 + 6, y + 29, .72, { t: ok ? G.t + i : 0 }); at(x + q.w / 2 - 17, y + 59, .5, () => ICON.dew(1)); text('' + T.cost, x + q.w / 2 - 6, y + 60, 15, ok ? INK : '#c23a4c'); if (!ok) box(x, y, q.w, 70, 12, 'rgba(80,60,95,.42)');
    hit(x, TRAY_Y, q.w, 92, id => { if (!ok) return sfx('no'); S.sel = null; S.pick = on ? null : k; S.drag = on ? null : id; sfx('tap'); }, true);
  });
  if (S.pick) { const T = TOWERS[S.pick], s = T.n + '：' + T.d, w = textW(s, 16) + 36; box(CX - w / 2, TRAY_Y - 42, w, 32, 12, '#fff', 4); text(s, CX, TRAY_Y - 25, 16, INK, 'center'); }
  else if (S.tip > 0 && !S.sel && !S.over) { const w = textW(L.tip, 17) + 40; box(CX - w / 2, TRAY_Y - 44, w, 34, 13, CREAM, 4); text(L.tip, CX, TRAY_Y - 26, 17, INK, 'center'); }
  if (S.sel) towerMenu(S.sel);
  if (G.toast) { const F = FOES[G.toast.k]; box(CX - 172, 62, 344, 50, 14, '#e4dcff', 5); drawFoe(G.toast.k, CX - 142, 89, .62, G.t, {}); text('新客人：' + F.n + '，最愛' + FLAVORS[F.love][0] + '香', CX - 112, 88, 17, INK); flavorIcon(F.love, CX + 148, 87, .8); }
  if (S.banner) { const a = S.banner.t, s = a < .3 ? back(a / .3) : 1; ctx.globalAlpha = clamp((2 - a) * 3, 0, 1); at(CX, 250, s, () => text(S.banner.s, 0, 0, 62, BUTTER, 'center', INK)); ctx.globalAlpha = 1; }
  if (S.over) return result(); if (S.paused) pause();
}
function towerMenu(w) {
  const T = TOWERS[w.k], c = upCost(w), mw = 214, pad = S.vs ? vsPanel().w + 14 : 10, x = clamp(BX + w.x * BS + 46, pad, W - mw - pad), xx = BX + w.x * BS + 46 + mw > W - pad ? BX + w.x * BS - 46 - mw : x, y = clamp(BY + w.y * BS - 70, 62, TRAY_Y - 160);
  hit(xx, y, mw, 150, () => {}); card(xx, y, mw, 150); text(T.n, xx + 16, y + 24, 18, INK); text('等級 ' + w.lv, xx + mw - 14, y + 24, 14, '#7d6a88', 'right');
  btn(xx + 14, y + 42, mw - 28, 42, c ? '升級 ' + c : '已經最高級', () => doUp(w), MINT, { off: !c || S.sugar < c, size: 18 }); btn(xx + 14, y + 96, mw - 28, 36, '收回 +' + sellVal(w), () => doSell(w), '#f7a8c4', { size: 16 });
}
function veil() { G.btns = []; ctx.fillStyle = 'rgba(32,16,50,.62)'; ctx.fillRect(0, 0, W, H); }
function pause() {
  veil(); card(CX - 190, 120, 380, 372); text('休息一下', CX, 158, 30, INK, 'center'); text('音樂', CX - 140, 208, 17, INK); pips(CX - 40, 188, SAVE.music, v => SAVE.music = v); text('音效', CX - 140, 256, 17, INK); pips(CX - 40, 236, SAVE.sfx, v => SAVE.sfx = v);
  btn(CX - 140, 292, 280, 50, '繼續', () => doPause(false)); if (!NET.on) btn(CX - 140, 356, 280, 50, '重新開始', () => go(() => S.vs ? startVersus() : startLevel(S.lv)), MINT); btn(CX - 140, 420, 280, 50, S.vs ? '離開對戰' : '回到地圖', NET.on ? netLeave : to(S.vs ? 'vs' : 'map'), '#f7a8c4');
}
function result() {
  veil(); const o = S.over, a = S.overT; ctx.save(); const s = back(clamp(a / .35, 0, 1)); ctx.translate(CX, 300); ctx.scale(s, s); ctx.translate(-CX, -300); card(CX - 250, 86, 500, 428);
  if (o.win) {
    text('大家都睡著了！', CX, 130, 36, INK, 'center'); for (let i = 0; i < 3; i++) { const q = a - .4 - i * .25, x = CX + (i - 1) * 92, y = i === 1 ? 194 : 206; star(x, y, 38, '#e2d3bd', 6); if (i < o.st && q > 0) { at(x, y, back(clamp(q / .3, 0, 1)), () => star(0, 0, 38, BUTTER, 6)); if (!o['s' + i]) { o['s' + i] = 1; sfx('star'); } } }
    if (o.unlock) { text('新夥伴加入！', CX, 274, 19, '#8a5136', 'center'); drawTower(o.unlock, CX - 100, 344, 1.5, { t: G.t }); text(TOWERS[o.unlock].n, CX - 40, 328, 23, INK); text(TOWERS[o.unlock].d, CX - 40, 358, 14, '#6a567a'); }
    else { drawFoe('cap', CX - 80, 340, 1.3, 0, {}); drawTree(CX, 334, 1, G.t); drawFoe('slipper', CX + 80, 340, 1.3, 0, { left: 1 }); }
    if (a > .5) { btn(CX - 214, 430, 200, 56, '回到地圖', to('map'), '#f7a8c4'); if (S.lv < LEVELS.length - 1) btn(CX + 14, 430, 200, 56, '下一關', () => go(() => { G.page = S.lv + 1 >= 10 ? 1 : 0; enterLevel(S.lv + 1); })); else btn(CX + 14, 430, 200, 56, '再玩一次', () => go(() => startLevel(S.lv))); }
  } else {
    text('果子被吃光了…', CX, 132, 36, INK, 'center'); drawFoe('boss', CX, 270, 1.9, G.t, {}); text(S.diff === 'easy' ? '試試升級夥伴，或是用牠們最愛的香味' : '太難的話，可以到設定調低難度', CX, 368, 17, '#6a567a', 'center');
    if (a > .5) { btn(CX - 220, 430, 138, 56, '地圖', to('map'), '#f7a8c4'); btn(CX - 69, 430, 138, 56, '調難度', () => go(() => { G.from = 'map'; G.scr = 'set'; }), MINT); btn(CX + 82, 430, 138, 56, '再試一次', () => go(() => startLevel(S.lv))); }
  }
  ctx.restore();
}

// ---------- 輸入 ----------
function pos(e) { const r = cv.getBoundingClientRect(); return [(e.clientX - r.left) * W / r.width, (e.clientY - r.top) * H / r.height]; }
const find = (x, y) => { for (let i = G.btns.length - 1; i >= 0; i--) if (inR(G.btns[i], x, y)) return G.btns[i]; };
cv.addEventListener('pointermove', e => { const [x, y] = pos(e), p = PTR.get(e.pointerId); if (p) { p.cx = x; p.cy = y; } if (!p || !p.z) { G.mx = x; G.my = y; } });
cv.addEventListener('pointerdown', e => {
  e.preventDefault(); initAudio(); const [x, y] = pos(e); if (G.fade) return; const b = find(x, y), p = { x, y, cx: x, cy: y, z: !!b && b.now === 'z' }; PTR.set(e.pointerId, p);
  if (!p.z) { G.mx = x; G.my = y; } if (b && b.now) b.fn(e.pointerId); // 殭屍方的手指不影響植物方的游標
});
cv.addEventListener('pointerup', e => {
  const [px, py] = pos(e), d = PTR.get(e.pointerId); PTR.delete(e.pointerId); if (!d || d.z) return; G.mx = px; G.my = py; if (G.fade) return;
  const b = find(px, py), drag = !!S && S.drag === e.pointerId; if (drag) S.drag = null;
  if (b && !b.now && inR(b, d.x, d.y)) { if (!G.ask || G.scr !== 'set') sfx('tap'); return b.fn(); }
  if (G.scr !== 'play' || !S || S.paused || S.over) return;
  const [x, y] = boardPos(px, py), c = Math.floor(x / CELL), r = Math.floor(y / CELL), on = c >= 0 && r >= 0 && c < COLS && r < ROWS && (S.vs || py < TRAY_Y);
  if (b && !(drag && on && !b.now)) return; // 還在卡片上：保持選取，改用點的
  if (S.pick) { if (on && doPlace(S.pick, c, r)) S.pick = null; else if (!on) S.pick = null; return; }
  S.sel = on ? S.tw.find(w => w.c === c && w.r === r && w !== S.sel) || null : null; if (S.sel) sfx('tap');
});
cv.addEventListener('pointercancel', e => { PTR.delete(e.pointerId); if (S && S.drag === e.pointerId) S.drag = null; });
addEventListener('contextmenu', e => e.preventDefault());
document.addEventListener('visibilitychange', () => { if (document.hidden) { if (S && !S.over && G.scr === 'play') doPause(true); VO.auto = false; hush(); if (AC) AC.suspend(); } else if (AC) AC.resume(); });

// ---------- 主迴圈 ----------
let last = performance.now();
function frame(n) {
  const dt = Math.min(.05, (n - last) / 1000); last = n; G.t += dt;
  if (G.scr === 'play' && S) for (let i = 0, k = S.over ? 1 : S.speed; i < k; i++) step(dt);
  if (G.toast && (G.toast.t -= dt) <= 0) G.toast = null;
  if (G.fade) { G.fade.t += dt; if (G.fade.t > .2 && G.fade.fn) { const f = G.fade.fn; G.fade.fn = null; f(); } if (G.fade.t > .42) G.fade = null; }
  netTick(dt); voiceTick(); music(); ctx.setTransform(K, 0, 0, K, 0, 0); G.btns = [];
  ({ title: drawTitle, map: drawMap, set: drawSettings, dex: drawDex, play: drawPlay, vs: drawVs, vsmode: drawVsMode, net: drawNet, intro: drawIntro, deck: drawDeck })[G.scr]();
  if (G.scr !== 'play' && S && S.vs) { S = null; resize(); }
  if (G.scr === 'title') G.from = 'title'; if (G.scr !== 'intro') VO.auto = false;
  if (G.fade) { const q = G.fade.t < .2 ? G.fade.t / .2 : (.42 - G.fade.t) / .22; ctx.fillStyle = INK; ctx.beginPath(); ctx.rect(0, 0, W, H); ctx.arc(CX, H / 2, Math.max(0, (1 - clamp(q, 0, 1)) * W * .62), 0, TAU, true); ctx.fill(); }
  requestAnimationFrame(frame);
}
requestAnimationFrame(frame);
