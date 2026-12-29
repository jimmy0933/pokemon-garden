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
// 外框用同色系的深色，比純黑柔和
const DK = {};
function dk(c) {
  if (typeof c !== 'string' || c[0] !== '#') return INK; if (DK[c]) return DK[c];
  const h = c.length === 4 ? c.slice(1).replace(/./g, '$&$&') : c.slice(1), v = i => parseInt(h.substr(i * 2, 2), 16), k = [45, 27, 61];
  return DK[c] = 'rgb(' + [0, 1, 2].map(i => Math.round(v(i) * .2 + k[i] * .72)).join(',') + ')';
}
// 立體上色：外框＋底色＋由上到下的柔光＋右下陰影＋左上亮邊＋底部反光，全部用同一條路徑裁出來
function vol(c, lw, fn, o) {
  o = o || {}; ctx.beginPath(); fn(ctx); if (lw) { ctx.lineJoin = ctx.lineCap = 'round'; ctx.strokeStyle = dk(c); ctx.lineWidth = lw; ctx.stroke(); } ctx.fillStyle = c; ctx.fill(); const d = o.d || 5;
  ctx.save(); ctx.beginPath(); fn(ctx); ctx.clip();
  const cut = (dx, dy, col) => { ctx.save(); ctx.beginPath(); ctx.rect(-300, -300, 600, 600); ctx.translate(dx, dy); fn(ctx); ctx.fillStyle = col; ctx.fill('evenodd'); ctx.restore(); };
  if (o.in) o.in();
  const g = ctx.createLinearGradient(-10, -36, 8, 32); g.addColorStop(0, 'rgba(255,255,240,.34)'); g.addColorStop(.45, 'rgba(255,255,255,0)'); g.addColorStop(1, 'rgba(80,20,110,.24)'); ctx.fillStyle = g; ctx.fillRect(-90, -90, 180, 180);
  cut(-d, -d, o.sh || 'rgba(70,20,90,.13)'); cut(-d * .45, -d * .45, 'rgba(70,20,90,.12)'); cut(-1.1, -1.1, 'rgba(255,190,220,.3)'); cut(d * .42, d * .42, 'rgba(255,255,255,.55)'); ctx.restore();
}
const pCirc = (x, y, r) => k => k.arc(x, y, r, 0, TAU);
const pEll = (x, y, a, b, r) => k => k.ellipse(x, y, a, b, r || 0, 0, TAU);
const pPoly = p => k => { p.forEach((q, i) => i ? k.lineTo(q[0], q[1]) : k.moveTo(q[0], q[1])); k.closePath(); };
const pBox = (x, y, w, h, r) => k => { r = Math.min(r, w / 2, h / 2); k.moveTo(x + r, y); k.arcTo(x + w, y, x + w, y + h, r); k.arcTo(x + w, y + h, x, y + h, r); k.arcTo(x, y + h, x, y, r); k.arcTo(x, y, x + w, y, r); k.closePath(); };
const shine = (x, y, a, b, r) => ell(x, y, a, b, 'rgba(255,255,255,.8)', 0, r || 0);
function berry(x, y, s) { at(x, y, s, () => { vol(JAM, 4, k => { k.moveTo(0, 8); k.quadraticCurveTo(-10, 1, -7, -5); k.quadraticCurveTo(0, -9, 7, -5); k.quadraticCurveTo(10, 1, 0, 8); }, { d: 3 }); [[-3,-1],[3,-1],[0,3]].forEach(p => ell(p[0], p[1], .8, 1.2, '#ffe9a8')); poly([[-6,-6],[-2,-5],[0,-10],[2,-5],[6,-6],[0,-2]], '#6cb548', 2); }); }
function cream(x, y, s) { at(x, y, s, () => vol('#fff', 4, k => { k.moveTo(-8, 5); k.quadraticCurveTo(-11, -1, -4, -3); k.quadraticCurveTo(-5, -8, 1, -11); k.quadraticCurveTo(4, -6, 4, -3); k.quadraticCurveTo(11, -1, 8, 5); k.closePath(); }, { d: 3 })); }
function flower(x, y, s, c) { at(x, y, s, () => { for (let i = 0; i < 5; i++) { const a = i * TAU / 5 - 1.57; circ(Math.cos(a) * 5, Math.sin(a) * 5, 4, INK); } for (let i = 0; i < 5; i++) { const a = i * TAU / 5 - 1.57; circ(Math.cos(a) * 5, Math.sin(a) * 5, 3, c); } circ(0, 0, 2.6, BUTTER); }); }
function kernel(x, y, s, r) { ctx.save(); ctx.translate(x, y); ctx.rotate(r || 0); ctx.scale(s, s); [[-4,1],[4,1],[0,-4]].forEach(p => circ(p[0], p[1], 7, INK)); [[-4,1],[4,1],[0,-4]].forEach((p, i) => circ(p[0], p[1], 5.2, i ? '#fff9e2' : '#ffe9a0')); ell(0, 2, 2.4, 1.8, '#e8a83c'); ctx.restore(); }
// 植物的臉：瞳色、睫毛、眉毛、眨眼；看向右邊的殭屍
const FC = { iris: '#7a4a2a', blink: false, sad: false };
function face(x, y, s, mood) {
  at(x, y, s, () => {
    [-12.5, 12.5].forEach(a => { ell(a, 5.4, 3.9, 2.5, 'rgba(255,110,130,.5)'); });
    if (mood === 'zz') [-7, 7].forEach(a => { arc(a, -.5, 3.4, .2, Math.PI - .2, INK, 2.1); });
    else if (FC.blink && !mood) [-7, 7].forEach(a => { arc(a, 1.6, 3.6, Math.PI + .3, TAU - .3, INK, 2.2); });
    else [-7, 7].forEach(a => {
      ell(a, 0, 4.5, 5.4, INK); ell(a + .5, .4, 3.7, 4.5, FC.iris); ell(a + .7, 2.6, 2.6, 2, 'rgba(255,255,255,.35)'); ell(a + .9, -.2, 2.3, 3, INK); circ(a - 1, -2, 1.75, '#fff'); circ(a + 2, 2.1, .9, '#fff');
      
    });
    if (mood && mood !== 'zz') { [-7, 7].forEach(a => line([[a - 3.4, -8 + (a > 0 ? 1.6 : -.6)], [a + 3.2, -8 + (a > 0 ? -.6 : 1.6)]], INK, 2)); ell(0, 6.6, 4, 4.4, INK); ell(0, 6.8, 3, 3.4, '#a8344f'); ell(0, 8.6, 2.2, 1.5, '#ff97a8'); ctx.fillStyle = '#fff'; ctx.fillRect(-1.9, 3.5, 3.8, 1.3); }
    else if (FC.sad) { [-7, 7].forEach(a => line([[a - 3, -7.6 + (a > 0 ? -1.2 : 1.2)], [a + 3, -7.6 + (a > 0 ? 1.2 : -1.2)]], INK, 1.9)); arc(0, 8.4, 3, Math.PI + .3, TAU - .3, INK, 1.9); dewdrop(12, -2); }
    else { arc(0, 3.6, 3.1, .2, Math.PI - .2, INK, 2); }
  });
}
function dewdrop(x, y) { shape('#bfe6ff', 1.6, k => { k.moveTo(x, y - 4); k.quadraticCurveTo(x + 3.5, y + 2, x, y + 3); k.quadraticCurveTo(x - 3.5, y + 2, x, y - 4); }); }
const IRIS = { lily: '#5a9e4c', lotus: '#8a4a6a', mint: '#1f8f8a', foxtail: '#c98a1a', puff: '#8a7a4a', hydra: '#5a55c8', lemon: '#5f8f2a', lantern: '#c8501f', morning: '#3f62d8', edel: '#4a90c8', pomeg: '#b02848', lavender: '#7a48c0', clover: '#3f9a4a', euca: '#2f8f86', pomelo: '#9a7a1a', bamboo: '#5a7a2a', taro: '#8a4aa0', mimosa: '#d0508a' };
// 小手：[左右距離, 高度, 顏色]；攻擊時右手往前揮
const ARMS = { lily: [15, 8, '#8cc65a'], lotus: [17, 8, '#ffc6da'], foxtail: [18, 4, '#c9dc6a'], puff: [22, 2, '#8cc65a'], hydra: [25, 4, '#8cc65a'], lemon: [19, 0, '#8cc65a'], lantern: [20, 4, '#ffb05c'], morning: [18, 2, '#8cc65a'], edel: [24, 2, '#a8d3c0'], pomeg: [22, 4, '#ff8a98'], lavender: [21, 10, '#a9d0ac'], clover: [22, 4, '#8fdc78'], pomelo: [22, 8, '#f0ee98'], taro: [26, 4, '#c9a0a8'], mimosa: [14, 11, '#8cc65a'] };
function arms(k, t, m) { // 從身體後面伸出來
  const a = ARMS[k]; if (!a) return; const w = Math.sin(t * 2.6) * .22;
  [-1, 1].forEach(q => { ctx.save(); ctx.translate(q * a[0], a[1]); ctx.scale(q, 1); ctx.rotate(m ? (q > 0 ? -.55 : .5) : .5 - w * q); const L = m && q > 0 ? 15 : 10; line([[-6, 0], [L - 4, 0]], dk(a[2]), 7.4); line([[-6, 0], [L - 4, 0]], a[2], 3.8); vol(a[2], 3.4, pCirc(L - 1, 0, 4.6), { d: 2 }); vol(a[2], 2.6, pEll(L - 2, -4, 1.9, 2.9, .2), { d: 1 }); ctx.restore(); });
}
// 香味圖示
function flavorIcon(f, x, y, s) {
  at(x, y, s, () => {
    if (f === 'sweet') { for (let i = 0; i < 5; i++) { const a = i * TAU / 5 - 1.57; circ(Math.cos(a) * 7, Math.sin(a) * 7, 6.4, INK); } for (let i = 0; i < 5; i++) { const a = i * TAU / 5 - 1.57; circ(Math.cos(a) * 7, Math.sin(a) * 7, 4.9, '#ff9fc0'); } circ(0, 0, 3.8, BUTTER); }
    if (f === 'cold') { leaf(-1, 9, 20, 9, -1.95, '#8fe3cb'); leaf(1, 9, 18, 8, -1.05, '#6fcfe8'); }
    if (f === 'salty') { [[-6, -2.1], [0, -1.57], [6, -1.04]].forEach((q, i) => leaf(q[0] * .5, 11, i === 1 ? 23 : 18, 5, q[1], i % 2 ? '#b9d84f' : '#94bf45', 0)); }
    if (f === 'sour') lemon(0, 0, 1, -.5);
  });
}

// ---------- 小圖示 ----------
const ICON = {
  dew(s) { dew(0, 0, s); },
  fruit(s) { fruit(0, 1, s * 1.25); },
  gear(s) { at(0, 0, s, () => { for (let i = 0; i < 8; i++) { ctx.save(); ctx.rotate(i * Math.PI / 4); box(-2.8, -13, 5.6, 7, 2, INK); ctx.restore(); } circ(0, 0, 9, INK); circ(0, 0, 3.8, CREAM); }); },
  pause() { box(-7, -9, 5, 18, 2, INK); box(2, -9, 5, 18, 2, INK); },
  back() { line([[5,-9],[-5,0],[5,9]], INK, 5); },
  book() { box(-12, -9, 24, 18, 3, '#fff', 4); line([[0,-9],[0,9]], INK, 2.5); line([[-8,-3],[-4,-3]], GRAPE, 2.5); line([[4,-3],[8,-3]], GRAPE, 2.5); },
  lock() { arc(0, -4, 7, Math.PI, 0, INK, 4); box(-10, -4, 20, 15, 4, INK); circ(0, 3, 2.4, BUTTER); }
};

const T_LOOP = TAU / 2.6, F_LOOP = TAU / 3.5;
// ---------- 植物夥伴（1～3 級外觀會進化） ----------
const LEAF = '#6cb85a', LEAF2 = '#4c9a55', STEM = '#5aa653';
function leaf(x, y, len, w, rot, c, vein) { ctx.save(); ctx.translate(x, y); ctx.rotate(rot); vol(c || LEAF, 4, k => { k.moveTo(0, 0); k.quadraticCurveTo(len * .35, -w, len, 0); k.quadraticCurveTo(len * .35, w, 0, 0); }, { d: 3 }); if (vein !== 0) line([[len * .14, 0], [len * .78, 0]], 'rgba(30,80,50,.4)', 1.8); ctx.restore(); }
function curve(p, c, w) { [[INK, w + 4], [c, w]].forEach(q => { ctx.beginPath(); ctx.moveTo(p[0], p[1]); ctx.bezierCurveTo(p[2], p[3], p[4], p[5], p[6], p[7]); ctx.strokeStyle = q[0]; ctx.lineWidth = q[1]; ctx.lineCap = 'round'; ctx.stroke(); }); }
function pot(c, w, y) { vol(c, 4.5, pPoly([[-w * .82, y + 5], [w * .82, y + 5], [w * .62, 27], [-w * .62, 27]]), { d: 4 }); vol(c, 4.5, pBox(-w, y, w * 2, 8, 3), { d: 3 }); }
function bell(x, y, s, c, r) { ctx.save(); ctx.translate(x, y); ctx.rotate(r || 0); ctx.scale(s, s); vol(c, 4.5 / Math.max(.6, s), k => { k.moveTo(-6, -18); k.bezierCurveTo(-17, -16, -13, 2, -21, 10); k.quadraticCurveTo(-18, 17, -11, 12); k.quadraticCurveTo(-5.5, 20, 0, 13); k.quadraticCurveTo(5.5, 20, 11, 12); k.quadraticCurveTo(18, 17, 21, 10); k.bezierCurveTo(13, 2, 17, -16, 6, -18); k.closePath(); }, { d: 5 }); ctx.restore(); }
function dew(x, y, s) { at(x, y, s, () => { vol('#a9e2fb', 3.5, k => { k.moveTo(0, -12); k.bezierCurveTo(3, -5, 9, -1, 9, 4); k.arc(0, 4, 9, 0, Math.PI); k.bezierCurveTo(-9, -1, -3, -5, 0, -12); }, { d: 3 }); shine(-3, 3, 2, 3.4, .3); }); }
function fruit(x, y, s) { at(x, y, s, () => { vol('#ff8f6b', 3.5, k => { k.moveTo(0, -5); k.bezierCurveTo(9, -11, 13, 6, 0, 9); k.bezierCurveTo(-13, 6, -9, -11, 0, -5); }, { d: 3 }); shine(-3.5, -2, 1.6, 2.4, .5); line([[0, -5], [1, -10]], INK, 2.4); leaf(1, -8, 9, 4, -.4, LEAF, 0); }); }
function lemon(x, y, s, r) { ctx.save(); ctx.translate(x, y); ctx.rotate(r || 0); ctx.scale(s, s); vol('#ffe14a', 4, k => { k.moveTo(-12, 0); k.quadraticCurveTo(-7, -9, 0, -8); k.quadraticCurveTo(7, -9, 12, 0); k.quadraticCurveTo(7, 9, 0, 8); k.quadraticCurveTo(-7, 9, -12, 0); }, { d: 3 }); shine(-3, -3, 3, 1.4, -.3); ctx.restore(); }
function lampion(x, y, s, c, t) { at(x, y, s, () => { vol(c, 4.5 / Math.max(.7, s), k => { k.moveTo(0, -20); k.bezierCurveTo(26, -18, 26, 8, 0, 22); k.bezierCurveTo(-26, 8, -26, -18, 0, -20); }, { d: 5, in() { ctx.globalAlpha = .5 + Math.sin(t * 5.2) * .15; ell(0, 2, 13, 14, '#ffe79a'); ctx.globalAlpha = .55; [-10, 10].forEach(a => { ctx.beginPath(); ctx.moveTo(0, -20); ctx.quadraticCurveTo(a * 2, 0, 0, 22); ctx.strokeStyle = '#c9501f'; ctx.lineWidth = 2; ctx.stroke(); }); ctx.globalAlpha = 1; } }); poly([[-9, -18], [-3, -17], [0, -25], [3, -17], [9, -18], [0, -12]], LEAF2, 3); }); }
function rawTower(k, o) {
  o = o || {}; const t = o.t || 0, lv = o.lv || 0, L = o.look || lv || 1, m = o.rec > 0, gold = '#ffc94a', sw = Math.sin(t * 2.6), fr = t / T_LOOP % 1;
  FC.iris = IRIS[k]; FC.blink = fr > .68 && fr < .77; FC.sad = !!o.sad && !m; ctx.save(); ell(0, 27, 27, 6.5, 'rgba(45,27,61,.16)'); ell(0, 26, 21, 4.6, 'rgba(45,27,61,.22)');
  if (L > 2) { ctx.globalAlpha = .28 + sw * .08; circ(0, 0, 35, '#ffe89a'); ctx.globalAlpha = 1; }
  arms(k, t, m);
  if (k === 'lily') { // 鈴蘭
    curve([-4, 26, -34, 14, -30, -42, 0, -23], STEM, 4); leaf(0, 25, 30, 10, -.35, LEAF); leaf(-2, 25, 27, 10, -2.75, LEAF2);
    if (L > 1) { bell(-25, -4 + sw, .42, '#fff', .15); } if (L > 2) { bell(-19, -27 + sw, .36, '#fff', .3); }
    bell(1, -4, 1.08, '#fffdf6', sw * .04); circ(0, -24, 3.6, STEM, 4); shine(-9, -9, 2.4, 6, .35);
    if (L > 2) { [-12, 0, 12].forEach(a => circ(1 + a, 11, 2.4, gold, 2.4)); } if (L > 1) flower(15, -19, .95, '#ffc2d6'); face(1, -2, .95, m);
  } else if (k === 'lotus') { // 荷葉婆婆
    line([[0, 24], [0, -20]], INK, 8); line([[0, 24], [0, -20]], STEM, 4); leaf(3, 25, 24, 8, -.15, LEAF2); leaf(-3, 25, 24, 8, Math.PI + .15, LEAF2);
    [[-13, 10, -.55], [13, 10, .55]].forEach(p => { ctx.save(); ctx.translate(p[0], p[1]); ctx.rotate(p[2]); vol('#f28ab0', 4, k2 => { k2.moveTo(0, -20); k2.bezierCurveTo(13, -8, 10, 12, 0, 14); k2.bezierCurveTo(-10, 12, -13, -8, 0, -20); }, { d: 3 }); ctx.restore(); });
    vol('#ffc6da', 5, k2 => { k2.moveTo(0, -17); k2.bezierCurveTo(24, -4, 22, 24, 0, 25); k2.bezierCurveTo(-22, 24, -24, -4, 0, -17); }, { d: 5 });
    vol(L > 2 ? '#8fd06a' : LEAF, 5, k2 => { k2.moveTo(-31, -17); k2.bezierCurveTo(-26, -36, 26, -36, 31, -17); k2.quadraticCurveTo(24, -10, 16, -15); k2.quadraticCurveTo(8, -9, 0, -14); k2.quadraticCurveTo(-8, -9, -16, -15); k2.quadraticCurveTo(-24, -10, -31, -17); }, { d: 5, in() { [-22, -11, 0, 11, 22].forEach(a => line([[0, -32], [a, -10]], 'rgba(30,80,50,.3)', 1.8)); if (L > 2) line([[-31, -17], [-16, -14], [0, -13], [16, -14], [31, -17]], gold, 3); } });
    face(0, 6, .85, m); arc(-6, 6, 6, 0, TAU, '#8a5136', 2); arc(6, 6, 6, 0, TAU, '#8a5136', 2);
    if (L > 1) flower(-20, -26, 1, '#ffc2d6'); for (let i = 0; i < L; i++) dew(16 - i * 15, -38 + Math.sin(t * 2.6 + i * 2) * 2, .62);
  } else if (k === 'mint') { // 薄荷兄弟
    line([[0, 12], [-9, 2]], INK, 8); line([[0, 12], [9, 2]], INK, 8); line([[0, 12], [-9, 2]], STEM, 4); line([[0, 12], [9, 2]], STEM, 4);
    const ml = (x, y, r, c) => { ctx.save(); ctx.translate(x, y); ctx.rotate(r); vol(c, 5, q => { q.moveTo(0, 15); const P = [[9, 13], [12, 8], [16, 4], [15, -2], [15, -8], [11, -12], [8, -18], [0, -24]]; P.forEach((p, i) => q.quadraticCurveTo(p[0] + (i % 2 ? 2.5 : -.5), p[1] + 3, p[0], p[1])); P.slice(0, 7).reverse().forEach((p, i) => q.quadraticCurveTo(-p[0] - (i % 2 ? 2.5 : -.5), p[1] - 1, -p[0], p[1])); q.quadraticCurveTo(-7, 15, 0, 15); }, { d: 4, in() { line([[0, 14], [0, -20]], 'rgba(20,100,90,.28)', 1.8); [-10, 6].forEach(a => { line([[0, a + 4], [10, a - 3]], 'rgba(20,100,90,.22)', 1.6); line([[0, a + 4], [-10, a - 3]], 'rgba(20,100,90,.22)', 1.6); }); } }); ctx.restore(); };
    if (L > 1) at(0, -20, .62, () => ml(0, 0, sw * .06, '#c8f5e0')); ml(14, -2, .42 + sw * .03, '#7fd9bd'); ml(-14, -2, -.42 - sw * .03, '#a5ead0');
    pot(L > 2 ? gold : '#8fc7ee', 15, 13); if (L > 2) { [[-29, -22], [29, -22]].forEach(p => { for (let i = 0; i < 3; i++) { const a = i * Math.PI / 3 + .5; line([[p[0] + Math.cos(a) * 6, p[1] + Math.sin(a) * 6], [p[0] - Math.cos(a) * 6, p[1] - Math.sin(a) * 6]], INK, 5); } for (let i = 0; i < 3; i++) { const a = i * Math.PI / 3 + .5; line([[p[0] + Math.cos(a) * 6, p[1] + Math.sin(a) * 6], [p[0] - Math.cos(a) * 6, p[1] - Math.sin(a) * 6]], '#dff6ff', 2.4); } }); }
    face(-14, -2, .62, m); face(14, -3, .62, m);
  } else if (k === 'foxtail') { // 狗尾草貓
    const c = L > 2 ? '#ffd35c' : '#dcea84', c2 = L > 2 ? '#e8a52a' : '#93b548'; line([[0, 27], [0, 8]], INK, 8); line([[0, 27], [0, 8]], STEM, 4); leaf(0, 25, 27, 7, -.7, LEAF); leaf(0, 25, 27, 7, -2.45, LEAF2);
    if (L > 1) { curve([8, 22, 30, 18, 20, -2, 31, -12], c2, 7); } ctx.save(); ctx.translate(0, 14); ctx.rotate(sw * .05); ctx.translate(0, -14);
    const N = 26, R = (i, e) => { const a = i * TAU / N; return [Math.cos(a) * (17 + e), -9 + Math.sin(a) * (23 + e)]; }; for (let i = 0; i < N; i++) line([R(i, -4), R(i + .35, m ? 11 : 8)], INK, 5.5); for (let i = 0; i < N; i++) line([R(i, -4), R(i + .35, m ? 10 : 7)], i % 2 ? c : c2, 2.8);
    [[-1, -.35], [1, .35]].forEach(p => { vol(c, 4, pPoly([[p[0] * 5, -28], [p[0] * 16, -22], [p[0] * 15, -38]]), { d: 2 }); poly([[p[0] * 9, -28], [p[0] * 13.5, -25], [p[0] * 13, -33]], '#ffb3bd'); });
    vol(c, 4, pEll(0, -9, 17, 22), { d: 5, in() { for (let i = 0; i < 14; i++) { const x = -14 + (i * 11) % 29, y = -27 + (i * 7) % 38; line([[x, y], [x + 1.5, y - 4]], c2, 1.8); } } }); face(0, -8, .95, m); [-1, 1].forEach(a => [0, 1].forEach(i => line([[a * 11, -3 + i * 4], [a * 20, -5 + i * 6]], INK, 1.4))); ctx.restore();
    if (L > 1) { line([[-10, 12], [10, 12]], INK, 7); line([[-10, 12], [10, 12]], JAM, 3.6); circ(0, 15, 4, gold, 3); }
  } else if (k === 'puff') { // 蒲公英
    curve([0, 27, -4, 18, 3, 12, 0, 2], STEM, 4); [[-.25, 27], [-.75, 20], [Math.PI + .25, 27], [Math.PI + .75, 20]].forEach((q, i) => leaf(0, 25, q[1], 6, q[0], i % 2 ? LEAF2 : LEAF)); at(sw * 1.2, -11, 1 + (m ? .08 : 0) + (L - 1) * .05, () => {
      circ(0, 0, 27, 'rgba(255,255,255,.4)'); for (let q = 0; q < 2; q++) for (let i = 0; i < 22; i++) { const a = i * TAU / 22 + q * .14, r = q ? 20 : 26, x = Math.cos(a) * r, y = Math.sin(a) * r; line([[Math.cos(a) * 10, Math.sin(a) * 10], [x, y]], q ? '#e6efe0' : '#c3d2c0', 1.6); circ(x, y, 3.2, '#8fa39a'); circ(x, y, 2.3, L > 2 && i % 2 ? '#ffe08a' : L > 1 && i % 3 === 0 ? '#ffd3e2' : '#fff'); }
      vol('#fffdf0', 4, pCirc(0, 0, 14.5), { d: 4 }); face(0, 0, .88, m); });
    if (L > 1) for (let i = 0; i < L; i++) { const q = (t / T_LOOP + i / L) % 1, x = 14 + q * 24, y = -26 - q * 20 + i * 5; ctx.globalAlpha = Math.sin(q * Math.PI); line([[x, y], [x - 3, y + 7]], INK, 1.6); star(x, y, 4, '#fff', 2); ctx.globalAlpha = 1; } if (L > 2) { [-14, -5, 5, 14].forEach((a, i) => flower(a, -36 - (i % 3 ? 3 : 0), .72, i % 2 ? '#ffc2d6' : BUTTER)); }
  } else if (k === 'hydra') { // 繡球花
    leaf(4, 20, 30, 13, -.1, LEAF); leaf(-4, 20, 30, 13, Math.PI + .1, LEAF2); if (L > 2) pot(gold, 15, 15); else { vol(STEM, 4, pBox(-5, 12, 10, 15, 4), { d: 2 }); }
    const F = L > 2 ? ['#f7a8c4', '#c9a6f5', '#ffd3e2', '#9fc0ff'] : L > 1 ? ['#b79bf2', '#d9b8fb', '#f7b6d6', '#a5b8fa'] : ['#8fb4f7', '#aac8ff', '#a59bf0', '#c4d6ff'], P = []; for (let i = 0; i < 15; i++) { const a = i * TAU / 15; P.push([Math.cos(a) * 21, -7 + Math.sin(a) * 18]); } for (let i = 0; i < 9; i++) { const a = i * TAU / 9 + .3; P.push([Math.cos(a) * 12, -8 + Math.sin(a) * 11]); }
    P.forEach(p => circ(p[0], p[1], 9, INK)); P.forEach((p, i) => { at(p[0], p[1], 1, () => { ctx.rotate(i); for (let j = 0; j < 4; j++) { const a = j * Math.PI / 2; ell(Math.cos(a) * 3.6, Math.sin(a) * 3.6, 3.7, 3.2, F[(i + (j >> 1)) % 4], 0, a); } circ(0, 0, 1.4, '#fff8d0'); }); });
    ctx.globalAlpha = .16; ell(3, 5, 22, 9, '#3a1a5a'); ctx.globalAlpha = 1; circ(0, -5, 14.5, 'rgba(255,255,255,.62)'); face(0, -6, 1.02, m); if (m) circ(0, -27, 5, '#fff', 3); if (L > 1) { leaf(-2, -26, 13, 6, -2.2, LEAF); leaf(2, -26, 13, 6, -.9, LEAF2); }
  } else if (k === 'lemon') { // 檸檬小樹
    vol('#a8703f', 4, pBox(-4, 2, 8, 16, 2), { d: 2 }); pot(L > 2 ? gold : '#e0855a', 15, 14); const B = [[-14, -5, 13], [14, -5, 13], [-9, -20, 13], [9, -20, 13], [0, -8, 15]]; B.forEach(q => circ(q[0], q[1], q[2] + 2.5, INK)); B.forEach((q, i) => circ(q[0], q[1], q[2], ['#5fb35a', '#4fa353', '#7cc96a', '#6cbd60', '#6cbd60'][i])); arc(-9, -20, 9, 3.4, 4.8, '#b5ea9a', 3); arc(9, -20, 9, 4.4, 5.6, '#a5e08c', 2.5);
    lemon(-20, 3 + sw, .72, .5); lemon(20, 3 - sw, .72, -.5); lemon(-15, -27, .6, -.6); if (L > 1) { lemon(16, -26, .66, .6); flower(0, -31, .9, '#fff'); flower(-25, -10, .75, '#fff'); } if (L > 2) { flower(25, -11, .8, '#fff'); lemon(0, -38, .6, 1.4); } face(0, -9, .98, m);
  } else if (k === 'lantern') { // 燈籠草
    circ(0, 0, 33 + Math.sin(t * 5.2) * 2, 'rgba(255,196,90,.24)'); leaf(0, 26, 28, 9, -.3, LEAF); leaf(0, 26, 28, 9, Math.PI + .3, LEAF2); curve([14, 26, 34, 2, 22, -44, 0, -25], STEM, 4);
    if (L > 1) lampion(-25, 2 + sw * 1.5, .46, '#ffb04a', t); if (L > 2) lampion(27, -4 - sw * 1.5, .46, '#ff7f5a', t); lampion(0, 0, 1.06, L > 2 ? '#ff8a3c' : '#ff9d4a', t); if (L > 2) star(0, -31, 6, gold, 3); face(0, 0, 1, m);
  } else if (k === 'morning') { // 牽牛花號手
    curve([0, 27, -20, 22, 24, 14, 6, 2], STEM, 4); leaf(-2, 25, 26, 11, Math.PI + .3, LEAF2); leaf(2, 25, 26, 11, -.3, LEAF);
    const c = L > 2 ? '#e0559a' : L > 1 ? '#7a62e0' : '#5f8df0', c2 = L > 2 ? '#ffb0d4' : L > 1 ? '#c3b4ff' : '#bcd4ff', s = m ? 1.1 : 1;
    if (L > 1) at(-24, 2, .42, () => { vol(c, 7, pCirc(0, 0, 18), { d: 4 }); star(0, 0, 13, '#fff'); }); if (L > 2) at(25, -24, .42, () => { vol('#ffc94a', 7, pCirc(0, 0, 18), { d: 4 }); star(0, 0, 13, '#fff'); });
    vol('#e9e4c8', 4, k2 => { k2.moveTo(-9, 0); k2.quadraticCurveTo(-3, 14, 4, 20); k2.quadraticCurveTo(11, 14, 10, 0); }, { d: 3 });
    at(0, -9, s, () => { vol(c, 5, k2 => { for (let i = 0; i <= 50; i++) { const a = i * TAU / 50 - 1.57, r = 23 + Math.cos(a * 5 + 1.57 * 5) * 1.8; k2.lineTo(Math.cos(a) * r, Math.sin(a) * r * .95); } k2.closePath(); }, { d: 5, in() { for (let i = 0; i < 5; i++) { const a = i * TAU / 5 - 1.57; poly([[0, 0], [Math.cos(a - .16) * 26, Math.sin(a - .16) * 26], [Math.cos(a + .16) * 26, Math.sin(a + .16) * 26]], c2); } circ(0, 0, 14.5, '#fffbe6'); } }); face(0, -1, .9, m); });
  } else if (k === 'lavender') { // 薰衣草姊姊
    const c = L > 2 ? ['#c58cf5', '#a56be0'] : ['#a98cf0', '#8468d6'], spike = (x, y, r, s, n) => { ctx.save(); ctx.translate(x, y); ctx.rotate(r); ctx.scale(s, s); line([[0, 12], [0, -20]], INK, 7); line([[0, 12], [0, -20]], STEM, 3.4); const P = []; for (let i = 0; i < n; i++) { const w = (i === n - 1 ? 0 : 7 + Math.sin(i / (n - 1) * 3) * 3); P.push([-w, -i * 7], [w, -i * 7], [0, -i * 7 - 2]); } P.forEach(p => circ(p[0], p[1], 7.4, INK)); P.forEach((p, i) => circ(p[0], p[1], 5.4, c[i % 2])); ctx.restore(); };
    [-.5, -.95, Math.PI + .5, Math.PI + .95].forEach((a, i) => leaf(0, 25, 24, 4.5, a, i % 2 ? '#7fb08a' : '#93c49a', 0)); spike(-17, 4, -.38 + sw * .03, .72, 4); spike(17, 4, .38 - sw * .03, .72, 4); if (L > 1) { spike(-9, -8, -.18, .7, 5); spike(9, -8, .18, .7, 5); }
    const P = []; for (let i = 0; i < 5; i++) { const w = [15, 16, 14, 10, 4][i]; P.push([-w, 10 - i * 9], [w, 10 - i * 9]); if (i > 2) P.push([0, 8 - i * 9]); } P.forEach(p => circ(p[0], p[1], 10, INK)); P.forEach((p, i) => circ(p[0], p[1], 7.8, c[i % 2])); circ(0, 1, 15, '#c9b6fa'); face(0, 0, .95, m);
    line([[-12, 18], [12, 18]], INK, 8); line([[-12, 18], [12, 18]], L > 2 ? gold : '#ffc2d6', 4.6); poly([[0, 18], [-9, 13], [-9, 24]], L > 2 ? gold : '#ffc2d6', 3); poly([[0, 18], [9, 13], [9, 24]], L > 2 ? gold : '#ffc2d6', 3);
  } else if (k === 'bamboo') { // 竹子道長
    leaf(-12, 10, 24, 6, Math.PI + .5, LEAF); leaf(12, 10, 24, 6, -.5, LEAF2); if (L > 1) line([[24, 26], [30, -24]], INK, 7), line([[24, 26], [30, -24]], '#c58a52', 3);
    vol('#a5d468', 5, pBox(-14, -24, 28, 51, 6), { d: 5, in() { ctx.fillStyle = 'rgba(255,255,255,.25)'; ctx.fillRect(-9, -24, 4, 52); } }); [[-9], [13]].forEach(y => { line([[-14, y[0]], [14, y[0]]], INK, 7); line([[-14, y[0]], [14, y[0]]], '#c9ea8f', 3.4); });
    face(0, 0, .85, m); if (L > 2) { shape('#fff', 3, q => { q.moveTo(-6, 9); q.quadraticCurveTo(0, 6, 6, 9); q.quadraticCurveTo(5, 20, 0, 25); q.quadraticCurveTo(-5, 20, -6, 9); }); arc(0, 6.4, 2.4, .25, 2.9, INK, 1.8); } [-7, 7].forEach(a => line([[a - 4, -8 + (a < 0 ? -1 : 1)], [a + 4, -8 + (a < 0 ? 1 : -1)]], INK, 2.4));
    if (L > 1) vol(L > 2 ? gold : '#e6c07a', 4.5, q => { q.moveTo(-27, -15); q.quadraticCurveTo(-8, -26, 0, -38); q.quadraticCurveTo(8, -26, 27, -15); q.quadraticCurveTo(0, -9, -27, -15); }, { d: 5, in() { [-14, -5, 5, 14].forEach(a => line([[0, -38], [a * 1.6, -10]], 'rgba(120,70,20,.35)', 1.8)); } }); else { leaf(2, -24, 20, 6, -1.1, LEAF); leaf(-2, -24, 18, 6, -2.2, LEAF2); }
  } else if (k === 'edel') { // 雪絨花公主
    line([[0, 26], [0, 6]], INK, 8); line([[0, 26], [0, 6]], '#8fbfae', 4); leaf(0, 25, 27, 8, -.4, '#a8d3c0'); leaf(0, 25, 27, 8, Math.PI + .4, '#8fc2ae'); ctx.save(); ctx.translate(0, -8); ctx.rotate(sw * .05);
    const pet = (n, r, w, c, o2) => { for (let i = 0; i < n; i++) { const a = i * TAU / n + o2; ctx.save(); ctx.rotate(a); vol(c, 4, q => { q.moveTo(4, 0); q.quadraticCurveTo(r * .5, -w, r, 0); q.quadraticCurveTo(r * .5, w, 4, 0); }, { d: 2 }); line([[10, 0], [r - 6, 0]], 'rgba(110,150,190,.35)', 1.6); ctx.restore(); } }; pet(8, m ? 34 : 31, 10, L > 2 ? '#d9ecff' : '#e8f0f7', .39); pet(8, 25, 9, '#fff', 0); ctx.restore();
    circ(0, -8, 14, INK); circ(0, -8, 12, '#fff3b8'); if (L > 1) for (let i = 0; i < 8; i++) { const a = i * TAU / 8 + .2; circ(Math.cos(a) * 12.5, -8 + Math.sin(a) * 12.5, 3, gold, 2); } face(0, -9, .78, m);
    if (L > 2) vol(gold, 3.5, pPoly([[-10, -26], [-12, -37], [-5, -32], [0, -41], [5, -32], [12, -37], [10, -26]]), { d: 2 });
  } else if (k === 'euca') { // 尤加利寶寶
    curve([0, 27, -6, 16, 6, 8, 0, -4], '#9a7a5a', 4); [[-22, 16, 8], [22, 15, 8]].forEach((p, i) => { line([[0, 20], [p[0], p[1]]], INK, 5); line([[0, 20], [p[0], p[1]]], '#9a7a5a', 2); vol(i ? '#8fc7b8' : '#a5d6c6', 4, pCirc(p[0], p[1], p[2]), { d: 3 }); });
    if (L > 1) [[-13, -34, 6], [13, -34, 6]].forEach(p => vol('#c9ebe0', 4, pCirc(p[0], p[1], p[2]), { d: 2 })); [[-18, -21], [18, -21]].forEach(p => { vol('#8fc7b8', 5, pCirc(p[0], p[1], 11), { d: 3 }); circ(p[0], p[1], 5.5, '#d3f0e6'); });
    vol(L > 2 ? '#bfe8f5' : '#aedccd', 5, pEll(0, -5, 23, 21), { d: 5, in() { line([[0, -26], [0, -16]], 'rgba(40,110,100,.3)', 2); [-1, 1].forEach(a => line([[0, -17], [a * 9, -24]], 'rgba(40,110,100,.25)', 1.8)); } }); face(0, -6, 1.05, m); ell(0, -3.5, 3.6, 4.4, '#4a5a6a', 2.4); shine(-1, -5.4, 1.1, 1.3); if (L > 2) { [[-9, -30], [0, -33], [9, -30]].forEach((p, i) => flower(p[0], p[1], .8, i % 2 ? '#ffc2d6' : '#fff')); }
  } else if (k === 'pomelo') { // 柚子爺爺
    if (L > 2) vol('#d9566a', 4, pEll(0, 24, 27, 6), { d: 3 }); vol(L > 2 ? '#ffd95e' : '#e3e06a', 5, q => { q.moveTo(0, -27); q.bezierCurveTo(12, -27, 13, -15, 20, -5); q.bezierCurveTo(31, 14, 18, 26, 0, 26); q.bezierCurveTo(-18, 26, -31, 14, -20, -5); q.bezierCurveTo(-13, -15, -12, -27, 0, -27); }, { d: 7, in() { [[-13, 14], [10, 17], [15, 4], [-16, 2], [2, -17], [-4, 20]].forEach(p => circ(p[0], p[1], 1.4, 'rgba(120,130,20,.4)')); } }); shine(-12, -4, 3, 6, .5);
    line([[0, -26], [1, -34]], INK, 5); leaf(1, -31, 20, 8, -.25, LEAF); leaf(-1, -31, 16, 7, Math.PI + .2, LEAF2); face(0, 0, 1, m); [-1, 1].forEach(a => { line([[a * 3.5, -8], [a * 12, -9]], INK, 6.5); line([[a * 3.5, -8], [a * 12, -9]], '#fff', 3.4); });
    shape('#fff', 3, q => { q.moveTo(0, 5); q.quadraticCurveTo(7, 3, 15, 10); q.quadraticCurveTo(6, 13, 0, 8.5); q.quadraticCurveTo(-6, 13, -15, 10); q.quadraticCurveTo(-7, 3, 0, 5); }); if (L > 1) { arc(-7, 0, 6, 0, TAU, '#8a5136', 2); arc(7, 0, 6, 0, TAU, '#8a5136', 2); line([[-1, 0], [1, 0]], '#8a5136', 2); }
  } else if (k === 'pomeg') { // 石榴三姊妹
    leaf(-6, 24, 24, 8, Math.PI + .1, LEAF2); leaf(6, 24, 24, 8, -.1, LEAF); vol(L > 2 ? '#ff5f7d' : '#e8505f', 5, q => { q.moveTo(-6, -21); q.bezierCurveTo(-34, -18, -30, 25, 0, 25); q.bezierCurveTo(30, 25, 34, -18, 6, -21); q.closePath(); }, { d: 7 }); vol(L > 2 ? gold : '#e8505f', 4, pPoly([[-7, -18], [-12, -33], [-4, -27], [0, -35], [4, -27], [12, -33], [7, -18]]), { d: 3 }); shine(-15, -6, 3, 6, .4);
    shape('#ffe6d0', 3.4, q => { q.moveTo(-14, 13); q.quadraticCurveTo(0, 6, 14, 13); q.quadraticCurveTo(8, 23, 0, 23); q.quadraticCurveTo(-8, 23, -14, 13); }); [[-8, 14], [-2.5, 13], [3, 13], [8.5, 14.5], [-4.5, 18], [1, 18.5], [5.5, 18]].forEach(p => circ(p[0], p[1], 2.7, '#d92f4c')); face(0, -4, 1, m);
    for (let i = 0; i < L; i++) { const a = -1.57 + (i - (L - 1) / 2) * .95; at(Math.cos(a) * 34, -6 + Math.sin(a) * 33 + Math.sin(t * 2.6 + i * 2) * 2, .5, () => { vol('#ff5f7d', 6, q => { q.moveTo(0, -12); q.bezierCurveTo(9, -4, 11, 10, 0, 11); q.bezierCurveTo(-11, 10, -9, -4, 0, -12); }, { d: 3 }); face(0, 3, .6); }); }
  } else if (k === 'taro') { // 芋頭大叔
    const c = L > 2 ? '#a878c8' : '#a5806a', c2 = L > 2 ? '#7d4fa0' : '#7a5444'; curve([-6, -26, -10, -40, -20, -40, -22, -50], STEM, 4); leaf(-20, -46, 22, 11, -2.7 + sw * .06, LEAF2); curve([4, -26, 6, -40, 14, -42, 16, -50], STEM, 4); leaf(14, -47, 24, 12, -.35 - sw * .06, LEAF);
    vol(c, 5.5, q => { q.moveTo(0, -31); q.bezierCurveTo(22, -31, 30, -8, 28, 8); q.bezierCurveTo(27, 22, 14, 28, 0, 28); q.bezierCurveTo(-14, 28, -27, 22, -28, 8); q.bezierCurveTo(-30, -8, -22, -31, 0, -31); }, { d: 7, in() { [-23, -15, 13, 21].forEach((y, i) => { ctx.beginPath(); ctx.moveTo(-30, y); ctx.quadraticCurveTo(0, y + 9, 30, y); ctx.strokeStyle = c2; ctx.lineWidth = 2.6; ctx.stroke(); }); for (let i = 0; i < 18; i++) { const x = -25 + (i * 17) % 51, y = -26 + (i * 23) % 52; line([[x, y], [x + 1, y + 4]], c2, 1.5); } } });
    ell(0, -1, 18, 11.5, L > 2 ? '#e2c4f2' : '#e6cdb8'); face(0, -3, 1.05, m); [-1, 1].forEach(q => line([[q * 3.5, -12.5], [q * 11, -14]], c2, 4.4));
    if (L > 1) { vol(L > 2 ? gold : '#c9d2dc', 4, q => { q.arc(0, -23, 19, Math.PI + .12, TAU - .12); q.quadraticCurveTo(0, -20, -19, -25); }, { d: 3 }); star(0, -32, 5, L > 2 ? '#fff' : gold, 2.4); }
  } else if (k === 'mimosa') { // 含羞草妹妹
    curve([0, 27, -5, 18, 5, 12, 0, 4], STEM, 4); const fold = o.low ? .55 : m ? -.35 : .1 + sw * .06;
    [-1, 1].forEach(q => { ctx.save(); ctx.translate(q * 4, 19); ctx.scale(q, 1); ctx.rotate(-.5 + fold); line([[0, 0], [31, 0]], dk(LEAF), 6); line([[0, 0], [31, 0]], LEAF, 2.6); for (let i = 0; i < 6; i++) [-1, 1].forEach(v => leaf(6 + i * 4.8, 0, 11 - i * .8, 3.6, v * (o.low ? .3 : 1.15), i % 2 ? LEAF2 : LEAF, 0)); ctx.restore(); });
    const c = L > 2 ? '#c88af0' : L > 1 ? '#ff7fb0' : '#ff9cc4'; for (let q = 0; q < 2; q++) for (let i = 0; i < 26; i++) { const a = i * TAU / 26 + q * .12, r = (q ? 22 : 27) + (m ? 4 : 0) - (o.low ? 5 : 0), x = Math.cos(a) * r, y = -9 + Math.sin(a) * r; line([[0, -9], [x, y]], q ? '#ffd6e6' : c, 2); circ(x, y, 2.7, dk(c)); circ(x, y, 1.9, q ? '#fff' : gold); }
    vol(c, 4.5, pCirc(0, -9, 16), { d: 5 }); face(0, -9, .95, o.low ? 'zz' : m); if (L > 1) { [-1, 1].forEach(q => poly([[0, -25], [q * 10, -31], [q * 10, -20]], L > 2 ? gold : '#fff', 3)); circ(0, -25.5, 3, JAM, 2.5); }
  } else if (k === 'clover') { // 幸運草
    curve([0, 27, -10, 18, 8, 10, 0, 0], STEM, 4); leaf(0, 25, 20, 6, -.4, LEAF); leaf(0, 25, 20, 6, Math.PI + .4, LEAF2); ctx.save(); ctx.translate(0, -9); ctx.rotate(.785 + sw * .05); const c = L > 2 ? '#ffd35c' : '#72c95f', c2 = L > 2 ? '#fff0b0' : '#b5ec9a';
    for (let i = 0; i < 4; i++) { ctx.save(); ctx.rotate(i * Math.PI / 2); vol(c, 5, q => { q.moveTo(0, -2); q.bezierCurveTo(-25, -13, -15, -33, 0, -24); q.bezierCurveTo(15, -33, 25, -13, 0, -2); }, { d: 3 }); ctx.beginPath(); ctx.moveTo(-10, -20); ctx.quadraticCurveTo(0, -11, 10, -20); ctx.strokeStyle = c2; ctx.lineWidth = 2.6; ctx.stroke(); ctx.restore(); } ctx.restore();
    circ(0, -9, 14, INK); circ(0, -9, 12, L > 2 ? '#fff6cf' : '#d3f5bf'); face(0, -10, .8, m); if (L > 1) vol(gold, 3.4, pCirc(20, 13, 7), { d: 2 }), star(20, 13, 4, '#fff6cf'); if (L > 2) vol(gold, 3.4, pCirc(-20, 13, 7), { d: 2 }), star(-20, 13, 4, '#fff6cf');
  }
  if (L > 2) for (let i = 0; i < 3; i++) { const q = (t / T_LOOP + i / 3) % 1; ctx.globalAlpha = Math.sin(q * Math.PI); star(-24 + i * 24, 8 - q * 44, 3, '#fffbe0'); } ctx.globalAlpha = 1; ctx.restore();
}

// ---------- 夢遊殭屍 ----------
const PAT = {
  stripe(c) { [-12, -5, 2, 9].forEach(x => { ctx.fillStyle = c; ctx.fillRect(x, -4, 3.4, 32); }); },
  dot(c) { [[-9,5],[1,5],[10,5],[-4,12],[6,12],[-9,19],[1,19],[11,19]].forEach(p => circ(p[0], p[1], 1.8, c)); },
  star(c) { [[-8,7],[7,6],[0,15],[-10,19],[10,18]].forEach(p => star(p[0], p[1], 3.2, c)); },
  cow(c) { [[-9,4,5,4],[8,7,5,6],[-4,17,6,4],[12,19,4,3]].forEach(q => ell(q[0], q[1], q[2], q[3], c, 0, .4)); },
  check(c) { for (let i = 0; i < 5; i++) for (let j = 0; j < 5; j++) if ((i + j) % 2) { ctx.fillStyle = c; ctx.fillRect(-16 + i * 6.5, -1 + j * 6, 6.5, 6); } }
};
function nightcap(c, st, x, y, s) { at(x || 0, y || 0, s || 1, () => { vol(c, 4, k => { k.moveTo(-17, -20); k.bezierCurveTo(-16, -44, -22, -46, -30, -33 + st * 2); k.bezierCurveTo(-32, -58, 10, -56, 17, -20); k.closePath(); }, { d: 5, in() { [[-8,-34],[6,-38],[9,-27]].forEach(p => star(p[0], p[1], 3, 'rgba(255,255,255,.75)')); } }); vol('#fff', 4, pBox(-20, -24, 40, 9, 4.5), { d: 3 }); vol('#fff', 3.5, pCirc(-30, -31 + st * 2, 5.5), { d: 2.5 }); }); }
// 夢遊殭屍的身體。o：睡衣、膚色、髮型、眼睛；EAT＝正在啃植物
let EAT = false;
const HAIR = {
  tuft(c) { [[-8,-29,-.7],[-2,-32,-.2],[4,-32,.2],[10,-29,.7]].forEach(p => ell(p[0], p[1], 3, 7.5, c, 3.4, p[2])); },
  mop(c) { vol(c, 4, k => { k.moveTo(-19, -14); k.bezierCurveTo(-24, -40, 22, -42, 20, -17); k.lineTo(14, -23); k.lineTo(10, -17); k.lineTo(5, -24); k.lineTo(0, -18); k.lineTo(-5, -24); k.lineTo(-9, -17); k.lineTo(-13, -21); k.closePath(); }, { d: 4 }); },
  bun(c) { vol(c, 4, pCirc(-3, -37, 7.5), { d: 3 }); vol(c, 4, k => { k.moveTo(-19, -14); k.bezierCurveTo(-21, -37, 19, -38, 19, -19); k.quadraticCurveTo(2, -20, -8, -25); k.quadraticCurveTo(-11, -17, -19, -14); }, { d: 4 }); },
  curl(c) { [[-15,-23,6.5],[-7,-30,7.5],[3,-32,8],[12,-28,7]].forEach(p => circ(p[0], p[1], p[2] + 1.8, dk(c))); [[-15,-23,6.5],[-7,-30,7.5],[3,-32,8],[12,-28,7]].forEach(p => { circ(p[0], p[1], p[2], c); arc(p[0], p[1], p[2] - 3, 3.4, 5.2, 'rgba(255,255,255,.4)', 2); }); },
  slick(c) { vol(c, 4, k => { k.moveTo(-19, -10); k.bezierCurveTo(-25, -40, 14, -42, 20, -20); k.quadraticCurveTo(10, -26, 2, -19); k.quadraticCurveTo(-6, -27, -13, -20); k.quadraticCurveTo(-14, -14, -19, -10); }, { d: 4 }); }
};
function hand(x, y, r, sk) { // 張開的小手
  ctx.save(); ctx.translate(x, y); ctx.rotate(r); [[-3.4, -.35], [0, 0], [3.4, .35]].forEach(q => vol(sk, 3.2, k => k.ellipse(6, q[0], 4.6, 2.3, q[1], 0, TAU), { d: 1.4 })); vol(sk, 3.4, pCirc(0, 0, 5), { d: 2 }); [[-3.2], [0], [3.2]].forEach(q => ell(9.4, q[0] * 1.35, 1.1, .9, 'rgba(255,255,255,.65)')); ctx.restore();
}
function sleeper(t, o) {
  const sk = o.skin || '#b7b2ec', st = Math.sin(t * 7), dark = 'rgba(60,30,100,.38)', e = EAT, ch = e ? Math.abs(Math.sin(t * 7)) : 0, reach = e ? ch * 3 : st * 1.5, B = o.belly;
  // 腳：一前一後踏步
  if (!o.noFeet) [[-7 + st * 5, Math.max(0, -Math.cos(t * 7)) * 3], [8 - st * 5, Math.max(0, Math.cos(t * 7)) * 3]].forEach(q => { vol(o.pj, 4, pBox(q[0] - 4.5, 16 - q[1], 9, 9, 3), { d: 2 }); vol(sk, 4, k => { k.moveTo(q[0] - 6, 28 - q[1]); k.quadraticCurveTo(q[0] - 6, 21 - q[1], q[0], 21.5 - q[1]); k.quadraticCurveTo(q[0] + 9, 21 - q[1], q[0] + 10, 27 - q[1]); k.quadraticCurveTo(q[0] + 4, 30 - q[1], q[0] - 6, 28 - q[1]); }, { d: 2.4 }); if (!o.shoe) [4, 7].forEach(a => line([[q[0] + a, 25 - q[1]], [q[0] + a, 27.4 - q[1]]], dark, 1.2)); });
  // 後手
  if (!o.arm1) { ctx.save(); ctx.translate(7, 4); ctx.rotate(-.12 + st * .05); vol(o.pj, 4, pPoly([[-3, -5], [12 + reach, -5.5], [14 + reach, 5], [-3, 5]]), { d: 2 }); hand(18 + reach, 0, -.1, sk); ctx.restore(); }
  // 睡衣
  if (B) vol(o.pj, 5, k => { k.moveTo(-12, -4); k.bezierCurveTo(-30, 6, -26, 29, 0, 28); k.bezierCurveTo(27, 29, 30, 6, 13, -4); k.closePath(); }, { d: 6, in: () => PAT[o.pat](o.pc) });
  else vol(o.pj, 5, k => { k.moveTo(-10, -4); k.lineTo(11, -4); k.bezierCurveTo(15, 6, 16, 14, 17 + st, 21); k.lineTo(12 + st, 19.5); k.lineTo(8 + st, 23.5); k.lineTo(3, 20); k.lineTo(-2, 24); k.lineTo(-7 + st, 20.5); k.lineTo(-11 + st, 24); k.lineTo(-17 + st, 21); k.bezierCurveTo(-16, 12, -14, 4, -10, -4); }, { d: 5, in() { PAT[o.pat](o.pc); [-8, -1].forEach(a => { ctx.beginPath(); ctx.moveTo(a, 24); ctx.quadraticCurveTo(a + 1.5, 14, a - 1, 7); ctx.strokeStyle = 'rgba(70,20,90,.16)'; ctx.lineWidth = 2.4; ctx.stroke(); }); } });
  if (!o.bare) {
    ctx.save(); ctx.translate(-8, 13); ctx.rotate(-.2); box(-4, -4, 8, 8, 1.5, o.pc, 1.6); [[-5,-2],[-5,2],[5,-2],[5,2],[-2,-5],[2,-5],[-2,5],[2,5]].forEach(q => line([[q[0] * .8, q[1] * .8], [q[0] * 1.15, q[1] * 1.15]], INK, 1.1)); ctx.restore(); // 補丁
    [8, 15].forEach(a => { circ(6, a, 2, '#fff', 1.8); circ(6, a, .6, INK); }); [[-1], [1]].forEach(q => vol('#fff', 2.8, pPoly([[4, -4], [4 + q[0] * 9, -3], [4 + q[0] * 6, 4]]), { d: 1.5 }));
  }
  // 前手：往前伸
  if (!o.arm2) { ctx.save(); ctx.translate(-2, 6); ctx.rotate(.1 - st * .05 - (e ? .12 : 0)); vol(o.pj, 4, k => { k.moveTo(-5, -5); k.quadraticCurveTo(6, -7, 16 + reach, -6); k.lineTo(18 + reach, 6); k.quadraticCurveTo(8, 6.5, -4, 5); k.closePath(); }, { d: 3, in() { ctx.fillStyle = o.pc; ctx.fillRect(13 + reach, -8, 3, 16); } }); hand(22 + reach, 0, .08, sk); ctx.restore(); }
  // 頭
  ctx.save(); ctx.translate(0, e ? ch * 1.6 : 0); ctx.rotate(e ? ch * .07 : 0);
  vol(sk, 4, pEll(-17, -9, 5, 6.6, -.15), { d: 2 }); ell(-16.6, -8.6, 2.4, 3.8, 'rgba(120,60,150,.32)');
  vol(sk, 5, k => { k.moveTo(-18, -13); k.bezierCurveTo(-19, -37, 20, -37, 20, -13); k.bezierCurveTo(20.5, -7, 21, -3, 16, 2); k.bezierCurveTo(9, 8, -9, 8, -14, 1); k.bezierCurveTo(-17, -3, -18, -8, -18, -13); }, { d: 5 });
  ell(-8, -1, 4.4, 2.8, 'rgba(255,100,140,.42)'); ell(17, -1.5, 2.6, 2.4, 'rgba(255,100,140,.36)');
  // 眼睛：一隻閉著、一隻半開
  const shut = (x, y, w) => { circ(x, y, w, 'rgba(90,50,140,.2)'); arc(x, y - 1.6, w, .25, Math.PI - .25, INK, 2.3); [-1, 1].forEach(a => line([[x + a * w * .86, y + 1], [x + a * w * 1.25, y + 2.8]], INK, 1.5)); };
  const open = (x, y, w, lid) => { ell(x, y + 1.4, w + 1.4, w + 1.2, 'rgba(90,50,140,.3)'); circ(x, y, w, '#fffbe2', 2.6); circ(x + 1.5, y + .7, w * .58, o.iris || '#ffb52e'); circ(x + 1.8, y + .8, w * .3, INK); circ(x + .4, y - .6, w * .2, '#fff'); if (lid) { ctx.save(); ctx.beginPath(); ctx.arc(x, y, w, 0, TAU); ctx.clip(); ctx.fillStyle = sk; ctx.fillRect(x - w, y - w, w * 2, w * 2 * lid); ctx.restore(); line([[x - w, y - w + w * 2 * lid], [x + w, y - w + w * 2 * lid]], INK, 2.2); } };
  const ey = o.eyes || 'half'; if (ey === 'shut') { shut(-1, -13, 5.2); shut(12, -13, 4.4); } else if (ey === 'awake') { open(-1.5, -12, 6.8); open(12.5, -12, 5.8); } else { shut(-1, -13, 5.2); open(12, -12, 5.2, e ? .3 : .46); }
  
  arc(7.5, -7, 1.8, .3, 2.6, dark, 1.8); // 鼻子
  const mo = e ? 2 + ch * 4.6 : 2.6 + st * .5; ell(8, .6, 5.6, mo, INK); ell(8, 1, 4.4, Math.max(.6, mo - 1.3), '#8f2f55'); if (mo > 3) ell(8, mo - .6, 2.8, 1.3, '#ff8fa8'); ctx.fillStyle = '#fff'; ctx.fillRect(4.8, .8 - mo, 2.8, 2.5); ctx.fillRect(9.6, -1.2 + mo, 2.4, 2);
  if (!e && !o.dry) dewdrop(3.6, 6 + st); // 口水
  line([[-14, -18], [-9, -22]], dark, 1.6); [0, 1, 2].forEach(i => line([[-14.4 + i * 1.9, -20.4 - i * 1.3], [-12.4 + i * 1.9, -17.4 - i * 1.3]], dark, 1.3));
  if (!o.cap && !o.noHair) HAIR[o.hair || 'tuft'](o.hc || '#5b4a86');
  if (o.top) o.top(st); if (o.cap) { if (o.hair) { ctx.save(); ctx.beginPath(); ctx.rect(-40, -22, 80, 40); ctx.clip(); HAIR[o.hair](o.hc || '#5b4a86'); ctx.restore(); } nightcap(o.cap, st); } ctx.restore();
  if (e) [0, 1, 2].forEach(i => { const q = (t / F_LOOP * 2 + i / 3) % 1; ctx.globalAlpha = 1 - q; leaf(22 + q * 12, 2 - Math.sin(q * 3) * 12 + i * 3, 7, 3, i + q * 3, LEAF, 0); ctx.globalAlpha = 1; });
}
function rawFoe(k, t, eat) {
  EAT = !!eat;
  ctx.save(); ell(0, 29, 20, 5, 'rgba(45,27,61,.24)'); ctx.rotate(Math.sin(t * 3.5) * .06); ctx.translate(0, -Math.abs(Math.sin(t * 7)) * 2);
  if (k === 'cap') sleeper(t, { pj: '#6aa8f0', pat: 'stripe', pc: '#d6e8ff', cap: '#4676cc', hair: 'mop', hc: '#6b4fa0' });
  else if (k === 'mini') at(0, 9, .68, () => { sleeper(t * 1.5, { pj: BUTTER, pat: 'dot', pc: '#fff', cap: '#ef5b6b', skin: '#a9d8c4', eyes: 'awake', dry: 1 }); vol('#c58a52', 3.5, pCirc(24, 16, 6), { d: 2 }); [20, 28].forEach(a => circ(a, 10, 2.6, '#c58a52', 3)); circ(24, 17, 2.2, '#f0cda0'); });
  else if (k === 'slipper') {
    sleeper(t * 1.5, { pj: '#f7a8c4', pat: 'dot', pc: '#fff', shoe: 1, noFeet: 1, noHair: 1, skin: '#e0b4dc', iris: '#ff7fae' }); const st = Math.sin(t * 10.5) * 4;
    [-9 + st, 8 - st].forEach(a => { [-1, 4].forEach((b, i) => { ell(a + b, 17, 2.4, 6, '#fff', 3.4, i ? .25 : -.15); ell(a + b, 17, 1, 4, '#ffb3cb', 0, i ? .25 : -.15); }); vol('#fff', 4, pEll(a + 2, 25, 9.5, 5.4), { d: 2.5 }); circ(a + 6, 24, 1, INK); circ(a + 10.5, 25.5, 1.1, JAM); });
    vol('#ffd0e0', 4, pBox(-19, -25, 38, 8, 4), { d: 2 }); [[-12,-28],[0,-32],[12,-28]].forEach(p => { vol('#f07ba0', 3.6, pBox(p[0] - 7, p[1] - 5, 14, 10, 5), { d: 2.5 }); line([[p[0] - 4, p[1] - 2], [p[0] - 4, p[1] + 2]], '#ffc2d6', 1.8); line([[p[0] + 1, p[1] - 2], [p[0] + 1, p[1] + 2]], '#ffc2d6', 1.8); });
    [0, 1, 2].forEach(i => line([[-25 - i * 4, 8 + i * 7], [-34 - i * 3, 8 + i * 7]], 'rgba(255,255,255,.7)', 2.5));
  } else if (k === 'blanket') {
    sleeper(t, { pj: '#fff', pat: 'dot', pc: '#dfe6f5', noHair: 1, skin: '#a6c8e8', arm1: 1 }); const w = Math.sin(t * 7) * 1.5;
    vol('#4f9c8c', 5, c => { c.moveTo(-23, 28); c.bezierCurveTo(-32, 0, -28, -38, 2, -36); c.quadraticCurveTo(14, -35, 16, -24); c.bezierCurveTo(-4, -32, -14, -18, -8, 0); c.quadraticCurveTo(8, 0, 17 + w, 27); c.quadraticCurveTo(8, 31, 0, 27); c.quadraticCurveTo(-10, 32, -23, 28); }, { d: 6, in() { ctx.globalAlpha = .55; [[-34,-40],[-34,-22],[-34,-4],[-34,14]].forEach(p => line([p, [p[0] + 60, p[1] + 34]], '#7cc4b2', 2)); ctx.globalAlpha = 1; [[-17,-18],[-20,2],[-8,12],[-16,20],[4,17],[-7,-29],[8,-31]].forEach((p, i) => star(p[0], p[1], i % 2 ? 3.4 : 4.6, '#ffe9a8')); } }); circ(-1, 1, 4, INK); circ(-1, 1, 2.8, BUTTER);
  } else if (k === 'pillow') {
    sleeper(t, { pj: '#c6e08a', pat: 'check', pc: '#a9cc62', cap: '#7fb52e', skin: '#c4d39a', hair: 'mop', hc: '#7a5a3a' }); ctx.save(); ctx.translate(23, 5); ctx.rotate(.12 + Math.sin(t * 7) * .03);
    vol('#fff', 5, c => { c.moveTo(-10, -22); c.quadraticCurveTo(0, -17, 10, -22); c.quadraticCurveTo(7, 0, 10, 22); c.quadraticCurveTo(0, 17, -10, 22); c.quadraticCurveTo(-7, 0, -10, -22); }, { d: 4, in() { [-12, -4, 4, 12].forEach(a => line([[-12, a], [12, a]], '#cfe0ff', 3)); } }); circ(0, 0, 6, INK); circ(0, 0, 4.6, '#cfe0ff'); star(0, 0, 3.4, '#fff'); ctx.restore(); vol('#bdb8ee', 3.5, pEll(16, 7, 4.5, 4), { d: 2 });
  } else if (k === 'twins') {
    const wood = (a, b, w, h) => vol('#c58a52', 4, pBox(a, b, w, h, 2.5), { d: 2 }); wood(-27, -44, 6, 72); wood(21, -44, 6, 72);
    at(0, -26, .66, () => sleeper(t + 1, { pj: BUTTER, pat: 'dot', pc: '#fff', cap: JAM, noFeet: 1, skin: '#f0c0b0' })); vol('#fff', 4, pBox(-23, -14, 46, 7, 3), { d: 2 }); wood(-27, -9, 54, 6); at(0, 11, .66, () => sleeper(t, { pj: MINT, pat: 'stripe', pc: '#c9f5e6', skin: '#a9d8c4', hair: 'curl', hc: '#c8663a' })); [-27, 21].forEach(a => circ(a + 3, -46, 4, '#e0a868', 3.4)); [0, 8, 16].forEach(a => line([[-30, a], [-20, a]], '#8f5a2c', 2.5));
  } else if (k === 'bubble') {
    sleeper(t, { pj: GRAPE, pat: 'star', pc: '#ffe9a8', cap: '#7450c0', skin: '#a8c4f0' }); const r = 39 + Math.sin(t * 3.5), g = ctx.createRadialGradient(-10, -18, 6, 0, -8, r); g.addColorStop(0, 'rgba(255,255,255,.05)'); g.addColorStop(.75, 'rgba(180,225,255,.22)'); g.addColorStop(1, 'rgba(255,190,240,.5)'); ctx.fillStyle = g; ctx.beginPath(); ctx.arc(0, -8, r, 0, TAU); ctx.fill();
    arc(0, -8, r, 0, TAU, INK, 3.4); arc(0, -8, r - 1.5, 0, TAU, '#dff2ff', 2.4); arc(0, -8, r - 8, 3.5, 4.4, '#fff', 5.5); circ(-29, -1, 2.6, '#fff'); arc(0, -8, r - 7, .5, 1.1, 'rgba(255,255,255,.7)', 3.5); [[34,-46,5],[42,-36,3]].forEach(p => { circ(p[0], p[1] + Math.sin(t * 3.5) * 2, p[2], 'rgba(200,235,255,.6)', 2.6); });
  } else if (k === 'clock') {
    sleeper(t, { pj: '#ff9d3c', pat: 'stripe', pc: '#ffd3a0', noHair: 1, skin: '#c4d39a', eyes: 'awake', iris: '#ef5b6b', dry: 1 }); const r = Math.sin(t * 24.5) * 2.2; ctx.save(); ctx.translate(1 + r, -33); ctx.rotate(r * .03); [-6, 6].forEach(a => line([[a, 8], [a * 1.5, 14]], INK, 4)); [-1, 1].forEach(a => vol(BUTTER, 3.6, c => { c.arc(a * 9, -10, 6.5, Math.PI + a * .6, TAU + a * .6); c.closePath(); }, { d: 2 })); line([[0,-12],[0,-19]], INK, 4); circ(0, -19, 3, JAM, 3);
    vol(JAM, 4.5, pCirc(0, 0, 13.5), { d: 4 }); circ(0, 0, 9.6, '#fff'); [0, 1, 2, 3].forEach(i => circ(Math.cos(i * 1.571) * 7.5, Math.sin(i * 1.571) * 7.5, 1, INK)); line([[0,-5.5],[0,0],[4,2]], INK, 2.3); ctx.restore(); [-1, 1].forEach(a => [0, 1].forEach(i => arc(1, -36, 21 + i * 5, a > 0 ? -.45 : Math.PI - .15, a > 0 ? .15 : Math.PI + .45, BUTTER, 2.6)));
  } else if (k === 'tramp') { // 彈簧
    const st = Math.sin(t * 7) * 4; [-8 + st, 8 - st].forEach(x => { vol('#c9d2dc', 3.4, pBox(x - 8, 25, 17, 4.5, 2), { d: 1.5 }); const p = []; for (let i = 0; i < 6; i++) p.push([x + (i % 2 ? 5 : -5), 24 - i * 2.4]); line(p, INK, 4.6); line(p, '#ffc94a', 2.4); });
    ctx.save(); ctx.translate(0, -9 - Math.abs(Math.sin(t * 7)) * 3); sleeper(t, { pj: '#5fcfae', pat: 'stripe', pc: '#d3fff0', skin: '#f0c0b0', hair: 'curl', hc: '#e0793a', iris: '#4fb9d8', dry: 1, top() { vol(JAM, 3.4, pBox(-20, -25, 40, 6.5, 3), { d: 2 }); star(3, -21.8, 3.4, '#fff'); } }); ctx.restore();
  } else if (k === 'umbrella' || k === 'umbrella0') {
    sleeper(t, { pj: '#ffd95e', pat: 'check', pc: '#ffe99a', skin: '#a6c8e8', noHair: 1, top() { vol('#ffd95e', 4.4, q => { q.moveTo(-22, -4); q.bezierCurveTo(-28, -46, 26, -46, 23, -20); q.quadraticCurveTo(0, -29, -11, -14); q.quadraticCurveTo(-12, -6, -22, -4); }, { d: 4 }); circ(-15, -26, 2, '#fff', 2); } });
    if (k === 'umbrella') { ctx.save(); ctx.translate(24, 2); ctx.rotate(1.12 + Math.sin(t * 3.5) * .05); line([[0, 26], [0, -10]], INK, 6); line([[0, 26], [0, -10]], '#c58a52', 2.8); const C = ['#ef5b6b', '#fff', '#ef5b6b', '#fff', '#ef5b6b']; vol('#ef5b6b', 5, q => { q.moveTo(-31, -4); q.bezierCurveTo(-28, -40, 28, -40, 31, -4); for (let i = 0; i < 5; i++) q.quadraticCurveTo(31 - i * 12.4 - 6.2, -12, 31 - (i + 1) * 12.4, -4); q.closePath(); }, { d: 5, in() { [[-18.6, -6.2], [6.2, 18.6]].forEach(a => { ctx.beginPath(); ctx.moveTo(0, -34); ctx.quadraticCurveTo(a[0], -24, a[0], 0); ctx.lineTo(a[1], 0); ctx.quadraticCurveTo(a[1], -24, 0, -34); ctx.fillStyle = '#fff'; ctx.fill(); }); } }); circ(0, -34, 3, BUTTER, 3); ctx.restore(); }
  } else if (k === 'cloud') {
    ctx.save(); ctx.translate(0, -13 + Math.sin(t * 3.5) * 2); sleeper(t, { pj: '#8fc7ee', pat: 'star', pc: '#fff', skin: '#e0d0f8', cap: '#5a8fd0', noFeet: 1, eyes: 'shut' }); ctx.restore();
    ctx.save(); ctx.translate(0, Math.sin(t * 3.5) * 2); const Q = [[-24, 14, 9], [24, 14, 9], [-12, 8, 10], [12, 9, 11], [0, 14, 13]]; Q.forEach(q => circ(q[0], q[1], q[2] + 2.4, '#5a78b0')); Q.forEach((q, i) => circ(q[0], q[1], q[2], i < 2 ? '#dbe8ff' : '#fff')); [[-14, 5, 6], [10, 6, 7]].forEach(q => arc(q[0], q[1], q[2], 3.5, 4.9, '#cfe0ff', 2.4)); circ(-9, 14, 1.4, INK); circ(1, 14, 1.4, INK); arc(-4, 15.5, 2.2, .2, 2.9, INK, 1.5); ell(-13, 17, 2.4, 1.5, 'rgba(255,120,150,.5)'); ell(5, 17, 2.4, 1.5, 'rgba(255,120,150,.5)'); ctx.restore();
  } else if (k === 'snore') {
    sleeper(t, { pj: '#7a86e0', pat: 'star', pc: '#ffe9a8', skin: '#c9b8f0', hair: 'mop', hc: '#3f5a9a', eyes: 'shut', dry: 1, top() { vol('#4a3a8a', 4, pBox(-20, -20, 42, 11.5, 5.5), { d: 3 }); [-1, 12].forEach(x => { arc(x, -15.5, 3.6, .2, 2.9, '#ffe9a8', 2); }); line([[-19, -15], [-23, -18]], INK, 3); } });
    const r = 7 + Math.sin(t * 3.5) * 5; circ(17 + r * .8, -4 - r * .4, r, 'rgba(190,235,255,.55)', 2.6); arc(17 + r * .8, -4 - r * .4, r * .6, 3.5, 4.6, '#fff', 2.4); 
  } else if (k === 'milk') {
    sleeper(t, { pj: '#fff', pat: 'cow', pc: '#5b4a66', skin: '#f3c9b6', noHair: 1, arm2: 1, top() { vol('#fff', 4.4, q => { q.moveTo(-21, -6); q.bezierCurveTo(-28, -44, 26, -44, 22, -18); q.quadraticCurveTo(0, -27, -11, -15); q.closePath(); }, { d: 4, in() { ell(-10, -31, 7, 5, '#5b4a66'); ell(13, -28, 5, 4, '#5b4a66'); } }); [-1, 1].forEach(a => { vol('#ffd3a0', 3.4, pPoly([[a * 8, -35], [a * 14, -35], [a * 13, -44]]), { d: 1.5 }); vol('#fff', 3.6, pEll(a * 22, -29, 6.5, 4, a * .5), { d: 2 }); }); } });
    vol('#e8f6ff', 4, pPoly([[14, -6], [34, -6], [31, 17], [17, 17]]), { d: 3, in() { ctx.fillStyle = '#fff'; ctx.fillRect(12, 0 + Math.sin(t * 7), 24, 20); ctx.fillStyle = '#ffd9e4'; ctx.fillRect(12, 7, 24, 5); } }); line([[27, 2], [32, -17]], INK, 5); line([[27, 2], [32, -17]], JAM, 2.6); hand(15, 7, .1, '#f3c9b6'); [0, 1].forEach(i => { const q = (t / F_LOOP + i / 2) % 1; ctx.globalAlpha = Math.sin(q * Math.PI) * .8; arc(19 + i * 8, -14 - q * 14, 3.4, i ? 1.5 : -1.5, i ? 4.6 : 1.6, '#fff', 2.6); ctx.globalAlpha = 1; });
  } else if (k === 'ghost') {
    const w = Math.sin(t * 7) * 2; [-7, 8].forEach((x, i) => vol('#a9d8c4', 3.6, pEll(x + (i ? -w : w) * 1.6, 27, 6.5, 3.6), { d: 2 })); hand(25, 3 + w * .5, 0, '#a9d8c4');
    vol('#f7f5ff', 5, q => { q.moveTo(-21, 23); q.bezierCurveTo(-26, 0, -24, -38, 2, -38); q.bezierCurveTo(22, -38, 21, -16, 21, -6); q.quadraticCurveTo(31, -2, 29, 6); q.quadraticCurveTo(22, 10, 22, 22 + w); q.quadraticCurveTo(17, 27, 13, 21 + w); q.quadraticCurveTo(7, 28, 1, 22 - w); q.quadraticCurveTo(-5, 28, -10, 22 - w); q.quadraticCurveTo(-15, 28, -21, 23); }, { d: 7, in() { [[-14,-24],[10,-31],[-15,4],[3,10],[14,14],[-4,-33],[-9,17]].forEach((p, i) => star(p[0], p[1], 3.4, i % 2 ? '#ffd9e4' : '#cfe0ff')); [-10, 4].forEach(a => { ctx.beginPath(); ctx.moveTo(a, 24); ctx.quadraticCurveTo(a - 3, 12, a + 2, 2); ctx.strokeStyle = 'rgba(110,90,170,.25)'; ctx.lineWidth = 2.6; ctx.stroke(); }); } });
    [[-1, 6.2], [12, 5.4]].forEach(q => { ell(q[0], -14, q[1] - 1, q[1], '#4a3a6a', 2.4); circ(q[0] + 1, -13, 2.7, '#ffe08a'); circ(q[0] + 1.6, -12.8, 1.2, INK); }); ell(-9, -5, 4, 2.4, 'rgba(255,120,150,.5)'); ell(18, -6, 2.6, 2, 'rgba(255,120,150,.5)'); ell(6, -3, 3.4, eat ? 2 + Math.abs(Math.sin(t * 7)) * 3.4 : 2.4, '#4a3a6a'); at(-7, -36, .5, () => { poly([[0, 0], [-13, -9], [-13, 8]], JAM, 6); poly([[0, 0], [13, -9], [13, 8]], JAM, 6); circ(0, 0, 4, BUTTER, 5); });
  } else if (k === 'music') {
    sleeper(t, { pj: '#c9a0e8', pat: 'dot', pc: '#fff', skin: '#a8c4f0', hair: 'bun', hc: '#d0608a', iris: '#a884ec', dry: 1, arm2: 1 });
    vol('#c9704a', 4.4, pBox(9, 3, 26, 18, 3), { d: 4, in() { ctx.fillStyle = '#ffc94a'; ctx.fillRect(9, 9, 26, 2.6); } }); star(22, 16, 3.6, BUTTER, 2); ctx.save(); ctx.translate(36, 13); ctx.rotate(t * 3.5); line([[0, 0], [0, -7]], INK, 5); line([[0, 0], [0, -7]], '#c9d2dc', 2.4); circ(0, -7, 2.6, JAM, 2.4); ctx.restore();
    at(22, -5, .5, () => { ctx.scale(Math.cos(t * 3.5) >= 0 ? 1 : -1, 1); line([[0, 16], [0, 6]], INK, 4); vol('#ffc2d6', 4, pPoly([[0, -6], [13, 8], [-13, 8]]), { d: 3 }); circ(0, -10, 6, '#ffe6d0', 4); line([[-3, -6], [-12, -13]], INK, 4); }); hand(11, 12, .1, '#a8c4f0');
    [0, 1, 2].forEach(i => { const q = (t / F_LOOP + i / 3) % 1, x = 24 + Math.sin(q * 6 + i) * 9, y = -14 - q * 34; ctx.globalAlpha = Math.sin(q * Math.PI); ell(x, y, 3.4, 2.6, INK, 0, -.3); line([[x + 3, y], [x + 3, y - 9], [x + 7, y - 7]], INK, 2.2); ctx.globalAlpha = 1; });
  } else if (k === 'bed') {
    const wood = (a, b, w, h, c) => vol(c || '#c58a52', 4.4, pBox(a, b, w, h, 3), { d: 3 }); wood(-40, -20, 8, 42); circ(-36, -22, 4.6, '#e0a868', 3.4);
    vol('#fff', 4, pEll(-22, -2, 13, 8, -.25), { d: 3 }); ctx.save(); ctx.translate(-9, -13); ctx.scale(.92, .92); sleeper(t, { pj: '#ef8a5b', pat: 'check', pc: '#ffb48a', skin: '#c4d39a', noFeet: 1, cap: '#3f8f7a', hair: 'mop', hc: '#8a4a2a' }); ctx.restore();
    vol('#8fb8f0', 5, q => { q.moveTo(-28, 5); q.quadraticCurveTo(-8, -3, 10, 3); q.quadraticCurveTo(26, 0, 40, 6); q.lineTo(40, 20); q.lineTo(-30, 20); q.closePath(); }, { d: 5, in() { for (let i = 0; i < 4; i++) for (let j = 0; j < 2; j++) if ((i + j) % 2) { ctx.fillStyle = 'rgba(255,255,255,.55)'; ctx.fillRect(-30 + i * 18, 1 + j * 10, 18, 10); } } });
    wood(-41, 17, 84, 7); wood(37, -4, 8, 28); circ(41, -6, 4.4, '#e0a868', 3.4); [-29, 31].forEach(x => { vol('#5b4a66', 4, pCirc(x, 28, 7), { d: 3 }); ctx.save(); ctx.translate(x, 28); ctx.rotate(t * 3.5); [0, 1.571].forEach(a => line([[Math.cos(a) * 4, Math.sin(a) * 4], [-Math.cos(a) * 4, -Math.sin(a) * 4]], '#c9d2dc', 1.8)); ctx.restore(); circ(x, 28, 1.8, BUTTER); }); [0, 1].forEach(i => line([[-46 - i * 2, 6 + i * 9], [-54 - i, 6 + i * 9]], 'rgba(255,255,255,.7)', 2.6));
  } else if (k === 'duke') {
    const w = Math.sin(t * 3.5) * 2; vol('#4a2a6a', 5, q => { q.moveTo(-10, -6); q.bezierCurveTo(-34, 2, -36, 18, -33 + w, 28); q.lineTo(-22, 24); q.lineTo(-14 + w, 29); q.lineTo(0, 24); q.lineTo(12, 28); q.lineTo(14, -4); q.closePath(); }, { d: 5 });
    sleeper(t, { pj: '#3b4a9a', pat: 'star', pc: '#ffe08a', skin: '#d5d0ee', belly: 1, bare: 1, eyes: 'awake', iris: '#ef5b8b', dry: 1, arm1: 1, hair: 'slick', hc: '#3a2a5a', top() { ell(-1.5, -4.6, 5.4, 1.8, 'rgba(90,50,140,.45)'); ell(12.5, -4.8, 4.6, 1.7, 'rgba(90,50,140,.45)'); vol('#3b2a6a', 4, pPoly([[-13, -33], [-10, -56], [13, -58], [14, -34]]), { d: 4, in() { ctx.fillStyle = '#ffc94a'; ctx.fillRect(-20, -41, 40, 4.5); } }); vol('#3b2a6a', 4, pEll(1, -33, 22, 4.4, -.03), { d: 2 }); star(3, -48, 4, '#ffe08a'); } });
    vol('#fff', 3.4, pPoly([[1, 9], [-10, 6], [-9, 15], [1, 11], [11, 15], [12, 6]]), { d: 2 }); vol(JAM, 3, pCirc(1, 10.5, 3.6), { d: 2 }); line([[30, 27], [30, -22]], INK, 6.6); line([[30, 27], [30, -22]], BUTTER, 3); ctx.save(); ctx.translate(31, -30); vol('#ffe07a', 4, q => { q.arc(0, 0, 10, .9, 5.4); q.quadraticCurveTo(-3, -1, 6.3, 7.8); }, { d: 3 }); star(4, 0, 4, '#fff', 2.4); ctx.restore(); hand(27, 8, .2, '#d5d0ee');
  } else if (k === 'boss') {
    sleeper(t, { pj: '#8d6bd0', pat: 'star', pc: '#c3a8f5', skin: '#a9d0b8', cap: '#c9405e', belly: 1, bare: 1, arm1: 1 });
    vol('#fff', 4, c => { c.moveTo(-10, 1); c.quadraticCurveTo(3, 6, 15, 1); c.quadraticCurveTo(18, 21, 3, 22); c.quadraticCurveTo(-12, 21, -10, 1); }, { d: 3 }); at(3, 12, .46, () => ICON.fruit(.8)); vol('#a9d0b8', 4, pEll(24, 9, 6, 5), { d: 2 });
    line([[28,17],[28,-14]], INK, 7); line([[28,17],[28,-12]], '#dfe6ee', 3.4); shape('#dfe6ee', 4, c => { c.moveTo(22, -27); c.lineTo(22, -16); c.quadraticCurveTo(28, -9, 34, -16); c.lineTo(34, -27); c.lineTo(31, -27); c.lineTo(31, -18); c.lineTo(29.5, -18); c.lineTo(29.5, -27); c.lineTo(26.5, -27); c.lineTo(26.5, -18); c.lineTo(25, -18); c.lineTo(25, -27); c.closePath(); }); circ(-13, 24, 2, '#ffe3a8'); circ(8, 27, 1.8, '#ffe3a8');
    vol(BUTTER, 3.5, pPoly([[-9,-25],[-11,-33],[-4,-29],[0,-36],[4,-29],[11,-33],[9,-25]]), { d: 2 });
  }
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
  dream:  { bg: '#e59ab8', tile: '#ecaac5', road: '#fff4dc', edge: '#a85a7d', prop: 'tulip' },
  bamboo: { bg: '#6f9e5c', tile: '#7eae69', road: '#e8dcae', edge: '#8a7a45', prop: 'stalk' },
  beach:  { bg: '#e8cf96', tile: '#f0daa8', road: '#fff6e0', edge: '#c39a5c', prop: 'shell' },
  cave:   { bg: '#43406e', tile: '#4f4c7e', road: '#a7a0d0', edge: '#2c2950', prop: 'shroom' },
  lav:    { bg: '#8f86c4', tile: '#9d95d0', road: '#f1e4c6', edge: '#655c9c', prop: 'lavrow' },
  pond:   { bg: '#4f9e98', tile: '#5dada6', road: '#e6d3a2', edge: '#3a726c', prop: 'pad' },
  sakura: { bg: '#d995a8', tile: '#e3a5b7', road: '#fdeee6', edge: '#a8647c', prop: 'sakura' },
  desert: { bg: '#dba264', tile: '#e4b075', road: '#fbe8bf', edge: '#a56f38', prop: 'cactus' },
  sky:    { bg: '#7fb0e0', tile: '#90bdea', road: '#ffffff', edge: '#5b86b8', prop: 'cloud' },
  aurora: { bg: '#4c7f98', tile: '#5b8ea6', road: '#e4f1f4', edge: '#335c72', prop: 'pine' },
  moon:   { bg: '#4a4488', tile: '#565098', road: '#ffeab0', edge: '#2f2a62', prop: 'moon' }
};
// ---------- 動畫圖格快取：細節多的圖只畫一次，之後直接貼 ----------
const SP = new Map(); let LIVE = false;
function sprite(key, b, q, fn) {
  let c = SP.get(key); if (c) { SP.delete(key); SP.set(key, c); } else { if (SP.size > 620) { const o = SP.keys().next().value; SP.get(o).width = 0; SP.delete(o); } c = document.createElement('canvas'); c.width = Math.ceil(b[2] * q); c.height = Math.ceil(b[3] * q); const old = ctx; ctx = c.getContext('2d'); ctx.setTransform(q, 0, 0, q, -b[0] * q, -b[1] * q); fn(); ctx = old; SP.set(key, c); }
  ctx.drawImage(c, b[0], b[1], c.width / q, c.height / q);
}
const TB = [-50, -64, 100, 106], FB = [-62, -78, 126, 120], FN = 12;
function drawTower(k, x, y, s, o) {
  o = o || {}; const t = o.t || 0, lv = o.lv || 0, L = o.look || lv || 1, m = o.rec > 0, r = m ? o.rec * 5 : 0, br = Math.sin(t * 2.6) * .025;
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s); ctx.translate(0, 26); ctx.scale(1 + br + r * .1, 1 - br - r * .12); ctx.translate(0, -26);
  if (LIVE || s > 1.3) rawTower(k, { t, look: L, rec: o.rec, sad: o.sad, low: o.low }); else { const f = m ? 0 : Math.floor(t / T_LOOP * 10) % 10, u = (m ? 'm' : '') + (o.sad ? 's' : '') + (o.low ? 'l' : ''); sprite(k + L + u + f, TB, K, () => rawTower(k, { t: f / 10 * T_LOOP, look: L, rec: m ? 1 : 0, sad: o.sad, low: o.low })); }
  ctx.restore(); for (let i = 0; i < lv; i++) star(x + (i - (lv - 1) / 2) * 13 * s, y + 32 * s, 6.5 * s, BUTTER, 3);
}
function drawFoe(k, x, y, s, t, o) {
  o = o || {}; ctx.save(); ctx.translate(x, y); ctx.scale(s * (o.left ? -1 : 1), s);
  if (LIVE || s > 1.7) rawFoe(k, t, o.eat); else { const n = o.eat ? 6 : FN, f = ((Math.floor(t / F_LOOP * n) % n) + n) % n; sprite('f' + k + (o.eat ? 'e' : '') + (s > 1.3 ? 'h' : '') + f, FB, K * (s > 1.3 ? 1.4 : 1), () => rawFoe(k, f / n * F_LOOP, o.eat)); }
  if (o.slow) { ctx.globalAlpha = .35; circ(0, -4, 30, '#9fe0ff'); ctx.globalAlpha = 1; [[-17,-30],[17,-26],[-20,6]].forEach((p, j) => { for (let i = 0; i < 3; i++) { const a = i * Math.PI / 3 + t; line([[p[0] + Math.cos(a) * 5, p[1] + Math.sin(a) * 5], [p[0] - Math.cos(a) * 5, p[1] - Math.sin(a) * 5]], '#fff', 2.2); } }); }
  ctx.restore();
}
// 未解鎖的剪影
function drawShade(k, foe, x, y, s) { ctx.save(); ctx.translate(x, y); ctx.scale(s, s); ctx.globalAlpha = .55; sprite('s' + k, foe ? FB : TB, K * 2, () => { foe ? rawFoe(k, 0) : rawTower(k, { t: 0 }); ctx.globalCompositeOperation = 'source-in'; ctx.fillStyle = '#1d0f2b'; ctx.fillRect(-200, -200, 400, 400); }); ctx.restore(); }
function drawProp(p, x, y) {
  ctx.save(); ctx.translate(x, y); ell(0, 26, 23, 6, 'rgba(45,27,61,.24)');
  if (p === 'lamp') { circ(0, -18, 30, 'rgba(255,215,110,.16)'); circ(0, -18, 21, 'rgba(255,215,110,.26)'); vol('#6a5a86', 4, pBox(-3, -8, 6, 32, 2), { d: 2 }); vol('#6a5a86', 4, pBox(-10, 20, 20, 7, 3), { d: 2 }); vol('#ffe08a', 4.5, pPoly([[-8,-7],[8,-7],[11,-25],[-11,-25]]), { d: 4 }); vol('#6a5a86', 4, pPoly([[-14,-25],[14,-25],[0,-36]]), { d: 3 }); ell(0, -14, 2.5, 5, '#fff'); }
  if (p === 'crate') { vol('#c58a52', 5, pBox(-21, -13, 42, 38, 4), { d: 5, in() { [-1, 12].forEach(a => line([[-22, a], [22, a]], '#9a6233', 2)); } }); line([[-14,-7],[14,19]], INK, 9); line([[-14,-7],[14,19]], '#dda36a', 5); line([[-20,-12],[20,-12]], '#dda36a', 3); [[-16,-8],[16,-8],[-16,20],[16,20]].forEach(q => circ(q[0], q[1], 1.6, INK)); [[-9,-19],[2,-21],[12,-18]].forEach((q, i) => vol(i % 2 ? '#ff9d3c' : JAM, 3.5, pCirc(q[0], q[1], 7), { d: 2.5 })); }
  if (p === 'bush') { const B = [[-14,9,14],[14,9,14],[0,-5,17],[0,12,13]]; B.forEach(q => circ(q[0], q[1], q[2] + 2.5, INK)); B.forEach((q, i) => circ(q[0], q[1], q[2], ['#48a274','#3f9468','#5bbd88','#4aa878'][i])); arc(0, -5, 12, 3.6, 4.9, '#8fe0b2', 3); arc(-14, 8, 9, 3.2, 4.4, '#7fd0a4', 2.5); flower(-9, 4, .8, '#fff'); flower(11, 9, .8, '#ffc2d6'); flower(4, -8, .7, '#ffe9a8'); }
  if (p === 'fountain') { vol('#e8e6f2', 5, c => { c.ellipse(0, 12, 28, 10, 0, Math.PI, TAU); c.quadraticCurveTo(26, 27, 0, 27); c.quadraticCurveTo(-26, 27, -28, 12); }, { d: 4 }); ell(0, 12, 23, 6.5, SKY, 3); ell(-6, 11, 8, 2, 'rgba(255,255,255,.6)'); vol('#e8e6f2', 4, pBox(-4, -9, 8, 20, 3), { d: 2 }); vol('#e8e6f2', 4, pEll(0, -10, 14, 4.5), { d: 2 }); [-1, 1].forEach(a => { ctx.beginPath(); ctx.moveTo(0, -24); ctx.quadraticCurveTo(a * 14, -28, a * 18, 8); ctx.strokeStyle = '#cfeaff'; ctx.lineWidth = 4; ctx.stroke(); }); circ(0, -25, 4, '#fff'); }
  if (p === 'stall') { vol('#c58a52', 5, pBox(-23, 2, 46, 24, 3), { d: 4 }); [[-13,JAM],[0,BUTTER],[13,MINT]].forEach(q => vol(q[1], 3.5, pCirc(q[0], 3, 6), { d: 2 })); line([[-21,2],[-21,-14]], INK, 5); line([[21,2],[21,-14]], INK, 5); for (let i = 0; i < 4; i++) vol(i % 2 ? '#fff' : JAM, 4, c => { const a = -28 + i * 14; c.moveTo(a + 2, -26); c.lineTo(a + 12, -26); c.lineTo(a + 14, -12); c.quadraticCurveTo(a + 7, -4, a, -12); c.closePath(); }, { d: 3 }); box(-10, 13, 20, 8, 3, CREAM, 3); circ(24, -4, 5, '#ffd271', 3.5); }
  if (p === 'maple') { vol('#7a4a30', 4, pPoly([[-4,2],[4,2],[6,26],[-6,26]]), { d: 2 }); const B = [[-14,0,14],[14,0,14],[0,-16,16],[0,2,12]]; B.forEach(q => circ(q[0], q[1], q[2] + 2.5, INK)); B.forEach((q, i) => circ(q[0], q[1], q[2], ['#ea6a36','#d9502e','#f58a45','#e5622f'][i])); arc(0, -16, 11, 3.6, 5, '#ffc07a', 3); [[-10,3],[9,-4],[2,-14],[15,5]].forEach(q => star(q[0], q[1], 3.4, '#ffd08a')); [[-19,24],[18,26]].forEach(q => ell(q[0], q[1], 4, 2.4, '#ef7a3c', 2.4, .4)); }
  if (p === 'pine') { vol('#7a4a30', 4, pBox(-4, 16, 8, 11, 2), { d: 2 }); [[24,19,-8],[19,4,-20],[14,-11,-33]].forEach((q, i) => { vol(['#3a8272','#439080','#4b9c8a'][i], 4.5, c => { c.moveTo(0, q[2]); c.lineTo(q[0], q[1]); c.quadraticCurveTo(q[0] / 2, q[1] + 5, 0, q[1]); c.quadraticCurveTo(-q[0] / 2, q[1] + 5, -q[0], q[1]); c.closePath(); }, { d: 4 }); shape('#fff', 0, c => { const h = q[1] - q[2], a = q[0] * .42; c.moveTo(0, q[2]); c.lineTo(a, q[2] + h * .42); c.quadraticCurveTo(a * .4, q[2] + h * .32, 0, q[2] + h * .5); c.quadraticCurveTo(-a * .5, q[2] + h * .3, -a, q[2] + h * .42); c.closePath(); }); }); star(0, -35, 5, BUTTER, 3); }
  if (p === 'tulip') { [[-13, 4, '#ff9d3c', .8], [13, 2, '#a884ec', .8], [0, -10, JAM, 1.1]].forEach(q => { line([[q[0], 26], [q[0], q[1]]], INK, 7); line([[q[0], 26], [q[0], q[1]]], STEM, 3.4); leaf(q[0], 25, 18, 5, q[0] < 0 ? -2.3 : -.8, LEAF); at(q[0], q[1], q[3], () => vol(q[2], 4.5, k => { k.moveTo(-11, -14); k.lineTo(-5, -7); k.lineTo(0, -16); k.lineTo(5, -7); k.lineTo(11, -14); k.quadraticCurveTo(14, 8, 0, 9); k.quadraticCurveTo(-14, 8, -11, -14); }, { d: 4 })); }); }
  if (p === 'stalk') [[-13, -16, '#8cc65a'], [12, -24, '#7ab54e'], [0, -36, '#a5d468']].forEach(q => { vol(q[2], 4, pBox(q[0] - 5, q[1], 10, 27 - q[1], 3), { d: 3 }); for (let y = q[1] + 14; y < 20; y += 15) line([[q[0] - 5, y], [q[0] + 5, y]], INK, 2.6); leaf(q[0] + 3, q[1] + 6, 16, 5, -.5, LEAF, 0); leaf(q[0] - 3, q[1] + 12, 14, 5, Math.PI + .5, LEAF2, 0); });
  if (p === 'shell') { vol('#ffc2b0', 5, k => { k.moveTo(-7, 25); k.lineTo(7, 25); k.lineTo(9, 18); k.quadraticCurveTo(28, 8, 23, -8); k.quadraticCurveTo(16, -22, 0, -22); k.quadraticCurveTo(-16, -22, -23, -8); k.quadraticCurveTo(-28, 8, -9, 18); k.closePath(); }, { d: 5, in() { [-18, -9, 0, 9, 18].forEach(a => line([[0, 22], [a * 1.2, -20]], '#e8907c', 2.4)); } }); star(22, 21, 8, '#ff9d6a', 3.4); circ(-23, 22, 4, '#fff', 3); }
  if (p === 'shroom') [[-13, 6, .62, '#7fd9e8'], [14, 4, .7, '#b79bf2'], [0, -6, 1, '#ff8fa8']].forEach(q => at(q[0], q[1], q[2], () => { circ(0, -6, 27, 'rgba(180,230,255,.14)'); vol('#fff3dc', 5, k => { k.moveTo(-7, -4); k.lineTo(7, -4); k.quadraticCurveTo(7, 14, 11, 26 - q[1] * .6); k.lineTo(-11, 26 - q[1] * .6); k.quadraticCurveTo(-7, 14, -7, -4); }, { d: 3 }); vol(q[3], 5, k => { k.moveTo(-23, -2); k.bezierCurveTo(-22, -32, 22, -32, 23, -2); k.quadraticCurveTo(0, 5, -23, -2); }, { d: 5 }); [[-10, -12, 4], [4, -17, 4.5], [13, -7, 3]].forEach(c => circ(c[0], c[1], c[2], '#fff')); }));
  if (p === 'lavrow') [-15, -5, 5, 15].forEach((x, i) => { const h = i % 3 ? -22 : -12; line([[x, 26], [x, h]], INK, 6); line([[x, 26], [x, h]], STEM, 3); for (let j = 0; j < 5; j++) circ(x + (j % 2 ? 2.5 : -2.5), h + j * 6, 6, INK); for (let j = 0; j < 5; j++) circ(x + (j % 2 ? 2.5 : -2.5), h + j * 6, 4.4, j % 2 ? '#b39af5' : '#9176e0'); });
  if (p === 'pad') { vol('#7fcf7a', 5, k => { k.moveTo(0, 12); k.lineTo(24, 3); k.bezierCurveTo(34, 18, 16, 27, 0, 27); k.bezierCurveTo(-38, 27, -36, -2, 0, 0); k.quadraticCurveTo(12, -1, 18, 0); k.closePath(); }, { d: 4 }); [[-9, 3, -.7], [9, 3, .7], [-5, 0, -.3], [5, 0, .3], [0, -1, 0]].forEach(q => { ctx.save(); ctx.translate(q[0] - 3, q[1] + 6); ctx.rotate(q[2]); vol('#ffb3d0', 3.6, k => { k.moveTo(0, -20); k.quadraticCurveTo(9, -6, 0, 5); k.quadraticCurveTo(-9, -6, 0, -20); }, { d: 2 }); ctx.restore(); }); }
  if (p === 'sakura') { vol('#8a5a4a', 4, pPoly([[-4,2],[4,2],[6,26],[-6,26]]), { d: 2 }); const B = [[-14,0,14],[14,0,14],[0,-16,16],[0,2,12]]; B.forEach(q => circ(q[0], q[1], q[2] + 2.5, INK)); B.forEach((q, i) => circ(q[0], q[1], q[2], ['#ffb8d2','#f79fc0','#ffcfe0','#ffc2d8'][i])); arc(0, -16, 11, 3.6, 5, '#fff', 3); flower(-10, 1, .6, '#fff'); flower(9, -5, .6, '#fff'); flower(-1, -15, .6, '#fff'); [[-19,24],[18,26],[8,29]].forEach(q => ell(q[0], q[1], 3, 2, '#ffb8d2', 2, .4)); }
  if (p === 'cactus') { vol('#6fb86a', 4.5, pBox(-24, -4, 12, 18, 6), { d: 3 }); vol('#6fb86a', 4.5, pBox(12, -12, 12, 20, 6), { d: 3 }); line([[-18, 11], [18, 11]], INK, 11); line([[-18, 10], [18, 6]], '#6fb86a', 7); vol('#7cc974', 5, pBox(-11, -28, 22, 54, 11), { d: 5 }); [[-4, -14], [4, -6], [-4, 4], [4, 14], [-3, 18]].forEach(q => line([[q[0] - 2, q[1]], [q[0] + 2, q[1]]], '#fff', 1.8)); flower(0, -30, 1, '#ff8fb5'); }
  if (p === 'cloud') { const B = [[-15, 10, 12], [15, 10, 12], [-5, 0, 14], [9, 1, 12], [0, 13, 12]]; B.forEach(q => circ(q[0], q[1], q[2] + 2.5, INK)); B.forEach((q, i) => circ(q[0], q[1], q[2], i < 2 ? '#dfeaff' : '#fff')); face(0, 7, .8, 'zz'); star(18, -17, 7, BUTTER, 3); }
  if (p === 'moon') { circ(0, -4, 31, 'rgba(255,233,150,.2)'); vol('#ffe07a', 5, k => { k.arc(0, -4, 22, .75, 5.2); k.bezierCurveTo(-8, -18, -8, 8, 16, 11); k.closePath(); }, { d: 5 }); face(-10, -2, .5, 'zz'); star(14, -10, 8, '#fff', 3); star(5, 22, 5, BUTTER, 3); }
  ctx.restore();
}
// 殭屍方的夢境門
function drawPortal(x, y, t, on) {
  at(x, y, on ? 1.12 : 1, () => {
    ell(0, 34, 26, 6, 'rgba(45,27,61,.25)'); if (on) ell(0, -2, 34, 45, 'rgba(255,224,138,.35)'); vol('#8a6fd0', 5, pEll(0, -2, 25, 37), { d: 5 }); [[-19,-26],[19,-26],[-24,6],[24,6],[0,-39]].forEach((p, i) => star(p[0], p[1], i === 4 ? 7 : 4.6, BUTTER, 3)); ell(0, -2, 18, 30, '#2a1b52', 4);
    ctx.save(); ctx.beginPath(); ctx.ellipse(0, -2, 18, 30, 0, 0, TAU); ctx.clip(); for (let i = 0; i < 4; i++) { ctx.save(); ctx.translate(0, -2); ctx.scale(1, 1.6); ctx.rotate(-t * 1.3 + i * TAU / 4); for (let j = 0; j < 7; j++) { ctx.globalAlpha = .75 - j * .09; circ(3 + j * 2.7, j * 2.2, 3.4 - j * .2, i % 2 ? '#ff9ad0' : '#8fb4ff'); } ctx.restore(); } ctx.globalAlpha = 1; circ(0, -2, 5, '#fff6d0'); ctx.restore();
  });
}
function drawRoad(pts, th, w) { line(pts, INK, w + 12); line(pts, th.edge, w + 7); line(pts, th.road, w); line(pts, 'rgba(255,255,255,.16)', w - 14); }
// 終點的老果樹：果子被吃掉會變少
const FRUITS = [[-24, -12], [22, -14], [-8, -34], [12, -36], [-27, -27], [27, -28], [0, -47], [-14, -48], [14, -22], [-13, -21]];
function drawTree(x, y, f, t) {
  ctx.save(); ctx.translate(x, y); ell(0, 31, 34, 8, 'rgba(45,27,61,.25)'); const bad = f < .5, w = Math.sin((t || 0) * 1.6) * 1.2;
  vol('#a8703f', 5, k => { k.moveTo(-13, -12); k.lineTo(13, -12); k.quadraticCurveTo(12, 14, 26, 29); k.quadraticCurveTo(14, 26, 8, 31); k.quadraticCurveTo(0, 26, -8, 31); k.quadraticCurveTo(-14, 26, -26, 29); k.quadraticCurveTo(-12, 14, -13, -12); }, { d: 5 });
  ctx.translate(w, 0); const B = [[-22, -20, 16], [22, -20, 16], [-14, -38, 17], [14, -38, 17], [0, -24, 18]]; B.forEach(q => circ(q[0], q[1], q[2] + 2.7, INK)); B.forEach((q, i) => circ(q[0], q[1], q[2], ['#4fa353', '#459650', '#7cc96a', '#69ba5e', '#5fb35a'][i])); arc(-14, -38, 12, 3.4, 4.8, '#b5ea9a', 3.4); arc(14, -38, 12, 4.4, 5.5, '#a5e08c', 3);
  const n = f > 0 ? Math.max(1, Math.round(f * 10)) : 0; FRUITS.slice(0, n).forEach(p => fruit(p[0], p[1], .82)); ctx.translate(-w, 0); face(0, 8, .85, bad); if (bad) { dew(18, 2, .4); } ctx.restore();
}

// 對戰場上每排都有果樹和夢境門，先畫好存起來
const TR_L = TAU / 1.6, PO_L = Math.PI / 1.3;
function fastTree(f, t) { const n = f > 0 ? Math.max(1, Math.round(f * 10)) : 0, b = f < .5, i = Math.floor(t / TR_L * 12) % 12; sprite('tree' + n + (b ? 'b' : '') + i, [-50, -64, 100, 110], K, () => drawTree(0, 0, f, i / 12 * TR_L)); }
function fastPortal(x, y, t, on) { const i = Math.floor(t / PO_L * 16) % 16; ctx.save(); ctx.translate(x, y); sprite('po' + (on ? 1 : 0) + i, [-44, -58, 88, 108], K, () => drawPortal(0, 0, i / 16 * PO_L, on)); ctx.restore(); }

// 定位圖示：攻擊＝劍、控制＝雪花、防守＝盾、突破＝向上箭頭、輔助＝加號、頭目＝皇冠
function roleIcon(r, x, y, s) {
  at(x, y, s, () => {
    circ(0, 0, 11, ROLES[r][1], 3.4); const L = (p, w) => line(p, INK, w || 2.8);
    if (r === 'atk' || r === 'zatk') { L([[-5, 5], [5, -5]], 3.4); L([[-6, 0], [0, 6]]); }
    else if (r === 'ctrl') [0, 1, 2].forEach(i => { const c = Math.cos(i * Math.PI / 3) * 6.5, d = Math.sin(i * Math.PI / 3) * 6.5; L([[-c, -d], [c, d]], 2.5); });
    else if (r === 'def' || r === 'zdef') poly([[-5.5, -5.5], [5.5, -5.5], [5.5, 1], [0, 7], [-5.5, 1]], INK);
    else if (r === 'zjmp') { L([[-5, 0], [0, -5.5], [5, 0]]); L([[0, -5], [0, 6]]); }
    else if (r === 'zbig') poly([[-6.5, 5], [-6.5, -4], [-3, 0], [0, -6], [3, 0], [6.5, -4], [6.5, 5]], INK);
    else { L([[-5.5, 0], [5.5, 0]], 3.4); L([[0, -5.5], [0, 5.5]], 3.4); }
  });
}
