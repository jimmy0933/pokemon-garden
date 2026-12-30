'use strict';
// 角色語音：App 用手機內建的文字轉語音；沒有中文語音時改用「咿咿呀呀」的角色音。
const VO = { on: false, k: '', t0: 0, dur: 0, mode: '', hint: '', auto: false, id: 0 };
if (SAVE.voice === undefined) SAVE.voice = true;
// line 自我介紹（會唸出來）、tr 個性、li 喜歡、ha 討厭、p 音高、r 語速
const INTRO = {
  lily:     { line: '你好呀，我是鈴蘭妹妹！走路叮叮噹噹的就是我。躲貓貓我從來沒贏過，不過搖鈴鐺哄人睡覺，我可是第一名喔！', tr: '活潑、愛笑', li: '清晨的微風', ha: '躲貓貓', p: 1.55, r: 1.05 },
  lotus:    { line: '呵呵，乖孩子，我是荷葉婆婆。每天早上，我都會把露珠一顆一顆收好，都留給你用。要記得早點睡喔。', tr: '慈祥、健忘', li: '數露珠', ha: '大太陽', p: .85, r: .82 },
  mint:     { line: '我是哥哥！我是弟弟！我們是薄荷兄弟！哥哥怕熱，弟弟怕冷，擠在一起剛剛好。聞一下，涼不涼呀？', tr: '默契十足', li: '冰涼的井水', ha: '被分開', p: 1.4, r: 1.15 },
  foxtail:  { line: '喵！我才不是草，我是貓！你看，我有耳朵，還有鬍鬚。咦，有蝴蝶！等一下，我先去追一下，喵！', tr: '好動、嘴硬', li: '蝴蝶', ha: '被叫小草', p: 1.6, r: 1.2 },
  puff:     { line: '大家好，我是蒲公英球。我講話要很小聲，因為一打噴嚏，頭髮就會飛走。哈、哈、哈啾！啊，又要重長了。', tr: '溫柔、怕癢', li: '安靜的午後', ha: '打噴嚏', p: 1.3, r: .92 },
  hydra:    { line: '哼哼，我是繡球大砲！平靜的時候是藍色，害羞的時候是紫色。現在是粉紅色，因為我超級得意！發射！', tr: '自信、藏不住心情', li: '下雨天', ha: '被說胖', p: 1, r: 1.08 },
  lemon:    { line: '嗨，我是檸檬小樹。大家都說我看起來很酸，其實我講話很甜喔。來，把香香的味道傳給下一個人吧！', tr: '熱心、貼心', li: '交朋友', ha: '擠眉弄眼', p: 1.35, r: 1 },
  lantern:  { line: '我、我是燈籠草。我很怕黑，所以我決定自己發光。只要我亮著，你也不用怕囉。', tr: '膽小但勇敢', li: '有人陪', ha: '停電', p: 1.45, r: .9 },
  morning:  { line: '嘟嘟嚕嘟！起床啦！啊，不對，是睡覺啦！我是牽牛花號手，我一吹喇叭，整排殭屍都會聽到喔！', tr: '熱血、大嗓門', li: '日出', ha: '安靜的圖書館', p: 1.2, r: 1.15 },
  lavender: { line: '晚安，我是薰衣草姊姊。閉上眼睛，深深吸一口氣，慢慢吐出來。很好，殭屍已經站著睡著了。', tr: '沉穩、愛照顧人', li: '搖籃曲', ha: '熬夜', p: 1.1, r: .8 },
  bamboo:   { line: '貧道竹子道長，在此修行多年。萬物靜心，一葉足矣。就算躲在厚枕頭後面，我也找得到你。', tr: '淡定、神準', li: '打坐', ha: '被當成筷子', p: .7, r: .85 },
  edel:     { line: '我是雪絨花公主，來自很高很高的雪山。別靠太近喔，會冷的。不過如果是你，可以破例一下。', tr: '高貴、心軟', li: '初雪', ha: '夏天', p: 1.4, r: .92 },
  euca:     { line: '呼，我是尤加利寶寶。我的耳朵很像無尾熊吧？聞到我的味道，會全身軟綿綿，然後，就想睡了。', tr: '慵懶、黏人', li: '抱抱', ha: '早起', p: 1.5, r: .78 },
  pomelo:   { line: '哈哈哈，我是柚子爺爺！想當年，我從山頂一路滾到山腳。讓開讓開，爺爺要滾過去囉！', tr: '豪爽、愛講古', li: '滾下坡', ha: '樓梯', p: .65, r: .95 },
  pomeg:    { line: '我們是石榴三姊妹！大姊、二姊，還有小妹！一次對付三隻，誰都別想溜走！', tr: '團結、愛熱鬧', li: '一起行動', ha: '落單', p: 1.5, r: 1.18 },
  clover:   { line: '恭喜你！能找到我，表示你今天會有好運。待在我旁邊，露珠會變多喔。真的，我從來不騙人。', tr: '樂天、好運', li: '驚喜', ha: '三片葉子的玩笑', p: 1.35, r: 1.02 },
  taro:     { line: '嗯。我是芋頭大叔。皮厚，話少。你們躲在我後面就好，讓牠們慢慢啃，我不痛。真的不痛，只有一點點癢。', tr: '可靠、話少', li: '軟軟的泥土', ha: '甜湯', p: .6, r: .82 },
  mimosa:   { line: '那個，我是含羞草妹妹。請、請不要突然靠近我！我會嚇到，然後緊緊抱住你。對不起，我先躲起來一下。', tr: '害羞、力氣大', li: '安靜的角落', ha: '被戳', p: 1.6, r: .98 },
  cap:      { line: '呼嚕嚕，我是睡帽殭屍。我沒有要偷吃，我只是在夢裡聞到香香的。咦，這裡是哪裡呀？', tr: '迷糊', li: '甜甜的花香', ha: '找不到枕頭', p: .75, r: .82 },
  slipper:  { line: '咻！我是拖鞋殭屍！左腳叫蹦蹦，右腳叫跳跳。不是我跑得快，是拖鞋自己在跑啦！', tr: '停不下來', li: '滑行', ha: '地毯', p: 1.15, r: 1.3 },
  blanket:  { line: '嗯，好暖。我是棉被殭屍，從去年冬天就沒有離開過這條棉被。不要拉，會冷。', tr: '慢吞吞', li: '暖呼呼', ha: '洗棉被', p: .6, r: .75 },
  pillow:   { line: '我是枕頭殭屍。這個枕頭是我的盾牌，也是我的點心櫃。噓，不要告訴別人喔。', tr: '謹慎', li: '厚枕頭', ha: '枕頭大戰', p: .8, r: .92 },
  twins:    { line: '我睡上面！不對，是我睡上面！我們是上下鋪殭屍，每天晚上都要猜拳。剪刀、石頭、布！', tr: '愛鬥嘴', li: '猜拳', ha: '分房睡', p: .95, r: 1.12 },
  mini:     { line: '我是小小殭屍！小熊說牠也想吃果子。那個，可以先講三個故事給我聽嗎？', tr: '愛撒嬌', li: '床邊故事', ha: '關燈', p: 1.75, r: 1.05 },
  bubble:   { line: '啵啵啵，我是泡泡殭屍。我的夢太大了，裝不下，就變成泡泡跑出來。小心，不要戳破喔。', tr: '愛做夢', li: '飄來飄去', ha: '尖尖的東西', p: 1.2, r: .88 },
  clock:    { line: '鈴鈴鈴！糟糕，要遲到了！我是鬧鐘殭屍。大家快一點，快一點！咦，今天是放假嗎？', tr: '緊張', li: '準時', ha: '貪睡鍵', p: 1.1, r: 1.35 },
  tramp:    { line: '蹦！蹦！蹦！我是彈簧殭屍！床墊把我彈出來以後，我就停不下來啦！前面的，小心頭頂喔！', tr: '精力旺盛', li: '高高的地方', ha: '天花板', p: 1.25, r: 1.25 },
  umbrella: { line: '你好，我是雨傘殭屍。今天夢裡會下雨，所以我帶了傘。咦，為什麼掉下來的是鈴鐺呀？', tr: '準備周到', li: '踩水窪', ha: '大風', p: 1.05, r: .95 },
  cloud:    { line: '呼，飄呀飄。我是雲朵殭屍，躺著就能移動，最棒了。只有一個問題，請問，要怎麼下去？', tr: '悠哉', li: '軟綿綿', ha: '打雷', p: 1.1, r: .78 },
  snore:    { line: '呼嚕，呼嚕。我是打呼殭屍。別人說我的打呼聲會傳染，怎麼可能，呼嚕。你看，你也睏了吧？', tr: '睡很熟', li: '遮光眼罩', ha: '耳塞', p: .55, r: .75 },
  milk:     { line: '來，喝一杯熱牛奶吧！我是牛奶殭屍，大家累了都來找我。喝完嘴巴要擦，不然會有白鬍子喔。', tr: '像媽媽', li: '餅乾配牛奶', ha: '打翻杯子', p: 1.2, r: .95 },
  ghost:    { line: '嗚，我是鬼！騙你的，我是床單殭屍。其實我很怕鬼，所以才躲在床單裡。你剛剛有看到我嗎？', tr: '膽小、愛演', li: '捉迷藏', ha: '真的鬼', p: 1.3, r: .85 },
  music:    { line: '叮叮咚，叮叮咚。我是音樂盒殭屍。聽到這首歌，小朋友們就會跑過來。你要不要也一起跳舞？', tr: '優雅', li: '旋轉', ha: '發條斷掉', p: 1.4, r: .9 },
  bed:      { line: '讓一讓，讓一讓！滑輪床殭屍來了！刷牙不用下床，吃飯不用下床，連散步也不用下床！', tr: '懶到有創意', li: '下坡路', ha: '樓梯', p: .85, r: 1.18 },
  duke:     { line: '九萬九千九百九十七，九萬九千九百九十八。啊，被你打斷了。我是失眠伯爵，只好從第一隻羊重新數起。', tr: '優雅、黑眼圈', li: '月光', ha: '數到一半被打斷', p: .5, r: .88 },
  boss:     { line: '嗯哼，我是大胃王。我在夢裡參加吃到飽大賽，已經連續一百個晚上第一名。今天的果子，看起來很好吃。', tr: '貪吃、有禮貌', li: '第二份甜點', ha: '小盤子', p: .45, r: .8 }
};
const CHARS = () => T_ORDER.concat(F_ORDER);
const isFoe = k => !!FOES[k], charOpen = () => true; // 每個角色都能先認識

function speak(k) {
  hush(); const q = INTRO[k]; VO.k = k; VO.t0 = G.t; VO.on = true; VO.dur = q.line.length * .21 / q.r + .8; VO.id++;
  if (!SAVE.voice) { VO.mode = 'text'; return; }
  if (typeof NativeTts !== 'undefined') { VO.mode = 'tts'; VO.wait = true; NativeTts.speak(String(VO.id), q.line, q.p, q.r); return; }
  const ss = window.speechSynthesis, v = ss && ss.getVoices().filter(a => /^(zh|cmn)/i.test(a.lang)).sort((a, b) => /TW|Hant/i.test(b.lang) - /TW|Hant/i.test(a.lang))[0];
  if (v) { const u = new SpeechSynthesisUtterance(q.line), id = String(VO.id); u.voice = v; u.lang = v.lang; u.pitch = q.p; u.rate = q.r; u.onend = () => onVoice('done', id); u.onerror = () => onVoice('err', id); VO.mode = 'tts'; VO.wait = true; u.onstart = () => onVoice('start', id); ss.speak(u); return; }
  babble();
}
function babble() { VO.mode = 'babble'; VO.wait = false; VO.t0 = G.t; VO.nx = 0; VO.dur = INTRO[VO.k].line.length * .1 / INTRO[VO.k].r + .4; }
function hush() { if (VO.mode === 'tts') { if (typeof NativeTts !== 'undefined') NativeTts.stop(); else if (window.speechSynthesis) speechSynthesis.cancel(); } VO.on = false; VO.mode = ''; VO.wait = false; }
// 手機回報語音狀態；舊的回報用編號濾掉
function onVoice(type, id) {
  if (id !== String(VO.id) || !VO.on || VO.mode !== 'tts') return;
  if (type === 'start') { VO.wait = false; VO.t0 = G.t; }
  else if (type === 'done') { VO.on = false; VO.mode = ''; VO.end = G.t; }
  else { VO.mode = ''; if (typeof NativeTts !== 'undefined') NativeTts.stop(); else speechSynthesis.cancel(); VO.hint = type === 'nolang' ? '手機沒有中文語音，先用角色音代替。可到手機設定搜尋「文字轉語音」安裝中文' : '手機語音暫時不能用，先用角色音代替'; babble(); }
}
function voiceTick() {
  if (!VO.on) return; if (G.scr !== 'intro') return hush(); const e = G.t - VO.t0;
  if (VO.mode === 'tts') { if (VO.wait && e > 6) onVoice('err', String(VO.id)); else if (!VO.wait && e > VO.dur * 2.5 + 4) { hush(); VO.end = G.t; } return; } // 引擎沒回報時不會卡住
  if (e > VO.dur) { VO.on = false; VO.mode = ''; VO.end = G.t; return; }
  if (VO.mode === 'babble') { const q = INTRO[VO.k], n = Math.floor(e / (.1 / q.r)); if (n >= VO.nx) { VO.nx = n + 1; const c = q.line.charCodeAt(n); if (c > 0x4e00) tone(230 * q.p * (1 + (c % 7) * .06), .08, isFoe(VO.k) ? 'triangle' : 'sine', .13, 230 * q.p * (1 + (c % 5) * .08)); } }
}
const talking = () => VO.on && !VO.wait;

// ---------- 角色介紹頁 ----------
function introGo(k, say) { G.who = k; G.whoT = G.t; hush(); VO.end = null; if (say && charOpen(k)) speak(k); }
function introStep(n) { const L = CHARS().filter(charOpen); if (!L.length) return; const i = L.indexOf(G.who); introGo(L[(i + n + L.length) % L.length], true); }
function drawIntro() {
  const C = CHARS(), k = G.who || (G.who = 'lily'), foe = isFoe(k), ok = charOpen(k), q = INTRO[k], t = G.t, D = foe ? FOES[k] : TOWERS[k], fl = foe ? D.love : D.fl; drawNight(); topBar('角色介紹', G.dexBack ? 'dex' : 'title');
  btn(W - 168, 14, 150, 44, SAVE.voice ? '語音：開' : '語音：關', () => { SAVE.voice = !SAVE.voice; save(); hush(); }, SAVE.voice ? MINT : '#e2d3bd', { size: 17 });
  btn(W - 328, 14, 150, 44, VO.auto ? '停止輪播' : '全部聽一遍', () => { VO.auto = !VO.auto; if (VO.auto) introGo('lily', true); else hush(); }, VO.auto ? JAM : BUTTER, { size: 17 });
  if (VO.auto && ok && !VO.on && VO.end && t - VO.end > .9) { const L = C.filter(charOpen), i = L.indexOf(k); if (i === L.length - 1) { VO.auto = false; VO.end = null; } else introGo(L[i + 1], true); }
  // 舞台
  const w = Math.min(W - 40, 1180), x = CX - w / 2, sw = w * .4, sy = 74, sh = 372; box(x, sy, sw, sh, 20, foe ? '#4a3a7d' : '#bfe3a5', 6); ctx.save(); ctx.beginPath(); pBox(x, sy, sw, sh, 20)(ctx); ctx.clip(); const mx = x + sw / 2, gy = sy + sh - 78;
  if (foe) { for (let i = 0; i < 22; i++) star(x + 14 + (i * 97) % (sw - 28), sy + 16 + (i * 53) % 200, 2 + i % 3, 'rgba(255,255,255,.6)'); circ(x + sw - 60, sy + 54, 30, '#ffe9a8'); circ(x + sw - 72, sy + 46, 26, '#4a3a7d'); ell(mx, gy + 66, sw * .75, 90, '#7d6bb5'); }
  else { ctx.save(); ctx.translate(mx, gy - 80); ctx.rotate(t * .1); for (let i = 0; i < 12; i++) { ctx.rotate(TAU / 12); poly([[0, 0], [-60, -520], [60, -520]], 'rgba(255,255,255,.3)'); } ctx.restore(); ell(mx, gy + 66, sw * .75, 90, '#6fae58'); for (let i = 0; i < 9; i++) flower(x + 20 + i * (sw - 40) / 8, gy + 34 + (i * 37) % 34, .9, ['#ffc2d6', '#fff', '#ffe08a'][i % 3]); }
  const inn = clamp((t - (G.whoT || 0)) / .35, 0, 1), tk = talking(), hop = tk ? Math.abs(Math.sin(t * 7)) * 7 : 0, big = Math.min(3.5, sw / 118) * (['taro', 'bed', 'twins', 'bubble', 'duke', 'clock'].includes(k) ? .84 : .96) * back(inn), by = gy + 22 - 27 * big - hop;
  if (ok) { if (foe) drawFoe(k, mx, by, big * (tk ? 1 + Math.sin(t * 14) * .015 : 1), t, {}); else drawTower(k, mx, by, big, { t, look: 1 + Math.floor(t / 4) % 3, rec: tk && Math.sin(t * 15) > 0 ? .04 : 0 }); } else drawShade(k, foe, mx, by, big);
  if (tk && VO.mode !== 'text') for (let i = 0; i < 3; i++) { const a = (t * 1.4 + i / 3) % 1; ctx.globalAlpha = 1 - a; [-1, 1].forEach(s => arc(mx, by, 80 + a * 60, s > 0 ? -.35 : Math.PI - .35, s > 0 ? .35 : Math.PI + .35, '#fff', 4)); ctx.globalAlpha = 1; }
  ctx.restore(); hit(x, sy, sw, sh, () => { if (ok) introGo(k, true); });
  [[-1, x + 10], [1, x + sw - 54]].forEach(a => btn(a[1], sy + sh / 2 - 26, 44, 52, '', () => { VO.auto = false; introStep(a[0]); }, CREAM, { icon: () => { ctx.scale(a[0] < 0 ? 1 : -1, 1); ICON.back(); } }));
  // 對話框
  const px = x + sw + 20, pw = w - sw - 20; card(px, sy, pw, sh); if (!ok) { text('？？？', px + 26, sy + 40, 32, INK); wrap(foe ? '還沒遇到這位客人，到花園裡碰碰看吧。' : '通過第 ' + UNLOCK.findIndex(n => n > T_ORDER.indexOf(k)) + ' 關後就會加入。', px + 26, sy + 92, pw - 52, 18, 28, '#6a567a'); }
  else {
    text(D.n, px + 26, sy + 38, 32, INK); const nx = px + 40 + textW(D.n, 32); if (fl) { const s = (foe ? '最愛' : '') + FLAVORS[fl][0] + '香', v = textW(s, 15) + 46; box(nx, sy + 23, v, 30, 14, FLAVORS[fl][1], 3.5); flavorIcon(fl, nx + 19, sy + 38, .76); text(s, nx + 36, sy + 39, 15, INK); }
    const say = VO.on && VO.k === k; btn(px + pw - 128, sy + 16, 104, 46, say ? '停止' : '聽聲音', () => { VO.auto = false; if (say) hush(); else introGo(k, true); }, say ? '#f7a8c4' : MINT, { size: 18 });
    box(px + 22, sy + 76, pw - 44, 152, 16, '#fff', 4); poly([[px + 24, sy + 130], [px + 6, sy + 144], [px + 24, sy + 156]], '#fff', 4); ctx.fillStyle = '#fff'; ctx.fillRect(px + 23, sy + 128, 8, 30);
    const n = say && !VO.wait ? Math.ceil(clamp((t - VO.t0) / (VO.dur * .92), 0, 1) * q.line.length) : say ? 0 : q.line.length; wrap(q.line.slice(0, n), px + 42, sy + 100, pw - 84, 19, 30, INK);
    if (say && VO.wait) text('…', px + 42, sy + 100, 24, INK);
    [['定位', ROLES[ROLE[k]][0] + '型'], ['個性', q.tr], ['喜歡', q.li], ['討厭', q.ha]].forEach((a, i) => { const cw = (pw - 44 - 24) / 4, bx = px + 22 + i * (cw + 8); box(bx, sy + 240, cw, 56, 12, [ROLES[ROLE[k]][1], '#ffe9c2', '#d6f3d0', '#ffd9e0'][i], 3.5); text(a[0], bx + cw / 2, sy + 255, 13, '#8a7396', 'center'); text(a[1], bx + cw / 2, sy + 279, Math.min(16, cw / (a[1].length + .6)), INK, 'center'); });
    wrap('小故事：' + STORY[k], px + 26, sy + 318, pw - 52, 15, 20, '#6a567a');
    if (VO.hint && SAVE.voice) wrap(VO.hint, px + 26, sy + 357, pw - 52, 11, 13, '#b0567a');
  }
  // 名單
  [T_ORDER, F_ORDER].forEach((A, row) => { const cw = Math.min(62, w / A.length), x0 = CX - cw * A.length / 2, y = 482 + row * 58; A.forEach((c, i) => { const cx = x0 + cw * (i + .5), on = c === k, o2 = charOpen(c), s = Math.min(.62, (cw - 5) / 78); box(cx - cw / 2 + 2, y - 26 - (on ? 3 : 0), cw - 4, 52, 10, on ? BUTTER : row ? '#d9d2f2' : '#dff2cf', on ? 5 : 3); o2 ? row ? drawFoe(c, cx, y + 3, s * (c === 'twins' || c === 'bubble' || c === 'bed' || c === 'duke' ? .85 : 1), 0, {}) : drawTower(c, cx, y + 3, s, { t: 0 }) : drawShade(c, row, cx, y + 3, s); hit(cx - cw / 2, y - 28, cw, 56, () => { VO.auto = false; introGo(c, true); }); }); });
}

// ---------- 出場植物挑選（最多 8 種） ----------
const DECK = 8;
// 單人每種角色數量各記一套；8 種沿用舊存檔
const soloDeck = n => { const a = (SAVE.decks || {})[n] || (n === DECK ? SAVE.deck : null); return Array.isArray(a) ? a : null; };
function deckFor(avail, n) { if (avail.length <= n) return avail; const s = (soloDeck(n) || []).filter((k, i, a) => avail.includes(k) && a.indexOf(k) === i).slice(0, n); return s.length ? s : avail.slice(0, n); }
function autoDeck(avail, pool, n) {
  const love = {}; pool.forEach(k => { love[FOES[k].love] = (love[FOES[k].love] || 0) + 1; }); const base = ['lotus', 'lily', 'taro'].filter(k => avail.includes(k));
  const sc = k => (TOWERS[k].fl ? (love[TOWERS[k].fl] || 0) * 1.2 : 2.2) + TOWERS[k].cost / 90; const rest = avail.filter(k => !base.includes(k)).sort((a, b) => sc(b) - sc(a)), out = base.slice(), per = {};
  for (const k of rest) { if (out.length >= n) break; const f = TOWERS[k].fl || '-'; if ((per[f] || 0) >= 2) continue; per[f] = (per[f] || 0) + 1; out.push(k); } for (const k of rest) if (out.length < n && !out.includes(k)) out.push(k); return T_ORDER.filter(k => out.includes(k));
}
function enterLevel(lv) { const a = towersFor(lv), n = diffNow().amt; if (a.length <= n) return startLevel(lv); openDeck({ avail: a, n, pool: poolOf(lv, n).concat(LEVELS[lv].boss || []).filter((k, i, a) => a.indexOf(k) === i), title: '第 ' + (lv + 1) + ' 關　' + LEVELS[lv].n, back: 'map', ok: '出發', fn: () => startLevel(lv) }); }
function openDeck(o) { G.deck = o; G.dk = null; if (!o.sel) { o.sel = deckFor(o.avail, o.n); if (!soloDeck(o.n)) o.sel = autoDeck(o.avail, o.pool, o.n); else for (const k of autoDeck(o.avail, o.pool, o.n)) if (o.sel.length < o.n && !o.sel.includes(k)) o.sel.push(k); } G.scr = 'deck'; }
function drawDeck() {
  const o = G.deck, all = o.z ? o.avail : T_ORDER, D = o.z ? FOES : TOWERS; drawNight(); topBar(o.z ? '挑選殭屍' : '挑選植物', o.back); btn(W - 142, 14, 124, 44, '功能介紹', () => openGuide('deck', G.dk || o.sel[0]), '#8fc7ee', { size: 17 }); text(o.title, W - 156, 38, 17, '#fff', 'right', INK); const w = Math.min(W - 40, 1140), x = CX - w / 2, cols = 9, g = 7, cw = (w - 36 - g * 8) / cols, ch = 122; card(x, 74, w, 294);
  all.forEach((k, i) => {
    const T = D[k], cx = x + 18 + (i % cols) * (cw + g), y = 92 + Math.floor(i / cols) * (ch + 12), ok = o.avail.includes(k), on = o.sel.includes(k), fl = o.z ? T.love : T.fl; box(cx, y, cw, ch, 12, !ok ? '#b9aec4' : on ? BUTTER : '#fff', on ? 6 : 4);
    if (!ok) { drawShade(k, false, cx + cw / 2, y + 50, .85); text('？？？', cx + cw / 2, y + ch - 24, 14, INK, 'center'); return; } if (o.z) drawFoe(k, cx + cw / 2, y + 48, Math.min(.92, cw / 112), on ? G.t + i : 0, { left: true }); else drawTower(k, cx + cw / 2, y + 44, Math.min(.92, cw / 98), { t: on ? G.t + i : 0 }); if (fl) flavorIcon(fl, cx + 15, y + 15, .66); roleIcon(ROLE[k], cx + 15, y + (fl ? 38 : 16), .72); if (on) at(cx + cw - 14, y + 14, 1, () => { circ(0, 0, 9, MINT, 3); line([[-4, 0], [-1, 4], [5, -4]], INK, 2.6); });
    text(T.n, cx + cw / 2, y + ch - 32, Math.min(15, cw / (T.n.length + .5)), INK, 'center'); at(cx + cw / 2 - 15, y + ch - 14, o.z ? .8 : .5, () => o.z ? energyIcon(.8) : ICON.dew(1)); text('' + (o.z ? VCARD[k] : T.cost), cx + cw / 2 - 4, y + ch - 13, 15, INK);
    hit(cx, y, cw, ch, () => { G.dk = k; if (on) o.sel = o.sel.filter(q => q !== k); else if (o.sel.length < o.n) o.sel = o.sel.concat(k); else { sfx('no'); G.dkFull = G.t; } });
  });
  const k = G.dk && o.avail.includes(G.dk) ? G.dk : o.sel[0], full = G.t - (G.dkFull || -9) < 1.5, s = full ? '最多帶 ' + o.n + ' 種，先點一下已選的取消' : k ? D[k].n + '（' + ROLES[ROLE[k]][0] + '）：' + D[k].d : '點卡片挑選'; box(x, 384, w, 40, 13, full ? '#ffd0d0' : '#fff', 4); text(s, CX, 405, 18, INK, 'center');
  box(x, 440, w - 330, 130, 16, '#e4dcff', 5);
  if (o.z) { text('小提醒', x + 18, 464, 15, '#6a567a'); wrap('便宜的殭屍可以很快佔滿每一排；雲朵和彈簧能越過芋頭；牛奶、鬧鐘要跟大家一起走才划算。', x + 18, 492, w - 366, 17, 26, INK); }
  else { text((o.vs ? '殭屍最愛的香味' : '會遇到的殭屍和牠們最愛的香味'), x + 18, 462, 15, '#6a567a'); const P = o.pool, fw = (w - 350) / Math.max(5, P.length); P.forEach((f, i) => { const fx = x + 10 + fw * (i + .5); drawFoe(f, fx - 8, 524, Math.min(.88, fw / 92), G.t + i, { left: true }); flavorIcon(FOES[f].love, fx + fw * .32, 488, .7); }); }
  btn(x + w - 314, 440, 150, 56, o.def ? '預設搭配' : '自動搭配', () => { o.sel = o.def ? o.def.slice() : autoDeck(o.avail, o.pool, o.n); }, '#f7a8c4', { size: 19 }); Object.keys(ROLES).filter(r => (r[0] === 'z') === !!o.z).forEach((r, i, A) => { const g = 150 / A.length, rx = x + w - 152 + g * i + 9; roleIcon(r, rx, 492, .62); text('' + o.sel.filter(k => ROLE[k] === r).length, rx + 9, 493, 14, '#fff', 'left', INK); });
  text(o.sel.length + '/' + o.n, x + w - 76, 458, 30, '#fff', 'center', INK);
  btn(x + w - 314, 510, 314, 60, o.ok, () => { if (!o.sel.length) return sfx('no'); const L = all.filter(q => o.sel.includes(q)); if (o.keep) o.keep(L); else SAVE.decks = Object.assign({}, SAVE.decks, { [o.n]: L }); save(); go(o.fn); }, o.sel.length ? BUTTER : '#cfc5d6', { size: 26 });
}
