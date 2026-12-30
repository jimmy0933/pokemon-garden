'use strict';
// 晚安花園：左右對戰。植物守左邊的果樹，夢遊殭屍從右邊的夢境門一排一排走過來。
const COLS = 9, ROWS = 5, CELL = 84;

const FLAVORS = { sweet: ['花', '#f07ba0'], cold: ['薄荷', '#4fb9d8'], salty: ['草', '#a3c23f'], sour: ['果', '#f0b429'] };

// range 沒寫＝整排都打得到；hp 是被啃的耐力
const TOWERS = {
  lily:    { n: '鈴蘭妹妹', cost: 50, fl: 'sweet', rate: 1.4, dmg: 20, d: '便宜可靠，朝整排搖出小鈴鐺' },
  lotus:   { n: '荷葉婆婆', cost: 50, gain: 12, every: 7, d: '不攻擊，定時收集露珠' },
  taro:    { n: '芋頭大叔', cost: 60, wall: 1, hp: 1000, d: '不攻擊，皮超厚，擋在前面讓殭屍慢慢啃' },
  mint:    { n: '薄荷兄弟', cost: 90, fl: 'cold', rate: 1.5, dmg: 16, slow: 2.4, d: '涼涼的香氣，讓殭屍變慢' },
  foxtail: { n: '狗尾草貓', cost: 105, fl: 'salty', rate: .36, dmg: 8.5, d: '連射超快，怕厚枕頭' },
  puff:    { n: '蒲公英球', cost: 100, fl: 'sweet', range: 250, rate: 3.2, dmg: 26, push: 60, d: '一陣風把這排靠近的殭屍全吹退' },
  hydra:   { n: '繡球大砲', cost: 150, fl: 'sweet', rate: 2.8, dmg: 46, splash: 96, d: '拋出花球，落地會散開到旁邊幾排' },
  lemon:   { n: '檸檬小樹', cost: 135, fl: 'sour', rate: 1.9, dmg: 25, chain: 3, d: '果香會跳到附近 3 隻，也能跳到別排' },
  lantern: { n: '燈籠草', cost: 100, range: 132, area: 1, boost: .25, d: '不攻擊，照亮旁邊夥伴讓牠們更快' },
  morning: { n: '牽牛花號手', cost: 140, fl: 'sweet', range: 430, rate: 2.2, dmg: 34, beam: 1, d: '喇叭聲穿過這排前方所有殭屍' },
  edel:    { n: '雪絨花公主', cost: 125, fl: 'cold', range: 138, area: 1, rate: 2, dmg: 20, pulse: 1.4, d: '一圈冷香，讓周圍幾排殭屍一起變慢' },
  pomeg:   { n: '石榴三姊妹', cost: 145, fl: 'sour', rate: 1.6, dmg: 18, multi: 1, d: '一次朝三排各丟一顆' },
  lavender:{ n: '薰衣草姊姊', cost: 120, fl: 'salty', rate: 2.4, dmg: 28, stun: 1, d: '讓殭屍站著打瞌睡一下' },
  clover:  { n: '幸運草', cost: 90, fl: 'salty', rate: 1.5, dmg: 19, luck: .3, d: '這排哄睡的殭屍會給更多露珠' },
  mimosa:  { n: '含羞草妹妹', cost: 80, fl: 'cold', range: 76, rate: 15, dmg: 420, trap: 1, hp: 200, d: '殭屍一靠近就用力抱住哄睡，之後要休息 15 秒' },
  euca:    { n: '尤加利寶寶', cost: 110, fl: 'cold', rate: 1.7, dmg: 22, mark: .28, d: '讓殭屍全身放鬆，更容易哄睡' },
  pomelo:  { n: '柚子爺爺', cost: 165, fl: 'sour', rate: 4.2, dmg: 62, roll: 1, d: '沿著整排滾過去，一路撞到底' },
  bamboo:  { n: '竹子道長', cost: 175, fl: 'salty', rate: 2.8, dmg: 90, snipe: 1, d: '專找這排精神最好的，枕頭雨傘都擋不住' }
};
const T_ORDER = Object.keys(TOWERS);
const LV_DMG = [1, 1.75, 2.9], LV_RANGE = [1, 1.1, 1.22], LV_HP = [1, 1.6, 2.4], T_HP = 130;

// w：威脅值，決定一波派幾隻；eat：每秒啃掉的植物體力
const FOES = {
  cap:     { n: '睡帽殭屍', hp: 130, sp: 17, w: 1, gold: 5, love: 'sweet', d: '最常見的夢遊客，走路搖搖晃晃。' },
  slipper: { n: '拖鞋殭屍', hp: 95, sp: 31, w: 1.1, gold: 5, love: 'salty', d: '踩著兔子拖鞋滑行，速度很快。' },
  blanket: { n: '棉被殭屍', hp: 390, sp: 12, w: 2.2, gold: 11, love: 'sour', d: '裹著棉被，慢吞吞但精神很好。' },
  pillow:  { n: '枕頭殭屍', hp: 220, sp: 15, w: 1.8, gold: 9, armor: 6, love: 'cold', d: '枕頭會擋掉每次一點傷害，要用濃一點的香氣。' },
  tramp:   { n: '彈簧殭屍', hp: 150, sp: 25, w: 1.7, gold: 9, jump: 1, love: 'cold', d: '穿著彈簧鞋，會跳過遇到的第一株植物！' },
  twins:   { n: '上下鋪殭屍', hp: 210, sp: 16, w: 2, gold: 8, love: 'sweet', split: 1, d: '哄睡後會分成兩隻小殭屍！' },
  mini:    { n: '小小殭屍', hp: 55, sp: 24, w: .5, gold: 2, love: 'sweet', d: '從上下鋪跳下來的小不點。' },
  bubble:  { n: '泡泡殭屍', hp: 240, sp: 18, w: 1.9, gold: 9, love: 'sour', immune: 1, d: '躲在夢泡泡裡，不怕冰、吹不動也不會打瞌睡。' },
  umbrella:{ n: '雨傘殭屍', hp: 130, sp: 16, w: 1.9, gold: 9, shield: 190, love: 'sweet', d: '雨傘擋住正面的香氣。花球、果香、喇叭聲能繞過去。' },
  clock:   { n: '鬧鐘殭屍', hp: 250, sp: 15, w: 2.2, gold: 11, love: 'salty', haste: 1, d: '鬧鐘一響，附近的殭屍都會加速。' },
  cloud:   { n: '雲朵殭屍', hp: 145, sp: 18, w: 1.9, gold: 10, fly: 1, love: 'cold', d: '坐在雲上飄過來，植物擋不住牠！' },
  snore:   { n: '打呼殭屍', hp: 230, sp: 14, w: 2.2, gold: 11, love: 'salty', nap: 6, d: '打呼聲會讓前面的植物跟著睡著 3 秒。' },
  milk:    { n: '牛奶殭屍', hp: 210, sp: 15, w: 2.2, gold: 11, love: 'sour', heal: 4, d: '請旁邊的殭屍喝熱牛奶，讓牠們恢復精神。' },
  ghost:   { n: '床單殭屍', hp: 175, sp: 17, w: 2, gold: 11, love: 'sweet', fade: 1, d: '披著床單，隔一陣子就會變透明，暫時打不到。' },
  music:   { n: '音樂盒殭屍', hp: 270, sp: 13, w: 2.8, gold: 14, love: 'sour', call: 9, d: '轉動音樂盒，就會叫小小殭屍過來。' },
  bed:     { n: '滑輪床殭屍', hp: 430, sp: 14, w: 3.4, gold: 16, love: 'salty', eat: 420, heavy: 1, d: '推著有輪子的床，植物一下就被壓扁！' },
  boss:    { n: '大胃王', hp: 2300, sp: 8, w: 14, gold: 60, love: 'sour', big: 1, bite: 5, eat: 110, d: '帶著刀叉和圍兜，一次吃掉 5 顆果子！' },
  duke:    { n: '失眠伯爵', hp: 2000, sp: 8, w: 14, gold: 60, love: 'cold', big: 1, bite: 5, eat: 60, call: 10, nap: 7, d: '從來睡不著，會叫來小小殭屍，還讓植物打瞌睡。' }
};
const F_ORDER = Object.keys(FOES);

// block 為不能種的石頭格；rows 沒寫就是五排全開
const LEVELS = [
  { n: '前院小徑', th: 'town', waves: 4, rows: [1, 2, 3], pool: ['cap'], tip: '點卡片再點空地種植物。先種荷葉婆婆收集露珠，再種鈴蘭妹妹！' },
  { n: '紅磚花圃', th: 'brick', waves: 5, pool: ['cap', 'slipper'], tip: '芋頭大叔很耐啃，種在前面保護後面的夥伴。' },
  { n: '月光草地', th: 'park', waves: 6, pool: ['cap', 'slipper', 'blanket'], tip: '點已經種好的植物，可以升級或收回。' },
  { n: '噴水庭院', th: 'plaza', waves: 6, pool: ['cap', 'slipper', 'pillow', 'blanket'], tip: '枕頭會擋傷害，用一次香氣最濃的植物對付牠。' },
  { n: '夜間花市', th: 'market', waves: 7, boss: ['boss'], block: [[4,0],[4,4]], pool: ['cap', 'slipper', 'pillow', 'tramp'], tip: '大胃王要來了！彈簧殭屍會跳過第一株植物，後面也要有人守。' },
  { n: '湖畔碼頭', th: 'dock', waves: 7, pool: ['cap', 'tramp', 'blanket', 'twins'], tip: '上下鋪殭屍睡著後會變兩隻，留一點火力。' },
  { n: '楓葉步道', th: 'maple', waves: 7, block: [[3,2],[6,1]], pool: ['cap', 'slipper', 'pillow', 'twins', 'bubble'], tip: '泡泡殭屍不怕冰也吹不動，直接哄睡牠！' },
  { n: '雪地溫室', th: 'snow', waves: 8, block: [[2,0],[2,4],[6,2]], pool: ['cap', 'blanket', 'twins', 'bubble', 'umbrella'], tip: '雨傘會擋住正面的香氣，繡球大砲可以從上面丟進去。' },
  { n: '觀星山丘', th: 'star', waves: 8, block: [[5,1],[5,3]], pool: ['slipper', 'pillow', 'tramp', 'umbrella', 'clock'], tip: '先解決鬧鐘殭屍，不然大家都會加速。' },
  { n: '夢境花海', th: 'dream', waves: 9, boss: ['boss', 'boss'], block: [[4,2],[7,0],[7,4]], pool: ['cap', 'blanket', 'twins', 'bubble', 'clock', 'cloud'], tip: '雲朵殭屍會飄過所有植物，靠射程長的夥伴攔住牠！' },
  { n: '竹林小徑', th: 'bamboo', waves: 8, pool: ['cap', 'slipper', 'pillow', 'tramp', 'snore'], tip: '進入遠方的花園！打呼殭屍會讓植物睡著。' },
  { n: '貝殼沙灘', th: 'beach', waves: 8, block: [[3,1],[3,3],[6,2]], pool: ['slipper', 'cap', 'cloud', 'twins', 'milk'], tip: '牛奶殭屍會幫大家補精神，優先哄睡牠。' },
  { n: '螢光蘑菇洞', th: 'cave', waves: 8, block: [[7,1],[7,3]], pool: ['cap', 'blanket', 'pillow', 'bubble', 'ghost'], tip: '床單殭屍變透明時打不到，用芋頭大叔拖住牠。' },
  { n: '薰衣草田', th: 'lav', waves: 9, block: [[2,2],[5,0],[5,4]], pool: ['cap', 'twins', 'umbrella', 'clock', 'music'], tip: '音樂盒殭屍會一直叫小朋友來，別讓牠站太久。' },
  { n: '荷花池畔', th: 'pond', waves: 9, boss: ['duke'], pool: ['cap', 'tramp', 'bubble', 'snore', 'milk'], tip: '失眠伯爵登場！牠會讓植物打瞌睡。' },
  { n: '櫻花隧道', th: 'sakura', waves: 9, block: [[4,1],[4,3]], pool: ['slipper', 'blanket', 'ghost', 'cloud', 'bed'], tip: '滑輪床會直接壓扁植物，在牠靠近前哄睡牠！' },
  { n: '沙漠綠洲', th: 'desert', waves: 9, block: [[3,0],[6,4],[5,2]], pool: ['cap', 'slipper', 'umbrella', 'tramp', 'music', 'bed'], tip: '含羞草妹妹很適合對付單獨走來的大塊頭。' },
  { n: '雲上菜園', th: 'sky', waves: 10, block: [[2,1],[2,3],[7,2]], pool: ['cloud', 'bubble', 'cap', 'pillow', 'milk', 'clock'], tip: '到處都是雲朵殭屍，每一排都要有夥伴守著。' },
  { n: '極光雪原', th: 'aurora', waves: 10, block: [[6,0],[6,4],[4,2]], pool: ['blanket', 'ghost', 'snore', 'umbrella', 'music', 'bed'], tip: '倒數第二關，好好搭配你的植物。' },
  { n: '月亮花園', th: 'moon', waves: 11, boss: ['boss', 'duke'], block: [[5,2],[3,1],[3,3]], pool: ['cap', 'slipper', 'tramp', 'cloud', 'ghost', 'milk', 'bed', 'music'], tip: '最後一關，大胃王和失眠伯爵一起來了！' }
];
// 每關開始可用的夥伴數量（依 T_ORDER）
const UNLOCK = [2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 14, 15, 16, 17, 17, 18, 18];

// amt：能帶幾種植物，也會影響每關出現幾種殭屍
const DIFFS = {
  easy:   { n: '輕鬆', c: '#5fcfae', hp: .7, sp: .9, sugar: 1.3, cake: 15, amt: 4, d: '殭屍很好哄，適合小朋友' },
  normal: { n: '普通', c: '#6aa8f0', hp: 1, sp: 1, sugar: 1, cake: 10, amt: 8, d: '剛剛好的挑戰' },
  hard:   { n: '困難', c: '#ff9d3c', hp: 1.12, sp: 1.02, sugar: 1, cake: 7, amt: 12, d: '要好好搭配香味和升級' },
  insane: { n: '惡夢', c: '#ef5b6b', hp: 1.3, sp: 1.08, sugar: 1, cake: 4, amt: 16, d: '給高手的，不能漏掉幾隻' },
  custom: { n: '自訂', c: '#a884ec', d: '五個項目自己調' }
};
const CUSTOM = [
  { k: 'hp', n: '殭屍精神', v: [.5, .7, .85, 1, 1.2, 1.4, 1.7, 2], f: v => Math.round(v * 100) + '%' },
  { k: 'sp', n: '殭屍速度', v: [.7, .85, 1, 1.15, 1.3], f: v => Math.round(v * 100) + '%' },
  { k: 'sugar', n: '露珠收入', v: [.7, .85, 1, 1.25, 1.5, 2], f: v => Math.round(v * 100) + '%' },
  { k: 'cake', n: '果子數量', v: [1, 3, 5, 10, 15, 20, 30], f: v => v + ' 顆' },
  { k: 'amt', n: '角色數量', v: [4, 6, 8, 10, 12, 14, 16], f: v => v + ' 種' }
];

let SAVE = { cleared: 0, stars: {}, dex: {}, fed: {}, diff: 'normal', custom: { hp: 1, sp: 1, sugar: 1, cake: 10, amt: 8 }, music: 2, sfx: 2, shake: true };
try { const s = JSON.parse(localStorage.getItem('nightsnack_v1') || 'null'); if (s) SAVE = Object.assign(SAVE, s); } catch (e) {}
if (!(SAVE.custom.amt >= 4)) SAVE.custom.amt = 8;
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
    crunch: () => s(240, .06, 'square', .03, 150), sell: () => s(700, .14, 'triangle', .08, 350), hit: () => s(340, .05, 'triangle', .035, 220),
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
  taro: '泥土裡睡了一整個冬天，練出一身厚皮，最怕被說要煮成甜湯。', mimosa: '很怕生，一被碰到就會把人緊緊抱住，然後害羞得躲起來。',
  cap: '睡帽上的星星每晚會少一顆，牠還沒發現是自己吃掉的。', slipper: '左腳叫蹦蹦，右腳叫跳跳。牠一直以為是拖鞋自己在跑。',
  blanket: '從去年冬天就沒離開過這條棉被，口袋裡還藏著餅乾。', pillow: '抱著枕頭才敢出門，枕頭裡塞滿了偷摘的果子。',
  twins: '連夢遊都捨不得離開上下鋪，每晚猜拳決定誰睡上面。', mini: '抱著小熊到處跑，睡前一定要聽完三個故事。',
  bubble: '夢太大裝不下，就變成泡泡跑出來了，聞到檸檬會打噴嚏。', clock: '鬧鐘永遠快五分鐘，所以牠總是覺得自己遲到了。',
  tramp: '床墊太彈了，某天晚上一翻身就彈出家門，到現在還停不下來。', umbrella: '夢到下雨就撐傘出門，雖然外面從來沒下過雨。',
  cloud: '躺在雲上最舒服，唯一的煩惱是不知道怎麼下來。', snore: '打呼聲大到連自己都要戴眼罩。隔壁的貓已經搬家了。',
  milk: '相信一杯熱牛奶能解決所有問題，隨身帶著一整壺。', ghost: '其實很怕鬼，所以決定自己先扮成鬼。',
  music: '音樂盒只有一首歌，牠聽了三千遍還是會跟著哼。', bed: '懶得下床，乾脆幫床裝上輪子，去哪裡都躺著。',
  duke: '數羊數到第九萬隻，羊都睡著了，只有牠還醒著。',
  boss: '夢裡在參加吃到飽大賽，已經連續衛冕一百個晚上。'
};

// 角色定位：[名稱, 顏色, 說明]
const ROLES = {
  atk:  ['攻擊', '#ff9a8a', '主要負責把殭屍哄睡'],
  ctrl: ['控制', '#8fd0f0', '拖慢、推開或定住殭屍'],
  def:  ['防守', '#d9b48a', '擋在前面給殭屍啃'],
  sup:  ['輔助', '#c9b0f2', '幫忙收集露珠或讓夥伴更強'],
  zatk: ['進攻', '#ff9a8a', '靠速度、數量或蠻力往前衝'],
  zdef: ['防護', '#8fd0f0', '很難哄睡，走在前面擋香氣'],
  zjmp: ['突破', '#a8dc86', '直接越過前排植物'],
  zsup: ['輔助', '#c9b0f2', '幫同伴或干擾植物'],
  zbig: ['頭目', '#ffc94a', '又壯又會吃的大塊頭']
};
const ROLE = {}; Object.entries({
  atk: 'lily foxtail hydra lemon morning pomeg mimosa pomelo bamboo', ctrl: 'mint puff edel lavender', def: 'taro', sup: 'lotus lantern clover euca',
  zatk: 'cap slipper twins mini bed', zdef: 'blanket pillow bubble umbrella ghost', zjmp: 'tramp cloud', zsup: 'clock snore milk music', zbig: 'boss duke'
}).forEach(([r, v]) => v.split(' ').forEach(k => { ROLE[k] = r; }));
