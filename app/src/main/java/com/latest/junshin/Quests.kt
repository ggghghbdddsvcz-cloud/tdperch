package com.latest.junshin

/** Lifetime counters that quests and achievements are measured against (persisted in [Save.stat]). */
object S {
    const val KILLS = 0
    const val BOSSES = 1 // derived: distinct world bosses beaten
    const val BUILT = 2
    const val MAXED = 3 // towers upgraded to their last tier
    const val WINS = 4
    const val FLYERS = 5
    const val WAVES = 6
    const val BOUGHT = 7 // permanent upgrades bought
    const val UNLOCKED = 8 // towers unlocked with gems
    const val LEVEL = 9 // highest level cleared
    const val FLAWLESS_BOSS = 10 // boss levels cleared without losing a life
    const val PASSIVES = 11
    const val TUTORIAL = 12
    const val STARS = 13 // derived, never stored
    const val PERFECT = 14 // derived: levels cleared with 3 stars
    const val COUNT = 16
}

/**
 * [ach] false = a quest the player claims in the Quests screen,
 * true = an achievement that unlocks and pays out on its own.
 */
class QuestDef(val id: Int, val ach: Boolean, val name: String, val desc: String, val stat: Int, val target: Int, val gems: Int)

object Quests {
    val ALL = listOf(
        QuestDef(0, false, "First Blood", "Defeat 50 invaders", S.KILLS, 50, 10),
        QuestDef(1, false, "Exterminator", "Defeat 500 invaders", S.KILLS, 500, 30),
        QuestDef(2, false, "Legion Slayer", "Defeat 3000 invaders", S.KILLS, 3000, 100),
        QuestDef(3, false, "Builder", "Build 25 towers", S.BUILT, 25, 10),
        QuestDef(4, false, "Fortress Architect", "Build 250 towers", S.BUILT, 250, 60),
        QuestDef(5, false, "On a Roll", "Win 5 levels", S.WINS, 5, 15),
        QuestDef(6, false, "Conqueror", "Win 40 levels", S.WINS, 40, 80),
        QuestDef(7, false, "Star Collector", "Earn 30 stars", S.STARS, 30, 30),
        QuestDef(8, false, "Star Hoarder", "Earn 150 stars", S.STARS, 150, 120),
        QuestDef(9, false, "Skyhunter", "Defeat 100 flying invaders", S.FLYERS, 100, 25),
        QuestDef(10, false, "Wave Rider", "Clear 100 waves", S.WAVES, 100, 40),
        QuestDef(11, false, "Shopper", "Buy 10 permanent upgrades", S.BOUGHT, 10, 25),

        QuestDef(12, true, "Welcome, Warden", "Finish the tutorial", S.TUTORIAL, 1, 5),
        QuestDef(13, true, "Chapter One", "Defeat your first Sovereign", S.BOSSES, 1, 20),
        QuestDef(14, true, "Half the Seal", "Defeat 5 Sovereigns", S.BOSSES, 5, 60),
        QuestDef(15, true, "Sigil Keeper", "Defeat all 10 Sovereigns", S.BOSSES, 10, 200),
        QuestDef(16, true, "Maxed Out", "Take a tower to its last tier", S.MAXED, 1, 15),
        QuestDef(17, true, "Arsenal", "Take 10 towers to their last tier", S.MAXED, 10, 50),
        QuestDef(18, true, "Flawless Sovereign", "Beat a boss without losing a life", S.FLAWLESS_BOSS, 1, 40),
        QuestDef(19, true, "Perfectionist", "Earn 3 stars on 10 levels", S.PERFECT, 10, 80),
        QuestDef(20, true, "Deep Pockets", "Unlock 5 towers", S.UNLOCKED, 5, 30),
        QuestDef(21, true, "Halfway There", "Clear level 50", S.LEVEL, 50, 50),
        QuestDef(22, true, "Champion of Junshin", "Clear level 100", S.LEVEL, 100, 300),
        QuestDef(23, true, "Specialist", "Choose 5 tower passives", S.PASSIVES, 5, 30)
    )

    /** Achievement banners waiting to be shown by the UI. */
    val pending = ArrayList<String>()

    fun add(stat: Int, n: Int = 1) {
        Save.stat[stat] += n.toLong()
    }

    fun setMax(stat: Int, v: Int) {
        if (v > Save.stat[stat]) Save.stat[stat] = v.toLong()
    }

    private fun perfect(): Int {
        var c = 0
        for (i in 1..MAX_LEVEL) if (Save.stars[i] >= 3) c++
        return c
    }

    fun value(d: QuestDef): Int = when (d.stat) {
        S.STARS -> Save.totalStars()
        S.PERFECT -> perfect()
        S.BOSSES -> { var c = 0; for (k in 1..10) if (Save.stars[k * 10] > 0) c++; c } // distinct Sovereigns beaten
        else -> Save.stat[d.stat].toInt()
    }

    fun done(d: QuestDef): Boolean = value(d) >= d.target
    fun claimed(d: QuestDef): Boolean = ((Save.qFlags shr d.id) and 1L) == 1L

    /** Claims a finished quest; returns true if gems were paid out. */
    fun claim(d: QuestDef): Boolean {
        if (d.ach || claimed(d) || !done(d)) return false
        Save.qFlags = Save.qFlags or (1L shl d.id)
        Save.gems += d.gems
        Save.save()
        return true
    }

    fun claimable(): Int {
        var c = 0
        for (d in ALL) if (!d.ach && done(d) && !claimed(d)) c++
        return c
    }

    /** Pays out any newly earned achievements and queues their banners. Cheap; safe to call often. */
    fun check() {
        var any = false
        for (d in ALL) {
            if (!d.ach || claimed(d) || !done(d)) continue
            Save.qFlags = Save.qFlags or (1L shl d.id)
            Save.gems += d.gems
            pending.add(Lang.s("ui.achievement") + ": " + Lang.questName(d.id) + "  +${d.gems} gems")
            any = true
        }
        if (any) Save.save()
    }

    fun achievementsDone(): Int = ALL.count { it.ach && claimed(it) }
    fun achievementsTotal(): Int = ALL.count { it.ach }
}
