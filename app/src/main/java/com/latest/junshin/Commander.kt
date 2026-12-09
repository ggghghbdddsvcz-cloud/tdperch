package com.latest.junshin

import android.graphics.Color
import kotlin.math.hypot
import kotlin.math.max

/**
 * [mag] = rounds per magazine (one "pull" = one round, so a shotgun shell fires all its pellets), [reload] = seconds.
 * Reload applies to the Commander ONLY - towers never reload.
 * Sustained DPS = dmg * pellets * mag / (mag / rate + reload).
 * Upgrade order: Pistol 25 < Shotgun 53 < SMG 46 < Rocket 90 + splash < AR 106 < Minigun 177 (sustained DPS;
 * pellets spread at range so Shotgun plays weaker than paper - hence the early slot).
 */
class GunDef(val name: String, val dmg: Float, val rate: Float, val range: Float, val pellets: Int, val splash: Float, val cost: Int, val color: Int, val mag: Int, val reload: Float) {
    /** Damage per second including reload time (single target, no splash, before level scaling). */
    val sustained: Float get() = dmg * pellets * mag / (mag / rate + reload)
}

val GUNS = listOf(
    GunDef("Pistol", 14f, 2.2f, 170f, 1, 0f, 0, Color.rgb(255, 224, 102), 12, 1.2f),
    GunDef("Shotgun", 11f, 1.4f, 135f, 5, 0f, 100, Color.rgb(255, 120, 90), 6, 2.0f),
    GunDef("SMG", 9f, 7f, 175f, 1, 0f, 200, Color.rgb(255, 170, 80), 30, 1.6f),
    GunDef("Rocket Launcher", 150f, 1.1f, 200f, 1, 70f, 350, Color.rgb(255, 150, 40), 4, 3.0f),
    GunDef("Assault Rifle", 24f, 6f, 230f, 1, 0f, 550, Color.rgb(140, 230, 255), 30, 1.8f),
    GunDef("Minigun", 20f, 14f, 210f, 1, 0f, 850, Color.rgb(255, 90, 200), 60, 2.5f)
)

class MageDef(val name: String, val dmg: Float, val radius: Float, val channel: Float, val range: Float, val cost: Int)

val MAGES = listOf(
    MageDef("Apprentice Wand", 36f, 60f, 2.2f, 200f, 0),
    MageDef("Oak Staff", 66f, 68f, 1.9f, 210f, 220),
    MageDef("Crystal Staff", 95f, 76f, 1.65f, 225f, 400),
    MageDef("Arcane Scepter", 160f, 84f, 1.4f, 240f, 700),
    MageDef("Elder Staff", 260f, 92f, 1.2f, 255f, 1100),
    MageDef("Archmage Orb", 400f, 105f, 1.0f, 270f, 1700)
)
val ELEM_NAMES = arrayOf("Frost", "Venom", "Flame")
val ELEM_COLORS = intArrayOf(Color.rgb(130, 220, 255), Color.rgb(130, 220, 60), Color.rgb(255, 130, 40))

class MagicBall(var x: Float, var y: Float, val tgt: Enemy, var tx: Float, var ty: Float, val elem: Int, val dmg: Float, val radius: Float)

/** Thrown knife: single-target, spins in flight, fizzles if the target dies first. */
class Knife(var x: Float, var y: Float, val tgt: Enemy, var tx: Float, var ty: Float, val dmg: Float, val color: Int, var spin: Float)

/**
 * Assassin: single-target executioner. Strikes whatever his priority picks inside [ASSASSIN_RANGE] (he walks like the
 * other commanders), and every [ASSASSIN_DASH_CD]s he can Execute: a dash to any enemy on the map (no leash),
 * chipping and briefly slowing everything on the line, opening on an un-bled high-value target with a heavy hit
 * plus a short bleed. No AoE at all, so packs are his weakness.
 */
class AssassinDef(val name: String, val dmg: Float, val rate: Float, val cost: Int, val color: Int)

val ASSASSINS = listOf(
    AssassinDef("Rusty Dagger", 10f, 2.5f, 0, Color.rgb(200, 200, 215)),
    AssassinDef("Steel Dirk", 17f, 2.5f, 200, Color.rgb(170, 220, 255)),
    AssassinDef("Shadow Fang", 26f, 2.5f, 350, Color.rgb(190, 150, 255)),
    AssassinDef("Viper Blade", 37f, 2.5f, 600, Color.rgb(130, 230, 90)),
    AssassinDef("Night Edge", 52f, 2.5f, 900, Color.rgb(255, 120, 190)),
    AssassinDef("Soul Reaper", 72f, 2.5f, 1400, Color.rgb(255, 70, 70))
)
const val ASSASSIN_RANGE = 206f // walk-and-strike range
const val ASSASSIN_DASH_CD = 7f
const val ASSASSIN_DASH_TIME = 0.16f // seconds the dash takes
const val ASSASSIN_OPEN_MUL = 5f // opener = 5 strikes in one hit
const val ASSASSIN_LUNGE_MUL = 2f // dash onto an ordinary target
const val ASSASSIN_PATH_MUL = 0.6f // chip on everything the dash passes through
const val ASSASSIN_PATH_SLOW = 0.35f
const val ASSASSIN_PATH_SLOW_T = 1.2f
const val ASSASSIN_BLEED_FRAC = 0.4f // bleed total = 40% of the opening hit
const val ASSASSIN_BLEED_T = 3f

/** Channel speed multiplier while the mage is walking (-30%). */
const val MAGE_WALK_CHANNEL = 0.7f

val PRIO_NAMES = arrayOf("Closest", "First", "Strongest", "Weakest", "Air first")

/** Player-controlled hero: tap him, then tap the map to walk there. Auto-attacks enemies in range. */
class Commander(private val w: World) {
    val mage = Save.cmdChoice == 1 && Save.mageOwned
    val assassin = Save.cmdChoice == 2 && Save.assassinOwned
    var x = 0f
    var y = 0f
    var tx = 0f
    var ty = 0f
    var tier = 0
    var aim = 0f
    var moving = false
    var faceLeft = false
    var prio = 0 // 0 closest, 1 first (furthest along road), 2 strongest, 3 weakest, 4 air first
    private var cd = 0f
    var channel = 0f // mage: mana channelled so far (seconds)
    var elem = 0 // mage: element of the ball being channelled (chosen by pickElement)
    var ammo = GUNS[0].mag // soldier: rounds left in the magazine
    var reloadT = 0f // soldier: seconds of reload left (0 = not reloading)
    private var idleT = 0f // soldier: seconds without a target (triggers a tactical reload)
    private var mageTgt: Enemy? = null // mage: target the current channel is locked onto
    // ---- assassin
    var ax = 0f // where he was last posted (he walks back here after a dash)
    var ay = 0f
    var dashCd = 0f // seconds until Execute is ready
    var dashT = 0f // > 0 while gliding
    private var dsx = 0f
    private var dsy = 0f
    private var dex = 0f
    private var dey = 0f
    private var dTgt: Enemy? = null
    private var dOpen = false
    val balls = ArrayList<MagicBall>()
    val knives = ArrayList<Knife>()
    val speed = 190f

    val gun: GunDef get() = GUNS[tier]
    val mdef: MageDef get() = MAGES[tier]
    val adef: AssassinDef get() = ASSASSINS[tier]
    val tierCount: Int get() = if (mage) MAGES.size else if (assassin) ASSASSINS.size else GUNS.size
    val range: Float get() = if (mage) mdef.range else if (assassin) ASSASSIN_RANGE else gun.range
    fun tierName(i: Int) = if (mage) Lang.cmdStaff(i) else if (assassin) Lang.cmdBlade(i) else Lang.cmdGun(i)
    fun tierColor(i: Int) = if (mage) ELEM_COLORS[i % 3] else if (assassin) ASSASSINS[i].color else GUNS[i].color
    private fun tierCost(i: Int) = if (mage) MAGES[i].cost else if (assassin) ASSASSINS[i].cost else GUNS[i].cost

    init {
        var best: IntArray? = null
        var bd = 1e9f
        for (gx in 0 until GW) for (gy in 0 until GH) {
            if (w.level.pathCell[gx][gy] || w.level.blocked[gx][gy]) continue
            val d = hypot(gx - GW / 2f, gy - GH / 2f)
            if (d < bd) { bd = d; best = intArrayOf(gx, gy) }
        }
        val b = best ?: intArrayOf(GW / 2, GH / 2)
        x = MAP_X + b[0] * TS + TS / 2f; y = MAP_Y + b[1] * TS + TS / 2f
        tx = x; ty = y
        ax = x; ay = y
    }

    fun cyclePrio() { prio = (prio + 1) % PRIO_NAMES.size }

    fun upgradeCost(): Int = if (tier + 1 < tierCount) tierCost(tier + 1) else -1

    fun upgrade(): Boolean {
        val c = upgradeCost()
        if (c < 0 || w.gold < c) return false
        w.gold -= c
        tier++
        if (!mage && !assassin) { ammo = GUNS[tier].mag; reloadT = 0f } // a fresh gun comes fully loaded
        w.popText(x, y - 40f, tierName(tier), tierColor(tier), 22f)
        w.burst(x, y, tierColor(tier), 14)
        SoundBank.play("coin", 100, 0.8f)
        return true
    }

    fun moveTo(px: Float, py: Float) { tx = px; ty = py; ax = px; ay = py; moving = true }

    private fun findTarget(range: Float): Enemy? {
        var tgt: Enemy? = null
        var bv = -1e9f
        for (e in w.enemies) {
            if (!e.alive || e.phased) continue
            if ((e.def.flags and F_STEALTH) != 0 && e.revealT <= 0f) continue
            val d = hypot(e.x - x, e.y - y)
            if (d > range) continue
            val v = when (prio) {
                1 -> e.dist
                2 -> e.hp
                3 -> -e.hp
                4 -> (if (e.def.flying) 100000f else 0f) - d
                else -> -d
            }
            if (v > bv) { bv = v; tgt = e }
        }
        return tgt
    }

    fun update(dt: Float) {
        if (moving && dashT <= 0f) {
            val dx = tx - x
            val dy = ty - y
            val d = hypot(dx, dy)
            val s = speed * dt
            if (kotlin.math.abs(dx) > 2f) faceLeft = dx < 0f
            if (d <= s) { x = tx; y = ty; moving = false } else { x += dx / d * s; y += dy / d * s }
        }
        val dmgMul = 1f + w.level.id * 0.06f
        if (mage) { updateMage(dt, dmgMul); return }
        if (assassin) { updateAssassin(dt, dmgMul); return }
        cd -= dt
        val g = gun
        // reload runs whether or not there is a target (towers are NOT affected by any of this)
        if (reloadT > 0f) {
            reloadT -= dt
            if (reloadT <= 0f) { reloadT = 0f; ammo = g.mag }
        }
        val t = findTarget(g.range)
        if (t == null) {
            // quiet moment: top the magazine up so the next wave does not start half empty
            idleT += dt
            if (idleT > 1f && reloadT <= 0f && ammo < g.mag) reloadT = g.reload
            return
        }
        idleT = 0f
        aim = kotlin.math.atan2(t.y - y, t.x - x)
        faceLeft = t.x < x
        if (cd > 0f || reloadT > 0f) return
        if (ammo <= 0) { reloadT = g.reload; return }
        cd = 1f / g.rate
        ammo--
        if (ammo <= 0) reloadT = g.reload
        val mx = x + kotlin.math.cos(aim) * 16f
        val my = y + kotlin.math.sin(aim) * 16f
        if (g.splash > 0f) {
            val ex = t.x
            val ey = t.y
            for (e in w.enemies.toList()) {
                if (!e.alive) continue
                val d = hypot(e.x - ex, e.y - ey)
                if (d <= g.splash + 10f) w.damage(e, g.dmg * dmgMul * (1f - 0.5f * (d / (g.splash + 10f))))
            }
            w.rings.add(Ring(ex, ey, g.splash, 0.35f, 0.35f, g.color))
            w.burst(ex, ey, g.color, 12)
            SoundBank.play("boom", 130, 0.7f)
        } else {
            for (i in 0 until g.pellets) {
                val tg = if (i == 0 || !t.alive) t else (w.enemies.firstOrNull { it.alive && hypot(it.x - x, it.y - y) <= g.range } ?: t)
                if (tg.alive) w.damage(tg, g.dmg * dmgMul)
                val jx = if (g.pellets > 1) (i - g.pellets / 2) * 5f else 0f
                w.beams.add(Beam(mx, my, tg.x + jx, tg.y, 0.08f, 0.08f, g.color, 2f, false, i))
            }
            SoundBank.play("shoot", 40, 0.35f)
        }
    }

    // ---------------------------------------------------------------- assassin
    private fun hidden(e: Enemy) = (e.def.flags and F_STEALTH) != 0 && e.revealT <= 0f

    /** > 0 for the high-value, not-yet-bleeding targets he opens on: near-exit leakers, Jammers, Medics, Hexers. */
    private fun openerValue(e: Enemy): Float {
        if (e.bleedT > 0f) return 0f // non-stacking: wait for the bleed to end (or be cleansed)
        val total = w.level.paths[e.path].total
        val prog = if (total > 0f) e.dist / total else 0f
        return when {
            prog > 0.85f -> 3f + prog // about to leak
            (e.def.flags and F_JAM) != 0 -> 2.5f
            e.def.name == "Medic" -> 2.4f
            e.def.name == "Hexer" -> 2.3f
            else -> 0f
        }
    }

    private fun updateAssassin(dt: Float, dmgMul: Float) {
        val a = adef
        // knives in flight keep travelling (and homing a live target) even mid-dash
        var i = 0
        while (i < knives.size) {
            val k = knives[i]
            if (k.tgt.alive) { k.tx = k.tgt.x; k.ty = k.tgt.y }
            k.spin += dt * 18f
            val dx = k.tx - k.x
            val dy = k.ty - k.y
            val d = hypot(dx, dy)
            val s = 520f * dt
            if (d <= s) {
                if (k.tgt.alive) {
                    w.damage(k.tgt, k.dmg)
                    w.burst(k.tx, k.ty, k.color, 6)
                    SoundBank.play("hit", 90, 0.4f)
                } else w.burst(k.tx, k.ty, k.color, 3)
                knives.removeAt(i); continue
            }
            k.x += dx / d * s; k.y += dy / d * s
            if (((w.time * 40f).toInt() and 1) == 0) w.burst(k.x, k.y, k.color, 1)
            i++
        }
        if (dashCd > 0f) dashCd = max(0f, dashCd - dt)
        if (dashT > 0f) { // gliding along the dash line
            dashT -= dt
            val k = 1f - (dashT / ASSASSIN_DASH_TIME).coerceIn(0f, 1f)
            x = dsx + (dex - dsx) * k; y = dsy + (dey - dsy) * k
            if (dashT <= 0f) {
                dashT = 0f; x = dex; y = dey
                val t = dTgt?.takeIf { it.alive } ?: findTarget(ASSASSIN_RANGE)
                if (t != null) execute(t, dOpen, dmgMul)
                dTgt = null
                // back to his post (the leash): he only dashes out, he does not wander off
                if (hypot(x - ax, y - ay) > 24f) { tx = ax; ty = ay; moving = true }
            }
            return
        }
        cd -= dt
        // Execute: global scan, no leash - he can dash to any enemy on the map
        if (dashCd <= 0f) {
            var best: Enemy? = null
            var bs = 0f
            for (e in w.enemies) {
                if (!e.alive || e.phased || hidden(e)) continue
                val v = openerValue(e)
                if (v <= 0f) continue
                val sc = v - hypot(e.x - x, e.y - y) / 2000f
                if (sc > bs) { bs = sc; best = e }
            }
            if (best != null) {
                if (hypot(best.x - x, best.y - y) <= ASSASSIN_RANGE) { // already close: no need to travel
                    dashCd = ASSASSIN_DASH_CD
                    execute(best, true, dmgMul)
                } else startDash(best, true, dmgMul)
                return
            }
            // nothing to open on: if nobody is in reach, lunge at the best far target by his priority
            if (findTarget(ASSASSIN_RANGE) == null) {
                var far: Enemy? = null
                var bv = -1e9f
                for (e in w.enemies) {
                    if (!e.alive || e.phased || hidden(e)) continue
                        val d = hypot(e.x - x, e.y - y)
                    if (d <= ASSASSIN_RANGE) continue
                    val v = when (prio) {
                        1 -> e.dist
                        2 -> e.hp
                        3 -> -e.hp
                        4 -> (if (e.def.flying) 100000f else 0f) - d
                        else -> -d
                    }
                    if (v > bv) { bv = v; far = e }
                }
                if (far != null) { startDash(far, false, dmgMul); return }
            }
        }
        // ordinary work: walk-and-strike inside 206 by his target priority (he can keep moving while he fights)
        val t = findTarget(ASSASSIN_RANGE) ?: return
        aim = kotlin.math.atan2(t.y - y, t.x - x)
        faceLeft = t.x < x
        if (cd > 0f) return
        cd = 1f / a.rate
        knives.add(Knife(x + kotlin.math.cos(aim) * 14f, y + kotlin.math.sin(aim) * 14f, t, t.x, t.y, a.dmg * dmgMul, a.color, aim))
        SoundBank.play("snipe", 60, 0.35f)
    }

    private fun startDash(t: Enemy, opener: Boolean, dmgMul: Float) {
        dashCd = ASSASSIN_DASH_CD
        dsx = x; dsy = y
        val d = hypot(t.x - x, t.y - y)
        val k = if (d > 0f) max(0f, d - 22f) / d else 0f
        dex = x + (t.x - x) * k; dey = y + (t.y - y) * k
        dTgt = t; dOpen = opener; dashT = ASSASSIN_DASH_TIME
        moving = false
        faceLeft = t.x < x
        // chip and briefly slow everything on the line (the target itself is handled on landing)
        val chip = adef.dmg * dmgMul * ASSASSIN_PATH_MUL
        val vx = dex - dsx
        val vy = dey - dsy
        val len2 = vx * vx + vy * vy
        for (e in w.enemies.toList()) {
            if (!e.alive || e === t || e.phased) continue
            val u = if (len2 > 0f) (((e.x - dsx) * vx + (e.y - dsy) * vy) / len2).coerceIn(0f, 1f) else 0f
            if (hypot(e.x - (dsx + vx * u), e.y - (dsy + vy * u)) > 26f) continue
            w.damage(e, chip)
            e.slowAmt = max(e.slowAmt, ASSASSIN_PATH_SLOW)
            e.slowT = max(e.slowT, ASSASSIN_PATH_SLOW_T)
        }
        w.beams.add(Beam(dsx, dsy, dex, dey, 0.25f, 0.25f, adef.color, 5f, false, 1))
        w.burst(dsx, dsy, adef.color, 8)
        SoundBank.play("zap", 100, 0.5f)
    }

    /** The landing blow. Openers hit for 5 strikes and start a short bleed; anything else takes a 2-strike lunge. */
    private fun execute(t: Enemy, opener: Boolean, dmgMul: Float) {
        val strike = adef.dmg * dmgMul
        if (opener && t.bleedT <= 0f) {
            val hit = strike * ASSASSIN_OPEN_MUL
            w.damage(t, hit)
            if (t.alive) { // ~40% of the hit over 3s, never stacks; ticked raw in Game.kt (Toxicology does not apply)
                t.bleed = hit * ASSASSIN_BLEED_FRAC / ASSASSIN_BLEED_T
                t.bleedT = ASSASSIN_BLEED_T
            }
            w.rings.add(Ring(t.x, t.y, 36f, 0.35f, 0.35f, Color.rgb(255, 60, 60)))
            w.burst(t.x, t.y, Color.rgb(255, 60, 60), 14)
        } else {
            w.damage(t, strike * ASSASSIN_LUNGE_MUL)
            w.burst(t.x, t.y, adef.color, 8)
        }
        aim = kotlin.math.atan2(t.y - y, t.x - x)
        w.beams.add(Beam(x, y, t.x, t.y, 0.12f, 0.12f, Color.WHITE, 3f, true, 2))
        SoundBank.play("boom", 130, 0.5f)
    }

    // ---------------------------------------------------------------- mage
    private fun updateMage(dt: Float, dmgMul: Float) {
        val m = mdef
        var i = 0
        while (i < balls.size) {
            val b = balls[i]
            if (b.tgt.alive) { b.tx = b.tgt.x; b.ty = b.tgt.y }
            val dx = b.tx - b.x
            val dy = b.ty - b.y
            val d = hypot(dx, dy)
            val s = 380f * dt
            if (d <= s) { impact(b); balls.removeAt(i); continue }
            b.x += dx / d * s; b.y += dy / d * s
            if (((w.time * 40f).toInt() and 1) == 0) w.burst(b.x, b.y, ELEM_COLORS[b.elem], 1)
            i++
        }
        // She can cast on the move; walking only slows the channel (-30%).
        // Keep the locked target while it is alive and in range, otherwise pick a new one (progress is kept).
        var t = mageTgt
        if (t == null || !t.alive || t.phased || hypot(t.x - x, t.y - y) > m.range) {
            t = findTarget(m.range)
            mageTgt = t
            if (t != null) elem = pickElement(t, m.dmg * dmgMul)
        }
        if (t == null) { channel = max(0f, channel - dt * 1.5f); return }
        aim = kotlin.math.atan2(t.y - y, t.x - x)
        faceLeft = t.x < x
        channel += dt * (if (moving) MAGE_WALK_CHANNEL else 1f)
        if (channel >= m.channel) {
            channel = 0f
            // re-evaluate right before release: the target may have been slowed/poisoned/burned meanwhile
            elem = pickElement(t, m.dmg * dmgMul)
            balls.add(MagicBall(x, y - 20f, t, t.x, t.y, elem, m.dmg * dmgMul, m.radius))
            mageTgt = null
            SoundBank.play("zap", 100, 0.6f)
        }
    }

    /**
     * Smart utility: score frost / venom / flame against this target and cast the best one.
     * Order of importance: hard immunities > what the target is > what it already carries > climate.
     * Ties fall back to the old frost -> venom -> flame order.
     */
    private fun pickElement(t: Enemy, orbDmg: Float): Int {
        val f = t.def.flags
        val s = floatArrayOf(1f, 1f, 1f) // frost, venom, flame
        val cl = w.climate
        val mat = Mutation.matOf(t.type)

        // Immunities only block the EFFECT, never the direct hit, so they scale the base instead of zeroing it:
        //   frost-immune: 0.7x direct lands, slow blocked -> x0.5
        //   burn-immune:  1.0x direct lands, burn blocked -> x0.7
        //   poison-immune: 0.6x direct + anti-heal (cutVenomT) still land -> x0.5
        //   flying: poison never sticks to air (0.6x direct only) -> venom x0.25; frost slow lasts half as long on air -> x0.6
        if ((f and F_FROST_IMM) != 0) s[0] *= 0.5f
        if ((f and F_BURN_IMM) != 0) s[2] *= 0.7f
        if ((f and F_POISON_IMM) != 0) s[1] *= 0.5f
        if (t.def.flying) { s[1] *= 0.25f; s[0] *= 0.6f }

        // what the target is
        if ((f and (F_HEAL or F_REGEN or F_SUMMON or F_BROOD or F_CLEANSE or F_REVIVE)) != 0) s[1] += 1.2f // anti-heal + DoT on healers/summoners
        val fast = t.def.speed >= 70f
        if (fast && t.slowT <= 0f) s[0] += 1.0f // fast and not chilled yet
        val total = w.level.paths[t.path].total
        if (total > 0f && t.dist / total > 0.75f) s[0] += 0.8f // about to leak: buy time
        if (t.maxHp >= 400f && !t.def.flying) s[1] += 0.8f // long poison pays off on tanks
        if ((f and F_FROST_IMM) != 0) s[2] += 1.0f // icy foes melt
        if (orbDmg >= t.hp) s[2] += 1.5f // finisher: flame deals full direct damage
        var near = 0
        for (e in w.enemies) if (e.alive && hypot(e.x - t.x, e.y - t.y) <= mdef.radius + 10f) near++
        if (near >= 3) { s[2] += 0.6f; s[0] += 0.3f } // packs: burn and slow spread over everyone in the blast

        // do not stack what is already running
        if (t.slowT > 0f && t.slowAmt >= 0.45f) s[0] *= 0.3f
        if (t.poisonT > 0f) s[1] *= 0.3f
        if (t.burnT > 0f) s[2] *= 0.3f

        // climate (Mutation.kt)
        when (cl) {
            Mutation.HOT -> { s[0] *= 0.7f; s[2] *= if (mat == Mutation.METAL) 1.5f else if (mat == Mutation.STONE) 1f else 1.15f; if (mat == Mutation.FLESH || mat == Mutation.GEL) s[1] *= 1.25f }
            Mutation.COLD -> { s[0] *= if (mat == Mutation.METAL) 1.4f else 1.2f; s[2] *= 0.75f; s[1] *= 0.8f }
            Mutation.WET -> { s[2] *= 0.6f; s[0] *= 1.1f }
        }

        var best = 0
        for (i in 1..2) if (s[i] > s[best]) best = i
        return best
    }

    private fun impact(b: MagicBall) {
        val col = ELEM_COLORS[b.elem]
        for (e in w.enemies.toList()) {
            if (!e.alive) continue
            if (hypot(e.x - b.tx, e.y - b.ty) > b.radius + 10f) continue
            when (b.elem) {
                0 -> { // frost: damage + strong slow
                    w.damage(e, b.dmg * 0.7f)
                    if ((e.def.flags and F_FROST_IMM) == 0) {
                        var st = 2.5f
                        if (e.def.flying) st *= 0.5f
                        if ((e.def.flags and F_GEL) != 0) st *= 2f
                        e.slowAmt = max(e.slowAmt, 0.45f)
                        e.slowT = max(e.slowT, st)
                    }
                }
                1 -> { // venom: damage + poison over time + anti-heal
                    w.damage(e, b.dmg * 0.6f)
                    e.cutVenomT = max(e.cutVenomT, 4f)
                    if (!e.def.flying && (e.def.flags and F_POISON_IMM) == 0) {
                        e.poison = max(e.poison, b.dmg * 0.3f)
                        e.poisonT = max(e.poisonT, 4f)
                    }
                }
                else -> { // flame: big damage + burn
                    w.damage(e, b.dmg)
                    if ((e.def.flags and F_BURN_IMM) == 0) {
                        e.burn = max(e.burn, b.dmg * 0.35f)
                        e.burnT = max(e.burnT, 3f)
                    }
                }
            }
        }
        w.rings.add(Ring(b.tx, b.ty, b.radius, 0.45f, 0.45f, col))
        w.burst(b.tx, b.ty, col, 16)
        SoundBank.play("boom", 130, 0.6f)
    }
}
