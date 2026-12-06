package com.latest.junshin

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.MotionEvent
import android.view.View
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

const val CREDIT_NAME = "Rj Villanueva"

private fun easeOutBack(x: Float): Float {
    val k = x - 1f
    return 1f + 2.70158f * k * k * k + 1.70158f * k * k
}

class GameView(ctx: Context) : View(ctx) {

    private enum class Scr { SPLASH, MENU, LEVELS, UPGRADES, SETTINGS, CREDITS, PLAY }
    private class Btn(val r: RectF, val act: () -> Unit)
    private class Walker(var x: Float, var type: Int, var spd: Float)

    private var scr = Scr.SPLASH
    private var scrT = 0f
    private var gt = 0f
    private var fade = 1f
    private var lastNs = 0L

    // paints
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) }
    private val bmpP = Paint()
    private val dimP = Paint().apply { alpha = 90 }
    private val phaseP = Paint().apply { alpha = 70 }
    private val ghostP = Paint().apply { alpha = 120 }
    private val jamP = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(150, 70, 70, 90), PorterDuff.Mode.SRC_ATOP) }
    private val flashP = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(190, 255, 255, 255), PorterDuff.Mode.SRC_ATOP) }
    private val slowP = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(120, 60, 200, 255), PorterDuff.Mode.SRC_ATOP) }
    private val glueP = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(150, 240, 128, 192), PorterDuff.Mode.SRC_ATOP) }
    private val poisonP = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(110, 80, 255, 80), PorterDuff.Mode.SRC_ATOP) }
    private val burnP = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(120, 255, 130, 40), PorterDuff.Mode.SRC_ATOP) }
    private val rect = RectF()
    private val path = Path()
    private val bgShader = LinearGradient(0f, 0f, 0f, 720f, col(0xFF0B0820), col(0xFF3A1A5E), Shader.TileMode.CLAMP)
    private val hill1 = Path().apply {
        moveTo(0f, 720f); lineTo(0f, 520f); quadTo(200f, 430f, 420f, 520f)
        quadTo(640f, 610f, 860f, 500f); quadTo(1060f, 420f, 1280f, 520f); lineTo(1280f, 720f); close()
    }
    private val hill2 = Path().apply {
        moveTo(0f, 720f); lineTo(0f, 580f); quadTo(300f, 500f, 560f, 580f)
        quadTo(840f, 650f, 1100f, 560f); quadTo(1200f, 530f, 1280f, 570f); lineTo(1280f, 720f); close()
    }

    // view transform + input
    private var sc = 1f
    private var ox = 0f
    private var oy = 0f
    private val btns = ArrayList<Btn>()
    private var lockBtns = false
    private var tx = 0f
    private var ty = 0f
    private var touching = false
    private var downBtn: Btn? = null

    // decoration
    private val rnd = java.util.Random()
    private val starsA = FloatArray(90 * 3)
    private val walkers = ArrayList<Walker>()
    private val amb = FloatArray(40 * 4)

    // state
    private var world: World? = null
    private var mapBmp: Bitmap? = null
    private var selLevel = 1
    // scrolling: level list (vertical) and tower palette (horizontal)
    private val lvTop = 124f
    private val lvBot = 626f
    private val lvHdr = 56f
    private val lvRow = 100f
    private val lvWorldH = lvHdr + 10 * lvRow
    private var lvScroll = 0f
    private var lvVel = 0f
    private var lvDrag = false
    private var dragStartX = 0f
    private var dragStartY = 0f
    private var dragStartScroll = 0f
    private var lastMoveY = 0f
    private var lastMoveNs = 0L
    private var palScroll = 0f
    private var palStartScroll = 0f
    private var palActive = false
    private var palDrag = false
    private var clipOn = false
    private var clipL = 0f
    private var clipT = 0f
    private var clipR = 0f
    private var clipB = 0f
    private var selTowerDef = 0
    private var buildType = -1
    private var selTower: Tower? = null
    private var passiveTower: Tower? = null // tower awaiting tier-4 passive choice
    private var paused = false
    private var speedIdx = 0
    private var resultDone = false
    private var endT = 0f
    private var resStars = 0
    private var resGems = 0
    private var toastS = ""
    private var toastT = 0f
    private val modeNames = arrayOf("FIRST", "STRONGEST", "CLOSEST")

    init {
        val r = java.util.Random(7)
        for (i in 0 until 90) {
            starsA[i * 3] = r.nextFloat() * 1280f
            starsA[i * 3 + 1] = r.nextFloat() * 520f
            starsA[i * 3 + 2] = r.nextFloat() * 6.28f
        }
        for (i in 0 until 9) walkers.add(Walker(i * 170f - 100f, r.nextInt(12), 40f + r.nextInt(50)))
        for (i in 0 until 40) {
            amb[i * 4] = r.nextFloat() * 1024f
            amb[i * 4 + 1] = r.nextFloat() * 576f
            amb[i * 4 + 2] = 8f + r.nextFloat() * 30f
            amb[i * 4 + 3] = r.nextFloat() * 6.28f
        }
        isFocusable = true
    }

    // ================================================================= lifecycle
    fun onBack(): Boolean {
        return when (scr) {
            Scr.PLAY -> {
                val w = world
                if (w != null && w.result == 0) paused = !paused else go(Scr.LEVELS)
                true
            }
            Scr.LEVELS, Scr.UPGRADES, Scr.SETTINGS, Scr.CREDITS, Scr.SPLASH -> { go(Scr.MENU); true }
            else -> false
        }
    }

    fun onPauseGame() {
        val w = world
        if (scr == Scr.PLAY && w != null && w.result == 0) paused = true
    }

    private fun go(s: Scr) {
        scr = s
        scrT = 0f
        fade = 1f
        if (s == Scr.LEVELS) lvCenterOn(selLevel)
    }

    private fun lvMax(): Float = max(0f, 10 * lvWorldH - (lvBot - lvTop))
    private fun lvClamp(v: Float): Float = v.coerceIn(0f, lvMax())
    private fun lvCenterOn(n: Int) {
        val wd = (n - 1) / 10
        val k = (n - 1) % 10
        lvScroll = lvClamp(wd * lvWorldH + lvHdr + k * lvRow - (lvBot - lvTop) / 2f + lvRow / 2f)
        lvVel = 0f
    }
    private fun palMax(): Float = max(0f, TOWERS.size * 63f + 4f - 1024f)

    /** First level not cleared yet (the frontier), or the last level once everything is cleared. */
    private fun frontierLevel(): Int {
        for (n in 1..MAX_LEVEL) if (Save.stars[n] == 0) return n
        return MAX_LEVEL
    }

    private fun toast(s: String) {
        toastS = s
        toastT = 1.8f
    }

    // ================================================================= main loop
    override fun onDraw(c: Canvas) {
        val now = System.nanoTime()
        var dt = if (lastNs == 0L) 0.016f else (now - lastNs) / 1e9f
        lastNs = now
        if (dt > 0.05f) dt = 0.05f
        gt += dt
        update(dt)

        c.drawColor(Color.BLACK)
        sc = min(width / 1280f, height / 720f)
        ox = (width - 1280f * sc) / 2f
        oy = (height - 720f * sc) / 2f
        c.save()
        c.translate(ox, oy)
        c.scale(sc, sc)
        c.clipRect(0f, 0f, 1280f, 720f)
        btns.clear()
        lockBtns = false
        when (scr) {
            Scr.SPLASH -> drawSplash(c)
            Scr.MENU -> drawMenu(c)
            Scr.LEVELS -> drawLevels(c)
            Scr.UPGRADES -> drawUpgrades(c)
            Scr.SETTINGS -> drawSettings(c)
            Scr.CREDITS -> drawCredits(c)
            Scr.PLAY -> drawPlay(c)
        }
        if (toastT > 0f) {
            val a = min(1f, toastT * 2f)
            p.style = Paint.Style.FILL
            p.color = Color.argb((a * 200).toInt(), 20, 14, 36)
            rect.set(440f, 600f, 840f, 650f)
            c.drawRoundRect(rect, 12f, 12f, p)
            txt(c, toastS, 640f, 633f, 22f, Color.argb((a * 255).toInt(), 255, 255, 255), Paint.Align.CENTER, false)
        }
        if (fade > 0f) {
            p.style = Paint.Style.FILL
            p.color = Color.argb((fade * 255).toInt(), 0, 0, 0)
            c.drawRect(0f, 0f, 1280f, 720f, p)
        }
        c.restore()
        postInvalidateOnAnimation()
    }

    private fun update(dt: Float) {
        scrT += dt
        if (fade > 0f) fade = max(0f, fade - dt * 2.5f)
        if (toastT > 0f) toastT -= dt
        for (w in walkers) {
            w.x += w.spd * dt
            if (w.x > 1380f) {
                w.x = -90f
                w.type = rnd.nextInt(12)
            }
        }
        if (scr == Scr.LEVELS && !touching && lvVel != 0f) {
            lvScroll += lvVel * dt
            val cl = lvClamp(lvScroll)
            if (cl != lvScroll) {
                lvScroll = cl
                lvVel = 0f
            }
            lvVel *= max(0f, 1f - dt * 3.2f)
            if (abs(lvVel) < 8f) lvVel = 0f
        }
        when (scr) {
            Scr.SPLASH -> if (scrT > 4.2f) go(Scr.MENU)
            Scr.PLAY -> updatePlay(dt)
            else -> {}
        }
    }

    private fun updatePlay(dt: Float) {
        val w = world ?: return
        if (!paused && w.result == 0) {
            for (i in 0..speedIdx) w.update(dt)
        } else if (w.result != 0) {
            w.update(dt)
            endT += dt
        }
        val th = w.level.theme
        for (i in 0 until 40) {
            var x = amb[i * 4]
            var y = amb[i * 4 + 1]
            val s = amb[i * 4 + 2]
            val ph = amb[i * 4 + 3]
            val dir = if (th == 3) -1f else if (th == 2) 1f else 0.3f * sin(gt + ph)
            y += dir * s * dt
            x += sin(gt * 0.8f + ph) * 10f * dt
            if (y > 576f) y -= 576f
            if (y < 0f) y += 576f
            if (x > 1024f) x -= 1024f
            if (x < 0f) x += 1024f
            amb[i * 4] = x
            amb[i * 4 + 1] = y
        }
        if (w.result != 0 && !resultDone && endT > 0.9f) finishLevel(w)
    }

    private fun finishLevel(w: World) {
        resultDone = true
        passiveTower = null
        val lv = w.level.id
        if (w.result == 1) {
            val lost = w.startLives - w.lives
            resStars = when {
                lost == 0 -> 3
                lost <= w.startLives * 0.4f -> 2
                else -> 1
            }
            val first = Save.stars[lv] == 0
            resGems = resStars * (4 + lv / 4) + (if (first) 15 else 0) + w.kills / 25
            Save.stars[lv] = max(Save.stars[lv], resStars)
        } else {
            resStars = 0
            resGems = w.kills / 20 + w.wave * 2
        }
        Save.gems += resGems
        Save.save()
    }

    private fun startLevel(n: Int) {
        selLevel = n
        val lv = Levels.get(n)
        world = World(lv)
        mapBmp = MapArt.build(lv)
        buildType = -1
        selTower = null
        paused = false
        speedIdx = 0
        resultDone = false
        endT = 0f
        go(Scr.PLAY)
    }

    // ================================================================= input
    override fun onTouchEvent(ev: MotionEvent): Boolean {
        val x = (ev.x - ox) / sc
        val y = (ev.y - oy) / sc
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                tx = x; ty = y; touching = true
                downBtn = hit(x, y)
                dragStartX = x; dragStartY = y; dragStartScroll = lvScroll
                lvDrag = false; lvVel = 0f
                lastMoveY = y; lastMoveNs = System.nanoTime()
                palActive = scr == Scr.PLAY && y >= 648f && x < 1024f
                palDrag = false; palStartScroll = palScroll
            }
            MotionEvent.ACTION_MOVE -> {
                tx = x; ty = y
                if (scr == Scr.LEVELS) {
                    if (!lvDrag && abs(y - dragStartY) > 14f) lvDrag = true
                    if (lvDrag) {
                        lvScroll = lvClamp(dragStartScroll - (y - dragStartY))
                        val now = System.nanoTime()
                        val dtm = (now - lastMoveNs) / 1e9f
                        if (dtm > 0.001f) {
                            lvVel = lvVel * 0.5f + (-(y - lastMoveY) / dtm) * 0.5f
                            lastMoveY = y
                            lastMoveNs = now
                        }
                    }
                } else if (palActive) {
                    if (!palDrag && abs(x - dragStartX) > 14f) palDrag = true
                    if (palDrag) palScroll = (palStartScroll - (x - dragStartX)).coerceIn(0f, palMax())
                }
            }
            MotionEvent.ACTION_UP -> {
                tx = x; ty = y; touching = false
                if (lvDrag && (System.nanoTime() - lastMoveNs) / 1e9f > 0.08f) lvVel = 0f
                val b = hit(x, y)
                val d = downBtn
                if (b != null && d != null && !lvDrag && !palDrag && b.r.left == d.r.left && b.r.top == d.r.top && b.r.right == d.r.right && b.r.bottom == d.r.bottom) {
                    b.act()
                } else if (b == null && d == null && !lvDrag && !palDrag) onTapEmpty(x, y)
                downBtn = null
            }
            MotionEvent.ACTION_CANCEL -> { touching = false; downBtn = null; lvDrag = false; palDrag = false }
        }
        return true
    }

    private fun hit(x: Float, y: Float): Btn? {
        for (i in btns.indices.reversed()) {
            val b = btns[i]
            if (b.r.contains(x, y)) return b
        }
        return null
    }

    private fun onTapEmpty(x: Float, y: Float) {
        when (scr) {
            Scr.SPLASH -> if (scrT > 0.6f) go(Scr.MENU)
            Scr.PLAY -> mapTap(x, y)
            else -> {}
        }
    }

    private fun mapTap(x: Float, y: Float) {
        if (passiveTower != null) { passiveTower = null; return }
        val w = world ?: return
        if (paused || w.result != 0) return
        if (x < MAP_X || y < MAP_Y || x >= MAP_X + GW * TS || y >= MAP_Y + GH * TS) return
        val gx = ((x - MAP_X) / TS).toInt()
        val gy = ((y - MAP_Y) / TS).toInt()
        val t = w.grid[gx][gy]
        if (t != null) {
            selTower = t
            buildType = -1
            return
        }
        if (buildType >= 0) {
            if (w.canBuild(gx, gy)) {
                if (!w.build(buildType, gx, gy)) toast("Not enough gold")
            } else toast("Can't build here")
        } else {
            selTower = null
        }
    }

    private fun addBtn(x: Float, y: Float, w: Float, h: Float, act: () -> Unit) {
        if (lockBtns) return
        var l = x
        var t = y
        var r = x + w
        var b = y + h
        if (clipOn) {
            // buttons inside a scrolling area only respond where they are actually visible
            l = max(l, clipL); t = max(t, clipT); r = min(r, clipR); b = min(b, clipB)
            if (r <= l || b <= t) return
        }
        btns.add(Btn(RectF(l, t, r, b), act))
    }

    // ================================================================= helpers
    private fun txt(c: Canvas, s: String, x: Float, y: Float, size: Float, color: Int = Color.WHITE, align: Paint.Align = Paint.Align.LEFT, shadow: Boolean = true) {
        tp.style = Paint.Style.FILL
        tp.textSize = size
        tp.textAlign = align
        if (shadow) {
            tp.color = Color.argb((Color.alpha(color) * 0.65f).toInt(), 0, 0, 0)
            c.drawText(s, x + size / 14f + 1f, y + size / 14f + 1f, tp)
        }
        tp.color = color
        c.drawText(s, x, y, tp)
    }

    private fun wrapText(c: Canvas, s: String, x: Float, y: Float, maxW: Float, size: Float, color: Int, lineH: Float): Float {
        tp.textSize = size
        var line = ""
        var yy = y
        for (word in s.split(" ")) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (tp.measureText(test) > maxW && line.isNotEmpty()) {
                txt(c, line, x, yy, size, color, Paint.Align.LEFT, false)
                yy += lineH
                line = word
            } else line = test
        }
        if (line.isNotEmpty()) {
            txt(c, line, x, yy, size, color, Paint.Align.LEFT, false)
            yy += lineH
        }
        return yy
    }

    private fun fmt(v: Float): String = String.format("%.1f", v)

    private fun drawBmp(c: Canvas, b: Bitmap, cx: Float, cy: Float, sx: Float, sy: Float, paint: Paint) {
        val w = b.width * sx
        val h = b.height * sy
        rect.set(cx - w / 2f, cy - h / 2f, cx + w / 2f, cy + h / 2f)
        c.drawBitmap(b, null, rect, paint)
    }

    private fun panel(c: Canvas, x: Float, y: Float, w: Float, h: Float, color: Int) {
        p.style = Paint.Style.FILL
        p.color = color
        rect.set(x, y, x + w, y + h)
        c.drawRoundRect(rect, 10f, 10f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = Pix.lighten(color, 0.2f)
        c.drawRoundRect(rect, 10f, 10f, p)
        p.style = Paint.Style.FILL
    }

    private fun button(c: Canvas, x: Float, y: Float, w: Float, h: Float, label: String, color: Int, enabled: Boolean = true, fontSize: Int = 28, act: () -> Unit) {
        val size = fontSize.toFloat()
        val pressed = touching && enabled && !lockBtns && tx >= x && tx <= x + w && ty >= y && ty <= y + h
        val off = if (pressed) 4f else 0f
        val base = if (enabled) color else col(0xFF4A4660)
        p.style = Paint.Style.FILL
        p.color = Pix.shade(base, 0.5f)
        rect.set(x, y + 5f, x + w, y + h)
        c.drawRoundRect(rect, 12f, 12f, p)
        p.color = base
        rect.set(x, y + off, x + w, y + h - 5f + off)
        c.drawRoundRect(rect, 12f, 12f, p)
        p.color = Pix.lighten(base, 0.35f)
        rect.set(x + 6f, y + off + 4f, x + w - 6f, y + off + 10f)
        c.drawRoundRect(rect, 4f, 4f, p)
        txt(c, label, x + w / 2f, y + off + (h - 5f) / 2f + size * 0.35f, size, if (enabled) Color.WHITE else col(0xFF9A96B0), Paint.Align.CENTER)
        if (enabled) addBtn(x, y, w, h, act)
    }

    private fun drawStar(c: Canvas, cx: Float, cy: Float, r: Float, color: Int) {
        path.reset()
        for (i in 0 until 10) {
            val rad = if (i % 2 == 0) r else r * 0.45f
            val a = -PI / 2 + i * PI / 5
            val px = cx + (rad * cos(a)).toFloat()
            val py = cy + (rad * sin(a)).toFloat()
            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        path.close()
        p.style = Paint.Style.FILL
        p.color = color
        c.drawPath(path, p)
    }

    private fun drawGem(c: Canvas, cx: Float, cy: Float, r: Float) {
        path.reset()
        path.moveTo(cx, cy - r); path.lineTo(cx + r * 0.8f, cy - r * 0.2f)
        path.lineTo(cx, cy + r); path.lineTo(cx - r * 0.8f, cy - r * 0.2f); path.close()
        p.style = Paint.Style.FILL
        p.color = col(0xFF5CE0FF)
        c.drawPath(path, p)
        p.color = col(0xFFB8F4FF)
        path.reset()
        path.moveTo(cx, cy - r); path.lineTo(cx + r * 0.8f, cy - r * 0.2f); path.lineTo(cx, cy - r * 0.2f); path.close()
        c.drawPath(path, p)
    }

    private fun drawLock(c: Canvas, cx: Float, cy: Float, s: Float) {
        p.style = Paint.Style.STROKE
        p.strokeWidth = s * 0.14f
        p.color = col(0xFFC8C4DC)
        rect.set(cx - s * 0.28f, cy - s * 0.55f, cx + s * 0.28f, cy + s * 0.1f)
        c.drawArc(rect, 180f, 180f, false, p)
        p.style = Paint.Style.FILL
        rect.set(cx - s * 0.38f, cy - s * 0.12f, cx + s * 0.38f, cy + s * 0.42f)
        c.drawRoundRect(rect, 4f, 4f, p)
    }

    private fun gemsBadge(c: Canvas) {
        panel(c, 1070f, 14f, 190f, 46f, col(0xFF241A40))
        drawGem(c, 1096f, 37f, 14f)
        txt(c, "${Save.gems}", 1250f, 47f, 28f, col(0xFFB8F4FF), Paint.Align.RIGHT)
    }

    // ================================================================= backdrops
    private fun plainBg(c: Canvas) {
        p.style = Paint.Style.FILL
        p.shader = bgShader
        c.drawRect(0f, 0f, 1280f, 720f, p)
        p.shader = null
        for (i in 0 until 90) {
            val a = 0.35f + 0.65f * (0.5f + 0.5f * sin(gt * 2f + starsA[i * 3 + 2]))
            p.color = Color.argb((a * 255).toInt(), 255, 255, 255)
            val s = if (i % 7 == 0) 4f else 2.5f
            c.drawRect(starsA[i * 3], starsA[i * 3 + 1], starsA[i * 3] + s, starsA[i * 3 + 1] + s, p)
        }
    }

    private fun backdrop(c: Canvas) {
        plainBg(c)
        p.color = col(0xFFF4EAC8); c.drawCircle(1090f, 120f, 54f, p)
        p.color = col(0xFFDCCFA2)
        c.drawCircle(1070f, 105f, 10f, p); c.drawCircle(1108f, 140f, 14f, p); c.drawCircle(1100f, 98f, 6f, p)
        p.color = col(0xFF2A1A4A); c.drawPath(hill1, p)
        p.color = col(0xFF1E1238); c.drawPath(hill2, p)
        p.color = col(0xFF150C28); c.drawRect(0f, 610f, 1280f, 720f, p)
        p.color = col(0xFF6B4A3A); c.drawRect(0f, 640f, 1280f, 700f, p)
        p.color = col(0xFF8A6450); c.drawRect(0f, 640f, 1280f, 646f, p)
        p.color = col(0xFF4A3028); c.drawRect(0f, 694f, 1280f, 700f, p)
        val ids = intArrayOf(0, 1, 2, 4, 5, 6, 8)
        for (i in ids.indices) {
            val bob = sin(gt * 3f + i) * 2f
            val rec = max(0f, sin(gt * 2.4f + i * 1.7f))
            drawBmp(c, Sprites.tower(ids[i], if (rec > 0.75f) 2 else if (rec > 0.3f) 3 else (((gt * 2.4f + i).toInt()) and 1)), 90f + i * 185f, 604f + bob, 1f + 0.03f * rec, 1f - 0.05f * rec, bmpP)
        }
        for (w in walkers) {
            val d = ENEMIES[w.type]
            val frame = ((gt * (if (d.flying) 7f else 4.5f) + w.x * 0.01f).toInt()) % Sprites.frameCount(d.shape)
            val bmp = Sprites.enemy(w.type, frame)
            val bob = sin(gt * 7f + w.x * 0.05f)
            val cy = 676f - bmp.height / 2f + bob * 3f - (if (d.flying) 60f + sin(gt * 3f + w.x) * 10f else 0f)
            drawBmp(c, bmp, w.x, cy, 1f - bob * 0.03f, 1f + bob * 0.05f, bmpP)
        }
    }

    private fun titleText(c: Canvas, x: Float, y: Float, size: Float) {
        tp.style = Paint.Style.FILL
        tp.textSize = size
        tp.textAlign = Paint.Align.CENTER
        val o = size / 22f
        tp.color = col(0xFF1A0B33)
        for (dx in -1..1) for (dy in -1..1) c.drawText("JUNSHIN", x + dx * o * 2f, y + dy * o * 2f + o * 3f, tp)
        tp.color = col(0xFF7C4CE0)
        c.drawText("JUNSHIN", x, y + o, tp)
        tp.color = col(0xFFE8DAFF)
        c.drawText("JUNSHIN", x, y, tp)
    }

    // ================================================================= splash
    private fun drawSplash(c: Canvas) {
        backdrop(c)
        val t = scrT
        val k = (t / 1.1f).coerceIn(0f, 1f)
        val s = easeOutBack(k)
        c.save()
        c.scale(s, s, 640f, 220f)
        titleText(c, 640f, 260f, 170f)
        c.restore()
        val a2 = ((t - 0.9f) / 0.6f).coerceIn(0f, 1f)
        txt(c, "T O W E R   D E F E N S E", 640f, 320f, 30f, Color.argb((a2 * 255).toInt(), 200, 180, 255), Paint.Align.CENTER)
        val a3 = ((t - 1.7f) / 0.8f).coerceIn(0f, 1f)
        txt(c, "A game by", 640f, 400f, 26f, Color.argb((a3 * 255).toInt(), 220, 210, 255), Paint.Align.CENTER)
        txt(c, CREDIT_NAME.uppercase(), 640f, 468f, 66f, Color.argb((a3 * 255).toInt(), 255, 216, 74), Paint.Align.CENTER)
        val prog = (t / 4.2f).coerceIn(0f, 1f)
        p.style = Paint.Style.FILL
        p.color = col(0xFF241A40)
        rect.set(340f, 560f, 940f, 580f)
        c.drawRoundRect(rect, 8f, 8f, p)
        p.color = col(0xFF7C4CE0)
        rect.set(344f, 564f, 344f + 592f * prog, 576f)
        c.drawRoundRect(rect, 6f, 6f, p)
        val blink = 0.5f + 0.5f * sin(gt * 4f)
        txt(c, "TAP TO SKIP", 640f, 604f, 20f, Color.argb((blink * 200).toInt(), 255, 255, 255), Paint.Align.CENTER, false)
    }

    // ================================================================= menu
    private fun drawMenu(c: Canvas) {
        backdrop(c)
        val bob = sin(gt * 2f) * 6f
        titleText(c, 640f, 170f + bob, 140f)
        txt(c, "T O W E R   D E F E N S E", 640f, 226f + bob, 26f, col(0xFFC8B4FF), Paint.Align.CENTER)
        button(c, 450f, 262f, 380f, 76f, "PLAY", col(0xFF3FBF55), true, 40) { selLevel = frontierLevel(); go(Scr.LEVELS) }
        button(c, 450f, 350f, 380f, 66f, "UPGRADES", col(0xFF7C4CE0), true, 30) { go(Scr.UPGRADES) }
        button(c, 450f, 428f, 380f, 66f, "SETTINGS", col(0xFFE0A02E), true, 30) { go(Scr.SETTINGS) }
        button(c, 450f, 506f, 380f, 66f, "CREDITS", col(0xFF3A8AE0), true, 30) { go(Scr.CREDITS) }
        gemsBadge(c)
        drawStar(c, 36f, 36f, 16f, col(0xFFFFD84A))
        txt(c, "${Save.totalStars()}/${MAX_LEVEL * 3}", 62f, 46f, 26f, Color.WHITE)
        txt(c, "Created by $CREDIT_NAME", 640f, 706f, 24f, col(0xFFFFD84A), Paint.Align.CENTER)
    }

    // ================================================================= settings
    private fun drawSettings(c: Canvas) {
        backdrop(c)
        txt(c, "SETTINGS", 640f, 90f, 56f, Color.WHITE, Paint.Align.CENTER)
        panel(c, 340f, 130f, 600f, 430f, Color.argb(200, 24, 16, 48))
        txt(c, "MUSIC", 400f, 232f, 28f, Color.WHITE)
        button(c, 600f, 192f, 64f, 52f, "-", col(0xFF7C4CE0), Save.musicVol > 0, 30) {
            Save.musicVol = max(0, Save.musicVol - 1); Save.save(); SoundBank.applyVolumes()
        }
        volBar(c, 676f, 192f, 252f, 52f, Save.musicVol)
        button(c, 940f, 192f, 64f, 52f, "+", col(0xFF7C4CE0), Save.musicVol < 10, 30) {
            Save.musicVol = min(10, Save.musicVol + 1); Save.save(); SoundBank.applyVolumes()
        }
        txt(c, "SOUND FX", 400f, 322f, 28f, Color.WHITE)
        button(c, 600f, 282f, 64f, 52f, "-", col(0xFF7C4CE0), Save.sfxVol > 0, 30) {
            Save.sfxVol = max(0, Save.sfxVol - 1); Save.save()
        }
        volBar(c, 676f, 282f, 252f, 52f, Save.sfxVol)
        button(c, 940f, 282f, 64f, 52f, "+", col(0xFF7C4CE0), Save.sfxVol < 10, 30) {
            Save.sfxVol = min(10, Save.sfxVol + 1); Save.save()
        }
        txt(c, "SHAKE", 400f, 412f, 28f, Color.WHITE)
        button(c, 676f, 372f, 252f, 52f, if (Save.shakeOn) "ON" else "OFF", if (Save.shakeOn) col(0xFF3FBF55) else col(0xFF5A4A6A), true, 26) {
            Save.shakeOn = !Save.shakeOn; Save.save()
        }
        txt(c, "SOUND", 400f, 502f, 28f, Color.WHITE)
        button(c, 676f, 462f, 252f, 52f, if (Save.soundOn) "ON" else "OFF", if (Save.soundOn) col(0xFF3FBF55) else col(0xFF5A4A6A), true, 26) {
            SoundBank.setMaster(!SoundBank.masterOn())
        }
        button(c, 20f, 20f, 150f, 56f, "BACK", col(0xFFE0453A), true, 26) { go(Scr.MENU) }
    }

    private fun volBar(c: Canvas, x: Float, y: Float, w: Float, h: Float, v: Int) {
        p.style = Paint.Style.FILL
        p.color = col(0xFF2A1F45)
        rect.set(x, y, x + w, y + h)
        c.drawRoundRect(rect, 8f, 8f, p)
        p.color = col(0xFFFFD84A)
        rect.set(x + 4f, y + 4f, x + 4f + (w - 8f) * v / 10f, y + h - 4f)
        c.drawRoundRect(rect, 6f, 6f, p)
        txt(c, "$v", x + w / 2f, y + h / 2f + 9f, 26f, Color.WHITE, Paint.Align.CENTER)
    }

    // ================================================================= credits
    private fun drawCredits(c: Canvas) {
        backdrop(c)
        txt(c, "CREDITS", 640f, 90f, 56f, Color.WHITE, Paint.Align.CENTER)
        panel(c, 290f, 120f, 700f, 440f, Color.argb(200, 24, 16, 48))
        txt(c, "JUNSHIN", 640f, 190f, 44f, col(0xFFE8DAFF), Paint.Align.CENTER)
        txt(c, "Created & developed by", 640f, 250f, 26f, col(0xFFC8B4FF), Paint.Align.CENTER)
        val pulse = 1f + 0.03f * sin(gt * 3f)
        c.save()
        c.scale(pulse, pulse, 640f, 318f)
        txt(c, CREDIT_NAME.uppercase(), 640f, 330f, 64f, col(0xFFFFD84A), Paint.Align.CENTER)
        c.restore()
        txt(c, "Game design  *  Programming  *  Pixel art  *  Animation", 640f, 400f, 20f, Color.WHITE, Paint.Align.CENTER, false)
        txt(c, "Thank you for playing!", 640f, 478f, 28f, col(0xFF6CFFB0), Paint.Align.CENTER)
        button(c, 20f, 20f, 150f, 56f, "BACK", col(0xFFE0453A), true, 26) { go(Scr.MENU) }
        txt(c, "Created by $CREDIT_NAME", 640f, 706f, 24f, col(0xFFFFD84A), Paint.Align.CENTER)
    }

    // ================================================================= level select
    private fun drawLevels(c: Canvas) {
        plainBg(c)
        txt(c, "SELECT LEVEL", 640f, 62f, 48f, Color.WHITE, Paint.Align.CENTER)
        button(c, 20f, 14f, 150f, 52f, "BACK", col(0xFFE0453A), true, 26) { go(Scr.MENU) }
        gemsBadge(c)

        // world tabs: jump straight to a world
        val topWorld = ((lvScroll + lvHdr * 0.5f) / lvWorldH).toInt().coerceIn(0, 9)
        val tabW = 118f
        for (wd in 0 until 10) {
            val x = 20f + wd * (tabW + 4.4f)
            val th = THEMES[wd]
            val open = Save.levelOpen(wd * 10 + 1)
            val base = if (open) Pix.shade(th.path, 0.8f) else col(0xFF3A3450)
            p.style = Paint.Style.FILL
            p.color = Pix.shade(base, 0.55f)
            rect.set(x, 82f + 4f, x + tabW, 82f + 34f)
            c.drawRoundRect(rect, 9f, 9f, p)
            p.color = base
            rect.set(x, 82f, x + tabW, 82f + 30f)
            c.drawRoundRect(rect, 9f, 9f, p)
            if (wd == topWorld) {
                p.style = Paint.Style.STROKE
                p.strokeWidth = 3f
                p.color = Color.WHITE
                rect.set(x - 1f, 81f, x + tabW + 1f, 113f)
                c.drawRoundRect(rect, 10f, 10f, p)
                p.style = Paint.Style.FILL
            }
            txt(c, "${wd * 10 + 1}-${wd * 10 + 10}", x + tabW / 2f, 104f, 19f, if (open) Color.WHITE else col(0xFF8A86A0), Paint.Align.CENTER, false)
            addBtn(x, 82f, tabW, 32f) { lvScroll = lvClamp(wd * lvWorldH); lvVel = 0f }
        }

        // scrolling list
        c.save()
        c.clipRect(0f, lvTop, 1280f, lvBot)
        clipOn = true; clipL = 0f; clipT = lvTop; clipR = 1280f; clipB = lvBot
        for (wd in 0 until 10) {
            val top = lvTop - lvScroll + wd * lvWorldH
            if (top + lvWorldH < lvTop || top > lvBot) continue
            val th = THEMES[wd]
            // world banner
            p.style = Paint.Style.FILL
            p.color = Pix.shade(th.c1, 0.9f)
            rect.set(20f, top + 4f, 1260f, top + lvHdr - 6f)
            c.drawRoundRect(rect, 10f, 10f, p)
            p.color = Pix.lighten(th.path, 0.1f)
            rect.set(20f, top + lvHdr - 10f, 1260f, top + lvHdr - 6f)
            c.drawRect(rect, p)
            txt(c, "WORLD ${wd + 1}  -  ${th.name.uppercase()}", 36f, top + 38f, 26f, Color.WHITE)
            val bn = ENEMIES[BOSS_IDX[wd]].name
            txt(c, "Boss: $bn", 1244f, top + 36f, 20f, col(0xFFFFE9A8), Paint.Align.RIGHT, false)
            for (k in 0 until 10) {
                val n = wd * 10 + k + 1
                val y = top + lvHdr + k * lvRow
                if (y + lvRow < lvTop || y > lvBot) continue
                drawLevelRow(c, n, y)
            }
        }
        clipOn = false
        c.restore()

        // scroll bar
        val barH = (lvBot - lvTop)
        val thumbH = max(36f, barH * barH / (barH + lvMax()))
        val thumbY = lvTop + (barH - thumbH) * (if (lvMax() > 0f) lvScroll / lvMax() else 0f)
        p.style = Paint.Style.FILL
        p.color = Color.argb(70, 255, 255, 255)
        rect.set(1268f, lvTop, 1274f, lvBot)
        c.drawRoundRect(rect, 3f, 3f, p)
        p.color = Color.argb(200, 200, 180, 255)
        rect.set(1268f, thumbY, 1274f, thumbY + thumbH)
        c.drawRoundRect(rect, 3f, 3f, p)

        // bottom bar
        panel(c, 20f, 634f, 1240f, 78f, col(0xFF1E1633))
        val lv = Levels.get(selLevel)
        txt(c, "LEVEL $selLevel  -  ${lv.name}", 40f, 668f, 26f, Color.WHITE)
        txt(c, "Total stars ${Save.totalStars()}/${MAX_LEVEL * 3}   *   drag the list to scroll", 40f, 696f, 18f, col(0xFFC8B4FF), Paint.Align.LEFT, false)
        for (s2 in 0 until 3) drawStar(c, 820f + s2 * 34f, 673f, 14f, if (Save.stars[selLevel] > s2) col(0xFFFFD84A) else col(0xFF2A2440))
        button(c, 990f, 642f, 250f, 60f, "START", col(0xFF3FBF55), Save.levelOpen(selLevel), 30) { startLevel(selLevel) }
    }

    private fun drawLevelRow(c: Canvas, n: Int, y: Float) {
        val lv = Levels.get(n)
        val th = THEMES[lv.theme]
        val open = Save.levelOpen(n)
        val x = 20f
        val w = 1230f
        val h = lvRow - 8f
        val base = if (open) Pix.shade(th.c1, 1.15f) else col(0xFF2A2440)
        p.style = Paint.Style.FILL
        p.color = Pix.shade(base, 0.55f)
        rect.set(x, y + 5f, x + w, y + h)
        c.drawRoundRect(rect, 12f, 12f, p)
        p.color = if (n == selLevel) Pix.lighten(base, 0.12f) else base
        rect.set(x, y, x + w, y + h - 5f)
        c.drawRoundRect(rect, 12f, 12f, p)
        if (n == selLevel) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f
            p.color = Color.WHITE
            rect.set(x - 2f, y - 2f, x + w + 2f, y + h - 3f)
            c.drawRoundRect(rect, 13f, 13f, p)
            p.style = Paint.Style.FILL
        }
        // map thumbnail (1/8 scale of the board)
        val tx0 = x + 12f
        val ty0 = y + 6f
        p.color = Pix.shade(th.c1, if (open) 1f else 0.6f)
        rect.set(tx0, ty0, tx0 + 128f, ty0 + 72f)
        c.drawRect(rect, p)
        c.save()
        c.clipRect(tx0, ty0, tx0 + 128f, ty0 + 72f)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 6f
        p.strokeCap = Paint.Cap.ROUND
        p.color = Pix.shade(Pix.lighten(th.path, 0.15f), if (open) 1f else 0.6f)
        for (pth in lv.paths) {
            path.reset()
            for (i in pth.wp.indices) {
                val px = tx0 + (pth.px[i] - MAP_X) / 8f
                val py = ty0 + (pth.py[i] - MAP_Y) / 8f
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            c.drawPath(path, p)
        }
        p.style = Paint.Style.FILL
        for (pth in lv.paths) {
            val l = pth.wp.size - 1
            p.color = col(0xFFB06CFF)
            c.drawCircle(tx0 + (pth.px[0] - MAP_X) / 8f, ty0 + (pth.py[0] - MAP_Y) / 8f, 4f, p)
            p.color = col(0xFF4CE0FF)
            c.drawCircle(tx0 + (pth.px[l] - MAP_X) / 8f, ty0 + (pth.py[l] - MAP_Y) / 8f, 4f, p)
        }
        c.restore()
        p.style = Paint.Style.FILL
        val tc = if (open) Color.WHITE else col(0xFF8A86A0)
        txt(c, "LEVEL $n", x + 158f, y + 34f, 30f, tc)
        txt(c, lv.name, x + 158f, y + 58f, 20f, if (open) Pix.lighten(th.edge, 0.5f) else col(0xFF8A86A0), Paint.Align.LEFT, false)
        val tag = if (n % 10 == 0) "BOSS: ${ENEMIES[BOSS_IDX[n / 10 - 1]].name}" else if (n % 5 == 0) "ELITE" else ""
        val lanes = lv.paths.size
        txt(c, "${lv.waves.size} waves  *  $lanes lane${if (lanes > 1) "s" else ""}  ${if (tag.isEmpty()) "" else "*  $tag"}", x + 158f, y + 80f, 17f, if (open) col(0xFFC8B4FF) else col(0xFF6A6680), Paint.Align.LEFT, false)
        if (open) {
            for (s2 in 0 until 3) drawStar(c, x + w - 300f + s2 * 36f, y + 34f, 14f, if (Save.stars[n] > s2) col(0xFFFFD84A) else col(0xFF2A2440))
        } else {
            drawLock(c, x + w - 100f, y + h / 2f - 4f, 30f)
        }
        addBtn(x, y, w, h) {
            if (!open) toast("Clear level ${n - 1} first")
            else if (selLevel == n) startLevel(n)
            else selLevel = n
        }
        if (open && n == selLevel) {
            button(c, x + w - 150f, y + 14f, 130f, 52f, "PLAY", col(0xFF3FBF55), true, 24) { startLevel(n) }
        }
    }

    // ================================================================= upgrades
    private fun buyMeta(i: Int) {
        val m = METAS[i]
        val lv = Save.metaLv[i]
        if (lv >= m.max) return
        val cost = m.base * (lv + 1)
        if (Save.gems < cost) { toast("Not enough gems"); return }
        Save.gems -= cost
        Save.metaLv[i]++
        Save.save()
    }

    private fun unlockTower(i: Int) {
        val d = TOWERS[i]
        if (Save.unlocked[i]) return
        if (Save.gems < d.unlock) { toast("Not enough gems"); return }
        Save.gems -= d.unlock
        Save.unlocked[i] = true
        Save.save()
        toast("${d.name} unlocked!")
    }

    private fun drawUpgrades(c: Canvas) {
        plainBg(c)
        txt(c, "UPGRADES", 640f, 62f, 48f, Color.WHITE, Paint.Align.CENTER)
        button(c, 20f, 14f, 150f, 52f, "BACK", col(0xFFE0453A), true, 26) { go(Scr.MENU) }
        gemsBadge(c)
        for (i in METAS.indices) {
            val m = METAS[i]
            val lv = Save.metaLv[i]
            val x = 24f + (i / 7) * 300f
            val y = 96f + (i % 7) * 84f
            panel(c, x, y, 292f, 76f, col(0xFF241A40))
            txt(c, m.name, x + 10f, y + 24f, 18f, Color.WHITE)
            wrapText(c, m.desc, x + 10f, y + 66f, 272f, 12f, col(0xFFC8B4FF), 15f)
            p.style = Paint.Style.FILL
            for (k in 0 until m.max) {
                p.color = if (k < lv) col(0xFFFFD84A) else col(0xFF3A3058)
                val bx = x + 10f + k * 11f
                c.drawRect(bx, y + 32f, bx + 8f, y + 46f, p)
            }
            val maxed = lv >= m.max
            val cost = m.base * (lv + 1)
            button(c, x + 194f, y + 12f, 88f, 40f, if (maxed) "MAX" else "$cost", col(0xFF2E9AD0), !maxed && Save.gems >= cost, 20) { buyMeta(i) }
            if (!maxed) drawGem(c, x + 208f, y + 32f, 8f)
        }
        txt(c, "TOWER VAULT", 944f, 112f, 28f, Color.WHITE, Paint.Align.CENTER)
        for (i in TOWERS.indices) {
            val d = TOWERS[i]
            val x = 646f + (i % 6) * 99f
            val y = 128f + (i / 6) * 96f
            val open = Save.unlocked[i]
            panel(c, x, y, 93f, 88f, if (i == selTowerDef) col(0xFF4C3A8A) else col(0xFF241A40))
            drawBmp(c, Sprites.tower(i, ((gt * 2.4f + i).toInt()) and 1), x + 46f, y + 32f, 0.6f, 0.6f, if (open) bmpP else dimP)
            txt(c, d.name, x + 46f, y + 78f, 12f, if (open) Color.WHITE else col(0xFF8A86A0), Paint.Align.CENTER, false)
            if (!open) drawLock(c, x + 76f, y + 16f, 16f)
            addBtn(x, y, 93f, 88f) { selTowerDef = i }
        }
        val d = TOWERS[selTowerDef]
        panel(c, 646f, 520f, 592f, 180f, col(0xFF1E1633))
        txt(c, d.name, 664f, 552f, 28f, Color.WHITE)
        wrapText(c, d.desc, 664f, 578f, 380f, 17f, col(0xFFC8B4FF), 21f)
        if (d.id == TW.MINT) {
            txt(c, "Income each wave", 664f, 660f, 17f, Color.WHITE, Paint.Align.LEFT, false)
        } else if (d.id == TW.BEACON || d.id == TW.CHRONO) {
            txt(c, "Support   RNG ${d.range.toInt()}", 664f, 660f, 17f, Color.WHITE, Paint.Align.LEFT, false)
        } else {
            txt(c, "DMG ${fmt(d.dmg)}   RNG ${d.range.toInt()}   RATE ${fmt(d.rate)}/s", 664f, 660f, 17f, Color.WHITE, Paint.Align.LEFT, false)
        }
        txt(c, "Cost ${d.cost} gold", 664f, 684f, 17f, col(0xFFFFE066), Paint.Align.LEFT, false)
        if (Save.unlocked[selTowerDef]) {
            txt(c, "UNLOCKED", 1140f, 622f, 24f, col(0xFF6CFFB0), Paint.Align.CENTER)
        } else {
            button(c, 1040f, 580f, 180f, 64f, "${d.unlock}", col(0xFF2E9AD0), Save.gems >= d.unlock, 28) { unlockTower(selTowerDef) }
            drawGem(c, 1060f, 612f, 11f)
            txt(c, "UNLOCK", 1130f, 668f, 18f, Color.WHITE, Paint.Align.CENTER, false)
        }
    }

    // ================================================================= play
    private fun drawPortal(c: Canvas, x: Float, y: Float, color: Int, spawn: Boolean) {
        val cx = x.coerceIn(24f, 1000f)
        val cy = y.coerceIn(MAP_Y + 24f, MAP_Y + 552f)
        val rr = Color.red(color)
        val gg = Color.green(color)
        val bb = Color.blue(color)
        p.style = Paint.Style.FILL
        p.color = Color.argb(70, rr, gg, bb)
        c.drawCircle(cx, cy, 30f + sin(gt * 3f) * 3f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        for (i in 0 until 3) {
            val r = 10f + i * 8f + sin(gt * 4f + i) * 2f
            p.color = Color.argb(210 - i * 50, rr, gg, bb)
            val a = gt * (if (spawn) 120f else -120f) + i * 60f
            rect.set(cx - r, cy - r, cx + r, cy + r)
            c.drawArc(rect, a, 240f, false, p)
        }
        p.style = Paint.Style.FILL
        p.color = if (spawn) col(0xFF1A0F2E) else Color.WHITE
        c.drawCircle(cx, cy, 6f, p)
    }

    /** Picks the tower frame: attack frames play out of Tower.atk, otherwise a slow idle flicker. */
    private fun towerFrame(t: Tower): Int {
        if (t.atk > 0.55f) return 2
        if (t.atk > 0.12f) return 3
        return if (((gt * 2.4f + t.gx * 0.9f + t.gy * 1.7f).toInt() and 1) == 1) 1 else 0
    }

    private fun drawTower(c: Canvas, t: Tower) {
        val id = t.def.id
        val bmp = Sprites.tower(id, towerFrame(t))
        val s = if (t.pop < 1f) easeOutBack(t.pop) else 1f
        // the sprite frames carry the kick now, so the squash is kept subtle
        val sx = s * (1f + 0.03f * t.recoil)
        val sy = s * (1f - 0.06f * t.recoil)
        val cx = t.x
        val cy = t.y - 4f + 2f * t.recoil
        if (t.lvl >= 3) {
            p.style = Paint.Style.FILL
            p.color = Color.argb((70 + 40 * sin(gt * 4f)).toInt(), Color.red(t.def.color), Color.green(t.def.color), Color.blue(t.def.color))
            c.drawCircle(t.x, t.y + 10f, 30f, p)
        }
        c.save()
        if (t.faceLeft) c.scale(-1f, 1f, cx, cy)
        drawBmp(c, bmp, cx, cy, sx, sy, if (t.jamT > 0f) jamP else bmpP)
        c.restore()
        if (t.buffDmg > 0f) {
            // Beacon buff: little gold chevrons rising above the tower
            p.style = Paint.Style.FILL
            p.color = Color.argb((170 + 60 * sin(gt * 6f)).toInt(), 255, 224, 90)
            val by = t.y - 44f - 2f * sin(gt * 4f)
            path.reset()
            path.moveTo(t.x - 6f, by + 4f); path.lineTo(t.x, by - 3f); path.lineTo(t.x + 6f, by + 4f)
            path.lineTo(t.x + 6f, by + 8f); path.lineTo(t.x, by + 1f); path.lineTo(t.x - 6f, by + 8f); path.close()
            c.drawPath(path, p)
        }
        if (t.drainT > 0f) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = Color.argb(150, 170, 60, 200)
            rect.set(t.x - 22f, t.y - 26f, t.x + 22f, t.y + 18f)
            c.drawArc(rect, gt * 200f, 100f, false, p)
            c.drawArc(rect, gt * 200f + 180f, 100f, false, p)
            p.style = Paint.Style.FILL
        }
        if (t.atk > 0.45f) {
            // muzzle flare: soft glow in the tower colour with a hot white core, fading with the attack timer
            val k = ((t.atk - 0.45f) / 0.55f).coerceIn(0f, 1f)
            val mx = cx + (if (t.faceLeft) -1f else 1f) * Sprites.muzzleX(id) * s
            val my = cy + Sprites.muzzleY(id) * s
            p.style = Paint.Style.FILL
            p.color = Color.argb((90 * k).toInt(), Color.red(t.def.color), Color.green(t.def.color), Color.blue(t.def.color))
            c.drawCircle(mx, my, 10f + 12f * k, p)
            p.color = Color.argb((200 * k).toInt(), 255, 255, 235)
            c.drawCircle(mx, my, 3f + 4f * k, p)
        }
        p.style = Paint.Style.FILL
        for (i in 0 until t.lvl) {
            p.color = col(0xFF15131F)
            c.drawRect(t.x - 17f + i * 12f, t.y + 22f, t.x - 5f + i * 12f, t.y + 32f, p)
            p.color = col(0xFFFFD84A)
            c.drawRect(t.x - 15f + i * 12f, t.y + 24f, t.x - 7f + i * 12f, t.y + 30f, p)
        }
    }

    private fun drawEnemy(c: Canvas, e: Enemy) {
        val d = e.def
        val animated = Sprites.animated(d.shape)
        val frame = if (animated) (e.anim * (if (d.flying) 7f else 4.5f)).toInt() % Sprites.frameCount(d.shape) else 0
        val bmp = Sprites.enemy(e.type, frame)
        val bob = sin(e.anim * (if (d.flying) 5f else 7f))
        var cy = e.y
        if (d.flying) {
            p.style = Paint.Style.FILL
            p.color = Color.argb(60, 0, 0, 0)
            rect.set(e.x - bmp.width * 0.3f, e.y + 14f, e.x + bmp.width * 0.3f, e.y + 24f)
            c.drawOval(rect, p)
            cy -= 14f + bob * 5f
        } else {
            cy -= 4f
        }
        // aura sources show their reach
        val fl = d.flags
        if ((fl and (F_HASTE or F_ARMORAURA or F_DRAIN or F_CLEANSE)) != 0) {
            val big = d.scale >= 7
            val ar = if ((fl and F_DRAIN) != 0) (if (big) 150f else 100f) else if ((fl and F_CLEANSE) != 0) 110f else if (big) 170f else 120f
            val ac = if ((fl and F_DRAIN) != 0) col(0xFFA03CC0) else if ((fl and F_CLEANSE) != 0) col(0xFFE8FFF0) else if ((fl and F_HASTE) != 0) col(0xFFFFB02E) else col(0xFF6CA8FF)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = Color.argb((55 + 30 * sin(gt * 3f)).toInt(), Color.red(ac), Color.green(ac), Color.blue(ac))
            c.drawCircle(e.x, e.y, ar, p)
            p.style = Paint.Style.FILL
        }
        val pt = when {
            e.phased -> phaseP
            e.flash > 0f -> flashP
            e.glueT > 0f -> glueP
            e.slowT > 0f -> slowP
            e.poisonT > 0f -> poisonP
            e.burnT > 0f -> burnP
            (fl and F_STEALTH) != 0 && e.revealT <= 0f -> ghostP
            else -> bmpP
        }
        c.save()
        if (e.faceLeft) c.scale(-1f, 1f, e.x, cy)
        drawBmp(c, bmp, e.x, cy, 1f - bob * 0.03f, 1f + bob * 0.05f, pt)
        c.restore()
        drawStatusFx(c, e, cy, bmp)
        if (e.hp < e.maxHp || e.shield > 0f) {
            val bw = max(30f, bmp.width * 0.8f)
            val by = cy - bmp.height / 2f - 8f
            p.style = Paint.Style.FILL
            p.color = col(0xAA000000)
            c.drawRect(e.x - bw / 2f - 1f, by - 1f, e.x + bw / 2f + 1f, by + 5f, p)
            val f = (e.hp / e.maxHp).coerceIn(0f, 1f)
            p.color = if (f > 0.5f) col(0xFF4CD964) else if (f > 0.25f) col(0xFFFFD84A) else col(0xFFE0453A)
            c.drawRect(e.x - bw / 2f, by, e.x - bw / 2f + bw * f, by + 4f, p)
            if (e.shield > 0f) {
                val sf = (e.shield / (e.maxHp * 0.8f)).coerceIn(0f, 1f)
                p.color = col(0xFF5CC8FF)
                c.drawRect(e.x - bw / 2f, by - 4f, e.x - bw / 2f + bw * sf, by - 1f, p)
            }
        }
    }

    private fun drawBullet(c: Canvas, b: Bullet) {
        p.style = Paint.Style.FILL
        val deg = b.ang * 57.29578f
        val dx = cos(b.ang)
        val dy = sin(b.ang)
        when (b.tid) {
            TW.ARCHER -> {
                // wooden arrow: shaft, steel head, green fletching
                c.save()
                c.rotate(deg, b.x, b.y)
                p.color = col(0xFFB8864A); c.drawRect(b.x - 11f, b.y - 1.5f, b.x + 6f, b.y + 1.5f, p)
                p.color = col(0xFF4CAF50)
                c.drawRect(b.x - 12f, b.y - 4f, b.x - 7f, b.y - 1f, p)
                c.drawRect(b.x - 12f, b.y + 1f, b.x - 7f, b.y + 4f, p)
                p.color = col(0xFFE8E8F0)
                path.reset()
                path.moveTo(b.x + 12f, b.y)
                path.lineTo(b.x + 5f, b.y - 4f)
                path.lineTo(b.x + 5f, b.y + 4f)
                path.close()
                c.drawPath(path, p)
                c.restore()
            }
            TW.CANNON -> {
                // iron ball with rim light and a smoky streak
                p.color = Color.argb(70, 120, 120, 140)
                c.drawCircle(b.x - dx * 9f, b.y - dy * 9f, 5f, p)
                p.color = col(0xFF15131F); c.drawCircle(b.x, b.y, 8f, p)
                p.color = col(0xFF3A3A4A); c.drawCircle(b.x, b.y, 6.5f, p)
                p.color = col(0xFF8A8AA0); c.drawCircle(b.x - 2.5f, b.y - 2.5f, 2.2f, p)
            }
            TW.FROST -> {
                // spinning ice shard
                c.save()
                c.rotate(gt * 360f, b.x, b.y)
                p.color = col(0xFF5CC8FF)
                path.reset()
                path.moveTo(b.x, b.y - 9f)
                path.lineTo(b.x + 5f, b.y)
                path.lineTo(b.x, b.y + 9f)
                path.lineTo(b.x - 5f, b.y)
                path.close()
                c.drawPath(path, p)
                p.color = col(0xFFE8FAFF)
                path.reset()
                path.moveTo(b.x, b.y - 5f)
                path.lineTo(b.x + 2.5f, b.y)
                path.lineTo(b.x, b.y + 5f)
                path.lineTo(b.x - 2.5f, b.y)
                path.close()
                c.drawPath(path, p)
                c.restore()
            }
            TW.GATLING -> {
                // hot tracer streak
                c.save()
                c.rotate(deg, b.x, b.y)
                p.color = Color.argb(110, 255, 160, 60); c.drawRect(b.x - 10f, b.y - 1.5f, b.x - 2f, b.y + 1.5f, p)
                p.color = col(0xFFFFE066); c.drawRect(b.x - 5f, b.y - 2f, b.x + 4f, b.y + 2f, p)
                p.color = Color.WHITE; c.drawRect(b.x, b.y - 1f, b.x + 4f, b.y + 1f, p)
                c.restore()
            }
            TW.SENTRY -> {
                // small pellet; red-hot when it pierces armor
                val pierce = b.pierce
                c.save()
                c.rotate(deg, b.x, b.y)
                p.color = if (pierce) Color.argb(110, 255, 90, 70) else Color.argb(110, 170, 210, 255)
                c.drawRect(b.x - 7f, b.y - 1f, b.x - 1f, b.y + 1f, p)
                p.color = if (pierce) col(0xFFFF5A4A) else col(0xFFD0D8E8)
                c.drawRect(b.x - 2f, b.y - 2f, b.x + 3f, b.y + 2f, p)
                p.color = Color.WHITE; c.drawRect(b.x + 1f, b.y - 1f, b.x + 3f, b.y + 1f, p)
                c.restore()
            }
            TW.POISON -> {
                // toxic glob (sprite) that sheds drips
                p.color = Color.argb(130, 124, 209, 60)
                c.drawCircle(b.x - dx * 8f, b.y - dy * 8f + 1f, 2.5f, p)
                c.drawCircle(b.x - dx * 13f, b.y - dy * 13f + 2f, 1.8f, p)
                drawBmp(c, Sprites.proj(Sprites.PROJ_POISON, (gt * 12f + b.sx * 0.05f).toInt()), b.x, b.y, 1f, 1f, bmpP)
            }
            TW.GLUE -> {
                // sticky pink glob (sprite) trailing strings
                p.color = Color.argb(120, 240, 128, 192)
                c.drawCircle(b.x - dx * 8f, b.y - dy * 8f, 3f, p)
                c.drawCircle(b.x - dx * 14f, b.y - dy * 14f, 2f, p)
                drawBmp(c, Sprites.proj(Sprites.PROJ_GLUE, (gt * 9f + b.sx * 0.05f).toInt()), b.x, b.y, 1f, 1f, bmpP)
            }
            TW.FLAK -> {
                // finned air-burst shell with a flickering exhaust
                c.save()
                c.rotate(deg, b.x, b.y)
                p.color = if (((gt * 40f).toInt() and 1) == 0) col(0xFFFFD84A) else col(0xFFFF6A2E)
                c.drawRect(b.x - 12f, b.y - 2f, b.x - 7f, b.y + 2f, p)
                p.color = col(0xFFFFB84C); c.drawRect(b.x - 7f, b.y - 3.5f, b.x + 4f, b.y + 3.5f, p)
                p.color = col(0xFF15131F); c.drawRect(b.x - 2f, b.y - 3.5f, b.x, b.y + 3.5f, p)
                p.color = col(0xFFE0453A)
                path.reset()
                path.moveTo(b.x + 9f, b.y)
                path.lineTo(b.x + 4f, b.y - 3.5f)
                path.lineTo(b.x + 4f, b.y + 3.5f)
                path.close()
                c.drawPath(path, p)
                c.restore()
            }
            TW.MORTAR -> {
                // lobbed shell (sprite with flickering fuse) over its ground shadow
                val sy = b.y - b.h
                p.color = Color.argb(80, 0, 0, 0)
                rect.set(b.x - 8f, b.y - 3f, b.x + 8f, b.y + 3f)
                c.drawOval(rect, p)
                drawBmp(c, Sprites.proj(Sprites.PROJ_MORTAR, (gt * 18f).toInt()), b.x, sy - 3f, 1f, 1f, bmpP)
            }
            else -> {
                p.color = Color.WHITE; c.drawCircle(b.x, b.y, 4f, p)
            }
        }
    }

    private fun drawBeam(c: Canvas, b: Beam) {
        val a = (b.life / b.maxLife).coerceIn(0f, 1f)
        val r = Color.red(b.color)
        val gC = Color.green(b.color)
        val bl = Color.blue(b.color)
        val w0 = b.width * (0.5f + 0.5f * a)
        path.reset()
        path.moveTo(b.x1, b.y1)
        if (b.jag) {
            val segs = 6
            val dx = b.x2 - b.x1
            val dy = b.y2 - b.y1
            val len = max(1f, kotlin.math.hypot(dx, dy))
            val nx = -dy / len
            val ny = dx / len
            val ph = (gt * 40f).toInt() + b.seed
            for (i in 1 until segs) {
                val f = i / segs.toFloat()
                val off = (((ph * 31 + i * 17) % 21) - 10).toFloat()
                path.lineTo(b.x1 + dx * f + nx * off, b.y1 + dy * f + ny * off)
            }
        }
        path.lineTo(b.x2, b.y2)
        p.style = Paint.Style.STROKE
        p.strokeCap = Paint.Cap.ROUND
        // soft glow, coloured body, white-hot core
        p.strokeWidth = w0 * 2.6f
        p.color = Color.argb((90 * a).toInt(), r, gC, bl)
        c.drawPath(path, p)
        p.strokeWidth = w0
        p.color = Color.argb((255 * a).toInt(), r, gC, bl)
        c.drawPath(path, p)
        p.strokeWidth = max(1f, w0 * 0.4f)
        p.color = Color.argb((255 * a).toInt(), 255, 255, 255)
        c.drawPath(path, p)
        // impact flare + muzzle flare
        p.style = Paint.Style.FILL
        p.color = Color.argb((200 * a).toInt(), 255, 255, 255)
        c.drawCircle(b.x2, b.y2, w0 * 1.1f + 2f, p)
        p.color = Color.argb((160 * a).toInt(), r, gC, bl)
        c.drawCircle(b.x1, b.y1, w0 * 0.9f + 1f, p)
    }

    /** Debuff overlays drawn on top of the enemy sprite (they stack; the sprite tint only shows one). */
    private fun drawStatusFx(c: Canvas, e: Enemy, cy: Float, bmp: Bitmap) {
        val hw = bmp.width / 2f
        val hh = bmp.height / 2f
        val t = gt
        p.style = Paint.Style.FILL
        if (e.markT > 0f) {
            // Hex Totem curse: pulsing violet sigil over the head
            val a = (150 + 70 * sin(t * 8f)).toInt()
            p.color = Color.argb(a, 192, 96, 224)
            val my = cy - hh - 20f
            path.reset()
            path.moveTo(e.x, my - 8f); path.lineTo(e.x + 8f, my); path.lineTo(e.x, my + 8f); path.lineTo(e.x - 8f, my); path.close()
            c.drawPath(path, p)
            p.color = Color.argb(a, 255, 255, 255)
            c.drawCircle(e.x, my, 2.5f, p)
        }
        if (e.shred > 0f) {
            // stripped armor: orange cracks across the body
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = Color.argb(200, 255, 160, 60)
            c.drawLine(e.x - hw * 0.5f, cy - hh * 0.5f, e.x - hw * 0.1f, cy - hh * 0.1f, p)
            c.drawLine(e.x - hw * 0.1f, cy - hh * 0.1f, e.x - hw * 0.35f, cy + hh * 0.3f, p)
            c.drawLine(e.x + hw * 0.4f, cy - hh * 0.4f, e.x + hw * 0.15f, cy + hh * 0.05f, p)
            p.style = Paint.Style.FILL
        }
        if (e.stunT > 0f) {
            // frozen in time: yellow stars circle the head
            p.color = col(0xFFFFE066)
            for (k in 0 until 3) {
                val ang = t * 6f + k * 2.094f
                c.drawRect(e.x + cos(ang) * 12f - 2f, cy - hh - 10f + sin(ang) * 4f - 2f, e.x + cos(ang) * 12f + 2f, cy - hh - 10f + sin(ang) * 4f + 2f, p)
            }
        }
        if (e.haste > 1f) {
            // War Cry: speed streaks behind
            p.color = Color.argb(150, 255, 200, 90)
            val dir = if (e.faceLeft) 1f else -1f
            for (k in 0 until 3) c.drawRect(e.x + dir * (hw + 4f + k * 5f), cy - 6f + k * 6f, e.x + dir * (hw + 12f + k * 5f), cy - 4f + k * 6f, p)
        }
        if (e.auraArmor > 0f) {
            p.style = Paint.Style.STROKE
            p.strokeWidth = 2f
            p.color = Color.argb((90 + 50 * sin(t * 5f)).toInt(), 108, 168, 255)
            rect.set(e.x - hw * 0.9f, cy - hh * 0.9f, e.x + hw * 0.9f, cy + hh * 0.9f)
            c.drawOval(rect, p)
            p.style = Paint.Style.FILL
        }
        if (e.glueT > 0f) {
            // goo puddle at the feet; rooted enemies get strings up to the body
            val rooted = e.glueT <= e.glueRoot
            p.color = Color.argb(if (rooted) 180 else 110, 240, 128, 192)
            rect.set(e.x - hw * 0.95f, cy + hh - 6f, e.x + hw * 0.95f, cy + hh + 6f)
            c.drawOval(rect, p)
            p.color = Color.argb(210, 255, 190, 230)
            c.drawRect(e.x - hw * 0.45f, cy + hh - 3f, e.x - hw * 0.45f + 5f, cy + hh - 1f, p)
            if (rooted) {
                p.color = Color.argb(160, 240, 128, 192)
                for (k in -1..1) {
                    val sx = e.x + k * hw * 0.55f
                    c.drawRect(sx - 1.5f, cy + hh - 16f, sx + 1.5f, cy + hh - 3f, p)
                }
            }
        }
        if (e.slowT > 0f) {
            // ice crystals orbiting the feet
            for (k in 0 until 3) {
                val ang = t * 2.2f + k * 2.0944f
                val ix = e.x + cos(ang) * hw * 0.95f
                val iy = cy + hh * 0.55f + sin(ang) * 5f
                p.color = col(0xFFB8ECFF)
                path.reset()
                path.moveTo(ix, iy - 5f)
                path.lineTo(ix + 3.5f, iy)
                path.lineTo(ix, iy + 5f)
                path.lineTo(ix - 3.5f, iy)
                path.close()
                c.drawPath(path, p)
                p.color = Color.WHITE
                c.drawRect(ix - 1f, iy - 2f, ix + 1f, iy, p)
            }
        }
        if (e.poisonT > 0f) {
            // toxic bubbles rising off the body
            for (k in 0 until 3) {
                val ph = (t * 0.9f + k * 0.33f) % 1f
                val bx = e.x + (k - 1) * hw * 0.55f + sin(t * 4f + k) * 3f
                val by = cy + hh - ph * (bmp.height + 8f)
                p.color = Color.argb(((1f - ph) * 220).toInt(), 124, 209, 60)
                c.drawCircle(bx, by, 2.5f + (1f - ph) * 2.5f, p)
                p.color = Color.argb(((1f - ph) * 200).toInt(), 200, 255, 140)
                c.drawRect(bx - 1.5f, by - 1.5f, bx - 0.5f, by - 0.5f, p)
            }
        }
        if (e.burnT > 0f) {
            // flame tongues licking off the top, plus a rising ember
            val top = cy - hh - 2f
            for (k in -1..1) {
                val fh = 8f + 7f * (0.5f + 0.5f * sin(t * 18f + k * 2f))
                val fx = e.x + k * hw * 0.5f
                p.color = Color.argb(225, 255, 106, 46)
                c.drawRect(fx - 4f, top - fh, fx + 4f, top + 7f, p)
                p.color = Color.argb(235, 255, 216, 74)
                c.drawRect(fx - 2f, top - fh * 0.55f, fx + 2f, top + 7f, p)
            }
            val ph = (t * 1.6f) % 1f
            p.color = Color.argb(((1f - ph) * 230).toInt(), 255, 150, 60)
            c.drawRect(e.x + sin(t * 5f) * hw * 0.6f - 1.5f, top - 10f - ph * 22f, e.x + sin(t * 5f) * hw * 0.6f + 1.5f, top - 7f - ph * 22f, p)
        }
        if (e.shield > 0f) {
            // energy bubble with an orbiting glint
            val rr = max(hw, hh) + 8f
            p.style = Paint.Style.FILL
            p.color = Color.argb(34, 92, 200, 255)
            c.drawCircle(e.x, cy, rr, p)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = Color.argb((120 + 60 * sin(t * 5f)).toInt(), 92, 200, 255)
            c.drawCircle(e.x, cy, rr, p)
            p.style = Paint.Style.FILL
            p.color = Color.argb(200, 255, 255, 255)
            val gx = e.x + cos(t * 1.7f) * rr
            val gy = cy + sin(t * 1.7f) * rr
            c.drawRect(gx - 2.5f, gy - 2.5f, gx + 2.5f, gy + 2.5f, p)
        }
        p.style = Paint.Style.FILL
    }

    private fun drawPlay(c: Canvas) {
        val w = world ?: return
        val lv = w.level
        val th = THEMES[lv.theme]
        c.drawColor(col(0xFF0E0B1A))
        c.save()
        if (Save.shakeOn && w.shake > 0f) c.translate((rnd.nextFloat() - 0.5f) * w.shake * 14f, (rnd.nextFloat() - 0.5f) * w.shake * 14f)
        mapBmp?.let { c.drawBitmap(it, MAP_X.toFloat(), MAP_Y.toFloat(), null) }
        for (pth in lv.paths) {
            drawPortal(c, pth.px[0], pth.py[0], col(0xFFB06CFF), true)
            val l = pth.wp.size - 1
            drawPortal(c, pth.px[l], pth.py[l], col(0xFF4CE0FF), false)
        }
        // ambient particles
        p.style = Paint.Style.FILL
        for (i in 0 until 40) {
            val a = 0.4f + 0.6f * (0.5f + 0.5f * sin(gt * 2f + amb[i * 4 + 3]))
            p.color = Color.argb((a * 170).toInt(), Color.red(th.amb), Color.green(th.amb), Color.blue(th.amb))
            val sz = if (lv.theme == 2) 4f else 3f
            c.drawRect(MAP_X + amb[i * 4], MAP_Y + amb[i * 4 + 1], MAP_X + amb[i * 4] + sz, MAP_Y + amb[i * 4 + 1] + sz, p)
        }
        // placement ghost / selection
        val st = selTower
        if (st != null) {
            drawRange(c, st.x, st.y, w.rangeOf(st), Color.WHITE)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 3f
            p.color = col(0xFFFFD84A)
            rect.set(st.x - 30f, st.y - 30f, st.x + 30f, st.y + 30f)
            c.drawRoundRect(rect, 6f, 6f, p)
        }
        if (buildType >= 0 && touching && tx >= MAP_X && ty >= MAP_Y && tx < MAP_X + GW * TS && ty < MAP_Y + GH * TS) {
            val gx = ((tx - MAP_X) / TS).toInt()
            val gy = ((ty - MAP_Y) / TS).toInt()
            val ok = w.canBuild(gx, gy)
            val cx = MAP_X + gx * TS + TS / 2f
            val cy = MAP_Y + gy * TS + TS / 2f
            p.style = Paint.Style.FILL
            p.color = if (ok) Color.argb(90, 80, 255, 120) else Color.argb(90, 255, 70, 70)
            c.drawRect(cx - 32f, cy - 32f, cx + 32f, cy + 32f, p)
            if (TOWERS[buildType].range > 0f) drawRange(c, cx, cy, TOWERS[buildType].range * (1f + 0.03f * Save.metaLv[3]), Color.WHITE)
        }
        for (t in w.towers) drawTower(c, t)
        for (e in w.enemies) if (e.alive && !e.def.flying) drawEnemy(c, e)
        for (b in w.bullets) drawBullet(c, b)
        for (e in w.enemies) if (e.alive && e.def.flying) drawEnemy(c, e)
        for (b in w.beams) drawBeam(c, b)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 4f
        for (r in w.rings) {
            val f = 1f - (r.life / r.maxLife).coerceIn(0f, 1f)
            p.color = Color.argb(((1f - f) * 200).toInt(), Color.red(r.color), Color.green(r.color), Color.blue(r.color))
            c.drawCircle(r.x, r.y, r.maxR * f, p)
        }
        p.style = Paint.Style.FILL
        for (pt in w.parts) {
            val a = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            p.color = Color.argb((a * 255).toInt(), Color.red(pt.color), Color.green(pt.color), Color.blue(pt.color))
            c.drawRect(pt.x - pt.size / 2f, pt.y - pt.size / 2f, pt.x + pt.size / 2f, pt.y + pt.size / 2f, p)
        }
        for (ft in w.texts) {
            val a = (ft.life * 2f).coerceIn(0f, 1f)
            txt(c, ft.s, ft.x, ft.y, ft.size, Color.argb((a * 255).toInt(), Color.red(ft.color), Color.green(ft.color), Color.blue(ft.color)), Paint.Align.CENTER)
        }
        c.restore()

        // wave banner
        if (w.bannerT > 0f) {
            val t = w.bannerT
            val a = min(1f, min(t * 2f, (2.2f - t) * 4f))
            val slide = if (t > 1.8f) (t - 1.8f) * 600f else if (t < 0.4f) -(0.4f - t) * 600f else 0f
            txt(c, w.bannerText, 512f + slide, 330f, 72f, Color.argb((a * 255).toInt(), 255, 255, 255), Paint.Align.CENTER)
        }

        drawHud(c, w)
        lockBtns = paused || w.result != 0
        drawPalette(c, w)
        drawPanel(c, w)
        lockBtns = false
        drawOverlays(c, w)
        val pt = passiveTower
        if (pt != null && w.result == 0 && !paused) {
            drawPassivePick(c, w, pt)
        }
    }

    private fun drawRange(c: Canvas, x: Float, y: Float, r: Float, color: Int) {
        p.style = Paint.Style.FILL
        p.color = Color.argb(35, Color.red(color), Color.green(color), Color.blue(color))
        c.drawCircle(x, y, r, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2f
        p.color = Color.argb(150, Color.red(color), Color.green(color), Color.blue(color))
        c.drawCircle(x, y, r, p)
        p.style = Paint.Style.FILL
    }

    private fun drawHud(c: Canvas, w: World) {
        p.style = Paint.Style.FILL
        p.color = col(0xFF181226)
        c.drawRect(0f, 0f, 1280f, 72f, p)
        p.color = col(0xFF3A2A5E)
        c.drawRect(0f, 68f, 1280f, 72f, p)
        // heart beats (faster and bigger when lives are low), coin spins with an occasional glint
        val beat = max(0f, sin(gt * (if (w.lives <= 5) 9f else 4f)))
        val hs = 1f + (if (w.lives <= 5) 0.22f else 0.12f) * beat * beat
        drawBmp(c, Sprites.heart, 32f, 34.5f, hs, hs, bmpP)
        txt(c, "${w.lives}", 54f, 48f, 32f, if (w.lives <= 5) col(0xFFFF6060) else Color.WHITE)
        val spin = abs(cos(gt * 2.6f))
        drawBmp(c, Sprites.coin, 162f, 34f, 0.18f + 0.82f * spin, 1f, bmpP)
        txt(c, "${w.gold}", 184f, 48f, 32f, col(0xFFFFE066))
        txt(c, "LEVEL ${w.level.id}  -  ${w.level.name}", 640f, 34f, 22f, Color.WHITE, Paint.Align.CENTER)
        txt(c, "WAVE ${w.wave}/${w.totalWaves}", 640f, 60f, 22f, col(0xFFC8B4FF), Paint.Align.CENTER)
        button(c, 1124f, 8f, 64f, 52f, "SFX", if (Save.soundOn) col(0xFF3FBF55) else col(0xFF5A4A6A), true, 18) { SoundBank.setMaster(!SoundBank.masterOn()) }
        button(c, 1196f, 8f, 64f, 52f, "", col(0xFF3A8AE0), true, 20) { paused = true }
        p.style = Paint.Style.FILL
        p.color = Color.WHITE
        c.drawRect(1214f, 22f, 1222f, 46f, p)
        c.drawRect(1234f, 22f, 1242f, 46f, p)
    }

    private fun drawPalette(c: Canvas, w: World) {
        p.style = Paint.Style.FILL
        p.color = col(0xFF181226)
        c.drawRect(0f, 648f, 1024f, 720f, p)
        p.color = col(0xFF3A2A5E)
        c.drawRect(0f, 648f, 1024f, 652f, p)
        c.save()
        c.clipRect(0f, 648f, 1024f, 720f)
        clipOn = true; clipL = 0f; clipT = 648f; clipR = 1024f; clipB = 720f
        for (i in TOWERS.indices) {
            val d = TOWERS[i]
            val x = 2f + i * 63f - palScroll
            val y = 652f
            if (x + 61f < 0f || x > 1024f) continue
            val open = Save.unlocked[i]
            p.style = Paint.Style.FILL
            p.color = if (buildType == i) col(0xFF5C4AA0) else col(0xFF2A1F45)
            rect.set(x, y, x + 61f, y + 66f)
            c.drawRoundRect(rect, 8f, 8f, p)
            drawBmp(c, Sprites.tower(i, ((gt * 2.4f + i).toInt()) and 1), x + 30f, y + 24f, 0.55f, 0.55f, if (open) bmpP else dimP)
            val cost = w.buildCost(d)
            txt(c, "$cost", x + 30f, y + 61f, 15f, if (w.gold >= cost) col(0xFFFFE066) else col(0xFFFF6060), Paint.Align.CENTER, false)
            if (!open) drawLock(c, x + 49f, y + 14f, 15f)
            addBtn(x, y, 61f, 66f) {
                if (!open) toast("Locked - unlock it in Upgrades")
                else {
                    buildType = if (buildType == i) -1 else i
                    selTower = null
                }
            }
        }
        clipOn = false
        c.restore()
        // edge hints: more towers off-screen
        p.style = Paint.Style.FILL
        p.color = Color.argb(200, 255, 216, 74)
        if (palScroll > 4f) {
            path.reset(); path.moveTo(10f, 684f); path.lineTo(20f, 674f); path.lineTo(20f, 694f); path.close()
            c.drawPath(path, p)
        }
        if (palScroll < palMax() - 4f) {
            path.reset(); path.moveTo(1014f, 684f); path.lineTo(1004f, 674f); path.lineTo(1004f, 694f); path.close()
            c.drawPath(path, p)
        }
    }

    private fun statLine(c: Canvas, label: String, value: String, y: Float) {
        txt(c, label, 1040f, y, 18f, col(0xFFC8B4FF), Paint.Align.LEFT, false)
        txt(c, value, 1264f, y, 20f, Color.WHITE, Paint.Align.RIGHT, false)
    }

    private fun drawPanel(c: Canvas, w: World) {
        p.style = Paint.Style.FILL
        p.color = col(0xFF1E1633)
        c.drawRect(1024f, 72f, 1280f, 720f, p)
        p.color = col(0xFF3A2A5E)
        c.drawRect(1024f, 72f, 1028f, 720f, p)
        val st = selTower
        if (st != null) panelTower(c, w, st)
        else if (buildType >= 0) panelBuild(c, w, buildType)
        else panelWave(c, w)

        val canStart = w.wave < w.totalWaves && w.result == 0
        val label = if (w.wave == 0) "START WAVE 1" else if (w.wave < w.totalWaves) "NEXT WAVE ${w.wave + 1}" else "FINAL WAVE!"
        button(c, 1040f, 580f, 224f, 56f, label, col(0xFF3FBF55), canStart, 24) { w.startWave() }
        button(c, 1040f, 648f, 224f, 56f, "SPEED x${speedIdx + 1}", col(0xFF3A8AE0), true, 24) { speedIdx = (speedIdx + 1) % 3 }
    }

    private fun panelWave(c: Canvas, w: World) {
        txt(c, "LEVEL ${w.level.id}", 1152f, 110f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, w.level.name, 1152f, 136f, 16f, col(0xFFB8A8E8), Paint.Align.CENTER, false)
        if (w.wave < w.totalWaves) {
            txt(c, "INCOMING", 1152f, 178f, 22f, col(0xFFFFD84A), Paint.Align.CENTER)
            var y = 196f
            for (g in w.level.waves[w.wave].groups) {
                val d = ENEMIES[g.type]
                val bm = Sprites.enemy(g.type, (gt * 4f).toInt() % Sprites.frameCount(d.shape))
                val f = 40f / max(bm.width, bm.height)
                drawBmp(c, bm, 1062f, y + 22f, f, f, bmpP)
                txt(c, d.name + (if (d.flying) " (air)" else ""), 1092f, y + 18f, 16f, Color.WHITE, Paint.Align.LEFT, false)
                txt(c, "x${g.count}", 1092f, y + 38f, 16f, col(0xFFFFE066), Paint.Align.LEFT, false)
                y += 50f
                // special abilities: bosses list their passives, other enemies show a short note
                val note = if (d.scale >= 7) "Passives: " + flagNames(d.flags).take(5).joinToString(", ") else d.info
                if (note.isNotEmpty()) {
                    y = wrapText(c, note, 1040f, y - 2f, 224f, 12f, if (d.scale >= 7) col(0xFFFFB0B0) else col(0xFF9AE0C8), 14f) + 8f
                }
            }
        } else {
            txt(c, "FINAL WAVE", 1152f, 190f, 22f, col(0xFFFF6A6A), Paint.Align.CENTER)
            txt(c, "Hold the line!", 1152f, 216f, 18f, Color.WHITE, Paint.Align.CENTER, false)
        }
        if (w.wave >= w.totalWaves || w.level.waves[w.wave].groups.size < 3) {
            wrapText(c, "Pick a tower below, then tap the map to build.", 1040f, 520f, 220f, 15f, col(0xFF9A96B0), 19f)
        }
    }

    private fun panelBuild(c: Canvas, w: World, i: Int) {
        val d = TOWERS[i]
        txt(c, d.name, 1152f, 112f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, "Cost ${w.buildCost(d)}", 1152f, 142f, 22f, col(0xFFFFE066), Paint.Align.CENTER)
        val y = wrapText(c, d.desc, 1040f, 176f, 220f, 16f, col(0xFFC8B4FF), 20f)
        if (d.id == TW.MINT) {
            statLine(c, "Income", "+18/wave", y + 24f)
        } else if (d.id == TW.BEACON) {
            statLine(c, "Range", "${d.range.toInt()}", y + 24f)
            statLine(c, "Damage", "+15% to towers", y + 50f)
            statLine(c, "Fire rate", "+10% to towers", y + 76f)
            statLine(c, "Also", "reveals stealth", y + 102f)
        } else if (d.id == TW.CHRONO) {
            statLine(c, "Range", "${d.range.toInt()}", y + 24f)
            statLine(c, "Time field", "slow 22%", y + 50f)
            statLine(c, "Freeze", "4 foes / 5s", y + 76f)
            statLine(c, "Targets", "Ground+Air", y + 102f)
        } else {
            statLine(c, "Damage", fmt(d.dmg), y + 24f)
            statLine(c, "Range", "${d.range.toInt()}", y + 50f)
            statLine(c, "Rate", "${fmt(d.rate)}/s", y + 76f)
            val targets = if (d.groundOnly) "Ground" else if (d.airOnly) "Air" else "Ground+Air"
            statLine(c, "Targets", targets, y + 102f)
            when (d.id) {
                TW.HEX -> statLine(c, "Curse", "+25% dmg taken", y + 128f)
                TW.GRAVITY -> statLine(c, "Pull", "34px per pulse", y + 128f)
                TW.SHREDDER -> statLine(c, "Shred", "-armor on hit", y + 128f)
                TW.REAPER -> statLine(c, "Execute", "below 18% HP", y + 128f)
                else -> {}
            }
        }
    }

    private fun panelTower(c: Canvas, w: World, t: Tower) {
        txt(c, t.def.name, 1152f, 108f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, "LEVEL ${t.lvl + 1}/4", 1152f, 134f, 18f, col(0xFFFFD84A), Paint.Align.CENTER, false)
        var y = 172f
        if (t.def.id == TW.MINT) {
            statLine(c, "Income", "+${w.mintGold(t)}/wave", y)
            y += 28f
        } else if (t.def.id == TW.BEACON) {
            val k = if (t.pas == 0) 1.6f else 1f
            statLine(c, "Range", "${w.rangeOf(t).toInt()}", y); y += 28f
            statLine(c, "Damage", "+${((0.15f + 0.05f * t.lvl) * k * 100).toInt()}%", y); y += 28f
            statLine(c, "Fire rate", "+${((0.10f + 0.04f * t.lvl) * k * 100).toInt()}%", y); y += 28f
        } else if (t.def.id == TW.CHRONO) {
            statLine(c, "Range", "${w.rangeOf(t).toInt()}", y); y += 28f
            statLine(c, "Slow", "${((0.22f + 0.03f * t.lvl + (if (t.pas == 0) 0.15f else 0f)) * 100).toInt()}%", y); y += 28f
            statLine(c, "Freeze", "${4 + (if (t.pas == 1) 3 else 0)} foes ${fmt(0.9f + 0.15f * t.lvl)}s", y); y += 28f
            statLine(c, "Pulse", "every ${fmt(1f / w.rateOf(t))}s", y); y += 28f
        } else {
            statLine(c, "Damage", fmt(w.dmgOf(t)), y); y += 28f
            if (t.def.id != TW.PULSAR) { statLine(c, "Range", "${w.rangeOf(t).toInt()}", y); y += 28f }
            statLine(c, "Rate", "${fmt(w.rateOf(t))}/s", y); y += 28f
            when (t.def.id) {
                TW.CANNON, TW.MORTAR -> { statLine(c, "Splash", "${w.splashOf(t).toInt()}px", y); y += 28f }
                TW.FROST -> { statLine(c, "Slow", "${(w.slowOf(t) * 100).toInt()}%", y); y += 28f }
                TW.GLUE -> { statLine(c, "Glue", "slow 1s + root ${if (t.pas == 0) "3" else "2"}s", y); y += 28f }
                TW.TESLA -> { statLine(c, "Chain", "${t.def.chain + t.lvl + 1}", y); y += 28f }
                TW.POISON -> { statLine(c, "Poison", "${fmt(w.dotOf(t))}/s", y); y += 28f }
                TW.LASER -> { statLine(c, "Ramp", "up to x5", y); y += 28f }
                TW.HEX -> {
                    val bonus = 0.25f + 0.05f * t.lvl + (if (t.pas == 1) 0.15f else 0f)
                    statLine(c, "Curse", "${2 + t.lvl / 2 + (if (t.pas == 0) 3 else 0)} foes +${(bonus * 100).toInt()}%", y); y += 28f
                }
                TW.GRAVITY -> { statLine(c, "Pull", "${((34f + 8f * t.lvl) * (if (t.pas == 0) 1.8f else 1f)).toInt()}px", y); y += 28f }
                TW.SHREDDER -> { statLine(c, "Shred", "up to -${(4f + 1.5f * t.lvl + (if (t.pas == 0) 4f else 0f)).toInt()} armor", y); y += 28f }
                TW.REAPER -> {
                    statLine(c, "Execute", "below ${(((0.18f + 0.04f * t.lvl) * (if (t.pas == 1) 1.7f else 1f)) * 100).toInt()}% HP", y); y += 28f
                    statLine(c, "Kills", "${t.tally}", y); y += 28f
                }
                else -> {}
            }
        }
        val canTarget = when (t.def.id) {
            TW.MINT, TW.PULSAR, TW.BEACON, TW.HEX, TW.GRAVITY, TW.SHREDDER, TW.CHRONO -> false
            else -> true
        }
        if (t.pas >= 0) {
            statLine(c, "Passive", PASSIVES[t.def.id][t.pas].name, y); y += 28f
        }
        if (canTarget) {
            button(c, 1040f, 360f, 224f, 44f, "TARGET: ${modeNames[t.mode]}", col(0xFF5A4A9A), true, 17) { t.mode = (t.mode + 1) % 3 }
        }
        val uc = w.upgradeCost(t)
        if (uc < 0) {
            button(c, 1040f, 420f, 224f, 56f, "MAX LEVEL", col(0xFF5A4A9A), false, 22) {}
        } else if (t.lvl >= 3 && t.pas < 0) {
            button(c, 1040f, 420f, 224f, 56f, "PICK PASSIVE $uc", col(0xFFB05CFF), w.gold >= uc, 20) { passiveTower = t }
        } else {
            button(c, 1040f, 420f, 224f, 56f, "UPGRADE $uc", col(0xFFE0A02E), w.gold >= uc, 22) {
                if (!w.upgrade(t)) toast("Not enough gold")
            }
        }
        button(c, 1040f, 490f, 224f, 56f, "SELL +${w.sellValue(t)}", col(0xFFE0453A), true, 22) {
            w.sell(t)
            selTower = null
        }
    }

    private fun drawPassivePick(c: Canvas, w: World, t: Tower) {
        p.style = Paint.Style.FILL
        p.color = Color.argb(170, 0, 0, 0)
        c.drawRect(0f, 0f, 1280f, 720f, p)
        panel(c, 340f, 140f, 600f, 450f, col(0xFF241A40))
        txt(c, "${t.def.name} - MAX LEVEL", 640f, 190f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, "Pick one passive (permanent)", 640f, 218f, 18f, col(0xFFFFD84A), Paint.Align.CENTER, false)
        for (i in 0..1) {
            val pd = PASSIVES[t.def.id][i]
            val cy = 240f + i * 160f
            panel(c, 360f, cy, 560f, 140f, col(0xFF1E1633))
            txt(c, pd.name, 380f, cy + 34f, 24f, col(0xFFB8F0FF))
            txt(c, "${w.passiveCost(t)}g", 900f, cy + 34f, 24f, col(0xFFFFE066), Paint.Align.RIGHT)
            wrapText(c, pd.desc, 380f, cy + 64f, 340f, 17f, col(0xFFC8B4FF), 21f)
            button(c, 740f, cy + 58f, 160f, 60f, "CHOOSE", col(0xFF3FBF55), w.gold >= w.passiveCost(t), 24) {
                if (!w.choosePassive(t, i)) toast("Not enough gold") else passiveTower = null
            }
        }
        txt(c, "tap outside to cancel", 640f, 576f, 16f, col(0xFF9A96B0), Paint.Align.CENTER, false)
    }

    private fun drawOverlays(c: Canvas, w: World) {
        if (w.result != 0 && resultDone) {
            p.style = Paint.Style.FILL
            p.color = Color.argb(170, 0, 0, 0)
            c.drawRect(0f, 0f, 1280f, 720f, p)
            panel(c, 380f, 120f, 520f, 470f, col(0xFF241A40))
            val win = w.result == 1
            txt(c, if (win) "VICTORY!" else "DEFEAT", 640f, 200f, 60f, if (win) col(0xFFFFD84A) else col(0xFFFF6060), Paint.Align.CENTER)
            if (win) {
                for (s in 0 until 3) {
                    val k = ((endT - 1f - s * 0.3f) * 3f).coerceIn(0f, 1f)
                    val sz = 34f * easeOutBack(k)
                    drawStar(c, 540f + s * 100f, 270f, 40f, col(0xFF2A2440))
                    if (resStars > s) drawStar(c, 540f + s * 100f, 270f, max(0f, sz + 6f), col(0xFFFFD84A))
                }
            } else {
                txt(c, "Reached wave ${w.wave} of ${w.totalWaves}", 640f, 260f, 22f, Color.WHITE, Paint.Align.CENTER, false)
            }
            drawGem(c, 590f, 335f, 16f)
            txt(c, "+$resGems gems", 620f, 346f, 32f, col(0xFFB8F4FF), Paint.Align.LEFT)
            txt(c, "Kills: ${w.kills}", 640f, 384f, 20f, Color.WHITE, Paint.Align.CENTER, false)
            val lv = w.level.id
            if (win && lv < MAX_LEVEL) {
                button(c, 440f, 410f, 400f, 56f, "NEXT LEVEL", col(0xFF3FBF55), true, 26) { startLevel(lv + 1) }
            }
            button(c, 440f, 476f, 190f, 56f, "RETRY", col(0xFFE0A02E), true, 24) { startLevel(lv) }
            button(c, 650f, 476f, 190f, 56f, "LEVELS", col(0xFF3A8AE0), true, 24) { go(Scr.LEVELS) }
        } else if (paused) {
            p.style = Paint.Style.FILL
            p.color = Color.argb(170, 0, 0, 0)
            c.drawRect(0f, 0f, 1280f, 720f, p)
            panel(c, 440f, 170f, 400f, 380f, col(0xFF241A40))
            txt(c, "PAUSED", 640f, 240f, 48f, Color.WHITE, Paint.Align.CENTER)
            button(c, 480f, 270f, 320f, 62f, "RESUME", col(0xFF3FBF55), true, 28) { paused = false }
            button(c, 480f, 346f, 320f, 62f, "RESTART", col(0xFFE0A02E), true, 28) { startLevel(w.level.id) }
            button(c, 480f, 422f, 320f, 62f, "QUIT", col(0xFFE0453A), true, 28) { go(Scr.LEVELS) }
        }
    }
}
