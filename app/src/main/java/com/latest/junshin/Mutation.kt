package com.latest.junshin

import kotlin.math.min

/**
 * Climate mutations: each map has a climate, and enemies react to it by material.
 * Heat softens metal (less armor, burns hurt more) but weakens frost; cold hardens metal
 * and makes it brittle-slow, so frost nearly locks it in place; wet air rusts metal and drowns fire.
 */
object Mutation {
    const val TEMPERATE = 0
    const val HOT = 1
    const val COLD = 2
    const val WET = 3

    const val METAL = 0
    const val STONE = 1
    const val GEL = 2
    const val SPIRIT = 3
    const val FLESH = 4

    private val CLIMATE_OF_THEME = intArrayOf(TEMPERATE, HOT, COLD, HOT, WET, HOT, TEMPERATE, COLD, WET, TEMPERATE)
    val NAMES = arrayOf("Temperate", "Scorching", "Freezing", "Humid")
    val NOTES = arrayOf(
        "",
        "Scorching heat: metal softens (-30% armor, burns hurt 50% more), but frost is much weaker.",
        "Freezing cold: metal toughens (+30% armor) and is brittle-slow. Frost almost locks it in place. Fire is weaker.",
        "Humid air: metal rusts (-15% armor), fire fizzles (-40%), slows last a little longer."
    )

    private val METAL_NAMES = setOf("Brute", "Plated Beetle", "Juggernaut", "Crusher", "Aegis", "Warcaller", "Rustback", "Jammer", "Bomber")
    private val STONE_NAMES = setOf("Obsidian Guard", "Magma Titan", "Ashen Colossus", "Shardlord", "Frost Lord", "Eclipse Sovereign")
    private val SPIRIT_NAMES = setOf("Wisp", "Shade", "Phantom", "Blinker", "Hexer", "Storm", "Voidborn", "Phoenix", "Purifier", "Tempest Roc", "Ember Queen", "The Depth")

    private val MAT = IntArray(ENEMIES.size) { i ->
        val e = ENEMIES[i]
        when {
            e.name in METAL_NAMES -> METAL
            e.name in STONE_NAMES -> STONE
            (e.flags and F_GEL) != 0 -> GEL
            e.name in SPIRIT_NAMES -> SPIRIT
            else -> FLESH
        }
    }

    fun climateOf(theme: Int) = CLIMATE_OF_THEME.getOrElse(theme) { TEMPERATE }
    fun matOf(type: Int) = MAT.getOrElse(type) { FLESH }

    fun armorMul(cl: Int, type: Int): Float {
        val m = matOf(type)
        return when (cl) {
            HOT -> if (m == METAL) 0.7f else if (m == STONE) 0.9f else 1f
            COLD -> if (m == METAL) 1.3f else if (m == STONE) 1.1f else 1f
            WET -> if (m == METAL) 0.85f else 1f
            else -> 1f
        }
    }

    fun speedMul(cl: Int, type: Int): Float {
        val m = matOf(type)
        return when (cl) {
            HOT -> if (m == GEL) 1.15f else 1f
            COLD -> when (m) { METAL -> 0.8f; GEL -> 0.8f; FLESH -> 0.92f; else -> 1f }
            else -> 1f
        }
    }

    /** Effective strength of a slow of strength [a]. */
    fun slowAmt(cl: Int, type: Int, a: Float): Float {
        val m = matOf(type)
        return when (cl) {
            HOT -> a * 0.7f
            COLD -> if (m == METAL) min(0.93f, a * 2f) else min(0.85f, a * 1.35f)
            WET -> min(0.85f, a * 1.1f)
            else -> a
        }
    }

    /** Slow timers tick down at dt / this. */
    fun slowDur(cl: Int) = when (cl) { COLD -> 1.5f; WET -> 1.2f; HOT -> 0.8f; else -> 1f }

    fun burnMul(cl: Int, type: Int): Float {
        val m = matOf(type)
        return when (cl) {
            HOT -> if (m == METAL) 1.5f else if (m == STONE) 1f else 1.15f
            COLD -> 0.75f
            WET -> 0.6f
            else -> 1f
        }
    }

    fun poisonMul(cl: Int, type: Int): Float = when (cl) {
        HOT -> if (matOf(type) == FLESH || matOf(type) == GEL) 1.25f else 1f
        COLD -> 0.8f
        else -> 1f
    }
}
