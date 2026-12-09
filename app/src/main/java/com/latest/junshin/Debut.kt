package com.latest.junshin

/** Mira's briefing for a newly appearing enemy. tag: 0 normal, 1 elite, 2 boss. */
class DebutEntry(val level: Int, val name: String, val tag: Int, val text: String) {
    val type: Int get() = ENEMIES.indexOfFirst { it.name == name }
}

object Debut {
    private fun d(l: Int, n: String, t: Int, s: String) = DebutEntry(l, n, t, s)

    val ALL = listOf(
        d(1, "Slime", 0, "Slimes. Soft, slow and plentiful. Any tower handles them, just do not let them pile up."),
        d(2, "Scuttler", 0, "Scuttlers! Fast and fragile. Put a tower on a bend so they stay in range longer."),
        d(3, "Swarmling", 0, "Swarmlings come in huge packs. Splash damage like Cannon or Mortar shreds them."),
        d(4, "Brute", 0, "A Brute. Slow, tough and armored. Weak hits barely scratch it, so bring heavy damage."),
        d(5, "Juggernaut", 1, "That is an ELITE Juggernaut, a mini-boss. Huge health, thick armor, and it costs 3 lives if it leaks. Focus it down."),
        d(6, "Bat", 0, "Bats fly over the road. Ground-only towers cannot touch them, so keep anti-air ready."),
        d(9, "Plated Beetle", 0, "Plated Beetles carry heavy armor. Rapid weak shots do almost nothing, so use high-damage towers."),
        d(10, "Slime King", 2, "The Slime King! He regenerates, splits into slimes and summons his army. Burst him down fast."),
        d(12, "Medic", 0, "Medics heal the enemies around them. Kill them first or the whole squad stays alive."),
        d(15, "Splitter", 0, "Splitters break into smaller copies when they die. Keep damage up so the pieces do not leak."),
        d(18, "Berserker", 0, "Berserkers enrage when hurt and run faster. Finish them quickly or slow them down."),
        d(20, "Magma Titan", 2, "The Magma Titan. Immune to fire, it gains armor and rages as it burns down. Use non-fire damage."),
        d(21, "Warded", 0, "Warded enemies wear a shield that soaks damage first. Break it, then the body falls."),
        d(25, "Drake", 0, "Drakes fly and are immune to burning. Bring real anti-air and skip the flames."),
        d(30, "Juggernaut", 0, "Juggernauts now march in regular squads, not just as elites. Keep your heavy hitters upgraded."),
        d(30, "Frost Lord", 2, "The Frost Lord. Frost cannot slow him, and he pulses shields over his allies. Use raw damage."),
        d(40, "Ember Queen", 2, "The Ember Queen heals, summons and shrugs off poison. If she falls, she comes back once."),
        d(50, "The Depth", 2, "The Depth. It drains your towers, shields itself and summons minions. Stay calm and keep firing."),
        d(52, "Wisp", 0, "Wisps are fast fliers with plenty of health. Do not leave the sky undefended."),
        d(55, "Crusher", 0, "Crushers are armored heavies, and an ELITE one will close the level too. Armor-piercing towers are your friend."),
        d(58, "Hexer", 0, "Hexers heal their allies with dark magic. Target them before the group gets tougher."),
        d(60, "Ashen Colossus", 2, "The Ashen Colossus. Burn-proof, and below a quarter health it takes half damage and runs. Finish it fast."),
        d(64, "Storm", 0, "Storms are fliers with a shield. Strip the shield, then hit the body."),
        d(70, "Voidborn", 2, "The Voidborn phases out of reach, shields itself, heals and summons. Time your big hits when it is solid."),
        d(71, "Shade", 0, "Shades hide from towers that are far away. A Beacon will reveal them, or keep towers close to the road."),
        d(73, "Phantom", 0, "Phantoms phase out and cannot be hit for a moment. Keep firing, damage lands when they return."),
        d(75, "Blinker", 0, "Blinkers teleport down the road, skipping your first defenses. Cover the whole route."),
        d(76, "Warcaller", 0, "Warcallers make allies move 30% faster. Kill them before the squad rushes through."),
        d(78, "Aegis", 0, "Aegis gives nearby allies +3 armor. Take it down first, then the squad gets softer."),
        d(80, "Shardlord", 2, "The Shardlord. Shielded, jamming your towers and calling reinforcements at 75, 50 and 25 percent health."),
        d(81, "Jammer", 0, "Jammers disable the nearest tower with EMP bursts. Kill them before they cripple your line."),
        d(83, "Purifier", 0, "Purifiers wipe the debuffs off their allies. Slow and poison will not stick near them."),
        d(85, "Phoenix", 0, "Phoenixes fly, resist fire and rise once after dying. You have to kill them twice."),
        d(85, "Obsidian Guard", 1, "ELITE Obsidian Guards, two of them. Very heavy armor, and they regenerate if you ignore them."),
        d(88, "Leech", 0, "Leeches slow the fire rate of nearby towers. Keep your range and kill them early."),
        d(90, "Bomber", 0, "Bombers explode when they die and jam towers nearby. Shoot them from far away."),
        d(90, "Tempest Roc", 2, "The Tempest Roc! A flying boss that hastes allies, blinks forward and shields itself. Anti-air only."),
        d(92, "Rustback", 0, "Rustbacks grow more armored over time. Burst them early before the rust sets in."),
        d(95, "Obsidian Guard", 0, "Obsidian Guards now come as regular squads. Damage them steadily or they will regenerate."),
        d(100, "Eclipse Sovereign", 2, "The Eclipse Sovereign. Shield, jamming, phasing, revival and a last stand. Everything you have, Warden.")
    )

    /** One-time commander controls tutorial, spoken by Mira beside him (tag 3: no enemy card). */
    fun commanderTut() = listOf(
        d(0, "", 3, Lang.cmdTut(0)),
        d(0, "", 3, Lang.cmdTut(1)),
        d(0, "", 3, Lang.cmdTut(2))
    )

    private fun idx(e: DebutEntry) = ALL.indexOf(e)

    /** Entries on [level] whose enemy is in [types] and not yet briefed. Marks them as seen. */
    fun collect(level: Int, types: Collection<Int>): List<DebutEntry> {
        val out = ArrayList<DebutEntry>()
        for (e in ALL) {
            if (e.level != level || e.type !in types) continue
            val bit = 1L shl idx(e)
            if (Save.debutSeen and bit != 0L) continue
            Save.debutSeen = Save.debutSeen or bit
            out.add(e)
        }
        if (out.isNotEmpty()) Save.save()
        return out
    }
}
