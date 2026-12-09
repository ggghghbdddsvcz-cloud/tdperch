package com.latest.junshin

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

const val ANTI_HEAL = 0.20f // healing received lost per anti-heal debuff (Flamer, Venom)
const val ANTI_HEAL_TIME = 3f

class Enemy(val def: EnemyDef, val type: Int, val path: Int, val hpScale: Float) {
    var dist = 0f
    var x = 0f
    var y = 0f
    val maxHp = def.hp * hpScale
    var hp = maxHp
    var shield = if ((def.flags and F_SHIELD) != 0) maxHp * 0.8f else 0f
    var slowAmt = 0f
    var slowT = 0f
    var glueAmt = 0f // glue slow-phase strength while glueT > glueRoot
    var glueRoot = 0f // root-phase length of the current glue application
    var glueT = 0f // total remaining glue time (slow 1s + root 2s); re-hit restarts
    var burn = 0f
    var burnT = 0f
    var poison = 0f
    var poisonT = 0f
    var bleed = 0f // Assassin bleed (damage/s). Its own field: poison/burn boosts such as Toxicology never touch it
    var bleedT = 0f // non-stacking: a bleeding enemy is not opened on again until this runs out
    // Anti-heal: Flamer and Venom each apply their own -20% healing received (the two stack to -40%,
    // but a repeat hit from the same tower type only refreshes the timer).
    var cutFlameT = 0f
    var cutVenomT = 0f
    // Per-tower-type "already carrying my debuff" timers (Frost, Glue, Flamer, Venom), used by targeting
    // so debuff towers prefer enemies that do not have their own debuff yet. Also set briefly when a shot
    // is fired so two towers of one type do not pile onto the same enemy while the bullet is in flight.
    val ownT = FloatArray(4)
    var flash = 0f
    var anim = (Math.random() * 6.28).toFloat()
    var alive = true
    var healT = 0f
    var summonT = 4f
    var faceLeft = false
    var curSpeed = 0f
    // ---- worlds 8-10 mechanics
    var stunT = 0f // frozen in place (Chronolith)
    var markT = 0f // Hex Totem curse: takes extra damage
    var markAmt = 0f
    var shred = 0f // armor stripped by Shredder
    var shredT = 0f
    var haste = 1f // speed multiplier from War Cry auras (recomputed each frame)
    var auraArmor = 0f // armor from Aegis auras (recomputed each frame)
    var auraSlow = 0f // Chronolith time field (recomputed each frame)
    var grow = 0f // armor gained over time (Hardening)
    var growT = 0f
    var phased = false // phase-shifted: untargetable and immune to direct hits
    var phaseT = 2f + (Math.random() * 2.0).toFloat()
    var blinkT = 3f + (Math.random() * 2.0).toFloat()
    var jamT = 3f + (Math.random() * 3.0).toFloat()
    var cleanseT = 2f
    var pulseT = 6f
    var sinceHit = 9f
    var revived = false
    var brood = 0
    var revealT = 0f // revealed to every tower by a Beacon
    var spotT = 0f // Beacon "Far Sight": spotted enemies take extra damage
    var pulled = 0f // total distance dragged back by Gravity Wells (capped so nothing is stalled forever)
}

class Tower(val def: TowerDef, val gx: Int, val gy: Int) {
    val x = MAP_X + gx * TS + TS / 2f
    val y = MAP_Y + gy * TS + TS / 2f
    var lvl = 0
    var pas = -1 // tier-4 passive: -1 none, 0 or 1 chosen at max level
    var tally = 0 // Mint Compound passive: waves survived
    var cd = 0f
    var recoil = 0f
    var atk = 0f // attack animation timer: 1 right after a shot, runs down to 0 (drives the fire frames)
    var invested = 0
    var mode = 0
    var target: Enemy? = null
    var focus = 0f
    var faceLeft = false
    var pop = 0f
    var jamT = 0f // jammed: cannot fire
    var jamImm = 0f // brief immunity after a jam ends, so towers are never locked down permanently
    var drainT = 0f // drained by a Leech: fires slower
    var buffDmg = 0f // Beacon buffs (recomputed each frame)
    var buffRate = 0f
}

class Bullet(var x: Float, var y: Float, val target: Enemy?, var tx: Float, var ty: Float, val speed: Float, val dmg: Float, val tid: Int) {
    var splash = 0f
    var slow = 0f
    var slowT = 0f
    var glue = false // glue trap: slow 1s then root 2s, re-hit restarts
    var dot = 0f
    var dotT = 0f
    var lob = false
    var flak = false // air-burst splash: hits flying instead of ground
    var pas = -1 // firing tower's passive choice
    var pierce = false // ignores armor
    var t = 0f
    var total = 1f
    var sx = x
    var sy = y
    var h = 0f
    var ang = 0f
    var dead = false
}

class Part(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, val maxLife: Float, val size: Float, val color: Int, val grav: Float)
class FText(var x: Float, var y: Float, val s: String, var life: Float, val color: Int, val size: Float)
class Beam(val x1: Float, val y1: Float, val x2: Float, val y2: Float, var life: Float, val maxLife: Float, val color: Int, val width: Float, val jag: Boolean, val seed: Int)
class Ring(val x: Float, val y: Float, val maxR: Float, var life: Float, val maxLife: Float, val color: Int)
class Spawn(val t: Float, val type: Int, val path: Int, val hpScale: Float)

/**
 * A dying mob, kept on screen while its death animation plays.
 * kind: 0 pop, 1 splat (gel), 2 flier spins down, 3 bug flips over, 4 heavy crumble, 5 ghost fade.
 */
class Corpse(val type: Int, val x: Float, val y: Float, val faceLeft: Boolean, val maxT: Float, val kind: Int, val color: Int, val seed: Float) {
    var t = 0f
}

/** Raised when a boss dies; the view plays the finisher cinematic before the world resumes. */
class Fin(val type: Int, val x: Float, val y: Float, val faceLeft: Boolean)

class World(val level: LevelDef) {
    val towers = ArrayList<Tower>()
    val grid = Array(GW) { arrayOfNulls<Tower>(GH) }
    val enemies = ArrayList<Enemy>()
    val bullets = ArrayList<Bullet>()
    val parts = ArrayList<Part>()
    val texts = ArrayList<FText>()
    val beams = ArrayList<Beam>()
    val rings = ArrayList<Ring>()
    val corpses = ArrayList<Corpse>()
    var pendingFin: Fin? = null
    var radioText = ""
    var radioT = 0f
    val cmd = Commander(this)
    val debutQ = ArrayList<DebutEntry>() // Mira briefings waiting to be shown
    private val spawnQ = ArrayList<Spawn>()
    private val rnd = java.util.Random()
    private val tmp = FloatArray(2)

    var time = 0f
    var wave = 0
    var kills = 0
    var result = 0 // 0 playing, 1 victory, 2 defeat
    var shake = 0f
    var bannerT = 0f
    var bannerText = ""
    private var bonusGiven = true

    val startLives = 20 + 2 * Save.metaLv[1]
    var lives = startLives
    var gold = 150 + level.id * 6 + 25 * Save.metaLv[0]

    private val dmgMul = 1f + 0.04f * Save.metaLv[2]
    private val rangeMul = 1f + 0.03f * Save.metaLv[3]
    private val rateMul = 1f + 0.03f * Save.metaLv[4]
    private val goldMul = (1f + 0.05f * Save.metaLv[5]) * (1f + 0.02f * level.id)
    private val costMul = 1f - 0.02f * Save.metaLv[6]
    private val sellRate = 0.6f + 0.03f * Save.metaLv[7]
    private val windLv = Save.metaLv[8]
    private val splashMul = 1f + 0.08f * Save.metaLv[9]
    private val slowMul = 1f + 0.10f * Save.metaLv[10]
    private val toxinMul = 1f + 0.10f * Save.metaLv[11]
    private val chainBonus = Save.metaLv[12] / 2
    private val fortuneMul = 1f + 0.10f * Save.metaLv[13]
    private var windUsed = false

    val totalWaves: Int get() = level.waves.size

    // ------------------------------------------------------------ building
    fun canBuild(gx: Int, gy: Int): Boolean =
        gx in 0 until GW && gy in 0 until GH &&
            !level.pathCell[gx][gy] && !level.blocked[gx][gy] && grid[gx][gy] == null

    fun buildCost(d: TowerDef): Int = max(1, (d.cost * costMul).toInt())

    fun build(id: Int, gx: Int, gy: Int): Boolean {
        val d = TOWERS[id]
        if (!canBuild(gx, gy)) return false
        val cost = buildCost(d)
        if (gold < cost) return false
        gold -= cost
        val t = Tower(d, gx, gy)
        if (id == TW.REAPER) t.mode = 1
        t.invested = cost
        towers.add(t)
        grid[gx][gy] = t
        Quests.add(S.BUILT)
        burst(t.x, t.y, d.color, 10)
        SoundBank.play("click", 60, 0.8f)
        return true
    }

    fun upgradeCost(t: Tower): Int = when {
        t.lvl < 3 -> max(1, (t.def.cost * (0.8f + 0.5f * t.lvl) * costMul).toInt())
        t.lvl == 3 && t.pas < 0 -> passiveCost(t)
        else -> -1
    }

    fun passiveCost(t: Tower): Int = max(100, (t.def.cost * 2.5f * costMul).toInt())

    fun choosePassive(t: Tower, idx: Int): Boolean {
        if (t.lvl != 3 || t.pas >= 0 || (idx != 0 && idx != 1)) return false
        val cost = passiveCost(t)
        if (gold < cost) return false
        gold -= cost
        t.pas = idx
        Quests.add(S.PASSIVES)
        SoundBank.play("click", 60, 0.9f)
        t.pop = 0f
        burst(t.x, t.y, col(0xFFFFD84A), 20)
        rings.add(Ring(t.x, t.y, 70f, 0.5f, 0.5f, col(0xFFFFD84A)))
        popText(t.x, t.y - 40f, Lang.pasName(t.def.id, idx).uppercase(), col(0xFFFFD84A), 22f)
        return true
    }

    fun upgrade(t: Tower): Boolean {
        val cost = upgradeCost(t)
        if (cost < 0 || gold < cost) return false
        gold -= cost
        t.invested += cost
        t.lvl++
        if (t.lvl == 3) Quests.add(S.MAXED)
        SoundBank.play("click", 60, 0.8f)
        t.pop = 0f
        burst(t.x, t.y, col(0xFFFFD84A), 14)
        rings.add(Ring(t.x, t.y, 50f, 0.4f, 0.4f, col(0xFFFFD84A)))
        return true
    }

    fun sellValue(t: Tower): Int = (t.invested * sellRate).toInt()

    fun sell(t: Tower) {
        gold += sellValue(t)
        towers.remove(t)
        grid[t.gx][t.gy] = null
        burst(t.x, t.y, col(0xFFFFD84A), 8)
        SoundBank.play("click", 60, 0.8f)
    }

    // ------------------------------------------------------------ stats
    fun dmgOf(t: Tower): Float {
        var m = 1f + 0.45f * t.lvl
        when (t.def.id) {
            TW.FLAMER -> if (t.pas == 0) m *= 1.6f
            TW.MORTAR -> if (t.pas == 0) m *= 1.3f
            TW.SENTRY -> if (t.pas == 1) m *= 1.25f
            TW.PULSAR -> if (t.pas == 0) m *= 1.5f
            TW.GRAVITY -> if (t.pas == 1) m *= 2.5f
            TW.SHREDDER -> if (t.pas == 0) m *= 1.6f
            TW.REAPER -> if (t.pas == 0) m *= 1f + 0.04f * min(t.tally, 15)
        }
        return t.def.dmg * m * dmgMul * (1f + t.buffDmg)
    }
    fun rangeOf(t: Tower): Float {
        var m = 1f + 0.07f * t.lvl
        if (t.def.id == TW.ARCHER && t.pas == 1) m *= 1.6f
        if (t.def.id == TW.PULSAR && t.pas == 0) m *= 1.2f
        if (t.def.id == TW.BEACON && t.pas == 1) m *= 1.5f
        if (t.def.id == TW.GRAVITY && t.pas == 0) m *= 1.2f
        if (t.def.id == TW.CHRONO && t.pas == 0) m *= 1.25f
        return t.def.range * m * rangeMul
    }
    fun rateOf(t: Tower): Float {
        var m = 1f + 0.15f * t.lvl
        when (t.def.id) {
            TW.SNIPER -> if (t.pas == 1) m *= 1.6f
            TW.GATLING -> if (t.pas == 1) m *= 1.5f
            TW.SENTRY -> if (t.pas == 0) m *= 1.7f
            TW.PULSAR -> if (t.pas == 1) m *= 2f
            TW.GRAVITY -> if (t.pas == 1) m *= 1.4f
            TW.SHREDDER -> if (t.pas == 1) m *= 1.5f
            TW.CHRONO -> if (t.pas == 1) m *= 2f
        }
        return t.def.rate * m * rateMul * (1f + t.buffRate) * (if (t.drainT > 0f) 0.65f else 1f)
    }
    fun splashOf(t: Tower): Float {
        var m = (1f + 0.1f * t.lvl) * splashMul
        when (t.def.id) {
            TW.CANNON -> if (t.pas == 0) m *= 1.8f
            TW.MORTAR -> if (t.pas == 0) m *= 1.6f
            TW.FLAK -> if (t.pas == 0) m *= 1.7f
        }
        return t.def.splash * m
    }
    fun slowOf(t: Tower): Float {
        var s = t.def.slow + 0.08f * t.lvl
        if (t.def.id == TW.GLUE && t.pas == 0) s += 0.15f
        return min(0.9f, s * slowMul)
    }
    fun dotOf(t: Tower): Float {
        var m = (1f + 0.45f * t.lvl) * toxinMul
        if (t.def.id == TW.POISON && t.pas == 0) m *= 2f
        return t.def.dot * m * dmgMul
    }
    /** Armor an enemy currently has: base + auras + hardening - shred. */
    val climate = Mutation.climateOf(level.theme)

    fun armorOf(e: Enemy): Float = max(0f, e.def.armor * Mutation.armorMul(climate, e.type) + e.auraArmor + e.grow - e.shred)

    /** Healing multiplier on [e]: Flamer and Venom anti-heal are -20% each and stack with each other. */
    fun healMul(e: Enemy): Float {
        var m = 1f
        if (e.cutFlameT > 0f) m -= ANTI_HEAL
        if (e.cutVenomT > 0f) m -= ANTI_HEAL
        return m
    }

    /** Index into [Enemy.ownT] for towers that prefer enemies without their own debuff, or -1. */
    private fun debuffSlot(id: Int): Int = when (id) {
        TW.FROST -> 0
        TW.GLUE -> 1
        TW.FLAMER -> 2
        TW.POISON -> 3
        else -> -1
    }

    /** True when [e] should be skipped in favour of a fresh target by this debuff tower. */
    private fun hasOwnDebuff(slot: Int, e: Enemy): Boolean {
        // enemies that can never receive the debuff count as "already affected" so towers do not fixate on them
        if ((slot == 0 || slot == 1) && (e.def.flags and F_FROST_IMM) != 0) return true
        return e.ownT[slot] > 0f
    }

    fun jamTower(t: Tower, dur: Float) {
        if (t.jamImm > 0f) return
        t.jamT = max(t.jamT, dur)
        burst(t.x, t.y - 8f, col(0xFFFFE066), 8)
        rings.add(Ring(t.x, t.y, 34f, 0.3f, 0.3f, col(0xFFFFE066)))
    }

    fun mintGold(t: Tower): Int {
        var m = (18 + 14 * t.lvl).toFloat()
        if (t.pas == 0) m *= 2f
        if (t.pas == 1) m *= 1f + 0.12f * t.tally
        return m.toInt()
    }

    // ------------------------------------------------------------ waves
    fun startWave() {
        if (wave >= level.waves.size || result != 0) return
        if (spawnQ.isNotEmpty() || enemies.isNotEmpty()) gold += 15
        val w = level.waves[wave]
        wave++
        debutQ.addAll(Debut.collect(level.id, w.groups.map { it.type }))
        var t = time + 0.3f
        for (g in w.groups) {
            t += g.delay
            for (i in 0 until g.count) spawnQ.add(Spawn(t + i * g.gap, g.type, g.path, w.hpScale))
            t += g.count * g.gap
        }
        for (tw in towers) {
            if (tw.def.id == TW.MINT) {
                if (tw.pas == 1) tw.tally++
                val m = mintGold(tw)
                gold += m
                popText(tw.x, tw.y - 30f, "+$m", col(0xFFFFE066), 20f)
            }
        }
        bonusGiven = false
        if (wave == 1) {
            val r = Story.radio(level.id)
            val cn = Mutation.NOTES[climate]
            val rr = if (r.isNotEmpty()) r else cn
            if (rr.isNotEmpty()) { radioText = rr; radioT = 5.5f }
        }
        bannerT = 2.2f
        bannerText = if (wave == level.waves.size) Lang.s("ui.final_wave") else Lang.f("wave_num", wave)
        SoundBank.play("wave", 300, 0.9f)
    }

    fun popText(x: Float, y: Float, s: String, color: Int, size: Float) {
        if (texts.size < 50) texts.add(FText(x, y, s, 0.9f, color, size))
    }

    fun burst(x: Float, y: Float, color: Int, n: Int) {
        if (parts.size > 350) return
        for (i in 0 until n) {
            val a = rnd.nextFloat() * 6.2832f
            val s = 40f + rnd.nextFloat() * 110f
            parts.add(Part(x, y, cos(a) * s, sin(a) * s, 0.5f + rnd.nextFloat() * 0.3f, 0.8f, 3f + rnd.nextFloat() * 3f, color, 200f))
        }
    }

    private fun addEnemy(type: Int, path: Int, hpScale: Float, dist: Float): Enemy {
        val e = Enemy(ENEMIES[type], type, path, hpScale)
        e.dist = dist
        val pth = level.paths[path]
        pth.pos(e.dist, tmp)
        e.x = tmp[0]
        e.y = tmp[1]
        enemies.add(e)
        return e
    }

    private fun place(e: Enemy) {
        val pth = level.paths[e.path]
        pth.pos(e.dist, tmp)
        if (tmp[0] < e.x - 0.05f) e.faceLeft = true else if (tmp[0] > e.x + 0.05f) e.faceLeft = false
        e.x = tmp[0]
        e.y = tmp[1]
    }

    // ------------------------------------------------------------ damage
    // Tier-4 passive damage hooks (crits and conditional bonuses).
    private fun passiveDmg(t: Tower, e: Enemy, dmg: Float): Float {
        var d = dmg
        when (t.def.id) {
            TW.ARCHER -> if (t.pas == 0 && rnd.nextFloat() < 0.25f) {
                d *= 3f
                popText(e.x, e.y - 34f, Lang.s("crit"), col(0xFFFFD84A), 20f)
            }
            TW.CANNON -> if (t.pas == 1 && e.def.armor > 0f) d *= 1.75f
            TW.FROST -> if (t.pas == 1 && (e.slowT > 0f || e.glueT > 0f)) d *= 2f
            TW.SNIPER -> if (t.pas == 0 && e.hp < e.maxHp * 0.3f) d *= 2.2f
            TW.GATLING -> if (t.pas == 1 && rnd.nextFloat() < 0.25f) {
                d *= 2f
                popText(e.x, e.y - 34f, Lang.s("crit"), col(0xFFFFD84A), 20f)
            }
            TW.MORTAR -> if (t.pas == 1 && e.def.armor > 0f) d *= 2f
            TW.RAILGUN -> if (t.pas == 0) d *= 1.5f
            TW.FLAK -> if (t.pas == 1 && e.def.flying) d *= 1.6f
        }
        return d
    }

    fun damage(e: Enemy, dmg: Float, pierce: Boolean = false, show: Boolean = true, shieldMult: Float = 1f, dot: Boolean = false) {
        if (!e.alive) return
        if (e.phased && !dot) return // phase-shifted enemies shrug off direct hits
        var d = dmg
        if (e.markT > 0f) d *= 1f + e.markAmt
        if (e.spotT > 0f) d *= 1.15f
        if ((e.def.flags and F_LASTSTAND) != 0 && e.hp < e.maxHp * 0.25f) d *= 0.5f
        e.sinceHit = 0f
        if (!pierce) d = max(d * 0.25f, d - armorOf(e))
        if (show) e.flash = 0.1f
        if (e.shield > 0f) {
            val a = min(e.shield, d * shieldMult)
            e.shield -= a
            d -= a / shieldMult
        }
        e.hp -= d
        if (show && d >= 5f && texts.size < 40) {
            texts.add(FText(e.x + (rnd.nextFloat() - 0.5f) * 16f, e.y - 22f, d.toInt().toString(), 0.6f, col(0xFFFFFFFF), 16f))
        }
        if (e.hp <= 0f) kill(e)
    }

    private fun kill(e: Enemy) {
        if (!e.alive) return
        if ((e.def.flags and F_REVIVE) != 0 && !e.revived) {
            // rebirth: back at 40% health, debuffs purged
            e.revived = true
            e.hp = e.maxHp * 0.4f
            e.slowT = 0f; e.slowAmt = 0f; e.glueT = 0f; e.glueAmt = 0f; e.glueRoot = 0f
            e.burnT = 0f; e.poisonT = 0f; e.bleedT = 0f; e.stunT = 0f; e.markT = 0f; e.shred = 0f; e.shredT = 0f
            e.cutFlameT = 0f; e.cutVenomT = 0f; e.ownT.fill(0f)
            rings.add(Ring(e.x, e.y, 90f, 0.6f, 0.6f, col(0xFFFFB04C)))
            burst(e.x, e.y, col(0xFFFFB04C), 24)
            popText(e.x, e.y - 40f, Lang.s("reborn"), col(0xFFFFB04C), 22f)
            SoundBank.play("wave", 300, 0.6f)
            return
        }
        e.alive = false
        if ((e.def.flags and F_VOLATILE) != 0) {
            // volatile husk: the blast jams nearby towers
            rings.add(Ring(e.x, e.y, 95f, 0.4f, 0.4f, col(0xFFFFB02E)))
            burst(e.x, e.y, col(0xFFFFB02E), 16)
            for (t in towers) if (hypot(t.x - e.x, t.y - e.y) < 95f) jamTower(t, 1.8f)
        }
        kills++
        Quests.add(S.KILLS)
        if (e.def.flying) Quests.add(S.FLYERS)
        if (e.def.scale >= 7) SoundBank.play("bossdie", 300, 1f)
        val g = max(1, (e.def.reward * goldMul).toInt())
        gold += g
        popText(e.x, e.y - 10f, "+$g", col(0xFFFFE066), 16f)
        burst(e.x, e.y, e.def.color, if (e.def.scale >= 7) 40 else 10)
        if (e.def.scale >= 7) {
            shake = 0.6f
            rings.add(Ring(e.x, e.y, 120f, 0.6f, 0.6f, e.def.color))
            if (pendingFin == null) pendingFin = Fin(e.type, e.x, e.y, e.faceLeft)
        } else spawnCorpse(e)
        if ((e.def.flags and F_SPLIT) != 0) {
            addEnemy(7, e.path, e.hpScale, max(0f, e.dist - 8f))
            addEnemy(7, e.path, e.hpScale, max(0f, e.dist - 30f))
        }
    }

    /** Starts the death animation of a regular mob (bosses get the finisher cinematic instead). */
    private fun spawnCorpse(e: Enemy) {
        val d = e.def
        val kind = when {
            d.flying -> 2
            (d.flags and F_GEL) != 0 -> 1
            d.shape == 1 || d.shape == 23 || d.shape == 24 || d.shape == 25 -> 3
            d.scale >= 5 -> 4
            (d.flags and (F_STEALTH or F_PHASE)) != 0 || d.shape == 12 -> 5
            else -> 0
        }
        if (parts.size < 300) {
            // a soul wisp drifts up from every kill
            parts.add(Part(e.x, e.y - 6f, (rnd.nextFloat() - 0.5f) * 24f, -48f, 0.9f, 0.9f, 4f, col(0xFFFFFFFF), -20f))
            if (kind == 4) burst(e.x, e.y, col(0xFF9A8A78), 14)
        }
        if (kind == 4) rings.add(Ring(e.x, e.y + 8f, 54f, 0.4f, 0.4f, col(0xFFB8A890)))
        SoundBank.death(kind)
        if (corpses.size >= 80) return
        val cy = if (d.flying) e.y - 14f else e.y - 4f
        corpses.add(Corpse(e.type, e.x, cy, e.faceLeft, if (kind == 4) 0.85f else 0.55f, kind, d.color, rnd.nextFloat() * 2f - 1f))
    }

    /** Lets effects and death animations keep playing while the simulation is frozen (finisher cinematic). */
    fun fxOnly(dt: Float) {
        if (shake > 0f) shake = max(0f, shake - dt * 2f)
        updateFx(dt)
    }

    private fun explode(x: Float, y: Float, r: Float, dmg: Float, color: Int, ground: Boolean = true, air: Boolean = false) {
        SoundBank.play("boom", 130, 0.8f)
        var i = 0
        while (i < enemies.size) {
            val e = enemies[i]
            i++
            if (!e.alive) continue
            if (e.def.flying && !air) continue
            if (!e.def.flying && !ground) continue
            val d = hypot(e.x - x, e.y - y)
            if (d <= r + 10f) {
                val f = (d / (r + 10f)).coerceIn(0f, 1f)
                damage(e, dmg * (1f - 0.5f * f))
            }
        }
        rings.add(Ring(x, y, r, 0.35f, 0.35f, color))
        burst(x, y, color, 12)
    }

    // ------------------------------------------------------------ update
    fun update(dt: Float) {
        if (shake > 0f) shake = max(0f, shake - dt * 2f)
        if (result != 0) {
            updateFx(dt)
            return
        }
        time += dt
        if (bannerT > 0f) bannerT -= dt
        if (radioT > 0f) radioT -= dt

        var si = 0
        while (si < spawnQ.size) {
            val s = spawnQ[si]
            if (s.t <= time) {
                addEnemy(s.type, s.path, s.hpScale, 0f)
                if (ENEMIES[s.type].scale >= 7) {
                    bannerT = 2.4f
                    bannerText = Lang.enemyName(s.type).uppercase()
                    SoundBank.play("wave", 300, 0.9f)
                }
                spawnQ.removeAt(si)
            } else si++
        }

        updateEnemies(dt)
        updateBuffs(dt)
        updateTowers(dt)
        cmd.update(dt)
        updateBullets(dt)
        updateFx(dt)
        enemies.removeAll { !it.alive }

        if (spawnQ.isEmpty() && enemies.isEmpty() && wave > 0) {
            if (!bonusGiven) {
                bonusGiven = true
                Quests.add(S.WAVES)
                val b = ((15 + level.id / 2 + wave * 2) * fortuneMul).toInt()
                gold += b
                popText(640f, 120f, Lang.f("wave_cleared", b), col(0xFFFFE066), 26f)
                SoundBank.play("coin", 300, 0.8f)
            }
            if (wave >= totalWaves) {
                result = 1
                if (pendingFin == null) SoundBank.play("victory", 1000, 1f) // a boss finisher plays it afterwards
            }
        }
        if (lives <= 0) {
            if (!windUsed && windLv > 0) {
                windUsed = true
                lives = 4 + 4 * windLv
                bannerT = 2.2f
                bannerText = Lang.s("second_wind")
                burst(640f, 360f, col(0xFF6CFFB0), 30)
                popText(640f, 300f, Lang.s("second_wind"), col(0xFF6CFFB0), 34f)
                SoundBank.play("wave", 500, 1f)
            } else {
                lives = 0
                result = 2
                SoundBank.play("defeat", 1000, 1f)
            }
        }
    }

    private fun updateEnemies(dt: Float) {
        // aura pass: War Cry, Aegis and Chronolith fields are recomputed every frame
        for (o in enemies) {
            o.haste = 1f
            o.auraArmor = 0f
            o.auraSlow = 0f
        }
        for (a in enemies) {
            if (!a.alive) continue
            val fl = a.def.flags
            if ((fl and (F_HASTE or F_ARMORAURA)) == 0) continue
            val big = a.def.scale >= 7
            val r = if (big) 170f else 120f
            for (o in enemies) {
                if (!o.alive || hypot(o.x - a.x, o.y - a.y) > r) continue
                if ((fl and F_HASTE) != 0) o.haste = max(o.haste, if (big) 1.2f else 1.3f)
                if ((fl and F_ARMORAURA) != 0) o.auraArmor = max(o.auraArmor, 3f)
            }
        }
        for (t in towers) {
            if (t.def.id != TW.CHRONO || t.jamT > 0f) continue
            val r = rangeOf(t)
            val a = min(0.8f, (0.22f + 0.03f * t.lvl + (if (t.pas == 0) 0.15f else 0f)) * slowMul)
            for (o in enemies) {
                if (o.alive && hypot(o.x - t.x, o.y - t.y) <= r + 10f) o.auraSlow = max(o.auraSlow, a)
            }
        }
        var i = 0
        while (i < enemies.size) {
            val e = enemies[i]
            i++
            if (!e.alive) continue
            val d = e.def
            e.anim += dt
            if (e.flash > 0f) e.flash -= dt
            var spd = d.speed * e.haste
            val fl = d.flags
            val bigE = d.scale >= 7
            spd *= Mutation.speedMul(climate, e.type)
            if ((d.flags and F_ENRAGE) != 0 && e.hp < e.maxHp * 0.5f) spd *= 1.7f
            if ((fl and F_LASTSTAND) != 0 && e.hp < e.maxHp * 0.25f) spd *= 1.25f
            val k = if (d.scale >= 7) 0.5f else 1f
            val enraged = (d.flags and F_ENRAGE) != 0 && e.hp < e.maxHp * 0.5f
            // glue trap: slowed while glueT > glueRoot, then rooted (can't move); re-hit restarts
            if (e.glueT > 0f) {
                e.glueT -= dt
                if (e.glueT <= 0f) {
                    e.glueT = 0f
                    e.glueAmt = 0f
                    e.glueRoot = 0f
                } else if (e.glueT <= e.glueRoot) {
                    spd = 0f
                } else {
                    spd *= (1f - Mutation.slowAmt(climate, e.type, e.glueAmt) * k * (if (enraged) 0.5f else 1f))
                }
            }
            if (e.slowT > 0f) {
                e.slowT -= dt / Mutation.slowDur(climate)
                spd *= (1f - Mutation.slowAmt(climate, e.type, e.slowAmt) * k * (if (enraged) 0.5f else 1f))
                if (e.slowT <= 0f) e.slowAmt = 0f
            }
            if (e.auraSlow > 0f) spd *= (1f - e.auraSlow * k)
            if (e.stunT > 0f) {
                e.stunT -= dt
                spd = 0f
            }
            if (e.poisonT > 0f) {
                e.poisonT -= dt
                damage(e, e.poison * Mutation.poisonMul(climate, e.type) * dt, true, false, 1f, true)
                if (!e.alive) continue
            }
            if (e.burnT > 0f) {
                e.burnT -= dt
                damage(e, e.burn * Mutation.burnMul(climate, e.type) * dt, true, false, 1f, true)
                if (!e.alive) continue
            }
            if (e.bleedT > 0f) {
                e.bleedT -= dt
                damage(e, e.bleed * dt, true, false, 1f, true) // raw: no Toxicology, no climate multiplier
                if (!e.alive) continue
            }
            if (e.cutFlameT > 0f) e.cutFlameT -= dt
            if (e.cutVenomT > 0f) e.cutVenomT -= dt
            for (q in 0 until 4) if (e.ownT[q] > 0f) e.ownT[q] -= dt
            e.curSpeed = spd
            e.dist += spd * dt
            place(e)

            // ---- timers for debuffs and abilities
            e.sinceHit += dt
            if (e.markT > 0f) e.markT -= dt
            if (e.shredT > 0f) {
                e.shredT -= dt
                if (e.shredT <= 0f) e.shred = 0f
            }
            if (e.revealT > 0f) e.revealT -= dt
            if (e.spotT > 0f) e.spotT -= dt
            if ((fl and F_REGEN) != 0 && e.sinceHit > 1.5f && e.hp < e.maxHp) {
                e.hp = min(e.maxHp, e.hp + e.maxHp * (if (bigE) 0.012f else 0.02f) * dt * healMul(e))
            }
            if ((fl and F_ARMORGROW) != 0) {
                e.growT += dt
                if (e.growT >= (if (bigE) 6f else 3f)) {
                    e.growT = 0f
                    e.grow = min(if (bigE) 10f else 8f, e.grow + 1f)
                }
            }
            if ((fl and F_PHASE) != 0) {
                e.phaseT -= dt
                if (e.phaseT <= 0f) {
                    if (e.phased) {
                        e.phased = false
                        e.phaseT = if (bigE) 8f else 3.5f
                    } else {
                        e.phased = true
                        e.phaseT = if (bigE) 1.3f else 1.1f
                        burst(e.x, e.y, d.color, 6)
                    }
                }
            }
            if ((fl and F_BLINK) != 0) {
                e.blinkT -= dt
                if (e.blinkT <= 0f) {
                    e.blinkT = if (bigE) 7f else 4.5f
                    val jump = if (bigE) 130f else 80f
                    if (e.dist + jump < level.paths[e.path].total - 20f) {
                        burst(e.x, e.y, d.color, 8)
                        rings.add(Ring(e.x, e.y, 30f, 0.3f, 0.3f, d.color))
                        e.dist += jump
                        place(e)
                        burst(e.x, e.y, d.color, 8)
                        rings.add(Ring(e.x, e.y, 36f, 0.3f, 0.3f, d.color))
                    }
                }
            }
            if ((fl and F_JAM) != 0) {
                e.jamT -= dt
                if (e.jamT <= 0f) {
                    e.jamT = if (bigE) 7f else 6f
                    val reach = if (bigE) 240f else 170f
                    for (n in 0 until (if (bigE) 3 else 1)) {
                        var best: Tower? = null
                        var bd = reach * reach
                        for (t in towers) {
                            if (t.jamT > 0f || t.jamImm > 0f) continue
                            val dx = t.x - e.x
                            val dy = t.y - e.y
                            val dd = dx * dx + dy * dy
                            if (dd < bd) {
                                bd = dd
                                best = t
                            }
                        }
                        val bt = best ?: break
                        jamTower(bt, 2.2f)
                        beams.add(Beam(e.x, e.y, bt.x, bt.y, 0.3f, 0.3f, col(0xFFFF6A9A), 3f, true, rnd.nextInt(1000)))
                    }
                }
            }
            if ((fl and F_DRAIN) != 0) {
                val reach = if (bigE) 150f else 100f
                for (t in towers) if (hypot(t.x - e.x, t.y - e.y) <= reach) t.drainT = 0.3f
            }
            if ((fl and F_CLEANSE) != 0) {
                e.cleanseT -= dt
                if (e.cleanseT <= 0f) {
                    e.cleanseT = 3f
                    var any = false
                    for (o in enemies) {
                        if (!o.alive || hypot(o.x - e.x, o.y - e.y) > 110f) continue
                        if (o.slowT > 0f || o.glueT > 0f || o.burnT > 0f || o.poisonT > 0f || o.bleedT > 0f || o.cutFlameT > 0f || o.cutVenomT > 0f || o.markT > 0f || o.shred > 0f || o.stunT > 0f) {
                            any = true
                            o.slowT = 0f; o.slowAmt = 0f; o.glueT = 0f; o.glueAmt = 0f; o.glueRoot = 0f
                            o.burnT = 0f; o.poisonT = 0f; o.bleedT = 0f; o.markT = 0f; o.shred = 0f; o.shredT = 0f; o.stunT = 0f
                            o.cutFlameT = 0f; o.cutVenomT = 0f; o.ownT.fill(0f)
                            if (parts.size < 300) parts.add(Part(o.x, o.y - 10f, 0f, -35f, 0.5f, 0.5f, 4f, col(0xFFE8FFF0), 0f))
                        }
                    }
                    if (any) rings.add(Ring(e.x, e.y, 110f, 0.4f, 0.4f, col(0xFFE8FFF0)))
                }
            }
            if ((fl and F_PULSESHIELD) != 0) {
                e.pulseT -= dt
                if (e.pulseT <= 0f) {
                    e.pulseT = 10f
                    for (o in enemies) {
                        if (!o.alive || hypot(o.x - e.x, o.y - e.y) > 170f) continue
                        o.shield = min(o.maxHp * 0.8f, o.shield + o.maxHp * (if (o === e) 0.05f else 0.1f))
                    }
                    rings.add(Ring(e.x, e.y, 170f, 0.5f, 0.5f, col(0xFF5CC8FF)))
                }
            }
            if ((fl and F_BROOD) != 0) {
                while (e.brood < 3 && e.hp < e.maxHp * (0.75f - 0.25f * e.brood)) {
                    val kind = 23 + e.brood
                    e.brood++
                    for (n in 0 until 2) addEnemy(kind, e.path, e.hpScale * 0.5f, max(0f, e.dist - 14f * (n + 1)))
                    rings.add(Ring(e.x, e.y, 80f, 0.5f, 0.5f, col(0xFF8AD8FF)))
                    popText(e.x, e.y - 40f, Lang.s("reinforce"), col(0xFF8AD8FF), 20f)
                }
            }

            if ((d.flags and F_HEAL) != 0) {
                e.healT += dt
                if (e.healT >= 0.5f) {
                    e.healT = 0f
                    for (o in enemies) {
                        if (o.alive && o !== e && o.hp < o.maxHp) {
                            val dx = o.x - e.x
                            val dy = o.y - e.y
                            if (dx * dx + dy * dy < 110f * 110f) {
                                o.hp = min(o.maxHp, o.hp + min(o.maxHp * 0.04f, 30f) * healMul(o))
                                if (parts.size < 300) parts.add(Part(o.x, o.y - 10f, 0f, -30f, 0.5f, 0.5f, 4f, col(0xFF6CFFB0), 0f))
                            }
                        }
                    }
                }
            }
            if ((d.flags and F_SUMMON) != 0) {
                e.summonT -= dt
                if (e.summonT <= 0f) {
                    e.summonT = 6f
                    for (k in 0 until 2) addEnemy(7, e.path, e.hpScale, max(0f, e.dist - 16f * (k + 1)))
                    rings.add(Ring(e.x, e.y, 60f, 0.4f, 0.4f, col(0xFFFF8FA3)))
                }
            }

            val end = level.paths[e.path].total
            if (e.dist >= end) {
                e.alive = false
                lives -= d.leak
                SoundBank.play("leak", 300, 0.9f)
                shake = max(shake, 0.35f)
                burst(e.x, e.y, col(0xFFFF4C4C), 10)
                popText(e.x, e.y - 20f, "-${d.leak}", col(0xFFFF6060), 22f)
            }
        }
    }

    /** Beacon buffs, reveals and spotting; also ticks down jam/drain timers. */
    private fun updateBuffs(dt: Float) {
        for (t in towers) {
            t.buffDmg = 0f
            t.buffRate = 0f
            if (t.jamT > 0f) {
                t.jamT -= dt
                if (t.jamT <= 0f) t.jamImm = 1.5f
            } else if (t.jamImm > 0f) t.jamImm -= dt
            if (t.drainT > 0f) t.drainT -= dt
        }
        for (b in towers) {
            if (b.def.id != TW.BEACON || b.jamT > 0f) continue
            val r = rangeOf(b)
            val k = if (b.pas == 0) 1.6f else 1f
            val dB = (0.15f + 0.05f * b.lvl) * k
            val rB = (0.10f + 0.04f * b.lvl) * k
            for (t in towers) {
                if (t === b || t.def.id == TW.BEACON) continue
                if (hypot(t.x - b.x, t.y - b.y) <= r) {
                    t.buffDmg = max(t.buffDmg, dB)
                    t.buffRate = max(t.buffRate, rB)
                }
            }
            for (e in enemies) {
                if (!e.alive || hypot(e.x - b.x, e.y - b.y) > r + 10f) continue
                e.revealT = 0.3f
                if (b.pas == 1) e.spotT = 0.3f
            }
        }
    }

    private fun pickTarget(t: Tower, range: Float): Enemy? {
        var best: Enemy? = null
        var bv = -1e9f
        val rr = (range + 12f) * (range + 12f)
        val slot = debuffSlot(t.def.id)
        for (e in enemies) {
            if (!e.alive) continue
            if (t.def.groundOnly && e.def.flying) continue
            if (t.def.airOnly && !e.def.flying) continue
            val dx = e.x - t.x
            val dy = e.y - t.y
            val d2 = dx * dx + dy * dy
            if (d2 > rr) continue
            if (e.phased) continue
            if ((e.def.flags and F_STEALTH) != 0 && e.revealT <= 0f && d2 > 110f * 110f) continue
            var v = when (t.mode) {
                0 -> e.dist
                1 -> e.hp + e.shield
                else -> -d2
            }
            // Frost / Glue / Flamer / Venom: enemies without this tower type's own debuff come first
            // (then the usual First / Strongest / Closest order decides among them)
            if (slot >= 0 && !hasOwnDebuff(slot, e)) v += 1e6f
            if (v > bv) {
                bv = v
                best = e
            }
        }
        return best
    }

    private fun updateTowers(dt: Float) {
        for (t in towers) {
            if (t.recoil > 0f) t.recoil = max(0f, t.recoil - dt * 6f)
            if (t.atk > 0f) t.atk = max(0f, t.atk - dt * 4.5f)
            if (t.pop < 1f) t.pop = min(1f, t.pop + dt * 3f)
            val id = t.def.id
            if (id == TW.MINT) {
                if (rnd.nextFloat() < dt * 1.5f && parts.size < 300) {
                    parts.add(Part(t.x + (rnd.nextFloat() - 0.5f) * 20f, t.y - 10f, 0f, -25f, 0.8f, 0.8f, 3f, col(0xFFFFE066), 0f))
                }
                continue
            }
            if (id == TW.BEACON) {
                if (t.jamT <= 0f && rnd.nextFloat() < dt * 2f && parts.size < 300) {
                    parts.add(Part(t.x + (rnd.nextFloat() - 0.5f) * 16f, t.y - 26f, 0f, -22f, 0.7f, 0.7f, 3f, col(0xFFFFF08A), 0f))
                }
                if (t.jamT <= 0f) continue
            }
            if (t.jamT > 0f) {
                if (parts.size < 300 && rnd.nextFloat() < dt * 8f) {
                    parts.add(Part(t.x + (rnd.nextFloat() - 0.5f) * 36f, t.y - 6f + (rnd.nextFloat() - 0.5f) * 30f, 0f, -18f, 0.3f, 0.3f, 3f, col(0xFFFFE066), 0f))
                }
                continue
            }
            val range = rangeOf(t)
            val rate = rateOf(t)
            if (t.cd > 0f) t.cd -= dt
            if (id == TW.CHRONO) { updateChrono(t, range, rate); continue }
            if (id == TW.HEX) { updateHex(t, range, rate); continue }
            if (id == TW.GRAVITY) { updateGravity(t, range, rate); continue }
            if (id == TW.SHREDDER) { updateShredder(t, range, rate); continue }

            if (id == TW.PULSAR) {
                if (t.cd <= 0f) {
                    var any = false
                    val dmg = dmgOf(t)
                    var i = 0
                    while (i < enemies.size) {
                        val e = enemies[i]
                        i++
                        if (!e.alive) continue
                        if (hypot(e.x - t.x, e.y - t.y) <= range + 10f) {
                            any = true
                            damage(e, dmg)
                        }
                    }
                    if (any) {
                        t.cd = 1f / rate
                        t.recoil = 1f
                        t.atk = 1f
                        rings.add(Ring(t.x, t.y, range, 0.5f, 0.5f, col(0xFFB05CFF)))
                    }
                }
                continue
            }

            val tg = pickTarget(t, range)
            if (tg == null) {
                t.focus = 0f
                t.target = null
                continue
            }
            t.faceLeft = tg.x < t.x
            if (t.cd <= 0f) {
                fire(t, tg, rate)
                t.cd = 1f / rate
            }
        }
    }

    private fun inRange(t: Tower, range: Float, flying: Boolean): List<Enemy> {
        val out = ArrayList<Enemy>()
        for (e in enemies) {
            if (!e.alive || (e.def.flying && !flying)) continue
            if (hypot(e.x - t.x, e.y - t.y) <= range + 10f) out.add(e)
        }
        return out
    }

    // Chronolith: the slow field itself is applied in updateEnemies; here it periodically freezes the front-runners
    private fun updateChrono(t: Tower, range: Float, rate: Float) {
        if (t.cd > 0f) return
        val l = inRange(t, range, true)
        if (l.isEmpty()) return
        t.cd = 1f / rate
        t.atk = 1f
        t.recoil = 1f
        val n = 4 + (if (t.pas == 1) 3 else 0)
        val dur = 0.9f + 0.15f * t.lvl
        for (e in l.sortedByDescending { it.dist }.take(n)) {
            e.stunT = max(e.stunT, if (e.def.scale >= 7) dur * 0.4f else dur)
            burst(e.x, e.y, col(0xFF6CF0D0), 5)
            rings.add(Ring(e.x, e.y, 26f, 0.3f, 0.3f, col(0xFF6CF0D0)))
        }
        rings.add(Ring(t.x, t.y, range, 0.5f, 0.5f, col(0xFF6CF0D0)))
        SoundBank.play("zap", 150, 0.5f)
    }

    // Hex Totem: curse the front-runners so every tower hits them harder
    private fun updateHex(t: Tower, range: Float, rate: Float) {
        if (t.cd > 0f) return
        val l = inRange(t, range, true)
        if (l.isEmpty()) return
        t.cd = 1f / rate
        t.atk = 1f
        t.recoil = 1f
        val n = 2 + t.lvl / 2 + (if (t.pas == 0) 3 else 0)
        val bonus = 0.25f + 0.05f * t.lvl + (if (t.pas == 1) 0.15f else 0f)
        val dur = 4f + 0.5f * t.lvl + (if (t.pas == 1) 2f else 0f)
        val dmg = dmgOf(t)
        for (e in l.sortedByDescending { it.dist }.take(n)) {
            e.markT = max(e.markT, dur)
            e.markAmt = max(e.markAmt, bonus)
            beams.add(Beam(t.x, t.y - 14f, e.x, e.y, 0.25f, 0.25f, col(0xFFC060E0), 3f, true, rnd.nextInt(1000)))
            damage(e, dmg)
            burst(e.x, e.y, col(0xFFA040C0), 4)
        }
        SoundBank.play("zap", 150, 0.4f)
    }

    // Gravity Well: drags ground enemies backwards along the road
    private fun updateGravity(t: Tower, range: Float, rate: Float) {
        if (t.cd > 0f) return
        val l = inRange(t, range, false)
        if (l.isEmpty()) return
        t.cd = 1f / rate
        t.atk = 1f
        t.recoil = 1f
        val pull = (34f + 8f * t.lvl) * (if (t.pas == 0) 1.8f else 1f)
        val dmg = dmgOf(t)
        for (e in l) {
            val k = if (e.def.scale >= 7) 0.35f else 1f
            val amt = min(pull * k, 320f - e.pulled)
            if (amt > 0f && e.dist - amt > 60f) {
                e.dist -= amt
                e.pulled += amt
                place(e)
            }
            e.slowAmt = max(e.slowAmt, 0.3f)
            e.slowT = max(e.slowT, 1f)
            damage(e, dmg)
            if (parts.size < 300) {
                val dx = t.x - e.x
                val dy = t.y - e.y
                parts.add(Part(e.x, e.y, dx * 1.6f, dy * 1.6f, 0.35f, 0.35f, 4f, col(0xFF9A9AFF), 0f))
            }
        }
        rings.add(Ring(t.x, t.y, range, 0.45f, 0.45f, col(0xFF7A7AFF)))
        SoundBank.play("boom", 200, 0.4f)
    }

    // Shredder: every blade tick hits all ground enemies in reach and strips armor
    private fun updateShredder(t: Tower, range: Float, rate: Float) {
        if (t.cd > 0f) return
        val l = inRange(t, range, false)
        if (l.isEmpty()) return
        t.cd = 1f / rate
        t.atk = 1f
        t.recoil = 1f
        val dmg = dmgOf(t)
        val cap = 4f + 1.5f * t.lvl + (if (t.pas == 0) 4f else 0f)
        for (e in l) {
            damage(e, dmg)
            e.shred = min(cap, e.shred + 0.6f)
            e.shredT = 3f
            if (parts.size < 250) burst(e.x, e.y, col(0xFFFFB04C), 2)
        }
        if (rnd.nextInt(3) == 0) rings.add(Ring(t.x, t.y, range, 0.25f, 0.25f, col(0xFFE08A4C)))
        SoundBank.play("hit", 90, 0.5f)
    }

    private fun shoot(t: Tower, e: Enemy, speed: Float, dmg: Float): Bullet {
        val b = Bullet(t.x, t.y - 14f, e, e.x, e.y, speed, dmg, t.def.id)
        b.pas = t.pas
        b.pierce = (t.def.id == TW.SENTRY && t.pas == 1)
        bullets.add(b)
        return b
    }

    private fun fire(t: Tower, e: Enemy, rate: Float) {
        val dmg = passiveDmg(t, e, dmgOf(t))
        t.recoil = 1f
        t.atk = 1f
        SoundBank.shoot(t.def.id)
        if (parts.size < 200) burst(t.x, t.y - 14f, t.def.color, 2) // muzzle sparks
        if (t.target !== e) {
            t.target = e
            t.focus = 0f
        }
        when (t.def.id) {
            TW.ARCHER -> {
                var ad = dmg
                if (e.def.flying) ad *= 1.5f
                if ((e.def.flags and F_GEL) != 0) ad *= 0.75f
                shoot(t, e, 560f, ad)
            }
            TW.CANNON -> {
                val b = shoot(t, e, 330f, dmg)
                b.splash = splashOf(t)
            }
            TW.FROST -> {
                var fd = dmg
                if ((e.def.flags and F_BURN_IMM) != 0) fd *= 1.5f
                e.ownT[0] = max(e.ownT[0], 0.6f)
                val b = shoot(t, e, 420f, fd)
                b.slow = slowOf(t)
                b.slowT = t.def.slowT + (if (t.pas == 0) 2f else 0f)
            }
            TW.GATLING -> {
                var gd = dmg
                if ((e.def.flags and F_GEL) != 0) gd *= 0.75f
                shoot(t, e, 760f, gd)
            }
            TW.POISON -> {
                e.ownT[3] = max(e.ownT[3], 0.6f)
                val b = shoot(t, e, 380f, dmg)
                b.dot = dotOf(t)
                b.dotT = t.def.dotT
            }
            TW.SNIPER -> {
                var sd = dmg
                if ((e.def.flags and F_GEL) != 0) sd *= 0.75f
                damage(e, sd)
                beams.add(Beam(t.x, t.y - 14f, e.x, e.y, 0.25f, 0.25f, col(0xFFFFF2A0), 4f, false, 0))
                burst(e.x, e.y, col(0xFFFFE066), 6)
            }
            TW.TESLA -> chainZap(t, e, dmg)
            TW.FLAMER -> {
                var fld = dmg
                if ((e.def.flags and F_FROST_IMM) != 0) fld *= 1.5f
                damage(e, fld)
                // anti-heal lands on every flame hit (even burn-immune foes); does not stack with itself
                e.cutFlameT = max(e.cutFlameT, ANTI_HEAL_TIME + (if (t.pas == 1) 1f else 0f))
                e.ownT[2] = max(e.ownT[2], if (t.pas == 1) 3f else 2f) // lasts as long as the burn
                if ((e.def.flags and F_BURN_IMM) == 0) {
                    e.burn = max(e.burn, fld * 1.2f * toxinMul * (if (t.pas == 1) 1.4f else 1f))
                    e.burnT = if (t.pas == 1) 3f else 2f
                }
                var i = 0
                while (i < enemies.size) {
                    val o = enemies[i]
                    i++
                    if (o.alive && o !== e && hypot(o.x - e.x, o.y - e.y) < 40f) damage(o, dmg * 0.5f)
                }
                if (parts.size < 300) {
                    val dx = e.x - t.x
                    val dy = e.y - t.y
                    val l = max(1f, hypot(dx, dy))
                    for (k in 0 until 3) {
                        val sp = 220f + rnd.nextFloat() * 80f
                        parts.add(
                            Part(
                                t.x, t.y - 12f,
                                dx / l * sp + (rnd.nextFloat() - 0.5f) * 40f,
                                dy / l * sp + (rnd.nextFloat() - 0.5f) * 40f,
                                0.3f, 0.3f, 5f + rnd.nextFloat() * 3f,
                                if (rnd.nextBoolean()) col(0xFFFF8A2E) else col(0xFFFFD84A), 0f
                            )
                        )
                    }
                }
            }
            TW.MORTAR -> {
                val tt = max(0.5f, hypot(e.x - t.x, e.y - t.y) / 300f)
                val pth = level.paths[e.path]
                val pd = min(e.dist + e.curSpeed * tt, pth.total)
                pth.pos(pd, tmp)
                val b = Bullet(t.x, t.y - 14f, null, tmp[0], tmp[1], 0f, dmg, t.def.id)
                b.lob = true
                b.total = tt
                b.splash = splashOf(t)
                bullets.add(b)
            }
            TW.LASER -> {
                t.focus += 1f / rate
                val ramp = if (t.pas == 0) 1.2f else 0.9f
                val cap = if (t.pas == 0) 8f else 4f
                val mult = 1f + min(t.focus * ramp, cap)
                damage(e, dmg * mult, false, false)
                e.flash = 0.05f
                beams.add(Beam(t.x, t.y - 16f, e.x, e.y, 0.12f, 0.12f, col(0xFFFF6A8A), 3f + min(t.focus, 3f), false, 0))
                if (t.pas == 1) {
                    var best: Enemy? = null
                    var bd = 70f * 70f
                    for (o in enemies) {
                        if (o.alive && o !== e) {
                            val dx = o.x - e.x
                            val dy = o.y - e.y
                            val dd = dx * dx + dy * dy
                            if (dd < bd) {
                                bd = dd
                                best = o
                            }
                        }
                    }
                    if (best != null) {
                        damage(best, dmg * 0.5f * mult, false, false)
                        beams.add(Beam(e.x, e.y, best.x, best.y, 0.12f, 0.12f, col(0xFFFF6A8A), 2f, false, 0))
                    }
                }
            }
            TW.RAILGUN -> {
                val half = if (t.pas == 0) 60f else 26f
                damage(e, dmg)
                beams.add(Beam(t.x, t.y - 14f, e.x, e.y, 0.3f, 0.3f, col(0xFFB8F0FF), if (t.pas == 0) 8f else 4f, false, 0))
                val dx = e.x - t.x
                val dy = e.y - t.y
                val len2 = dx * dx + dy * dy
                if (len2 > 1f) {
                    var i = 0
                    while (i < enemies.size) {
                        val o = enemies[i]
                        i++
                        if (!o.alive || o === e) continue
                        val ox = o.x - t.x
                        val oy = o.y - t.y
                        val tt = ((ox * dx + oy * dy) / len2).coerceIn(0f, 1f)
                        val px = ox - dx * tt
                        val py = oy - dy * tt
                        if (px * px + py * py <= half * half) damage(o, dmg * 0.7f)
                    }
                }
                burst(e.x, e.y, col(0xFF7CE0FF), 8)
                if (t.pas == 1) {
                    e.slowAmt = max(e.slowAmt, 0.3f)
                    e.slowT = max(e.slowT, if (e.def.flying) 0.5f else 1f)
                }
            }
            TW.GLUE -> {
                e.ownT[1] = max(e.ownT[1], 0.6f)
                val b = shoot(t, e, 420f, dmg)
                b.slow = slowOf(t)
                b.glue = true
                if (t.pas == 1) {
                    b.dot = 25f * (1f + 0.45f * t.lvl) * dmgMul * toxinMul
                    b.dotT = 3f
                }
            }
            TW.FLAK -> {
                val b = shoot(t, e, 480f, dmg)
                b.splash = splashOf(t)
                b.flak = true
            }
            TW.SENTRY -> {
                shoot(t, e, 800f, dmg)
            }
            TW.REAPER -> {
                val thr = (0.18f + 0.04f * t.lvl) * (if (t.pas == 1) 1.7f else 1f)
                val boss = e.def.scale >= 7
                beams.add(Beam(t.x, t.y - 16f, e.x, e.y, 0.22f, 0.22f, col(0xFFFF3A5C), 5f, false, 0))
                if (!boss && e.shield <= 0f && e.hp <= e.maxHp * thr) {
                    val bounty = 4 + 2 * t.lvl
                    gold += bounty
                    t.tally++
                    popText(e.x, e.y - 34f, Lang.s("executed"), col(0xFFFF3A5C), 20f)
                    popText(e.x, e.y - 14f, "+$bounty", col(0xFFFFE066), 16f)
                    burst(e.x, e.y, col(0xFFFF3A5C), 12)
                    damage(e, e.hp + 100000f, true, false)
                } else {
                    var rd = dmg
                    if (boss && e.hp < e.maxHp * thr) rd *= 1.5f
                    damage(e, rd)
                    burst(e.x, e.y, col(0xFFFF3A5C), 4)
                }
            }
            else -> {}
        }
    }

    private fun chainZap(t: Tower, first: Enemy, dmg: Float) {
        val hit = ArrayList<Enemy>()
        var cur: Enemy = first
        var px = t.x
        var py = t.y - 12f
        val n = t.def.chain + t.lvl + (if (t.pas == 0) 2 else 0) + chainBonus
        var d = dmg
        for (k in 0..n) {
            var hd = d
            if (cur.def.armor > 0f) hd *= 1.5f
            damage(cur, hd, shieldMult = 2f)
            if (t.pas == 1 && (cur.def.flags and F_FROST_IMM) == 0) {
                cur.slowAmt = max(cur.slowAmt, 0.25f)
                cur.slowT = max(cur.slowT, if (cur.def.flying) 0.5f else 1f)
            }
            hit.add(cur)
            beams.add(Beam(px, py, cur.x, cur.y, 0.18f, 0.18f, col(0xFFB8F0FF), 3f, true, rnd.nextInt(1000)))
            px = cur.x
            py = cur.y
            d *= 0.82f
            var best: Enemy? = null
            var bd = 120f * 120f
            for (o in enemies) {
                if (o.alive && !hit.contains(o)) {
                    val dx = o.x - px
                    val dy = o.y - py
                    val dd = dx * dx + dy * dy
                    if (dd < bd) {
                        bd = dd
                        best = o
                    }
                }
            }
            cur = best ?: break
        }
    }

    private fun hitBullet(b: Bullet) {
        if (b.splash > 0f) {
            explode(b.tx, b.ty, b.splash, b.dmg, col(0xFFFFB04C), ground = !b.flak, air = b.flak)
            return
        }
        val tg = b.target ?: return
        if (!tg.alive || tg.phased) return
        SoundBank.impact(tg.shield > 0f, !b.pierce && armorOf(tg) > 0f, b.tid)
        damage(tg, b.dmg, b.pierce)
        burst(tg.x, tg.y, TOWERS[b.tid].color, 3) // impact sparks in the tower's colour
        if (b.glue) {
            // glue trap: slow 1s, then rooted (can't move) 2s; re-hit restarts the cycle
            if ((tg.def.flags and F_FROST_IMM) == 0) {
                var slowDur = 1f
                var rootDur = 2f + (if (b.pas == 0) 1f else 0f)
                if (tg.def.flying) {
                    slowDur *= 0.5f
                    rootDur *= 0.5f
                }
                if ((tg.def.flags and F_GEL) != 0) {
                    slowDur *= 2f
                    rootDur *= 2f
                }
                if (tg.def.scale >= 7) rootDur *= 0.5f // bosses resist a full root
                tg.glueAmt = max(tg.glueAmt, b.slow)
                tg.glueRoot = rootDur
                tg.glueT = slowDur + rootDur
                tg.ownT[1] = max(tg.ownT[1], tg.glueT)
                burst(tg.x, tg.y, col(0xFFF080C0), 4)
            }
        } else if (b.slow > 0f && (tg.def.flags and F_FROST_IMM) == 0) {
            tg.slowAmt = max(tg.slowAmt, b.slow)
            var st = b.slowT
            if (tg.def.flying) st *= 0.5f
            if ((tg.def.flags and F_GEL) != 0) st *= 2f
            tg.slowT = max(tg.slowT, st)
            if (b.tid == TW.FROST) tg.ownT[0] = max(tg.ownT[0], st)
            burst(tg.x, tg.y, col(0xFF9FE8FF), 4)
        }
        if (b.tid == TW.POISON) {
            // anti-heal lands on every venom hit (even on flyers / poison-immune foes); does not stack with itself
            tg.cutVenomT = max(tg.cutVenomT, b.dotT)
            tg.ownT[3] = max(tg.ownT[3], b.dotT)
        }
        if (b.dot > 0f && !tg.def.flying && (tg.def.flags and F_POISON_IMM) == 0) {
            tg.poison = max(tg.poison, b.dot)
            tg.poisonT = max(tg.poisonT, b.dotT)
            burst(tg.x, tg.y, col(0xFF7CD13C), 4)
        }
        if (b.tid == TW.POISON && b.pas == 1) {
            tg.slowAmt = max(tg.slowAmt, 0.2f)
            tg.slowT = max(tg.slowT, if (tg.def.flying) 0.5f else 1f)
        }
    }

    private fun updateBullets(dt: Float) {
        var i = 0
        while (i < bullets.size) {
            val b = bullets[i]
            if (b.lob) {
                b.t += dt
                val k = min(1f, b.t / b.total)
                b.x = b.sx + (b.tx - b.sx) * k
                b.y = b.sy + (b.ty - b.sy) * k
                b.h = sin(k * 3.14159f) * 110f
                if (k >= 1f) {
                    explode(b.tx, b.ty, b.splash, b.dmg, col(0xFFFFB04C))
                    shake = max(shake, 0.15f)
                    b.dead = true
                }
            } else {
                val tg = b.target
                if (tg != null && tg.alive) {
                    b.tx = tg.x
                    b.ty = tg.y
                }
                val dx = b.tx - b.x
                val dy = b.ty - b.y
                val d = hypot(dx, dy)
                val step = b.speed * dt
                b.ang = atan2(dy, dx)
                if (d <= step + 6f) {
                    hitBullet(b)
                    b.dead = true
                } else {
                    b.x += dx / d * step
                    b.y += dy / d * step
                    if (parts.size < 250 && rnd.nextFloat() < 0.5f) {
                        parts.add(Part(b.x, b.y, 0f, 0f, 0.2f, 0.2f, 2.5f, TOWERS[b.tid].color, 0f))
                    }
                }
            }
            if (b.dead) bullets.removeAt(i) else i++
        }
    }

    private fun updateFx(dt: Float) {
        for (p in parts) {
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vy += p.grav * dt
            p.life -= dt
        }
        parts.removeAll { it.life <= 0f }
        for (t in texts) {
            t.y -= 30f * dt
            t.life -= dt
        }
        texts.removeAll { it.life <= 0f }
        for (b in beams) b.life -= dt
        beams.removeAll { it.life <= 0f }
        for (cp in corpses) cp.t += dt
        corpses.removeAll { it.t >= it.maxT }
        for (r in rings) r.life -= dt
        rings.removeAll { it.life <= 0f }
    }
}
