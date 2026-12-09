package com.latest.junshin

import kotlin.math.*

// Procedural BGM: 100 maps x 20 loops, plus 20 boss loops per map. Same (level, index, boss) = same loop.
// Pure Kotlin (no Android imports) so it can be rendered and tested on a desktop JVM.
object MusicGen {
    const val SR = 22050
    private class Style(val bpm: Int, val root: Int, val scale: IntArray, val wave: Int, val drums: Float)
    private fun s(vararg n: Int) = n
    private val MAJ = s(0, 2, 4, 5, 7, 9, 11); private val MIN = s(0, 2, 3, 5, 7, 8, 10)
    private val DOR = s(0, 2, 3, 5, 7, 9, 10); private val PHR = s(0, 1, 3, 5, 7, 8, 10)
    private val HAR = s(0, 2, 3, 5, 7, 8, 11); private val LYD = s(0, 2, 4, 6, 7, 9, 11)
    // Meadow, Dunes, Tundra, Magma, Depth, Ashen, Void, Crystal, Tempest, Eclipse
    private val STYLES = arrayOf(
        Style(112, 60, MAJ, 0, 0.8f), Style(104, 57, PHR, 0, 0.9f), Style(88, 64, DOR, 1, 0.4f),
        Style(128, 52, PHR, 2, 1f), Style(80, 48, MIN, 1, 0.5f), Style(96, 50, MIN, 2, 0.7f),
        Style(100, 54, HAR, 0, 0.6f), Style(108, 62, LYD, 1, 0.5f), Style(136, 55, DOR, 2, 1f),
        Style(120, 49, HAR, 2, 0.9f))

    private fun hz(m: Int) = 440.0 * 2.0.pow((m - 69) / 12.0)

    // wave: 0 pulse, 1 triangle, 2 saw. Notes wrap past the end, so the loop has no seam.
    private fun tone(b: FloatArray, at: Int, len: Int, f: Double, wave: Int, vol: Float) {
        var ph = 0.0
        for (i in 0 until len) {
            ph = (ph + f / SR) % 1.0
            val v = when (wave) { 0 -> if (ph < 0.25) 0.7 else -0.23; 1 -> 4 * abs(ph - 0.5) - 1; else -> (2 * ph - 1) * 0.6 }
            val env = min(1.0, i / 90.0) * min(1.0, (len - i) / 300.0) * (1.0 - 0.5 * i / len)
            b[(at + i) % b.size] += (v * env).toFloat() * vol
        }
    }

    // drum: 0 kick, 1 snare, 2 hat
    private fun drum(b: FloatArray, at: Int, type: Int, vol: Float, r: java.util.Random) {
        val len = SR * (if (type == 0) 140 else if (type == 1) 110 else 30) / 1000
        var ph = 0.0
        for (i in 0 until len) {
            val k = 1f - i.toFloat() / len
            ph += (45.0 + 110.0 * k * k) / SR
            val v = if (type == 0) sin(2 * PI * ph).toFloat() else r.nextFloat() * 2 - 1
            b[(at + i) % b.size] += v * k * k * vol
        }
    }

    fun render(level: Int, index: Int, boss: Boolean): ShortArray {
        val theme = ((level - 1) / 10).coerceIn(0, 9)
        val st = STYLES[theme]
        // map-level identity (key, tempo) stays fixed; melody and rhythm change per loop index
        val map = java.util.Random(level * 7919L)
        val r = java.util.Random(level * 100003L + index * 31L + if (boss) 500009L else 0L)
        val root = st.root + map.nextInt(5) - 2 - (if (boss) 5 else 0)
        val bpm = st.bpm + map.nextInt(9) - 4 + (if (boss) 28 else 0)
        val scale = if (boss) (if (theme % 2 == 0) HAR else PHR) else st.scale
        val step = SR * 15 / bpm // one 16th note
        val b = FloatArray(step * 16 * 8)
        fun note(deg: Int) = root + scale[Math.floorMod(deg, 7)] + 12 * Math.floorDiv(deg, 7)

        val prog = IntArray(4) { if (it == 0) 0 else intArrayOf(1, 3, 4, 5, 6, 2)[r.nextInt(6)] }
        val motif = IntArray(32) { if (r.nextFloat() < (if (boss) 0.3f else 0.45f)) -99 else intArrayOf(0, 2, 4, 1, 6, 7, 9)[r.nextInt(7)] }
        val bassPat = r.nextInt(3)
        val arpUp = r.nextBoolean()
        val dv = if (boss) 1f else st.drums
        for (bar in 0 until 8) {
            val ch = prog[bar % 4]
            for (n in intArrayOf(0, 2, 4)) tone(b, bar * 16 * step, 16 * step, hz(note(ch + n)), 1, 0.07f)
            for (i in 0 until 16) {
                val at = (bar * 16 + i) * step
                val bassHit = if (boss) i % 2 == 0 else when (bassPat) { 0 -> i % 4 == 0; 1 -> i == 0 || i == 6 || i == 10; else -> i % 4 == 2 || i == 0 }
                if (bassHit) tone(b, at, step * 2, hz(note(ch) - 12), if (boss) 2 else 1, 0.22f)
                if (i % 2 == 0) {
                    val m = motif[(bar % 2) * 16 + i]
                    val lift = if (bar >= 6 && i >= 8) 2 else 0 // turnaround into the repeat
                    if (m != -99) tone(b, at, step * (2 + r.nextInt(2)), hz(note(ch + m + lift) + 12), st.wave, 0.13f)
                }
                if (bar >= 4 || boss) {
                    val a = if (arpUp) i % 3 else 2 - i % 3
                    tone(b, at, step, hz(note(ch + a * 2) + 24), 0, 0.035f)
                }
                if (i % 8 == 0 || (boss && i % 4 == 0)) drum(b, at, 0, 0.45f * dv, r)
                if (i % 8 == 4) drum(b, at, 1, 0.18f * dv, r)
                if (i % 2 == 0 || (boss && bar % 4 == 3)) drum(b, at, 2, 0.07f * dv, r)
            }
        }
        var peak = 0.01f
        for (v in b) peak = max(peak, abs(v))
        val g = 26000f / peak
        return ShortArray(b.size) { (b[it] * g).toInt().toShort() }
    }
}
