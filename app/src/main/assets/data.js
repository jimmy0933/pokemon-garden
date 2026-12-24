'use strict';
// 宵夜小鎮：原創路線塔防。夢遊殭屍聞香而來，用甜點把牠們餵飽，牠們就會回去睡覺。
const COLS = 11, ROWS = 6, CELL = 72;

const FLAVORS = { sweet: ['甜', '#f07ba0'], cold: ['冰', '#4fa9e0'], salty: ['鹹', '#e09a2c'], sour: ['酸', '#7fb52e'] };

const TOWERS = {
  pudding: { n: '布丁投手', cost: 50, fl: 'sweet', range: 125, rate: .85, dmg: 16, d: '便宜可靠，丟焦糖球' },
  jar:     { n: '糖罐婆婆', cost: 60, gain: 11, every: 6.5, d: '不攻擊，定時產生砂糖' },
  ice:     { n: '雪糕兄弟', cost: 80, fl: 'cold', range: 122, rate: 1, dmg: 11, slow: 2, d: '冰冰涼涼，讓殭屍變慢' },
  popcorn: { n: '爆米花桶', cost: 95, fl: 'salty', range: 118, rate: .3, dmg: 8, d: '連射超快，怕厚枕頭' },
  cotton:  { n: '棉花糖雲', cost: 110, fl: 'sweet', range: 108, rate: 2.4, dmg: 14, push: 34, d: '一陣風把周圍殭屍吹退' },
  mochi:   { n: '麻糬大砲', cost: 150, fl: 'sweet', range: 215, rate: 2.1, dmg: 46, splash: 54, d: '射程最遠，落地會濺開' },
  soda:    { n: '檸檬汽水', cost: 130, fl: 'sour', range: 145, rate: 1.15, dmg: 22, chain: 3, d: '氣泡會連續彈到 3 隻' },
  candle:  { n: '蠟燭蛋糕', cost: 100, range: 112, boost: .25, d: '不攻擊，讓旁邊夥伴更快' }
};
const T_ORDER = Object.keys(TOWERS);
const LV_DMG = [1, 1.75, 2.9], LV_RANGE = [1, 1.1, 1.22];

const FOES = {
  cap:     { n: '睡帽殭屍', hp: 58, sp: 42, gold: 6, love: 'sweet', d: '最常見的夢遊客，走路搖搖晃晃。' },
  slipper: { n: '拖鞋殭屍', hp: 44, sp: 74, gold: 6, love: 'salty', d: '踩著兔子拖鞋滑行，速度很快。' },
  blanket: { n: '棉被殭屍', hp: 165, sp: 28, gold: 12, love: 'sour', d: '裹著棉被，慢吞吞但很會吃。' },
  pillow:  { n: '枕頭殭屍', hp: 100, sp: 36, gold: 10, armor: 5, love: 'cold', d: '枕頭會擋掉每次一點傷害，要用大份量。' },
  twins:   { n: '上下鋪殭屍', hp: 90, sp: 38, gold: 8, love: 'sweet', split: 1, d: '餵飽後會分成兩隻小殭屍！' },
  mini:    { n: '小小殭屍', hp: 32, sp: 56, gold: 3, love: 'sweet', d: '從上下鋪跳下來的小不點。' },
  bubble:  { n: '泡泡殭屍', hp: 105, sp: 44, gold: 10, love: 'sour', immune: 1, d: '躲在夢泡泡裡，不怕冰也吹不動。' },
  clock:   { n: '鬧鐘殭屍', hp: 125, sp: 36, gold: 12, love: 'salty', haste: 1, d: '鬧鐘一響，旁邊的殭屍都會加速。' },
  boss:    { n: '大胃王', hp: 1300, sp: 20, gold: 80, love: 'sour', big: 1, bite: 5, d: '帶著刀叉和圍兜，一次吃掉 5 片蛋糕！' }
};
const F_ORDER = Object.keys(FOES);

// path 為轉角格子座標；block 為不能蓋的裝飾物
const LEVELS = [
  { n: '麵包店門口', th: 'town', path: [[-1,1],[8,1],[8,4],[2,4]], block: [[0,5],[10,0],[5,5]], waves: 5, pool: ['cap'], tip: '點卡片再點空地放甜點。糖罐婆婆會幫你賺砂糖！' },
  { n: '紅磚小巷', th: 'brick', path: [[-1,4],[3,4],[3,1],[7,1],[7,4],[10,4]], block: [[0,0],[9,0],[5,5],[10,1]], waves: 6, pool: ['cap','slipper'], tip: '拖鞋殭屍跑很快，雪糕兄弟能讓牠慢下來。' },
  { n: '月光公園', th: 'park', path: [[-1,0],[9,0],[9,2],[1,2],[1,4],[10,4]], block: [[10,1],[0,3],[5,5],[8,5]], waves: 6, pool: ['cap','slipper','blanket'], tip: '點已經放好的甜點，可以升級或收回。' },
  { n: '噴水廣場', th: 'plaza', path: [[-1,2],[2,2],[2,5],[5,5],[5,0],[8,0],[8,3],[10,3]], block: [[0,0],[0,5],[10,5],[3,0]], waves: 7, pool: ['cap','slipper','blanket','pillow'], tip: '枕頭會擋傷害，用一口份量大的甜點對付牠。' },
  { n: '夜市大街', th: 'market', path: [[5,-1],[5,1],[1,1],[1,4],[9,4],[9,1]], block: [[0,0],[10,5],[7,0],[3,5]], waves: 7, boss: 1, pool: ['cap','slipper','blanket','pillow'], tip: '大胃王要來了！最愛酸味，麻糬大砲也很有用。' },
  { n: '港口碼頭', th: 'dock', path: [[-1,5],[9,5],[9,3],[1,3],[1,1],[10,1]], block: [[0,0],[10,4],[5,0],[0,4]], waves: 8, pool: ['cap','slipper','blanket','pillow','twins'], tip: '上下鋪殭屍餵飽後會變兩隻，汽水彈跳很適合。' },
  { n: '楓葉車站', th: 'maple', path: [[-1,0],[1,0],[1,4],[4,4],[4,1],[7,1],[7,4],[10,4]], block: [[0,5],[9,0],[10,1],[5,5]], waves: 8, pool: ['cap','slipper','pillow','twins','bubble'], tip: '泡泡殭屍不怕冰也吹不動，直接餵飽牠！' },
  { n: '雪山溫泉', th: 'snow', path: [[11,0],[2,0],[2,2],[8,2],[8,4],[0,4]], block: [[0,0],[10,5],[0,2],[5,5]], waves: 9, pool: ['cap','slipper','blanket','twins','bubble','clock'], tip: '先解決鬧鐘殭屍，不然大家都會加速。' },
  { n: '天文台', th: 'star', path: [[-1,3],[4,3],[4,0],[9,0],[9,5],[2,5]], block: [[0,0],[10,2],[0,5],[6,3]], waves: 8, pool: ['slipper','blanket','pillow','twins','bubble','clock'], tip: '蠟燭蛋糕放在中間，可以幫到一圈夥伴。' },
  { n: '夢境蛋糕山', th: 'dream', path: [[-1,0],[10,0],[10,5],[0,5],[0,2],[7,2]], block: [[2,3],[8,4],[5,1]], waves: 10, boss: 2, pool: ['cap','slipper','blanket','pillow','twins','bubble','clock'], tip: '最後一關，兩隻大胃王一起來！' }
];
// 每關開始可用的夥伴數量（依 T_ORDER）
const UNLOCK = [2, 3, 4, 5, 6, 7, 8, 8, 8, 8];

const DIFFS = {
  easy:   { n: '輕鬆', c: '#5fcfae', hp: .7, sp: .9, sugar: 1.3, cake: 15, d: '殭屍很好餵，適合小朋友' },
  normal: { n: '普通', c: '#6aa8f0', hp: 1, sp: 1, sugar: 1, cake: 10, d: '剛剛好的挑戰' },
  hard:   { n: '困難', c: '#ff9d3c', hp: 1.2, sp: 1.04, sugar: 1, cake: 7, d: '要好好搭配口味和升級' },
  insane: { n: '惡夢', c: '#ef5b6b', hp: 1.4, sp: 1.08, sugar: 1, cake: 4, d: '給高手的，不能漏掉幾隻' },
  custom: { n: '自訂', c: '#a884ec', d: '四個項目自己調' }
};
const CUSTOM = [
  { k: 'hp', n: '殭屍食量', v: [.5, .7, .85, 1, 1.2, 1.4, 1.7, 2], f: v => Math.round(v * 100) + '%' },
  { k: 'sp', n: '殭屍速度', v: [.7, .85, 1, 1.15, 1.3], f: v => Math.round(v * 100) + '%' },
  { k: 'sugar', n: '砂糖收入', v: [.7, .85, 1, 1.25, 1.5, 2], f: v => Math.round(v * 100) + '%' },
  { k: 'cake', n: '蛋糕片數', v: [1, 3, 5, 10, 15, 20, 30], f: v => v + ' 片' }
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
  const now = AC.currentTime, v = SAVE.music / 2, hz = n => 440 * Math.pow(2, (n - 69) / 12);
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
  pudding: '凌晨三點才睡飽的布丁。走路會抖，丟焦糖卻從來沒失手過。', jar: '戴著老花眼鏡的糖罐，記得鎮上每個人愛吃幾匙糖。',
  ice: '藍莓哥哥和草莓弟弟共用一支甜筒，每天都在吵誰先融化。', popcorn: '一興奮就停不下來，講話和爆米花一樣又快又多。',
  cotton: '輕到要綁在棒子上才不會飄走，打個噴嚏就能吹倒一排客人。', mochi: '看起來軟綿綿，其實是鎮上力氣最大的搗麻糬冠軍。',
  soda: '心情好的時候會冒泡泡，泡泡會自己找下一位客人。', candle: '每天都是牠的生日。有牠在旁邊，大家做事都特別起勁。',
  cap: '睡帽上的星星每晚會少一顆，牠還沒發現是自己吃掉的。', slipper: '左腳叫蹦蹦，右腳叫跳跳。牠一直以為是拖鞋自己在跑。',
  blanket: '從去年冬天就沒離開過這條棉被，口袋裡還藏著餅乾。', pillow: '抱著枕頭才敢出門，枕頭裡塞滿了牠存的宵夜。',
  twins: '連夢遊都捨不得離開上下鋪，每晚猜拳決定誰睡上面。', mini: '抱著小熊到處跑，睡前一定要聽完三個故事。',
  bubble: '夢太大裝不下，就變成泡泡跑出來了，碰到檸檬會打嗝。', clock: '鬧鐘永遠快五分鐘，所以牠總是覺得自己遲到了。',
  boss: '夢裡在參加吃到飽大賽，已經連續衛冕一百個晚上。'
};
