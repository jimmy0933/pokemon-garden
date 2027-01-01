package com.jimmy.pokemongarden

// 晚安花園的資料表：植物、殭屍、關卡、難度與文字。

const val COLS = 9.0
const val ROWS = 5.0
const val CELL = 84.0

class Flavor(val n: String, val c: Int)
val FLAVORS = mapOf("sweet" to Flavor("花", rgb(0xF07BA0)), "cold" to Flavor("薄荷", rgb(0x4FB9D8)), "salty" to Flavor("草", rgb(0xA3C23F)), "sour" to Flavor("果", rgb(0xF0B429)))

/** 植物。range 為 0＝整排都打得到；hp 是被啃的耐力。 */
interface Who { val n: String; val d: String; val scent: String? }
class Plant(
    override val n: String, val cost: Double, override val d: String, val fl: String? = null, val rate: Double = 0.0, val dmg: Double = 0.0, val range: Double = 0.0, val hp: Double = 0.0, val gain: Double = 0.0, val every: Double = 0.0,
    val slow: Double = 0.0, val push: Double = 0.0, val splash: Double = 0.0, val chain: Double = 0.0, val boost: Double = 0.0, val pulse: Double = 0.0, val stun: Double = 0.0, val luck: Double = 0.0, val mark: Double = 0.0,
    val wall: Boolean = false, val area: Boolean = false, val beam: Boolean = false, val multi: Boolean = false, val trap: Boolean = false, val roll: Boolean = false, val snipe: Boolean = false
) : Who { override val scent get() = fl }
val TOWERS = linkedMapOf(
    "lily" to Plant(n = "鈴蘭妹妹", cost = 50.0, fl = "sweet", rate = 1.4, dmg = 20.0, d = "便宜可靠，朝整排搖出小鈴鐺"),
    "lotus" to Plant(n = "荷葉婆婆", cost = 50.0, gain = 12.0, every = 7.0, d = "不攻擊，定時收集露珠"),
    "taro" to Plant(n = "芋頭大叔", cost = 60.0, wall = true, hp = 1000.0, d = "不攻擊，皮超厚，擋在前面讓殭屍慢慢啃"),
    "mint" to Plant(n = "薄荷兄弟", cost = 90.0, fl = "cold", rate = 1.5, dmg = 16.0, slow = 2.4, d = "涼涼的香氣，讓殭屍變慢"),
    "foxtail" to Plant(n = "狗尾草貓", cost = 105.0, fl = "salty", rate = 0.36, dmg = 8.5, d = "連射超快，怕厚枕頭"),
    "puff" to Plant(n = "蒲公英球", cost = 100.0, fl = "sweet", range = 250.0, rate = 3.2, dmg = 26.0, push = 60.0, d = "一陣風把這排靠近的殭屍全吹退"),
    "hydra" to Plant(n = "繡球大砲", cost = 150.0, fl = "sweet", rate = 2.8, dmg = 46.0, splash = 96.0, d = "拋出花球，落地會散開到旁邊幾排"),
    "lemon" to Plant(n = "檸檬小樹", cost = 135.0, fl = "sour", rate = 1.9, dmg = 25.0, chain = 3.0, d = "果香會跳到附近 3 隻，也能跳到別排"),
    "lantern" to Plant(n = "燈籠草", cost = 100.0, range = 132.0, area = true, boost = 0.25, d = "不攻擊，照亮旁邊夥伴讓牠們更快"),
    "morning" to Plant(n = "牽牛花號手", cost = 140.0, fl = "sweet", range = 430.0, rate = 2.2, dmg = 34.0, beam = true, d = "喇叭聲穿過這排前方所有殭屍"),
    "edel" to Plant(n = "雪絨花公主", cost = 125.0, fl = "cold", range = 138.0, area = true, rate = 2.0, dmg = 20.0, pulse = 1.4, d = "一圈冷香，讓周圍幾排殭屍一起變慢"),
    "pomeg" to Plant(n = "石榴三姊妹", cost = 145.0, fl = "sour", rate = 1.6, dmg = 18.0, multi = true, d = "一次朝三排各丟一顆"),
    "lavender" to Plant(n = "薰衣草姊姊", cost = 120.0, fl = "salty", rate = 2.4, dmg = 28.0, stun = 1.0, d = "讓殭屍站著打瞌睡一下"),
    "clover" to Plant(n = "幸運草", cost = 90.0, fl = "salty", rate = 1.5, dmg = 19.0, luck = 0.3, d = "這排哄睡的殭屍會給更多露珠"),
    "mimosa" to Plant(n = "含羞草妹妹", cost = 80.0, fl = "cold", range = 76.0, rate = 15.0, dmg = 420.0, trap = true, hp = 200.0, d = "殭屍一靠近就用力抱住哄睡，之後要休息 15 秒"),
    "euca" to Plant(n = "尤加利寶寶", cost = 110.0, fl = "cold", rate = 1.7, dmg = 22.0, mark = 0.28, d = "讓殭屍全身放鬆，更容易哄睡"),
    "pomelo" to Plant(n = "柚子爺爺", cost = 165.0, fl = "sour", rate = 4.2, dmg = 62.0, roll = true, d = "沿著整排滾過去，一路撞到底"),
    "bamboo" to Plant(n = "竹子道長", cost = 175.0, fl = "salty", rate = 2.8, dmg = 90.0, snipe = true, d = "專找這排精神最好的，枕頭雨傘都擋不住")
)
val T_ORDER = TOWERS.keys.toList()
val LV_DMG = a(1.0, 1.75, 2.9)
val LV_RANGE = a(1.0, 1.1, 1.22)
val LV_HP = a(1.0, 1.6, 2.4)
const val T_HP = 130.0

/** 殭屍。w：威脅值，決定一波派幾隻；eat：每秒啃掉的植物體力。 */
class Zombie(
    override val n: String, val hp: Double, val sp: Double, val w: Double, val gold: Double, val love: String, override val d: String, val armor: Double = 0.0, val shield: Double = 0.0, val nap: Double = 0.0, val heal: Double = 0.0, val call: Double = 0.0,
    val eat: Double = 24.0, val bite: Double = 1.0, val jump: Boolean = false, val split: Boolean = false, val immune: Boolean = false, val haste: Boolean = false, val fly: Boolean = false, val fade: Boolean = false, val heavy: Boolean = false, val big: Boolean = false
) : Who { override val scent get() = love }
val FOES = linkedMapOf(
    "cap" to Zombie(n = "睡帽殭屍", hp = 130.0, sp = 17.0, w = 1.0, gold = 5.0, love = "sweet", d = "最常見的夢遊客，走路搖搖晃晃。"),
    "slipper" to Zombie(n = "拖鞋殭屍", hp = 95.0, sp = 31.0, w = 1.1, gold = 5.0, love = "salty", d = "踩著兔子拖鞋滑行，速度很快。"),
    "blanket" to Zombie(n = "棉被殭屍", hp = 390.0, sp = 12.0, w = 2.2, gold = 11.0, love = "sour", d = "裹著棉被，慢吞吞但精神很好。"),
    "pillow" to Zombie(n = "枕頭殭屍", hp = 220.0, sp = 15.0, w = 1.8, gold = 9.0, armor = 6.0, love = "cold", d = "枕頭會擋掉每次一點傷害，要用濃一點的香氣。"),
    "tramp" to Zombie(n = "彈簧殭屍", hp = 150.0, sp = 25.0, w = 1.7, gold = 9.0, jump = true, love = "cold", d = "穿著彈簧鞋，會跳過遇到的第一株植物！"),
    "twins" to Zombie(n = "上下鋪殭屍", hp = 210.0, sp = 16.0, w = 2.0, gold = 8.0, love = "sweet", split = true, d = "哄睡後會分成兩隻小殭屍！"),
    "mini" to Zombie(n = "小小殭屍", hp = 55.0, sp = 24.0, w = 0.5, gold = 2.0, love = "sweet", d = "從上下鋪跳下來的小不點。"),
    "bubble" to Zombie(n = "泡泡殭屍", hp = 240.0, sp = 18.0, w = 1.9, gold = 9.0, love = "sour", immune = true, d = "躲在夢泡泡裡，不怕冰、吹不動也不會打瞌睡。"),
    "umbrella" to Zombie(n = "雨傘殭屍", hp = 130.0, sp = 16.0, w = 1.9, gold = 9.0, shield = 190.0, love = "sweet", d = "雨傘擋住正面的香氣。花球、果香、喇叭聲能繞過去。"),
    "clock" to Zombie(n = "鬧鐘殭屍", hp = 250.0, sp = 15.0, w = 2.2, gold = 11.0, love = "salty", haste = true, d = "鬧鐘一響，附近的殭屍都會加速。"),
    "cloud" to Zombie(n = "雲朵殭屍", hp = 145.0, sp = 18.0, w = 1.9, gold = 10.0, fly = true, love = "cold", d = "坐在雲上飄過來，植物擋不住牠！"),
    "snore" to Zombie(n = "打呼殭屍", hp = 230.0, sp = 14.0, w = 2.2, gold = 11.0, love = "salty", nap = 6.0, d = "打呼聲會讓前面的植物跟著睡著 3 秒。"),
    "milk" to Zombie(n = "牛奶殭屍", hp = 210.0, sp = 15.0, w = 2.2, gold = 11.0, love = "sour", heal = 4.0, d = "請旁邊的殭屍喝熱牛奶，讓牠們恢復精神。"),
    "ghost" to Zombie(n = "床單殭屍", hp = 175.0, sp = 17.0, w = 2.0, gold = 11.0, love = "sweet", fade = true, d = "披著床單，隔一陣子就會變透明，暫時打不到。"),
    "music" to Zombie(n = "音樂盒殭屍", hp = 270.0, sp = 13.0, w = 2.8, gold = 14.0, love = "sour", call = 9.0, d = "轉動音樂盒，就會叫小小殭屍過來。"),
    "bed" to Zombie(n = "滑輪床殭屍", hp = 430.0, sp = 14.0, w = 3.4, gold = 16.0, love = "salty", eat = 420.0, heavy = true, d = "推著有輪子的床，植物一下就被壓扁！"),
    "boss" to Zombie(n = "大胃王", hp = 2300.0, sp = 8.0, w = 14.0, gold = 60.0, love = "sour", big = true, bite = 5.0, eat = 110.0, d = "帶著大叉子和圍兜，一次吃掉 5 顆果子！"),
    "duke" to Zombie(n = "失眠伯爵", hp = 2000.0, sp = 8.0, w = 14.0, gold = 60.0, love = "cold", big = true, bite = 5.0, eat = 60.0, call = 10.0, nap = 7.0, d = "從來睡不著，會叫來小小殭屍，還讓植物打瞌睡。")
)
val F_ORDER = FOES.keys.toList()

/** 關卡。block 為不能種的石頭格；rows 是開放的排。 */
class Level(val n: String, val th: String, val waves: Double, val pool: List<String>, val tip: String, val rows: List<Double> = listOf(0.0, 1.0, 2.0, 3.0, 4.0), val block: List<DoubleArray> = emptyList(), val boss: List<String> = emptyList())
val LEVELS = listOf(
    Level("前院小徑", "town", 4.0, listOf("cap"), "點卡片再點空地種植物。先種荷葉婆婆收集露珠，再種鈴蘭妹妹！", rows = listOf(1.0, 2.0, 3.0)),
    Level("紅磚花圃", "brick", 5.0, listOf("cap", "slipper"), "芋頭大叔很耐啃，種在前面保護後面的夥伴。"),
    Level("月光草地", "park", 6.0, listOf("cap", "slipper", "blanket"), "點已經種好的植物，可以升級或收回。"),
    Level("噴水庭院", "plaza", 6.0, listOf("cap", "slipper", "pillow", "blanket"), "枕頭會擋傷害，用一次香氣最濃的植物對付牠。"),
    Level("夜間花市", "market", 7.0, listOf("cap", "slipper", "pillow", "tramp"), "大胃王要來了！彈簧殭屍會跳過第一株植物，後面也要有人守。", block = listOf(a(4.0, 0.0), a(4.0, 4.0)), boss = listOf("boss")),
    Level("湖畔碼頭", "dock", 7.0, listOf("cap", "tramp", "blanket", "twins"), "上下鋪殭屍睡著後會變兩隻，留一點火力。"),
    Level("楓葉步道", "maple", 7.0, listOf("cap", "slipper", "pillow", "twins", "bubble"), "泡泡殭屍不怕冰也吹不動，直接哄睡牠！", block = listOf(a(3.0, 2.0), a(6.0, 1.0))),
    Level("雪地溫室", "snow", 8.0, listOf("cap", "blanket", "twins", "bubble", "umbrella"), "雨傘會擋住正面的香氣，繡球大砲可以從上面丟進去。", block = listOf(a(2.0, 0.0), a(2.0, 4.0), a(6.0, 2.0))),
    Level("觀星山丘", "star", 8.0, listOf("slipper", "pillow", "tramp", "umbrella", "clock"), "先解決鬧鐘殭屍，不然大家都會加速。", block = listOf(a(5.0, 1.0), a(5.0, 3.0))),
    Level("夢境花海", "dream", 9.0, listOf("cap", "blanket", "twins", "bubble", "clock", "cloud"), "雲朵殭屍會飄過所有植物，靠射程長的夥伴攔住牠！", block = listOf(a(4.0, 2.0), a(7.0, 0.0), a(7.0, 4.0)), boss = listOf("boss", "boss")),
    Level("竹林小徑", "bamboo", 8.0, listOf("cap", "slipper", "pillow", "tramp", "snore"), "進入遠方的花園！打呼殭屍會讓植物睡著。"),
    Level("貝殼沙灘", "beach", 8.0, listOf("slipper", "cap", "cloud", "twins", "milk"), "牛奶殭屍會幫大家補精神，優先哄睡牠。", block = listOf(a(3.0, 1.0), a(3.0, 3.0), a(6.0, 2.0))),
    Level("螢光蘑菇洞", "cave", 8.0, listOf("cap", "blanket", "pillow", "bubble", "ghost"), "床單殭屍變透明時打不到，用芋頭大叔拖住牠。", block = listOf(a(7.0, 1.0), a(7.0, 3.0))),
    Level("薰衣草田", "lav", 9.0, listOf("cap", "twins", "umbrella", "clock", "music"), "音樂盒殭屍會一直叫小朋友來，別讓牠站太久。", block = listOf(a(2.0, 2.0), a(5.0, 0.0), a(5.0, 4.0))),
    Level("荷花池畔", "pond", 9.0, listOf("cap", "tramp", "bubble", "snore", "milk"), "失眠伯爵登場！牠會讓植物打瞌睡。", boss = listOf("duke")),
    Level("櫻花隧道", "sakura", 9.0, listOf("slipper", "blanket", "ghost", "cloud", "bed"), "滑輪床會直接壓扁植物，在牠靠近前哄睡牠！", block = listOf(a(4.0, 1.0), a(4.0, 3.0))),
    Level("沙漠綠洲", "desert", 9.0, listOf("cap", "slipper", "umbrella", "tramp", "music", "bed"), "含羞草妹妹很適合對付單獨走來的大塊頭。", block = listOf(a(3.0, 0.0), a(6.0, 4.0), a(5.0, 2.0))),
    Level("雲上菜園", "sky", 10.0, listOf("cloud", "bubble", "cap", "pillow", "milk", "clock"), "到處都是雲朵殭屍，每一排都要有夥伴守著。", block = listOf(a(2.0, 1.0), a(2.0, 3.0), a(7.0, 2.0))),
    Level("極光雪原", "aurora", 10.0, listOf("blanket", "ghost", "snore", "umbrella", "music", "bed"), "倒數第二關，好好搭配你的植物。", block = listOf(a(6.0, 0.0), a(6.0, 4.0), a(4.0, 2.0))),
    Level("月亮花園", "moon", 11.0, listOf("cap", "slipper", "tramp", "cloud", "ghost", "milk", "bed", "music"), "最後一關，大胃王和失眠伯爵一起來了！", block = listOf(a(5.0, 2.0), a(3.0, 1.0), a(3.0, 3.0)), boss = listOf("boss", "duke"))
)
/** 每關開始可用的夥伴數量（依 T_ORDER）。 */
val UNLOCK = intArrayOf(2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 14, 15, 16, 17, 17, 18, 18)

/** 難度。amt：能帶幾種植物，也會影響每關出現幾種殭屍。 */
class Diff(val hp: Double, val sp: Double, val sugar: Double, val cake: Double, val amt: Double)
class DiffCard(val n: String, val c: Int, val d: String, val v: Diff?)
val DIFFS = linkedMapOf(
    "easy" to DiffCard("輕鬆", rgb(0x5FCFAE), "殭屍很好哄，適合小朋友", Diff(0.7, 0.9, 1.3, 15.0, 4.0)),
    "normal" to DiffCard("普通", rgb(0x6AA8F0), "剛剛好的挑戰", Diff(1.0, 1.0, 1.0, 10.0, 8.0)),
    "hard" to DiffCard("困難", rgb(0xFF9D3C), "要好好搭配香味和升級", Diff(1.12, 1.02, 1.0, 7.0, 12.0)),
    "insane" to DiffCard("惡夢", rgb(0xEF5B6B), "給高手的，不能漏掉幾隻", Diff(1.3, 1.08, 1.0, 4.0, 16.0)),
    "custom" to DiffCard("自訂", rgb(0xA884EC), "五個項目自己調", null)
)
class Knob(val k: String, val n: String, val v: DoubleArray, val f: (Double) -> String)
val CUSTOM = listOf(
    Knob("hp", "殭屍精神", a(.5, .7, .85, 1.0, 1.2, 1.4, 1.7, 2.0)) { s(jround(it * 100)) + "%" },
    Knob("sp", "殭屍速度", a(.7, .85, 1.0, 1.15, 1.3)) { s(jround(it * 100)) + "%" },
    Knob("sugar", "露珠收入", a(.7, .85, 1.0, 1.25, 1.5, 2.0)) { s(jround(it * 100)) + "%" },
    Knob("cake", "果子數量", a(1.0, 3.0, 5.0, 10.0, 15.0, 20.0, 30.0)) { s(it) + " 顆" },
    Knob("amt", "角色數量", a(4.0, 6.0, 8.0, 10.0, 12.0, 14.0, 16.0)) { s(it) + " 種" }
)

/** 角色定位。 */
class Role(val n: String, val c: Int, val d: String)
val ROLES = linkedMapOf(
    "atk" to Role("攻擊", rgb(0xFF9A8A), "主要負責把殭屍哄睡"),
    "ctrl" to Role("控制", rgb(0x8FD0F0), "拖慢、推開或定住殭屍"),
    "def" to Role("防守", rgb(0xD9B48A), "擋在前面給殭屍啃"),
    "sup" to Role("輔助", rgb(0xC9B0F2), "幫忙收集露珠或讓夥伴更強"),
    "zatk" to Role("進攻", rgb(0xFF9A8A), "靠速度、數量或蠻力往前衝"),
    "zdef" to Role("防護", rgb(0x8FD0F0), "很難哄睡，走在前面擋香氣"),
    "zjmp" to Role("突破", rgb(0xA8DC86), "直接越過前排植物"),
    "zsup" to Role("輔助", rgb(0xC9B0F2), "幫同伴或干擾植物"),
    "zbig" to Role("頭目", rgb(0xFFC94A), "又壯又會吃的大塊頭")
)
val ROLE: Map<String, String> = HashMap<String, String>().apply {
    for ((r, v) in listOf(
        "atk" to "lily foxtail hydra lemon morning pomeg mimosa pomelo bamboo",
        "ctrl" to "mint puff edel lavender",
        "def" to "taro",
        "sup" to "lotus lantern clover euca",
        "zatk" to "cap slipper twins mini bed",
        "zdef" to "blanket pillow bubble umbrella ghost",
        "zjmp" to "tramp cloud",
        "zsup" to "clock snore milk music",
        "zbig" to "boss duke"
    )) for (k in v.split(" ")) put(k, r)
}

/** 場景配色。 */
class Theme(val bg: Int, val tile: Int, val road: Int, val edge: Int, val prop: String)
val TH = mapOf(
    "town" to Theme(rgb(0x7C9F6A), rgb(0x8BB077), rgb(0xF2D5A0), rgb(0xB98A55), "lamp"),
    "brick" to Theme(rgb(0xA9685A), rgb(0xB97868), rgb(0xE9D8C6), rgb(0x7A4540), "crate"),
    "park" to Theme(rgb(0x4F7F6E), rgb(0x5B8E7B), rgb(0xD9CDA0), rgb(0x3A6054), "bush"),
    "plaza" to Theme(rgb(0x8A8FB5), rgb(0x989DC2), rgb(0xF3EAD8), rgb(0x666A92), "fountain"),
    "market" to Theme(rgb(0x6A4A7D), rgb(0x77558B), rgb(0xFFC98A), rgb(0x472E5A), "stall"),
    "dock" to Theme(rgb(0x3F86A0), rgb(0x4B94AE), rgb(0xD6A877), rgb(0x7D5433), "crate"),
    "maple" to Theme(rgb(0xC98A4B), rgb(0xD59958), rgb(0xF7E3BD), rgb(0x8F5A2C), "maple"),
    "snow" to Theme(rgb(0xC3D8EA), rgb(0xD2E3F1), rgb(0xA9836B), rgb(0x7B5C4A), "pine"),
    "star" to Theme(rgb(0x3B4580), rgb(0x46518F), rgb(0xB9B2EA), rgb(0x252C5C), "lamp"),
    "dream" to Theme(rgb(0xE59AB8), rgb(0xECAAC5), rgb(0xFFF4DC), rgb(0xA85A7D), "tulip"),
    "bamboo" to Theme(rgb(0x6F9E5C), rgb(0x7EAE69), rgb(0xE8DCAE), rgb(0x8A7A45), "stalk"),
    "beach" to Theme(rgb(0xE8CF96), rgb(0xF0DAA8), rgb(0xFFF6E0), rgb(0xC39A5C), "shell"),
    "cave" to Theme(rgb(0x43406E), rgb(0x4F4C7E), rgb(0xA7A0D0), rgb(0x2C2950), "shroom"),
    "lav" to Theme(rgb(0x8F86C4), rgb(0x9D95D0), rgb(0xF1E4C6), rgb(0x655C9C), "lavrow"),
    "pond" to Theme(rgb(0x4F9E98), rgb(0x5DADA6), rgb(0xE6D3A2), rgb(0x3A726C), "pad"),
    "sakura" to Theme(rgb(0xD995A8), rgb(0xE3A5B7), rgb(0xFDEEE6), rgb(0xA8647C), "sakura"),
    "desert" to Theme(rgb(0xDBA264), rgb(0xE4B075), rgb(0xFBE8BF), rgb(0xA56F38), "cactus"),
    "sky" to Theme(rgb(0x7FB0E0), rgb(0x90BDEA), rgb(0xFFFFFF), rgb(0x5B86B8), "cloud"),
    "aurora" to Theme(rgb(0x4C7F98), rgb(0x5B8EA6), rgb(0xE4F1F4), rgb(0x335C72), "pine"),
    "moon" to Theme(rgb(0x4A4488), rgb(0x565098), rgb(0xFFEAB0), rgb(0x2F2A62), "moon")
)
/** 果樹上果子的位置。 */
val FRUITS = listOf(a(-24.0, -12.0), a(22.0, -14.0), a(-8.0, -34.0), a(12.0, -36.0), a(-27.0, -27.0), a(27.0, -28.0), a(0.0, -47.0), a(-14.0, -48.0), a(14.0, -22.0), a(-13.0, -21.0))

// 自製搖籃曲風背景音樂（3/4 拍，MIDI 音高，0＝休息）
val TUNE = intArrayOf(65, 0, 69, 72, 0, 0, 70, 0, 67, 64, 0, 0, 62, 0, 65, 69, 0, 67, 65, 0, 0, 0, 0, 0, 70, 0, 74, 72, 0, 69, 67, 0, 70, 69, 0, 0, 64, 0, 67, 70, 69, 67, 65, 0, 0, 0, 0, 0)
val LOW = intArrayOf(41, 45, 46, 48, 38, 43, 41, 48, 46, 41, 43, 45, 48, 36, 41, 41)
