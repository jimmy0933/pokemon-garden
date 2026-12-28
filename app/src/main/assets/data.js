'use strict';
// 晚安花園：原創路線塔防。夢遊殭屍想偷吃果子，用植物的香氣把牠們哄睡。
const COLS = 11, ROWS = 6, CELL = 72;

const FLAVORS = { sweet: ['花', '#f07ba0'], cold: ['薄荷', '#4fb9d8'], salty: ['草', '#a3c23f'], sour: ['果', '#f0b429'] };

const TOWERS = {
  lily:    { n: '鈴蘭妹妹', cost: 50, fl: 'sweet', range: 125, rate: .85, dmg: 16, d: '便宜可靠，搖出小鈴鐺' },
  lotus:   { n: '荷葉婆婆', cost: 60, gain: 11, every: 6.5, d: '不攻擊，定時收集露珠' },
  mint:    { n: '薄荷兄弟', cost: 80, fl: 'cold', range: 122, rate: 1, dmg: 11, slow: 2, d: '涼涼的香氣，讓殭屍變慢' },
  foxtail: { n: '狗尾草貓', cost: 95, fl: 'salty', range: 118, rate: .3, dmg: 8, d: '連射超快，怕厚枕頭' },
  puff:    { n: '蒲公英球', cost: 110, fl: 'sweet', range: 108, rate: 2.4, dmg: 14, push: 34, d: '一陣風把周圍殭屍吹退' },
  hydra:   { n: '繡球大砲', cost: 150, fl: 'sweet', range: 215, rate: 2.1, dmg: 46, splash: 54, d: '射程最遠，花球落地會散開' },
  lemon:   { n: '檸檬小樹', cost: 130, fl: 'sour', range: 145, rate: 1.15, dmg: 22, chain: 3, d: '果香會連續飄到 3 隻' },
  lantern: { n: '燈籠草', cost: 100, range: 112, boost: .25, d: '不攻擊，照亮旁邊夥伴讓牠們更快' },
  morning: { n: '牽牛花號手', cost: 140, fl: 'sweet', range: 150, rate: 1.7, dmg: 29, beam: 24, d: '喇叭聲穿過一整排殭屍' },
  edel:    { n: '雪絨花公主', cost: 125, fl: 'cold', range: 100, rate: 1.7, dmg: 15, pulse: 1.4, d: '一圈冷香，讓周圍殭屍一起變慢' },
  pomeg:   { n: '石榴三姊妹', cost: 135, fl: 'sour', range: 138, rate: 1.1, dmg: 13, multi: 3, d: '一次對付 3 隻不同的殭屍' },
  lavender:{ n: '薰衣草姊姊', cost: 120, fl: 'salty', range: 130, rate: 1.9, dmg: 28, stun: 1, d: '讓殭屍站著打瞌睡一下' },
  clover:  { n: '幸運草', cost: 90, fl: 'salty', range: 120, rate: 1, dmg: 14, luck: .3, d: '在牠身邊哄睡殭屍，露珠變多' },
  euca:    { n: '尤加利寶寶', cost: 110, fl: 'cold', range: 130, rate: 1.2, dmg: 18, mark: .28, d: '讓殭屍全身放鬆，更容易哄睡' },
  pomelo:  { n: '柚子爺爺', cost: 165, fl: 'sour', range: 135, rate: 2.8, dmg: 31, roll: 300, d: '沿著小路往回滾，一路撞過去' },
  bamboo:  { n: '竹子道長', cost: 175, fl: 'salty', range: 230, rate: 2, dmg: 90, snipe: 1, d: '專找精神最好的，枕頭也擋不住' }
};
const T_ORDER = Object.keys(TOWERS);
const LV_DMG = [1, 1.75, 2.9], LV_RANGE = [1, 1.1, 1.22];

const FOES = {
  cap:     { n: '睡帽殭屍', hp: 58, sp: 42, gold: 6, love: 'sweet', d: '最常見的夢遊客，走路搖搖晃晃。' },
  slipper: { n: '拖鞋殭屍', hp: 44, sp: 74, gold: 6, love: 'salty', d: '踩著兔子拖鞋滑行，速度很快。' },
  blanket: { n: '棉被殭屍', hp: 165, sp: 28, gold: 12, love: 'sour', d: '裹著棉被，慢吞吞但精神很好。' },
  pillow:  { n: '枕頭殭屍', hp: 100, sp: 36, gold: 10, armor: 5, love: 'cold', d: '枕頭會擋掉每次一點傷害，要用濃一點的香氣。' },
  twins:   { n: '上下鋪殭屍', hp: 90, sp: 38, gold: 8, love: 'sweet', split: 1, d: '哄睡後會分成兩隻小殭屍！' },
  mini:    { n: '小小殭屍', hp: 32, sp: 56, gold: 3, love: 'sweet', d: '從上下鋪跳下來的小不點。' },
  bubble:  { n: '泡泡殭屍', hp: 105, sp: 44, gold: 10, love: 'sour', immune: 1, d: '躲在夢泡泡裡，不怕冰也吹不動。' },
  clock:   { n: '鬧鐘殭屍', hp: 125, sp: 36, gold: 12, love: 'salty', haste: 1, d: '鬧鐘一響，旁邊的殭屍都會加速。' },
  boss:    { n: '大胃王', hp: 1300, sp: 20, gold: 80, love: 'sour', big: 1, bite: 5, d: '帶著刀叉和圍兜，一次吃掉 5 顆果子！' }
};
const F_ORDER = Object.keys(FOES);

// path 為轉角格子座標；block 為不能蓋的裝飾物
const LEVELS = [
  { n: '前院小徑', th: 'town', path: [[-1,1],[8,1],[8,4],[2,4]], block: [[0,5],[10,0],[5,5]], waves: 5, pool: ['cap'], tip: '點卡片再點空地種植物。荷葉婆婆會幫你收集露珠！' },
  { n: '紅磚花圃', th: 'brick', path: [[-1,4],[3,4],[3,1],[7,1],[7,4],[10,4]], block: [[0,0],[9,0],[5,5],[10,1]], waves: 6, pool: ['cap','slipper'], tip: '拖鞋殭屍跑很快，薄荷兄弟能讓牠慢下來。' },
  { n: '月光草地', th: 'park', path: [[-1,0],[9,0],[9,2],[1,2],[1,4],[10,4]], block: [[10,1],[0,3],[5,5],[8,5]], waves: 6, pool: ['cap','slipper','blanket'], tip: '點已經種好的植物，可以升級或收回。' },
  { n: '噴水庭院', th: 'plaza', path: [[-1,2],[2,2],[2,5],[5,5],[5,0],[8,0],[8,3],[10,3]], block: [[0,0],[0,5],[10,5],[3,0]], waves: 7, pool: ['cap','slipper','blanket','pillow'], tip: '枕頭會擋傷害，用一次香氣最濃的植物對付牠。' },
  { n: '夜間花市', th: 'market', path: [[5,-1],[5,1],[1,1],[1,4],[9,4],[9,1]], block: [[0,0],[10,5],[7,0],[3,5]], waves: 7, boss: 1, pool: ['cap','slipper','blanket','pillow'], tip: '大胃王要來了！最愛果香，繡球大砲也很有用。' },
  { n: '湖畔碼頭', th: 'dock', path: [[-1,5],[9,5],[9,3],[1,3],[1,1],[10,1]], block: [[0,0],[10,4],[5,0],[0,4]], waves: 8, pool: ['cap','slipper','blanket','pillow','twins'], tip: '上下鋪殭屍睡著後會變兩隻，檸檬小樹很適合。' },
  { n: '楓葉步道', th: 'maple', path: [[-1,0],[1,0],[1,4],[4,4],[4,1],[7,1],[7,4],[10,4]], block: [[0,5],[9,0],[10,1],[5,5]], waves: 8, pool: ['cap','slipper','pillow','twins','bubble'], tip: '泡泡殭屍不怕冰也吹不動，直接哄睡牠！' },
  { n: '雪地溫室', th: 'snow', path: [[11,0],[2,0],[2,2],[8,2],[8,4],[0,4]], block: [[0,0],[10,5],[0,2],[5,5]], waves: 9, pool: ['cap','slipper','blanket','twins','bubble','clock'], tip: '先解決鬧鐘殭屍，不然大家都會加速。' },
  { n: '觀星山丘', th: 'star', path: [[-1,3],[4,3],[4,0],[9,0],[9,5],[2,5]], block: [[0,0],[10,2],[0,5],[6,3]], waves: 8, pool: ['slipper','blanket','pillow','twins','bubble','clock'], tip: '燈籠草種在中間，可以幫到一圈夥伴。' },
  { n: '夢境花海', th: 'dream', path: [[-1,0],[10,0],[10,5],[0,5],[0,2],[7,2]], block: [[2,3],[8,4],[5,1]], waves: 10, boss: 2, pool: ['cap','slipper','blanket','pillow','twins','bubble','clock'], tip: '兩隻大胃王一起來！守住這關，就能前往遠方的花園。' },
  { n: '竹林小徑', th: 'bamboo', path: [[-1,2],[3,2],[3,0],[7,0],[7,5],[1,5]], block: [[0,0],[10,2],[9,5],[5,3]], waves: 8, pool: ['cap','slipper','pillow','twins','clock'], tip: '進入遠方的花園！出發前可以挑 8 種植物。' },
  { n: '貝殼沙灘', th: 'beach', path: [[11,5],[8,5],[8,1],[5,1],[5,4],[2,4],[2,0]], block: [[0,0],[10,1],[0,5],[6,5]], waves: 8, pool: ['slipper','cap','twins','bubble'], tip: '拖鞋殭屍特別多，讓牠們慢下來。' },
  { n: '螢光蘑菇洞', th: 'cave', path: [[2,-1],[2,3],[5,3],[5,1],[9,1],[9,5],[4,5]], block: [[0,1],[7,3],[0,5],[10,0]], waves: 8, pool: ['cap','blanket','pillow','bubble'], tip: '枕頭和棉被都很厚，找一次香氣很濃的植物。' },
  { n: '薰衣草田', th: 'lav', hp: 1.12, path: [[-1,0],[9,0],[9,3],[1,3],[1,5],[10,5]], block: [[10,1],[0,2],[5,1],[6,4]], waves: 9, pool: ['cap','twins','slipper','clock','blanket'], tip: '路很長，可以慢慢佈置。' },
  { n: '荷花池畔', th: 'pond', hp: 1.12, path: [[11,2],[7,2],[7,0],[1,0],[1,4],[5,4],[5,2]], block: [[10,0],[3,2],[9,5],[0,5]], waves: 9, boss: 1, pool: ['cap','pillow','twins','bubble','clock'], tip: '大胃王又來了，記得留露珠升級。' },
  { n: '櫻花隧道', th: 'sakura', path: [[-1,5],[2,5],[2,1],[4,1],[4,5],[7,5],[7,1],[10,1]], block: [[0,0],[10,4],[5,0],[0,3]], waves: 9, pool: ['slipper','blanket','pillow','bubble','clock'], tip: '彎道中間的格子，可以照顧到兩條路。' },
  { n: '沙漠綠洲', th: 'desert', hp: 1.15, path: [[5,6],[5,4],[1,4],[1,1],[9,1],[9,4],[7,4]], block: [[0,0],[3,2],[10,5],[10,0]], waves: 9, pool: ['cap','slipper','twins','blanket','clock'], tip: '殭屍從下面來！柚子爺爺滾起來很過癮。' },
  { n: '雲上菜園', th: 'sky', hp: 0.95, path: [[-1,3],[1,3],[1,0],[5,0],[5,5],[8,5],[8,2],[10,2]], block: [[3,3],[0,5],[10,5],[7,0]], waves: 10, pool: ['bubble','cap','pillow','twins','clock'], tip: '泡泡殭屍很多，果香最有用。' },
  { n: '極光雪原', th: 'aurora', path: [[11,1],[8,1],[8,4],[6,4],[6,0],[3,0],[3,5],[0,5]], block: [[0,0],[10,4],[1,2],[10,3]], waves: 10, pool: ['slipper','blanket','pillow','bubble','clock'], tip: '倒數第二關，好好搭配你的植物。' },
  { n: '月亮花園', th: 'moon', hp: 1.5, path: [[-1,5],[10,5],[10,0],[0,0],[0,3],[8,3]], block: [[2,1],[9,2],[5,4],[6,1]], waves: 11, boss: 3, pool: ['cap','slipper','blanket','pillow','twins','bubble','clock'], tip: '最後一關，三隻大胃王要來了！' }
];
// 每關開始可用的夥伴數量（依 T_ORDER）
const UNLOCK = [2, 3, 4, 5, 6, 7, 8, 9, 9, 10, 11, 12, 12, 13, 14, 14, 15, 16, 16, 16];

const DIFFS = {
  easy:   { n: '輕鬆', c: '#5fcfae', hp: .7, sp: .9, sugar: 1.3, cake: 15, d: '殭屍很好哄，適合小朋友' },
  normal: { n: '普通', c: '#6aa8f0', hp: 1, sp: 1, sugar: 1, cake: 10, d: '剛剛好的挑戰' },
  hard:   { n: '困難', c: '#ff9d3c', hp: 1.2, sp: 1.04, sugar: 1, cake: 7, d: '要好好搭配香味和升級' },
  insane: { n: '惡夢', c: '#ef5b6b', hp: 1.4, sp: 1.08, sugar: 1, cake: 4, d: '給高手的，不能漏掉幾隻' },
  custom: { n: '自訂', c: '#a884ec', d: '四個項目自己調' }
};
const CUSTOM = [
  { k: 'hp', n: '殭屍精神', v: [.5, .7, .85, 1, 1.2, 1.4, 1.7, 2], f: v => Math.round(v * 100) + '%' },
  { k: 'sp', n: '殭屍速度', v: [.7, .85, 1, 1.15, 1.3], f: v => Math.round(v * 100) + '%' },
  { k: 'sugar', n: '露珠收入', v: [.7, .85, 1, 1.25, 1.5, 2], f: v => Math.round(v * 100) + '%' },
  { k: 'cake', n: '果子數量', v: [1, 3, 5, 10, 15, 20, 30], f: v => v + ' 顆' }
];

let SAVE = { cleared: 0, stars: {}, dex: {}, fed: {}, diff: 'normal', custom: { hp: 1, sp: 1, sugar: 1, cake: 10 }, music: 2, sfx: 2, shake: true };
try { const s = JSON.parse(localStorage.getItem('nightsnack_v1') || 'null'); if (s) SAVE = Object.assign(SAVE, s); } catch (e) {}
function save() { try { localStorage.setItem('nightsnack_v1', JSON.stringify(SAVE)); } catch (e) {} }
const diffNow = () => SAVE.diff === 'custom' ? SAVE.custom : DIFFS[SAVE.diff];
const starsOf = (lv, d) => (SAVE.stars[d || SAVE.diff] || {})[lv] || 0;

// ---------- 聲音 ----------
let AC = null;
function initAudio() { if (!AC) try { AC = new (window.AudioContext || window.webkitAudioContext)(); } catch (e) {} if (AC && AC.state === 'suspended') AC.resume(); }
function tone(f, dur, type, vol, f2, at) {
  if (!AC || vol <= 0) return;
  const t = AC.currentTime + (at || 0), o = AC.createOscillator(), g = AC.createGain();
  o.type = type; o.frequency.setValueAtTime(f, t); if (f2) o.frequency.exponentialRampToValueAtTime(f2, t + dur);
  g.gain.setValueAtTime(.0001, t); g.gain.linearRampToValueAtTime(vol, t + .01); g.gain.exponentialRampToValueAtTime(.0004, t + dur);
  o.connect(g).connect(AC.destination); o.start(t); o.stop(t + dur + .02);
}
const lastSfx = {};
function sfx(k) {
  if (k !== 'no' && k !== 'tap') netLog(['x', k]);
  const v = SAVE.sfx / 2, n = performance.now(); if (!v || n - (lastSfx[k] || 0) < 60) return; lastSfx[k] = n;
  const s = (f, d, ty, vol, f2, at) => tone(f, d, ty, vol * v, f2, at);
  ({
    tap: () => s(620, .06, 'sine', .1, 820), no: () => s(210, .13, 'square', .04, 150),
    place: () => { s(260, .12, 'sine', .18, 480); s(780, .1, 'triangle', .06, 0, .08); },
    up: () => [523, 698, 880].forEach((f, i) => s(f, .14, 'triangle', .1, 0, i * .07)),
    sell: () => s(700, .14, 'triangle', .08, 350), hit: () => s(340, .05, 'triangle', .035, 220),
    full: () => { s(500, .12, 'sine', .06, 760); s(380, .2, 'sine', .05, 250, .1); },
    boom: () => s(150, .25, 'sine', .16, 60), puff: () => s(900, .2, 'sine', .04, 300),
    bite: () => { s(170, .1, 'square', .08, 100); s(130, .16, 'square', .08, 80, .12); },
    wave: () => { s(440, .14, 'triangle', .1); s(587, .22, 'triangle', .1, 0, .15); },
    star: () => s(1046, .25, 'triangle', .11, 1318), win: () => [392, 523, 587, 784].forEach((f, i) => s(f, .28, 'triangle', .12, 0, i * .13)),
    lose: () => [370, 311, 247].forEach((f, i) => s(f, .34, 'triangle', .12, 0, i * .2))
  })[k]();
}
// 自製搖籃曲風背景音樂（3/4 拍）
const MUS = { next: 0, i: 0 };
const TUNE = [65,0,69,72,0,0,70,0,67,64,0,0,62,0,65,69,0,67,65,0,0,0,0,0,70,0,74,72,0,69,67,0,70,69,0,0,64,0,67,70,69,67,65,0,0,0,0,0];
const LOW = [41,45,46,48,38,43,41,48,46,41,43,45,48,36,41,41];
function music() {
  if (!AC || !SAVE.music) { MUS.next = 0; return; }
  const now = AC.currentTime, v = SAVE.music / 2 * (VO.on ? .25 : 1), hz = n => 440 * Math.pow(2, (n - 69) / 12);
  if (MUS.next < now) MUS.next = now + .05;
  while (MUS.next < now + .25) {
    const at = MUS.next - now, i = MUS.i % 48, n = TUNE[i];
    if (n) tone(hz(n + 12), .5, 'sine', .035 * v, 0, at);
    if (i % 3 === 0) tone(hz(LOW[i / 3] + 12), .6, 'triangle', .04 * v, 0, at); else tone(hz(LOW[Math.floor(i / 3)] + 24), .18, 'sine', .012 * v, 0, at);
    MUS.next += .23; MUS.i++;
  }
}

// ---------- 圖鑑小故事 ----------
const STORY = {
  lily: '花園裡最早開的一朵。走路叮叮噹噹，躲貓貓從來沒贏過。', lotus: '戴著老花眼鏡，每天清晨數露珠，數到第三顆就打瞌睡。',
  mint: '哥哥怕熱，弟弟怕冷，擠在同一個花盆裡剛剛好。', foxtail: '其實是草，但牠堅持自己是貓，看到蝴蝶會忍不住撲過去。',
  puff: '打個噴嚏頭髮就會飛走，還好一個晚上就長回來了。', hydra: '心情會變色：平靜是藍的，害羞是紫的，得意就變成粉紅。',
  lemon: '看起來酸酸的，講話很甜。最喜歡把香氣傳給下一個人。', lantern: '怕黑，所以決定自己發光。有牠在，大家都特別安心。',
  morning: '每天天還沒亮就起來練習，鄰居都已經習慣了。', edel: '嘴上說不要靠近，其實偷偷幫每個人織了圍巾。',
  pomeg: '三姊妹共用一個腦袋想點子，但是搶著講話。', lavender: '全花園睡眠品質最好的人，連打呵欠都是香的。',
  clover: '第四片葉子是牠自己努力長出來的。', euca: '一天要睡二十個小時，醒著的四個小時也在發呆。',
  pomelo: '年輕時是滾坡大賽冠軍，獎盃現在拿來裝零食。', bamboo: '閉著眼睛也能命中，因為牠其實忘了睜開。',
  cap: '睡帽上的星星每晚會少一顆，牠還沒發現是自己吃掉的。', slipper: '左腳叫蹦蹦，右腳叫跳跳。牠一直以為是拖鞋自己在跑。',
  blanket: '從去年冬天就沒離開過這條棉被，口袋裡還藏著餅乾。', pillow: '抱著枕頭才敢出門，枕頭裡塞滿了偷摘的果子。',
  twins: '連夢遊都捨不得離開上下鋪，每晚猜拳決定誰睡上面。', mini: '抱著小熊到處跑，睡前一定要聽完三個故事。',
  bubble: '夢太大裝不下，就變成泡泡跑出來了，聞到檸檬會打噴嚏。', clock: '鬧鐘永遠快五分鐘，所以牠總是覺得自己遲到了。',
  boss: '夢裡在參加吃到飽大賽，已經連續衛冕一百個晚上。'
};
