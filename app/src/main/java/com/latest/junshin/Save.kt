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
        e.apply()
    }

    fun levelOpen(n: Int): Boolean = n == 1 || stars[n - 1] > 0

    fun totalStars(): Int {
        var t = 0
        for (i in 1..MAX_LEVEL) t += stars[i]
        return t
    }
}
