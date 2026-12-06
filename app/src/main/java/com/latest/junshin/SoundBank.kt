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

    private val NAMES = arrayOf(
        "shoot", "cannon", "spray", "zap", "snipe", "flame",
        "boom", "hit", "coin", "bossdie", "leak", "wave", "click",
        "victory", "defeat"
    )

    fun init(ctx: Context) {
        if (pool != null) return
        val app = ctx.applicationContext
        try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val p = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attrs).build()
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
        if (on) startBgm() else pauseBgm()
    }

    fun play(name: String, minGapMs: Long = 90, vol: Float = 1f) {
        if (!Save.soundOn) return
        val s = Save.sfxVol / 10f
        if (s <= 0f) return
        val p = pool ?: return
        val id = ids[name] ?: return
        val now = SystemClock.uptimeMillis()
        if (now - (last[name] ?: 0L) < minGapMs) return
        last[name] = now
        try {
            p.play(id, vol * s, vol * s, 1, 0, 1f)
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

    fun kill(boss: Boolean) {
        if (boss) play("bossdie", 300, 1f) else play("coin", 90, 0.55f)
    }

    fun applyVolumes() {
        try {
            val m = Save.musicVol / 10f
            bgm?.setVolume(0.55f * m, 0.55f * m)
            if (!Save.soundOn || m <= 0f) bgm?.pause()
            else if (bgm?.isPlaying == false) bgm?.start()
        } catch (_: Exception) {
        }
    }

    fun startBgm() {
        try {
            if (Save.soundOn && Save.musicVol > 0 && bgm?.isPlaying == false) bgm?.start()
        } catch (_: Exception) {
        }
    }

    fun pauseBgm() {
        try {
            bgm?.pause()
        } catch (_: Exception) {
        }
    }
}
