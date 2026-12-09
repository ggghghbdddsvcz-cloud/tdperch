package com.latest.junshin

/** One spoken line of a cutscene. [who] picks the portrait: MIRA, WARDEN, NARRATOR or an enemy name. */
class StoryLine(val who: String, val text: String, val key: Int = 0)

/**
 * All story text lives here. The campaign is told as ten chapters, one per world:
 * every world opens with a short scene, every boss ends with a finisher cinematic
 * that closes the chapter and teases the next one like the end of an episode.
 */
object Story {
    const val NARR = "NARRATOR"
    const val MIRA = "MIRA"
    const val WARDEN = "WARDEN"

    private fun n(t: String, k: Int = 0) = StoryLine(NARR, t, k)
    private fun m(t: String, k: Int = 0) = StoryLine(MIRA, t, k)
    private fun w(t: String, k: Int = 0) = StoryLine(WARDEN, t, k)

    val CHAPTER_TITLES = arrayOf(
        Lang.s("story.3"), Lang.s("story.4"), Lang.s("story.5"), Lang.s("story.6"), Lang.s("story.7"),
        Lang.s("story.8"), Lang.s("story.9"), Lang.s("story.10"), Lang.s("story.11"), Lang.s("story.12")
    )

    val CHAPTER_PLACES = arrayOf(
        Lang.s("story.13"), Lang.s("story.14"), Lang.s("story.15"), Lang.s("story.16"), Lang.s("story.17"),
        Lang.s("story.18"), Lang.s("story.19"), Lang.s("story.20"), Lang.s("story.21"), Lang.s("story.22")
    )

    /** Shown once, before the very first level. */
    val PROLOGUE = listOf(
        n(Lang.s("story.23"), 23),
        n(Lang.s("story.24"), 24),
        n(Lang.s("story.25"), 25),
        m(Lang.s("story.26"), 26),
        w(Lang.s("story.27"), 27),
        m(Lang.s("story.28"), 28)
    )

    private val INTROS = arrayOf(
        listOf(
            m(Lang.s("story.29"), 29),
            m(Lang.s("story.30"), 30)
        ),
        listOf(
            m(Lang.s("story.31")),
            w(Lang.s("story.32")),
            m(Lang.s("story.33"))
        ),
        listOf(
            m(Lang.s("story.34")),
            m(Lang.s("story.35"))
        ),
        listOf(
            m(Lang.s("story.36")),
            w(Lang.s("story.37"))
        ),
        listOf(
            m(Lang.s("story.38")),
            m(Lang.s("story.39"))
        ),
        listOf(
            m(Lang.s("story.40")),
            m(Lang.s("story.41"))
        ),
        listOf(
            m(Lang.s("story.42")),
            w(Lang.s("story.43")),
            m(Lang.s("story.44"))
        ),
        listOf(
            m(Lang.s("story.45")),
            m(Lang.s("story.46"))
        ),
        listOf(
            m(Lang.s("story.47")),
            w(Lang.s("story.48")),
            m(Lang.s("story.49"))
        ),
        listOf(
            m(Lang.s("story.50")),
            m(Lang.s("story.51")),
            w(Lang.s("story.52"))
        )
    )

    fun intro(world: Int): List<StoryLine> =
        if (world == 0) PROLOGUE + INTROS[0] else INTROS[world.coerceIn(0, 9)]

    /** Lines spoken during the boss finisher (after the boss dissolves). */
    private val OUTROS = arrayOf(
        listOf(
            StoryLine("Slime King", Lang.s("story.54"), 54),
            m(Lang.s("story.55"), 55)
        ),
        listOf(
            StoryLine("Magma Titan", Lang.s("story.57")),
            m(Lang.s("story.58"))
        ),
        listOf(
            StoryLine("Frost Lord", Lang.s("story.60")),
            m(Lang.s("story.61"))
        ),
        listOf(
            StoryLine("Ember Queen", Lang.s("story.63")),
            m(Lang.s("story.64"))
        ),
        listOf(
            StoryLine("The Depth", Lang.s("story.66")),
            m(Lang.s("story.67"))
        ),
        listOf(
            StoryLine("Ashen Colossus", Lang.s("story.69")),
            m(Lang.s("story.70"))
        ),
        listOf(
            StoryLine("Voidborn", Lang.s("story.72")),
            m(Lang.s("story.73"))
        ),
        listOf(
            StoryLine("Shardlord", Lang.s("story.75")),
            m(Lang.s("story.76"))
        ),
        listOf(
            StoryLine("Tempest Roc", Lang.s("story.78")),
            m(Lang.s("story.79"))
        ),
        listOf(
            StoryLine("Eclipse Sovereign", Lang.s("story.81")),
            w(Lang.s("story.82")),
            m(Lang.s("story.83")),
            n(Lang.s("story.84"))
        )
    )

    fun outro(world: Int): List<StoryLine> = OUTROS[world.coerceIn(0, 9)]

    /** Teaser shown on the closing card of a chapter, like the cliffhanger at the end of an episode. */
    val TEASERS = arrayOf(
        Lang.s("story.85"),
        Lang.s("story.86"),
        Lang.s("story.87"),
        Lang.s("story.88"),
        Lang.s("story.89"),
        Lang.s("story.90"),
        Lang.s("story.91"),
        Lang.s("story.92"),
        Lang.s("story.93"),
        Lang.s("story.94")
    )

    /** Radio chatter from Mira, shown under the HUD when a level begins. */
    private val RADIO = arrayOf(
        arrayOf(Lang.s("story.95"), Lang.s("story.96"), Lang.s("story.97")),
        arrayOf(Lang.s("story.98"), Lang.s("story.99"), Lang.s("story.100")),
        arrayOf(Lang.s("story.101"), Lang.s("story.102"), Lang.s("story.103")),
        arrayOf(Lang.s("story.104"), Lang.s("story.105"), Lang.s("story.106")),
        arrayOf(Lang.s("story.107"), Lang.s("story.108"), Lang.s("story.109")),
        arrayOf(Lang.s("story.110"), Lang.s("story.111"), Lang.s("story.112")),
        arrayOf(Lang.s("story.113"), Lang.s("story.114"), Lang.s("story.115")),
        arrayOf(Lang.s("story.116"), Lang.s("story.117"), Lang.s("story.118")),
        arrayOf(Lang.s("story.119"), Lang.s("story.120"), Lang.s("story.121")),
        arrayOf(Lang.s("story.122"), Lang.s("story.123"), Lang.s("story.124"))
    )
    private val BOSS_RADIO = arrayOf(
        Lang.s("story.125"),
        Lang.s("story.126"),
        Lang.s("story.127"),
        Lang.s("story.128"),
        Lang.s("story.129"),
        Lang.s("story.130"),
        Lang.s("story.131"),
        Lang.s("story.132"),
        Lang.s("story.133"),
        Lang.s("story.134")
    )

    fun radio(level: Int): String {
        val world = ((level - 1) / 10).coerceIn(0, 9)
        val k = (level - 1) % 10 + 1
        return when (k) {
            10 -> BOSS_RADIO[world]
            1 -> RADIO[world][0]
            4 -> RADIO[world][1]
            7 -> RADIO[world][2]
            else -> ""
        }
    }
}
