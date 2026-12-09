package com.latest.junshin

/** Language dispatcher + display-time helpers. Set Lang.code from Save.lang at startup. */
object Lang {
    var code: String = "en"
    fun s(key: String): String {
        val t = when (code) {
            "ko" -> LangKo.T
            "id" -> LangId.T
            "fr" -> LangFr.T
            "zh" -> LangZh.T
            "ja" -> LangJa.T
            else -> LangEn.T
        }
        return t[key] ?: key
    }
    /** Format: replaces {0}, {1}, ... with args in order. */
    fun f(key: String, vararg args: Any?): String {
        var x = s(key)
        for (i in args.indices) x = x.replace("{$i}", args[i].toString())
        return x
    }
    fun has(key: String): Boolean = LangEn.T.containsKey(key)
    val TOWER_SLUGS = arrayOf("archer","cannon","frost","sniper","tesla","gatling","venom","flamer","mortar","laser","pulsar","mint","railgun","glue","flak","sentry","beacon","hex-totem","gravity-well","shredder","reaper","chronolith")
    val ENEMY_SLUGS = arrayOf("slime","scuttler","brute","bat","plated-beetle","medic","splitter","swarmling","berserker","warded","juggernaut","drake","slime-king","magma-titan","frost-lord","ember-queen","the-depth","ashen-colossus","voidborn","wisp","crusher","hexer","storm","shade","phantom","blinker","warcaller","aegis","jammer","purifier","phoenix","leech","bomber","rustback","obsidian-guard","shardlord","tempest-roc","eclipse-sovereign")
    fun towerName(i: Int) = s("tower." + TOWER_SLUGS.getOrElse(i) { TOWER_SLUGS[0] } + ".name")
    fun towerDesc(i: Int) = s("tower." + TOWER_SLUGS.getOrElse(i) { TOWER_SLUGS[0] } + ".desc")
    fun enemyName(i: Int) = s("enemy." + ENEMY_SLUGS.getOrElse(i) { ENEMY_SLUGS[0] })
    fun metaName(i: Int) = s("meta.$i.name")
    fun metaDesc(i: Int) = s("meta.$i.desc")
    fun pasName(towerId: Int, side: Int) = s("pas." + towerId + (if (side == 0) "a" else "b") + ".name")
    fun pasDesc(towerId: Int, side: Int) = s("pas." + towerId + (if (side == 0) "a" else "b") + ".desc")
    fun themeName(i: Int) = s("theme.$i")
    fun mapName(levelId: Int) = s("map." + (levelId - 1).coerceIn(0, 99))
    fun questName(id: Int) = s("quest.$id.name")
    fun questDesc(id: Int) = s("quest.$id.desc")
    fun tutText(i: Int) = s("tut.$i")
    fun cmdName(i: Int) = s("cmd." + arrayOf("soldier", "mage", "assassin").getOrElse(i) { "soldier" } + ".name")
    fun cmdRole(i: Int) = s("cmd." + arrayOf("soldier", "mage", "assassin").getOrElse(i) { "soldier" } + ".role")
    fun cmdDesc(i: Int) = s("cmd." + arrayOf("soldier", "mage", "assassin").getOrElse(i) { "soldier" } + ".desc")
    fun cmdHeader(i: Int) = s("cmd.header." + arrayOf("soldier", "mage", "assassin").getOrElse(i) { "soldier" })
    fun cmdGun(i: Int) = s("cmd.gun.$i")
    fun cmdStaff(i: Int) = s("cmd.staff.$i")
    fun cmdBlade(i: Int) = s("cmd.blade.$i")
    fun cmdElem(i: Int) = s("cmd.elem.$i")
    fun cmdPrio(i: Int) = s("cmd.prio.$i")
    fun cmdTut(i: Int) = s("cmd.tut.$i")
    fun modeName(i: Int) = s(arrayOf("mode.first", "mode.strongest", "mode.closest").getOrElse(i) { "mode.first" })
    fun storyTitle(wd: Int) = s("story." + (3 + wd.coerceIn(0, 9)))
    fun storyPlace(wd: Int) = s("story." + (13 + wd.coerceIn(0, 9)))
    fun speakerName(who: String): String = when (who) {
        Story.NARR -> s("story.0")
        Story.MIRA -> s("story.1")
        Story.WARDEN -> s("story.2")
        else -> { val i = ENEMIES.indexOfFirst { it.name.equals(who, true) }; if (i >= 0) enemyName(i) else who }
    }
}
