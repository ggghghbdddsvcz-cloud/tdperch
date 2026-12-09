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
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

const val CREDIT_NAME = "Rj Villanueva"

private fun easeOutBack(x: Float): Float {
    val k = x - 1f
    return 1f + 2.70158f * k * k * k + 1.70158f * k * k
}

class GameView(ctx: Context) : View(ctx) {

    private enum class Scr { SPLASH, LANG, MENU, LEVELS, UPGRADES, SETTINGS, CREDITS, PLAY, STORY, QUESTS }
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
    private var cmdSel = false
    private val CMD_TUT_BIT = 1L shl 62
    private var passiveTower: Tower? = null // tower awaiting tier-4 passive choice
    private var paused = false
    private var speedIdx = 0
    private var resultDone = false
    private var endT = 0f
    private var resStars = 0
    private var resGems = 0
    private var toastS = ""
    private var toastT = 0f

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
                if (cine != null) endCine()
                else if (w != null && w.result == 0) paused = !paused else go(Scr.LEVELS)
                true
            }
            Scr.STORY -> { finishStory(); true }
            Scr.LEVELS, Scr.UPGRADES, Scr.SETTINGS, Scr.CREDITS, Scr.SPLASH, Scr.QUESTS -> { go(Scr.MENU); true }
            Scr.LANG -> { if (Save.langSet) go(Scr.MENU); true }
            else -> false
        }
    }

    fun onPauseGame() {
        val w = world
        if (scr == Scr.PLAY && w != null && w.result == 0 && cine == null) paused = true
        Save.save()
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
            Scr.LANG -> drawLang(c)
            Scr.MENU -> drawMenu(c)
            Scr.LEVELS -> drawLevels(c)
            Scr.UPGRADES -> drawUpgrades(c)
            Scr.SETTINGS -> drawSettings(c)
            Scr.CREDITS -> drawCredits(c)
            Scr.PLAY -> drawPlay(c)
            Scr.STORY -> drawStory(c)
            Scr.QUESTS -> drawQuests(c)
        }
        drawAchBanner(c)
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
        if (achT > 0f) achT -= dt
        else if (Quests.pending.isNotEmpty()) {
            achS = Quests.pending.removeAt(0)
            achT = 3.2f
            SoundBank.play("coin", 300, 1f)
        }
        qChkT += dt
        if (qChkT > 1f) {
            qChkT = 0f
            Quests.check()
        }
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
        val mw = if (scr == Scr.PLAY) world else null
        SoundBank.music(mw?.level?.id ?: 0, mw?.enemies?.any { it.alive && it.def.scale >= 7 } == true)
        when (scr) {
            Scr.SPLASH -> if (scrT > 4.2f) go(if (Save.langSet) Scr.MENU else Scr.LANG)
            Scr.PLAY -> updatePlay(dt)
            Scr.STORY -> storyT += dt
            else -> {}
        }
    }

    private fun updatePlay(dt: Float) {
        val w = world ?: return
        val cn = cine
        if (cn != null) {
            updateCine(w, cn, dt)
        } else {
            val freeze = tutOn && tutIsInfo()
            if (dbt == null && w.debutQ.isNotEmpty()) {
                if (tutOn) w.debutQ.clear() else if (w.result == 0) { dbt = w.debutQ.removeAt(0); dbtT = 0f; dbPhase = 1; dbPT = 0f; dbTrail.clear(); selTower = null; buildType = -1; SoundBank.play("zap", 120, 0.6f) }
            }
            if (dbt == null && !tutOn && w.result == 0 && (Save.debutSeen and CMD_TUT_BIT) == 0L) {
                Save.debutSeen = Save.debutSeen or CMD_TUT_BIT
                Save.save()
                w.debutQ.addAll(0, Debut.commanderTut())
            }
            val db = dbt
            if (db != null) {
                w.fxOnly(dt)
                updateDebut(w, dt)
            } else if (!paused && w.result == 0) {
                if (freeze) w.fxOnly(dt) else for (i in 0..speedIdx) w.update(dt)
            } else if (w.result != 0) {
                w.update(dt)
                endT += dt
            }
            if (tutOn && w.result == 0 && !paused) updateTutorial(w)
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
        val pf = w.pendingFin
        if (pf != null && cine == null) {
            w.pendingFin = null
            startCine(w, pf)
        }
        if (w.result != 0 && !resultDone && endT > 0.9f && cine == null) finishLevel(w)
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
            // first clear pays full; re-clearing a beaten level is a flat 5
            resGems = if (first) resStars * (4 + lv / 4) + 15 + w.kills / 25 else 5
            Save.stars[lv] = max(Save.stars[lv], resStars)
            Quests.add(S.WINS)
            Quests.setMax(S.LEVEL, lv)
            if (lv % 10 == 0 && resStars == 3) Quests.add(S.FLAWLESS_BOSS)
            if (!Save.onboarded) Save.onboarded = true
        } else {
            resStars = 0
            // losing pays 5 on a level you haven't beaten yet, nothing on a beaten one
            resGems = if (Save.stars[lv] == 0) 5 else 0
        }
        Save.gems += resGems
        Quests.check()
        Save.save()
    }

    private fun startLevel(n: Int, tutorial: Boolean = false) {
        selLevel = n
        val lv = Levels.get(n)
        world = World(lv)
        mapBmp = MapArt.build(lv)
        dbt = null; dbPhase = 0; dbtT = 0f; dbPT = 0f
        buildType = -1
        selTower = null
        cmdSel = false
        paused = false
        speedIdx = 0
        resultDone = false
        endT = 0f
        cine = null
        dbt = null
        tutOn = false
        if (n == 1 && (tutorial || !Save.onboarded)) {
            tutOn = true
            tutStep = 0
        }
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
                qDrag = false; qStartScroll = qScroll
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
                } else if (scr == Scr.QUESTS) {
                    if (!qDrag && abs(y - dragStartY) > 14f) qDrag = true
                    if (qDrag) qScroll = (qStartScroll - (y - dragStartY)).coerceIn(0f, qMax())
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
                if (b != null && d != null && !lvDrag && !palDrag && !qDrag && b.r.left == d.r.left && b.r.top == d.r.top && b.r.right == d.r.right && b.r.bottom == d.r.bottom) {
                    b.act()
                } else if (b == null && d == null && !lvDrag && !palDrag && !qDrag) onTapEmpty(x, y)
                downBtn = null
            }
            MotionEvent.ACTION_CANCEL -> { touching = false; downBtn = null; lvDrag = false; palDrag = false; qDrag = false }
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
            Scr.SPLASH -> if (scrT > 0.6f) go(if (Save.langSet) Scr.MENU else Scr.LANG)
            Scr.PLAY -> if (dbt != null) debutTap() else if (cine != null) cineTap() else mapTap(x, y)
            Scr.STORY -> storyTap()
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
        if (hypot(x - w.cmd.x, y - w.cmd.y) < 34f) {
            cmdSel = !cmdSel
            selTower = null
            buildType = -1
            return
        }
        if (cmdSel && t == null && buildType < 0) {
            if (!w.level.blocked[gx][gy]) {
                w.cmd.moveTo(MAP_X + gx * TS + TS / 2f, MAP_Y + gy * TS + TS / 2f)
                SoundBank.play("click", 60, 0.5f)
            }
            return
        }
        if (t != null) {
            selTower = t
            cmdSel = false
            buildType = -1
            return
        }
        if (buildType >= 0) cmdSel = false
        if (buildType >= 0) {
            if (w.canBuild(gx, gy)) {
                if (!w.build(buildType, gx, gy)) toast(Lang.s("ui.not_enough_gold"))
            } else toast(Lang.s("ui.cant_build"))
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
        val w = b.width * sx / Pix.RES
        val h = b.height * sy / Pix.RES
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
            val cy = 676f - (bmp.height / Pix.RES) / 2f + bob * 3f - (if (d.flying) 60f + sin(gt * 3f + w.x) * 10f else 0f)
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
        txt(c, Lang.s("ui.a_game_by"), 640f, 400f, 26f, Color.argb((a3 * 255).toInt(), 220, 210, 255), Paint.Align.CENTER)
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
        txt(c, Lang.s("ui.tap_to_skip"), 640f, 604f, 20f, Color.argb((blink * 200).toInt(), 255, 255, 255), Paint.Align.CENTER, false)
    }

    // ================================================================= menu
    private fun drawMenu(c: Canvas) {
        backdrop(c)
        val bob = sin(gt * 2f) * 6f
        titleText(c, 640f, 170f + bob, 140f)
        txt(c, "T O W E R   D E F E N S E", 640f, 226f + bob, 26f, col(0xFFC8B4FF), Paint.Align.CENTER)
        button(c, 450f, 250f, 380f, 70f, Lang.s("ui.play"), col(0xFF3FBF55), true, 40) {
            if (!Save.onboarded) { selLevel = 1; launch(1) } else { selLevel = frontierLevel(); go(Scr.LEVELS) }
        }
        button(c, 450f, 330f, 184f, 62f, Lang.s("ui.upgrades"), col(0xFF7C4CE0), true, 22) { go(Scr.UPGRADES) }
        button(c, 646f, 330f, 184f, 62f, Lang.s("ui.quests"), col(0xFFE05CA0), true, 24) { go(Scr.QUESTS) }
        val claimable = Quests.claimable()
        if (claimable > 0) {
            p.style = Paint.Style.FILL
            p.color = col(0xFFFF4040)
            c.drawCircle(822f, 338f, 15f, p)
            txt(c, "$claimable", 822f, 345f, 20f, Color.WHITE, Paint.Align.CENTER, false)
        }
        button(c, 450f, 402f, 184f, 62f, Lang.s("ui.settings"), col(0xFFE0A02E), true, 22) { go(Scr.SETTINGS) }
        button(c, 646f, 402f, 184f, 62f, Lang.s("ui.howto"), col(0xFF2AA89A), true, 18) { startLevel(1, true) }
        button(c, 450f, 474f, 380f, 62f, Lang.s("ui.credits"), col(0xFF3A8AE0), true, 28) { go(Scr.CREDITS) }
        gemsBadge(c)
        drawStar(c, 36f, 36f, 16f, col(0xFFFFD84A))
        txt(c, "${Save.totalStars()}/${MAX_LEVEL * 3}", 62f, 46f, 26f, Color.WHITE)
        txt(c, Lang.f("ui.created_by", CREDIT_NAME), 640f, 706f, 24f, col(0xFFFFD84A), Paint.Align.CENTER)
    }

    private val LANGS = arrayOf("en", "ko", "id", "fr", "zh", "ja")
    private fun langName(): String = when (Save.lang) {
        "ko" -> "한국어"
        "id" -> "BAHASA INDONESIA"
        "fr" -> "FRANÇAIS"
        "zh" -> "简体中文"
        "ja" -> "日本語"
        else -> "ENGLISH"
    }
    private fun nextLang(c: String): String {
        val i = LANGS.indexOf(c)
        return LANGS[(i + 1) % LANGS.size]
    }

    // ================================================================= first-launch language picker
    private fun pickLang(c: String) {
        Save.lang = c
        Lang.code = c
        Save.langSet = true
        Save.save()
        SoundBank.play("click", 60, 0.8f)
        go(Scr.MENU)
    }

    private fun drawLang(c: Canvas) {
        plainBg(c)
        txt(c, Lang.s("ui.choose_lang"), 640f, 120f, 52f, Color.WHITE, Paint.Align.CENTER)
        val opts = arrayOf("en", "ko", "id", "fr", "zh", "ja")
        for (i in opts.indices) {
            val bx = 240f + (i % 2) * 420f
            val by = 210f + (i / 2) * 110f
            val label = when (opts[i]) {
                "ko" -> "한국어"
                "id" -> "BAHASA INDONESIA"
                "fr" -> "FRANÇAIS"
                "zh" -> "简体中文"
                "ja" -> "日本語"
                else -> "ENGLISH"
            }
            button(c, bx, by, 380f, 76f, label, if (Save.lang == opts[i]) col(0xFF3FBF55) else col(0xFF7C4CE0), true, 30) { pickLang(opts[i]) }
        }
        txt(c, Lang.f("ui.created_by", CREDIT_NAME), 640f, 640f, 22f, col(0xFFFFD84A), Paint.Align.CENTER)
    }

    // ================================================================= settings
    private fun drawSettings(c: Canvas) {
        backdrop(c)
        txt(c, Lang.s("ui.settings"), 640f, 90f, 56f, Color.WHITE, Paint.Align.CENTER)
        panel(c, 340f, 130f, 600f, 520f, Color.argb(200, 24, 16, 48))
        txt(c, Lang.s("ui.music"), 400f, 232f, 28f, Color.WHITE)
        button(c, 600f, 192f, 56f, 52f, "-", col(0xFF7C4CE0), Save.musicVol > 0, 30) {
            Save.musicVol = max(0, Save.musicVol - 1); Save.save(); SoundBank.applyVolumes()
        }
        volBar(c, 664f, 192f, 196f, 52f, Save.musicVol)
        button(c, 868f, 192f, 56f, 52f, "+", col(0xFF7C4CE0), Save.musicVol < 10, 30) {
            Save.musicVol = min(10, Save.musicVol + 1); Save.save(); SoundBank.applyVolumes()
        }
        txt(c, Lang.s("ui.sound_fx"), 400f, 322f, 28f, Color.WHITE)
        button(c, 600f, 282f, 56f, 52f, "-", col(0xFF7C4CE0), Save.sfxVol > 0, 30) {
            Save.sfxVol = max(0, Save.sfxVol - 1); Save.save()
        }
        volBar(c, 664f, 282f, 196f, 52f, Save.sfxVol)
        button(c, 868f, 282f, 56f, 52f, "+", col(0xFF7C4CE0), Save.sfxVol < 10, 30) {
            Save.sfxVol = min(10, Save.sfxVol + 1); Save.save()
        }
        txt(c, Lang.s("ui.shake"), 400f, 412f, 28f, Color.WHITE)
        button(c, 676f, 372f, 252f, 52f, if (Save.shakeOn) Lang.s("ui.on") else Lang.s("ui.off"), if (Save.shakeOn) col(0xFF3FBF55) else col(0xFF5A4A6A), true, 26) {
            Save.shakeOn = !Save.shakeOn; Save.save()
        }
        txt(c, Lang.s("ui.sound"), 400f, 502f, 28f, Color.WHITE)
        button(c, 676f, 462f, 252f, 52f, if (Save.soundOn) Lang.s("ui.on") else Lang.s("ui.off"), if (Save.soundOn) col(0xFF3FBF55) else col(0xFF5A4A6A), true, 26) {
            SoundBank.setMaster(!SoundBank.masterOn())
        }
        txt(c, Lang.s("ui.language"), 400f, 592f, 28f, Color.WHITE)
        button(c, 676f, 552f, 252f, 52f, langName(), col(0xFF7C4CE0), true, 26) {
            Save.lang = nextLang(Save.lang); Lang.code = Save.lang; Save.save()
        }
        button(c, 20f, 20f, 150f, 56f, Lang.s("ui.back"), col(0xFFE0453A), true, 26) { go(Scr.MENU) }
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
        txt(c, Lang.s("ui.credits"), 640f, 90f, 56f, Color.WHITE, Paint.Align.CENTER)
        panel(c, 290f, 110f, 700f, 560f, Color.argb(200, 24, 16, 48))
        txt(c, "JUNSHIN", 640f, 175f, 44f, col(0xFFE8DAFF), Paint.Align.CENTER)
        txt(c, Lang.s("ui.created_dev"), 640f, 222f, 24f, col(0xFFC8B4FF), Paint.Align.CENTER)
        val pulse = 1f + 0.03f * sin(gt * 3f)
        c.save()
        c.scale(pulse, pulse, 640f, 278f)
        txt(c, CREDIT_NAME.uppercase(), 640f, 290f, 60f, col(0xFFFFD84A), Paint.Align.CENTER)
        c.restore()
        txt(c, "SARINA ANNE PEREZ", 640f, 340f, 30f, col(0xFFFFD84A), Paint.Align.CENTER)
        txt(c, Lang.s("ui.design_line"), 640f, 374f, 20f, Color.WHITE, Paint.Align.CENTER, false)
        txt(c, Lang.s("ui.thanks"), 640f, 396f, 26f, col(0xFF6CFFB0), Paint.Align.CENTER)
        txt(c, Lang.s("translations_title"), 640f, 448f, 24f, col(0xFFFFD84A), Paint.Align.CENTER)
        txt(c, "한국어 · Kang Dabin", 640f, 484f, 19f, Color.WHITE, Paint.Align.CENTER, false)
        txt(c, "BAHASA INDONESIA · Sekar", 640f, 514f, 19f, Color.WHITE, Paint.Align.CENTER, false)
        txt(c, "FRANÇAIS · Apolline Moreau", 640f, 544f, 19f, Color.WHITE, Paint.Align.CENTER, false)
        txt(c, "简体中文 · Shen Yuning", 640f, 574f, 19f, Color.WHITE, Paint.Align.CENTER, false)
        txt(c, "日本語 · Miki Takahashi", 640f, 604f, 19f, Color.WHITE, Paint.Align.CENTER, false)
        button(c, 20f, 20f, 150f, 56f, Lang.s("ui.back"), col(0xFFE0453A), true, 26) { go(Scr.MENU) }
        txt(c, Lang.f("ui.created_by", CREDIT_NAME), 640f, 706f, 24f, col(0xFFFFD84A), Paint.Align.CENTER)
    }

    // ================================================================= level select
    private fun drawLevels(c: Canvas) {
        plainBg(c)
        txt(c, Lang.s("ui.select_level"), 640f, 62f, 48f, Color.WHITE, Paint.Align.CENTER)
        button(c, 20f, 14f, 150f, 52f, Lang.s("ui.back"), col(0xFFE0453A), true, 26) { go(Scr.MENU) }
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
            txt(c, "WORLD ${wd + 1}  -  " + Lang.themeName(wd).uppercase(), 36f, top + 38f, 26f, Color.WHITE)
            val bn = ENEMIES[BOSS_IDX[wd]].name
            txt(c, Lang.f("ui.boss_small", Lang.enemyName(BOSS_IDX[wd])), 1244f, top + 36f, 20f, col(0xFFFFE9A8), Paint.Align.RIGHT, false)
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
        txt(c, Lang.f("level_map", selLevel, Lang.mapName(selLevel)), 40f, 668f, 26f, Color.WHITE)
        txt(c, Lang.f("ui.drag_scroll", Save.totalStars(), MAX_LEVEL * 3), 40f, 696f, 18f, col(0xFFC8B4FF), Paint.Align.LEFT, false)
        for (s2 in 0 until 3) drawStar(c, 820f + s2 * 34f, 673f, 14f, if (Save.stars[selLevel] > s2) col(0xFFFFD84A) else col(0xFF2A2440))
        button(c, 990f, 642f, 250f, 60f, Lang.s("ui.start"), col(0xFF3FBF55), Save.levelOpen(selLevel), 30) { launch(selLevel) }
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
        txt(c, Lang.f("hud_level", n), x + 158f, y + 34f, 30f, tc)
        txt(c, Lang.mapName(n), x + 158f, y + 58f, 20f, if (open) Pix.lighten(th.edge, 0.5f) else col(0xFF8A86A0), Paint.Align.LEFT, false)
        val tag = if (n % 10 == 0) Lang.f("ui.boss", Lang.enemyName(BOSS_IDX[n / 10 - 1])) else if (n % 5 == 0) Lang.s("ui.elite") else ""
        val lanes = lv.paths.size
        txt(c, Lang.f("waves_num", lv.waves.size) + "  *  $lanes " + (if (lanes > 1) Lang.s("lanes") else Lang.s("lane")) + "  ${if (tag.isEmpty()) "" else "*  $tag"}", x + 158f, y + 80f, 17f, if (open) col(0xFFC8B4FF) else col(0xFF6A6680), Paint.Align.LEFT, false)
        if (open) {
            for (s2 in 0 until 3) drawStar(c, x + w - 300f + s2 * 36f, y + 34f, 14f, if (Save.stars[n] > s2) col(0xFFFFD84A) else col(0xFF2A2440))
        } else {
            drawLock(c, x + w - 100f, y + h / 2f - 4f, 30f)
        }
        addBtn(x, y, w, h) {
            if (!open) toast(Lang.f("ui.clear_first", n - 1))
            else if (selLevel == n) launch(n)
            else selLevel = n
        }
        if (open && n == selLevel) {
            button(c, x + w - 150f, y + 14f, 130f, 52f, Lang.s("ui.play"), col(0xFF3FBF55), true, 24) { launch(n) }
        }
    }

    // ================================================================= upgrades
    private fun buyMeta(i: Int) {
        val m = METAS[i]
        val lv = Save.metaLv[i]
        if (lv >= m.max) return
        val cost = m.base * (lv + 1)
        if (Save.gems < cost) { toast(Lang.s("ui.not_enough_gems")); return }
        Save.gems -= cost
        Save.metaLv[i]++
        Quests.add(S.BOUGHT)
        Save.save()
    }

    private fun unlockTower(i: Int) {
        val d = TOWERS[i]
        if (Save.unlocked[i]) return
        if (Save.gems < d.unlock) { toast(Lang.s("ui.not_enough_gems")); return }
        Save.gems -= d.unlock
        Save.unlocked[i] = true
        Quests.add(S.UNLOCKED)
        Save.save()
        toast(Lang.towerName(i) + " " + Lang.s("ui.unlocked"))
    }

    private var metaTab = 0 // 0 commander choice, 1 towers, 2 upgrades

    private fun drawUpgrades(c: Canvas) {
        plainBg(c)
        txt(c, Lang.s("ui.upgrades"), 640f, 62f, 48f, Color.WHITE, Paint.Align.CENTER)
        button(c, 20f, 14f, 150f, 52f, Lang.s("ui.back"), col(0xFFE0453A), true, 26) { go(Scr.MENU) }
        gemsBadge(c)
        // tabs: 1 commander choice, 2 towers, 3 upgrades
        val labels = arrayOf(Lang.s("cmd.tab"), Lang.s("ui.tower_vault"), Lang.s("ui.upgrades"))
        for (i in 0..2) {
            button(c, 200f + i * 296f, 76f, 280f, 44f, labels[i], if (metaTab == i) col(0xFF7C4CE0) else col(0xFF3A3450), true, 20) { metaTab = i }
        }
        when (metaTab) {
            0 -> drawCmdTab(c)
            1 -> drawTowerTab(c)
            else -> drawMetaTab(c)
        }
    }

    // ---- tab 1: commander choice
    private fun cmdOwned(i: Int) = i == 0 || (i == 1 && Save.mageOwned) || (i == 2 && Save.assassinOwned)

    private fun buyCmd(i: Int) {
        if (cmdOwned(i)) return
        if (Save.gems < 500) { toast(Lang.s("ui.not_enough_gems")); return }
        Save.gems -= 500
        if (i == 1) Save.mageOwned = true else Save.assassinOwned = true
        Save.cmdChoice = i
        Save.save()
        toast(if (i == 1) Lang.s("cmd.toast.mage") else Lang.s("cmd.toast.assassin"))
    }

    private fun drawCmdTab(c: Canvas) {
        val names = arrayOf(Lang.cmdName(0), Lang.cmdName(1), Lang.cmdName(2))
        val roles = arrayOf(Lang.cmdRole(0), Lang.cmdRole(1), Lang.cmdRole(2))
        val descs = arrayOf(
            Lang.cmdDesc(0), Lang.cmdDesc(1), Lang.cmdDesc(2),
        )
        val accent = intArrayOf(col(0xFF6CFFDC), col(0xFFD8A8FF), col(0xFFFF7A7A))
        for (i in 0..2) {
            val x = 36f + i * 412f
            val y = 140f
            val eq = Save.cmdChoice == i && cmdOwned(i)
            panel(c, x, y, 396f, 540f, if (eq) col(0xFF2E2A58) else col(0xFF241A40))
            val bmp = when (i) { 1 -> CmdSprites.mage(((gt * 2f).toInt()) and 1); 2 -> CmdSprites.assassin(((gt * 2f).toInt()) and 1); else -> CmdSprites.soldier(((gt * 2f).toInt()) and 1) }
            drawBmp(c, bmp, x + 198f, y + 96f, 2.2f, 2.2f, if (cmdOwned(i)) bmpP else dimP)
            txt(c, names[i], x + 198f, y + 206f, 34f, accent[i], Paint.Align.CENTER)
            txt(c, roles[i], x + 198f, y + 234f, 16f, col(0xFFFFE066), Paint.Align.CENTER, false)
            wrapText(c, descs[i], x + 20f, y + 268f, 356f, 17f, col(0xFFC8B4FF), 21f)
            if (cmdOwned(i)) {
                if (eq) txt(c, Lang.s("cmd.equipped"), x + 198f, y + 500f, 28f, col(0xFF6CFFB0), Paint.Align.CENTER)
                else button(c, x + 98f, y + 462f, 200f, 56f, Lang.s("cmd.equip"), col(0xFF7C4CE0), true, 26) { Save.cmdChoice = i; Save.save() }
            } else {
                button(c, x + 98f, y + 462f, 200f, 56f, "500", col(0xFF2E9AD0), Save.gems >= 500, 28) { buyCmd(i) }
                drawGem(c, x + 124f, y + 490f, 11f)
            }
        }
    }

    // ---- tab 2: tower vault
    private fun drawTowerTab(c: Canvas) {
        val cols = 8
        for (i in TOWERS.indices) {
            val d = TOWERS[i]
            val x = 56f + (i % cols) * 146f
            val y = 134f + (i / cols) * 100f
            val open = Save.unlocked[i]
            panel(c, x, y, 140f, 92f, if (i == selTowerDef) col(0xFF4C3A8A) else col(0xFF241A40))
            drawBmp(c, Sprites.tower(i, ((gt * 2.4f + i).toInt()) and 1), x + 70f, y + 34f, 0.6f, 0.6f, if (open) bmpP else dimP)
            txt(c, Lang.towerName(i), x + 70f, y + 82f, 13f, if (open) Color.WHITE else col(0xFF8A86A0), Paint.Align.CENTER, false)
            if (!open) drawLock(c, x + 122f, y + 18f, 16f)
            addBtn(x, y, 140f, 92f) { selTowerDef = i }
        }
        val d = TOWERS[selTowerDef]
        val py = 446f
        panel(c, 56f, py, 1168f, 236f, col(0xFF1E1633))
        txt(c, Lang.towerName(selTowerDef), 80f, py + 44f, 30f, Color.WHITE)
        wrapText(c, Lang.towerDesc(selTowerDef), 80f, py + 74f, 700f, 18f, col(0xFFC8B4FF), 22f)
        if (d.id == TW.MINT) {
            txt(c, Lang.s("income_wave"), 80f, py + 176f, 18f, Color.WHITE, Paint.Align.LEFT, false)
        } else if (d.id == TW.BEACON || d.id == TW.CHRONO) {
            txt(c, Lang.f("support_rng", d.range.toInt()), 80f, py + 176f, 18f, Color.WHITE, Paint.Align.LEFT, false)
        } else {
            txt(c, Lang.s("st_damage") + " ${fmt(d.dmg)}   " + Lang.s("st_range") + " ${d.range.toInt()}   " + Lang.s("st_rate") + " ${fmt(d.rate)}/s", 80f, py + 176f, 18f, Color.WHITE, Paint.Align.LEFT, false)
        }
        txt(c, Lang.f("cost_gold", d.cost), 80f, py + 208f, 18f, col(0xFFFFE066), Paint.Align.LEFT, false)
        if (Save.unlocked[selTowerDef]) {
            txt(c, Lang.s("ui.unlocked"), 1030f, py + 130f, 28f, col(0xFF6CFFB0), Paint.Align.CENTER)
        } else {
            button(c, 940f, py + 80f, 200f, 64f, "${d.unlock}", col(0xFF2E9AD0), Save.gems >= d.unlock, 28) { unlockTower(selTowerDef) }
            drawGem(c, 964f, py + 112f, 11f)
            txt(c, Lang.s("ui.unlock"), 1040f, py + 176f, 20f, Color.WHITE, Paint.Align.CENTER, false)
        }
    }

    // ---- tab 3: meta upgrades
    private fun drawMetaTab(c: Canvas) {
        for (i in METAS.indices) {
            val m = METAS[i]
            val lv = Save.metaLv[i]
            val x = 36f + (i / 7) * 612f
            val y = 136f + (i % 7) * 80f
            panel(c, x, y, 596f, 74f, col(0xFF241A40))
            txt(c, Lang.metaName(i), x + 14f, y + 26f, 20f, Color.WHITE)
            wrapText(c, Lang.metaDesc(i), x + 14f, y + 66f, 440f, 13f, col(0xFFC8B4FF), 16f)
            p.style = Paint.Style.FILL
            for (k in 0 until m.max) {
                p.color = if (k < lv) col(0xFFFFD84A) else col(0xFF3A3058)
                val bx = x + 14f + k * 13f
                c.drawRect(bx, y + 34f, bx + 10f, y + 48f, p)
            }
            val maxed = lv >= m.max
            val cost = m.base * (lv + 1)
            button(c, x + 478f, y + 14f, 104f, 46f, if (maxed) Lang.s("ui.max") else "$cost", col(0xFF2E9AD0), !maxed && Save.gems >= cost, 22) { buyMeta(i) }
            if (!maxed) drawGem(c, x + 496f, y + 37f, 8f)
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

    private fun drawCommander(c: Canvas, w: World) {
        val m = w.cmd
        p.style = Paint.Style.FILL
        if (cmdSel) {
            drawRange(c, m.x, m.y, m.range, m.tierColor(m.tier))
            if (m.moving) {
                // pixel trail and target marker
                p.color = col(0xFF6CFFDC)
                val dd = hypot(m.tx - m.x, m.ty - m.y)
                var k = 0f
                while (k < dd) { val px = m.x + (m.tx - m.x) * k / dd; val py = m.y + (m.ty - m.y) * k / dd; c.drawRect(px - 2f, py - 2f, px + 2f, py + 2f, p); k += 18f }
                val bl = if (((gt * 4f).toInt() and 1) == 0) 18f else 22f
                for (sx in intArrayOf(-1, 1)) for (sy in intArrayOf(-1, 1)) {
                    c.drawRect(m.tx + sx * bl - 3f, m.ty + sy * bl - 3f, m.tx + sx * bl + 3f, m.ty + sy * bl + 3f, p)
                }
            }
        }
        // blocky shadow
        p.color = Color.argb(90, 0, 0, 0)
        c.drawRect(m.x - 15f, m.y + 15f, m.x + 15f, m.y + 21f, p)
        c.drawRect(m.x - 9f, m.y + 12f, m.x + 9f, m.y + 24f, p)
        val fr = if (m.moving) (gt * 8f).toInt() and 1 else 0
        val body = if (m.mage) CmdSprites.mage(fr) else if (m.assassin) CmdSprites.assassin(fr) else CmdSprites.soldier(fr)
        val sd = if (m.faceLeft) -1f else 1f
        // staff/gun sit behind the body for the mage, in front for the soldier
        if (m.mage) {
            val sxp = m.x + sd * 20f
            p.color = col(0xFF8B5A2B); c.drawRect(sxp - 2f, m.y - 14f, sxp + 2f, m.y + 18f, p)
            p.color = col(0xFF15131F); c.drawRect(sxp - 4f, m.y - 14f, sxp - 2f, m.y + 18f, p); c.drawRect(sxp + 2f, m.y - 14f, sxp + 4f, m.y + 18f, p)
        }
        c.save()
        if (m.faceLeft) c.scale(-1f, 1f, m.x, m.y)
        drawBmp(c, body, m.x, m.y - 4f, 1f, 1f, bmpP)
        c.restore()
        if (m.mage) {
            val ch = (m.channel / m.mdef.channel).coerceIn(0f, 1f)
            val ob = CmdSprites.ball(m.elem)
            val s2 = 0.55f + 0.9f * ch + (if (ch > 0f) 0.08f * sin(gt * 10f) else 0f)
            drawBmp(c, ob, m.x + sd * 20f, m.y - 20f, s2, s2, bmpP)
            if (ch > 0f) {
                p.color = Color.argb(180, 0, 0, 0); c.drawRect(m.x - 21f, m.y + 28f, m.x + 21f, m.y + 36f, p)
                p.color = ELEM_COLORS[m.elem]; c.drawRect(m.x - 18f, m.y + 30f, m.x - 18f + 36f * ch, m.y + 34f, p)
            }
            for (b in m.balls) drawBmp(c, CmdSprites.ball(b.elem), b.x, b.y, 1.3f, 1.3f, bmpP)
        } else if (m.assassin) {
            // blade in hand, plus the Execute cooldown bar (bright when ready)
            val bl = CmdSprites.blade()
            c.save()
            c.translate(m.x + sd * 10f, m.y + 2f)
            c.rotate(Math.toDegrees(m.aim.toDouble()).toFloat())
            if (cos(m.aim) < 0f) c.scale(1f, -1f)
            drawBmp(c, bl, (bl.width / Pix.RES) / 2f, 0f, 1f, 1f, bmpP)
            c.restore()
            val kb = CmdSprites.blade()
            for (k in m.knives) {
                c.save()
                c.translate(k.x, k.y)
                c.rotate(Math.toDegrees(k.spin.toDouble()).toFloat())
                drawBmp(c, kb, 0f, 0f, 1f, 1f, bmpP)
                c.restore()
            }
            val rdy = 1f - (m.dashCd / ASSASSIN_DASH_CD).coerceIn(0f, 1f)
            p.color = Color.argb(160, 0, 0, 0); c.drawRect(m.x - 21f, m.y + 28f, m.x + 21f, m.y + 36f, p)
            p.color = if (rdy >= 1f) col(0xFFFF5A5A) else col(0xFF8A3A5A); c.drawRect(m.x - 18f, m.y + 30f, m.x - 18f + 36f * rdy, m.y + 34f, p)
        } else {
            if (m.reloadT > 0f) {
                val rp = (1f - m.reloadT / m.gun.reload).coerceIn(0f, 1f)
                p.color = Color.argb(180, 0, 0, 0); c.drawRect(m.x - 21f, m.y + 28f, m.x + 21f, m.y + 36f, p)
                p.color = col(0xFFFFFFFF); c.drawRect(m.x - 18f, m.y + 30f, m.x - 18f + 36f * rp, m.y + 34f, p)
            } else {
                val ap = m.ammo / m.gun.mag.toFloat()
                if (ap < 1f) {
                    p.color = Color.argb(140, 0, 0, 0); c.drawRect(m.x - 21f, m.y + 28f, m.x + 21f, m.y + 36f, p)
                    p.color = m.gun.color; c.drawRect(m.x - 18f, m.y + 30f, m.x - 18f + 36f * ap, m.y + 34f, p)
                }
            }
            val gb = CmdSprites.gun(m.tier)
            c.save()
            c.translate(m.x + sd * 10f, m.y + 2f)
            c.rotate(Math.toDegrees(m.aim.toDouble()).toFloat())
            if (cos(m.aim) < 0f) c.scale(1f, -1f)
            drawBmp(c, gb, (gb.width / Pix.RES) / 2f, 0f, 1f, 1f, bmpP)
            c.restore()
        }
        if (cmdSel) {
            // pixel corner brackets
            p.color = Color.WHITE
            for (sx in intArrayOf(-1, 1)) for (sy in intArrayOf(-1, 1)) {
                val cx = m.x + sx * 26f
                val cy = m.y + sy * 26f
                c.drawRect(cx - 3f, cy - 3f, cx + 3f, cy + 3f, p)
                c.drawRect(cx - 3f - sx * 6f, cy - 3f, cx + 3f - sx * 6f, cy + 3f, p)
                c.drawRect(cx - 3f, cy - 3f - sy * 6f, cx + 3f, cy + 3f - sy * 6f, p)
            }
        }
        for (i in 0..m.tier) { p.color = m.tierColor(i); val dx = m.x - m.tier * 5f + i * 10f; c.drawRect(dx - 3f, m.y + 42f, dx + 3f, m.y + 48f, p) }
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
            rect.set(e.x - (bmp.width / Pix.RES) * 0.3f, e.y + 14f, e.x + (bmp.width / Pix.RES) * 0.3f, e.y + 24f)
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
            val bw = max(30f, (bmp.width / Pix.RES) * 0.8f)
            val by = cy - (bmp.height / Pix.RES) / 2f - 8f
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
        val hw = (bmp.width / Pix.RES) / 2f
        val hh = (bmp.height / Pix.RES) / 2f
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
        if (e.bleedT > 0f) {
            // blood drips falling off the body
            for (k in 0 until 3) {
                val ph = (t * 1.4f + k * 0.37f) % 1f
                val bx = e.x + (k - 1) * hw * 0.5f
                val by = cy - hh * 0.2f + ph * (hh + 10f)
                p.color = Color.argb(((1f - ph) * 230).toInt(), 200, 20, 30)
                c.drawRect(bx - 1.5f, by - 3f, bx + 1.5f, by + 2f, p)
            }
        }
        if (e.poisonT > 0f) {
            // toxic bubbles rising off the body
            for (k in 0 until 3) {
                val ph = (t * 0.9f + k * 0.33f) % 1f
                val bx = e.x + (k - 1) * hw * 0.55f + sin(t * 4f + k) * 3f
                val by = cy + hh - ph * ((bmp.height / Pix.RES) + 8f)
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
        if (e.cutFlameT > 0f || e.cutVenomT > 0f) {
            // anti-heal: a crossed-out plus on the side of the body, one pip per source (orange flame, green venom)
            val ax = e.x - hw - 6f
            val ay = cy - hh + 2f
            p.style = Paint.Style.FILL
            p.color = Color.argb(235, 21, 19, 31)
            c.drawRect(ax - 6f, ay - 2.5f, ax + 6f, ay + 2.5f, p)
            c.drawRect(ax - 2.5f, ay - 6f, ax + 2.5f, ay + 6f, p)
            p.color = Color.argb(235, 255, 90, 90)
            c.drawRect(ax - 5f, ay - 1.5f, ax + 5f, ay + 1.5f, p)
            c.drawRect(ax - 1.5f, ay - 5f, ax + 1.5f, ay + 5f, p)
            p.color = Color.argb(240, 255, 255, 255)
            for (s in -5..5) c.drawRect(ax + s - 0.8f, ay + s - 0.8f, ax + s + 0.8f, ay + s + 0.8f, p)
            if (e.cutFlameT > 0f) { p.color = Color.argb(240, 255, 138, 46); c.drawRect(ax - 7f, ay + 8f, ax - 2f, ay + 12f, p) }
            if (e.cutVenomT > 0f) { p.color = Color.argb(240, 124, 209, 60); c.drawRect(ax + 2f, ay + 8f, ax + 7f, ay + 12f, p) }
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
        if (dbt != null) debutCompute(w)
        c.save()
        if (Save.shakeOn && w.shake > 0f) c.translate((rnd.nextFloat() - 0.5f) * w.shake * 14f, (rnd.nextFloat() - 0.5f) * w.shake * 14f)
        cineCam(c)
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
        for (cp in w.corpses) if (cp.kind != 2) drawCorpse(c, cp)
        for (e in w.enemies) if (e.alive && !e.def.flying) drawEnemy(c, e)
        for (b in w.bullets) drawBullet(c, b)
        if (dbPhase != 0 && dbS > 0f) {
            // dim the battlefield (inside the camera) so Mira and the commander stand out
            p.style = Paint.Style.FILL
            p.color = Color.argb((95 * dbS).toInt(), 6, 4, 20)
            c.drawRect(-3000f, -3000f, 5000f, 5000f, p)
        }
        drawCommander(c, w)
        for (e in w.enemies) if (e.alive && e.def.flying) drawEnemy(c, e)
        for (cp in w.corpses) if (cp.kind == 2) drawCorpse(c, cp)
        drawCineBoss(c)
        drawMiraWorld(c, w)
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

        drawRadio(c, w)
        drawHud(c, w)
        lockBtns = paused || w.result != 0 || cine != null || dbt != null
        drawPalette(c, w)
        drawPanel(c, w)
        lockBtns = false
        drawOverlays(c, w)
        val pt = passiveTower
        if (pt != null && w.result == 0 && !paused) {
            drawPassivePick(c, w, pt)
        }
        if (tutOn && w.result == 0 && !paused && cine == null && passiveTower == null) drawTutorial(c, w)
        val cn = cine
        if (cn != null) drawCine(c, cn)
        drawDebut(c, w)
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
        txt(c, Lang.f("level_map", w.level.id, Lang.mapName(w.level.id)), 640f, 34f, 22f, Color.WHITE, Paint.Align.CENTER)
        txt(c, Lang.f("wave_num", w.wave) + "/${w.totalWaves}", 640f, 60f, 22f, col(0xFFC8B4FF), Paint.Align.CENTER)
        button(c, 1124f, 8f, 64f, 52f, Lang.s("ui.sfx"), if (Save.soundOn) col(0xFF3FBF55) else col(0xFF5A4A6A), true, 18) { SoundBank.setMaster(!SoundBank.masterOn()) }
        button(c, 1196f, 8f, 64f, 52f, "", col(0xFF3A8AE0), true, 20) { if (cine == null) paused = true }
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
                if (!open) toast(Lang.s("ui.locked_upgrades"))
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
        if (cmdSel) panelCmd(c, w)
        else if (st != null) panelTower(c, w, st)
        else if (buildType >= 0) panelBuild(c, w, buildType)
        else panelWave(c, w)

        val canStart = w.wave < w.totalWaves && w.result == 0
        val label = if (w.wave == 0) Lang.s("ui.start_wave_1") else if (w.wave < w.totalWaves) Lang.f("ui.next_wave", w.wave + 1) else Lang.s("ui.final_wave_exclaim")
        button(c, 1040f, 580f, 224f, 56f, label, col(0xFF3FBF55), canStart, 24) { w.startWave() }
        button(c, 1040f, 648f, 224f, 56f, Lang.f("ui.speed", speedIdx + 1), col(0xFF3A8AE0), true, 24) { speedIdx = (speedIdx + 1) % 3 }
    }

    private fun panelCmd(c: Canvas, w: World) {
        val m = w.cmd
        val mul = 1f + w.level.id * 0.06f
        txt(c, Lang.cmdHeader(if (m.assassin) 2 else if (m.mage) 1 else 0), 1152f, 110f, 28f, col(0xFF6CFFDC), Paint.Align.CENTER)
        txt(c, m.tierName(m.tier), 1152f, 146f, 24f, m.tierColor(m.tier), Paint.Align.CENTER)
        if (m.mage) {
            val d = m.mdef
            statLine(c, Lang.s("st_damage"), (d.dmg * mul).toInt().toString(), 188f)
            statLine(c, Lang.s("cmd.stat.channel"), String.format("%.2fs", d.channel), 212f)
            statLine(c, Lang.s("cmd.stat.walking"), String.format("%.2fs", d.channel / MAGE_WALK_CHANNEL), 236f)
            statLine(c, Lang.s("cmd.stat.radius"), d.radius.toInt().toString(), 260f)
            statLine(c, Lang.s("st_range"), d.range.toInt().toString(), 284f)
            statLine(c, Lang.s("cmd.stat.orb"), Lang.f("cmd.orb.auto", Lang.cmdElem(m.elem)), 308f)
        } else if (m.assassin) {
            val d = m.adef
            statLine(c, Lang.s("cmd.stat.strike"), (d.dmg * mul).toInt().toString() + " @ " + String.format("%.1f/s", d.rate), 188f)
            statLine(c, Lang.s("cmd.stat.opener"), Lang.f("cmd.opener.bleed", (d.dmg * mul * ASSASSIN_OPEN_MUL).toInt().toString()), 212f)
            statLine(c, Lang.s("cmd.stat.bleed"), Lang.f("cmd.bleed.per", (d.dmg * mul * ASSASSIN_OPEN_MUL * ASSASSIN_BLEED_FRAC).toInt().toString(), ASSASSIN_BLEED_T.toInt()), 236f)
            statLine(c, Lang.s("st_range"), Lang.f("cmd.range.dash", ASSASSIN_RANGE.toInt()), 260f)
            statLine(c, Lang.s("cmd.stat.dash_cd"), if (m.dashCd > 0f) String.format("%.1fs", m.dashCd) else Lang.s("cmd.state.ready"), 284f)
            statLine(c, Lang.s("cmd.stat.blade"), "${m.tier + 1}/${ASSASSINS.size}", 308f)
        } else {
            val g = m.gun
            statLine(c, Lang.s("st_damage"), (g.dmg * mul).toInt().toString() + (if (g.pellets > 1) " x${g.pellets}" else ""), 188f)
            statLine(c, Lang.s("st_firerate"), String.format("%.1f/s", g.rate), 212f)
            statLine(c, Lang.s("cmd.stat.mag_reload"), "${g.mag} / ${String.format("%.1f", g.reload)}s", 236f)
            statLine(c, Lang.s("cmd.stat.sustained"), Lang.f("cmd.unit.dps", (g.sustained * mul).toInt().toString()), 260f)
            statLine(c, Lang.s("st_range"), g.range.toInt().toString() + (if (g.splash > 0f) " / splash ${g.splash.toInt()}" else ""), 284f)
            statLine(c, Lang.s("cmd.stat.ammo"), if (m.reloadT > 0f) Lang.s("cmd.state.reloading") else "${m.ammo}/${g.mag}", 308f)
        }
        val uc = m.upgradeCost()
        if (uc >= 0) {
            txt(c, Lang.f("cmd.stat.next", m.tierName(m.tier + 1)), 1152f, 340f, 18f, m.tierColor(m.tier + 1), Paint.Align.CENTER, false)
            button(c, 1040f, 356f, 224f, 52f, Lang.f("cmd.upgrade", uc), col(0xFF3FBF55), w.gold >= uc, 24) {
                if (!m.upgrade()) toast(Lang.s("ui.not_enough_gold"))
            }
        } else txt(c, Lang.s("ui.max_level"), 1152f, 380f, 22f, col(0xFFFFD84A), Paint.Align.CENTER)
        button(c, 1040f, 424f, 224f, 48f, Lang.f("cmd.target", Lang.cmdPrio(m.prio)), col(0xFF3A8AE0), true, 22) { m.cyclePrio() }
        wrapText(c, if (m.assassin) Lang.f("cmd.hint.assassin", ASSASSIN_RANGE.toInt(), ASSASSIN_DASH_CD.toInt()) else if (m.mage) Lang.s("cmd.hint.mage") else Lang.s("cmd.hint.soldier"), 1040f, 496f, 224f, 14f, col(0xFFC8B4FF), 18f)
    }

    private fun panelWave(c: Canvas, w: World) {
        txt(c, Lang.f("hud_level", w.level.id), 1152f, 110f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, Lang.mapName(w.level.id), 1152f, 136f, 16f, col(0xFFB8A8E8), Paint.Align.CENTER, false)
        if (w.climate != Mutation.TEMPERATE) {
            val cc = when (w.climate) { Mutation.HOT -> col(0xFFFF9A5A); Mutation.COLD -> col(0xFF8AD8FF); else -> col(0xFF8AE0A8) }
            txt(c, Mutation.NAMES[w.climate], 1152f, 156f, 14f, cc, Paint.Align.CENTER, false)
        }
        if (w.wave < w.totalWaves) {
            txt(c, Lang.s("ui.incoming"), 1152f, 178f, 22f, col(0xFFFFD84A), Paint.Align.CENTER)
            var y = 196f
            for (g in w.level.waves[w.wave].groups) {
                val d = ENEMIES[g.type]
                val bm = Sprites.enemy(g.type, (gt * 4f).toInt() % Sprites.frameCount(d.shape))
                val f = 40f / max((bm.width / Pix.RES), (bm.height / Pix.RES))
                drawBmp(c, bm, 1062f, y + 22f, f, f, bmpP)
                txt(c, Lang.enemyName(g.type) + (if (d.flying) Lang.s("air_suffix") else ""), 1092f, y + 18f, 16f, Color.WHITE, Paint.Align.LEFT, false)
                txt(c, "x${g.count}", 1092f, y + 38f, 16f, col(0xFFFFE066), Paint.Align.LEFT, false)
                y += 50f
                // special abilities: bosses list their passives, other enemies show a short note
                val note = if (d.scale >= 7) Lang.s("boss_passives") + flagNames(d.flags).take(5).joinToString(", ") else if (d.info.isEmpty()) "" else { val k = "enemy." + Lang.ENEMY_SLUGS.getOrElse(g.type) { "" } + ".info"; if (Lang.has(k)) Lang.s(k) else d.info }
                if (note.isNotEmpty()) {
                    y = wrapText(c, note, 1040f, y - 2f, 224f, 12f, if (d.scale >= 7) col(0xFFFFB0B0) else col(0xFF9AE0C8), 14f) + 8f
                }
            }
        } else {
            txt(c, Lang.s("ui.final_wave"), 1152f, 190f, 22f, col(0xFFFF6A6A), Paint.Align.CENTER)
            txt(c, Lang.s("ui.hold_line"), 1152f, 216f, 18f, Color.WHITE, Paint.Align.CENTER, false)
        }
        if (w.wave >= w.totalWaves || w.level.waves[w.wave].groups.size < 3) {
            wrapText(c, Lang.s("ui.pick_tower"), 1040f, 520f, 220f, 15f, col(0xFF9A96B0), 19f)
        }
    }

    private fun panelBuild(c: Canvas, w: World, i: Int) {
        val d = TOWERS[i]
        txt(c, Lang.towerName(i), 1152f, 112f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, Lang.f("cost_num", w.buildCost(d)), 1152f, 142f, 22f, col(0xFFFFE066), Paint.Align.CENTER)
        val y = wrapText(c, Lang.towerDesc(i), 1040f, 176f, 220f, 16f, col(0xFFC8B4FF), 20f)
        if (d.id == TW.MINT) {
            statLine(c, Lang.s("st_income"), "+18" + Lang.s("per_wave"), y + 24f)
        } else if (d.id == TW.BEACON) {
            statLine(c, Lang.s("st_range"), "${d.range.toInt()}", y + 24f)
            statLine(c, Lang.s("st_damage"), Lang.s("beacon_dmg"), y + 50f)
            statLine(c, Lang.s("st_firerate"), Lang.s("beacon_rate"), y + 76f)
            statLine(c, Lang.s("st_also"), Lang.s("st_reveal"), y + 102f)
        } else if (d.id == TW.CHRONO) {
            statLine(c, Lang.s("st_range"), "${d.range.toInt()}", y + 24f)
            statLine(c, Lang.s("st_timefield"), Lang.s("st_slow22"), y + 50f)
            statLine(c, Lang.s("st_freeze"), Lang.s("st_freeze45"), y + 76f)
            statLine(c, Lang.s("st_targets"), Lang.s("st_groundair"), y + 102f)
        } else {
            statLine(c, Lang.s("st_damage"), fmt(d.dmg), y + 24f)
            statLine(c, Lang.s("st_range"), "${d.range.toInt()}", y + 50f)
            statLine(c, Lang.s("st_rate"), "${fmt(d.rate)}/s", y + 76f)
            val targets = if (d.groundOnly) Lang.s("st_ground") else if (d.airOnly) Lang.s("st_air") else Lang.s("st_groundair")
            statLine(c, Lang.s("st_targets"), targets, y + 102f)
            when (d.id) {
                TW.HEX -> statLine(c, Lang.s("st_curse"), Lang.s("hex_dmg"), y + 128f)
                TW.GRAVITY -> statLine(c, Lang.s("st_pull"), Lang.s("grav_pull"), y + 128f)
                TW.SHREDDER -> statLine(c, Lang.s("st_shred"), Lang.s("shred_hit"), y + 128f)
                TW.REAPER -> statLine(c, Lang.s("st_execute"), Lang.f("below_hp", 18), y + 128f)
                else -> {}
            }
        }
    }

    private fun panelTower(c: Canvas, w: World, t: Tower) {
        txt(c, Lang.towerName(TOWERS.indexOf(t.def)), 1152f, 108f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, Lang.f("tower_level", t.lvl + 1), 1152f, 134f, 18f, col(0xFFFFD84A), Paint.Align.CENTER, false)
        var y = 172f
        if (t.def.id == TW.MINT) {
            statLine(c, Lang.s("st_income"), "+${w.mintGold(t)}" + Lang.s("per_wave"), y)
            y += 28f
        } else if (t.def.id == TW.BEACON) {
            val k = if (t.pas == 0) 1.6f else 1f
            statLine(c, Lang.s("st_range"), "${w.rangeOf(t).toInt()}", y); y += 28f
            statLine(c, Lang.s("st_damage"), "+${((0.15f + 0.05f * t.lvl) * k * 100).toInt()}%", y); y += 28f
            statLine(c, Lang.s("st_firerate"), "+${((0.10f + 0.04f * t.lvl) * k * 100).toInt()}%", y); y += 28f
        } else if (t.def.id == TW.CHRONO) {
            statLine(c, Lang.s("st_range"), "${w.rangeOf(t).toInt()}", y); y += 28f
            statLine(c, Lang.s("st_slow"), "${((0.22f + 0.03f * t.lvl + (if (t.pas == 0) 0.15f else 0f)) * 100).toInt()}%", y); y += 28f
            statLine(c, Lang.s("st_freeze"), Lang.f("foes_sec", 4 + (if (t.pas == 1) 3 else 0), fmt(0.9f + 0.15f * t.lvl)), y); y += 28f
            statLine(c, Lang.s("st_pulse"), Lang.f("every_s", fmt(1f / w.rateOf(t))), y); y += 28f
        } else {
            statLine(c, Lang.s("st_damage"), fmt(w.dmgOf(t)), y); y += 28f
            if (t.def.id != TW.PULSAR) { statLine(c, Lang.s("st_range"), "${w.rangeOf(t).toInt()}", y); y += 28f }
            statLine(c, Lang.s("st_rate"), "${fmt(w.rateOf(t))}/s", y); y += 28f
            when (t.def.id) {
                TW.CANNON, TW.MORTAR -> { statLine(c, Lang.s("st_splash"), "${w.splashOf(t).toInt()}px", y); y += 28f }
                TW.FROST -> { statLine(c, Lang.s("st_slow"), "${(w.slowOf(t) * 100).toInt()}%", y); y += 28f }
                TW.GLUE -> { statLine(c, Lang.s("st_glue"), Lang.f("glue_val", if (t.pas == 0) "3" else "2"), y); y += 28f }
                TW.TESLA -> { statLine(c, Lang.s("st_chain"), "${t.def.chain + t.lvl + 1}", y); y += 28f }
                TW.POISON -> { statLine(c, Lang.s("st_poison"), "${fmt(w.dotOf(t))}/s", y); y += 28f }
                TW.LASER -> { statLine(c, Lang.s("st_ramp"), Lang.s("upto_x5"), y); y += 28f }
                TW.HEX -> {
                    val bonus = 0.25f + 0.05f * t.lvl + (if (t.pas == 1) 0.15f else 0f)
                    statLine(c, Lang.s("st_curse"), Lang.f("curse_val", 2 + t.lvl / 2 + (if (t.pas == 0) 3 else 0), (bonus * 100).toInt()), y); y += 28f
                }
                TW.GRAVITY -> { statLine(c, Lang.s("st_pull"), "${((34f + 8f * t.lvl) * (if (t.pas == 0) 1.8f else 1f)).toInt()}px", y); y += 28f }
                TW.SHREDDER -> { statLine(c, Lang.s("st_shred"), Lang.f("upto_armor", (4f + 1.5f * t.lvl + (if (t.pas == 0) 4f else 0f)).toInt()), y); y += 28f }
                TW.REAPER -> {
                    statLine(c, Lang.s("st_execute"), Lang.f("below_hp", (((0.18f + 0.04f * t.lvl) * (if (t.pas == 1) 1.7f else 1f)) * 100).toInt()), y); y += 28f
                    statLine(c, Lang.s("st_kills"), "${t.tally}", y); y += 28f
                }
                else -> {}
            }
        }
        val canTarget = when (t.def.id) {
            TW.MINT, TW.PULSAR, TW.BEACON, TW.HEX, TW.GRAVITY, TW.SHREDDER, TW.CHRONO -> false
            else -> true
        }
        if (t.pas >= 0) {
            statLine(c, Lang.s("st_passive"), Lang.pasName(t.def.id, t.pas), y); y += 28f
        }
        if (canTarget) {
            button(c, 1040f, 360f, 224f, 44f, Lang.f("ui.target", Lang.modeName(t.mode)), col(0xFF5A4A9A), true, 17) { t.mode = (t.mode + 1) % 3 }
        }
        val uc = w.upgradeCost(t)
        if (uc < 0) {
            button(c, 1040f, 420f, 224f, 56f, Lang.s("ui.max_level"), col(0xFF5A4A9A), false, 22) {}
        } else if (t.lvl >= 3 && t.pas < 0) {
            button(c, 1040f, 420f, 224f, 56f, Lang.f("ui.pick_passive", uc), col(0xFFB05CFF), w.gold >= uc, 20) { passiveTower = t }
        } else {
            button(c, 1040f, 420f, 224f, 56f, Lang.f("ui.upgrade", uc), col(0xFFE0A02E), w.gold >= uc, 22) {
                if (!w.upgrade(t)) toast(Lang.s("ui.not_enough_gold"))
            }
        }
        button(c, 1040f, 490f, 224f, 56f, Lang.f("ui.sell", w.sellValue(t)), col(0xFFE0453A), true, 22) {
            w.sell(t)
            selTower = null
        }
    }

    private fun drawPassivePick(c: Canvas, w: World, t: Tower) {
        p.style = Paint.Style.FILL
        p.color = Color.argb(170, 0, 0, 0)
        c.drawRect(0f, 0f, 1280f, 720f, p)
        panel(c, 340f, 140f, 600f, 450f, col(0xFF241A40))
        txt(c, Lang.towerName(TOWERS.indexOf(t.def)) + " - " + Lang.s("ui.max_level"), 640f, 190f, 30f, Color.WHITE, Paint.Align.CENTER)
        txt(c, Lang.s("pick_perm"), 640f, 218f, 18f, col(0xFFFFD84A), Paint.Align.CENTER, false)
        for (i in 0..1) {
            val pd = PASSIVES[t.def.id][i]
            val cy = 240f + i * 160f
            panel(c, 360f, cy, 560f, 140f, col(0xFF1E1633))
            txt(c, Lang.pasName(t.def.id, i), 380f, cy + 34f, 24f, col(0xFFB8F0FF))
            txt(c, "${w.passiveCost(t)}g", 900f, cy + 34f, 24f, col(0xFFFFE066), Paint.Align.RIGHT)
            wrapText(c, Lang.pasDesc(t.def.id, i), 380f, cy + 64f, 340f, 17f, col(0xFFC8B4FF), 21f)
            button(c, 740f, cy + 58f, 160f, 60f, Lang.s("ui.choose"), col(0xFF3FBF55), w.gold >= w.passiveCost(t), 24) {
                if (!w.choosePassive(t, i)) toast(Lang.s("ui.not_enough_gold")) else passiveTower = null
            }
        }
        txt(c, Lang.s("tap_cancel"), 640f, 576f, 16f, col(0xFF9A96B0), Paint.Align.CENTER, false)
    }

    private fun drawOverlays(c: Canvas, w: World) {
        if (w.result != 0 && resultDone) {
            p.style = Paint.Style.FILL
            p.color = Color.argb(170, 0, 0, 0)
            c.drawRect(0f, 0f, 1280f, 720f, p)
            panel(c, 380f, 120f, 520f, 470f, col(0xFF241A40))
            val win = w.result == 1
            txt(c, if (win) Lang.s("ui.victory") else Lang.s("ui.defeat"), 640f, 200f, 60f, if (win) col(0xFFFFD84A) else col(0xFFFF6060), Paint.Align.CENTER)
            if (win) {
                for (s in 0 until 3) {
                    val k = ((endT - 1f - s * 0.3f) * 3f).coerceIn(0f, 1f)
                    val sz = 34f * easeOutBack(k)
                    drawStar(c, 540f + s * 100f, 270f, 40f, col(0xFF2A2440))
                    if (resStars > s) drawStar(c, 540f + s * 100f, 270f, max(0f, sz + 6f), col(0xFFFFD84A))
                }
            } else {
                txt(c, Lang.f("reached", w.wave, w.totalWaves), 640f, 260f, 22f, Color.WHITE, Paint.Align.CENTER, false)
            }
            drawGem(c, 590f, 335f, 16f)
            txt(c, Lang.f("gems_num", resGems), 620f, 346f, 32f, col(0xFFB8F4FF), Paint.Align.LEFT)
            txt(c, Lang.f("ui.kills", w.kills), 640f, 384f, 20f, Color.WHITE, Paint.Align.CENTER, false)
            val lv = w.level.id
            if (win && lv < MAX_LEVEL) {
                button(c, 440f, 410f, 400f, 56f, Lang.s("ui.next_level"), col(0xFF3FBF55), true, 26) { launch(lv + 1) }
            }
            button(c, 440f, 476f, 190f, 56f, Lang.s("ui.retry"), col(0xFFE0A02E), true, 24) { startLevel(lv) }
            button(c, 650f, 476f, 190f, 56f, Lang.s("ui.levels"), col(0xFF3A8AE0), true, 24) { go(Scr.LEVELS) }
        } else if (paused) {
            p.style = Paint.Style.FILL
            p.color = Color.argb(170, 0, 0, 0)
            c.drawRect(0f, 0f, 1280f, 720f, p)
            panel(c, 440f, 170f, 400f, 380f, col(0xFF241A40))
            txt(c, Lang.s("ui.paused"), 640f, 240f, 48f, Color.WHITE, Paint.Align.CENTER)
            button(c, 480f, 270f, 320f, 62f, Lang.s("ui.resume"), col(0xFF3FBF55), true, 28) { paused = false }
            button(c, 480f, 346f, 320f, 62f, Lang.s("ui.restart"), col(0xFFE0A02E), true, 28) { startLevel(w.level.id) }
            button(c, 480f, 422f, 320f, 62f, Lang.s("ui.quit"), col(0xFFE0453A), true, 28) { go(Scr.LEVELS) }
        }
    }

    // ================================================================= story scenes
    private var storyLines: List<StoryLine> = emptyList()
    private var storyIdx = 0
    private var storyT = 0f
    private var storyWorld = 0
    private var storyThen: (() -> Unit)? = null

    private fun speakerColor(who: String): Int = when (who) {
        Story.MIRA -> col(0xFF6CFFDC)
        Story.WARDEN -> col(0xFFFFD84A)
        Story.NARR -> col(0xFFC8B4FF)
        else -> ENEMIES.firstOrNull { it.name.equals(who, true) }?.color ?: Color.WHITE
    }

    private fun typedText(c: Canvas, s: String, typed: Int, x: Float, y: Float, maxW: Float, size: Float, color: Int, lineH: Float) {
        tp.textSize = size
        val lines = ArrayList<String>()
        var line = ""
        for (word in s.split(" ")) {
            val test = if (line.isEmpty()) word else "$line $word"
            if (tp.measureText(test) > maxW && line.isNotEmpty()) {
                lines.add(line)
                line = word
            } else line = test
        }
        if (line.isNotEmpty()) lines.add(line)
        var left = typed
        var yy = y
        for (l in lines) {
            if (left <= 0) break
            val part = if (left >= l.length + 1) l else l.take(left)
            txt(c, part, x, yy, size, color, Paint.Align.LEFT, false)
            left -= l.length + 1
            yy += lineH
        }
    }

    private fun drawPortrait(c: Canvas, who: String, cx: Float, cy: Float) {
        p.style = Paint.Style.FILL
        when (who) {
            Story.NARR -> {}
            Story.MIRA -> {
                val pulse = 1f + 0.06f * sin(gt * 4f)
                p.color = Color.argb(45, 108, 255, 220); c.drawCircle(cx, cy, 62f * pulse, p)
                p.color = Color.argb(70, 108, 255, 220); c.drawCircle(cx, cy, 46f * pulse, p)
                drawBmp(c, NpcSprites.mira((gt * 5f).toInt() and 1), cx, cy + 3f * sin(gt * 3f), 2.15f, 2.15f, bmpP)
            }
            Story.WARDEN -> {
                p.color = Color.argb(60, 124, 76, 224); c.drawCircle(cx, cy, 60f, p)
                val blink = (gt % 3.2f) < 0.14f
                drawBmp(c, NpcSprites.warden(if (blink) 1 else 0), cx, cy, 2.25f, 2.25f, bmpP)
            }
            else -> {
                val idx = ENEMIES.indexOfFirst { it.name.equals(who, true) }
                if (idx >= 0) {
                    val d = ENEMIES[idx]
                    val fr = if (Sprites.animated(d.shape)) (gt * 4f).toInt() % Sprites.frameCount(d.shape) else 0
                    val bmp = Sprites.enemy(idx, fr)
                    val f = 112f / max((bmp.width / Pix.RES), (bmp.height / Pix.RES))
                    drawBmp(c, bmp, cx, cy, f, f, bmpP)
                }
            }
        }
    }

    private fun drawDialogue(c: Canvas, line: StoryLine, typed: Int, boxY: Float) {
        panel(c, 60f, boxY, 1160f, 190f, col(0xFF1A1230))
        val hasPortrait = line.who != Story.NARR
        if (hasPortrait) {
            drawPortrait(c, line.who, 160f, boxY + 95f)
            txt(c, Lang.speakerName(line.who), 250f, boxY + 44f, 28f, speakerColor(line.who))
        }
        val tx0 = if (hasPortrait) 250f else 100f
        val maxW = if (hasPortrait) 940f else 1080f
        typedText(c, line.text, typed, tx0, boxY + (if (hasPortrait) 88f else 74f), maxW, 28f, Color.WHITE, 36f)
        if (typed >= line.text.length) {
            val b = 0.5f + 0.5f * sin(gt * 6f)
            txt(c, Lang.s("ui.tap"), 1196f, boxY + 176f, 18f, Color.argb((b * 220).toInt(), 255, 255, 255), Paint.Align.RIGHT, false)
        }
    }

    private fun showStory(lines: List<StoryLine>, world: Int, then: () -> Unit) {
        storyLines = lines
        storyIdx = 0
        storyT = 0f
        storyWorld = world
        storyThen = then
        SoundBank.playVoice(lines.getOrNull(0)?.key ?: 0)
        go(Scr.STORY)
    }

    private fun storyTyped(): Int = (storyT * 42f).toInt()

    private fun storyTap() {
        val ln = storyLines.getOrNull(storyIdx)
        if (ln == null) { finishStory(); return }
        if (storyTyped() < ln.text.length) {
            storyT = 999f
        } else {
            storyIdx++
            storyT = 0f
            if (storyIdx >= storyLines.size) finishStory()
            else if (!SoundBank.playVoice(storyLines.getOrNull(storyIdx)?.key ?: 0)) SoundBank.play("click", 60, 0.5f)
        }
    }

    private fun finishStory() {
        val t = storyThen
        storyThen = null
        SoundBank.stopVoice()
        Save.save()
        if (t != null) t() else go(Scr.MENU)
    }

    /** Starts a level, playing the world's story scene first the very first time a world is entered. */
    private fun launch(n: Int) {
        val wd = (n - 1) / 10
        if (n % 10 == 1 && !Save.worldSeen(wd)) {
            Save.markWorldSeen(wd)
            Save.save()
            showStory(Story.intro(wd), wd) { startLevel(n) }
        } else startLevel(n)
    }

    private fun drawStory(c: Canvas) {
        val wd = storyWorld.coerceIn(0, 9)
        val th = THEMES[wd]
        p.style = Paint.Style.FILL
        p.color = Pix.shade(th.c1, 0.28f)
        c.drawRect(0f, 0f, 1280f, 720f, p)
        for (i in 0 until 40) {
            val a = 0.3f + 0.7f * (0.5f + 0.5f * sin(gt * 1.5f + amb[i * 4 + 3]))
            p.color = Color.argb((a * 120).toInt(), Color.red(th.amb), Color.green(th.amb), Color.blue(th.amb))
            val x = amb[i * 4] * 1.25f
            val y = (amb[i * 4 + 1] + gt * amb[i * 4 + 2] * 0.4f) % 720f
            c.drawRect(x, y, x + 4f, y + 4f, p)
        }
        // the chapter's Sovereign looms in the dark
        val bi = BOSS_IDX[wd]
        val bd = ENEMIES[bi]
        val bmp = Sprites.enemy(bi, if (Sprites.animated(bd.shape)) (gt * 2f).toInt() % Sprites.frameCount(bd.shape) else 0)
        val bf = 300f / (bmp.height / Pix.RES)
        drawBmp(c, bmp, 640f, 300f + sin(gt * 1.2f) * 6f, bf, bf, dimP)
        val a1 = min(1f, scrT / 1f)
        txt(c, Lang.f("chapter_num", wd + 1), 640f, 76f, 30f, Color.argb((a1 * 255).toInt(), 200, 180, 255), Paint.Align.CENTER)
        txt(c, Lang.storyTitle(wd), 640f, 140f, 58f, Color.argb((a1 * 255).toInt(), 255, 255, 255), Paint.Align.CENTER)
        txt(c, Lang.storyPlace(wd), 640f, 174f, 22f, Color.argb((a1 * 255).toInt(), 255, 216, 74), Paint.Align.CENTER, false)
        val ln = storyLines.getOrNull(storyIdx)
        if (ln != null) drawDialogue(c, ln, storyTyped(), 480f)
        txt(c, "${min(storyIdx + 1, storyLines.size)}/${storyLines.size}", 100f, 466f, 18f, col(0xFF9A96B0), Paint.Align.LEFT, false)
        button(c, 1100f, 20f, 160f, 52f, Lang.s("ui.skip"), col(0xFF5A4A6A), true, 24) { finishStory() }
    }

    // ================================================================= quests screen
    private var questTab = 0
    private var qScroll = 0f
    private var qStartScroll = 0f
    private var qDrag = false
    private var qChkT = 0f
    private var achS = ""
    private var achT = 0f

    private fun questRows(): List<QuestDef> = Quests.ALL.filter { it.ach == (questTab == 1) }
    private fun qMax(): Float = max(0f, questRows().size * 88f - (lvBot - lvTop))

    private fun drawQuests(c: Canvas) {
        plainBg(c)
        txt(c, Lang.s("ui.quests"), 640f, 62f, 48f, Color.WHITE, Paint.Align.CENTER)
        button(c, 20f, 14f, 150f, 52f, Lang.s("ui.back"), col(0xFFE0453A), true, 26) { go(Scr.MENU) }
        gemsBadge(c)
        val cnt = Quests.claimable()
        val l0 = Lang.s("ui.quests") + (if (cnt > 0) "  ($cnt)" else "")
        val l1 = Lang.f("ui.achievements", Quests.achievementsDone(), Quests.achievementsTotal())
        button(c, 330f, 76f, 300f, 42f, l0, if (questTab == 0) col(0xFF7C4CE0) else col(0xFF3A3450), true, 20) { questTab = 0; qScroll = 0f }
        button(c, 650f, 76f, 300f, 42f, l1, if (questTab == 1) col(0xFF7C4CE0) else col(0xFF3A3450), true, 20) { questTab = 1; qScroll = 0f }

        val rows = questRows()
        qScroll = qScroll.coerceIn(0f, qMax())
        c.save()
        c.clipRect(0f, lvTop, 1280f, lvBot)
        clipOn = true; clipL = 0f; clipT = lvTop; clipR = 1280f; clipB = lvBot
        for (i in rows.indices) {
            val y = lvTop - qScroll + i * 88f + 4f
            if (y + 88f < lvTop || y > lvBot) continue
            drawQuestRow(c, rows[i], y)
        }
        clipOn = false
        c.restore()

        val barH = lvBot - lvTop
        val thumbH = max(36f, barH * barH / (barH + qMax()))
        val thumbY = lvTop + (barH - thumbH) * (if (qMax() > 0f) qScroll / qMax() else 0f)
        p.style = Paint.Style.FILL
        p.color = Color.argb(70, 255, 255, 255)
        rect.set(1268f, lvTop, 1274f, lvBot)
        c.drawRoundRect(rect, 3f, 3f, p)
        if (qMax() > 0f) {
            p.color = Color.argb(200, 200, 180, 255)
            rect.set(1268f, thumbY, 1274f, thumbY + thumbH)
            c.drawRoundRect(rect, 3f, 3f, p)
        }
        val hint = if (questTab == 0) Lang.s("ui.finish_quest") else Lang.s("ui.achievements_hint")
        txt(c, hint, 640f, 666f, 20f, col(0xFFC8B4FF), Paint.Align.CENTER, false)
        txt(c, Lang.f("totalstars_q", Save.totalStars(), MAX_LEVEL * 3), 640f, 696f, 18f, col(0xFF9A96B0), Paint.Align.CENTER, false)
    }

    private fun drawQuestRow(c: Canvas, d: QuestDef, y: Float) {
        val v = Quests.value(d)
        val done = v >= d.target
        val got = Quests.claimed(d)
        val x = 40f
        val w = 1190f
        val h = 78f
        panel(c, x, y, w, h, if (got) col(0xFF1F3A2A) else if (done && !d.ach) col(0xFF3A3220) else col(0xFF241A40))
        // badge
        p.style = Paint.Style.FILL
        p.color = if (got || done) col(0xFFFFD84A) else col(0xFF3A3450)
        c.drawCircle(x + 44f, y + h / 2f, 26f, p)
        if (d.ach) drawStar(c, x + 44f, y + h / 2f, 17f, if (got) col(0xFF7C4CE0) else col(0xFF241A40))
        else drawGem(c, x + 44f, y + h / 2f, 15f)
        txt(c, Lang.questName(d.id), x + 90f, y + 34f, 26f, if (got) col(0xFF6CFFB0) else Color.WHITE)
        txt(c, Lang.questDesc(d.id), x + 90f, y + 60f, 18f, col(0xFFC8B4FF), Paint.Align.LEFT, false)
        // progress bar
        val bx = x + 600f
        val bw = 250f
        p.color = col(0xFF2A1F45)
        rect.set(bx, y + 26f, bx + bw, y + 52f)
        c.drawRoundRect(rect, 8f, 8f, p)
        val f = (min(v, d.target).toFloat() / d.target).coerceIn(0f, 1f)
        if (f > 0f) {
            p.color = if (done) col(0xFF3FBF55) else col(0xFF7C4CE0)
            rect.set(bx + 3f, y + 29f, bx + 3f + (bw - 6f) * f, y + 49f)
            c.drawRoundRect(rect, 6f, 6f, p)
        }
        txt(c, "${min(v, d.target)}/${d.target}", bx + bw / 2f, y + 46f, 18f, Color.WHITE, Paint.Align.CENTER, false)
        // reward side
        val rx = x + w - 20f
        if (d.ach) {
            if (got) txt(c, Lang.s("ui.unlocked"), rx, y + 46f, 24f, col(0xFF6CFFB0), Paint.Align.RIGHT)
            else {
                drawGem(c, rx - 96f, y + 40f, 13f)
                txt(c, "+${d.gems}", rx, y + 48f, 26f, col(0xFFB8F4FF), Paint.Align.RIGHT)
            }
        } else if (got) {
            txt(c, Lang.s("ui.claimed"), rx, y + 46f, 24f, col(0xFF6CFFB0), Paint.Align.RIGHT)
        } else if (done) {
            button(c, rx - 190f, y + 12f, 190f, 54f, Lang.f("ui.claim", d.gems), col(0xFF3FBF55), true, 22) {
                if (Quests.claim(d)) {
                    toast(Lang.f("gems_num", d.gems))
                    SoundBank.play("coin", 200, 0.9f)
                }
            }
        } else {
            drawGem(c, rx - 96f, y + 40f, 13f)
            txt(c, "+${d.gems}", rx, y + 48f, 26f, col(0xFF8A86A0), Paint.Align.RIGHT)
        }
    }

    // ================================================================= onboarding tutorial
    private var tutOn = false
    private var tutStep = 0
    private var tutGx = 0
    private var tutGy = 0
    private val tutPath = Path()
    private val TUT_N = 8
    private val TUT_TITLE = arrayOf(
        "ui.welcome_warden", "ui.choose_tower", "ui.build_it", "ui.call_wave",
        "ui.earn_gold", "ui.select_tower", "ui.upgrades_speed", "ui.protect_gate"
    )


    private fun tutIsInfo(): Boolean = tutStep == 0 || tutStep == 4 || tutStep == 6 || tutStep == 7

    private fun tutPickTile(w: World) {
        var best = -1
        var bx = 0
        var by = 0
        for (gx in 0 until GW) for (gy in 0 until GH) {
            if (!w.canBuild(gx, gy)) continue
            var n = 0
            for (dx in -2..2) for (dy in -2..2) {
                val ax = gx + dx
                val ay = gy + dy
                if (ax in 0 until GW && ay in 0 until GH && w.level.pathCell[ax][ay]) n++
            }
            if (n > best) { best = n; bx = gx; by = gy }
        }
        tutGx = bx
        tutGy = by
    }

    private fun tutNext(w: World) {
        tutStep++
        if (tutStep == 2) tutPickTile(w)
        if (tutStep >= TUT_N) tutFinish(true)
    }

    private fun tutFinish(completed: Boolean) {
        tutOn = false
        Save.onboarded = true
        if (completed) {
            Quests.setMax(S.TUTORIAL, 1)
            Quests.check()
        }
        Save.save()
    }

    private fun updateTutorial(w: World) {
        when (tutStep) {
            1 -> if (buildType >= 0 || w.towers.isNotEmpty()) tutNext(w)
            2 -> if (w.towers.isNotEmpty()) tutNext(w)
            3 -> if (w.wave >= 1) tutNext(w)
            5 -> if (selTower != null || w.towers.isEmpty()) tutNext(w)
        }
    }

    private fun tutHole(w: World): RectF? = when (tutStep) {
        1 -> RectF(2f, 652f, 63f, 718f)
        2 -> RectF((MAP_X + tutGx * TS).toFloat(), (MAP_Y + tutGy * TS).toFloat(), (MAP_X + (tutGx + 1) * TS).toFloat(), (MAP_Y + (tutGy + 1) * TS).toFloat())
        3 -> RectF(1040f, 580f, 1264f, 636f)
        4 -> RectF(140f, 6f, 300f, 62f)
        5 -> w.towers.firstOrNull()?.let { RectF(it.x - 32f, it.y - 32f, it.x + 32f, it.y + 32f) }
        6 -> RectF(1030f, 80f, 1276f, 716f)
        7 -> RectF(8f, 6f, 130f, 62f)
        else -> null
    }

    private fun drawTutorial(c: Canvas, w: World) {
        val hole = tutHole(w)
        val info = tutIsInfo()
        tutPath.reset()
        tutPath.fillType = Path.FillType.EVEN_ODD
        tutPath.addRect(0f, 0f, 1280f, 720f, Path.Direction.CW)
        if (hole != null) tutPath.addRoundRect(hole, 10f, 10f, Path.Direction.CW)
        p.style = Paint.Style.FILL
        p.color = Color.argb(if (info) 190 else 150, 8, 6, 20)
        c.drawPath(tutPath, p)
        if (hole != null) {
            val pu = 0.5f + 0.5f * sin(gt * 6f)
            p.style = Paint.Style.STROKE
            p.strokeWidth = 4f
            p.color = Color.argb((140 + 110 * pu).toInt(), 255, 216, 74)
            val g = 4f + pu * 4f
            rect.set(hole.left - g, hole.top - g, hole.right + g, hole.bottom + g)
            c.drawRoundRect(rect, 12f, 12f, p)
            p.style = Paint.Style.FILL
        }
        val cw = 720f
        val ch = 215f
        val cx0 = if (hole == null) 280f else 152f
        var cy0 = if (hole == null) 250f else if (hole.centerY() < 360f) 430f else 100f
        if (hole != null) {
            rect.set(cx0, cy0, cx0 + cw, cy0 + ch)
            if (RectF.intersects(rect, hole)) cy0 = if (cy0 > 300f) 100f else 430f
        }
        panel(c, cx0, cy0, cw, ch, col(0xFF241A40))
        txt(c, Lang.s(TUT_TITLE[tutStep]), cx0 + 24f, cy0 + 42f, 28f, col(0xFFFFD84A))
        txt(c, "${tutStep + 1}/$TUT_N", cx0 + cw - 20f, cy0 + 36f, 18f, col(0xFFC8B4FF), Paint.Align.RIGHT, false)
        wrapText(c, Lang.tutText(tutStep), cx0 + 24f, cy0 + 76f, cw - 48f, 19f, Color.WHITE, 25f)
        // information steps freeze the game and swallow taps; action steps let the player act
        if (info) addBtn(0f, 0f, 1280f, 720f) { }
        if (info) {
            button(c, cx0 + cw - 170f, cy0 + ch - 60f, 150f, 46f, if (tutStep == TUT_N - 1) Lang.s("ui.lets_go") else Lang.s("ui.next"), col(0xFF3FBF55), true, 22) { tutNext(w) }
        }
        button(c, cx0 + 20f, cy0 + ch - 52f, 180f, 38f, Lang.s("ui.skip_tutorial"), col(0xFF5A4A6A), true, 15) { tutFinish(false) }
    }

    // ================================================================= mob death animations
    private val corpseP = Paint()
    private val corpseF = Paint().apply { colorFilter = PorterDuffColorFilter(Color.argb(210, 255, 255, 255), PorterDuff.Mode.SRC_ATOP) }

    private fun drawCorpse(c: Canvas, cp: Corpse) {
        val bmp = Sprites.enemy(cp.type, 0)
        val k = (cp.t / cp.maxT).coerceIn(0f, 1f)
        var sx = 1f
        var sy = 1f
        var rot = 0f
        var dx = 0f
        var dy = 0f
        var a = 1f
        var flash = k < 0.18f
        val dir = if (cp.seed >= 0f) 1f else -1f
        when (cp.kind) {
            1 -> { // gel: squashes flat and leaves a puddle
                val f = min(1f, k * 3f)
                sx = 1f + 0.7f * f
                sy = max(0.08f, 1f - 0.9f * f)
                dy = (bmp.height / Pix.RES) * (1f - sy) / 2f
                a = 1f - max(0f, (k - 0.45f) / 0.55f)
                val pw = (bmp.width / Pix.RES) * 0.55f * (0.6f + 0.6f * f)
                p.style = Paint.Style.FILL
                p.color = Color.argb((a * 150).toInt(), Color.red(cp.color), Color.green(cp.color), Color.blue(cp.color))
                rect.set(cp.x - pw, cp.y + (bmp.height / Pix.RES) * 0.28f, cp.x + pw, cp.y + (bmp.height / Pix.RES) * 0.28f + 9f)
                c.drawOval(rect, p)
            }
            2 -> { // flier: spins out of the sky
                rot = dir * k * 600f
                dy = 110f * k * k
                sx = 1f - 0.35f * k
                sy = sx
                a = 1f - k * k
            }
            3 -> { // bug: flips onto its back, legs twitching
                rot = 180f * dir * min(1f, k * 2.2f)
                dy = -12f * sin(k * 3.1416f)
                dx = sin(k * 70f) * 2f
                a = 1f - max(0f, (k - 0.5f) / 0.5f)
                flash = k < 0.12f
            }
            4 -> { // heavy: shudders, then crumbles
                if (k < 0.35f) {
                    dx = sin(k * 150f) * 4f * (1f - k)
                    flash = (k * 20f).toInt() % 2 == 0
                } else {
                    val f = (k - 0.35f) / 0.65f
                    sy = max(0.1f, 1f - 0.85f * f)
                    sx = 1f + 0.3f * f
                    dy = (bmp.height / Pix.RES) * (1f - sy) / 2f
                    a = 1f - f * f
                    flash = false
                }
            }
            5 -> { // ghost: rises and fades
                dy = -34f * k
                sx = 1f + 0.3f * k
                sy = sx
                a = 1f - k
                flash = k < 0.25f
            }
            else -> { // pop: swells with a white flash, then shrinks away
                val f = if (k < 0.25f) 1f + 0.4f * (k / 0.25f) else 1.4f * (1f - (k - 0.25f) / 0.75f)
                sx = max(0.02f, f)
                sy = sx
                rot = cp.seed * 40f * k
                a = 1f - k * k
            }
        }
        val pt = if (flash) corpseF else corpseP
        pt.alpha = (a.coerceIn(0f, 1f) * 255).toInt()
        c.save()
        if (cp.faceLeft) c.scale(-1f, 1f, cp.x, cp.y)
        c.rotate(rot, cp.x + dx, cp.y + dy)
        drawBmp(c, bmp, cp.x + dx, cp.y + dy, sx, sy, pt)
        c.restore()
    }

    // ================================================================= boss finisher cinematic
    private class Cine(val fin: Fin, val level: Int) {
        var t = 0f
        var flashed = false
        var nextCrack = 0f
        var lines: List<StoryLine> = emptyList()
        var lineIdx = 0
        var lineT = 0f
        var voiceIdx = -1
    }

    private var cine: Cine? = null
    private val FIN_A = 2.7f // length of the kill sequence before the story beat

    private fun startCine(w: World, f: Fin) {
        val cn = Cine(f, w.level.id)
        if (w.level.id % 10 == 0) cn.lines = Story.outro(((w.level.id - 1) / 10).coerceIn(0, 9))
        cine = cn
        paused = false
        selTower = null
        buildType = -1
        passiveTower = null
        w.shake = 0.5f
        SoundBank.play("hit", 80, 1f)
    }

    private fun endCine() {
        cine = null
        SoundBank.stopVoice()
        val w = world ?: return
        w.shake = 0f
        if (w.result == 1) SoundBank.play("victory", 1000, 1f)
    }

    private fun updateCine(w: World, cn: Cine, dt: Float) {
        w.fxOnly(dt)
        cn.t += dt
        val d = ENEMIES[cn.fin.type]
        if (cn.t > 0.35f && cn.t < 1.5f && cn.t >= cn.nextCrack) {
            cn.nextCrack = cn.t + 0.14f
            val bx = cn.fin.x + (rnd.nextFloat() - 0.5f) * 50f
            val by = cn.fin.y + (rnd.nextFloat() - 0.5f) * 50f
            w.burst(bx, by, d.color, 8)
            w.rings.add(Ring(bx, by, 60f + rnd.nextFloat() * 40f, 0.4f, 0.4f, d.color))
            w.shake = 0.4f
            SoundBank.play("hit", 80, 0.7f)
        }
        if (cn.t >= 1.5f && !cn.flashed) {
            cn.flashed = true
            val f = cn.fin
            w.burst(f.x, f.y, d.color, 40)
            w.burst(f.x, f.y, col(0xFFFFFFFF), 30)
            w.rings.add(Ring(f.x, f.y, 220f, 0.8f, 0.8f, col(0xFFFFFFFF)))
            w.rings.add(Ring(f.x, f.y, 150f, 0.6f, 0.6f, d.color))
            w.shake = 1f
            SoundBank.play("bossdie", 300, 1f)
            SoundBank.play("boom", 200, 0.9f)
        }
        if (cn.t >= FIN_A) {
            if (cn.lines.isEmpty()) { endCine(); return }
            cn.lineT += dt
            if (cn.lineIdx != cn.voiceIdx) {
                cn.voiceIdx = cn.lineIdx
                SoundBank.playVoice(cn.lines.getOrNull(cn.lineIdx)?.key ?: 0)
            }
        }
    }

    private fun cineTap() {
        val cn = cine ?: return
        if (cn.t < FIN_A) {
            if (cn.t > 0.8f) { cn.t = FIN_A; cn.flashed = true; cn.lineT = 0f }
            return
        }
        if (cn.lineIdx < cn.lines.size) {
            val ln = cn.lines[cn.lineIdx]
            if ((cn.lineT * 42f).toInt() < ln.text.length) cn.lineT = 999f
            else { cn.lineIdx++; cn.lineT = 0f; cn.voiceIdx = -1 }
        } else if (cn.lineT > 0.9f) endCine()
    }

    private fun cineZoom(cn: Cine): Float {
        val t = cn.t
        return when {
            t < 0.35f -> 1f + 0.25f * (t / 0.35f)
            t < 1.5f -> 1.25f + 0.45f * ((t - 0.35f) / 1.15f)
            t < FIN_A -> 1.7f - 0.7f * ((t - 1.5f) / (FIN_A - 1.5f))
            else -> 1f
        }
    }

    /** Camera push-in on the dying boss; applied inside the world transform. */
    private fun cineCam(c: Canvas) {
        val w = world
        if (dbt != null && w != null) {
            c.translate(dbSx, dbSy)
            c.scale(dbZ, dbZ)
            c.translate(-dbFx, -dbFy)
            return
        }
        val cn = cine ?: return
        val z = cineZoom(cn)
        if (z != 1f) c.scale(z, z, cn.fin.x, cn.fin.y)
    }

    /** The boss itself: white-hot flicker and cracking, then it dissolves into drifting strips. */
    private fun drawCineBoss(c: Canvas) {
        val cn = cine ?: return
        val f = cn.fin
        val d = ENEMIES[f.type]
        val bmp = Sprites.enemy(f.type, if (Sprites.animated(d.shape)) (gt * 5f).toInt() % Sprites.frameCount(d.shape) else 0)
        val cy = if (d.flying) f.y - 14f else f.y - 4f
        val t = cn.t
        if (t >= FIN_A) return
        if (t < 1.5f) {
            val sh = if (t > 0.35f) 5f else 0f
            val jx = (rnd.nextFloat() - 0.5f) * sh * 2f
            val jy = (rnd.nextFloat() - 0.5f) * sh * 2f
            val pt = if (t < 0.35f || ((t * 14f).toInt() and 1) == 0) flashP else bmpP
            c.save()
            if (f.faceLeft) c.scale(-1f, 1f, f.x, cy)
            drawBmp(c, bmp, f.x + jx, cy + jy, 1f, 1f, pt)
            c.restore()
        } else {
            val k = ((t - 1.5f) / (FIN_A - 1.5f)).coerceIn(0f, 1f)
            val strips = 14
            val sh = (bmp.height / Pix.RES) / strips.toFloat()
            for (i in 0 until strips) {
                val h = ((i * 37 + 11) % 17) / 17f
                val kk = (k * 1.4f - h * 0.4f).coerceIn(0f, 1f)
                if (kk >= 1f) continue
                corpseP.alpha = (255 * (1f - kk)).toInt()
                val top = cy - (bmp.height / Pix.RES) / 2f + i * sh
                c.save()
                if (f.faceLeft) c.scale(-1f, 1f, f.x, cy)
                c.translate((if (i % 2 == 0) 1f else -1f) * kk * 70f, -kk * kk * 50f)
                c.clipRect(f.x - (bmp.width / Pix.RES), top, f.x + (bmp.width / Pix.RES), top + sh + 0.5f)
                drawBmp(c, bmp, f.x, cy, 1f + 0.2f * kk, 1f, corpseP)
                c.restore()
            }
        }
    }

    private fun drawCine(c: Canvas, cn: Cine) {
        val t = cn.t
        val d = ENEMIES[cn.fin.type]
        val post = t >= FIN_A
        p.style = Paint.Style.FILL
        p.color = Color.argb(if (post) 150 else 70, 0, 0, 0)
        c.drawRect(0f, 0f, 1280f, 720f, p)
        // letterbox bars slide in
        val bar = 70f * min(1f, t / 0.5f)
        p.color = Color.BLACK
        c.drawRect(0f, 0f, 1280f, bar, p)
        c.drawRect(0f, 720f - bar, 1280f, 720f, p)
        if (t in 1.5f..2.2f) {
            p.color = Color.argb(((1f - (t - 1.5f) / 0.7f) * 255).toInt().coerceIn(0, 255), 255, 255, 255)
            c.drawRect(0f, 0f, 1280f, 720f, p)
        }
        if (t in 0.4f..2.5f) {
            val s = 1f + 2f * max(0f, 1f - (t - 0.4f) / 0.25f)
            val a = min(1f, (2.5f - t) * 3f).coerceIn(0f, 1f)
            c.save()
            c.scale(s, s, 640f, 230f)
            txt(c, Lang.s("ui.finisher"), 640f, 250f, 100f, Color.argb((a * 255).toInt(), 255, 216, 74), Paint.Align.CENTER)
            c.restore()
            txt(c, Lang.f("ui.defeated", Lang.enemyName(ENEMIES.indexOf(d)).uppercase()), 640f, 300f, 34f, Color.argb((a * 255).toInt(), 255, 255, 255), Paint.Align.CENTER)
        }
        if (post) {
            if (cn.lineIdx < cn.lines.size) {
                val ln = cn.lines[cn.lineIdx]
                drawDialogue(c, ln, (cn.lineT * 42f).toInt(), 480f)
            } else drawChapterCard(c, cn)
        }
        button(c, 1100f, 84f, 160f, 46f, Lang.s("ui.skip"), col(0xFF5A4A6A), true, 22) { endCine() }
    }

    /** The closing card of a chapter: like the end of an episode, with a teaser for the next one. */
    private fun drawChapterCard(c: Canvas, cn: Cine) {
        val ct = cn.lineT
        val wd = ((cn.level - 1) / 10).coerceIn(0, 9)
        p.style = Paint.Style.FILL
        p.color = Color.argb(225, 4, 2, 12)
        c.drawRect(0f, 0f, 1280f, 720f, p)
        val a1 = min(1f, ct / 0.6f)
        val a2 = ((ct - 0.5f) / 0.6f).coerceIn(0f, 1f)
        val a3 = ((ct - 1.2f) / 0.6f).coerceIn(0f, 1f)
        txt(c, Lang.f("ui.chapter_complete", wd + 1), 640f, 170f, 34f, Color.argb((a1 * 255).toInt(), 255, 216, 74), Paint.Align.CENTER)
        txt(c, Lang.storyTitle(wd), 640f, 250f, 62f, Color.argb((a1 * 255).toInt(), 255, 255, 255), Paint.Align.CENTER)
        for (i in 0 until 10) {
            val k = ((ct - 0.4f - i * 0.05f) * 4f).coerceIn(0f, 1f)
            drawStar(c, 640f - 4.5f * 54f + i * 54f, 320f, 20f * k, if (i <= wd) col(0xFFFFD84A) else col(0xFF2A2440))
        }
        txt(c, Lang.f("ui.sigil", wd + 1), 640f, 372f, 22f, Color.argb((a2 * 255).toInt(), 200, 180, 255), Paint.Align.CENTER, false)
        val parts = Story.TEASERS[wd].split("\n")
        txt(c, parts[0], 640f, 470f, 30f, Color.argb((a3 * 255).toInt(), 255, 216, 74), Paint.Align.CENTER)
        if (parts.size > 1) txt(c, parts[1], 640f, 510f, 22f, Color.argb((a3 * 255).toInt(), 255, 255, 255), Paint.Align.CENTER, false)
        if (ct > 1.8f) {
            val b = 0.5f + 0.5f * sin(gt * 5f)
            txt(c, Lang.s("ui.tap_to_continue"), 640f, 640f, 22f, Color.argb((b * 220).toInt(), 255, 255, 255), Paint.Align.CENTER, false)
        }
    }


    // ================================================================= Mira enemy debut briefing
    // One briefing "chain" = every entry waiting in the queue. The camera dives into the blue portal ONCE,
    // Mira pops out and flies to the commander, then every entry in the chain is spoken without re-zooming.
    // After the last tap the camera pulls back out and Mira flies home.
    private var dbt: DebutEntry? = null
    private var dbtT = 0f      // seconds since the current entry's text started
    private var dbPhase = 0    // 0 idle, 1 intro (portal + flight), 2 talking, 3 outro
    private var dbPT = 0f      // seconds inside the current phase

    private val DBT_ZOOM_IN = 0.85f   // camera dives to the blue portal
    private val DBT_EMERGE = 0.5f     // Mira appears from it
    private val DBT_FLY = 1.25f       // she flies to the commander, camera follows
    private val DBT_INTRO = DBT_ZOOM_IN + DBT_EMERGE + DBT_FLY
    private val DBT_OUT = 0.9f
    private val DBT_Z = 1.9f

    // camera + Mira state, recomputed every frame by debutCompute
    private var dbFx = 640f; private var dbFy = 360f; private var dbZ = 1f
    private var dbSx = 640f; private var dbSy = 360f; private var dbS = 0f
    private var dbMx = 0f; private var dbMy = 0f; private var dbMsc = 0f
    private var dbMoving = false
    private var dbSpawn = 0f
    private val dbTrail = ArrayList<FloatArray>() // x, y, life, size

    private fun smooth(k: Float): Float { val x = k.coerceIn(0f, 1f); return x * x * (3f - 2f * x) }
    private fun lerp(a: Float, b: Float, k: Float) = a + (b - a) * k

    /** The blue (exit) portal of the first road, where Mira arrives. */
    private fun debutPortal(w: World): Pair<Float, Float> {
        val pth = w.level.paths[0]
        val l = pth.wp.size - 1
        return Pair(pth.px[l].coerceIn(24f, 1000f), pth.py[l].coerceIn(MAP_Y + 24f, MAP_Y + 552f))
    }

    private fun debutCompute(w: World) {
        val (px, py) = debutPortal(w)
        val ex = w.cmd.x + 54f
        val ey = w.cmd.y - 42f
        val hx = (w.cmd.x + ex) / 2f
        val hy = (w.cmd.y + ey) / 2f
        var fx = 640f; var fy = 360f; var z = 1f; var s = 0f
        var mx = ex; var my = ey; var ms = 0f
        dbMoving = false
        when (dbPhase) {
            1 -> {
                val t = dbPT
                if (t < DBT_ZOOM_IN) {
                    val k = smooth(t / DBT_ZOOM_IN)
                    fx = lerp(640f, px, k); fy = lerp(360f, py, k); z = lerp(1f, DBT_Z, k); s = k
                    mx = px; my = py
                } else if (t < DBT_ZOOM_IN + DBT_EMERGE) {
                    val k = (t - DBT_ZOOM_IN) / DBT_EMERGE
                    fx = px; fy = py; z = DBT_Z + 0.1f * sin(k * PI.toFloat()); s = 1f
                    mx = px; my = py; ms = smooth(k)
                } else {
                    val u = smooth((t - DBT_ZOOM_IN - DBT_EMERGE) / DBT_FLY)
                    mx = lerp(px, ex, u)
                    my = lerp(py, ey, u) - sin(u * PI.toFloat()) * 70f
                    ms = 1f; z = DBT_Z; s = 1f
                    val b = u * u * u
                    fx = lerp(mx, hx, b); fy = lerp(my, hy, b)
                    dbMoving = u < 0.97f
                }
            }
            2 -> { fx = hx; fy = hy; z = DBT_Z; s = 1f; ms = 1f }
            3 -> {
                val k = smooth(dbPT / DBT_OUT)
                fx = lerp(hx, 640f, k); fy = lerp(hy, 360f, k); z = lerp(DBT_Z, 1f, k); s = 1f - k
                mx = lerp(ex, px, k); my = lerp(ey, py, k) - sin(k * PI.toFloat()) * 50f
                ms = 1f - smooth((dbPT / DBT_OUT - 0.55f) / 0.45f)
                dbMoving = true
            }
        }
        dbS = s
        dbSx = lerp(640f, 500f, s); dbSy = lerp(360f, 310f, s)
        // keep the left / top edge of the zoomed view on the playfield
        dbFx = fx.coerceIn(dbSx / z, 1280f - (1280f - dbSx) / z)
        dbFy = max(fy, dbSy / z)
        dbZ = z
        dbMx = mx; dbMy = my; dbMsc = ms
    }

    private fun updateDebut(w: World, dt: Float) {
        dbPT += dt
        when (dbPhase) {
            1 -> if (dbPT >= DBT_INTRO) { dbPhase = 2; dbPT = 0f; dbtT = 0f }
            2 -> dbtT += dt
            3 -> if (dbPT >= DBT_OUT) { dbt = null; dbPhase = 0; dbPT = 0f; dbtT = 0f; dbTrail.clear() }
        }
        // pixel trail behind Mira
        val rate = if (dbMoving) 0.025f else 0.12f
        dbSpawn += dt
        if (dbMsc > 0.2f && dbSpawn >= rate) {
            dbSpawn = 0f
            val sz = if (dbMoving) 5f else 3f
            dbTrail.add(floatArrayOf(dbMx + (rnd.nextFloat() - 0.5f) * 16f, dbMy + 12f + (rnd.nextFloat() - 0.5f) * 10f, 0.6f, sz))
        }
        var i = 0
        while (i < dbTrail.size) {
            val t = dbTrail[i]
            t[2] -= dt; t[1] += dt * 14f
            if (t[2] <= 0f) dbTrail.removeAt(i) else i++
        }
    }

    private fun debutTap() {
        val e = dbt ?: return
        val w = world ?: return
        when (dbPhase) {
            1 -> { dbPT = DBT_INTRO; return }   // skip straight to the talking
            2 -> {
                val typed = (dbtT * 42f).toInt()
                if (typed < e.text.length) { dbtT = 999f; return }
                SoundBank.play("click", 60, 0.5f)
                if (w.debutQ.isNotEmpty()) {
                    // next line of the same chain: same camera, Mira stays where she is
                    dbt = w.debutQ.removeAt(0)
                    dbtT = 0f
                } else {
                    dbPhase = 3
                    dbPT = 0f
                }
            }
            else -> return
        }
    }

    /** Mira, drawn inside the world: portal glow, trail, a blocky ground shadow and the pixel sprite. */
    private fun drawMiraWorld(c: Canvas, w: World) {
        if (dbPhase == 0) return
        val (px, py) = debutPortal(w)
        p.style = Paint.Style.FILL
        // the blue portal flares while the camera dives in and Mira steps out
        if (dbPhase == 1 && dbPT < DBT_ZOOM_IN + DBT_EMERGE + 0.5f) {
            val t = dbPT
            val pulse = 1f + 0.1f * sin(gt * 14f)
            val glow = if (t < DBT_ZOOM_IN) smooth(t / DBT_ZOOM_IN) else 1f - smooth((t - DBT_ZOOM_IN - DBT_EMERGE) / 0.5f)
            p.color = Color.argb((90 * glow).toInt(), 76, 224, 255); c.drawCircle(px, py, 46f * pulse, p)
            p.color = Color.argb((120 * glow).toInt(), 190, 250, 255); c.drawCircle(px, py, 26f * pulse, p)
            if (t >= DBT_ZOOM_IN) {
                val k = ((t - DBT_ZOOM_IN) / (DBT_EMERGE + 0.4f)).coerceIn(0f, 1f)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 4f
                p.color = Color.argb(((1f - k) * 220).toInt(), 108, 255, 220)
                c.drawCircle(px, py, 24f + k * 90f, p)
                p.style = Paint.Style.FILL
            }
        }
        // trail
        for (t in dbTrail) {
            val a = (t[2] / 0.6f).coerceIn(0f, 1f)
            p.color = Color.argb((a * 200).toInt(), 108, 255, 220)
            val h = t[3] * (0.5f + 0.5f * a) / 2f
            c.drawRect(t[0] - h, t[1] - h, t[0] + h, t[1] + h, p)
        }
        if (dbMsc <= 0.01f) return
        val talking = dbPhase == 2 && ((dbtT * 42f).toInt() < (dbt?.text?.length ?: 0))
        val bob = sin(gt * (if (talking) 9f else 4f)) * (if (talking) 4f else 3f)
        val mx = dbMx
        val my = dbMy + bob
        val sc = dbMsc
        // blocky shadow on the ground, like the commander's
        if (dbPhase != 1 || dbMsc >= 1f) {
            p.color = Color.argb((70 * sc).toInt(), 0, 0, 0)
            val gy = my + 40f
            c.drawRect(mx - 12f * sc, gy, mx + 12f * sc, gy + 5f, p)
            c.drawRect(mx - 7f * sc, gy - 3f, mx + 7f * sc, gy + 8f, p)
        }
        // soft stepped glow (square-ish, pixel style)
        val pulse = 1f + 0.06f * sin(gt * 4f)
        p.color = Color.argb((38 * sc).toInt(), 108, 255, 220); c.drawCircle(mx, my, 40f * sc * pulse, p)
        p.color = Color.argb((60 * sc).toInt(), 108, 255, 220); c.drawCircle(mx, my, 28f * sc * pulse, p)
        val fr = (gt * 6f).toInt() and 1
        drawBmp(c, NpcSprites.mira(fr), mx, my, sc, sc, bmpP)
    }

    private fun drawDebut(c: Canvas, w: World) {
        val e = dbt ?: return
        if (dbPhase != 2) return
        // enemy card
        val idx = e.type
        if (idx >= 0 && e.tag < 3) {
            val d = ENEMIES[idx]
            val tag = when (e.tag) { 2 -> "BOSS"; 1 -> "ELITE"; else -> "NEW" }
            panel(c, 880f, 150f, 300f, 270f, col(0xFF1A1230))
            val fr = if (Sprites.animated(d.shape)) (gt * 4f).toInt() % Sprites.frameCount(d.shape) else 0
            val bmp = Sprites.enemy(idx, fr)
            val f = 130f / max((bmp.width / Pix.RES), (bmp.height / Pix.RES))
            drawBmp(c, bmp, 1030f, 270f, f, f, bmpP)
            txt(c, tag, 1030f, 190f, 20f, if (e.tag == 0) col(0xFF6CFFDC) else col(0xFFFFD84A), Paint.Align.CENTER)
            txt(c, Lang.enemyName(idx), 1030f, 405f, 26f, d.color, Paint.Align.CENTER)
        }
        val typed = (dbtT * 42f).toInt()
        drawDialogue(c, StoryLine(Story.MIRA, e.text), typed, 500f)
    }

    // ================================================================= radio chatter + achievement banner
    private fun drawRadio(c: Canvas, w: World) {
        if (w.radioT <= 0f || w.radioText.isEmpty() || cine != null) return
        val a = min(1f, min(w.radioT * 2f, (5.5f - w.radioT) * 3f)).coerceIn(0f, 1f)
        val ia = (a * 255).toInt()
        p.style = Paint.Style.FILL
        p.color = Color.argb((a * 190).toInt(), 14, 10, 30)
        rect.set(150f, 84f, 1000f, 134f)
        c.drawRoundRect(rect, 12f, 12f, p)
        p.color = Color.argb(ia, 108, 255, 220)
        c.drawCircle(178f, 109f, 9f + 2f * sin(gt * 6f), p)
        txt(c, Lang.s("story.1"), 202f, 104f, 14f, Color.argb(ia, 108, 255, 220), Paint.Align.LEFT, false)
        txt(c, w.radioText, 202f, 126f, 18f, Color.argb(ia, 255, 255, 255), Paint.Align.LEFT, false)
    }

    private fun drawAchBanner(c: Canvas) {
        if (achT <= 0f) return
        val a = min(1f, min(achT * 2f, (3.2f - achT) * 4f)).coerceIn(0f, 1f)
        val ia = (a * 255).toInt()
        val slide = (1f - a) * -30f
        p.style = Paint.Style.FILL
        p.color = Color.argb((a * 235).toInt(), 36, 26, 64)
        rect.set(340f, 84f + slide, 940f, 140f + slide)
        c.drawRoundRect(rect, 14f, 14f, p)
        p.style = Paint.Style.STROKE
        p.strokeWidth = 3f
        p.color = Color.argb(ia, 255, 216, 74)
        c.drawRoundRect(rect, 14f, 14f, p)
        p.style = Paint.Style.FILL
        drawStar(c, 378f, 112f + slide, 18f, Color.argb(ia, 255, 216, 74))
        txt(c, achS, 410f, 120f + slide, 22f, Color.argb(ia, 255, 255, 255), Paint.Align.LEFT, false)
    }
}
