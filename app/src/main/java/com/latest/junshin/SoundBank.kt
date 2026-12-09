package com.latest.junshin

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.SystemClock

// Central game audio: synthesized SFX via SoundPool + looping BGM via MediaPlayer.
// Assets live in res/raw and are looked up by name, so a missing file stays silent, never crashes.
// Volumes live in Save (0..10) and are applied on every play call, so the settings screen
// takes effect instantly without an explicit refresh.
object SoundBank {
    private var pool: SoundPool? = null
    private val ids = HashMap<String, Int>()
    private val last = HashMap<String, Long>()
    private var bgm: MediaPlayer? = null
    private var appCtx: Context? = null
    private var voice: MediaPlayer? = null
    private var voiceKey = -1

    private val NAMES = arrayOf(
        "shoot", "cannon", "spray", "zap", "snipe", "flame",
        "boom", "hit", "coin", "bossdie", "leak", "wave", "click",
        "victory", "defeat",
        "h_flesh", "h_armor", "h_shield", "h_ice", "h_goo",
        "k_pop", "k_gel", "k_air", "k_bug", "k_heavy", "k_ghost"
    )

    fun init(ctx: Context) {
        if (pool != null) return
        val app = ctx.applicationContext
        appCtx = app
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val p = SoundPool.Builder().setMaxStreams(12).setAudioAttributes(attrs).build()
            val r = app.resources
            val pkg = app.packageName
            for (n in NAMES) {
                val rid = r.getIdentifier(n, "raw", pkg)
                if (rid != 0) ids[n] = p.load(app, rid, 1)
            }
            pool = p
        } catch (_: Exception) {
            pool = null
        }
        try {
            val bid = app.resources.getIdentifier("bgm", "raw", app.packageName)
            if (bid != 0) {
                bgm = MediaPlayer.create(app, bid)
                bgm?.isLooping = true
                applyVolumes()
            }
        } catch (_: Exception) {
            bgm = null
        }
    }

    fun setStreamVolume(activity: android.app.Activity) {
        try {
            activity.volumeControlStream = AudioManager.STREAM_MUSIC
        } catch (_: Exception) {
        }
    }

    fun masterOn(): Boolean = Save.soundOn

    fun setMaster(on: Boolean) {
        Save.soundOn = on
        Save.save()
        if (on) startBgm() else { pauseBgm(); stopVoice() }
    }

    fun play(name: String, minGapMs: Long = 90, vol: Float = 1f, vary: Boolean = false) {
        if (!Save.soundOn) return
        val s = Save.sfxVol / 10f
        if (s <= 0f) return
        val p = pool ?: return
        val id = ids[name] ?: return
        val now = SystemClock.uptimeMillis()
        if (now - (last[name] ?: 0L) < minGapMs) return
        last[name] = now
        try {
            val rate = if (vary) 0.93f + Math.random().toFloat() * 0.14f else 1f
            val priority = if (name.startsWith("k_") || name == "bossdie") 2 else 1
            p.play(id, vol * s, vol * s, priority, 0, rate)
        } catch (_: Exception) {
        }
    }

    // Tower attack sounds, called once per shot from World.fire().
    fun shoot(towerId: Int) {
        when (towerId) {
            TW.ARCHER, TW.GATLING, TW.SENTRY -> play("shoot", 70, 0.5f)
            TW.CANNON, TW.MORTAR, TW.RAILGUN -> play("cannon", 150, 0.8f)
            TW.FROST, TW.POISON, TW.GLUE -> play("spray", 140, 0.5f)
            TW.TESLA, TW.LASER, TW.PULSAR -> play("zap", 150, 0.6f)
            TW.SNIPER -> play("snipe", 200, 0.9f)
            TW.FLAMER -> play("flame", 220, 0.5f)
            TW.FLAK -> play("cannon", 150, 0.6f)
            else -> {}
        }
    }

    // Impact sound chosen by what was actually struck, then by the projectile.
    fun impact(shielded: Boolean, armored: Boolean, towerId: Int) {
        val n = when {
            shielded -> "h_shield"
            armored -> "h_armor"
            towerId == TW.FROST -> "h_ice"
            towerId == TW.POISON || towerId == TW.GLUE -> "h_goo"
            else -> "h_flesh"
        }
        play(n, 55, 0.6f, true)
    }

    // kind matches Corpse.kind, so each death sounds like its animation.
    fun death(kind: Int) {
        val n = arrayOf("k_pop", "k_gel", "k_air", "k_bug", "k_heavy", "k_ghost").getOrElse(kind) { "k_pop" }
        play(n, 60, 0.85f, true)
        play("coin", 160, 0.3f)
    }

    private var inMap = false
    private var foreground = true

    // Called every frame: map playlist while playing, the original track in menus.
    fun music(level: Int, boss: Boolean) {
        val want = level > 0 && foreground && Save.soundOn && Save.musicVol > 0
        MapMusic.volume = 0.55f * Save.musicVol / 10f
        if (want) {
            if (bgm?.isPlaying == true) bgm?.pause()
            MapMusic.set(level, boss)
            inMap = true
        } else {
            MapMusic.stop()
            if (inMap) { inMap = false; startBgm() }
        }
    }

    // Spoken story lines (res/raw/st<key>.mp3, e.g. st23). Missing file = silent, so
    // unvoiced lines just fall back to the click. Returns true if a voice started.
    fun playVoice(key: Int): Boolean {
        if (key <= 0) return false
        try {
            if (voiceKey == key && voice?.isPlaying == true) return true
            stopVoice()
            if (!Save.soundOn) return false
            val app = appCtx ?: return false
            val s = Save.sfxVol / 10f
            if (s <= 0f) return false
            val rid = app.resources.getIdentifier("st$key", "raw", app.packageName)
            if (rid == 0) return false
            val mp = MediaPlayer.create(app, rid) ?: return false
            mp.setVolume(s, s)
            mp.setOnCompletionListener { stopVoice() }
            mp.start()
            voice = mp
            voiceKey = key
            return true
        } catch (_: Exception) {
            return false
        }
    }

    fun stopVoice() {
        try {
            voice?.let { if (it.isPlaying) it.stop(); it.release() }
        } catch (_: Exception) {
        }
        voice = null
        voiceKey = -1
    }

    fun applyVolumes() {
        try {
            val m = Save.musicVol / 10f
            bgm?.setVolume(0.55f * m, 0.55f * m)
            if (!Save.soundOn || m <= 0f) bgm?.pause()
            else if (!inMap && bgm?.isPlaying == false) bgm?.start()
        } catch (_: Exception) {
        }
    }

    fun startBgm() {
        foreground = true
        try {
            if (!inMap && Save.soundOn && Save.musicVol > 0 && bgm?.isPlaying == false) bgm?.start()
        } catch (_: Exception) {
        }
    }

    fun pauseBgm() {
        foreground = false
        MapMusic.stop()
        try {
            bgm?.pause()
        } catch (_: Exception) {
        }
    }
}
