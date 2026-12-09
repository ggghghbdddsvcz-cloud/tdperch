package com.latest.junshin

import java.util.Random
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

const val GW = 16
const val GH = 9
const val TS = 64
const val MAP_X = 0
const val MAP_Y = 72
const val MAX_LEVEL = 100

fun col(v: Long): Int = v.toInt()

const val F_HEAL = 1
const val F_SPLIT = 2
const val F_ENRAGE = 4
const val F_SHIELD = 8
const val F_SUMMON = 16
const val F_POISON_IMM = 32
const val F_BURN_IMM = 64
const val F_FROST_IMM = 128
const val F_GEL = 256
const val F_STEALTH = 512 // hidden from towers farther than 110px unless a Beacon reveals it
const val F_PHASE = 1024 // periodically phases out: untargetable and immune to direct hits
const val F_BLINK = 2048 // teleports a stretch down the road
const val F_HASTE = 4096 // aura: nearby enemies move faster
const val F_ARMORAURA = 8192 // aura: nearby enemies gain armor
const val F_JAM = 16384 // EMP: periodically jams the nearest tower
const val F_CLEANSE = 32768 // purges debuffs from nearby enemies
const val F_REVIVE = 65536 // returns once at 40% health
const val F_DRAIN = 131072 // aura: nearby towers fire slower
const val F_VOLATILE = 262144 // jams nearby towers when it dies
const val F_ARMORGROW = 524288 // gains armor over time
const val F_REGEN = 1048576 // regenerates when left alone
const val F_PULSESHIELD = 2097152 // periodically shields nearby enemies
const val F_BROOD = 4194304 // spawns reinforcements at 75/50/25% health
const val F_LASTSTAND = 8388608 // below 25% health: takes half damage and speeds up

/** Human readable names of the special abilities set in [flags] (for the wave panel). */
fun flagNames(flags: Int): List<String> {
    val out = ArrayList<String>()
    val all = listOf(
        F_HEAL to Lang.s("ab_heal"), F_SPLIT to Lang.s("ab_split"), F_ENRAGE to Lang.s("ab_enrage"), F_SHIELD to Lang.s("ab_shield"),
        F_SUMMON to Lang.s("ab_summon"), F_STEALTH to Lang.s("ab_stealth"), F_PHASE to Lang.s("ab_phase"), F_BLINK to Lang.s("ab_blink"),
        F_HASTE to Lang.s("ab_warcry"), F_ARMORAURA to Lang.s("ab_aegis"), F_JAM to Lang.s("ab_emp"), F_CLEANSE to Lang.s("ab_purge"),
        F_REVIVE to Lang.s("ab_rebirth"), F_DRAIN to Lang.s("ab_drain"), F_VOLATILE to Lang.s("ab_volatile"), F_ARMORGROW to Lang.s("ab_harden"),
        F_REGEN to Lang.s("ab_regen"), F_PULSESHIELD to Lang.s("ab_shieldpulse"), F_BROOD to Lang.s("ab_brood"), F_LASTSTAND to Lang.s("ab_laststand")
    )
    for ((f, n) in all) if ((flags and f) != 0) out.add(n)
    return out
}

object TW {
    const val ARCHER = 0
    const val CANNON = 1
    const val FROST = 2
    const val SNIPER = 3
    const val TESLA = 4
    const val GATLING = 5
    const val POISON = 6
    const val FLAMER = 7
    const val MORTAR = 8
    const val LASER = 9
    const val PULSAR = 10
    const val MINT = 11
    const val RAILGUN = 12
    const val GLUE = 13
    const val FLAK = 14
    const val SENTRY = 15
    const val BEACON = 16
    const val HEX = 17
    const val GRAVITY = 18
    const val SHREDDER = 19
    const val REAPER = 20
    const val CHRONO = 21
}

class TowerDef(
    val id: Int,
    val name: String,
    val desc: String,
    val color: Int,
    val cost: Int,
    val range: Float,
    val rate: Float,
    val dmg: Float,
    val unlock: Int,
    val groundOnly: Boolean = false,
    val airOnly: Boolean = false,
    val splash: Float = 0f,
    val slow: Float = 0f,
    val slowT: Float = 0f,
    val dot: Float = 0f,
    val dotT: Float = 0f,
    val chain: Int = 0
)

val TOWERS = listOf(
    TowerDef(0, "Archer", "Fast, cheap arrows. +50% damage vs air.", col(0xFF4CAF50), 50, 170f, 1.6f, 12f, 0),
    TowerDef(1, "Cannon", "Explosive shells with splash damage. Ground only.", col(0xFFE57C3A), 90, 150f, 0.7f, 32f, 0, groundOnly = true, splash = 58f),
    TowerDef(2, "Frost", "Chilling bolts that slow enemies. Weak chill on air, brutal on molten. Favors foes not yet chilled.", col(0xFF5CC8FF), 70, 140f, 1.0f, 6f, 0, slow = 0.45f, slowT = 2f),
    TowerDef(3, "Sniper", "Enormous range and damage, but reloads slowly.", col(0xFFB0A04C), 140, 340f, 0.45f, 85f, 40),
    TowerDef(4, "Tesla", "Lightning arcs that chain between enemies, shred shields and plate.", col(0xFF6C7CFF), 160, 150f, 0.9f, 22f, 60, chain = 3),
    TowerDef(5, "Gatling", "Sprays a storm of tiny bullets.", col(0xFFC0C4D0), 120, 140f, 6f, 4.5f, 50),
    TowerDef(6, "Venom", "Poison ignores armor and ticks for 4 seconds (no poison on air). Hits cut healing received by 20%. Favors unpoisoned foes.", col(0xFF7CD13C), 100, 150f, 0.8f, 3f, 80, dot = 14f, dotT = 4f),
    TowerDef(7, "Flamer", "Short range flames that set enemies ablaze. Melts icy foes. Hits cut healing received by 20%. Favors unburnt foes.", col(0xFFFF6A2E), 130, 105f, 5f, 5f, 100),
    TowerDef(8, "Mortar", "Huge range lobbed shells with big splash. Ground only.", col(0xFF8A7A5A), 220, 400f, 0.3f, 95f, 150, groundOnly = true, splash = 80f),
    TowerDef(9, "Laser", "Beam ramps up the longer it stays on a target.", col(0xFFFF4C6A), 260, 200f, 10f, 3f, 220),
    TowerDef(10, "Pulsar", "Pulses damage to every enemy in range.", col(0xFFB05CFF), 200, 120f, 1f, 16f, 300),
    TowerDef(11, "Mint", "Does not attack. Pays gold at the start of each wave.", col(0xFFFFD84A), 150, 0f, 0f, 0f, 120),
    TowerDef(12, "Railgun", "Hypersonic slug pierces a line of enemies.", col(0xFF7CE0FF), 350, 300f, 0.5f, 120f, 450),
    TowerDef(13, "Glue", "Globs of glue: slows 1s, then roots enemies 2s. Favors foes not yet glued.", col(0xFFF080C0), 180, 130f, 1.2f, 2f, 320, slow = 0.65f, slowT = 3f),
    TowerDef(14, "Flak", "Air-burst shells shred packs of flyers. Air only.", col(0xFFFFB84C), 200, 170f, 1.0f, 40f, 380, airOnly = true, splash = 60f),
    TowerDef(15, "Sentry", "Dirt-cheap rapid popgun. Surprisingly scary in bulk.", col(0xFFD0D8E8), 60, 110f, 8f, 3f, 200),
    TowerDef(16, "Beacon", "Support. Buffs towers in range (+damage, +fire rate) and reveals stealthed foes. Never attacks.", col(0xFFFFF08A), 150, 170f, 0f, 0f, 250),
    TowerDef(17, "Hex Totem", "Curses enemies: marked foes take extra damage from every tower.", col(0xFFA040C0), 170, 150f, 0.5f, 6f, 350),
    TowerDef(18, "Gravity Well", "Yanks ground enemies back along the road and slows them. Bosses resist.", col(0xFF7A7AFF), 200, 130f, 0.35f, 8f, 400, groundOnly = true),
    TowerDef(19, "Shredder", "Short-range blades hit every ground enemy in reach and strip their armor.", col(0xFFE08A4C), 170, 95f, 4f, 5f, 300, groundOnly = true),
    TowerDef(20, "Reaper", "Heavy hits that execute weakened enemies and pay a gold bounty.", col(0xFFB02040), 260, 230f, 0.6f, 55f, 500),
    TowerDef(21, "Chronolith", "Time field slows everything in range. Periodic pulses freeze enemies in place.", col(0xFF6CF0D0), 300, 190f, 0.18f, 0f, 600)
)

class MetaDef(val id: Int, val name: String, val desc: String, val base: Int, val max: Int)

val METAS = listOf(
    MetaDef(0, "War Chest", "+25 starting gold per level", 20, 10),
    MetaDef(1, "Fortress", "+2 starting lives per level", 25, 10),
    MetaDef(2, "Sharpened Steel", "+4% tower damage per level", 30, 10),
    MetaDef(3, "Eagle Eye", "+3% tower range per level", 25, 10),
    MetaDef(4, "Haste", "+3% fire rate per level", 30, 10),
    MetaDef(5, "Prospector", "+5% gold from kills per level", 20, 10),
    MetaDef(6, "Blueprints", "-2% tower cost per level", 30, 10),
    MetaDef(7, "Salvage", "+3% sell refund per level", 20, 5),
    MetaDef(8, "Second Wind", "Cheat death once per level, restoring lives", 60, 3),
    MetaDef(9, "Demolitionist", "+8% splash radius per level", 30, 5),
    MetaDef(10, "Cryogenics", "+10% slow strength per level", 30, 5),
    MetaDef(11, "Toxicology", "+10% poison and burn damage per level", 30, 5),
    MetaDef(12, "Chain Theory", "+1 Tesla chain jump every 2 levels", 40, 4),
    MetaDef(13, "Fortune", "+10% wave-clear bonus gold per level", 25, 5)
)

class EnemyDef(
    val name: String,
    val shape: Int,
    val color: Int,
    val hp: Float,
    val speed: Float,
    val armor: Float,
    val reward: Int,
    val minLevel: Int,
    val flying: Boolean = false,
    val scale: Int = 4,
    val leak: Int = 1,
    val flags: Int = 0,
    val info: String = ""
)

val ENEMIES = listOf(
    EnemyDef("Slime", 0, col(0xFF4CD964), 40f, 60f, 0f, 4, 1, flags = F_GEL),
    EnemyDef("Scuttler", 23, col(0xFFE08A3C), 30f, 100f, 0f, 4, 2),
    EnemyDef("Brute", 2, col(0xFF6C8EBF), 160f, 42f, 2f, 10, 4, scale = 5),
    EnemyDef("Bat", 3, col(0xFFA56BDF), 45f, 90f, 0f, 6, 6, flying = true),
    EnemyDef("Plated Beetle", 24, col(0xFFB0B7C6), 95f, 58f, 5f, 9, 9, scale = 5),
    EnemyDef("Medic", 7, col(0xFF4CE0D2), 70f, 55f, 0f, 10, 12, flags = F_HEAL),
    EnemyDef("Splitter", 13, col(0xFFE04CC4), 80f, 55f, 1f, 8, 15, scale = 5, flags = F_SPLIT),
    EnemyDef("Swarmling", 25, col(0xFFFF8FA3), 18f, 110f, 0f, 2, 3, scale = 3),
    EnemyDef("Berserker", 4, col(0xFFE0453A), 75f, 68f, 1f, 9, 18, flags = F_ENRAGE),
    EnemyDef("Warded", 8, col(0xFF4C7BE0), 60f, 55f, 0f, 10, 21, flags = F_SHIELD),
    EnemyDef("Juggernaut", 14, col(0xFFB0402E), 520f, 32f, 4f, 35, 30, scale = 6, leak = 3),
    EnemyDef("Drake", 10, col(0xFFE0602E), 170f, 66f, 2f, 16, 25, flying = true, scale = 5, flags = F_BURN_IMM),
    EnemyDef("Slime King", 16, col(0xFF3FBF55), 2600f, 26f, 3f, 120, 999, scale = 7, leak = 10, flags = F_SUMMON or F_GEL or F_REGEN),
    EnemyDef("Magma Titan", 17, col(0xFFE0502E), 3600f, 26f, 5f, 160, 999, scale = 7, leak = 10, flags = F_ENRAGE or F_BURN_IMM or F_ARMORGROW),
    EnemyDef("Frost Lord", 18, col(0xFF6CC8F0), 5200f, 22f, 8f, 200, 999, scale = 7, leak = 10, flags = F_SHIELD or F_FROST_IMM or F_PULSESHIELD),
    EnemyDef("Ember Queen", 19, col(0xFFFF9A3C), 6500f, 24f, 6f, 240, 999, scale = 7, leak = 10, flags = F_HEAL or F_SUMMON or F_POISON_IMM or F_REVIVE),
    EnemyDef("The Depth", 20, col(0xFF8A4CFF), 9000f, 24f, 8f, 400, 999, scale = 8, leak = 20, flags = F_SUMMON or F_SHIELD or F_DRAIN),
    EnemyDef("Ashen Colossus", 21, col(0xFF8A6A4C), 12000f, 22f, 10f, 300, 999, scale = 8, leak = 15, flags = F_ENRAGE or F_BURN_IMM or F_LASTSTAND),
    EnemyDef("Voidborn", 22, col(0xFF3C2A8A), 16000f, 20f, 10f, 500, 999, scale = 8, leak = 25, flags = F_SUMMON or F_SHIELD or F_HEAL or F_PHASE),
    EnemyDef("Wisp", 12, col(0xFFB8F4FF), 220f, 120f, 0f, 22, 52, flying = true),
    EnemyDef("Crusher", 15, col(0xFF7A4A3A), 900f, 36f, 8f, 40, 55, scale = 6, leak = 2),
    EnemyDef("Hexer", 9, col(0xFFB44CE0), 400f, 50f, 2f, 30, 58, flags = F_HEAL),
    EnemyDef("Storm", 11, col(0xFF4C9DE0), 600f, 75f, 3f, 45, 64, flying = true, scale = 5, flags = F_SHIELD),
    // ---- worlds 8-10 (levels 71-100)
    EnemyDef("Shade", 26, col(0xFF7A6AB0), 260f, 80f, 0f, 14, 71, flags = F_STEALTH, info = "Hidden from far towers"),
    EnemyDef("Phantom", 27, col(0xFFB8C8FF), 520f, 62f, 0f, 20, 73, flags = F_PHASE, info = "Phases out of reach"),
    EnemyDef("Blinker", 28, col(0xFF4CE0B0), 380f, 70f, 0f, 18, 75, flags = F_BLINK, info = "Teleports down the road"),
    EnemyDef("Warcaller", 29, col(0xFFE0A02E), 900f, 44f, 2f, 32, 76, scale = 5, flags = F_HASTE, info = "Allies move 30% faster"),
    EnemyDef("Aegis", 30, col(0xFF6CA8FF), 1100f, 38f, 4f, 36, 78, scale = 5, flags = F_ARMORAURA, info = "Allies gain +3 armor"),
    EnemyDef("Jammer", 31, col(0xFFFF6A9A), 700f, 52f, 1f, 34, 81, flags = F_JAM, info = "Jams nearby towers"),
    EnemyDef("Purifier", 32, col(0xFFE8FFF0), 800f, 50f, 1f, 36, 83, flags = F_CLEANSE, info = "Cleanses allies' debuffs"),
    EnemyDef("Phoenix", 33, col(0xFFFF7A3C), 1100f, 70f, 0f, 46, 85, flying = true, scale = 5, flags = F_REVIVE or F_BURN_IMM, info = "Rises again once"),
    EnemyDef("Leech", 34, col(0xFF9A3C6A), 1400f, 46f, 3f, 50, 88, scale = 5, flags = F_DRAIN, info = "Slows nearby towers"),
    EnemyDef("Bomber", 35, col(0xFFFFB02E), 600f, 85f, 0f, 26, 90, flags = F_VOLATILE, info = "Explodes: jams towers"),
    EnemyDef("Rustback", 36, col(0xFFB06A3A), 2000f, 34f, 4f, 60, 92, scale = 6, leak = 2, flags = F_ARMORGROW, info = "Armor grows over time"),
    EnemyDef("Obsidian Guard", 37, col(0xFF3A3050), 4200f, 28f, 14f, 90, 95, scale = 6, leak = 3, flags = F_REGEN, info = "Regenerates when ignored"),
    EnemyDef("Shardlord", 38, col(0xFF8AD8FF), 17000f, 20f, 10f, 600, 999, scale = 8, leak = 30, flags = F_SHIELD or F_JAM or F_BROOD),
    EnemyDef("Tempest Roc", 39, col(0xFF5C8CFF), 14000f, 26f, 8f, 700, 999, flying = true, scale = 8, leak = 30, flags = F_HASTE or F_BLINK or F_SHIELD),
    EnemyDef("Eclipse Sovereign", 40, col(0xFFFFD84A), 22000f, 18f, 14f, 1000, 999, scale = 8, leak = 50, flags = F_SHIELD or F_REVIVE or F_JAM or F_PHASE or F_LASTSTAND)
)

/** Enemy index of the boss that ends each world (levels 10, 20, ... 100). */
val BOSS_IDX = intArrayOf(12, 13, 14, 15, 16, 17, 18, 35, 36, 37)
/** Elite enemy index used for the level-%5 mini-bosses. */
fun eliteFor(id: Int): Int = if (id >= 85) 34 else if (id >= 55) 20 else 10

class Theme(
    val name: String,
    val c1: Int,
    val c2: Int,
    val path: Int,
    val edge: Int,
    val deco: Int,
    val deco2: Int,
    val amb: Int
)

val THEMES = listOf(
    Theme("Verdant Meadow", col(0xFF4C9A3A), col(0xFF55A844), col(0xFFC9A66B), col(0xFF8C6B3A), col(0xFF2E6B2A), col(0xFF7D8590), col(0xFFF4F08A)),
    Theme("Scorched Dunes", col(0xFFE0C079), col(0xFFD9B66A), col(0xFFA8743F), col(0xFF6E4A28), col(0xFF4C8A3A), col(0xFF9C7A4A), col(0xFFF5E0A0)),
    Theme("Frozen Tundra", col(0xFFDCEBF5), col(0xFFCFE0EE), col(0xFF8FB2D0), col(0xFF5A7E9E), col(0xFF9FD8F0), col(0xFF7A8FA8), col(0xFFFFFFFF)),
    Theme("Magma Core", col(0xFF3A2A2A), col(0xFF433030), col(0xFF8A3A22), col(0xFFE0702E), col(0xFF6A4A3A), col(0xFFE0502E), col(0xFFFF8A2E)),
    Theme("The Depth", col(0xFF1D1636), col(0xFF251B45), col(0xFF4B2F7D), col(0xFF8A5CE0), col(0xFF6A3CC0), col(0xFF3A2A6A), col(0xFFB48CFF)),
    Theme("Ashen Wastes", col(0xFF6E625A), col(0xFF796B60), col(0xFF4A4038), col(0xFFE08A3C), col(0xFF8A7A6A), col(0xFF3A3430), col(0xFFFFC890)),
    Theme("Void Rift", col(0xFF120A24), col(0xFF180E30), col(0xFF3A2A6A), col(0xFF4CE0F0), col(0xFF2A1A4A), col(0xFF4C2A8A), col(0xFF4CD8FF)),
    Theme("Crystal Caverns", col(0xFF1B3A4A), col(0xFF204558), col(0xFF4A6A8A), col(0xFF7CE0FF), col(0xFF5CC8E8), col(0xFFE070C0), col(0xFFB8F4FF)),
    Theme("Tempest Peaks", col(0xFF4A5468), col(0xFF525C72), col(0xFF8A94AA), col(0xFFFFE066), col(0xFF6A7488), col(0xFF3A4458), col(0xFFC8E0FF)),
    Theme("Eclipse Citadel", col(0xFF1A1424), col(0xFF221A30), col(0xFF5A4A2A), col(0xFFFFD84A), col(0xFF8A6A2A), col(0xFF3A2E50), col(0xFFFFE8A0))
)

val MAP_NAMES = arrayOf(
    "Clover Lane", "Brookside Bend", "Dandelion Drive", "Mossy Crossing", "Foxglove Trail", "Willow Run", "Honeybee Hollow", "Stonebridge Pass", "Fernwood Loop", "Oak King's Gate",
    "Dune Runner", "Mirage Alley", "Cactus Gulch", "Sandstorm Pass", "Scarab Road", "Oasis Bend", "Dry Wash", "Sunbaked Mesa", "Bone Canyon", "Pharaoh's Gate",
    "Frostbite Trail", "Snowdrift Lane", "Icicle Alley", "Glacier Pass", "Whiteout Run", "Frozen Creek", "Penguin Path", "Blizzard Bend", "Aurora Ridge", "Frost Lord's Keep",
    "Cinder Path", "Lava Flow", "Ember Gulch", "Obsidian Run", "Basalt Bend", "Smolder Pass", "Vent Valley", "Molten Mile", "Pyre Canyon", "Titan's Forge",
    "Spore Hollow", "Glimmer Tunnel", "Mushroom Mile", "Echo Cavern", "Gloom Loop", "Fungal Fork", "Deep Drip", "Lantern Lane", "Abyss Edge", "Heart of the Depth",
    "Cinder Road", "Ruin Row", "Bone Orchard", "Gray Gulch", "Ember Fields", "Fallen Gate", "Charred Bend", "Wraith Walk", "Pillar Pass", "Colossus Rise",
    "Rift Edge", "Starless Lane", "Null Spiral", "Gravity Gap", "Echo Void", "Shattered Span", "Rune Gate", "Phase Walk", "Event Horizon", "Voidborn's Throne",
    "Geode Gate", "Quartz Run", "Prism Passage", "Glimmer Vein", "Amethyst Bend", "Shard Alley", "Refraction Row", "Lumen Loop", "Crystal Crossing", "Shardlord's Hall",
    "Gale Ridge", "Thunder Trail", "Cloudbreak Pass", "Stormwatch Steps", "Lightning Lane", "Rainspout Run", "Windshear Bend", "Cyclone Climb", "Skyfall Span", "Roc's Aerie",
    "Umbra Gate", "Gilded Gauntlet", "Solar Stair", "Moonlit Mile", "Eclipse Row", "Shadowed Spire", "Corona Crossing", "Zenith Walk", "Totality Terrace", "Sovereign's Throne"
)

class MapPath(val wp: List<IntArray>) {
    val px = FloatArray(wp.size)
    val py = FloatArray(wp.size)
    val cum = FloatArray(wp.size)
    var total = 0f
    var flyLen = 1f

    init {
        for (i in wp.indices) {
            px[i] = MAP_X + wp[i][0] * TS + TS / 2f
            py[i] = MAP_Y + wp[i][1] * TS + TS / 2f
            if (i > 0) cum[i] = cum[i - 1] + hypot(px[i] - px[i - 1], py[i] - py[i - 1])
        }
        total = cum[wp.size - 1]
        val l = wp.size - 1
        flyLen = max(1f, hypot(px[l] - px[0], py[l] - py[0]))
    }

    fun pos(d: Float, out: FloatArray) {
        val l = wp.size - 1
        if (d <= 0f) { out[0] = px[0]; out[1] = py[0]; return }
        if (d >= total) { out[0] = px[l]; out[1] = py[l]; return }
        var i = 1
        while (i < cum.size && cum[i] < d) i++
        val seg = cum[i] - cum[i - 1]
        val t = if (seg > 0f) (d - cum[i - 1]) / seg else 0f
        out[0] = px[i - 1] + (px[i] - px[i - 1]) * t
        out[1] = py[i - 1] + (py[i] - py[i - 1]) * t
    }

    fun flyPos(d: Float, out: FloatArray) {
        val l = wp.size - 1
        val t = min(1f, max(0f, d / flyLen))
        out[0] = px[0] + (px[l] - px[0]) * t
        out[1] = py[0] + (py[l] - py[0]) * t
    }
}

class SpawnGroup(val type: Int, val count: Int, val gap: Float, val path: Int, val delay: Float)
class WaveDef(val groups: List<SpawnGroup>, val hpScale: Float)

// Tier-4 passives: PASSIVES[towerId][0 or 1]. Pick one per tower at max level (permanent).
class PasDef(val name: String, val desc: String)

val PASSIVES = listOf(
    listOf(PasDef("Deadeye", "25% chance to crit for 3x damage"), PasDef("Longbow", "+60% range")),
    listOf(PasDef("Shrapnel", "+80% splash radius"), PasDef("Demolition", "+75% damage vs armored")),
    listOf(PasDef("Deep Freeze", "+15% slow strength, +2s duration"), PasDef("Shatter", "+100% damage vs slowed enemies")),
    listOf(PasDef("Coup de Grace", "+120% damage vs enemies below 30% HP"), PasDef("Rapid Bolt", "+60% fire rate")),
    listOf(PasDef("Overload", "+2 chain jumps"), PasDef("Ion Storm", "Chained enemies are slowed 25%")),
    listOf(PasDef("Hailfire", "25% chance to strike for double damage"), PasDef("Hair Trigger", "+50% fire rate")),
    listOf(PasDef("Neurotoxin", "Poison ticks twice as hard"), PasDef("Contagion", "Poisoned enemies are slowed 20%")),
    listOf(PasDef("Inferno", "+60% damage"), PasDef("Fuel Mix", "+40% burn damage, burns 1s longer")),
    listOf(PasDef("Cluster Bombs", "+60% splash, +30% damage"), PasDef("Bunker Buster", "Double damage vs armored")),
    listOf(PasDef("Overcharge", "Ramps faster, up to 8x damage"), PasDef("Prism", "Also zaps a second nearby enemy")),
    listOf(PasDef("Resonance", "+50% damage, +20% range"), PasDef("Overclocked Coil", "Double pulse rate")),
    listOf(PasDef("Gold Rush", "Double wave income"), PasDef("Compound", "Income grows +12% every wave")),
    listOf(PasDef("Overpenetrate", "Wider beam, +50% damage"), PasDef("EMP Rounds", "Hit enemies slowed 30%")),
    listOf(PasDef("Super Glue", "+15% slow strength, +1s root duration"), PasDef("Acid Mix", "Glue burns for heavy damage over time")),
    listOf(PasDef("Flak Storm", "+70% splash radius"), PasDef("Proximity Fuse", "+60% damage vs air")),
    listOf(PasDef("Overclock", "+70% fire rate"), PasDef("AP Rounds", "Ignores armor, +25% damage")),
    listOf(PasDef("War Drums", "Buffs are 60% stronger"), PasDef("Far Sight", "+50% range; spotted enemies take +15% damage")),
    listOf(PasDef("Hex Storm", "Marks 3 more enemies per pulse"), PasDef("Deep Curse", "+15% mark bonus, marks last 2s longer")),
    listOf(PasDef("Event Horizon", "Pull strength x1.8, +20% range"), PasDef("Crushing Force", "+150% damage, +40% pulse rate")),
    listOf(PasDef("Razor Edge", "+60% damage, deeper armor shred"), PasDef("Sawstorm", "+50% blade speed")),
    listOf(PasDef("Soul Harvest", "Each execute adds +4% damage (up to +60%)"), PasDef("Guillotine", "Executes at nearly twice the health threshold")),
    listOf(PasDef("Time Dilation", "+15% aura slow, +25% range"), PasDef("Stasis", "Freeze pulses twice as often, hit 3 more foes"))
)

class LevelDef(
    val id: Int,
    val theme: Int,
    val paths: List<MapPath>,
    val pathCell: Array<BooleanArray>,
    val blocked: Array<BooleanArray>,
    val waves: List<WaveDef>,
    val name: String = ""
)

object Levels {
    private val cache = HashMap<Int, LevelDef>()

    fun get(id: Int): LevelDef = cache.getOrPut(id) { build(id) }

    private fun ia(x: Int, y: Int) = intArrayOf(x, y)

    private fun build(id: Int): LevelDef {
        val r = Random(id * 7919L + 13L)
        var raw0 = template(id, r)
        // some single-lane maps run "outbound": enemies emerge from the middle and leave through the edge
        if (raw0.size == 1 && (id * 13) % 7 < 2) raw0 = listOf(raw0[0].reversed())
        val fx = r.nextBoolean()
        val fy = r.nextBoolean()
        val raw = raw0.map { path ->
            path.map { pt -> ia(if (fx) GW - 1 - pt[0] else pt[0], if (fy) GH - 1 - pt[1] else pt[1]) }
        }
        val paths = raw.map { MapPath(it) }
        val pc = Array(GW) { BooleanArray(GH) }
        for (path in raw) mark(path, pc)
        val bl = Array(GW) { BooleanArray(GH) }
        // obstacles come in little groves/boulder fields instead of lone tiles, and the first
        // pass keeps them off the tiles hugging the road so good build spots stay open
        val target = 10 + r.nextInt(8)
        var placed = 0
        var tries = 0
        while (placed < target && tries < 400) {
            tries++
            val x = r.nextInt(GW)
            val y = r.nextInt(GH)
            if (pc[x][y] || bl[x][y]) continue
            if (tries < 250 && nearRoad(pc, x, y)) continue
            bl[x][y] = true
            placed++
            var grow = r.nextInt(3)
            var gx = x
            var gy = y
            while (grow > 0 && placed < target) {
                grow--
                val dir = r.nextInt(4)
                val nx = gx + (if (dir == 0) 1 else if (dir == 1) -1 else 0)
                val ny = gy + (if (dir == 2) 1 else if (dir == 3) -1 else 0)
                if (nx < 0 || nx >= GW || ny < 0 || ny >= GH) continue
                if (pc[nx][ny] || bl[nx][ny]) continue
                bl[nx][ny] = true
                placed++
                gx = nx
                gy = ny
            }
        }
        return LevelDef(id, (id - 1) / 10, paths, pc, bl, genWaves(id, paths.size, r), MAP_NAMES[id - 1])
    }

    private fun nearRoad(pc: Array<BooleanArray>, x: Int, y: Int): Boolean {
        for (dx in -1..1) for (dy in -1..1) {
            val nx = x + dx
            val ny = y + dy
            if (nx in 0 until GW && ny in 0 until GH && pc[nx][ny]) return true
        }
        return false
    }

    private fun mark(wp: List<IntArray>, grid: Array<BooleanArray>) {
        for (i in 1 until wp.size) {
            var x = wp[i - 1][0]
            var y = wp[i - 1][1]
            val tx = wp[i][0]
            val ty = wp[i][1]
            val dx = Integer.signum(tx - x)
            val dy = Integer.signum(ty - y)
            var guard = 0
            while (guard < 60) {
                guard++
                if (x in 0 until GW && y in 0 until GH) grid[x][y] = true
                if (x == tx && y == ty) break
                x += dx
                y += dy
            }
        }
    }

    // 16 layouts. Consecutive levels never share one (7 is coprime with 16), so a 10-level world
    // cycles through ten different road shapes. Boss levels always get a long single lane.
    private val BOSS_LAYOUT = intArrayOf(7, 14, 10, 6, 2, 3, 11, 30, 20, 28)

    private fun template(id: Int, r: Random): List<List<IntArray>> {
        val idx = if (id % 10 == 0) BOSS_LAYOUT[(id / 10 - 1) % BOSS_LAYOUT.size]
        else if (id > 70) 16 + ((id - 71) * 5) % 16 // worlds 8-10 use the 16 newer layouts
        else ((id - 1) * 7 + ((id - 1) / 16) * 3) % 16
        return when (idx) {
            0 -> listOf(wpath())
            1 -> listOf(serpH(intArrayOf(1, 4, 7), r.nextInt(3), 13 + r.nextInt(3)))
            2 -> listOf(serpV(intArrayOf(2, 5, 8, 11), r.nextInt(3), 6 + r.nextInt(3)))
            3 -> listOf(spiral())
            4 -> listOf(stairs())
            5 -> twin(r)
            6 -> listOf(serpH(intArrayOf(1, 3, 5, 7), r.nextInt(3), 13 + r.nextInt(3)))
            7 -> listOf(serpV(intArrayOf(1, 4, 7, 10, 13), r.nextInt(3), 6 + r.nextInt(3)))
            8 -> crossroads()
            9 -> pincer()
            10 -> listOf(squareSpiral())
            11 -> listOf(eShape())
            12 -> listOf(gauntlet())
            13 -> lanes()
            14 -> listOf(wave())
            15 -> hourglass()
            16 -> l16(r)
            17 -> l17()
            18 -> l18()
            19 -> l19()
            20 -> l20()
            21 -> l21()
            22 -> l22(r)
            23 -> l23()
            24 -> l24(r)
            25 -> l25()
            26 -> l26()
            27 -> l27()
            28 -> l28()
            29 -> l29()
            30 -> l30()
            else -> l31()
        }
    }

    // two lanes that cross in the middle and leave through different exits
    private fun crossroads() = listOf(
        listOf(ia(-1, 2), ia(5, 2), ia(5, 6), ia(GW, 6)),
        listOf(ia(-1, 6), ia(3, 6), ia(3, 4), ia(GW, 4))
    )

    // top and bottom lanes squeeze into one gate near the exit
    private fun pincer() = listOf(
        listOf(ia(-1, 1), ia(13, 1), ia(13, 4), ia(GW, 4)),
        listOf(ia(-1, 7), ia(13, 7), ia(13, 4), ia(GW, 4))
    )

    // inward square spiral, finishing in the middle of the map
    private fun squareSpiral() = listOf(
        ia(-1, 7), ia(14, 7), ia(14, 1), ia(2, 1), ia(2, 5), ia(11, 5), ia(11, 3), ia(6, 3)
    )

    private fun eShape() = listOf(
        ia(-1, 1), ia(13, 1), ia(13, 4), ia(2, 4), ia(2, 7), ia(GW, 7)
    )

    // detours around a central spine
    private fun gauntlet() = listOf(
        ia(-1, 4), ia(4, 4), ia(4, 1), ia(7, 1), ia(7, 7), ia(10, 7), ia(10, 4), ia(GW, 4)
    )

    // two mirrored lanes with a free corridor between them
    private fun lanes() = listOf(
        listOf(ia(-1, 1), ia(5, 1), ia(5, 3), ia(11, 3), ia(11, 1), ia(GW, 1)),
        listOf(ia(-1, 7), ia(5, 7), ia(5, 5), ia(11, 5), ia(11, 7), ia(GW, 7))
    )

    private fun wave() = listOf(
        ia(-1, 4), ia(2, 4), ia(2, 1), ia(5, 1), ia(5, 7), ia(8, 7), ia(8, 1),
        ia(11, 1), ia(11, 7), ia(14, 7), ia(14, 4), ia(GW, 4)
    )

    // both lanes share the pinched middle, then split again
    private fun hourglass() = listOf(
        listOf(ia(-1, 1), ia(6, 1), ia(6, 4), ia(10, 4), ia(10, 1), ia(GW, 1)),
        listOf(ia(-1, 7), ia(6, 7), ia(6, 4), ia(10, 4), ia(10, 7), ia(GW, 7))
    )

    private fun serpH(rows: IntArray, xl: Int, xr: Int): List<IntArray> {
        val l = ArrayList<IntArray>()
        var right = true
        l.add(ia(-1, rows[0]))
        for (i in rows.indices) {
            val last = i == rows.size - 1
            val x = if (right) (if (last) GW else xr) else (if (last) -1 else xl)
            l.add(ia(x, rows[i]))
            if (!last) l.add(ia(if (right) xr else xl, rows[i + 1]))
            right = !right
        }
        return l
    }

    private fun serpV(cols: IntArray, yt: Int, yb: Int): List<IntArray> {
        val l = ArrayList<IntArray>()
        var down = true
        l.add(ia(cols[0], -1))
        for (i in cols.indices) {
            val last = i == cols.size - 1
            val y = if (down) (if (last) GH else yb) else (if (last) -1 else yt)
            l.add(ia(cols[i], y))
            if (!last) l.add(ia(cols[i + 1], if (down) yb else yt))
            down = !down
        }
        return l
    }

    private fun spiral() = listOf(
        ia(-1, 0), ia(15, 0), ia(15, 8), ia(1, 8), ia(1, 2),
        ia(13, 2), ia(13, 6), ia(3, 6), ia(3, 4), ia(9, 4)
    )

    private fun stairs() = listOf(
        ia(-1, 8), ia(3, 8), ia(3, 5), ia(6, 5), ia(6, 2),
        ia(10, 2), ia(10, 6), ia(13, 6), ia(13, 1), ia(16, 1)
    )

    private fun wpath() = listOf(
        ia(-1, 7), ia(3, 7), ia(3, 1), ia(7, 1), ia(7, 7),
        ia(11, 7), ia(11, 1), ia(16, 1)
    )

    private fun twin(r: Random): List<List<IntArray>> {
        val a = r.nextInt(3)
        val b = 6 + r.nextInt(3)
        val m = 9 + r.nextInt(3)
        return listOf(
            listOf(ia(-1, a), ia(m, a), ia(m, 4), ia(GW, 4)),
            listOf(ia(-1, b), ia(m, b), ia(m, 4), ia(GW, 4))
        )
    }


    // ---- 16 newer layouts used by worlds 8-10 (levels 71-100)
    // two lanes zig-zagging down opposite diagonals
    private fun l16(r: Random): List<List<IntArray>> {
        val a = r.nextInt(2)
        return listOf(
            listOf(ia(-1, a), ia(3, a), ia(3, a + 3), ia(7, a + 3), ia(7, a + 6), ia(11, a + 6), ia(11, 8 - a), ia(GW, 8 - a)),
            listOf(ia(-1, 8 - a), ia(2, 8 - a), ia(2, 5), ia(6, 5), ia(6, 2), ia(10, 2), ia(10, 0), ia(GW, 0))
        )
    }

    // two spirals closing in from opposite corners
    private fun l17(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 0), ia(7, 0), ia(7, 2), ia(2, 2), ia(2, 8), ia(7, 8), ia(7, 6), ia(4, 6), ia(4, 4)),
        listOf(ia(GW, 8), ia(8, 8), ia(8, 6), ia(13, 6), ia(13, 0), ia(8, 0), ia(8, 2), ia(11, 2), ia(11, 4))
    )

    // a lane that doubles back across itself
    private fun l18(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 2), ia(11, 2), ia(11, 6), ia(4, 6), ia(4, 3), ia(14, 3), ia(14, 7), ia(GW, 7))
    )

    // ring road around the whole board, then inward
    private fun l19(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 0), ia(15, 0), ia(15, 8), ia(0, 8), ia(0, 2), ia(13, 2), ia(13, 6), ia(2, 6), ia(2, 4), ia(9, 4))
    )

    // tall serpent with six runs
    private fun l20(): List<List<IntArray>> = listOf(
        listOf(ia(1, -1), ia(1, 7), ia(3, 7), ia(3, 1), ia(5, 1), ia(5, 7), ia(7, 7), ia(7, 1), ia(9, 1), ia(9, 7), ia(11, 7), ia(11, 1), ia(13, 1), ia(13, GH))
    )

    // three lanes merging into the exit road
    private fun l21(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 1), ia(10, 1), ia(10, 4), ia(GW, 4)),
        listOf(ia(-1, 4), ia(GW, 4)),
        listOf(ia(-1, 7), ia(10, 7), ia(10, 4), ia(GW, 4))
    )

    // three lanes merge into one corridor, then run out the far corner
    private fun l22(r: Random): List<List<IntArray>> {
        val m = 6 + r.nextInt(3)
        return listOf(
            listOf(ia(-1, 0), ia(m, 0), ia(m, 4), ia(14, 4), ia(14, 8), ia(GW, 8)),
            listOf(ia(-1, 4), ia(m, 4), ia(14, 4), ia(14, 8), ia(GW, 8)),
            listOf(ia(-1, 8), ia(m, 8), ia(m, 4), ia(14, 4), ia(14, 8), ia(GW, 8))
        )
    }

    // comb: snakes through tall teeth
    private fun l23(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 4), ia(2, 4), ia(2, 0), ia(4, 0), ia(4, 8), ia(6, 8), ia(6, 0), ia(8, 0), ia(8, 8), ia(10, 8), ia(10, 0), ia(12, 0), ia(12, 8), ia(14, 8), ia(14, 4), ia(GW, 4))
    )

    // lanes from the top and left cross in the middle, leaving bottom / right
    private fun l24(r: Random): List<List<IntArray>> {
        val c = r.nextInt(2)
        return listOf(
            listOf(ia(4, -1), ia(4, 4), ia(11, 4), ia(11, GH)),
            listOf(ia(-1, 6), ia(8, 6), ia(8, 2 + c), ia(GW, 2 + c))
        )
    }

    // S-curve with a long detour
    private fun l25(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 7), ia(6, 7), ia(6, 5), ia(2, 5), ia(2, 3), ia(9, 3), ia(9, 1), ia(5, 1), ia(5, 0), ia(13, 0), ia(13, 5), ia(GW, 5))
    )

    // diamond ring that drops out the bottom
    private fun l26(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 4), ia(3, 4), ia(3, 1), ia(12, 1), ia(12, 7), ia(5, 7), ia(5, 4), ia(9, 4), ia(9, GH))
    )

    // lightning bolt
    private fun l27(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 0), ia(5, 0), ia(5, 3), ia(2, 3), ia(2, 6), ia(8, 6), ia(8, 3), ia(11, 3), ia(11, 0), ia(14, 0), ia(14, 8), ia(GW, 8))
    )

    // long runs through staggered gates
    private fun l28(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 1), ia(13, 1), ia(13, 3), ia(2, 3), ia(2, 5), ia(13, 5), ia(13, 7), ia(GW, 7))
    )

    // two pinches in a row
    private fun l29(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 1), ia(4, 1), ia(4, 4), ia(8, 4), ia(8, 1), ia(12, 1), ia(12, 4), ia(GW, 4)),
        listOf(ia(-1, 7), ia(4, 7), ia(4, 4), ia(8, 4), ia(8, 7), ia(12, 7), ia(12, 4), ia(GW, 4))
    )

    // labyrinth snake with five long runs
    private fun l30(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 0), ia(13, 0), ia(13, 2), ia(2, 2), ia(2, 4), ia(13, 4), ia(13, 6), ia(2, 6), ia(2, 8), ia(GW, 8))
    )

    // crossing staircases forming an X
    private fun l31(): List<List<IntArray>> = listOf(
        listOf(ia(-1, 0), ia(3, 0), ia(3, 2), ia(6, 2), ia(6, 4), ia(9, 4), ia(9, 6), ia(12, 6), ia(12, 8), ia(GW, 8)),
        listOf(ia(-1, 8), ia(3, 8), ia(3, 6), ia(6, 6), ia(6, 4), ia(9, 4), ia(9, 2), ia(12, 2), ia(12, 0), ia(GW, 0))
    )

    private fun pickType(avail: List<Int>, r: Random): Int {
        var total = 0
        for (i in avail.indices) total += i + 1
        var roll = r.nextInt(total)
        for (i in avail.indices) {
            roll -= (i + 1)
            if (roll < 0) return avail[i]
        }
        return avail[0]
    }

    private fun genWaves(id: Int, nPaths: Int, r: Random): List<WaveDef> {
        val n = 6 + id / 4
        val avail = ENEMIES.indices.filter { ENEMIES[it].minLevel <= id }
        val fresh = avail.filter { ENEMIES[it].minLevel == id }
        val out = ArrayList<WaveDef>()
        for (w in 1..n) {
            val budget = 6f + id * 1.2f + w * (2.5f + id * 0.35f)
            val ng = if (w < 3) 1 else if (w < 8) 2 else 3
            val groups = ArrayList<SpawnGroup>()
            for (g in 0 until ng) {
                var type = pickType(avail, r)
                if (fresh.isNotEmpty() && g == 0 && (w == 1 || (w >= 2 && w % 2 == 0))) type = fresh[r.nextInt(fresh.size)]
                val e = ENEMIES[type]
                // disruptive abilities (jamming, auras, phasing...) count as extra threat so waves don't stack too many
                val disruptive = (e.flags and (F_JAM or F_DRAIN or F_HASTE or F_ARMORAURA or F_CLEANSE or F_PHASE or F_STEALTH or F_BLINK or F_REVIVE or F_VOLATILE)) != 0
                val threat = e.hp * (1f + e.armor * 0.08f) * (if (e.flying) 1.2f else 1f) * (if (disruptive) 1.4f else 1f) / 40f
                var cnt = ((budget / ng) / threat).toInt()
                cnt = max(2, min(cnt, 40))
                var gap = (55f / e.speed).coerceIn(0.3f, 1.5f)
                if (cnt > 20) gap *= 0.7f
                groups.add(SpawnGroup(type, cnt, gap, r.nextInt(nPaths), if (g == 0) 0f else 1.5f))
            }
            if (id % 10 == 0 && w == n) {
                groups.add(SpawnGroup(BOSS_IDX[id / 10 - 1], 1, 1f, 0, 2f))
            } else if (id % 5 == 0 && w == n) {
                groups.add(SpawnGroup(eliteFor(id), if (id >= 85) 2 else 1 + id / 25, 1.5f, 0, 2f))
            }
            out.add(WaveDef(groups, 1f + 0.07f * (id - 1) + 0.03f * (w - 1)))
        }
        return out
    }
}
