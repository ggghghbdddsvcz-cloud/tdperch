package com.latest.junshin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.atan2

/**
 * Draws a level's board into one bitmap (built once per level start).
 *
 * Layers, bottom to top: checkered ground with grain -> per-theme ground details (tufts, ripples,
 * cracks...) -> road tiles with per-theme surface -> curb + rounded road corners -> faint direction
 * chevrons along each lane -> obstacle props (2 variants per theme) -> edge vignette.
 * Everything is derived from the level id, so a level always looks the same.
 */
object MapArt {
    private val pp = Paint(Paint.ANTI_ALIAS_FLAG)
    private val pa = Path()
    private val rf = RectF()
    private const val CORNER_R = 16f

    fun build(lv: LevelDef): Bitmap {
        val bmp = Bitmap.createBitmap(GW * TS, GH * TS, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val th = THEMES[lv.theme]
        val r = java.util.Random(lv.id * 131L)

        // 1+2: ground = soft mottled patches (no checkerboard), fine grain, then per-theme details
        val fw = (GW * TS).toFloat()
        val fh = (GH * TS).toFloat()
        val mid = mixc(th.c1, th.c2, 0.5f)
        c.drawColor(mid)
        for (i in 0 until 520) {
            val tone = when (r.nextInt(4)) { 0 -> th.c1; 1 -> th.c2; 2 -> Pix.lighten(th.c2, 0.1f); else -> Pix.shade(th.c1, 0.9f) }
            val cx = r.nextFloat() * fw
            val cy = r.nextFloat() * fh
            val rad = 22f + r.nextFloat() * 50f
            for (k in 0 until 3) circ(c, cx, cy, rad * (1f - k * 0.3f), Color.argb(26, Color.red(tone), Color.green(tone), Color.blue(tone)))
        }
        for (gx in 0 until GW) {
            for (gy in 0 until GH) {
                val x = (gx * TS).toFloat()
                val y = (gy * TS).toFloat()
                for (k in 0 until 9) {
                    val sc = if (r.nextBoolean()) Pix.shade(mid, 0.9f) else Pix.lighten(mid, 0.12f)
                    fill(c, x + 4f + r.nextInt(TS - 12), y + 4f + r.nextInt(TS - 12), 4f, 4f, sc)
                }
                if (!lv.pathCell[gx][gy] && !lv.blocked[gx][gy] && r.nextInt(100) < 75) {
                    groundDetail(c, th, lv.theme, mid, x, y, r)
                }
            }
        }
        val groundBmp = bmp.copy(Bitmap.Config.ARGB_8888, false) ?: bmp // untouched ground, used to cut round corners

        // 3: road surface + curb
        for (gx in 0 until GW) {
            for (gy in 0 until GH) {
                if (!lv.pathCell[gx][gy]) continue
                val x = (gx * TS).toFloat()
                val y = (gy * TS).toFloat()
                fill(c, x, y, TS.toFloat(), TS.toFloat(), th.path)
                roadDetail(c, th, lv.theme, x, y, r)
                val n = isRoad(lv, gx, gy - 1)
                val s = isRoad(lv, gx, gy + 1)
                val w = isRoad(lv, gx - 1, gy)
                val e = isRoad(lv, gx + 1, gy)
                val rim = curbColor(th, lv.theme)
                val hi = Pix.lighten(th.path, 0.18f)
                if (!n) { fill(c, x, y, TS.toFloat(), 6f, th.edge); fill(c, x, y + 6f, TS.toFloat(), 2f, rim) }
                if (!s) { fill(c, x, y + TS - 6f, TS.toFloat(), 6f, th.edge); fill(c, x, y + TS - 8f, TS.toFloat(), 2f, hi) }
                if (!w) { fill(c, x, y, 6f, TS.toFloat(), th.edge); fill(c, x + 6f, y, 2f, TS.toFloat(), rim) }
                if (!e) { fill(c, x + TS - 6f, y, 6f, TS.toFloat(), th.edge); fill(c, x + TS - 8f, y, 2f, TS.toFloat(), hi) }
                edgeFx(c, th, x, y, n, s, w, e, r)
            }
        }

        // 4: round off the outside corners of every bend / dead end
        for (gx in 0 until GW) {
            for (gy in 0 until GH) {
                if (!lv.pathCell[gx][gy]) continue
                val x = (gx * TS).toFloat()
                val y = (gy * TS).toFloat()
                val n = isRoad(lv, gx, gy - 1)
                val s = isRoad(lv, gx, gy + 1)
                val w = isRoad(lv, gx - 1, gy)
                val e = isRoad(lv, gx + 1, gy)
                if (!n && !e) roundCorner(c, th, lv.theme, x, y, 1, -1, groundBmp)
                if (!n && !w) roundCorner(c, th, lv.theme, x, y, -1, -1, groundBmp)
                if (!s && !e) roundCorner(c, th, lv.theme, x, y, 1, 1, groundBmp)
                if (!s && !w) roundCorner(c, th, lv.theme, x, y, -1, 1, groundBmp)
            }
        }

        // 5: direction chevrons
        chevrons(c, lv, th)

        // 6: obstacles
        for (gx in 0 until GW) {
            for (gy in 0 until GH) {
                if (!lv.blocked[gx][gy]) continue
                prop(c, th, lv.theme, (gx * TS).toFloat(), (gy * TS).toFloat(), r)
            }
        }

        // 7: soft light from the top left and a round vignette
        pp.style = Paint.Style.FILL
        pp.color = Color.WHITE
        pp.shader = LinearGradient(0f, 0f, fw, fh, intArrayOf(Color.argb(34, 255, 244, 210), Color.argb(0, 255, 255, 255), Color.argb(48, 10, 10, 40)), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, fw, fh, pp)
        pp.shader = RadialGradient(fw / 2f, fh / 2f, fw * 0.72f, intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(0, 0, 0, 0), Color.argb(100, 0, 0, 0)), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, fw, fh, pp)
        pp.shader = null
        return bmp
    }

    // ------------------------------------------------------------------ helpers
    private fun mixc(a: Int, b: Int, f: Float): Int = Color.rgb(
        (Color.red(a) + (Color.red(b) - Color.red(a)) * f).toInt(),
        (Color.green(a) + (Color.green(b) - Color.green(a)) * f).toInt(),
        (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f).toInt()
    )

    /** Black gradient over the box: clear at (x0, y0), [a] alpha at (x1, y1). */
    private fun fade(c: Canvas, l: Float, t: Float, r: Float, b: Float, x0: Float, y0: Float, x1: Float, y1: Float, a: Int) {
        pp.style = Paint.Style.FILL
        pp.color = Color.WHITE
        pp.shader = LinearGradient(x0, y0, x1, y1, Color.argb(0, 0, 0, 0), Color.argb(a, 0, 0, 0), Shader.TileMode.CLAMP)
        c.drawRect(l, t, r, b, pp)
        pp.shader = null
    }

    /** Depth for a road tile: shadow cast onto the ground, shade inside the curb, stones where road meets ground. */
    private fun edgeFx(c: Canvas, th: Theme, x: Float, y: Float, n: Boolean, s: Boolean, w: Boolean, e: Boolean, r: java.util.Random) {
        val t = TS.toFloat()
        if (!n) { fade(c, x, y - 12f, x + t, y, x, y - 12f, x, y, 40); fade(c, x, y + 8f, x + t, y + 22f, x, y + 22f, x, y + 8f, 36); stones(c, th, x, y, 0, -1, r) }
        if (!s) { fade(c, x, y + t, x + t, y + t + 16f, x, y + t + 16f, x, y + t, 90); fade(c, x, y + t - 22f, x + t, y + t - 8f, x, y + t - 22f, x, y + t - 8f, 36); stones(c, th, x, y, 0, 1, r) }
        if (!w) { fade(c, x - 12f, y, x, y + t, x - 12f, y, x, y, 40); fade(c, x + 8f, y, x + 22f, y + t, x + 22f, y, x + 8f, y, 36); stones(c, th, x, y, -1, 0, r) }
        if (!e) { fade(c, x + t, y, x + t + 16f, y + t, x + t + 16f, y, x + t, y, 90); fade(c, x + t - 22f, y, x + t - 8f, y + t, x + t - 22f, y, x + t - 8f, y, 36); stones(c, th, x, y, 1, 0, r) }
    }

    /** A couple of small stones just outside an exposed road edge (dx/dy = outward direction). */
    private fun stones(c: Canvas, th: Theme, x: Float, y: Float, dx: Int, dy: Int, r: java.util.Random) {
        for (k in 0 until 2) {
            val along = 6f + r.nextInt(TS - 14)
            val out = 3f + r.nextInt(8)
            val px = if (dy != 0) x + along else if (dx > 0) x + TS + out else x - out - 5f
            val py = if (dx != 0) y + along else if (dy > 0) y + TS + out else y - out - 4f
            val sc = if (r.nextBoolean()) Pix.shade(th.edge, 1.2f) else Pix.lighten(th.path, 0.1f)
            oval(c, px, py, px + 4f + r.nextInt(4), py + 3f + r.nextInt(3), sc)
        }
    }

    private fun isRoad(lv: LevelDef, gx: Int, gy: Int): Boolean {
        if (gx < 0 || gy < 0 || gx >= GW || gy >= GH) return true // roads run off the screen edge
        return lv.pathCell[gx][gy]
    }

    private fun curbColor(th: Theme, theme: Int): Int =
        if (theme >= 3) Pix.lighten(th.edge, 0.35f) else Pix.lighten(th.path, 0.18f)

    private fun fill(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
        pp.style = Paint.Style.FILL
        pp.color = color
        c.drawRect(x, y, x + w, y + h, pp)
    }

    private fun oval(c: Canvas, x0: Float, y0: Float, x1: Float, y1: Float, color: Int) {
        pp.style = Paint.Style.FILL
        pp.color = color
        rf.set(x0, y0, x1, y1)
        c.drawOval(rf, pp)
    }

    private fun circ(c: Canvas, cx: Float, cy: Float, rad: Float, color: Int) {
        pp.style = Paint.Style.FILL
        pp.color = color
        c.drawCircle(cx, cy, rad, pp)
    }

    private fun tri(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, x3: Float, y3: Float, color: Int) {
        pa.reset()
        pa.moveTo(x1, y1)
        pa.lineTo(x2, y2)
        pa.lineTo(x3, y3)
        pa.close()
        pp.style = Paint.Style.FILL
        pp.color = color
        c.drawPath(pa, pp)
    }

    private fun line(c: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, w: Float, color: Int) {
        pp.style = Paint.Style.STROKE
        pp.strokeWidth = w
        pp.color = color
        c.drawLine(x1, y1, x2, y2, pp)
        pp.style = Paint.Style.FILL
    }

    /** Outside corner of a road tile: sx/sy = +1/-1 for east/west and south/north. */
    private fun roundCorner(c: Canvas, th: Theme, theme: Int, x: Float, y: Float, sx: Int, sy: Int, ground: Bitmap) {
        val cx = x + (if (sx > 0) TS.toFloat() else 0f)
        val cy = y + (if (sy > 0) TS.toFloat() else 0f)
        val left = if (sx > 0) cx - CORNER_R else cx
        val top = if (sy > 0) cy - CORNER_R else cy
        val ox = cx - sx * CORNER_R // circle centre sits inside the tile
        val oy = cy - sy * CORNER_R
        c.save()
        c.clipRect(left, top, left + CORNER_R, top + CORNER_R)
        rf.set(left, top, left + CORNER_R, top + CORNER_R)
        c.drawBitmap(ground, Rect(left.toInt(), top.toInt(), (left + CORNER_R).toInt(), (top + CORNER_R).toInt()), rf, null)
        circ(c, ox, oy, CORNER_R, th.path)
        pp.style = Paint.Style.STROKE
        pp.strokeWidth = 6f
        pp.color = th.edge
        c.drawCircle(ox, oy, CORNER_R - 3f, pp)
        pp.strokeWidth = 2f
        pp.color = curbColor(th, theme)
        c.drawCircle(ox, oy, CORNER_R - 7f, pp)
        pp.style = Paint.Style.FILL
        c.restore()
    }

    private fun chevrons(c: Canvas, lv: LevelDef, th: Theme) {
        val a = FloatArray(2)
        val b = FloatArray(2)
        val cc = Color.argb(70, Color.red(Pix.lighten(th.path, 0.55f)), Color.green(Pix.lighten(th.path, 0.55f)), Color.blue(Pix.lighten(th.path, 0.55f)))
        for (pth in lv.paths) {
            var d = 70f
            while (d < pth.total - 40f) {
                pth.pos(d, a)
                pth.pos(d + 6f, b)
                val x = a[0] - MAP_X
                val y = a[1] - MAP_Y
                if (x > 10f && y > 10f && x < GW * TS - 10f && y < GH * TS - 10f) {
                    val ang = (atan2((b[1] - a[1]).toDouble(), (b[0] - a[0]).toDouble()) * 180.0 / PI).toFloat()
                    c.save()
                    c.translate(x, y)
                    c.rotate(ang)
                    pa.reset()
                    pa.moveTo(-6f, -9f)
                    pa.lineTo(5f, 0f)
                    pa.lineTo(-6f, 9f)
                    pp.style = Paint.Style.STROKE
                    pp.strokeWidth = 4f
                    pp.color = cc
                    c.drawPath(pa, pp)
                    pp.style = Paint.Style.FILL
                    c.restore()
                }
                d += 96f
            }
        }
    }

    // ------------------------------------------------------------------ ground details
    private fun groundDetail(c: Canvas, th: Theme, theme: Int, base: Int, x: Float, y: Float, r: java.util.Random) {
        val n = 1 + r.nextInt(2)
        for (k in 0 until n) {
            val dx = x + 8f + r.nextInt(TS - 18)
            val dy = y + 10f + r.nextInt(TS - 20)
            when (theme) {
                0 -> { // tufts and wildflowers
                    if (r.nextInt(3) == 0) {
                        val fc = when (r.nextInt(3)) { 0 -> col(0xFFFFFFFF); 1 -> col(0xFFFFD84A); else -> col(0xFFFF8FA3) }
                        fill(c, dx, dy, 3f, 3f, fc)
                        fill(c, dx + 1f, dy + 3f, 1f, 3f, Pix.shade(th.deco, 1.1f))
                    } else {
                        val g1 = Pix.shade(base, 0.72f)
                        val g2 = Pix.lighten(base, 0.25f)
                        line(c, dx, dy, dx - 3f, dy - 6f, 2f, g1)
                        line(c, dx, dy, dx, dy - 8f, 2f, g2)
                        line(c, dx, dy, dx + 3f, dy - 6f, 2f, g1)
                    }
                }
                1 -> { // wind ripples and pebbles
                    if (r.nextInt(3) == 0) {
                        oval(c, dx, dy, dx + 6f, dy + 4f, th.deco2)
                        fill(c, dx + 1f, dy + 1f, 2f, 1f, Pix.lighten(th.deco2, 0.4f))
                    } else {
                        line(c, dx - 8f, dy, dx + 8f, dy - 1f, 2f, Pix.shade(base, 0.9f))
                        line(c, dx - 5f, dy + 4f, dx + 6f, dy + 4f, 2f, Pix.lighten(base, 0.3f))
                    }
                }
                2 -> { // snow drifts and ice cracks
                    if (r.nextInt(3) != 0) {
                        oval(c, dx - 8f, dy, dx + 8f, dy + 7f, Color.argb(140, 255, 255, 255))
                        oval(c, dx - 8f, dy + 4f, dx + 8f, dy + 8f, Color.argb(60, 120, 160, 200))
                    } else {
                        val cr = Color.argb(150, 90, 130, 170)
                        line(c, dx - 6f, dy, dx, dy + 3f, 2f, cr)
                        line(c, dx, dy + 3f, dx + 3f, dy - 3f, 2f, cr)
                        line(c, dx, dy + 3f, dx + 5f, dy + 7f, 2f, cr)
                    }
                }
                3 -> { // basalt cracks with lava glow
                    val gl = Color.argb(110, 255, 120, 40)
                    line(c, dx - 7f, dy, dx - 1f, dy + 3f, 4f, gl)
                    line(c, dx - 1f, dy + 3f, dx + 6f, dy - 1f, 4f, gl)
                    line(c, dx - 7f, dy, dx - 1f, dy + 3f, 2f, th.edge)
                    line(c, dx - 1f, dy + 3f, dx + 6f, dy - 1f, 2f, th.edge)
                    fill(c, dx + 8f, dy - 6f, 2f, 2f, Pix.lighten(th.edge, 0.4f))
                }
                4 -> { // glowing spores and tiny mushrooms
                    if (r.nextInt(2) == 0) {
                        circ(c, dx, dy, 6f, Color.argb(40, 180, 140, 255))
                        fill(c, dx - 1f, dy - 1f, 3f, 3f, th.amb)
                    } else {
                        fill(c, dx, dy + 2f, 2f, 4f, col(0xFFD8CFF0))
                        oval(c, dx - 3f, dy - 2f, dx + 5f, dy + 3f, th.deco)
                        fill(c, dx, dy - 1f, 2f, 1f, Pix.lighten(th.deco, 0.6f))
                    }
                }
                5 -> { // ash piles and bone chips
                    if (r.nextInt(3) == 0) {
                        line(c, dx, dy, dx + 8f, dy - 3f, 3f, col(0xFFE8E0D0))
                        fill(c, dx - 1f, dy - 1f, 3f, 3f, col(0xFFE8E0D0))
                        fill(c, dx + 7f, dy - 5f, 3f, 3f, col(0xFFE8E0D0))
                    } else {
                        oval(c, dx - 7f, dy, dx + 7f, dy + 6f, Pix.shade(base, 0.82f))
                        fill(c, dx + 2f, dy + 1f, 2f, 2f, th.edge)
                    }
                }
                7 -> { // crystal shards and glints
                    if (r.nextInt(2) == 0) {
                        tri(c, dx, dy - 6f, dx + 4f, dy + 2f, dx - 4f, dy + 2f, if (r.nextBoolean()) th.deco else th.deco2)
                        fill(c, dx - 1f, dy - 2f, 1f, 3f, th.amb)
                    } else {
                        fill(c, dx - 3f, dy, 6f, 1f, Color.argb(90, 184, 244, 255))
                        fill(c, dx, dy - 3f, 1f, 6f, Color.argb(90, 184, 244, 255))
                    }
                }
                8 -> { // rock chips and wind streaks
                    if (r.nextInt(2) == 0) {
                        oval(c, dx - 5f, dy, dx + 5f, dy + 5f, th.deco2)
                        fill(c, dx - 2f, dy + 1f, 4f, 1f, th.deco)
                    } else {
                        line(c, dx - 8f, dy, dx + 8f, dy - 1f, 1f, Color.argb(70, 200, 224, 255))
                        line(c, dx - 4f, dy + 4f, dx + 10f, dy + 3f, 1f, Color.argb(50, 200, 224, 255))
                    }
                }
                9 -> { // gilded dust and sigils
                    if (r.nextInt(2) == 0) {
                        fill(c, dx, dy, 2f, 2f, th.amb)
                        fill(c, dx - 3f, dy + 1f, 8f, 1f, Color.argb(70, 255, 216, 74))
                    } else {
                        pp.style = Paint.Style.STROKE
                        pp.strokeWidth = 2f
                        pp.color = Color.argb(70, 255, 216, 74)
                        rf.set(dx - 6f, dy - 6f, dx + 6f, dy + 6f)
                        c.drawOval(rf, pp)
                        pp.style = Paint.Style.FILL
                    }
                }
                else -> { // void: stars and faint rings
                    if (r.nextInt(2) == 0) {
                        fill(c, dx, dy, 2f, 2f, th.amb)
                        fill(c, dx - 2f, dy + 1f, 6f, 1f, Color.argb(80, 76, 216, 255))
                        fill(c, dx + 1f, dy - 2f, 1f, 6f, Color.argb(80, 76, 216, 255))
                    } else {
                        pp.style = Paint.Style.STROKE
                        pp.strokeWidth = 2f
                        pp.color = Color.argb(70, 76, 224, 240)
                        rf.set(dx - 7f, dy - 4f, dx + 7f, dy + 4f)
                        c.drawOval(rf, pp)
                        pp.style = Paint.Style.FILL
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ road surface
    private fun roadDetail(c: Canvas, th: Theme, theme: Int, x: Float, y: Float, r: java.util.Random) {
        val dark = Pix.shade(th.path, 0.8f)
        val light = Pix.lighten(th.path, 0.2f)
        when (theme) {
            0 -> { // packed dirt with stones
                for (k in 0 until 3) {
                    val sx = x + 10f + r.nextInt(TS - 26)
                    val sy = y + 10f + r.nextInt(TS - 26)
                    oval(c, sx, sy, sx + 7f, sy + 5f, col(0xFF9C8460))
                    fill(c, sx + 1f, sy + 1f, 3f, 1f, light)
                }
            }
            1 -> { // sun-baked sand ripples
                for (k in 0 until 2) {
                    val sy = y + 14f + r.nextInt(TS - 28)
                    line(c, x + 12f, sy, x + TS - 12f, sy - 1f, 2f, dark)
                    line(c, x + 18f, sy + 4f, x + TS - 18f, sy + 4f, 2f, light)
                }
            }
            2 -> { // scratched ice
                for (k in 0 until 2) {
                    val sx = x + 12f + r.nextInt(TS - 30)
                    val sy = y + 12f + r.nextInt(TS - 30)
                    line(c, sx, sy + 12f, sx + 14f, sy, 2f, Color.argb(120, 255, 255, 255))
                }
            }
            3 -> { // basalt slabs with glowing joints
                fill(c, x + 10f, y + 10f, TS - 20f, TS - 20f, Color.argb(45, 255, 150, 60))
                line(c, x + TS / 2f, y + 8f, x + TS / 2f, y + TS - 8f, 2f, col(0xFF3A1A14))
                line(c, x + 8f, y + TS / 2f, x + TS - 8f, y + TS / 2f, 2f, col(0xFF3A1A14))
                fill(c, x + 14f + r.nextInt(8), y + 14f + r.nextInt(8), 3f, 3f, Pix.lighten(th.edge, 0.3f))
            }
            4 -> { // rune stones
                fill(c, x + 10f, y + 10f, TS - 20f, TS - 20f, Color.argb(30, 180, 140, 255))
                if (r.nextInt(3) == 0) {
                    val rc = Color.argb(200, 180, 140, 255)
                    fill(c, x + 29f, y + 22f, 6f, 2f, rc)
                    fill(c, x + 31f, y + 22f, 2f, 20f, rc)
                    fill(c, x + 25f, y + 38f, 14f, 2f, rc)
                }
                fill(c, x + 8f + r.nextInt(TS - 20), y + 8f + r.nextInt(TS - 20), 2f, 2f, th.amb)
            }
            5 -> { // ash road with embers
                for (k in 0 until 4) {
                    fill(c, x + 8f + r.nextInt(TS - 18), y + 8f + r.nextInt(TS - 18), 5f, 3f, dark)
                }
                fill(c, x + 10f + r.nextInt(TS - 24), y + 10f + r.nextInt(TS - 24), 3f, 3f, th.edge)
            }
            7 -> { // crystalline road with glowing veins
                val lc = Color.argb(70, 124, 224, 255)
                line(c, x + 8f, y + TS - 14f, x + TS - 8f, y + 14f, 2f, lc)
                fill(c, x + 10f + r.nextInt(TS - 24), y + 10f + r.nextInt(TS - 24), 3f, 3f, th.amb)
            }
            8 -> { // wet slate slabs
                val dark = Pix.shade(th.path, 0.8f)
                line(c, x + 4f, y + TS / 2f, x + TS - 4f, y + TS / 2f, 2f, dark)
                line(c, x + TS / 2f, y + 4f, x + TS / 2f, y + TS / 2f, 2f, dark)
                if (r.nextInt(3) == 0) fill(c, x + 10f + r.nextInt(TS - 24), y + 10f + r.nextInt(TS - 24), 4f, 2f, th.edge)
            }
            9 -> { // gilded inlay
                val gc = Color.argb(110, 255, 216, 74)
                line(c, x + 8f, y + 8f, x + TS - 8f, y + 8f, 2f, gc)
                line(c, x + 8f, y + TS - 8f, x + TS - 8f, y + TS - 8f, 2f, gc)
                fill(c, x + TS / 2f - 2f, y + TS / 2f - 2f, 4f, 4f, th.edge)
            }
            else -> { // void glass lattice
                val lc = Color.argb(60, 76, 224, 240)
                line(c, x + 10f, y + 10f, x + TS - 10f, y + TS - 10f, 2f, lc)
                line(c, x + TS - 10f, y + 10f, x + 10f, y + TS - 10f, 2f, lc)
                fill(c, x + 10f + r.nextInt(TS - 24), y + 10f + r.nextInt(TS - 24), 3f, 3f, th.amb)
            }
        }
    }

    // ------------------------------------------------------------------ obstacle props
    private fun prop(c: Canvas, th: Theme, theme: Int, x: Float, y: Float, r: java.util.Random) {
        val v = r.nextInt(2)
        oval(c, x + 8f, y + 40f, x + 58f, y + 62f, Color.argb(34, 0, 0, 0))
        oval(c, x + 14f, y + 44f, x + 52f, y + 58f, Color.argb(56, 0, 0, 0))
        when (theme) {
            0 -> if (v == 0) { // oak
                fill(c, x + 28f, y + 32f, 8f, 22f, col(0xFF6B4A2A))
                circ(c, x + 32f, y + 26f, 19f, th.deco)
                circ(c, x + 24f, y + 30f, 11f, Pix.shade(th.deco, 0.85f))
                circ(c, x + 26f, y + 20f, 9f, Pix.lighten(th.deco, 0.25f))
            } else { // mossy boulder + flowers
                oval(c, x + 12f, y + 28f, x + 52f, y + 56f, th.deco2)
                oval(c, x + 20f, y + 32f, x + 36f, y + 42f, Pix.lighten(th.deco2, 0.3f))
                oval(c, x + 30f, y + 42f, x + 50f, y + 56f, col(0xFF3E7A34))
                fill(c, x + 14f, y + 52f, 3f, 3f, col(0xFFFFFFFF))
                fill(c, x + 19f, y + 55f, 3f, 3f, col(0xFFFFD84A))
            }
            1 -> if (v == 0) { // saguaro
                fill(c, x + 27f, y + 14f, 10f, 40f, th.deco)
                fill(c, x + 17f, y + 26f, 10f, 7f, th.deco)
                fill(c, x + 17f, y + 20f, 6f, 13f, th.deco)
                fill(c, x + 37f, y + 32f, 10f, 7f, th.deco)
                fill(c, x + 41f, y + 26f, 6f, 13f, th.deco)
                fill(c, x + 29f, y + 16f, 3f, 34f, Pix.lighten(th.deco, 0.3f))
            } else { // sandstone stack
                pa.reset(); pa.moveTo(x + 12f, y + 54f); pa.lineTo(x + 18f, y + 30f); pa.lineTo(x + 34f, y + 22f); pa.lineTo(x + 36f, y + 54f); pa.close()
                pp.style = Paint.Style.FILL; pp.color = th.deco2; c.drawPath(pa, pp)
                tri(c, x + 34f, y + 22f, x + 46f, y + 34f, x + 52f, y + 54f, Pix.shade(th.deco2, 0.75f))
                tri(c, x + 34f, y + 22f, x + 52f, y + 54f, x + 36f, y + 54f, Pix.shade(th.deco2, 0.75f))
                line(c, x + 20f, y + 34f, x + 33f, y + 28f, 3f, Pix.lighten(th.deco2, 0.35f))
                line(c, x + 14f, y + 46f, x + 48f, y + 46f, 2f, Pix.shade(th.deco2, 0.65f))
            }
            2 -> if (v == 0) { // ice spire
                tri(c, x + 32f, y + 8f, x + 46f, y + 52f, x + 18f, y + 52f, th.deco)
                tri(c, x + 32f, y + 8f, x + 46f, y + 52f, x + 34f, y + 52f, Pix.shade(th.deco, 0.8f))
                fill(c, x + 29f, y + 20f, 4f, 20f, Color.WHITE)
            } else { // snowy pine
                fill(c, x + 30f, y + 46f, 5f, 10f, col(0xFF5A3E2A))
                tri(c, x + 32f, y + 26f, x + 56f, y + 52f, x + 8f, y + 52f, col(0xFF2F6B58))
                tri(c, x + 32f, y + 16f, x + 51f, y + 40f, x + 13f, y + 40f, col(0xFF3A7E68))
                tri(c, x + 32f, y + 6f, x + 46f, y + 28f, x + 18f, y + 28f, col(0xFF4A9078))
                tri(c, x + 32f, y + 6f, x + 38f, y + 15f, x + 26f, y + 15f, Color.WHITE)
                tri(c, x + 32f, y + 17f, x + 40f, y + 28f, x + 24f, y + 28f, Color.argb(220, 255, 255, 255))
                tri(c, x + 32f, y + 28f, x + 42f, y + 40f, x + 22f, y + 40f, Color.argb(200, 255, 255, 255))
            }
            3 -> if (v == 0) { // rock mound
                pa.reset(); pa.moveTo(x + 12f, y + 54f); pa.lineTo(x + 20f, y + 24f); pa.lineTo(x + 40f, y + 18f); pa.lineTo(x + 52f, y + 54f); pa.close()
                pp.style = Paint.Style.FILL; pp.color = th.deco; c.drawPath(pa, pp)
                fill(c, x + 30f, y + 26f, 4f, 26f, th.deco2)
            } else { // obsidian spire
                tri(c, x + 32f, y + 4f, x + 46f, y + 54f, x + 18f, y + 54f, col(0xFF1E1418))
                tri(c, x + 32f, y + 4f, x + 38f, y + 30f, x + 30f, y + 30f, col(0xFF5A4650))
                oval(c, x + 14f, y + 48f, x + 50f, y + 60f, Color.argb(90, 255, 120, 40))
                line(c, x + 30f, y + 34f, x + 36f, y + 52f, 2f, th.edge)
            }
            4 -> if (v == 0) { // glowing mushrooms
                circ(c, x + 30f, y + 30f, 26f, Color.argb(40, 180, 140, 255))
                fill(c, x + 28f, y + 34f, 8f, 20f, col(0xFFD8CFF0))
                oval(c, x + 12f, y + 14f, x + 50f, y + 42f, th.deco)
                circ(c, x + 24f, y + 24f, 4f, Pix.lighten(th.deco, 0.6f))
                circ(c, x + 38f, y + 22f, 3f, Pix.lighten(th.deco, 0.6f))
                fill(c, x + 44f, y + 44f, 4f, 10f, col(0xFFD8CFF0))
                oval(c, x + 38f, y + 36f, x + 56f, y + 48f, th.edge)
            } else { // crystal cluster
                circ(c, x + 32f, y + 32f, 26f, Color.argb(40, 180, 140, 255))
                tri(c, x + 32f, y + 6f, x + 42f, y + 54f, x + 22f, y + 54f, Pix.lighten(th.deco, 0.25f))
                tri(c, x + 16f, y + 24f, x + 26f, y + 54f, x + 8f, y + 54f, th.deco)
                tri(c, x + 48f, y + 28f, x + 58f, y + 54f, x + 40f, y + 54f, th.deco)
                fill(c, x + 31f, y + 14f, 3f, 28f, Pix.lighten(th.deco, 0.7f))
            }
            5 -> if (v == 0) { // dead tree
                fill(c, x + 28f, y + 22f, 7f, 32f, col(0xFF2A2420))
                line(c, x + 31f, y + 32f, x + 16f, y + 18f, 4f, col(0xFF2A2420))
                line(c, x + 31f, y + 38f, x + 48f, y + 24f, 4f, col(0xFF2A2420))
                line(c, x + 31f, y + 26f, x + 40f, y + 8f, 4f, col(0xFF2A2420))
                fill(c, x + 14f, y + 16f, 3f, 3f, th.edge)
                fill(c, x + 46f, y + 22f, 3f, 3f, th.edge)
            } else { // broken pillar
                fill(c, x + 22f, y + 28f, 20f, 26f, th.deco)
                pa.reset(); pa.moveTo(x + 22f, y + 30f); pa.lineTo(x + 27f, y + 16f); pa.lineTo(x + 34f, y + 24f); pa.lineTo(x + 40f, y + 14f); pa.lineTo(x + 42f, y + 30f); pa.close()
                pp.style = Paint.Style.FILL; pp.color = Pix.lighten(th.deco, 0.1f); c.drawPath(pa, pp)
                fill(c, x + 34f, y + 30f, 8f, 24f, Pix.shade(th.deco, 0.7f))
                line(c, x + 28f, y + 34f, x + 30f, y + 48f, 2f, th.deco2)
            }
            7 -> if (v == 0) { // crystal cluster
                tri(c, x + 20f, y + 54f, x + 28f, y + 14f, x + 36f, y + 54f, th.deco)
                tri(c, x + 32f, y + 54f, x + 42f, y + 24f, x + 50f, y + 54f, th.deco2)
                tri(c, x + 12f, y + 54f, x + 18f, y + 30f, x + 26f, y + 54f, Pix.lighten(th.deco, 0.25f))
                line(c, x + 28f, y + 18f, x + 26f, y + 44f, 2f, th.amb)
            } else { // geode boulder
                oval(c, x + 12f, y + 22f, x + 52f, y + 56f, Pix.shade(th.path, 0.7f))
                oval(c, x + 22f, y + 30f, x + 42f, y + 48f, th.deco2)
                tri(c, x + 26f, y + 46f, x + 32f, y + 32f, x + 38f, y + 46f, th.amb)
            }
            8 -> if (v == 0) { // rock spire
                tri(c, x + 16f, y + 56f, x + 30f, y + 8f, x + 46f, y + 56f, th.deco)
                tri(c, x + 30f, y + 8f, x + 46f, y + 56f, x + 34f, y + 56f, Pix.shade(th.deco, 0.7f))
                line(c, x + 30f, y + 10f, x + 24f, y + 40f, 2f, th.deco2)
            } else { // lightning rod
                fill(c, x + 30f, y + 14f, 4f, 40f, th.deco)
                tri(c, x + 32f, y + 4f, x + 25f, y + 18f, x + 39f, y + 18f, th.edge)
                fill(c, x + 22f, y + 52f, 20f, 5f, th.deco2)
            }
            9 -> if (v == 0) { // gilded pillar
                fill(c, x + 22f, y + 18f, 20f, 36f, th.deco)
                fill(c, x + 18f, y + 14f, 28f, 6f, th.edge)
                fill(c, x + 18f, y + 52f, 28f, 5f, th.edge)
                fill(c, x + 33f, y + 20f, 9f, 32f, Pix.shade(th.deco, 0.7f))
            } else { // eclipse disc
                circ(c, x + 32f, y + 26f, 18f, th.edge)
                circ(c, x + 36f, y + 24f, 16f, col(0xFF1A1424))
                fill(c, x + 29f, y + 40f, 6f, 16f, th.deco2)
            }
            else -> if (v == 0) { // floating void crystal
                circ(c, x + 32f, y + 26f, 24f, Color.argb(45, 76, 224, 240))
                tri(c, x + 32f, y + 4f, x + 46f, y + 26f, x + 32f, y + 48f, th.deco2)
                tri(c, x + 32f, y + 4f, x + 18f, y + 26f, x + 32f, y + 48f, Pix.lighten(th.deco2, 0.2f))
                line(c, x + 32f, y + 6f, x + 20f, y + 26f, 2f, th.edge)
            } else { // runed obelisk
                fill(c, x + 24f, y + 14f, 16f, 40f, th.deco2)
                tri(c, x + 24f, y + 14f, x + 32f, y + 4f, x + 40f, y + 14f, Pix.lighten(th.deco2, 0.25f))
                fill(c, x + 33f, y + 14f, 7f, 40f, Pix.shade(th.deco2, 0.7f))
                fill(c, x + 30f, y + 22f, 4f, 4f, th.edge)
                fill(c, x + 30f, y + 32f, 4f, 4f, th.edge)
                fill(c, x + 30f, y + 42f, 4f, 4f, th.edge)
            }
        }
    }
}
