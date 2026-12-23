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
// 立體貼紙：外框＋底色＋右下陰影＋左上亮邊，全部用同一條路徑裁出來
function vol(c, lw, fn, o) {
  o = o || {}; shape(c, lw, fn); const d = o.d || 5;
  ctx.save(); ctx.beginPath(); fn(ctx); ctx.clip();
  const cut = (dx, dy, col) => { ctx.save(); ctx.beginPath(); ctx.rect(-300, -300, 600, 600); ctx.translate(dx, dy); fn(ctx); ctx.fillStyle = col; ctx.fill('evenodd'); ctx.restore(); };
  if (o.in) o.in();
  cut(-d, -d, o.sh || 'rgba(70,20,80,.17)'); cut(d * .5, d * .5, 'rgba(255,255,255,.5)'); ctx.restore();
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
function face(x, y, s, mood) {
  if (mood === 'zz') { arc(x - 7 * s, y, 3 * s, .2, Math.PI - .2, INK, 2 * s); arc(x + 7 * s, y, 3 * s, .2, Math.PI - .2, INK, 2 * s); }
  else [-7, 7].forEach(d => { ell(x + d * s, y, 3.1 * s, 4 * s, INK); circ(x + (d - 1) * s, y - 1.5 * s, 1.35 * s, '#fff'); circ(x + (d + 1.1) * s, y + 1.6 * s, .7 * s, 'rgba(255,255,255,.8)'); });
  ell(x - 12.5 * s, y + 5 * s, 3.3 * s, 2.2 * s, 'rgba(239,91,107,.5)'); ell(x + 12.5 * s, y + 5 * s, 3.3 * s, 2.2 * s, 'rgba(239,91,107,.5)');
  if (mood && mood !== 'zz') { ell(x, y + 5.6 * s, 3 * s, 3.6 * s, '#8c2f45'); ell(x, y + 7.4 * s, 1.9 * s, 1.5 * s, '#f58a9a'); } else arc(x, y + 3.2 * s, 3.2 * s, .25, Math.PI - .25, INK, 1.9 * s);
}
// 口味圖示
function flavorIcon(f, x, y, s) {
  at(x, y, s, () => {
    if (f === 'sweet') { poly([[-7,0],[-13,-5],[-13,5]], '#ffc2d6', 3); poly([[7,0],[13,-5],[13,5]], '#ffc2d6', 3); vol('#f07ba0', 3, pCirc(0, 0, 7), { d: 3 }); arc(0, 0, 3.4, 0, 4, '#fff', 1.8); }
    if (f === 'cold') { vol('#8fd6f5', 3, pBox(-9, -9, 18, 18, 5), { d: 3 }); for (let i = 0; i < 3; i++) { const a = i * Math.PI / 3; line([[Math.cos(a) * 5.5, Math.sin(a) * 5.5], [-Math.cos(a) * 5.5, -Math.sin(a) * 5.5]], '#fff', 2); } }
    if (f === 'salty') { ctx.rotate(.3); vol('#fff', 3, pPoly([[-6,-4],[6,-4],[8,10],[-8,10]]), { d: 3 }); vol('#e09a2c', 3, k => { k.moveTo(-6, -4); k.quadraticCurveTo(0, -15, 6, -4); k.closePath(); }, { d: 2 }); [-2, 2].forEach(a => circ(a, -7, .9, INK)); }
    if (f === 'sour') { ctx.rotate(-.5); vol('#ffe14a', 3, k => { k.moveTo(-12, 0); k.quadraticCurveTo(-7, -9, 0, -8); k.quadraticCurveTo(7, -9, 12, 0); k.quadraticCurveTo(7, 9, 0, 8); k.quadraticCurveTo(-7, 9, -12, 0); }, { d: 3 }); shine(-3, -3, 3, 1.4, -.3); }
  });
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

const T_LOOP = TAU / 2.6, F_LOOP = TAU / 3.5;
// ---------- 甜點夥伴（1～3 級外觀會進化） ----------
function rawTower(k, o) {
  o = o || {}; const t = o.t || 0, lv = o.lv || 0, L = o.look || lv || 1, m = o.rec > 0, gold = '#ffc94a';
  ctx.save(); ell(0, 26, 25, 6, 'rgba(45,27,61,.24)');
  if (L > 2) { ctx.globalAlpha = .28 + Math.sin(t * 2.6) * .08; circ(0, 0, 35, '#ffe89a'); ctx.globalAlpha = 1; }
  if (k === 'pudding') {
    vol(L > 2 ? gold : '#fff', 4, pEll(0, 23, 29, 6.5), { d: 3 });
    vol('#ffd76b', 5, c => { c.moveTo(-15, -15); c.lineTo(15, -15); c.quadraticCurveTo(18, -14, 19, -10); c.lineTo(24, 17); c.quadraticCurveTo(24, 22, 19, 22); c.lineTo(-19, 22); c.quadraticCurveTo(-24, 22, -24, 17); c.lineTo(-19, -10); c.quadraticCurveTo(-18, -14, -15, -15); }, { d: 6, in() {
      shape('#8e4420', 0, c => { c.moveTo(-26, -20); c.lineTo(26, -20); c.lineTo(24, 0); c.quadraticCurveTo(18, 8, 14, -1); c.quadraticCurveTo(10, -6, 6, 1); c.quadraticCurveTo(0, 12, -5, 1); c.quadraticCurveTo(-9, -5, -13, 0); c.quadraticCurveTo(-18, 5, -24, -3); }); ctx.fillStyle = '#f2b94a'; ctx.fillRect(-26, 17, 52, 6); } });
    vol('#b5602f', 4, pEll(0, -14, 17, 5.5), { d: 2 }); shine(-7, -15.5, 5, 1.5); shine(-17, 2, 1.8, 5, .2);
    if (L > 1) { cream(-9, -17, .75); cream(9, -17, .75); } if (L > 2) { berry(-22, 19, .75); berry(22, 19, .75); }
    circ(0, -21, 5.5, INK); vol(JAM, 3, pCirc(0, -21, 5), { d: 2 }); ctx.beginPath(); ctx.moveTo(0, -26); ctx.quadraticCurveTo(2, -33, 8, -34); ctx.strokeStyle = INK; ctx.lineWidth = 2.4; ctx.stroke(); face(0, 10, 1, m);
  } else if (k === 'jar') {
    vol('#d3ecfb', 5, pBox(-21, -14, 42, 39, 13), { d: 5, in() { ctx.fillStyle = '#fff'; ctx.beginPath(); ctx.moveTo(-24, 1); ctx.quadraticCurveTo(-10, -5, 0, 0); ctx.quadraticCurveTo(12, 5, 24, -2); ctx.lineTo(24, 30); ctx.lineTo(-24, 30); ctx.fill(); [[-15,19],[-5,21],[9,20],[16,15],[2,1]].forEach(p => ctx.strokeRect && poly([[p[0]-2,p[1]],[p[0],p[1]-2],[p[0]+2,p[1]],[p[0],p[1]+2]], '#cfe0f0')); } });
    shine(-14, -4, 2, 6, .1); vol(L > 2 ? gold : MINT, 4, pBox(-18, -23, 36, 11, 5), { d: 3 }); [-10, -3, 4, 11].forEach(a => line([[a, -20], [a, -15]], 'rgba(45,27,61,.25)', 2)); vol(L > 2 ? gold : MINT, 3.5, pCirc(0, -26, 4.5), { d: 2 });
    face(0, 10, .9, m); arc(-6.3, 10, 6.4, 0, TAU, '#8a5136', 2); arc(6.3, 10, 6.4, 0, TAU, '#8a5136', 2);
    if (L > 1) { poly([[0,-9],[-11,-15],[-11,-3]], JAM, 3.5); poly([[0,-9],[11,-15],[11,-3]], JAM, 3.5); circ(0, -9, 3.4, '#ffb3bd', 3); }
    for (let i = 0; i < L; i++) at(18 - i * 18, -35 + Math.sin(t * 2.6 + i * 2) * 2, .42, () => ICON.sugar(1));
  } else if (k === 'ice') {
    vol('#eab063', 5, pPoly([[-16,3],[16,3],[0,30]]), { d: 5, in() { for (let i = -3; i < 6; i++) { line([[i * 8 - 16, 0], [i * 8 + 10, 34]], '#c17f35', 1.8); line([[i * 8 + 16, 0], [i * 8 - 10, 34]], '#c17f35', 1.8); } } });
    if (L > 2) { line([[17,-14],[27,-38]], INK, 9); line([[17,-14],[27,-38]], '#c17f35', 5); }
    const scoop = (a, b, c) => vol(c, 5, q => { q.arc(a, b, 13, Math.PI * .95, TAU + .15); q.quadraticCurveTo(a + 13, b + 11, a + 7, b + 7); q.quadraticCurveTo(a + 3, b + 13, a - 1, b + 8); q.quadraticCurveTo(a - 6, b + 13, a - 9, b + 7); q.quadraticCurveTo(a - 14, b + 8, a - 13, b); }, { d: 4 });
    scoop(11, -6, '#f7a8c4'); scoop(-11, -5, '#8fd6f5'); shine(-17, -12, 2.4, 3.6, .6); shine(5, -13, 2.4, 3.6, .6);
    if (L > 1) { vol('#fff3c4', 4, pCirc(0, -21, 10), { d: 3 }); [['#ef5b6b',-5,-24],['#5fcfae',2,-27],['#a884ec',6,-21],['#ff9d3c',-2,-17]].forEach(p => line([[p[1], p[2]], [p[1] + 2.5, p[2] + 1.5]], p[0], 2.4)); }
    if (L > 2) { circ(0, -32, 5, INK); circ(0, -32, 3.6, JAM); } face(-11, -4, .62, m); face(11, -5, .62, m);
  } else if (k === 'popcorn') {
    const j = m ? 4 : 0, P = [[-15,-13,.95],[15,-13,.95],[0,-18,1.1],[-8,-24,.9],[9,-25,.9]]; if (L > 1) P.push([0, -33, .9], [-17, -25, .7]); if (L > 2) P.push([18, -27, .75], [8, -38, .7]);
    P.slice().reverse().forEach((p, i) => kernel(p[0], p[1] - j * (i % 2 + .5), p[2], i * 1.3)); const c = L > 2 ? '#f2a81d' : JAM;
    vol('#fff', 5, c2 => { c2.moveTo(-22, -9); for (let i = 0; i < 6; i++) c2.quadraticCurveTo(-22 + i * 7.33 + 3.7, -14, -22 + (i + 1) * 7.33, -9); c2.lineTo(17, 23); c2.quadraticCurveTo(16, 26, 13, 26); c2.lineTo(-13, 26); c2.quadraticCurveTo(-16, 26, -17, 23); c2.closePath(); }, { d: 5, in() { [[-22,-13,-17,-11.5],[-6.5,6.5,-5,5],[13,22,11.5,17]].forEach((q, i) => poly([[q[0], -16], [q[1], -16], [q[3], 28], [q[2], 28]], c)); } });
    circ(0, 8, 13.5, INK); circ(0, 8, 12, '#fff7e2'); face(0, 6, .8, m); kernel(-24, 23, .45, 1); if (L > 1) kernel(25, 24, .42, 2);
  } else if (k === 'cotton') {
    vol('#fff4dc', 4, pPoly([[-6,4],[6,4],[1.5,30],[-1.5,30]]), { d: 3 }); line([[-3.5,12],[3,16]], JAM, 2.5); line([[-2.5,19],[2,22]], JAM, 2.5);
    const w = Math.sin(t * 2.6) * 1.6, big = 1 + (L - 1) * .06, B = [[-16,-2,11],[16,-2,11],[-13,-16,12],[13,-16,12],[0,-24,12],[0,-6,15]];
    at(w, -4, big, () => { B.forEach(p => circ(p[0], p[1], p[2] + 2.5, INK)); B.forEach((p, i) => circ(p[0], p[1], p[2], ['#f9b8dc','#c3d3ff','#fbc9e4','#d4deff','#f9b8dc','#fcd6ea'][i])); ctx.globalAlpha = .55; [[-13,-20,5],[0,-28,5],[12,-20,5]].forEach(p => arc(p[0], p[1] + 2, p[2], 3.5, 5.2, '#fff', 3)); arc(-14, 0, 6, .8, 2.3, '#d684b4', 2.5); arc(14, 0, 6, .8, 2.3, '#8d9fd8', 2.5); ctx.globalAlpha = 1; face(0, -5, .95, m); });
    if (L > 1) { star(-20, -24, 5.5, gold, 3); star(21, -20, 4.5, gold, 3); } if (L > 2) { arc(0, -14, 31, 3.7, 5.7, '#ff9d3c', 3); arc(0, -14, 34, 3.7, 5.7, gold, 3); star(0, -45, 6, gold, 3); }
  } else if (k === 'mochi') {
    if (L > 2) vol(gold, 4, pBox(-25, 17, 50, 11, 5), { d: 3 }); else { vol('#5fa85a', 4, c => { c.moveTo(-30, 21); c.quadraticCurveTo(-12, 10, 0, 17); c.quadraticCurveTo(14, 10, 30, 21); c.quadraticCurveTo(10, 32, -30, 21); }, { d: 3 }); line([[-22,21],[20,21]], '#458a45', 1.8); }
    vol('#c3e39d', 4, pEll(-17, 13, 10, 8.5), { d: 3 }); vol('#f7b8c8', 4, pEll(17, 13, 10, 8.5), { d: 3 }); shine(-20, 9, 2.6, 1.5, -.3); shine(13, 9, 2.6, 1.5, -.3);
    vol('#fffaf4', 5, c => { c.moveTo(-24, 6); c.bezierCurveTo(-26, -26, 26, -26, 24, 6); c.bezierCurveTo(22, 22, -22, 22, -24, 6); }, { d: 6 }); shine(-13, -9, 4.5, 2.6, -.6);
    ell(0, -18, 12, 6, INK); ell(0, -19, 9.5, 4, '#7a3f52'); [[-4,-20],[3,-18],[1,-21]].forEach(p => ell(p[0], p[1], 2.4, 1.6, '#a35a70')); if (m) circ(0, -24, 5, '#fff', 3); face(0, 1, 1.05, m);
    if (L > 1) flower(16, -13, 1, '#ffc2d6'); if (L > 2) { flower(-17, -12, .9, '#fff'); flower(23, -5, .7, '#ffc2d6'); }
  } else if (k === 'soda') {
    line([[5,-8],[13,-35],[22,-37]], INK, 9); line([[5,-8],[13,-35],[22,-37]], '#fff', 5); [[7,-15],[10,-24],[13,-33]].forEach(p => line([p, [p[0] + 1, p[1] - 4]], JAM, 5));
    vol('#eef6cf', 5, c => { c.moveTo(-19, -17); c.lineTo(19, -17); c.lineTo(15, 21); c.quadraticCurveTo(15, 26, 10, 26); c.lineTo(-10, 26); c.quadraticCurveTo(-15, 26, -15, 21); c.closePath(); }, { d: 5, in() {
      const g = ctx.createLinearGradient(0, -8, 0, 26); g.addColorStop(0, '#f1ee74'); g.addColorStop(1, L > 2 ? '#ff9f7a' : '#b9d94a'); ctx.fillStyle = g; ctx.beginPath(); ctx.moveTo(-24, -7); for (let i = -24; i <= 24; i += 6) ctx.lineTo(i, -7 + Math.sin(i * .3 + t * 5.2) * 1.5); ctx.lineTo(24, 30); ctx.lineTo(-24, 30); ctx.fill();
      [[-9,-3,.2],[9,-2,-.3]].forEach(p => { ctx.save(); ctx.translate(p[0], p[1]); ctx.rotate(p[2]); box(-5, -5, 10, 10, 3, 'rgba(255,255,255,.65)'); ctx.restore(); }); for (let i = 0; i < 5; i++) circ(-11 + i * 5.5, 24 - ((t * 30 / T_LOOP + i * 11) % 30), 1.4 + i % 2 * .8, 'rgba(255,255,255,.9)'); } });
    shine(-13, 4, 1.8, 7, .1); at(-18, -18, 1, () => { vol('#ffe14a', 4, pCirc(0, 0, 11), { d: 3 }); circ(0, 0, 8, '#fffbd6'); for (let i = 0; i < 6; i++) { const a = i * TAU / 6; ell(Math.cos(a) * 4.2, Math.sin(a) * 4.2, 2.8, 1.6, '#ffd92e', 0, a); } });
    if (L > 1) { shape('#6cb548', 3, c => { c.moveTo(0, -17); c.quadraticCurveTo(-6, -28, 2, -31); c.quadraticCurveTo(6, -24, 0, -17); }); circ(8, -20, 4.6, JAM, 3); } if (L > 2) { at(-3, -33, 1, () => { line([[0,14],[0,0]], INK, 3); vol('#a884ec', 3.5, c => { c.moveTo(-15, 1); c.quadraticCurveTo(0, -18, 15, 1); c.quadraticCurveTo(7, -3, 5, 1); c.quadraticCurveTo(0, -3, -5, 1); c.quadraticCurveTo(-8, -3, -15, 1); }, { d: 3 }); }); } face(0, 11, .85, m);
  } else if (k === 'candle') {
    const N = [[0,-9]]; if (L > 1) N.push([-11,-7], [11,-7]); vol(L > 2 ? gold : '#fff', 4, pEll(0, 24, 29, 6), { d: 3 });
    N.forEach((p, i) => { const f = Math.sin(t * 10.4 + i * 2) * 1.5; circ(p[0], p[1] - 22, 11 + Math.sin(t * 5.2 + i) * 2, 'rgba(255,214,100,.32)'); vol([SKY, MINT, GRAPE][i], 3.5, pBox(p[0] - 3.5, p[1] - 14, 7, 18, 2), { d: 2 }); line([[p[0] - 3, p[1] - 5], [p[0] + 3, p[1] - 8]], '#fff', 2); shape('#ff9d3c', 3, c => { c.moveTo(p[0], p[1] - 31 - f); c.quadraticCurveTo(p[0] + 8, p[1] - 19, p[0], p[1] - 16); c.quadraticCurveTo(p[0] - 8, p[1] - 19, p[0], p[1] - 31 - f); }); ell(p[0], p[1] - 20, 2, 3.4, '#fff3b0'); });
    vol('#ffd3df', 4, pBox(-17, -9, 34, 14, 6), { d: 3 }); vol('#8a5136', 5, pBox(-24, 1, 48, 24, 7), { d: 5, in() { shape('#fff', 0, c => { c.moveTo(-26, -2); c.lineTo(26, -2); c.lineTo(26, 7); c.quadraticCurveTo(20, 15, 14, 7); c.quadraticCurveTo(7, 14, 0, 6); c.quadraticCurveTo(-7, 14, -14, 7); c.quadraticCurveTo(-20, 15, -26, 7); }); } });
    [[-20,3],[20,3]].forEach(p => star(p[0], p[1], 4, gold, 2.4)); if (L > 2) { berry(-15, -10, .6); berry(15, -10, .6); } face(0, 15, .85, m);
  }
  if (L > 2) for (let i = 0; i < 3; i++) { const q = (t / T_LOOP + i / 3) % 1; ctx.globalAlpha = Math.sin(q * Math.PI); star(-24 + i * 24, 8 - q * 44, 3, '#fffbe0'); } ctx.globalAlpha = 1; ctx.restore();
}

// ---------- 夢遊殭屍 ----------
const PAT = {
  stripe(c) { [-12, -5, 2, 9].forEach(x => { ctx.fillStyle = c; ctx.fillRect(x, -4, 3.4, 32); }); },
  dot(c) { [[-9,5],[1,5],[10,5],[-4,12],[6,12],[-9,19],[1,19],[11,19]].forEach(p => circ(p[0], p[1], 1.8, c)); },
  star(c) { [[-8,7],[7,6],[0,15],[-10,19],[10,18]].forEach(p => star(p[0], p[1], 3.2, c)); },
  check(c) { for (let i = 0; i < 5; i++) for (let j = 0; j < 5; j++) if ((i + j) % 2) { ctx.fillStyle = c; ctx.fillRect(-16 + i * 6.5, -1 + j * 6, 6.5, 6); } }
};
function nightcap(c, st, x, y, s) { at(x || 0, y || 0, s || 1, () => { vol(c, 4, k => { k.moveTo(-17, -20); k.bezierCurveTo(-16, -44, -22, -46, -30, -33 + st * 2); k.bezierCurveTo(-32, -58, 10, -56, 17, -20); k.closePath(); }, { d: 5, in() { [[-8,-34],[6,-38],[9,-27]].forEach(p => star(p[0], p[1], 3, 'rgba(255,255,255,.75)')); } }); vol('#fff', 4, pBox(-20, -24, 40, 9, 4.5), { d: 3 }); vol('#fff', 3.5, pCirc(-30, -31 + st * 2, 5.5), { d: 2.5 }); }); }
function sleeper(t, o) {
  const sk = o.skin || '#bdb8ee', st = Math.sin(t * 7), dark = 'rgba(70,40,110,.35)';
  if (!o.noFeet) [[-7 + st * 3, 1], [7 - st * 3, 0]].forEach(p => { vol(sk, 4, pEll(p[0] + 1, 26, 8, 4.6), { d: 2.5 }); if (!o.shoe) [3, 6].forEach(a => arc(p[0] + a, 26, 1.8, -1.2, .9, dark, 1.4)); });
  vol(sk, 4, pEll(15, 10 - st, 10, 4.2, .25), { d: 2 }); // 後手
  if (o.belly) vol(o.pj, 5, pEll(0, 11, 20, 16), { d: 5, in: () => PAT[o.pat](o.pc) }); else vol(o.pj, 5, c => { c.moveTo(-10, -2); c.lineTo(10, -2); c.quadraticCurveTo(15, 10, 16, 23); c.quadraticCurveTo(8, 27, 0, 24); c.quadraticCurveTo(-8, 27, -16, 23); c.quadraticCurveTo(-15, 10, -10, -2); }, { d: 4, in: () => PAT[o.pat](o.pc) });
  if (!o.bare) { [9, 16].forEach(a => circ(6, a, 1.7, '#fff', 1.8)); poly([[-1,-1],[9,-1],[5,6]], '#fff', 2.6); }
  // 前手：袖子＋小手
  vol(o.pj, 4, pEll(9, 7 + st, 8, 5.4, .1), { d: 2.5 }); vol(sk, 4, k => { k.ellipse(20, 7 + st, 7, 4.4, 0, 0, TAU); }, { d: 2 }); [5, 8.5].forEach(a => line([[24, a + st - .5], [26, a + st - .5]], dark, 1.4));
  // 頭：耳朵、頭髮、眼皮、縫線
  vol(sk, 4, pEll(-15, -9, 4.5, 6), { d: 2 }); vol(sk, 5, k => { k.moveTo(-17, -12); k.bezierCurveTo(-17, -33, 18, -33, 18, -12); k.bezierCurveTo(18, 5, -16, 6, -17, -12); }, { d: 5 });
  if (!o.cap && !o.noHair) { [[-4,-26,-.5],[2,-28,0],[8,-26,.5]].forEach(p => ell(p[0], p[1], 2.6, 6.5, '#5b4a86', 3, p[2])); }
  [[0, 5], [12, 4.2]].forEach(e => { ell(e[0], -11, e[1], e[1] + .3, '#a39ad9'); arc(e[0], -11, e[1], .1, Math.PI - .1, INK, 2.4); [-.5, .5].forEach(a => line([[e[0] + a * e[1] * 1.3, -7], [e[0] + a * e[1] * 1.8, -4.6]], INK, 1.6)); });
  if (o.sk2) { ctx.globalAlpha = 1; } ell(-7, -4, 3.6, 2.3, 'rgba(239,91,107,.42)'); ell(8, -1.5, 4.2, 2.8 + st * .7, '#6d3355'); ctx.fillStyle = '#fff'; ctx.fillRect(9, -4 - st * .4, 2.6, 2.6);
  shape('#bfe6ff', 1.6, k => { k.moveTo(5.5, 0); k.quadraticCurveTo(9.5, 7 + st, 6, 8 + st); k.quadraticCurveTo(2.5, 7 + st, 5.5, 0); }); line([[-13,-18],[-7,-20]], dark, 1.6); [-12, -10, -8].forEach((a, i) => line([[a, -21 - i * .3], [a + 1, -17.3 - i * .6]], dark, 1.4));
  if (o.cap) nightcap(o.cap, st);
}
function rawFoe(k, t) {
  ctx.save(); ell(0, 29, 20, 5, 'rgba(45,27,61,.24)'); ctx.rotate(Math.sin(t * 3.5) * .06); ctx.translate(0, -Math.abs(Math.sin(t * 7)) * 2);
  if (k === 'cap') sleeper(t, { pj: '#6aa8f0', pat: 'stripe', pc: '#d6e8ff', cap: '#4676cc' });
  else if (k === 'mini') at(0, 9, .68, () => { sleeper(t * 1.5, { pj: BUTTER, pat: 'dot', pc: '#fff', cap: '#ef5b6b' }); vol('#c58a52', 3.5, pCirc(24, 16, 6), { d: 2 }); [20, 28].forEach(a => circ(a, 10, 2.6, '#c58a52', 3)); circ(24, 17, 2.2, '#f0cda0'); });
  else if (k === 'slipper') {
    sleeper(t * 1.5, { pj: '#f7a8c4', pat: 'dot', pc: '#fff', shoe: 1, noFeet: 1, noHair: 1 }); const st = Math.sin(t * 10.5) * 4;
    [-9 + st, 8 - st].forEach(a => { [-1, 4].forEach((b, i) => { ell(a + b, 17, 2.4, 6, '#fff', 3.4, i ? .25 : -.15); ell(a + b, 17, 1, 4, '#ffb3cb', 0, i ? .25 : -.15); }); vol('#fff', 4, pEll(a + 2, 25, 9.5, 5.4), { d: 2.5 }); circ(a + 6, 24, 1, INK); circ(a + 10.5, 25.5, 1.1, JAM); });
    vol('#ffd0e0', 4, pBox(-19, -25, 38, 8, 4), { d: 2 }); [[-12,-28],[0,-32],[12,-28]].forEach(p => { vol('#f07ba0', 3.6, pBox(p[0] - 7, p[1] - 5, 14, 10, 5), { d: 2.5 }); line([[p[0] - 4, p[1] - 2], [p[0] - 4, p[1] + 2]], '#ffc2d6', 1.8); line([[p[0] + 1, p[1] - 2], [p[0] + 1, p[1] + 2]], '#ffc2d6', 1.8); });
    [0, 1, 2].forEach(i => line([[-25 - i * 4, 8 + i * 7], [-34 - i * 3, 8 + i * 7]], 'rgba(255,255,255,.7)', 2.5));
  } else if (k === 'blanket') {
    sleeper(t, { pj: '#fff', pat: 'dot', pc: '#dfe6f5', noHair: 1 }); const w = Math.sin(t * 7) * 1.5;
    vol('#4f9c8c', 5, c => { c.moveTo(-23, 28); c.bezierCurveTo(-32, 0, -28, -38, 2, -36); c.quadraticCurveTo(14, -35, 16, -24); c.bezierCurveTo(-4, -32, -14, -18, -8, 0); c.quadraticCurveTo(8, 0, 17 + w, 27); c.quadraticCurveTo(8, 31, 0, 27); c.quadraticCurveTo(-10, 32, -23, 28); }, { d: 6, in() { ctx.globalAlpha = .55; [[-34,-40],[-34,-22],[-34,-4],[-34,14]].forEach(p => line([p, [p[0] + 60, p[1] + 34]], '#7cc4b2', 2)); ctx.globalAlpha = 1; [[-17,-18],[-20,2],[-8,12],[-16,20],[4,17],[-7,-29],[8,-31]].forEach((p, i) => star(p[0], p[1], i % 2 ? 3.4 : 4.6, '#ffe9a8')); } }); circ(-1, 1, 4, INK); circ(-1, 1, 2.8, BUTTER);
  } else if (k === 'pillow') {
    sleeper(t, { pj: '#c6e08a', pat: 'check', pc: '#a9cc62', cap: '#7fb52e' }); ctx.save(); ctx.translate(23, 5); ctx.rotate(.12 + Math.sin(t * 7) * .03);
    vol('#fff', 5, c => { c.moveTo(-10, -22); c.quadraticCurveTo(0, -17, 10, -22); c.quadraticCurveTo(7, 0, 10, 22); c.quadraticCurveTo(0, 17, -10, 22); c.quadraticCurveTo(-7, 0, -10, -22); }, { d: 4, in() { [-12, -4, 4, 12].forEach(a => line([[-12, a], [12, a]], '#cfe0ff', 3)); } }); circ(0, 0, 6, INK); circ(0, 0, 4.6, '#cfe0ff'); star(0, 0, 3.4, '#fff'); ctx.restore(); vol('#bdb8ee', 3.5, pEll(16, 7, 4.5, 4), { d: 2 });
  } else if (k === 'twins') {
    const wood = (a, b, w, h) => vol('#c58a52', 4, pBox(a, b, w, h, 2.5), { d: 2 }); wood(-27, -44, 6, 72); wood(21, -44, 6, 72);
    at(0, -26, .66, () => sleeper(t + 1, { pj: BUTTER, pat: 'dot', pc: '#fff', cap: JAM, noFeet: 1 })); vol('#fff', 4, pBox(-23, -14, 46, 7, 3), { d: 2 }); wood(-27, -9, 54, 6); at(0, 11, .66, () => sleeper(t, { pj: MINT, pat: 'stripe', pc: '#c9f5e6' })); [-27, 21].forEach(a => circ(a + 3, -46, 4, '#e0a868', 3.4)); [0, 8, 16].forEach(a => line([[-30, a], [-20, a]], '#8f5a2c', 2.5));
  } else if (k === 'bubble') {
    sleeper(t, { pj: GRAPE, pat: 'star', pc: '#ffe9a8', cap: '#7450c0' }); const r = 39 + Math.sin(t * 3.5), g = ctx.createRadialGradient(-10, -18, 6, 0, -8, r); g.addColorStop(0, 'rgba(255,255,255,.05)'); g.addColorStop(.75, 'rgba(180,225,255,.22)'); g.addColorStop(1, 'rgba(255,190,240,.5)'); ctx.fillStyle = g; ctx.beginPath(); ctx.arc(0, -8, r, 0, TAU); ctx.fill();
    arc(0, -8, r, 0, TAU, INK, 3.4); arc(0, -8, r - 1.5, 0, TAU, '#dff2ff', 2.4); arc(0, -8, r - 8, 3.5, 4.4, '#fff', 5.5); circ(-29, -1, 2.6, '#fff'); arc(0, -8, r - 7, .5, 1.1, 'rgba(255,255,255,.7)', 3.5); [[34,-46,5],[42,-36,3]].forEach(p => { circ(p[0], p[1] + Math.sin(t * 3.5) * 2, p[2], 'rgba(200,235,255,.6)', 2.6); });
  } else if (k === 'clock') {
    sleeper(t, { pj: '#ff9d3c', pat: 'stripe', pc: '#ffd3a0', noHair: 1 }); const r = Math.sin(t * 24.5) * 2.2; ctx.save(); ctx.translate(1 + r, -33); ctx.rotate(r * .03); [-6, 6].forEach(a => line([[a, 8], [a * 1.5, 14]], INK, 4)); [-1, 1].forEach(a => vol(BUTTER, 3.6, c => { c.arc(a * 9, -10, 6.5, Math.PI + a * .6, TAU + a * .6); c.closePath(); }, { d: 2 })); line([[0,-12],[0,-19]], INK, 4); circ(0, -19, 3, JAM, 3);
    vol(JAM, 4.5, pCirc(0, 0, 13.5), { d: 4 }); circ(0, 0, 9.6, '#fff'); [0, 1, 2, 3].forEach(i => circ(Math.cos(i * 1.571) * 7.5, Math.sin(i * 1.571) * 7.5, 1, INK)); line([[0,-5.5],[0,0],[4,2]], INK, 2.3); ctx.restore(); [-1, 1].forEach(a => [0, 1].forEach(i => arc(1, -36, 21 + i * 5, a > 0 ? -.45 : Math.PI - .15, a > 0 ? .15 : Math.PI + .45, BUTTER, 2.6)));
  } else if (k === 'boss') {
    sleeper(t, { pj: '#8d6bd0', pat: 'star', pc: '#c3a8f5', skin: '#a9d0b8', cap: '#c9405e', belly: 1, bare: 1 });
    vol('#fff', 4, c => { c.moveTo(-10, 1); c.quadraticCurveTo(3, 6, 15, 1); c.quadraticCurveTo(18, 21, 3, 22); c.quadraticCurveTo(-12, 21, -10, 1); }, { d: 3 }); at(3, 12, .46, () => ICON.cake(1)); vol('#a9d0b8', 4, pEll(24, 9, 6, 5), { d: 2 });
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
  dream:  { bg: '#e59ab8', tile: '#ecaac5', road: '#fff4dc', edge: '#a85a7d', prop: 'candy' }
};
// ---------- 動畫圖格快取：細節多的圖只畫一次，之後直接貼 ----------
const SP = new Map(); let LIVE = false;
function sprite(key, b, q, fn) {
  let c = SP.get(key); if (!c) { c = document.createElement('canvas'); c.width = Math.ceil(b[2] * q); c.height = Math.ceil(b[3] * q); const old = ctx; ctx = c.getContext('2d'); ctx.setTransform(q, 0, 0, q, -b[0] * q, -b[1] * q); fn(); ctx = old; SP.set(key, c); }
  ctx.drawImage(c, b[0], b[1], c.width / q, c.height / q);
}
const TB = [-46, -62, 92, 102], FB = [-58, -76, 120, 118];
function drawTower(k, x, y, s, o) {
  o = o || {}; const t = o.t || 0, lv = o.lv || 0, L = o.look || lv || 1, m = o.rec > 0, r = m ? o.rec * 5 : 0, br = Math.sin(t * 2.6) * .025;
  ctx.save(); ctx.translate(x, y); ctx.scale(s, s); ctx.translate(0, 26); ctx.scale(1 + br + r * .1, 1 - br - r * .12); ctx.translate(0, -26);
  if (LIVE || s > 1.3) rawTower(k, { t, look: L, rec: o.rec }); else { const f = m ? 0 : Math.floor(t / T_LOOP * 10) % 10; sprite(k + L + (m ? 'm' : '') + f, TB, K, () => rawTower(k, { t: f / 10 * T_LOOP, look: L, rec: m ? 1 : 0 })); }
  ctx.restore(); for (let i = 0; i < lv; i++) star(x + (i - (lv - 1) / 2) * 13 * s, y + 32 * s, 6.5 * s, BUTTER, 3);
}
function drawFoe(k, x, y, s, t, o) {
  o = o || {}; ctx.save(); ctx.translate(x, y); ctx.scale(s * (o.left ? -1 : 1), s);
  if (LIVE || s > 1.7) rawFoe(k, t); else { const f = ((Math.floor(t / F_LOOP * 18) % 18) + 18) % 18; sprite('f' + k + f, FB, K * (k === 'boss' ? 1.4 : 1), () => rawFoe(k, f / 18 * F_LOOP)); }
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
  if (p === 'candy') { vol('#fff', 4, pBox(-3, 2, 6, 25, 2), { d: 2 }); vol(JAM, 5, pCirc(0, -9, 18), { d: 5, in() { for (let i = 0; i < 6; i++) { const a = i * TAU / 6; ctx.beginPath(); ctx.moveTo(0, -9); ctx.quadraticCurveTo(Math.cos(a) * 12, -9 + Math.sin(a) * 12, Math.cos(a + .9) * 22, -9 + Math.sin(a + .9) * 22); ctx.strokeStyle = '#fff'; ctx.lineWidth = 4.5; ctx.stroke(); } } }); shine(-8, -17, 4, 2.2, -.6); poly([[0,10],[-10,5],[-10,16]], MINT, 3); poly([[0,10],[10,5],[10,16]], MINT, 3); }
  ctx.restore();
}
function drawRoad(pts, th, w) { line(pts, INK, w + 12); line(pts, th.edge, w + 7); line(pts, th.road, w); line(pts, 'rgba(255,255,255,.16)', w - 14); }
// 用餐桌：終點的大蛋糕，被吃掉會變少
function drawCake(x, y, f, t) {
  ctx.save(); ctx.translate(x, y); ell(0, 31, 36, 8, 'rgba(45,27,61,.25)'); vol('#fff', 5, pEll(0, 25, 36, 8), { d: 4 });
  vol('#ffe3a8', 5, pBox(-28, -1, 56, 26, 7), { d: 5, in() { ctx.fillStyle = JAM; ctx.fillRect(-30, 13, 60, 4); shape('#f9b8cc', 0, c => { c.moveTo(-30, -4); c.lineTo(30, -4); c.lineTo(30, 4); c.quadraticCurveTo(24, 13, 17, 5); c.quadraticCurveTo(9, 13, 0, 5); c.quadraticCurveTo(-9, 13, -17, 5); c.quadraticCurveTo(-24, 13, -30, 4); }); } });
  if (f > .3) vol('#fff', 5, pBox(-20, -22, 40, 23, 7), { d: 4, in() { [['#ef5b6b',-15,-4],['#5fcfae',14,-5],['#a884ec',-16,-16],['#ff9d3c',16,-15]].forEach(p => line([[p[1], p[2]], [p[1] + 2.5, p[2] + 1.5]], p[0], 2.4)); } }); const h = f > .3 ? 0 : 22;
  [-12, 0, 12].forEach((a, i) => { if (f > i * .3 || i === 1) { cream(a, -21 + h, .75); berry(a, -29 + h, .72); } }); [-24, 24].forEach(a => berry(a, 23, .55)); face(0, f > .3 ? -10 : 9, .8, f < .5); ctx.restore();
}
