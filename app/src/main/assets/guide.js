'use strict';
// 功能介紹：每種植物、每種殭屍怎麼運作、怎麼用或怎麼對付，還有玩法說明
// f 功能、u 用法／對付方法、g 推薦對象（植物→擅長對付的殭屍；殭屍→好用的植物）
const GUIDE = {
  lily:    { f: '朝自己那一排搖出小鈴鐺，打中最前面的殭屍。', u: '便宜又穩定，開局先在每一排種一株，有多的露珠再升級。', g: ['cap', 'ghost', 'twins'] },
  lotus:   { f: '不攻擊，每 7 秒收集一次露珠。升級後每次收集得更多。', u: '開局先種 2 到 3 株，放在最左邊、離殭屍最遠的地方。', g: [] },
  taro:    { f: '不攻擊，但是非常耐啃，一般殭屍要啃 40 秒左右。打呼殭屍也沒辦法讓牠睡著。', u: '種在攻擊植物的前面。升級會把耐啃值補滿，快被啃光時很好用。', g: ['cap', 'blanket', 'ghost'] },
  mint:    { f: '讓打中的殭屍走路速度減半，啃植物也會變慢。', u: '每排放一株，讓後面的夥伴有更多時間。對泡泡殭屍不會減速。', g: ['pillow', 'tramp', 'cloud'] },
  foxtail: { f: '一秒大約射 3 次，每次香氣比較淡，加起來很可觀。', u: '對付跑得快、沒有防護的殭屍。枕頭會把每次的香氣都擋掉一大半，別單靠牠。', g: ['slipper', 'clock', 'snore'] },
  puff:    { f: '吹出一陣帶花香的風，把這排前方大約 3 格內的殭屍全部往後推。', u: '放在快被啃到的植物旁邊爭取時間。滑輪床只退一半，大頭目幾乎不動，泡泡殭屍吹不動。', g: ['cap', 'twins', 'umbrella'] },
  hydra:   { f: '把花球拋到最前面的殭屍身上，落地散開，隔壁排的殭屍也會受到六成香氣。', u: '殭屍擠在一起時最強。花球從上面落下，雨傘擋不住。', g: ['umbrella', 'twins', 'mini'] },
  lemon:   { f: '果香先打中這排最前面的殭屍，再跳到附近，一共 3 隻。每升一級多跳 1 隻。', u: '種在中間幾排，可以順便幫忙上下排。雨傘擋不住。', g: ['blanket', 'bubble', 'milk'] },
  lantern: { f: '不攻擊，讓緊鄰一圈的植物動作變快：1 級快 25%，2 級快 50%，3 級快 75%。', u: '種在攻擊植物的正中間，一次照亮最多夥伴。好幾株照同一個夥伴時，只算最強的那株。', g: [] },
  morning: { f: '喇叭聲一次穿過這排前方大約 5 格內的所有殭屍。', u: '殭屍排成一串時最划算。射程不到整排，不要種太後面。雨傘擋不住。', g: ['umbrella', 'twins', 'cap'] },
  edel:    { f: '放出一圈冷香，讓身邊一圈多的殭屍都受到香氣並變慢，上下排也算。', u: '種在前面一點的中間排，一株可以顧三排。前面記得放芋頭大叔保護。', g: ['tramp', 'cloud', 'pillow'] },
  pomeg:   { f: '每次朝自己、上面、下面三排各丟一顆。', u: '種在第 2 排和第 4 排，兩株就能顧到全部五排。', g: ['blanket', 'milk', 'music'] },
  lavender:{ f: '打中後讓殭屍站著打瞌睡 1 秒多，等級越高睡越久。', u: '適合拖住走得快或很強的殭屍。大頭目只會睡一下下，泡泡殭屍不會睡。', g: ['slipper', 'clock', 'bed'] },
  clover:  { f: '會攻擊，而且這排哄睡的殭屍多給 30% 露珠，每升一級再多 15%。', u: '放在殭屍最多的那一排。同一排種兩株不會加倍，一株就夠。', g: ['slipper', 'clock', 'snore'] },
  mimosa:  { f: '殭屍走到身邊時用力抱住，一次給很濃的香氣，枕頭和雨傘都擋不住。之後休息 15 秒。', u: '專門對付大塊頭。休息時會縮起來，頭上的圓圈轉滿就能再抱一次。', g: ['bed', 'pillow', 'cloud'] },
  euca:    { f: '打中後 3 秒內，殭屍受到的所有香氣多三成以上，隔壁排的夥伴打牠也有效。', u: '跟香氣很濃的植物種在同一排，打大頭目特別有用。', g: ['duke', 'boss', 'pillow'] },
  pomelo:  { f: '柚子沿著整排滾到底，路上每隻殭屍都會被撞到。雨傘擋不住。', u: '出手慢但香氣很濃，適合放在最後面，對付一長串殭屍。', g: ['blanket', 'bubble', 'boss'] },
  bamboo:  { f: '專挑這排精神最好的殭屍，香氣直接飛過去，枕頭和雨傘都擋不住。', u: '放在最後面，專心對付大塊頭和大頭目。小殭屍交給別人。', g: ['bed', 'clock', 'boss'] },
  cap:     { f: '沒有特殊能力，走到植物面前就停下來啃。', u: '一株鈴蘭妹妹就能應付。', g: ['lily', 'morning', 'puff'] },
  slipper: { f: '走路速度是睡帽殭屍的將近兩倍，但是精神比較少。', u: '每一排都要有攻擊植物，不然牠很快就溜到果樹下。', g: ['foxtail', 'lavender', 'mint'] },
  blanket: { f: '精神是睡帽殭屍的 3 倍，走得很慢。', u: '走得慢就是弱點，趁牠還在遠處集中火力。', g: ['lemon', 'pomelo', 'euca'] },
  pillow:  { f: '每次受到的香氣都會先被枕頭擋掉 6 點。', u: '一次很濃的香氣比連續很多次淡的好用。', g: ['bamboo', 'mimosa', 'edel'] },
  tramp:   { f: '遇到第一株植物時直接跳過去，只能跳一次。', u: '芋頭大叔擋不住第一次，後面要再放一株能打的植物。', g: ['mint', 'edel', 'euca'] },
  twins:   { f: '哄睡後會分成兩隻小小殭屍繼續走。', u: '用能打到一整片的植物，連小隻的一起哄睡。', g: ['hydra', 'morning', 'puff'] },
  mini:    { f: '精神很少但走得快。會從上下鋪跳下來，也會被音樂盒和失眠伯爵叫來。', u: '一隻不可怕，一群才麻煩，用打到一片的植物。', g: ['hydra', 'morning', 'pomeg'] },
  bubble:  { f: '夢泡泡保護著牠：不會變慢、不會打瞌睡，也吹不動。', u: '別用控制的植物，直接用香氣濃的哄睡牠。', g: ['lemon', 'pomelo', 'pomeg'] },
  umbrella:{ f: '雨傘先擋掉正面 190 點香氣，擋完傘就壞了。', u: '花球、果香、喇叭聲、滾柚子都能繞過雨傘。', g: ['hydra', 'morning', 'pomelo'] },
  clock:   { f: '鬧鐘讓身邊大約 1 格半內的殭屍走路快四成，隔壁排也算。', u: '優先哄睡牠，其他殭屍就會慢下來。', g: ['bamboo', 'foxtail', 'lavender'] },
  cloud:   { f: '坐在雲上飄過所有植物，不會停下來啃，直接往果樹去。', u: '擋不住，只能打。那一排要有兩株以上的攻擊植物。', g: ['mint', 'edel', 'mimosa'] },
  snore:   { f: '每 6 秒打呼一次，讓同一排前面 4 格內最近的植物睡 3 秒。', u: '芋頭大叔不怕打呼。多種幾株攻擊植物，就不會全部睡著。', g: ['foxtail', 'bamboo', 'lavender'] },
  milk:    { f: '每 4 秒請附近的殭屍喝牛奶，恢復牠們一部分精神，自己也會恢復。', u: '最優先哄睡的目標，不然其他殭屍很難睡著。', g: ['lemon', 'pomeg', 'pomelo'] },
  ghost:   { f: '每 6 秒會透明 2 秒多，這段時間完全打不到。', u: '讓芋頭大叔拖住牠，等牠現身再打。', g: ['taro', 'lily', 'hydra'] },
  music:   { f: '每 9 秒叫一隻小小殭屍，出現在自己或隔壁那排。', u: '牠走得慢，拖越久小殭屍越多，早點哄睡牠。', g: ['lemon', 'pomeg', 'pomelo'] },
  bed:     { f: '一般植物不到 1 秒就被壓扁，芋頭大叔也只能撐 2 秒多。', u: '在牠靠近前就要哄睡。含羞草妹妹抱一次就能去掉大半精神。', g: ['mimosa', 'bamboo', 'lavender'] },
  boss:    { f: '精神超多，啃得很快，走到果樹會一次吃掉 5 顆果子。瞌睡和吹風對牠效果很差。', u: '提早在同一排準備好升級過的植物，再用芋頭大叔一直拖住牠。', g: ['pomelo', 'euca', 'bamboo'] },
  duke:    { f: '每 7 秒讓場上 2 株植物睡著，同時叫來 2 隻小小殭屍。走到果樹會吃掉 5 顆果子。', u: '攻擊植物要分散在好幾排，再用打到一片的植物清掉小殭屍。', g: ['euca', 'bamboo', 'edel'] }
};
// 第一次出現在第幾關
const firstLv = k => FOES[k] ? LEVELS.findIndex(L => (L.pool.concat(L.boss || [])).includes(k === 'mini' ? 'twins' : k)) + 1 : UNLOCK.findIndex(n => n > T_ORDER.indexOf(k)) + 1;
function openGuide(from, k) { go(() => { G.dexFrom = from; if (k) { G.dexTab = FOES[k] ? 1 : 0; G.dexSel[G.dexTab] = (FOES[k] ? F_ORDER : T_ORDER).indexOf(k); } G.dexAct = 0; G.dexLv = 1; G.scr = 'dex'; }); }
function guideGo(k) { G.dexTab = FOES[k] ? 1 : 0; G.dexSel[G.dexTab] = (FOES[k] ? F_ORDER : T_ORDER).indexOf(k); G.dexAct = 0; G.dexLv = 1; }
function drawDex() {
  drawNight(); topBar('', G.dexFrom || 'title'); text('功能介紹', 84, 38, 28, '#fff', 'left', INK); const tab = G.dexTab, t = G.t;
  ['植物', '殭屍', '玩法說明'].forEach((s, i) => btn(W - 396 + i * 128, 14, 120, 44, s, () => { G.dexTab = i; G.dexAct = 0; G.dexLv = 1; }, tab === i ? BUTTER : CREAM, { size: 18 }));
  const w = Math.min(W - 32, 1160), x0 = CX - w / 2, y0 = 74, h = 512; if (tab === 2) return drawRules(x0, y0, w, h);
  const list = tab ? F_ORDER : T_ORDER, lw = Math.round(w * .41), cols = 4, rows = 5, sel = G.dexSel[tab];
  // 木書櫃
  box(x0 + 3, y0 + 7, lw, h, 18, 'rgba(20,8,32,.45)'); box(x0, y0, lw, h, 18, '#a8683f', 6); box(x0 + 11, y0 + 11, lw - 22, h - 22, 10, '#6e3f2b', 4);
  const cw = (lw - 22) / cols, ch = (h - 22) / rows;
  for (let r = 0; r < rows; r++) { const y = y0 + 11 + (r + 1) * ch - 22; ctx.fillStyle = INK; ctx.fillRect(x0 + 12, y - 2, lw - 24, 20); ctx.fillStyle = '#c98a58'; ctx.fillRect(x0 + 12, y, lw - 24, 16); }
  list.forEach((k, i) => {
    const cx = x0 + 11 + (i % cols + .5) * cw, y = y0 + 11 + Math.floor(i / cols) * ch, base = y + ch - 23, on = i === sel, big = .84, sy = base - 27 * big, n = tab ? FOES[k].n.replace('殭屍', '') || FOES[k].n : TOWERS[k].n;
    if (on) { ctx.globalAlpha = .45; ell(cx, sy, cw * .43, ch * .4, '#ffd98a'); ctx.globalAlpha = 1; }
    tab ? drawFoe(k, cx, sy, big, on ? t : i, {}) : drawTower(k, cx, sy, big, { t: on ? t : i });
    text(k === 'mini' ? '小小' : n, cx, base + 10, Math.min(14, cw / 5.5), on ? BUTTER : '#fff', 'center', INK); roleIcon(ROLE[k], cx - cw / 2 + 13, y + 14, .72); hit(cx - cw / 2, y, cw, ch, () => guideGo(k));
  });
  // 定位圖例放在最後兩格
  const rs = Object.keys(ROLES).filter(r => (r[0] === 'z') === !!tab), lx = x0 + 11 + 2 * cw + 8, ly = y0 + 11 + 4 * ch + 6, lh = ch - 34; box(lx, ly, cw * 2 - 16, lh, 9, 'rgba(255,244,222,.94)', 3);
  rs.forEach((r, i) => { const c = i % 2, rw = Math.ceil(rs.length / 2), ex = lx + 15 + c * (cw - 8), ey = ly + lh * (Math.floor(i / 2) + .5) / rw; roleIcon(r, ex, ey, .66); text(ROLES[r][0] + ' ' + list.filter(k => ROLE[k] === r).length, ex + 13, ey + 1, 14, INK); });
  // 介紹頁
  const k = list[sel], q = GUIDE[k], px = x0 + lw + 14, pw = w - lw - 14, ip = px + 20, iw = pw - 40, T = TOWERS[k], F = FOES[k], D = F || T, fl = tab ? F.love : T.fl, tint = fl ? FLAVORS[fl][1] : '#a884ec', sh = 124, sy = y0 + 14; card(px, y0, pw, h);
  ctx.save(); box(px + 14, sy, pw - 28, sh, 14, tab ? '#4a3a7d' : '#cdeab5', 4); ctx.beginPath(); pBox(px + 14, sy, pw - 28, sh, 14)(ctx); ctx.clip(); const mx = px + 104, ay = sy + 66;
  if (tab) { for (let i = 0; i < 16; i++) star(px + 30 + (i * 97) % (pw - 60), sy + 10 + (i * 41) % 90, 2 + i % 3, 'rgba(255,255,255,.45)'); ell(mx, sy + sh + 6, 170, 34, '#7d6bb5'); } else { ell(mx, sy + sh + 6, 190, 36, '#86c46c'); }
  const act = G.dexAct ? t - G.dexAct : 9;
  if (!tab) { const jump = act < .5 ? Math.sin(act / .5 * Math.PI) * 18 : 0; drawTower(k, mx, ay + (k === 'taro' ? 9 : 2) - jump, k === 'taro' ? 1.32 : 1.6, { t, look: G.dexLv, rec: act < .7 ? .2 : 0 }); }
  else { const zz = act < 2.2, s = F.big || ['twins', 'bed', 'clock'].includes(k) ? 1.25 : 1.45; ctx.save(); ctx.translate(mx, ay + 40); if (zz) ctx.rotate(-Math.min(1, act * 3, (2.2 - act) * 3) * 1.3); drawFoe(k, 0, -36, s, zz ? 0 : t, {}); ctx.restore(); }
  ctx.restore(); hit(px + 14, sy, 180, sh, () => { G.dexAct = G.t; sfx(tab ? 'full' : 'up'); });
  // 名字、香味、登場關卡
  const nx = px + 204, ink = tab ? '#fff' : INK; text(D.n, nx, sy + 27, 25, ink, 'left', tab ? INK : null); const ro = ROLES[ROLE[k]], rx = nx + textW(D.n, 25) + 12; box(rx, sy + 13, 74, 28, 14, ro[1], 4); roleIcon(ROLE[k], rx + 16, sy + 27, .8); text(ro[0], rx + 32, sy + 28, 16, INK);
  const s = fl ? (tab ? '最愛' : '') + FLAVORS[fl][0] + '香' : '沒有香味', bw = textW(s, 14) + (fl ? 42 : 24); box(nx, sy + 48, bw, 26, 13, fl ? tint : '#cbb9e8', 3.5); if (fl) flavorIcon(fl, nx + 17, sy + 61, .7); text(s, nx + (fl ? 32 : 12), sy + 62, 14, INK);
  if (!tab) { at(nx + bw + 20, sy + 62, .75, () => ICON.dew(1)); text('' + T.cost, nx + bw + 34, sy + 62, 18, INK); }
  text('第 ' + firstLv(k) + ' 關' + (tab ? '登場' : '加入'), nx, sy + 98, 14, tab ? '#d9cff5' : '#4f7040'); btn(px + pw - 118, sy + 80, 92, 32, '聽介紹', () => go(() => { G.dexBack = 1; G.scr = 'intro'; introGo(k, true); }), '#8fc7ee', { size: 15 });
  // 數值
  let y = sy + sh + 24; const lv = G.dexLv - 1, bar = (i, n, v, s) => { const bx = ip + (i % 2) * (iw / 2 + 6), yy = y + Math.floor(i / 2) * 25, b = iw / 2 - 6; text(n, bx, yy, 14, INK); const a = bx + 38, z = b - 96; box(a, yy - 5, z, 10, 5, '#ead9b8', 3); box(a, yy - 5, Math.max(8, z * clamp(v, 0, 1)), 10, 5, tint); text(s, bx + b, yy, 13, INK, 'right'); };
  const r1 = v => String(Math.round(v * 10) / 10), hpb = i => bar(i, '耐啃', Math.sqrt((T.hp || T_HP) * LV_HP[lv] / 2400), Math.round((T.hp || T_HP) * LV_HP[lv]) + '');
  if (tab) { bar(0, '精神', Math.sqrt(F.hp / 2300), F.hp + ''); bar(1, '速度', F.sp / 31, F.sp < 13 ? '很慢' : F.sp < 17 ? '慢' : F.sp < 22 ? '普通' : F.sp < 28 ? '快' : '很快'); bar(2, '啃咬', Math.sqrt((F.fly ? 0 : F.eat || 24) / 420), F.fly ? '不啃' : (F.eat || 24) + '/秒'); bar(3, '偷吃', (F.bite || 1) / 5, (F.bite || 1) + ' 顆'); y += 50; }
  else {
    if (T.gain) { bar(0, '露珠', [1, 1.7, 2.6][lv] / 2.6, '+' + Math.round(T.gain * [1, 1.7, 2.6][lv])); bar(1, '間隔', .5, T.every + ' 秒'); hpb(2); }
    else if (T.wall) hpb(0);
    else if (T.boost) { bar(0, '加速', (lv + 1) / 3, '+' + T.boost * 100 * (lv + 1) + '%'); bar(1, '範圍', .4, '身邊'); hpb(2); }
    else { bar(0, '香氣', Math.sqrt(T.dmg * LV_DMG[lv] / 420), r1(T.dmg * LV_DMG[lv])); bar(1, '範圍', T.multi ? 1 : T.range ? T.range / 800 : .9, T.multi ? '三排' : T.trap ? '貼身' : T.area ? '身邊' : T.range ? r1(T.range * LV_RANGE[lv] / CELL) + ' 格' : '整排'); bar(2, '間隔', .5 / T.rate + .1, r1(T.rate) + ' 秒'); hpb(3); }
    y += 42; const up = i => i === 1 ? T.cost : Math.round(T.cost * (i === 2 ? .9 : 1.5) / 5) * 5;
    [1, 2, 3].forEach(i => { const b = (iw - 16) / 3, bx = ip + (i - 1) * (b + 8), on = G.dexLv === i; box(bx, y, b, 36, 11, on ? BUTTER : '#fff', on ? 5 : 3.5); text(i + ' 級', bx + 12, y + 19, 15, INK); at(bx + b - 54, y + 18, .55, () => ICON.dew(1)); text((i > 1 ? '+' : '') + up(i), bx + b - 8, y + 19, 14, '#6a567a', 'right'); hit(bx, y, b, 36, () => { G.dexLv = i; G.dexAct = G.t; }); }); y += 48;
  }
  // 功能與用法
  const end = y0 + h - 14, hh = (end - y - (q.g.length ? 62 : 0) - 8) / 2, sec = (n, s, c, yy) => { box(ip, yy, iw, hh, 12, '#fff', 3.5); box(ip, yy, 46, hh, 12, c, 3.5); n.split('').forEach((a, i) => text(a, ip + 23, yy + hh / 2 + (i - (n.length - 1) / 2) * 19 + 1, 16, INK, 'center')); const lim = hh > 100 ? 4 : 3, rows2 = f => Math.ceil(textW(s, f) / (iw - 80)), f = rows2(17) > lim ? 15 : 17, n2 = rows2(f), lh = f === 17 ? 24 : 21; wrap(s, ip + 57, yy + hh / 2 - (n2 - 1) * lh / 2 + 1, iw - 76, f, lh, INK); };
  sec('功能', ro[0] + '型，' + ro[2] + '。' + q.f, '#cdeab5', y); sec(tab ? '對付' : '用法', q.u, '#ffe3a1', y + hh + 8);
  if (q.g.length) { const gy = end - 54; box(ip, gy, iw, 54, 12, tab ? '#dff2cf' : '#e4dcff', 3.5); text(tab ? '推薦植物' : '擅長對付', ip + 12, gy + 28, 14, '#6a567a'); const gw = (iw - 84) / q.g.length; q.g.forEach((a, i) => { const gx = ip + 80 + gw * i; tab ? drawTower(a, gx + 22, gy + 28, .5, { t: 0 }) : drawFoe(a, gx + 20, gy + 28, .5, 0, { left: true }); const nm = (tab ? TOWERS : FOES)[a].n, fs = Math.min(14, (gw - 46) / nm.length); text(nm, gx + 43, gy + 28, fs, INK); hit(gx, gy, gw, 54, () => guideGo(a)); }); }
}
const RULES = [
  ['左右對戰', '植物守左邊的果樹，殭屍從右邊的夢境門走過來。多數植物只打自己那一排，每一排都要有人守。', () => { drawTower('lily', -22, 0, .62, { t: G.t }); drawFoe('cap', 24, 0, .6, G.t, { left: true }); }],
  ['香味相剋', '香味有花、薄荷、草、果四種。用殭屍最愛的香味，效果是 1.5 倍，頭上會冒出愛心。', () => ['sweet', 'cold', 'salty', 'sour'].forEach((f, i) => flavorIcon(f, i % 2 ? 17 : -17, i < 2 ? -16 : 16, 1.1))],
  ['種植與升級', '點卡片再點空地，或直接拖過去。點種好的植物可以升級到 3 級，升級會把耐啃值補滿；收回能拿回七成露珠。', () => drawTower('morning', 0, 0, .85, { t: G.t, look: 3 })],
  ['露珠', '露珠用來種植物和升級。荷葉婆婆會收集，哄睡殭屍會拿到，夜裡也會慢慢增加。', () => ICON.dew(2.4)],
  ['果子和星星', '殭屍走到果樹會偷吃果子，吃光就輸了。一顆都沒少拿 3 星，剩一半以上 2 星，過關 1 星。', () => drawTree(0, 0, 1, G.t)],
  ['雙人對戰', '難度決定雙方能帶幾種角色：簡單 4、一般 8、困難 12。殭屍方點夢境門選排再派殭屍。技能有快跑、催眠、提神、造夢，開場時會說明。', () => drawPortal(0, 0, G.t, true)]
];
function drawRules(x, y, w, h) {
  const g = 12, cw = (w - g) / 2, ch = (h - g * 2) / 3; RULES.forEach((r, i) => { const cx = x + (i % 2) * (cw + g), cy = y + Math.floor(i / 2) * (ch + g); card(cx, cy, cw, ch); box(cx + 14, cy + 16, 100, ch - 32, 14, i % 3 === 0 ? '#cdeab5' : i % 3 === 1 ? '#e4dcff' : '#ffe3a1', 4); at(cx + 64, cy + ch / 2, 1, r[2]); text(r[0], cx + 130, cy + 34, 22, INK); wrap(r[1], cx + 130, cy + 66, cw - 146, W > 1100 ? 17 : 15, W > 1100 ? 25 : 22, '#5b4569'); });
}
