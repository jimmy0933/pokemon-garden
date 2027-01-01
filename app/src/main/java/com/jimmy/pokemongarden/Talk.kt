package com.jimmy.pokemongarden

import kotlin.math.floor

// 角色自我介紹的語音：優先用手機的文字轉語音，沒有中文語音時改用角色音。
class Vo { var k = ""; var t0 = 0.0; var on = false; var dur = 0.0; var id = 0; var mode = ""; var wait = false; var nx = 0; var auto = false; var end: Double? = null; var hint: String? = null }

fun Game.speak(k: String) {
    hush(); val q = INTRO.getValue(k); VO.k = k; VO.t0 = G.t; VO.on = true; VO.dur = q.line.length * .21 / q.r + .8; VO.id++
    if (!SAVE.voice) { VO.mode = "text"; return }
    VO.mode = "tts"; VO.wait = true; host.say(VO.id.toString(), q.line, q.p, q.r)
}
private fun Game.babble() { val q = INTRO.getValue(VO.k); VO.mode = "babble"; VO.wait = false; VO.t0 = G.t; VO.nx = 0; VO.dur = q.line.length * .1 / q.r + .4 }
fun Game.hush() { if (VO.mode == "tts") host.hushVoice(); VO.on = false; VO.mode = ""; VO.wait = false }
/** 手機回報語音狀態；舊的回報用編號濾掉。 */
fun Game.onVoice(type: String, id: String) {
    if (id != VO.id.toString() || !VO.on || VO.mode != "tts") return
    when (type) {
        "start" -> { VO.wait = false; VO.t0 = G.t }
        "done" -> { VO.on = false; VO.mode = ""; VO.end = G.t }
        else -> { VO.mode = ""; host.hushVoice(); VO.hint = if (type == "nolang") "手機沒有中文語音，先用角色音代替。可到手機設定搜尋「文字轉語音」安裝中文" else "手機語音暫時不能用，先用角色音代替"; babble() }
    }
}
fun Game.voiceTick() {
    if (!VO.on) return; if (G.scr != "intro") return hush(); val e = G.t - VO.t0
    if (VO.mode == "tts") { if (VO.wait && e > 6) onVoice("err", VO.id.toString()) else if (!VO.wait && e > VO.dur * 2.5 + 4) { hush(); VO.end = G.t }; return } // 引擎沒回報時不會卡住
    if (e > VO.dur) { VO.on = false; VO.mode = ""; VO.end = G.t; return }
    if (VO.mode == "babble") { val q = INTRO.getValue(VO.k); val n = floor(e / (.1 / q.r)).toInt(); if (n >= VO.nx) { VO.nx = n + 1; val c = q.line.getOrNull(n)?.code ?: 0; if (c > 0x4e00) tone(230 * q.p * (1 + (c % 7) * .06), .08, if (VO.k in FOES) "triangle" else "sine", .13, 230 * q.p * (1 + (c % 5) * .08)) } }
}
fun Game.talking() = VO.on && !VO.wait
fun Game.introGo(k: String, say: Boolean) { G.who = k; G.whoT = G.t; hush(); VO.end = null; if (say) speak(k) }
fun Game.introStep(n: Int) { val L = T_ORDER + F_ORDER; introGo(L[(L.indexOf(G.who) + n + L.size) % L.size], true) }
