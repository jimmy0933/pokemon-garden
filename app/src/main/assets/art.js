'use strict';
const cv = document.getElementById('c');
let ctx = cv.getContext('2d');
const FONT = 'system-ui,"Noto Sans TC","PingFang TC","Microsoft JhengHei",sans-serif';
const INK = '#2d1b3d', CREAM = '#fff4dc', BUTTER = '#ffc94a', JAM = '#ef5b6b', MINT = '#5fcfae', SKY = '#6aa8f0', GRAPE = '#a884ec';
const TAU = Math.PI * 2, clamp = (v, a, b) => Math.max(a, Math.min(b, v));
const back = t => 1 + 2.7 * Math.pow(t - 1, 3) + 1.7 * Math.pow(t - 1, 2);

// 貼紙風：每個形狀都有深色外框
function shape(fill, lw, fn) { ctx.beginPath(); fn(ctx); if (lw) { ctx.lineJoin = ctx.lineCap = 'round'; ctx.strokeStyle = INK; ctx.lineWidth = lw; ctx.stroke(); } if (fill) { ctx.fillStyle = fill; ctx.fill(); } }
const circ = (x, y, r, c, lw) => shape(c, lw, k => k.arc(x, y, Math.max(0, r), 0, TAU));
const ell = (x, y, a, b, c, lw, rot) => shape(c, lw, k => k.ellipse(x, y, a, b, rot || 0, 0, TAU));
function box(x, y, w, h, r, c, lw) { r = Math.min(r, w / 2, h / 2); shape(c, lw, k => { k.moveTo(x + r, y); k.arcTo(x + w, y, x + w, y + h, r); k.arcTo(x + w, y + h, x, y + h, r); k.arcTo(x, y + h, x, y, r); k.arcTo(x, y, x + w, y, r); k.closePath(); }); }
const poly = (pts, c, lw) => shape(c, lw, k => { pts.forEach((p, i) => i ? k.lineTo(p[0], p[1]) : k.moveTo(p[0], p[1])); k.closePath(); });
function line(pts, c, w) { ctx.beginPath(); pts.forEach((p, i) => i ? ctx.lineTo(p[0], p[1]) : ctx.moveTo(p[0], p[1])); ctx.lineCap = ctx.lineJoin = 'round'; ctx.strokeStyle = c; ctx.lineWidth = w; ctx.stroke(); }
function arc(x, y, r, a, b, c, w) { ctx.beginPath(); ctx.arc(x, y, r, a, b); ctx.lineCap = 'round'; ctx.strokeStyle = c; ctx.lineWidth = w; ctx.stroke(); }
function text(s, x, y, size, c, al, out) {
  ctx.font = '800 ' + size + 'px ' + FONT; ctx.textAlign = al || 'left'; ctx.textBaseline = 'middle';
  if (out) { ctx.lineJoin = 'round'; ctx.lineWidth = Math.max(4, size / 5); ctx.strokeStyle = out; ctx.strokeText(s, x, y); }
  ctx.fillStyle = c; ctx.fillText(s, x, y);
}
function textW(s, size) { ctx.font = '800 ' + size + 'px ' + FONT; return ctx.measureText(s).width; }
function wrap(s, x, y, w, size, lh, c, al) { ctx.font = '800 ' + size + 'px ' + FONT; const out = []; let l = ''; for (const ch of s) { if (ctx.measureText(l + ch).width > w && !'，。！？、'.includes(ch)) { out.push(l); l = ch; } else l += ch; } out.push(l); out.forEach((t, i) => text(t, x, y + i * lh, size, c, al)); }
function at(x, y, s, fn) { ctx.save(); ctx.translate(x, y); ctx.scale(s, s); fn(); ctx.restore(); }
function star(x, y, r, c, lw) { const p = []; for (let i = 0; i < 10; i++) { const a = -Math.PI / 2 + i * Math.PI / 5, q = i % 2 ? r * .52 : r; p.push([x + Math.cos(a) * q, y + Math.sin(a) * q]); } poly(p, c, lw); }
function face(x, y, s, mood) {
  ell(x - 7 * s, y, 2.6 * s, 3.4 * s, INK); ell(x + 7 * s, y, 2.6 * s, 3.4 * s, INK);
  circ(x - 6.2 * s, y - 1.3 * s, 1 * s, '#fff'); circ(x + 7.8 * s, y - 1.3 * s, 1 * s, '#fff');
  ell(x - 12 * s, y + 5 * s, 3 * s, 2 * s, 'rgba(239,91,107,.5)'); ell(x + 12 * s, y + 5 * s, 3 * s, 2 * s, 'rgba(239,91,107,.5)');
  if (mood) ell(x, y + 5.5 * s, 2.6 * s, 3.2 * s, '#8c2f45'); else arc(x, y + 3.4 * s, 3.4 * s, .25, Math.PI - .25, INK, 1.8 * s);
}

// ---------- 小圖示 ----------
const ICON = {
  sugar(s) { at(0, 0, s, () => { poly([[0,-11],[11,-5],[11,6],[0,12],[-11,6],[-11,-5]], '#fff', 5); poly([[0,-11],[11,-5],[0,1],[-11,-5]], '#fff'); poly([[0,1],[11,-5],[11,6],[0,12]], '#cfe3f5'); poly([[0,1],[-11,-5],[-11,6],[0,12]], '#e8f2fb'); }); },
  cake(s) { at(0, 0, s, () => { poly([[-13,-2],[10,-9],[13,-2],[13,11],[-13,11]], '#ffe3a8', 5); poly([[-13,-2],[10,-9],[13,-2]], '#fff'); ctx.fillStyle = JAM; ctx.fillRect(-13, 3, 26, 3); circ(3, -10, 4, JAM, 3); }); },
  gear(s) { at(0, 0, s, () => { for (let i = 0; i < 8; i++) { ctx.save(); ctx.rotate(i * Math.PI / 4); box(-2.8, -13, 5.6, 7, 2, INK); ctx.restore(); } circ(0, 0, 9, INK); circ(0, 0, 3.8, CREAM); }); },
  pause() { box(-7, -9, 5, 18, 2, INK); box(2, -9, 5, 18, 2, INK); },
  back() { line([[5,-9],[-5,0],[5,9]], INK, 5); },
  book() { box(-12, -9, 24, 18, 3, '#fff', 4); line([[0,-9],[0,9]], INK, 2.5); line([[-8,-3],[-4,-3]], GRAPE, 2.5); line([[4,-3],[8,-3]], GRAPE, 2.5); },
  lock() { arc(0, -4, 7, Math.PI, 0, INK, 4); box(-10, -4, 20, 15, 4, INK); circ(0, 3, 2.4, BUTTER); }
};

// ---------- 甜點夥伴 ----------
function drawTower(k, x, y, s, o) {
  o = o || {}; const t = o.t || 0, lv = o.lv || 0, rec = o.rec > 0 ? o.rec * 5 : 0;
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s);
  ell(0, 25, 24, 6, 'rgba(45,27,61,.22)');
  const br = Math.sin(t * 2.6) * .025; ctx.translate(0, 26); ctx.scale(1 + br + rec * .1, 1 - br - rec * .12); ctx.translate(0, -26);
  const m = rec > 0;
  if (k === 'pudding') {
    ell(0, 23, 27, 6, '#fff', 4);
    poly([[-16,-14],[16,-14],[23,21],[-23,21]], '#ffd76b', 5);
    shape('#a8562a', 0, c => { c.moveTo(-17,-14); c.lineTo(17,-14); c.lineTo(19,-3); c.quadraticCurveTo(14,4,10,-3); c.quadraticCurveTo(4,-6,2,0); c.quadraticCurveTo(-4,8,-8,-2); c.quadraticCurveTo(-14,-5,-19,-3); c.closePath(); });
    ell(0, -14, 17, 5, '#c26f38', 4); circ(0, -20, 5, JAM, 3.5); face(0, 9, .95, m);
  } else if (k === 'jar') {
    box(-20, -14, 40, 38, 12, '#d9eefb', 5); box(-17, 0, 34, 21, 9, '#fff'); box(-17, -23, 34, 11, 4, MINT, 4);
    line([[-13,-8],[-13,2]], 'rgba(255,255,255,.95)', 4); circ(-7, 9, 6, null, 2); circ(7, 9, 6, null, 2); face(0, 9, .85, m);
    at(14, -26 + Math.sin(t * 3) * 1.5, .5, () => ICON.sugar(1));
  } else if (k === 'ice') {
    poly([[-15,4],[15,4],[0,28]], '#e9a552', 5); line([[-8,8],[4,20]], '#b9762c', 2); line([[8,8],[-4,20]], '#b9762c', 2);
    circ(-10, -6, 13, '#8fd6f5', 5); circ(11, -7, 13, '#f7a8c4', 5); face(-10, -5, .55, m); face(11, -6, .55, m);
    circ(0, -21, 9, '#fff', 4); star(0, -21, 5, '#8fd6f5');
  } else if (k === 'popcorn') {
    [[-13,-12],[0,-17],[13,-12],[-6,-22],[8,-23]].forEach((p, i) => { circ(p[0], p[1] - (m ? 3 : 0), 8, i % 2 ? '#fff' : '#ffeeb0', 4); });
    [[-13,-12],[0,-17],[13,-12]].forEach(p => circ(p[0], p[1], 6, '#fff7d8'));
    poly([[-21,-9],[21,-9],[16,25],[-16,25]], '#fff', 5); poly([[-21,-9],[-11,-9],[-8,25],[-16,25]], JAM); poly([[21,-9],[11,-9],[8,25],[16,25]], JAM); face(0, 7, .8, m);
  } else if (k === 'cotton') {
    line([[0,8],[0,27]], INK, 8); line([[0,8],[0,26]], CREAM, 4);
    const w = Math.sin(t * 3) * 1.5; [[-14,0],[14,0],[-10,-14],[11,-14],[0,-21]].forEach(p => circ(p[0] + w, p[1], 12, '#f9b8dc', 5));
    [[-14,0],[14,0],[-10,-14],[11,-14],[0,-21],[0,-5]].forEach((p, i) => circ(p[0] + w, p[1], 12, i % 2 ? '#c9d6ff' : '#f9b8dc')); circ(w, -5, 13, '#fbd0e8'); face(w, -5, .85, m);
  } else if (k === 'mochi') {
    ell(0, 21, 26, 7, '#5fa85a', 4); circ(-15, 12, 9, '#c9e8a8', 4); circ(15, 12, 9, '#f7b8c8', 4);
    ell(0, 0, 22, 19, '#fff', 5); ell(0, 10, 16, 6, '#efe6f2'); face(0, 0, 1, m); ell(0, -19, 10, 5, INK); ell(0, -20, 7, 3, '#6a4a7d');
  } else if (k === 'soda') {
    line([[6,-10],[13,-33],[20,-34]], INK, 8); line([[6,-10],[13,-33],[20,-34]], JAM, 4);
    poly([[-18,-16],[18,-16],[14,25],[-14,25]], '#f3f7c8', 5); poly([[-17,-6],[17,-6],[13.5,24],[-13.5,24]], '#dbe85a');
    circ(-17, -16, 10, '#ffe14a', 4); circ(-17, -16, 6, '#fff6b0'); for (let i = 0; i < 3; i++) circ(-7 + i * 7, 22 - ((t * 14 + i * 9) % 26), 2, 'rgba(255,255,255,.85)'); face(0, 8, .8, m);
  } else if (k === 'candle') {
    circ(0, -30, 13 + Math.sin(t * 5) * 2, 'rgba(255,201,74,.3)');
    box(-22, 2, 44, 23, 5, '#8a5136', 5); shape('#fff', 0, c => { c.moveTo(-22,2); c.lineTo(22,2); c.lineTo(22,8); c.quadraticCurveTo(16,14,11,8); c.quadraticCurveTo(5,15,0,8); c.quadraticCurveTo(-6,15,-11,8); c.quadraticCurveTo(-16,14,-22,8); c.closePath(); });
    box(-15, -8, 30, 11, 4, '#ffd3df', 4); box(-3.5, -24, 7, 16, 2, SKY, 3.5); const f = Math.sin(t * 11) * 1.4;
    shape('#ff9d3c', 3, c => { c.moveTo(0, -40 - f); c.quadraticCurveTo(8, -28, 0, -25); c.quadraticCurveTo(-8, -28, 0, -40 - f); }); face(0, 16, .75, m);
  }
  ctx.restore();
  for (let i = 0; i < lv; i++) star(x + (i - (lv - 1) / 2) * 13 * s, y + 31 * s, 6.5 * s, BUTTER, 3);
}

// ---------- 夢遊殭屍 ----------
function sleeper(t, o) {
  const sk = o.skin || '#b7b2e8', st = Math.sin(t * 7);
  ell(-6 + st * 3, 25, 7, 4.5, o.shoe || sk, 4); ell(7 - st * 3, 25, 7, 4.5, o.shoe || sk, 4);
  box(-14, 0, 28, 24, 9, o.pj, 5); ctx.fillStyle = 'rgba(255,255,255,.45)'; [-8, -1, 6].forEach(x => ctx.fillRect(x, 3, 3, 18));
  ell(16, 6 + st, 10, 4.5, sk, 4, .1); circ(0, -11, 17, sk, 5);
  if (o.cap) { shape(o.cap, 4, c => { c.moveTo(-17, -17); c.quadraticCurveTo(-6, -42, -26, -36 + st * 2); c.quadraticCurveTo(-2, -52, 17, -17); c.closePath(); }); box(-19, -21, 38, 8, 4, '#fff', 4); circ(-27, -34 + st * 2, 5, '#fff', 3.5); }
  // 閉著眼睛流口水
  arc(1, -10, 4, .2, Math.PI - .2, INK, 2.4); arc(12, -10, 3.4, .2, Math.PI - .2, INK, 2.4);
  ell(-6, -4, 3.4, 2.2, 'rgba(239,91,107,.4)'); ell(7, -2, 4, 2.6 + st * .6, '#6d3355'); ell(10, 2.5, 1.7, 3, '#bfe6ff');
}
function drawFoe(k, x, y, s, t, o) {
  o = o || {}; ctx.save(); ctx.translate(x, y); ctx.scale(s * (o.left ? -1 : 1), s);
  ell(0, 28, 19, 5, 'rgba(45,27,61,.22)'); ctx.rotate(Math.sin(t * 3.5) * .06); ctx.translate(0, -Math.abs(Math.sin(t * 7)) * 2);
  if (k === 'cap') sleeper(t, { pj: '#6aa8f0', cap: '#4a7fd0' });
  else if (k === 'mini') at(0, 9, .68, () => sleeper(t * 1.3, { pj: BUTTER, cap: JAM }));
  else if (k === 'slipper') { sleeper(t * 1.5, { pj: '#f7a8c4', shoe: '#fff' }); [-7, 7].forEach(a => { ell(a + 1, 18, 2, 5, '#fff', 3); ell(a + 5, 18, 2, 5, '#fff', 3); }); ell(0, -23, 18, 7, '#f07ba0', 4); [[-8,-27],[2,-29],[11,-26]].forEach(p => circ(p[0], p[1], 5, '#ffc2d6', 3)); }
  else if (k === 'blanket') { sleeper(t, { pj: '#fff' }); shape('#5a9e8f', 5, c => { c.moveTo(-22, 27); c.quadraticCurveTo(-30, -10, -12, -28); c.quadraticCurveTo(0, -36, 9, -27); c.quadraticCurveTo(-8, -18, -8, -2); c.quadraticCurveTo(14, 4, 22, 27); c.closePath(); }); [[-14,-12],[-14,8],[0,14],[-8,-24]].forEach(p => star(p[0], p[1], 5, '#ffe9a8')); }
  else if (k === 'pillow') { sleeper(t, { pj: '#c6e08a', cap: '#7fb52e' }); ctx.save(); ctx.translate(21, 4); ctx.rotate(.12); box(-9, -19, 18, 38, 8, '#fff', 5); line([[-3,-10],[-3,10]], '#d5cbe6', 2.5); line([[4,-10],[4,10]], '#d5cbe6', 2.5); ctx.restore(); }
  else if (k === 'twins') { at(0, -23, .72, () => sleeper(t + 1, { pj: BUTTER, cap: JAM })); at(0, 9, .72, () => sleeper(t, { pj: MINT })); line([[-23,-8],[25,-8]], INK, 9); line([[-23,-8],[25,-8]], '#c58a52', 5); line([[-22,-30],[-22,26]], INK, 8); line([[-22,-30],[-22,26]], '#c58a52', 4); }
  else if (k === 'bubble') { sleeper(t, { pj: GRAPE, cap: '#7b56c8' }); circ(0, -6, 38 + Math.sin(t * 4), 'rgba(190,230,255,.32)', 0); arc(0, -6, 38 + Math.sin(t * 4), 0, TAU, '#fff', 2.5); arc(0, -6, 31, 3.5, 4.3, '#fff', 5); }
  else if (k === 'clock') { sleeper(t, { pj: '#ff9d3c' }); const r = Math.sin(t * 24) * 2; circ(-8 + r, -34, 6, JAM, 4); circ(9 + r, -34, 6, JAM, 4); circ(r, -26, 11, '#fff', 4.5); line([[r, -32],[r, -26],[r + 5, -24]], INK, 2.5); }
  else if (k === 'boss') { sleeper(t, { pj: '#8d6bd0', skin: '#a5c9b4', cap: '#c9405e' }); shape('#fff', 4, c => { c.moveTo(-9, 2); c.lineTo(14, 2); c.quadraticCurveTo(13, 17, 2, 18); c.quadraticCurveTo(-9, 17, -9, 2); }); at(2, 9, .4, () => ICON.cake(1)); line([[27, 14],[27, -18]], INK, 6); line([[27, 14],[27, -14]], '#dfe6ee', 3); [22, 27, 32].forEach(a => line([[a, -16],[a, -26]], INK, 3.5)); line([[22,-16],[32,-16]], INK, 4); }
  if (o.slow) { ctx.globalAlpha = .45; circ(0, -2, 27, '#9fe0ff'); ctx.globalAlpha = 1; star(-14, -30, 5, '#fff', 2); star(15, -28, 5, '#fff', 2); }
  ctx.restore();
}

// ---------- 場景 ----------
const TH = {
  town:   { bg: '#7c9f6a', tile: '#8bb077', road: '#f2d5a0', edge: '#b98a55', prop: 'lamp' },
  brick:  { bg: '#a9685a', tile: '#b97868', road: '#e9d8c6', edge: '#7a4540', prop: 'crate' },
  park:   { bg: '#4f7f6e', tile: '#5b8e7b', road: '#d9cda0', edge: '#3a6054', prop: 'bush' },
  plaza:  { bg: '#8a8fb5', tile: '#989dc2', road: '#f3ead8', edge: '#666a92', prop: 'fountain' },
  market: { bg: '#6a4a7d', tile: '#77558b', road: '#ffc98a', edge: '#472e5a', prop: 'stall' },
  dock:   { bg: '#3f86a0', tile: '#4b94ae', road: '#d6a877', edge: '#7d5433', prop: 'crate' },
  maple:  { bg: '#c98a4b', tile: '#d59958', road: '#f7e3bd', edge: '#8f5a2c', prop: 'maple' },
  snow:   { bg: '#c3d8ea', tile: '#d2e3f1', road: '#a9836b', edge: '#7b5c4a', prop: 'pine' },
  star:   { bg: '#3b4580', tile: '#46518f', road: '#b9b2ea', edge: '#252c5c', prop: 'lamp' },
  dream:  { bg: '#e59ab8', tile: '#ecaac5', road: '#fff4dc', edge: '#a85a7d', prop: 'candy' }
};
function drawProp(p, x, y) {
  ctx.save(); ctx.translate(x, y); ell(0, 25, 22, 6, 'rgba(45,27,61,.22)');
  if (p === 'lamp') { circ(0, -18, 25, 'rgba(255,215,110,.28)'); box(-3, -10, 6, 36, 2, '#5a4a6e', 4); box(-9, 21, 18, 6, 2, '#5a4a6e', 4); circ(0, -18, 10, '#ffe08a', 5); }
  if (p === 'crate') { box(-20, -12, 40, 36, 4, '#c58a52', 5); line([[-16,-8],[16,20]], '#8f5a2c', 5); line([[16,-8],[-16,20]], '#8f5a2c', 5); }
  if (p === 'bush') { [[-13,8],[13,8],[0,-6]].forEach(q => circ(q[0], q[1], 16, '#3f9a6a', 5)); [[-13,8],[13,8],[0,-6]].forEach(q => circ(q[0], q[1], 15, '#57b581')); circ(-7, -4, 3, '#fff'); circ(9, 6, 3, '#ffd3df'); }
  if (p === 'fountain') { ell(0, 14, 27, 12, '#e8e6f2', 5); ell(0, 12, 20, 7, SKY); box(-4, -8, 8, 20, 3, '#e8e6f2', 4); arc(-7, -6, 8, Math.PI, 0, '#cfeaff', 4); arc(7, -6, 8, Math.PI, 0, '#cfeaff', 4); }
  if (p === 'stall') { box(-22, 0, 44, 24, 3, '#c58a52', 5); for (let i = 0; i < 4; i++) poly([[-26+i*13,-18],[-13+i*13,-18],[-13+i*13,0],[-26+i*13,0]], i % 2 ? '#fff' : JAM, 4); circ(-8, 10, 5, BUTTER); circ(8, 10, 5, MINT); }
  if (p === 'maple') { box(-4, 4, 8, 22, 2, '#7a4a30', 4); [[-13,0],[13,0],[0,-15]].forEach(q => circ(q[0], q[1], 15, '#d9502e', 5)); [[-13,0],[13,0],[0,-15]].forEach((q, i) => circ(q[0], q[1], 14, i ? '#ef7a3c' : '#e5622f')); }
  if (p === 'pine') { box(-4, 14, 8, 12, 2, '#7a4a30', 4); poly([[-22,17],[22,17],[0,-12]], '#3f8a7a', 5); poly([[-17,1],[17,1],[0,-28]], '#4b9c8a', 5); poly([[-8,-14],[8,-14],[0,-28]], '#fff'); }
  if (p === 'candy') { box(-3, 0, 6, 26, 2, '#fff', 4); circ(0, -8, 17, JAM, 5); arc(0, -8, 11, 0, 4.6, '#fff', 5); arc(0, -8, 4, 2, 6, '#fff', 4); }
  ctx.restore();
}
function drawRoad(pts, th, w) { line(pts, INK, w + 12); line(pts, th.edge, w + 7); line(pts, th.road, w); }
// 用餐桌：終點的大蛋糕
function drawCake(x, y, f, t) {
  ctx.save(); ctx.translate(x, y); ell(0, 28, 34, 8, 'rgba(45,27,61,.25)'); ell(0, 24, 34, 8, '#fff', 5);
  box(-26, 0, 52, 24, 6, '#ffe3a8', 5); ctx.fillStyle = JAM; ctx.fillRect(-24, 10, 48, 4); box(-19, -20, 38, 21, 6, '#fff', 5);
  shape('#f9b8cc', 0, c => { c.moveTo(-25,1); c.lineTo(25,1); c.quadraticCurveTo(20,9,14,3); c.quadraticCurveTo(7,11,0,3); c.quadraticCurveTo(-7,11,-14,3); c.quadraticCurveTo(-20,9,-25,1); });
  [-10, 0, 10].forEach(a => circ(a, -23, 5.5, JAM, 3.5)); face(0, -10, .75, f < .5); ctx.restore();
}
