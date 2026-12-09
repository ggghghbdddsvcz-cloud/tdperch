package com.latest.junshin

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Callable
import java.util.concurrent.Executors

// Streams the current map's playlist: each loop plays twice, then the next of 20.
object MapMusic {
    @Volatile private var key = 0 // 0 = off, else level*2 + boss
    @Volatile var volume = 0f
    private var thread: Thread? = null
    private val renderer = Executors.newSingleThreadExecutor()

    val active get() = key != 0

    fun set(level: Int, boss: Boolean) {
        key = level * 2 + if (boss) 1 else 0
        if (thread?.isAlive != true) thread = Thread { run() }.apply { isDaemon = true; start() }
    }

    fun stop() { key = 0 }

    private fun run() {
        var track: AudioTrack? = null
        try {
            val min = AudioTrack.getMinBufferSize(MusicGen.SR, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val t = AudioTrack.Builder()
                .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
                .setAudioFormat(AudioFormat.Builder().setSampleRate(MusicGen.SR).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
                .setBufferSizeInBytes(maxOf(min, 8192))
                .build()
            track = t
            t.play()
            val next = HashMap<Int, Int>() // remembers each playlist's position
            while (key != 0) {
                val k = key
                val i = next[k] ?: 0
                fun job(n: Int) = renderer.submit(Callable { MusicGen.render(k / 2, n, k % 2 == 1) })
                var pcm = job(i).get()
                var n = i
                var fadeIn = true
                while (key == k) {
                    val ahead = job((n + 1) % 20)
                    for (rep in 0..1) {
                        var p = 0
                        while (p < pcm.size && key == k) {
                            t.setVolume(volume * if (fadeIn) minOf(1f, p / 11025f) else 1f)
                            val w = t.write(pcm, p, minOf(1024, pcm.size - p))
                            if (w <= 0) return
                            p += w
                        }
                        fadeIn = false
                    }
                    if (key != k) break
                    n = (n + 1) % 20
                    next[k] = n
                    pcm = ahead.get()
                }
                t.pause(); t.flush(); t.play()
            }
        } catch (_: Exception) {
        } finally {
            try { track?.release() } catch (_: Exception) {}
        }
    }
}
