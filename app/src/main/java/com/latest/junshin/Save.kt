package com.latest.junshin

import android.content.Context
import android.content.SharedPreferences

object Save {
    private var sp: SharedPreferences? = null
    var gems = 0
    val stars = IntArray(MAX_LEVEL + 2)
    val metaLv = IntArray(METAS.size)
    val unlocked = BooleanArray(TOWERS.size)
    var musicVol = 7 // 0..10 background music volume
    var sfxVol = 8 // 0..10 sound effects volume
    var shakeOn = true // screen shake visual effect
    var soundOn = true // master sound switch
    var lang = "en" // UI language: en ko id fr zh ja
    var langSet = false // player picked a language on the first-launch screen
    var onboarded = false // tutorial finished (or skipped)
    var mageOwned = false // Mage commander bought
    var assassinOwned = false // Assassin commander bought
    var cmdChoice = 0 // 0 soldier, 1 mage, 2 assassin
    var debutSeen = 0L // bit per Mira enemy briefing already shown
    var storySeen = 0 // bit per world: its intro scene has been shown
    val stat = LongArray(S.COUNT) // lifetime counters for quests and achievements
    var qFlags = 0L // bit per quest/achievement id: claimed or unlocked

    init {
        for (i in TOWERS.indices) unlocked[i] = TOWERS[i].unlock == 0
    }

    fun init(ctx: Context) {
        sp = ctx.applicationContext.getSharedPreferences("depth_save", Context.MODE_PRIVATE)
        load()
    }

    private fun load() {
        val s = sp ?: return
        gems = s.getInt("gems", 0)
        for (i in 1..MAX_LEVEL) stars[i] = s.getInt("star$i", 0)
        for (i in METAS.indices) metaLv[i] = s.getInt("meta$i", 0)
        for (i in TOWERS.indices) unlocked[i] = s.getBoolean("tw$i", TOWERS[i].unlock == 0)
        musicVol = s.getInt("musicVol", 7)
        sfxVol = s.getInt("sfxVol", 8)
        shakeOn = s.getBoolean("shakeOn", true)
        soundOn = s.getBoolean("soundOn", true)
        lang = s.getString("lang", "en") ?: "en"
        if (lang != "en" && lang != "ko" && lang != "id" && lang != "fr" && lang != "zh" && lang != "ja") lang = "en"
        langSet = s.getBoolean("langSet", s.contains("lang")) // old saves already have a language: don't force the picker
        val veteran = totalStars() > 0 // saves from before the tutorial/story existed
        onboarded = s.getBoolean("onboarded", veteran)
        debutSeen = s.getLong("debutSeen", 0L)
        mageOwned = s.getBoolean("mageOwned", false)
        assassinOwned = s.getBoolean("assassinOwned", false)
        cmdChoice = s.getInt("cmdChoice", 0)
        storySeen = if (s.contains("storySeen")) s.getInt("storySeen", 0) else if (veteran) veteranStory() else 0
        qFlags = s.getLong("qFlags", 0L)
        for (i in stat.indices) stat[i] = s.getLong("st$i", 0L)
        if (veteran && !s.contains("st0")) seedVeteranStats()
    }

    /** Old saves have no counters yet: rebuild what can be derived so their progress still counts. */
    private fun seedVeteranStats() {
        var wins = 0
        var top = 0
        for (i in 1..MAX_LEVEL) if (stars[i] > 0) { wins++; top = i }
        stat[S.WINS] = wins.toLong()
        stat[S.LEVEL] = top.toLong()
        stat[S.BOSSES] = (top / 10).toLong()
        stat[S.TUTORIAL] = 1L
        var bought = 0
        for (v in metaLv) bought += v
        stat[S.BOUGHT] = bought.toLong()
        var un = 0
        for (i in TOWERS.indices) if (TOWERS[i].unlock > 0 && unlocked[i]) un++
        stat[S.UNLOCKED] = un.toLong()
    }

    fun save() {
        val s = sp ?: return
        val e = s.edit()
        e.putInt("gems", gems)
        for (i in 1..MAX_LEVEL) e.putInt("star$i", stars[i])
        for (i in METAS.indices) e.putInt("meta$i", metaLv[i])
        for (i in TOWERS.indices) e.putBoolean("tw$i", unlocked[i])
        e.putInt("musicVol", musicVol)
        e.putInt("sfxVol", sfxVol)
        e.putBoolean("shakeOn", shakeOn)
        e.putBoolean("soundOn", soundOn)
        e.putString("lang", lang)
        e.putBoolean("langSet", langSet)
        e.putBoolean("onboarded", onboarded)
        e.putLong("debutSeen", debutSeen)
        e.putBoolean("mageOwned", mageOwned)
        e.putBoolean("assassinOwned", assassinOwned)
        e.putInt("cmdChoice", cmdChoice)
        e.putInt("storySeen", storySeen)
        e.putLong("qFlags", qFlags)
        for (i in stat.indices) e.putLong("st$i", stat[i])
        e.apply()
    }

    /** Existing players skip the intros of every world they have already reached. */
    private fun veteranStory(): Int {
        var top = 0
        for (i in 1..MAX_LEVEL) if (stars[i] > 0) top = (i - 1) / 10
        var m = 0
        for (w in 0..top) m = m or (1 shl w)
        return m
    }

    fun worldSeen(w: Int): Boolean = (storySeen shr w) and 1 == 1
    fun markWorldSeen(w: Int) { storySeen = storySeen or (1 shl w) }

    fun levelOpen(n: Int): Boolean = n == 1 || stars[n - 1] > 0

    fun totalStars(): Int {
        var t = 0
        for (i in 1..MAX_LEVEL) t += stars[i]
        return t
    }
}
