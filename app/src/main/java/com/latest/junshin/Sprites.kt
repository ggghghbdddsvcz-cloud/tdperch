package com.latest.junshin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/** Turns text-based pixel art into crisp scaled bitmaps. '.' (or any unmapped char) is transparent. */
object Pix {
    /** Sprite bitmaps hold this many pixels per on-screen unit. */
    const val RES = 2

    /** [detail] is grid cells per on-screen art pixel: 2 for the hand-redrawn sprites. */
    fun make(rows: List<String>, pal: Map<Char, Int>, scale: Int, detail: Int = 1): Bitmap {
        val s = scale * RES / detail
        val h = rows.size
        val w = rows.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w * s, h * s, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint()
        for (y in 0 until h) {
            val row = rows[y]
            for (x in row.indices) {
                val colr = pal[row[x]] ?: continue
                p.color = colr
                c.drawRect(
                    (x * s).toFloat(), (y * s).toFloat(),
                    ((x + 1) * s).toFloat(), ((y + 1) * s).toFloat(), p
                )
            }
        }
        return bmp
    }

    fun shade(c: Int, f: Float): Int {
        val r = (Color.red(c) * f).toInt().coerceIn(0, 255)
        val g = (Color.green(c) * f).toInt().coerceIn(0, 255)
        val b = (Color.blue(c) * f).toInt().coerceIn(0, 255)
        return Color.argb(255, r, g, b)
    }

    fun lighten(c: Int, f: Float): Int {
        val r = (Color.red(c) + (255 - Color.red(c)) * f).toInt().coerceIn(0, 255)
        val g = (Color.green(c) + (255 - Color.green(c)) * f).toInt().coerceIn(0, 255)
        val b = (Color.blue(c) + (255 - Color.blue(c)) * f).toInt().coerceIn(0, 255)
        return Color.argb(255, r, g, b)
    }

    fun palette(base: Int): Map<Char, Int> = mapOf(
        'k' to col(0xFF15131F),
        'w' to col(0xFFF4F4F4),
        'a' to base,
        'b' to shade(base, 0.68f),
        'c' to lighten(base, 0.45f),
        'g' to col(0xFF9AA0B5),
        'd' to col(0xFF55596E),
        'y' to col(0xFFFFD84A),
        'r' to col(0xFFE0453A),
        'o' to col(0xFF8B5A2B)
    )
}

object Sprites {
    // ---------------------------------------------------------------- enemies (12x12)
    private val SLIME_A = listOf(
        "........................", "........................", "........................", "........................",
        "........................", "........................", "........kkkkkkkk........", "......kkaaaaaaaakk......",
        ".....kaccaaaaaaaaak.....", "....kacwwcaaaaaaaaak....", "...kacwcaaaaaaaaaaaak...", "...kaaaaaaaaaaaaaaaak...",
        "..kaaawwaaaaaaaawwaaak..", "..kaawwwwaaaaaawwwwaak..", "..kaawkkwaaaaaawkkwaak..", ".kaaawkkwaaaaaawkkwaaak.",
        ".kaaaawwaaaaaaaawwaaaak.", ".kaaaaaaakaaaakaaaaaaak.", ".kaaaaaaaakkkkaaaaaaaak.", ".kaaaaaaaaaaaaaaaaaaaak.",
        ".kbaaaaaaaaaaaaaaaaaabk.", ".kbbbaaaaaaaaaaaaaabbbk.", "..kbbbbbbbbbbbbbbbbbbk..", "...kkkkkkkkkkkkkkkkkk..."
    )
    private val SLIME_B = listOf(
        "........................", "........................", "........................", "........................",
        "........................", "........................", "........................", "........................",
        "........kkkkkkkk........", ".....kaccaaaaaaaaak.....", "....kacwwcaaaaaaaaak....", "...kaaaaaaaaaaaaaaaak...",
        "..kaaawwaaaaaaaawwaaak..", "..kaawwwwaaaaaawwwwaak..", "..kaawkkwaaaaaawkkwaak..", ".kaaawkkwaaaaaawkkwaaak.",
        ".kaaaawwaaaaaaaawwaaaak.", ".kaaaaaaakaaaakaaaaaaak.", ".kaaaaaaaakkkkaaaaaaaak.", ".kaaaaaaaaaaaaaaaaaaaak.",
        ".kbaaaaaaaaaaaaaaaaaabk.", ".kbbbaaaaaaaaaaaaaabbbk.", "..kbbbbbbbbbbbbbbbbbbk..", "...kkkkkkkkkkkkkkkkkk..."
    )
    private val BUG_A = listOf(
        "........................", "........................", "........................", ".......k........k.......",
        "......kkk......kkk......", ".......kkk....kkk.......", "........kkkkkkkk........", "......kkcccccccckk......",
        ".....kccaaaaaaaacck.....", "....kcaaaaaaaaaaaack....", "...kcaaaaaaaaaaaaaack...", "..kcaaaaaaaaaaaaaaaack..",
        "..kcaaawwaaaaaawwaaabk..", "kkkcaaawkaaaaaakgaaabkkk", "kkkkaaawkaaaaaakgaaakkkk", "kkkcaakkkkkkkkkkkkaabkkk",
        "...kckaaaaaaaaaaaakbk...", "....kkabbbbbbbbbbbkk....", "....kkabbbbbbbbbbbkk....", "...kkkkkkkkkkkkkkkkkk...",
        "...kkk.kkkkkkkkkk.kkk...", "..kkk.kkk......kkk.kkk..", "..kkk.kkk......kkk.kkk..", ".kkk..kkk......kkk..kkk."
    )
    private val BUG_B = listOf(
        "........................", "........................", "........................", "........................",
        ".......k........k.......", "......kkk......kkk......", ".......kkk....kkk.......", "........kkkkkkkk........",
        "......kkcccccccckk......", ".....kccaaaaaaaacck.....", "....kcaaaaaaaaaaaack....", "...kcaaaaaaaaaaaaaack...",
        "..kcaaaaaaaaaaaaaaaack..", "..kcaaawwaaaaaawwaaabk..", "kkkcaaawkaaaaaakgaaabkkk", "kkkkaaawkaaaaaakgaaakkkk",
        "...kckaaaaaaaaaaaakbk...", "....kkabbbbbbbbbbbkk....", "....kkabbbbbbbbbbbkk....", "...kkkkkkkkkkkkkkkkkk...",
        "...kkk.kkkkkkkkkk.kkk...", "..kkk.kkk......kkk.kkk..", "..kkk.kkk......kkk.kkk..", ".kkk..kkk......kkk..kkk."
    )
    private val GOLEM = listOf(
        "........................", "........................", "......kkkkkkkkkkkk......", ".....kccccaaaacccck.....",
        ".....kcaaaaaaaaaack.....", ".....kakkkkkkkkkkak.....", ".....kakyykbbkyykak.....", ".....kakwykbbkywkak.....",
        ".....kaakkaaaakkaak.....", "..kkkkkaaaaaaaaaakkkkk..", ".kcccakkkkkkkkkkkkaccck.", "kcaaaakcccccccccckaaaack",
        "kcaaaakcaaakkaaackaaaack", "kaaaabkcaakwwkaackbaaaak", "kbaabbkaaakyykaaakbbaabk", ".kkkkk.kaakkkkaak.kkkkk.",
        "kccaak.kbbbbbbbbk.kaacck", "kcaaak.kkkkkkkkkk.kaaack", "kaaabk.kddddddddk.kbaaak", "kbbbbk.kaak..kaak.kbbbbk",
        ".kkkk.kcaak..kaack.kkkk.", "......kaaak..kaaak......", ".....kbbbbk..kbbbbk.....", ".....kkkkkk..kkkkkk....."
    )
    private val BAT_A = listOf(
        "........................", "k......................k", "kk.......k....k.......kk", "kck......kk..kk......kck",
        "kack.....kakkak.....kcak", "kaack...kaaaaaak...kcaak", "kaaack.kaaaaaaaak.kcaaak", "kaaaackaaaaaaaaaakcaaaak",
        "kabaaakawwaaaawwakaaabak", "kbkbaakawkaaaakwakaabkbk", "kk.kbakaaaaaaaaaakabk.kk", "k...kkkaaaaaaaaaakkk...k",
        ".......kaawkkwaak.......", "........kawkkwak........", ".........kkkkkk.........", "........kk....kk........",
        "........................", "........................"
    )
    private val BAT_B = listOf(
        "........................", "........................", ".........k....k.........", "k........kk..kk........k",
        "kk.......kakkak.......kk", "kck.....kaaaaaak.....kck", "kack...kaaaaaaaak...kcak", "kaack.kaaaaaaaaaak.kcaak",
        "kaaackkawwaaaawwakkcaaak", "kaaaackawkaaaakwakcaaaak", "kabaaakaaaaaaaaaakaaabak", "kbkbaakaaaaaaaaaakaabkbk",
        "kk.kba.kaawkkwaak.abk.kk", "k...kk..kawkkwak..kk...k", ".........kkkkkk.........", "........kk....kk........",
        "........................", "........................"
    )
    private val BERSERKER_A = listOf(
        "........y......y........", ".......yy..yy..yy.......", "..w....yry.yy.yry....w..", "..ww..yrryyyyyyrry..ww..",
        "..kwkkkkkkkkkkkkkkkkwk..", "..kwwkaaaaaaaaaaaakwwk..", "...kwaaaaaaaaaaaaaawk...", "..kaaaaaaaaaaaaaaaaaak..",
        ".kaaaaaaaaaaaaaaaaaaaak.", ".kakkaaaaaaaaaaaaaakkak.", ".kaakkkaaaaaaaaaakkkaak.", ".kaayyykkaaaaaakkyyyaak.",
        ".kaaaykyyakaakayykyaaak.", ".kaaayyyaaaaaaaayyyaaak.", ".kaaaaaaaakkkkaaaaaaaak.", ".kbaaaaaaaaaaaaaaaaaabk.",
        ".kbakkkkkkkkkkkkkkkkabk.", ".kbakwwkkwwkkwwkkwwkabk.", "..kbkkwkkkwkkwkkkwkkbk..", "..kbkkkkkkkkkkkkkkkkbk..",
        "..kbkwkkwwkkkkwwkkwkbk..", "...kbkkkkkkkkkkkkkkbk...", "....kbbbbbbbbbbbbbbk....", ".....kkkkkkkkkkkkkk....."
    )
    private val BERSERKER_B = listOf(
        "........r......r........", ".......rr..rr..rr.......", "..w....ryr.rr.ryr....w..", "..ww..ryyrrrrrryyr..ww..",
        "..kwkkkkkkkkkkkkkkkkwk..", "..kwwkaaaaaaaaaaaakwwk..", "...kwaaaaaaaaaaaaaawk...", "..kaaaaaaaaaaaaaaaaaak..",
        ".kaaaaaaaaaaaaaaaaaaaak.", ".kakkaaaaaaaaaaaaaakkak.", ".kaakkkaaaaaaaaaakkkaak.", ".kaayyykkaaaaaakkyyyaak.",
        ".kaaaykyyakaakayykyaaak.", ".kaaayyyaaaaaaaayyyaaak.", ".kaaaaaaaakkkkaaaaaaaak.", ".kbaaaaaaaaaaaaaaaaaabk.",
        ".kbakkkkkkkkkkkkkkkkabk.", ".kbakwwkkwwkkwwkkwwkabk.", "..kbkkwkkkwkkwkkkwkkbk..", "..kbkkkkkkkkkkkkkkkkbk..",
        "..kbkwkkwwkkkkwwkkwkbk..", "...kbkkkkkkkkkkkkkkbk...", "....kbbbbbbbbbbbbbbk....", ".....kkkkkkkkkkkkkk....."
    )
    private val BERSERKER_C = listOf(
        "........w......w........", ".......ww..ww..ww.......", "..w....yry.yy.yry....w..", "..ww..yrryyyyyyrry..ww..",
        "..kwkkkkkkkkkkkkkkkkwk..", "..kwwkaaaaaaaaaaaakwwk..", "...kwaaaaaaaaaaaaaawk...", "..kaaaaaaaaaaaaaaaaaak..",
        ".kaaaaaaaaaaaaaaaaaaaak.", ".kakkaaaaaaaaaaaaaakkak.", ".kaakkkaaaaaaaaaakkkaak.", ".kaayyykkaaaaaakkyyyaak.",
        ".kaaaykyyakaakayykyaaak.", ".kaaayyyaaaaaaaayyyaaak.", ".kaaaaaaaakkkkaaaaaaaak.", ".kbaaaaaaaaaaaaaaaaaabk.",
        ".kbakkkkkkkkkkkkkkkkabk.", ".kbakwwkkwwkkwwkkwwkabk.", "..kbkkwkkkwkkwkkkwkkbk..", "..kbkkkkkkkkkkkkkkkkbk..",
        "..kbkwkkwwkkkkwwkkwkbk..", "...kbkkkkkkkkkkkkkkbk...", "....kbbbbbbbbbbbbbbk....", ".....kkkkkkkkkkkkkk....."
    )
    private val BERSERKER_D = listOf(
        "........r......r........", ".......rr..rr..rr.......", "..w....yry.yy.yry....w..", "..ww..yrryyyyyyrry..ww..",
        "..kwkkkkkkkkkkkkkkkkwk..", "..kwwkaaaaaaaaaaaakwwk..", "...kwaaaaaaaaaaaaaawk...", "..kaaaaaaaaaaaaaaaaaak..",
        ".kaaaaaaaaaaaaaaaaaaaak.", ".kakkaaaaaaaaaaaaaakkak.", ".kaakkkaaaaaaaaaakkkaak.", ".kaayyykkaaaaaakkyyyaak.",
        ".kaaaykyyakaakayykyaaak.", ".kaaayyyaaaaaaaayyyaaak.", ".kaaaaaaaakkkkaaaaaaaak.", ".kbaaaaaaaaaaaaaaaaaabk.",
        ".kbakkkkkkkkkkkkkkkkabk.", ".kbakwwkkwwkkwwkkwwkabk.", "..kbkkwkkkwkkwkkkwkkbk..", "..kbkkkkkkkkkkkkkkkkbk..",
        "..kbkwkkwwkkkkwwkkwkbk..", "...kbkkkkkkkkkkkkkkbk...", "....kbbbbbbbbbbbbbbk....", ".....kkkkkkkkkkkkkk....."
    )
    private val ORB = listOf(
        "........................", "........kkkkkkkk........", "......kkcccccccckk......", ".....kccaaayyaaacck.....",
        "....kcaaakkyykkaaack....", "...kcaaakwwwwwwkaaack...", "..kcaaakwccccccwkaaack..", ".kcaaakwcckkkkccwkaaack.",
        ".kcaakwcckwwwwkccwkaabk.", "kcaakwcckwwwwwwkccwkaack", "kcaakwckwwwwwwwwkcakaabk", "kcaakwckwwwwwwwgkcakaabk",
        "kcaakwckwwwwwwwgkcakaabk", "kcaakwcckwwwwwgkccakaabk", ".kcaakwcckwgggkccakaabk.", ".kcaaakwcckkkkccakaaabk.",
        "..kcaaakwccccccakaaabk..", "...kcaaaawaaaaaaaaabk...", "....kabbbkkkkkkabbbk....", ".....kcbaaaaaaaabbk.....",
        "......kkcbbbbbbbkk......", "........kkkkkkkk........", "........................", "........................"
    )
    private val BOSS = listOf(
        "...k................k...", "..kwk..............kwk..", "..kwwk............kwgk..", "..kwgk............kwgk..",
        "..kwwwk.kkkkkkkk.kwwgk..", "...kwgkkcccccccckkwgk...", "...kwkccaaaaaaaacckgk...", "...kkcaaaaaaaaaaaackk...",
        "...kcaaaaaaaaaaaaaack...", "..kcaaaaaaaaaaaaaaaack..", "..kcaawkwaaaaaawkwaabk..", ".kcaaawkoaaaaaawkoaaack.",
        ".kcaaaaaaaaaaaaaaaaaabk.", ".kcaaaaaaaaaaaaaaaaaabk.", ".kcaaaaaaaaaaaaaaaaaabk.", ".kcaaakkkkkkkkkkkkaaabk.",
        "..kcakkwwkkkkkkwwkkabk..", "..kcakkwwkkkkkkwwkkabk..", "...kckkkkkkkkkkkkkkbk...", "...kkkkkkkkkkkkkkkkkk...",
        "..kaaaaaakaaaakaaaaaak..", "..kabbbbbkbbbbkabbbbbk..", "..kabbbbbkkkkkkabbbbbk..", "...kkkkkk......kkkkkk..."
    )

    // ---- reworked silhouettes (see AUDIT.md): one body per role
    private val MEDIC_A = listOf(
        "........................", "........kkkkkkkk........", "......kkwwwwwwwwkk......", ".....kwwwwwwwwwwwwk.....",
        "....kwwwwwrrrrwwwwwk....", "....kwwwrrrrrrrrwwwk....", "....kwwwrrrrrrrrwwwk....", "....kwwwwwrrrrwwwwwk....",
        "....kwkkkkkkkkkkkkwk....", "....kkaaaaaaaaaaaakk....", "....kaakwaaaaaawkaak....", "....kaakkaaaaaakkaak....",
        "....kbaaaaakkaaaaabk....", ".....kbaaaaaaaaaabk.....", "....kkkkkkkkkkkkkkkk....", "..kkwwwwwwwwwwwwwwwwkk..",
        ".kwwkgwwwwrrrrwwwwgkwwk.", ".kwgkgwwrrrrrrrrwwgkgwk.", ".kaakgwwwwrrrrwwwwgkaak.", "..kkkgwwwwwwwwwwwwgkkk..",
        ".....kcccccccccccck.....", ".....kaaakkkkkkaaak.....", ".....kbbbk....kbbbk.....", ".....kkkkk....kkkkk....."
    )
    private val MEDIC_B = listOf(
        "........................", "........kkkkkkkk........", "......kkwwwwwwwwkk......", ".....kwwwwwwwwwwwwk.....",
        "....kwwwwwrrrrwwwwwk....", "....kwwwrrrrrrrrwwwk....", "....kwwwrrrrrrrrwwwk....", "....kwwwwwrrrrwwwwwk....",
        "....kwkkkkkkkkkkkkwk....", "....kkaaaaaaaaaaaakk....", "....kaakwaaaaaawkaak....", "....kaakkaaaaaakkaak....",
        "....kbaaaaakkaaaaabk....", ".....kbaaaaaaaaaabk.....", "....kkkkkkkkkkkkkkkk....", "..kkwwwwwwwwwwwwwwwwkk..",
        ".kwwkgwwwwrrrrwwwwgkwwk.", ".kwgkgwwrrrrrrrrwwgkgwk.", ".kaakgwwwwrrrrwwwwgkaak.", "..kkkgwwwwwwwwwwwwgkkk..",
        "....kcccccccccccccck....", "....kaaakkkkkkkkaaak....", "....kbbbk......kbbbk....", "....kkkkk......kkkkk...."
    )
    private val WARDED_A = listOf(
        ".kkkkkkkkkkkkkkkkkkkkkk.", "kwwwwwwwwwwwwwwwwwwwwwwk", "kwggggggggggggggggggggdk", "kwgyykkkkkkkkkkkkkkyygdk",
        "kwgyyccccccccccccccyygdk", "kwgkcaaaaaaaaaaaaaabkgdk", "kwgkcaaaakkkkkkaaaabkgdk", "kwgkcaakkwwwwwwkkaabkgdk",
        "kwgkcakwwwwwwwwwwkabkgdk", ".kwgkkwwwwkkkkwwwwkkgdk.", ".kwgkkwwwwkkkkwwwgkkgdk.", "..kwgkwwwwkkkkwwwgkgdk..",
        "..kwgkkwgwwwwwwggkkgdk..", "...kwgkkkwgggggkkkgdk...", "...kwgkcakkkkkkabkgdk...", "....kwgkcaaaaaabkgdk....",
        "....kwggkcaaaabkggdk....", ".....kwggkcaabkggdk.....", "......kwggkcbkggdk......", ".......kwggkkggdk.......",
        "........kwggggdk........", ".........kwggdk.........", "..........kwdk..........", "...........kk..........."
    )
    private val WARDED_B = listOf(
        "........................", ".kkkkkkkkkkkkkkkkkkkkkk.", "kwwwwwwwwwwwwwwwwwwwwwwk", "kwggggggggggggggggggggdk",
        "kwgyykkkkkkkkkkkkkkyygdk", "kwgyyccccccccccccccyygdk", "kwgkcaaaaaaaaaaaaaabkgdk", "kwgkcaaaakkkkkkaaaabkgdk",
        "kwgkcaakkwwwwwwkkaabkgdk", "kwgkcakwwwwwwwwwwkabkgdk", ".kwgkkwwwwkkkkwwwwkkgdk.", ".kwgkkwwwwkkkkwwwgkkgdk.",
        "..kwgkwwwwkkkkwwwgkgdk..", "..kwgkkwgwwwwwwggkkgdk..", "...kwgkkkwgggggkkkgdk...", "...kwgkcakkkkkkabkgdk...",
        "....kwggkcaaaabkggdk....", ".....kwggkcaabkggdk.....", "......kwggkcbkggdk......", ".......kwggkkggdk.......",
        "........kwggggdk........", ".........kwggdk.........", "..........kwdk..........", "...........kk..........."
    )
    private val HEXER_A = listOf(
        "........kkkkk...............", "......kkccccckk........kkk..", ".....kccaaaaacck......kwwwk.", "....kcaakkkkkaack....kwwccwk",
        "....kcakkkkkkkabk....kwcccak", "...kcakkkkkkkkkack...kwcccak", "...kckkkrrkkrrkkbk....kwaak.", "...kckkkrrkkrrkkbk.....kkk..",
        "....kkkkkkkkkkkkk......kok..", "....kckkkkkkkkkbk......kok..", "....kkckkkkkkkbkk.....kok...", "....kckkkkkkkkkbk.....kok...",
        "....kcaakkkkkaabk.....kok...", "...kcaaaaaaaaaaack....kok...", "...kcaayyyyyyyaabk....kok...", "...kcaaaaaaaaaaabk....kok...",
        "...kcaaaaaaaaaaabk....kok...", "..kcaaaaaaaaaaaaack...kok...", "..kkkkkkkkkkkkkkkkk..kok....", "..kaaaaaaaaaaaaaaak..kok....",
        ".kkabbbbbbbbbbbbbbkk.kok....", ".kkabbbbbbbbbbbbbbkk.kok....", "..kabbbbbbbbbbbbbbk...k.....", "...kkkkkkkkkkkkkkk.........."
    )
    private val HEXER_B = listOf(
        "............................", "........kkkkk...............", "......kkccccckk........kkk..", ".....kccaaaaacck......kwwwk.",
        "....kcaakkkkkaack....kwwccwk", "....kcakkkkkkkabk....kwcccak", "...kcakkkkkkkkkack...kwcccak", "...kckkkrrkkrrkkbk....kwaak.",
        "...kckkkrrkkrrkkbk.....kkk..", "....kkkkkkkkkkkkk......kok..", "....kckkkkkkkkkbk......kok..", "....kkckkkkkkkbkk.....kok...",
        "....kckkkkkkkkkbk.....kok...", "....kcaakkkkkaabk.....kok...", "...kcaaaaaaaaaaack....kok...", "...kcaayyyyyyyaabk....kok...",
        "...kcaaaaaaaaaaabk....kok...", "..kcaaaaaaaaaaaaack...kok...", "..kkkkkkkkkkkkkkkkk..kok....", "..kaaaaaaaaaaaaaaak..kok....",
        ".kkabbbbbbbbbbbbbbkk.kok....", ".kkabbbbbbbbbbbbbbkk.kok....", "..kabbbbbbbbbbbbbbk...k.....", "...kkkkkkkkkkkkkkk.........."
    )
    private val HEXER_C = listOf(
        "........kkkkk...............", "......kkccccckk........kkk..", ".....kccaaaaacck......kwwwk.", "....kcaakkkkkaack....kwwccwk",
        "....kcakkkkkkkabk....kwcccak", "...kcakkkkkkkkkack...kwcccak", "...kckkkrrkkrrkkbk....kwaak.", "...kckkkrrkkrrkkbk.....kkk..",
        "....kkkkkkkkkkkkk......kok..", "....kckkkkkkkkkbk......kok..", "....kkckkkkkkkbkk.....kok...", "....kckkkkkkkkkbk.....kok...",
        "....kcaakkkkkaabk.....kok...", "...kcaaaaaaaaaaack....kok...", "...kcaayyyyyyyaabk....kok...", "...kcaaaaaaaaaaabk....kok...",
        "...kcaaaaaaaaaaabk....kok...", "..kcaaaaaaaaaaaaack...kok...", "..kkkkkkkkkkkkkkkkk..kok....", "..kaaaaaaaaaaaaaaak..kok....",
        ".kkabbbbbbbbbbbbbbkk.kok....", ".kkabbbbbbbbbbbbbbkk.kok....", "..kabbbbbbbbbbbbbbk...k.....", "...kkkkkkkkkkkkkkk.........."
    )
    private val HEXER_D = listOf(
        "............................", "........kkkkk...............", "......kkccccckk........kkk..", ".....kccaaaaacck......kwwwk.",
        "....kcaakkkkkaack....kwwccwk", "....kcakkkkkkkabk....kwcccak", "...kcakkkkkkkkkack...kwcccak", "...kckkkrrkkrrkkbk....kwaak.",
        "...kckkkrrkkrrkkbk.....kkk..", "....kkkkkkkkkkkkk......kok..", "....kckkkkkkkkkbk......kok..", "....kkckkkkkkkbkk.....kok...",
        "....kckkkkkkkkkbk.....kok...", "....kcaakkkkkaabk.....kok...", "...kcaaaaaaaaaaack....kok...", "...kcaayyyyyyyaabk....kok...",
        "...kcaaaaaaaaaaabk....kok...", "..kcaaaaaaaaaaaaack...kok...", "..kkkkkkkkkkkkkkkkk..kok....", "..kaaaaaaaaaaaaaaak..kok....",
        ".kkabbbbbbbbbbbbbbkk.kok....", ".kkabbbbbbbbbbbbbbkk.kok....", "..kabbbbbbbbbbbbbbk...k.....", "...kkkkkkkkkkkkkkk.........."
    )
    private val DRAKE_A = listOf(
        "k..........................k", "ckk......................kkc", "ccckk........kk........kkccb", "kcacck.....kkcckk.....kccabk",
        "kcaaackk.kkccaacckk.kkcaaabk", "kcaaaacckccaaaaaacckccaaaabk", "kcaaaaaakcykaaaakybkaaaaaabk", ".kcaaaaakcykaaaakybkaaaaabk.",
        ".kcaaaaakcaakkkkaabkaaaaabk.", ".kcbbaaakckkaaaakkbkaaabbbk.", "..kkkcbbkkaabbbbaakkbbbkkk..", ".....kkkkkabbbbbbbkkkkk.....",
        "........kabbbbbbbbak........", "........kabbbbbbbbbk........", "........kabkkkkkkbbk........", ".........kkcccccckk.........",
        ".........kcabkkcack.........", "........kcaabkkcaack........", ".......kcaabkkkkcaack.......", ".......krrrbk..kcrrrk.......",
        ".......krrrk....krrrk.......", "........kkk......kkk........"
    )
    private val DRAKE_B = listOf(
        "............................", "k..........................k", "ckk......................kkc", "ccckk........kk........kkccb",
        "kcacck.....kkcckk.....kccabk", "kcaaackk.kkccaacckk.kkcaaabk", "kcaaaacckccaaaaaacckccaaaabk", "kcaaaaaakcykaaaakybkaaaaaabk",
        ".kcaaaaakcykaaaakybkaaaaabk.", ".kcaaaaakcaakkkkaabkaaaaabk.", ".kcbbaaakckkaaaakkbkaaabbbk.", "..kkkcbbkkaabbbbaakkbbbkkk..",
        ".....kkkkkabbbbbbbkkkkk.....", "........kabbbbbbbbak........", "........kabbbbbbbbbk........", ".........kkcccccckk.........",
        ".........kcabkkcack.........", "........kcaabkkcaack........", ".......kcaabkkkkcaack.......", ".......krrrbk..kcrrrk.......",
        ".......krrrk....krrrk.......", "........kkk......kkk........"
    )
    private val STORM_A = listOf(
        ".........kkkkkk.........", "......kkkwwwwwwkkk......", "....kkkwwccccccwwkkk....", "...kwkwccccccccccwkwk...",
        "..kwckwccccccccccakcwk..", "..kwkwccccccccccccwkak..", ".kwckwccccccccccccakcwk.", ".kkkkkkkkkkkkkkkkkkkkkk.",
        ".kwwwwwkwwwwwwwwkwwwwwk.", ".kwcccwkoccccccwkocccak.", ".kwkkkkkkkkkkkkkkkkkkak.", ".kkcccccccccccccccccckk.",
        ".kkcaaaaaaaaaaaaaaaabkk.", "..kcbbbbbbbbbbbbbbbbbk..", "...kkkkkkkkyykkkkkkkk...", "......kkkkykkykkkk......",
        "........kykkkkyk........", ".......kyyyyyyyyk.......", "........kkykkykk........", "........kyk..kyk........",
        ".......kyk....kyk.......", "......kyk......kyk......"
    )
    private val STORM_B = listOf(
        "........................", ".........kkkkkk.........", "......kkkwwwwwwkkk......", "....kkkwwccccccwwkkk....",
        "...kwkwccccccccccwkwk...", "..kwckwccccccccccakcwk..", "..kwkwccccccccccccwkak..", ".kwckwccccccccccccakcwk.",
        ".kkkkkkkkkkkkkkkkkkkkkk.", ".kwwwwwkwwwwwwwwkwwwwwk.", ".kwcccwkoccccccwkocccak.", ".kwkkkkkkkkkkkkkkkkkkak.",
        ".kkcccccccccccccccccckk.", ".kkcaaaaaaaaaaaaaaaabkk.", "..kcbbbbbbbbbbbbbbbbbk..", "......kkkkykkykkkk......",
        "........kykkkkyk........", ".......kyyyyyyyyk.......", "........kkykkykk........", "........kyk..kyk........",
        ".......kyk....kyk.......", "......kyk......kyk......"
    )
    private val WISP_A = listOf(
        ".............k..........", "............kck.........", "...........kcack........", "...........kcaack.......",
        "..........kcaaabk.......", "..........kcaaaack......", ".........kcaakaaack.....", ".........kcakwkaaack....",
        "........kcakwcwkaabk....", ".......kcakwcccwkaack...", ".....kkcakwccccakaaack..", "....kccakwccccccwkaabk..",
        "...kcaakwwwcccwwcwkabk..", "...kcakwcwkcccwkcakabk..", "...kcakwcwkcccwkakabk...", "....kcakwcccccccakabk...",
        "....kcakwccccccakaabk...", "....kcakwaaaaaaakaabk...", "....kcbakkkkkkkkaabbk...", "....kkwcbbaaaaabbbkk....",
        "...kwwcwkkcbabbkkk......", ".kkwaaaawwkkckk.........", "kwwkkkkkkk..k...........", ".kk....................."
    )
    private val WISP_B = listOf(
        "........................", ".............k..........", "............kck.........", "...........kcack........",
        "...........kcaack.......", "..........kcaaabk.......", "..........kcaaaack......", ".........kcaakaaack.....",
        ".........kcakwkaaack....", "........kcakwcwkaabk....", ".......kcakwcccwkaack...", ".....kkcakwccccakaaack..",
        "....kccakwccccccwkaabk..", "...kcaakwwwcccwwcwkabk..", "...kcakwcwkcccwkcakabk..", "...kcakwcwkcccwkakabk...",
        "....kcakwccccccakaabk...", "....kcakwaaaaaaakaabk...", "....kcbakkkkkkkkaabbk...", "....kkwcbbaaaaabbbkk....",
        "...kwwcwkkcbabbkkk......", ".kkwaaaawwkkckk.........", "kwwkkkkkkk..k...........", ".kk....................."
    )
    private val WISP_C = listOf(
        ".............k..........", "............kck.........", "...........kcack........", "...........kcaack.......",
        "..........kcaaabk.......", "..........kcaaaack......", ".........kcaakaaack.....", ".........kcakwkaaack....",
        "........kcakwcwkaabk....", ".......kcakwcccwkaack...", ".....kkcakwccccakaaack..", "....kccakwccccccwkaabk..",
        "...kcaakwwwcccwwcwkabk..", "...kcakwcwkcccwkcakabk..", "...kcakwcwkcccwkakabk...", "....kcakwcccccccakabk...",
        "....kcakwccccccakaabk...", "....kcakwaaaaaaakaabk...", "....kcbakkkkkkkkaabbk...", "....kkwcbbaaaaabbbkk....",
        "...kwwcwkkcbabbkkk......", ".kkwaaaawwkkckk.........", "kwwkkkkkkk..k...........", ".kk....................."
    )
    private val WISP_D = listOf(
        "........................", ".............k..........", "............kck.........", "...........kcack........",
        "...........kcaack.......", "..........kcaaabk.......", "..........kcaaaack......", ".........kcaakaaack.....",
        ".........kcakwkaaack....", "........kcakwcwkaabk....", ".......kcakwcccwkaack...", ".....kkcakwccccakaaack..",
        "....kccakwccccccwkaabk..", "...kcaakwwwcccwwcwkabk..", "...kcakwcwkcccwkcakabk..", "...kcakwcwkcccwkakabk...",
        "....kcakwccccccakaabk...", "....kcakwaaaaaaakaabk...", "....kcbakkkkkkkkaabbk...", "....kkwcbbaaaaabbbkk....",
        "...kwwcwkkcbabbkkk......", ".kkwaaaawwkkckk.........", "kwwkkkkkkk..k...........", ".kk....................."
    )
    private val POD_A = listOf(
        "........................", "........................", "........................", "........................",
        "........................", "....kkkk........kkkk....", "..kkccaakk....kkaacckk..", ".kccaaaaaak..kaaaaaacck.",
        ".kcwaaaaaaakkaaaaaaawck.", "kcaaaaaaaaakkaaaaaaaaack", "kaaakkaaaaawwaaaaakkaaak", "kaakwwkaaakwwkaaakwwkaak",
        "kaakwkkaaaakkaaaakkwkaak", "kaaakkaaaawkkwaaaakkaaak", "kaaaaaaaaakwwkaaaaaaaaak", "kaaakkkkaaakkaaakkkkaaak",
        "kaaaakwkaaakkaaakwkaaaak", "kbaaaakaaaakkaaaakaaaabk", "kbbaaaaaaabkkbaaaaaaabbk", ".kbbbaaabbk..kbbaaabbbk.",
        "..kkbbbbbk....kbbbbbkk..", "....kkkkk......kkkkk....", "...kk..............kk...", "........................"
    )
    private val POD_B = listOf(
        "........................", "........................", "........................", "........................",
        "........................", "....kkkk........kkkk....", "..kkccaakk....kkaacckk..", ".kccaaaaaak..kaaaaaacck.",
        ".kcwaaaaaaakkaaaaaaawck.", "kcaaaaaaaaakkaaaaaaaaack", "kaaakkaaaaawwaaaaakkaaak", "kaakwwkaaakwwkaaakwwkaak",
        "kaakwkkaaaakkaaaakkwkaak", "kaaakkaaaawkkwaaaakkaaak", "kaaaaaaaaakwwkaaaaaaaaak", "kaaakkkkaaakkaaakkkkaaak",
        "kaaaakwkaaakkaaakwkaaaak", "kbaaaakaaaakkaaaakaaaabk", "kbbaaaaaaabkkbaaaaaaabbk", ".kbbbaaabbk..kbbaaabbbk.",
        ".kkbbbbbk......kbbbbbkk.", "...kkkkk........kkkkk...", "..kk................kk..", "........................"
    )
    private val JUGGERNAUT_A = listOf(
        ".k....................k.", "kwk..................kwk", "kwwkk..kkkkkkkkkk..kkwdk", "kwgwwkkcccccccccckkwwgdk",
        "kwgggwkcaaaaaaaabkwgggdk", "kwggggkcaaaaaaaabkggggdk", "kwggggkcaaaaaaaabkggggdk", "kwgkggkcwkwaawkwbkggkgdk",
        "kwkgkgkcwkoaawkobkgkgkdk", "kkgdgkkcaaaaaaaabkkgdgkk", "kgdddgkcaaaaaaaabkgdddgk", "kgddddkcaaaaaaaabkgddddk",
        "kgddddkcaaaaaaaabkgddddk", "kkgddkkkkkkkkkkkkkkgddkk", "kwkgkkcccwwwwwwccckkgkwk", ".k.k.kcaawaaaaaaabk.k.k.",
        ".....kcaaaaaaaaaabk.....", ".....kcaaaaaaaaaabk.....", "....kkkkkbbbbbbkkkkk....", "...kaaaaakkkkkkaaaaak...",
        "...kabbbbk....kabbbbk...", "...kabbbbk....kabbbbk...", "...kabbbbk....kabbbbk...", "....kkkkk......kkkkk...."
    )
    private val JUGGERNAUT_B = listOf(
        "........................", ".k....................k.", "kwk..................kwk", "kwwkk..kkkkkkkkkk..kkwdk",
        "kwgwwkkcccccccccckkwwgdk", "kwgggwkcaaaaaaaabkwgggdk", "kwggggkcaaaaaaaabkggggdk", "kwggggkcaaaaaaaabkggggdk",
        "kwgkggkcwkwaawkwbkggkgdk", "kwkgkgkcwkoaawkobkgkgkdk", "kkgdgkkcaaaaaaaabkkgdgkk", "kgdddgkcaaaaaaaabkgdddgk",
        "kgddddkcaaaaaaaabkgddddk", "kgddddkcaaaaaaaabkgddddk", "kkgddkkkkkkkkkkkkkkgddkk", "kwkgkkcccwwwwwwccckkgkwk",
        ".....kcaaaaaaaaaabk.....", ".....kcaaaaaaaaaabk.....", "....kkkkkbbbbbbkkkkk....", "...kaaaaakkkkkkaaaaak...",
        "...kabbbbk....kabbbbk...", "...kabbbbk....kabbbbk...", "...kabbbbk....kabbbbk...", "....kkkkk......kkkkk...."
    )
    private val CRUSHER_A = listOf(
        "........................", "......kkkkkkkkkkkk......", ".....kcccccccccccck.....", ".....kcaaaaaaaaaabk.....",
        ".....kcaaaaaaaaaabk.....", ".....kcayyaaaayyabk.....", ".....kcayyaaaayyabk.....", ".....kcaaaaaaaaaabk.....",
        "...kkkcaaaaaaaaaabkkk...", "..kwwwkkkkkkkkkkkkwwwk..", "..kwwkkwwkkkkkkwwkkwgk..", "..kwwkkwwkkkkkkwwkkwgk..",
        "..kkkkkkkkkkkkkkkkkkkk..", "..kccckkkkkkkkkkkkccck..", ".kcaaackcccccccckcaaack.", "kcaaaaakcaaaaaabkaaaaack",
        "kcaaaaakcaaaaaabkaaaaabk", "kcaaaaakcaaaaaabkaaaaabk", "kcaaaaakcaaaaaabkaaaaabk", "kckkkkkkcbbbbbbbkkkkkkbk",
        ".kaaaaaakkkkkkkkaaaaaak.", ".kabbbbbk......kabbbbbk.", ".kabbbbbk......kabbbbbk.", "..kkkkkk........kkkkkk.."
    )
    private val CRUSHER_B = listOf(
        "........................", "........................", "......kkkkkkkkkkkk......", ".....kcccccccccccck.....",
        ".....kcaaaaaaaaaabk.....", ".....kcaaaaaaaaaabk.....", ".....kcayyaaaayyabk.....", ".....kcayyaaaayyabk.....",
        ".....kcaaaaaaaaaabk.....", "...kkkcaaaaaaaaaabkkk...", "..kwwwkkkkkkkkkkkkwwwk..", "..kwwkkwwkkkkkkwwkkwgk..",
        "..kwwkkwwkkkkkkwwkkwgk..", "..kkkkkkkkkkkkkkkkkkkk..", "..kccckkkkkkkkkkkkccck..", ".kcaaackcccccccckcaaack.",
        "kcaaaaakcaaaaaabkaaaaabk", "kcaaaaakcaaaaaabkaaaaabk", "kcaaaaakcaaaaaabkaaaaabk", "kckkkkkkcbbbbbbbkkkkkkbk",
        ".kaaaaaakkkkkkkkaaaaaak.", ".kabbbbbk......kabbbbbk.", ".kabbbbbk......kabbbbbk.", "..kkkkkk........kkkkkk.."
    )

    // ---- one body per boss
    private val SLIME_KING_A = listOf(
        "........................", "......k....kk....k......", "......kyk.kyyk.kyk......", "......kyyyyyyyyyyk......",
        "......kywyyrryyyyk......", "......kooooooooook......", "....kkkkkkkkkkkkkkkk....", "...kaccccaaaaaaaaaaak...",
        "..kacccaaaaaaaaaaaaaak..", ".kacwwaaaaaaaaaaaaaaaak.", ".kcwwaaaaaaaaaaaaaaaaak.", "kccaaakkkkaaaakkkkaaaabk",
        "kaaaakwwwwkaakwwwwkaaabk", "kaaaakwkkwkaakwkkwkaaabk", "kaaaakwkkwkaakwkkwkaaabk", "kaaaaakwwkaaaakwwkaaaabk",
        "kaaaaaakkaaaaaakkaaaaabk", "kaaaaaaaaaaaaaaaaaaaaabk", "kaaaaaaakwwwwwwkaaaaaabk", "kbbaaaaaakkkkkkaaaaaabbk",
        "kbbbbbbbbbbbbbbbbbbbbbbk", ".kbbbbbbbbbbbbbbbbbbbbk.", "..kbbbbbbbbbbbbbbbbbbk..", "...kkkkkkkkkkkkkkkkkk..."
    )
    private val SLIME_KING_B = listOf(
        "........................", "........................", "........................", "......k....kk....k......",
        "......kyk.kyyk.kyk......", "......kyyyyyyyyyyk......", "......kywyyrryyyyk......", "......kooooooooook......",
        "....kkkkkkkkkkkkkkkk....", "...kaccccaaaaaaaaaaak...", "..kacccaaaaaaaaaaaaaak..", ".kacwwaaaaaaaaaaaaaaaak.",
        ".kcwwaaaaaaaaaaaaaaaaak.", "kaaaakwkkwkaakwkkwkaaabk", "kaaaakwkkwkaakwkkwkaaabk", "kaaaaakwwkaaaakwwkaaaabk",
        "kaaaaaakkaaaaaakkaaaaabk", "kaaaaaaaaaaaaaaaaaaaaabk", "kaaaaaaakwwwwwwkaaaaaabk", "kbbaaaaaakkkkkkaaaaaabbk",
        "kbbbbbbbbbbbbbbbbbbbbbbk", ".kbbbbbbbbbbbbbbbbbbbbk.", "..kbbbbbbbbbbbbbbbbbbk..", "...kkkkkkkkkkkkkkkkkk..."
    )
    private val MAGMA_TITAN_A = listOf(
        ".k....................k.", "kgkk................kkgk", "kgggk..............kggdk", ".kgdgkk.kkkkkkkk.kkgddk.",
        ".kgddgkkggggggggkkgdddk.", "..kgdkgkkkkkkkkkkgkddk..", "..kgkgkcccccccccckgkdk..", "...kgdkyyaaaaaayykdgk...",
        "..kgddkyyaaaaaayykddgk..", "..kgddkcaaaaaaaabkdddk..", ".kgdddkcbbbbbbbbbkdddgk.", ".kgdrddkkkkkkkkkkddrddk.",
        ".kgdrddddkkkkkkddddrddk.", ".kgddrddkrrrrrrkddrdddk.", ".kgddrddkrryyrrkddrdddk.", "..kgddrdkrryyrrkdrdddk..",
        "..kgddrdkrryyrrkdrdddk..", "...kkkkkkrrrrrrkkkkkk...", "...kgggggkkkkkkgggggk...", "...kgddddkddddkgddddk...",
        "...kgddddkddddkgddddk...", "...kgddddkkkkkkgddddk...", "...kgddddk....kgddddk...", "....kkkkk......kkkkk...."
    )
    private val MAGMA_TITAN_B = listOf(
        "........................", ".k....................k.", "kgkk................kkgk", "kgggk..............kggdk",
        ".kgdgkk.kkkkkkkk.kkgddk.", ".kgddgkkggggggggkkgdddk.", "..kgdkgkkkkkkkkkkgkddk..", "..kgkgkcccccccccckgkdk..",
        "...kgdkyyaaaaaayykdgk...", "..kgddkyyaaaaaayykddgk..", "..kgddkcaaaaaaaabkdddk..", ".kgdddkcbbbbbbbbbkdddgk.",
        ".kgdrddkkkkkkkkkkddrddk.", ".kgdrddddkkkkkkddddrddk.", ".kgddrddkrrrrrrkddrdddk.", ".kgddrddkrryyrrkddrdddk.",
        "..kgddrdkrryyrrkdrdddk..", "...kkkkkkrrrrrrkkkkkk...", "...kgggggkkkkkkgggggk...", "...kgddddkddddkgddddk...",
        "...kgddddkddddkgddddk...", "...kgddddkkkkkkgddddk...", "...kgddddk....kgddddk...", "....kkkkk......kkkkk...."
    )
    private val FROST_LORD_A = listOf(
        ".k......k......k......k.", "kwk....kwk....kwk....kwk", "kwwk...kwwkkkkwak...kwak", ".kwwk..kkkkkkkkkk..kwak.",
        ".kwcwkkkwwwwwwwwkkkwcak.", ".kwcckwwckkkkkkcwwkccak.", "..kwkwcckcccccckccwkak..", "..kkwcckcaaaaaackccwkk..",
        "..kwcckcaaaaaaaackccwk..", ".kwcckcawkaaaakwackccwk.", ".kwcckcawkaaaakwabkccak.", ".kwcckcaaaaaaaaaabkccak.",
        ".kwccckkkkkkkkkkkkcccak.", ".kwcckwwwwwwwwwwwwkccak.", "..kwckwwwwwwwwwwwgkcak..", "...kwckwwwwwwwwwgkcak...",
        "....kwkwwwwwwwwwgkak....", "...kkkwkwwwwwwwgkakkk...", "..kwwwkkwwwwwwwgkkwwwk..", "..kwcak.kwwwwwgk.kwcak..",
        "..kwcak..kwwwgk..kwcak..", "..kwaak..kwwwgk..kwaak..", "...kkk....kwgk....kkk...", "...........kk..........."
    )
    private val FROST_LORD_B = listOf(
        "........................", ".k......k......k......k.", "kwk....kwk....kwk....kwk", "kwwk...kwwkkkkwak...kwak",
        ".kwwk..kkkkkkkkkk..kwak.", ".kwcwkkkwwwwwwwwkkkwcak.", ".kwcckwwckkkkkkcwwkccak.", "..kwkwcckcccccckccwkak..",
        "..kkwcckcaaaaaackccwkk..", "..kwcckcaaaaaaaackccwk..", ".kwcckcawkaaaakwackccwk.", ".kwcckcawkaaaakwabkccak.",
        ".kwcckcaaaaaaaaaabkccak.", ".kwccckkkkkkkkkkkkcccak.", ".kwcckwwwwwwwwwwwwkccak.", "..kwckwwwwwwwwwwwgkcak..",
        "....kwkwwwwwwwwwgkak....", "...kkkwkwwwwwwwgkakkk...", "..kwwwkkwwwwwwwgkkwwwk..", "..kwcak.kwwwwwgk.kwcak..",
        "..kwcak..kwwwgk..kwcak..", "..kwaak..kwwwgk..kwaak..", "...kkk....kwgk....kkk...", "...........kk..........."
    )
    private val EMBER_QUEEN_A = listOf(
        ".....k.....kk.....k.....", "....krk...krrk...krk....", "....krrk.krrrrk.krrk....", "...krrrrkrrrrrrkrrrrk...",
        "...kkkkkkkkkkkkkkkkkk...", "...kwwwwkkkkkkkkwwwwk...", "..kkwykkcccccccckkyokk..", "..kkwkccaaaaaaaacckokk..",
        "...kkcaaaaaaaaaaaackk...", "...kcaawwaaaaaawwaack...", "...kcaawkaaaaaakgaabk...", "...kcaawkaaaaaakgaabk...",
        "....kcaaaaaaaaaaaabk....", ".....kkkkkkkkkkkkkk.....", "....kaaaaaaaaaaaaaak....", "....kabbbbbbbbbbbbbk....",
        "...kabbbyybbbbyybbbak...", "...kabbbyybbbbyybbbbk...", "..karrbbbbbbbbbbbbrrak..", "..karrbbbbbbbbbbbbrrbk..",
        ".kabbbbbbbbbbbbbbbbbbak.", ".kabbbbbbbbbbbbbbbbbbbk.", "kabbbbbbbbbbbbbbbbbbbbak", ".kkkkkkkkkkkkkkkkkkkkkk."
    )
    private val EMBER_QUEEN_B = listOf(
        "........................", ".....k.....kk.....k.....", "....krk...krrk...krk....", "....krrk.krrrrk.krrk....",
        "...krrrrkrrrrrrkrrrrk...", "...kkkkkkkkkkkkkkkkkk...", "...kwwwwkkkkkkkkwwwwk...", "..kkwykkcccccccckkyokk..",
        "..kkwkccaaaaaaaacckokk..", "...kkcaaaaaaaaaaaackk...", "...kcaawwaaaaaawwaack...", "...kcaawkaaaaaakgaabk...",
        "...kcaawkaaaaaakgaabk...", "....kcaaaaaaaaaaaabk....", ".....kkkkkkkkkkkkkk.....", "....kaaaaaaaaaaaaaak....",
        "...kabbbyybbbbyybbbak...", "...kabbbyybbbbyybbbbk...", "..karrbbbbbbbbbbbbrrak..", "..karrbbbbbbbbbbbbrrbk..",
        ".kabbbbbbbbbbbbbbbbbbak.", ".kabbbbbbbbbbbbbbbbbbbk.", "kabbbbbbbbbbbbbbbbbbbbak", ".kkkkkkkkkkkkkkkkkkkkkk."
    )
    private val THE_DEPTH_A = listOf(
        "........kkkkkkkk........", "......kkcccccccckk......", "....kkccaaaaaaaacckk....", "...kcwwwwkkkkkkwwwwck...",
        "..kcawaaawwwwwwwaaaack..", ".kcaaaakwwwwwwwwkaaaack.", ".kcaaakwwwkkkkwwwkaaabk.", "kcaaakwwwkwwwwkwwwkaaack",
        "kcaaakwwkwyyyywkwgkaaabk", "kcaaakwkwykkkkywkgkaaabk", "kcaaakwkwykkkkyokgkaaabk", "kcaaakwkwykkkkyokgkaaabk",
        ".kcaaakwkwyyyyokgkaaabk.", ".kkkkkkkkkkkkkkkkkkkkkk.", ".kaaaaaaaaaaaaaaaaaaaak.", ".kabbbbbbbbbbbbbbbbbbbk.",
        ".kabbbbbbbbbbbbbbbbbbbk.", "..kkbkkkbkkkkkkbkkkbkk..", "...kbk.kbkkkkkkbk.kbk...", "..kbk..kbk....kbk..kbk..",
        "..kbk.kbk......kbk.kbk..", ".kbk..kbk......kbk..kbk.", ".kbk..kbk......kbk..kbk.", "..k...kbk......kbk...k.."
    )
    private val THE_DEPTH_B = listOf(
        "........................", "........kkkkkkkk........", "......kkcccccccckk......", "....kkccaaaaaaaacckk....",
        "...kcwwwwkkkkkkwwwwck...", "..kcawaaawwwwwwwaaaack..", ".kcaaaakwwwwwwwwkaaaack.", ".kcaaakwwwkkkkwwwkaaabk.",
        "kcaaakwwwkwwwwkwwwkaaack", "kcaaakwwkwyyyywkwgkaaabk", "kcaaakwkwykkkkywkgkaaabk", "kcaaakwkwykkkkyokgkaaabk",
        "kcaaakwkwykkkkyokgkaaabk", ".kcaaakwkwyyyyokgkaaabk.", ".kkkkkkkkkkkkkkkkkkkkkk.", ".kaaaaaaaaaaaaaaaaaaaak.",
        ".kabbbbbbbbbbbbbbbbbbbk.", "..kkbkkkbkkkkkkbkkkbkk..", "...kbk.kbkkkkkkbk.kbk...", "..kbk..kbk....kbk..kbk..",
        "..kbk.kbk......kbk.kbk..", ".kbk..kbk......kbk..kbk.", ".kbk..kbk......kbk..kbk.", "..k...kbk......kbk...k.."
    )
    private val ASHEN_COLOSSUS_A = listOf(
        "...kkk............kkk...", "....kkkkkkkkkkkkkkkk....", "....kkcccccccccccckk....", ".....kcaaaaaaaaaabk.....",
        "...k.kcrraaaaaarrbk.k...", "..kckkcrraaaaaarrbkkck..", ".kcackcaaaaaaaaaabkcack.", "kcaaackkkkkkkkkkkkcaaack",
        "kcaaakcccccccccccckaaabk", "kcaaakcaaaaaaaaaabkaaabk", "kcaaakcaakkkkkkaabkaaabk", "kcaaakcakrrrrrrkabkaaabk",
        ".kkkkkcakrryyrrkabkkkkk.", ".kaaakcakrryyrrkabkaaak.", ".kabbkcakrrrrrrkabkabbk.", ".kabbkcakrrrrrrkabkabbk.",
        ".kabbkcaakkkkkkaabkabbk.", ".kabbkcaaaaaaaaaabkabbk.", ".kabbkkkkkbbbbkkkkkabbk.", ".kabbkcccckkkkcccckabbk.",
        ".kabbkcaabk..kcaabkabbk.", "..kkkkcaabk..kcaabkkkk..", ".....kcbbbk..kcbbbk.....", "......kkkk....kkkk......"
    )
    private val ASHEN_COLOSSUS_B = listOf(
        "........................", "...kkk............kkk...", "....kkkkkkkkkkkkkkkk....", "....kkcccccccccccckk....",
        ".....kcaaaaaaaaaabk.....", "...k.kcrraaaaaarrbk.k...", "..kckkcrraaaaaarrbkkck..", ".kcackcaaaaaaaaaabkcack.",
        "kcaaackkkkkkkkkkkkcaaack", "kcaaakcccccccccccckaaabk", "kcaaakcaaaaaaaaaabkaaabk", "kcaaakcaakkkkkkaabkaaabk",
        "kcaaakcakrrrrrrkabkaaabk", ".kkkkkcakrryyrrkabkkkkk.", ".kaaakcakrryyrrkabkaaak.", ".kabbkcakrrrrrrkabkabbk.",
        ".kabbkcaakkkkkkaabkabbk.", ".kabbkcaaaaaaaaaabkabbk.", ".kabbkkkkkbbbbkkkkkabbk.", ".kabbkcccckkkkcccckabbk.",
        ".kabbkcaabk..kcaabkabbk.", "..kkkkcaabk..kcaabkkkk..", ".....kcbbbk..kcbbbk.....", "......kkkk....kkkk......"
    )
    private val ASHEN_COLOSSUS_C = listOf(
        "...kkk............kkk...", "....kkkkkkkkkkkkkkkk....", "....kkcccccccccccckk....", ".....kcaaaaaaaaaabk.....",
        "...k.kcrraaaaaarrbk.k...", "..kckkcrraaaaaarrbkkck..", ".kcackcaaaaaaaaaabkcack.", "kcaaackkkkkkkkkkkkcaaack",
        "kcaaakcccccccccccckaaabk", "kcaaakcaaaaaaaaaabkaaabk", "kcaaakcaakkkkkkaabkaaabk", "kcaaakcakrrrrrrkabkaaabk",
        ".kkkkkcakrryyrrkabkkkkk.", ".kaaakcakrryyrrkabkaaak.", ".kabbkcakrrrrrrkabkabbk.", ".kabbkcakrrrrrrkabkabbk.",
        ".kabbkcaakkkkkkaabkabbk.", ".kabbkcaaaaaaaaaabkabbk.", ".kabbkkkkkbbbbkkkkkabbk.", ".kabbkcccckkkkcccckabbk.",
        ".kabbkcaabk..kcaabkabbk.", "..kkkkcaabk..kcaabkkkk..", ".....kcbbbk..kcbbbk.....", "......kkkk....kkkk......"
    )
    private val ASHEN_COLOSSUS_D = listOf(
        "........................", "...kkk............kkk...", "....kkkkkkkkkkkkkkkk....", "....kkcccccccccccckk....",
        ".....kcaaaaaaaaaabk.....", "...k.kcrraaaaaarrbk.k...", "..kckkcrraaaaaarrbkkck..", ".kcackcaaaaaaaaaabkcack.",
        "kcaaackkkkkkkkkkkkcaaack", "kcaaakcccccccccccckaaabk", "kcaaakcaaaaaaaaaabkaaabk", "kcaaakcaakkkkkkaabkaaabk",
        "kcaaakcakrrrrrrkabkaaabk", ".kkkkkcakrryyrrkabkkkkk.", ".kaaakcakrryyrrkabkaaak.", ".kabbkcakrrrrrrkabkabbk.",
        ".kabbkcaakkkkkkaabkabbk.", ".kabbkcaaaaaaaaaabkabbk.", ".kabbkkkkkbbbbkkkkkabbk.", ".kabbkcccckkkkcccckabbk.",
        ".kabbkcaabk..kcaabkabbk.", "..kkkkcaabk..kcaabkkkk..", ".....kcbbbk..kcbbbk.....", "......kkkk....kkkk......"
    )
    private val VOIDBORN_A = listOf(
        "........................", "........kkkkkkkk........", "......kkcccccccckk......", ".....kccakkkkkkacck.....",
        "....kcakkwwwwwwkkack....", "...kcakwwccccccwwkack...", "..kcakkkkkcccckkkkkack..", "..kckkwwwwkcckwwwwkkbk..",
        ".kcakkwwkkkcckkkwgkkack.", ".kcakkwgkkkcckkkggkkabk.", "kccaakkkkkkkkkkkkkkaabck", "kccaaakwakkkkkkaakaaabck",
        ".kcaaaakkkkkkkkkkaaaabk.", "..kcaaaakkkkkkkkaaaabk..", "..kcaaaakkkkkkkkaaaabk..", "...kkkkkkkkkkkkkkkkkk...",
        "..kaaaaaaaaaaaaaaaaaak..", "...kabbbbbbbbbbbbbbbk...", "....kabbbbbbbbbbbbbk....", ".....kabbbbbbbbbbbk.....",
        "......kkwwwwwwwwkk......", "........kwccccak........", ".........kwccak.........", "..........kwak.........."
    )
    private val VOIDBORN_B = listOf(
        "........................", "........................", "........kkkkkkkk........", "......kkcccccccckk......",
        ".....kccakkkkkkacck.....", "....kcakkwwwwwwkkack....", "...kcakwwccccccwwkack...", "..kcakkkkkcccckkkkkack..",
        "..kckkwwwwkcckwwwwkkbk..", ".kcakkwwkkkcckkkwgkkack.", ".kcakkwgkkkcckkkggkkabk.", "kccaakkkkkkkkkkkkkkaabck",
        "kccaaakwakkkkkkaakaaabck", ".kcaaaakkkkkkkkkkaaaabk.", "..kcaaaakkkkkkkkaaaabk..", "..kcaaaakkkkkkkkaaaabk..",
        "..kaaaaaaaaaaaaaaaaaak..", "...kabbbbbbbbbbbbbbbk...", "....kabbbbbbbbbbbbbk....", ".....kabbbbbbbbbbbk.....",
        "......kkwwwwwwwwkk......", "........kwccccak........", ".........kwccak.........", "..........kwak.........."
    )

    // ---- bug family: spider, armoured beetle, winged gnat
    private val SCUTTLER_A = listOf(
        "........................", "........................", "........................", "........................",
        ".k......kkkkkkkk......k.", ".kk...kkcccccccckk...kk.", "..kk.kccaaaaaaaacck.kk..", "k..kkcaaaaaaaaaaaackk..k",
        "kk..kaaaaaaaaaaaaaak..kk", ".kk.kaaaaaaaaaaaaaak.kk.", "..kkkaakkaaaaaakkaakkk..", "...kkakwwkaaaakwwkakk...",
        "kkkkkakwkkakkakkwkakkkkk", "k...kakkkkawwakkkkak...k", "....kaakkaaaaaakkaak....", "..kkkaaaaaaaaaaaaaakkk..",
        ".kk.kbaaaaaaaaaaaabk.kk.", "kk..kbbaakwwwwkaabbk..kk", "k..kkkbbbkwkkwkbbbkkk..k", "..kk..kkkkk..kkkkk..kk..",
        "..k..................k..", ".kk..................kk.", ".k....................k.", "........................"
    )
    private val SCUTTLER_B = listOf(
        "........................", "........................", "........................", "........................",
        ".k......kkkkkkkk......k.", ".kk...kkcccccccckk...kk.", "..kk.kccaaaaaaaacck.kk..", "k..kkcaaaaaaaaaaaackk..k",
        "kk..kaaaaaaaaaaaaaak..kk", ".kk.kaaaaaaaaaaaaaak.kk.", "..kkkaakkaaaaaakkaakkk..", "...kkakwwkaaaakwwkakk...",
        "kkkkkakwkkakkakkwkakkkkk", "k...kakkkkawwakkkkak...k", "....kaakkaaaaaakkaak....", "..kkkaaaaaaaaaaaaaakkk..",
        ".kk.kbaaaaaaaaaaaabk.kk.", "kk..kbbaakwwwwkaabbk..kk", "k..kkkbbbkwkkwkbbbkkk..k", "..kk..kkkkk..kkkkk..kk..",
        ".k....................k.", "kk....................kk", "k......................k", "........................"
    )
    private val PLATED_BEETLE_A = listOf(
        "........................", "........................", "......k..........k......", "......kk........kk......",
        ".......kk......kk.......", "......kkkkkkkkkkkk......", ".....kddddddddddddk.....", "..k..kdwkddddddkwdk..k..",
        "...kkkkkkkkkkkkkkkkkk...", "....kccccccddcccccck....", "...kcwcaaaakkaaaacwck...", "kkkcwcaaaaakkaaaaacwckkk",
        "...kcaaaaaakkaaaaaack...", "..kcaaaaabakkabaaaaack..", "..kcaaaabbakkabbaaaack..", "kkkaaaaaaaakkaaaaaaaakkk",
        "..kaaaaaaaakkaaaaaaaak..", "..kaaabaaaakkaaaabaaak..", "...kaaaaaaakkaaaaaaak...", "..kkbaaaaabkkbaaaaabkk..",
        ".kk.kbbbbbbkkbbbbbbk.kk.", "k....kkbbbbkkbbbbkk....k", ".......kkkkkkkkkk.......", "........................"
    )
    private val PLATED_BEETLE_B = listOf(
        "........................", "........................", "......k..........k......", "......kk........kk......",
        ".......kk......kk.......", "......kkkkkkkkkkkk......", ".....kddddddddddddk.....", "..k..kdwkddddddkwdk..k..",
        "...kkkkkkkkkkkkkkkkkk...", "....kccccccddcccccck....", "...kcwcaaaakkaaaacwck...", "kkkcwcaaaaakkaaaaacwckkk",
        "...kcaaaaaakkaaaaaack...", "..kcaaaaabakkabaaaaack..", "..kcaaaabbakkabbaaaack..", "kkkaaaaaaaakkaaaaaaaakkk",
        "..kaaaaaaaakkaaaaaaaak..", "..kaaabaaaakkaaaabaaak..", "...kaaaaaaakkaaaaaaak...", "..kkbaaaaabkkbaaaaabkk..",
        "kk.kbbbbbbkkkkbbbbbbk.kk", "....kkbbbbkkkkbbbbkk....", "......kkkkkkkkkkkk......", "........................"
    )
    private val SWARMLING_A = listOf(
        "........................", "........................", "........................", ".kkk................kkk.",
        "kwwwk....k....k....kwwwk", "kwwwwk....k..k....kwwwwk", "kwgwwwk...kkkk...kwwwgwk", ".kwgwwwk.kaaaak.kwwwgwk.",
        ".kwwgwwwkaaaaaakwwwgwwk.", "..kwwwwkaaaaaaaakwwwwk..", "...kkkkawwaaaawwakkkk...", "......kawkaaaakwak......",
        "......kaaaaaaaaaak......", ".....k.kaaaaaaaak.k.....", "....k..kbbbbbbbbk..k....", ".......kaaaaaaaak.......",
        "......kkbbbbbbbbkk......", ".....k..kaaaaaak..k.....", "....k....kbbbbk....k....", "..........kkkk..........",
        "........................", "........................", "........................", "........................"
    )
    private val SWARMLING_B = listOf(
        "........................", "........................", "........................", "........................",
        ".........k....k.........", ".kkk......k..k......kkk.", "kwwwk.k...kkkk...k.kwwwk", "kwwwwkwk.kaaaak.kwkwwwwk",
        "kwgwwwwwkaaaaaakwwwwwgwk", ".kwgwwwkaaaaaaaakwwwgwk.", ".kwwgwkawwaaaawwakwgwwk.", "..kwwwkawkaaaakwakwwwk..",
        "...kkkkaaaaaaaaaakkkk...", ".......kaaaaaaaak.......", ".......kbbbbbbbbk.......", ".....k.kaaaaaaaak.k.....",
        "....k.kkbbbbbbbbkk.k....", "........kaaaaaak........", ".........kbbbbk.........", ".....k....kkkk....k.....",
        "....k..............k....", "........................", "........................", "........................"
    )


    // ---- worlds 8-10 enemies (shapes 26-40)
    private val SHADE_A = listOf(
        ".........kkkkkk.........", ".......kkcccccckk.......", "......kccaaaaaacck......", ".....kcaakkkkkkaack.....",
        "....kcaakkkkkkkkaack....", "...kcaakkkkkkkkkkaack...", "...kcakkkkkkkkkkkkabk...", "...kckkkwwkkkkwwkkkbk...",
        "...kckkkwwkkkkwwkkkbk...", "...kckkkkkkkkkkkkkkbk...", "....kckkkkkkkkkkkkbk....", ".....kkkkkkkkkkkkkk.....",
        "....kcccccccccccccck....", "....kcaaaaaaaaaaaabk....", "...kcaaaaaaaaaaaaaack...", "...kcaaaaaaaaaaaaaabk...",
        "...kcaaaaaaaaaaaaaabk...", "..kkkkkkkkkkkkkkkkkkkk..", "..kaaaaaaaaaaaaaaaaaak..", "..kabbbbbbbbbbbbbbbbbk..",
        ".kkabbbbbbbbbbbbbbbbbkk.", ".kckkkkkkkkkkkkkkkkkkbk.", "..kkakkkkakkkkakkkkakk..", "...kak..kak..kak..kak..."
    )
    private val SHADE_B = listOf(
        "........................", ".........kkkkkk.........", ".......kkcccccckk.......", "......kccaaaaaacck......",
        ".....kcaakkkkkkaack.....", "....kcaakkkkkkkkaack....", "...kcaakkkkkkkkkkaack...", "...kcakkkkkkkkkkkkabk...",
        "...kckkkwwkkkkwwkkkbk...", "...kckkkwwkkkkwwkkkbk...", "...kckkkkkkkkkkkkkkbk...", "....kckkkkkkkkkkkkbk....",
        ".....kkkkkkkkkkkkkk.....", "....kcccccccccccccck....", "....kcaaaaaaaaaaaabk....", "...kcaaaaaaaaaaaaaack...",
        "...kcaaaaaaaaaaaaaabk...", "..kkkkkkkkkkkkkkkkkkkk..", "..kaaaaaaaaaaaaaaaaaak..", "..kabbbbbbbbbbbbbbbbbk..",
        ".kkabbbbbbbbbbbbbbbbbkk.", ".kckkkkkkkkkkkkkkkkkkbk.", "..kkakkkkakkkkakkkkakk..", "...kak..kak..kak..kak..."
    )
    private val PHANTOM_A = listOf(
        "........................", ".........kkkkkk.........", ".......kkcccccckk.......", ".....kkccaaaaaacckk.....",
        "....kccaaaaaaaaaacck....", "....kccaaaaaaaaaacck....", "...kcakkkkaaaakkkkack...", "...kckwwwwkaakwwwwkbk...",
        "..kcakwwkkkaakkkwgkack..", "..kkkkwwkkkkkkkkwgkkkk..", "..kcckwgkkkcckkkggkcck..", "..kcaakkkkaaaakkkkaabk..",
        "..kcaaaaaakkkkaaaaaabk..", "..kcaaaaakkkkkkaaaaabk..", "..kcaaaakkkkkkkkaaaabk..", "..kcaaaakkkkkkkkaaaabk..",
        "..kcaaaakkkkkkkkaaaabk..", "..kcaaaaakkkkkkaaaaabk..", "..kcaaaaaakkkkaaaaaabk..", "..kkkkkkkkkkkkkkkkkkkk..",
        "..kcccccccccccccccccck..", "...kcabkcabkkcabkcabk...", "...kcabkcabkkcabkcabk...", "....kck.kck..kck.kck...."
    )
    private val PHANTOM_B = listOf(
        "........................", "........................", ".........kkkkkk.........", ".......kkcccccckk.......",
        ".....kkccaaaaaacckk.....", "....kccaaaaaaaaaacck....", "....kccaaaaaaaaaacck....", "...kcakkkkaaaakkkkack...",
        "...kckwwwwkaakwwwwkbk...", "..kcakwwkkkaakkkwgkack..", "..kkkkwwkkkkkkkkwgkkkk..", "..kcckwgkkkcckkkggkcck..",
        "..kcaakkkkaaaakkkkaabk..", "..kcaaaaaakkkkaaaaaabk..", "..kcaaaaakkkkkkaaaaabk..", "..kcaaaakkkkkkkkaaaabk..",
        "..kcaaaakkkkkkkkaaaabk..", "..kcaaaaakkkkkkaaaaabk..", "..kcaaaaaakkkkaaaaaabk..", "..kkkkkkkkkkkkkkkkkkkk..",
        "..kcccccccccccccccccck..", "...kcabkcabkkcabkcabk...", "...kcabkcabkkcabkcabk...", "....kck.kck..kck.kck...."
    )
    private val BLINKER_A = listOf(
        "...........kk...........", "..........kcck..........", ".........kcaack.........", ".........kcaabk.........",
        "..k.....kcaaaack.....k..", ".kck...kcaaaaaack...kck.", "..kck..kcakkkkabk..kck..", "...kckkcakwwwwkackkck...",
        "....k.kckwwwwwwkbk.k....", ".....kckwwkkkkwwkck.....", "....kcakwwkkkkwgkack....", "....kcakwwkkkkwgkabk....",
        "...kcaaakwwwwwgkaaack...", "....kcbaakwgggkaabbk....", ".....kkcaakkkkaabkk.....", ".......kkkkkkkkkk.......",
        "......kaaaaaaaaaak......", ".....kakabbbbbbbkak.....", "....kakkabbbbbbbkkak....", "...kak..kkabbbkk..kak...",
        "...kak....kabk....kak...", "..kak......kk......kak..", ".kak................kak.", "..k..................k.."
    )
    private val BLINKER_B = listOf(
        "........................", "...........kk...........", "..........kcck..........", ".........kcaack.........",
        ".........kcaabk.........", "..k.....kcaaaack.....k..", ".kck...kcaaaaaack...kck.", "..kck..kcakkkkabk..kck..",
        "...kckkcakwwwwkackkck...", "....k.kckwwwwwwkbk.k....", ".....kckwwkkkkwwkck.....", "....kcakwwkkkkwgkack....",
        "....kcakwwkkkkwgkabk....", "...kcaaakwwwwwgkaaack...", "....kcbaakwgggkaabbk....", ".....kkcaakkkkaabkk.....",
        "......kaaaaaaaaaak......", ".....kakabbbbbbbkak.....", "....kakkabbbbbbbkkak....", "...kak..kkabbbkk..kak...",
        "...kak....kabk....kak...", "..kak......kk......kak..", ".kak................kak.", "..k..................k.."
    )
    private val WARCALLER_A = listOf(
        "...............kkkkkkk..", "..............krrrrrrkk.", ".........kkkkkkrrrrrrkk.", "..kkk..kkccccckrrrrrrkk.",
        ".kwwwkkccaaaaakrrrrrrkk.", "kwcccwkaaaaaaaakkkrrrkk.", "kwcccakaaaaaaaaabkkkrkk.", "kwcccakawkaaakwaack.kok.",
        ".kwaakaawkaaakwaabk.kok.", "..kkkcaaaaaaaaaaabk.kok.", ".....kcaaaaaaaaabk..kok.", ".....kcaakkkkkaabk..kok.",
        "....kkkkkkkkkkkkkkk.kok.", "...kccccccccccccccckkok.", "...kcaaaaaaaaaaaaabkkok.", "..kcaaaaaaaaaaaaaaackok.",
        "..kcaaaaaaaaaaaaaaabkok.", "..kcaaaaaaaaaaaaaaabkok.", ".kcaaaaaaaaaaaaaaaaacok.", ".kcbbbbbbbbbbbbbbbbbbk..",
        "..kkkkaaaakkkaaaakkkk...", ".....kabbbk.kabbbk......", ".....kabbbk.kabbbk......", "......kkkk...kkkk......."
    )
    private val WARCALLER_B = listOf(
        "........................", "...............kkkkkkk..", "..............krrrrrrkk.", ".........kkkkkkrrrrrrkk.",
        "..kkk..kkccccckrrrrrrkk.", ".kwwwkkccaaaaakrrrrrrkk.", "kwcccwkaaaaaaaakkkrrrkk.", "kwcccakaaaaaaaaabkkkrkk.",
        "kwcccakawkaaakwaack.kok.", ".kwaakaawkaaakwaabk.kok.", "..kkkcaaaaaaaaaaabk.kok.", ".....kcaaaaaaaaabk..kok.",
        ".....kcaakkkkkaabk..kok.", "....kkkkkkkkkkkkkkk.kok.", "...kccccccccccccccckkok.", "...kcaaaaaaaaaaaaabkkok.",
        "..kcaaaaaaaaaaaaaaabkok.", "..kcaaaaaaaaaaaaaaabkok.", ".kcaaaaaaaaaaaaaaaaacok.", ".kcbbbbbbbbbbbbbbbbbbk..",
        "..kkkkaaaakkkaaaakkkk...", ".....kabbbk.kabbbk......", ".....kabbbk.kabbbk......", "......kkkk...kkkk......."
    )
    private val AEGIS_A = listOf(
        ".........kkkkkk.........", "........kcccccck........", ".......kcaaaaaack.......", "......kcaaaaaaaack......",
        ".....kcaawwwwwwaack.....", ".....kcaawkyykoaabk.....", ".....kcaawkookoaabk.....", "......kcaaaaaaaabk......",
        ".......kcaaaaaabk.......", "........kcbbbbbk........", ".kkkkkkkkkkkkkkkkkkkkkk.", "kwwwwwwwwkcccckwwwwwwwwk",
        "kwggggggdkaaaakwggggggdk", "kwwwggggdkaaaakwggggwwdk", "kwwwggggdkaaaakwggggwwdk", "kwggggggdkaaaakwggggggdk",
        "kwgggdggdkaaaakwgggdggdk", "kwgggdggdkkkkkkwgggdggdk", ".kwggggdkaaaaaakwggggdk.", "..kwggdkkabbbbbkkwggdk..",
        "..kwgdk.kabbbbbk.kwgdk..", "...kwk..kabbbbbk..kwk...", "....k...kabbbbbk...k....", ".........kkkkkk........."
    )
    private val AEGIS_B = listOf(
        "........................", ".........kkkkkk.........", "........kcccccck........", ".......kcaaaaaack.......",
        "......kcaaaaaaaack......", ".....kcaawwwwwwaack.....", ".....kcaawkyykoaabk.....", ".....kcaawkookoaabk.....",
        "......kcaaaaaaaabk......", ".......kcaaaaaabk.......", "........kcbbbbbk........", ".kkkkkkkkkkkkkkkkkkkkkk.",
        "kwwwwwwwwkcccckwwwwwwwwk", "kwggggggdkaaaakwggggggdk", "kwwwggggdkaaaakwggggwwdk", "kwwwggggdkaaaakwggggwwdk",
        "kwgggdggdkaaaakwgggdggdk", "kwgggdggdkkkkkkwgggdggdk", ".kwggggdkaaaaaakwggggdk.", "..kwggdkkabbbbbkkwggdk..",
        "..kwgdk.kabbbbbk.kwgdk..", "...kwk..kabbbbbk..kwk...", "....k...kabbbbbk...k....", ".........kkkkkk........."
    )
    private val JAMMER_A = listOf(
        "........k......k........", ".......kwk....kwk.......", "......kwywk..kwywk......", ".......kwdk..kdwk.......",
        "........kkdkkdkk........", "........kkkkkkkk........", ".....kkkcccccccckkk.....", "...kkcccaaaaaaaaccckk...",
        "..kcckkkkkaaaakkkkkcck..", ".kcakkkkkkkaakkkkkkkack.", ".kcakkwwkkkaakkkwwkkabk.", "kcaakkwwkkkaakkkwwkkaack",
        "kcaakkkkkkkaakkkkkkkaabk", "kcaaakkkkkaaaakkkkkaaabk", ".kcaaaaaaaaaaaaaaaaaabk.", ".kcaaaaaaaaaaaaaaaaaabk.",
        "..kckkkkkkkkkkkkkkkkbk..", "...kaaaaaaaaaaaaaaaak...", "...kabkkkkkkkkkkkkbbk...", "....kkggggggggggggkk....",
        ".....kgdddddddddddk.....", "...kkkkkkkkkkkkkkkkkk...", ".kkkkk............kkkkk.", "kkkkk..............kkkkk"
    )
    private val JAMMER_B = listOf(
        "........................", "........k......k........", ".......kwk....kwk.......", "......kwywk..kwywk......",
        ".......kwdk..kdwk.......", "........kkdkkdkk........", "........kkkkkkkk........", ".....kkkcccccccckkk.....",
        "...kkcccaaaaaaaaccckk...", "..kcckkkkkaaaakkkkkcck..", ".kcakkkkkkkaakkkkkkkack.", ".kcakkwwkkkaakkkwwkkabk.",
        "kcaakkwwkkkaakkkwwkkaack", "kcaakkkkkkkaakkkkkkkaabk", "kcaaakkkkkaaaakkkkkaaabk", ".kcaaaaaaaaaaaaaaaaaabk.",
        "..kckkkkkkkkkkkkkkkkbk..", "...kaaaaaaaaaaaaaaaak...", "...kabkkkkkkkkkkkkbbk...", "....kkggggggggggggkk....",
        ".....kgdddddddddddk.....", "...kkkkkkkkkkkkkkkkkk...", ".kkkkk............kkkkk.", "kkkkk..............kkkkk"
    )
    private val PURIFIER_A = listOf(
        ".......kkkyyyykkk.......", "....kkkyyykkkkyyykkk....", "...kyyykkk....kkkyyyk...", "...kyyk..kkkkkk..kyyk...",
        "....kk.kkcccccckk.kk....", "......kkkkkkkkkkkk......", ".....kkkwwkkkkwwkkk.....", "....kckkwwkkkkwwkkck....",
        "....kckkkkkkkkkkkkbk....", "....kcakkkkkkkkkkabk....", ".....kcaaaaaaaaaabk.....", "......kcbaaaaaabbk......",
        ".......kkcbkkbbkk.......", "..kkkkkkkkkcckkkkkkkkk..", ".kkkkccccckkkkccccckkkk.", "kwwwwkaaakwwwwkaaakwwwwk",
        "kwwwgkaaakwyyokaaakwwwgk", "kwgggkaawwwwwwwwaakwgggk", ".kkkkaaawoooooooaaakkkk.", "..kcaaaaakwyyokaaaaabk..",
        "...kcaaaakwoookaaaabk...", "...kcaaaaakkkkaaaaabk...", "...kcbbbbbbbbbbbbbbbk...", "....kkkkkkkkkkkkkkkk...."
    )
    private val PURIFIER_B = listOf(
        "........................", ".......kkkyyyykkk.......", "....kkkyyykkkkyyykkk....", "...kyyykkk....kkkyyyk...",
        "...kyyk..kkkkkk..kyyk...", "....kk.kkcccccckk.kk....", "......kkkkkkkkkkkk......", ".....kkkwwkkkkwwkkk.....",
        "....kckkwwkkkkwwkkck....", "....kckkkkkkkkkkkkbk....", "....kcakkkkkkkkkkabk....", ".....kcaaaaaaaaaabk.....",
        "......kcbaaaaaabbk......", ".......kkcbkkbbkk.......", "..kkkkkkkkkcckkkkkkkkk..", ".kkkkccccckkkkccccckkkk.",
        "kwwwgkaaakwyyokaaakwwwgk", "kwgggkaawwwwwwwwaakwgggk", ".kkkkaaawoooooooaaakkkk.", "..kcaaaaakwyyokaaaaabk..",
        "...kcaaaakwoookaaaabk...", "...kcaaaaakkkkaaaaabk...", "...kcbbbbbbbbbbbbbbbk...", "....kkkkkkkkkkkkkkkk...."
    )
    private val PHOENIX_A = listOf(
        ".k.......kkkkkk.......k.", "kck.....kwwwwwwk.....kck", "kcck.....kwyyok.....kcbk", "kcack....kwyyok....kcabk",
        "kcaack....kwok....kcaabk", "kcaaack..kcwock..kcaaabk", "kcaaaackkcaaaackkcaaaabk", "kcaaaaakcaaaaaackaaaaabk",
        "kcaaaaakcwkaakwbkaaaaabk", ".kcaaaakcwkaakwbkaaaabk.", "..kcaaakcaawwaabkaaabk..", "..kcaaakcawyywabkaaabk..",
        "...kcbbbkcawoabkbbbbk...", "....kkkkckcwobkbkkkk....", "........kkkkkkkk........", ".......kkkkrrkkkk.......",
        "......krrrrrrrrrrk......", "......krrwwwwwwrrk......", "......krrrwyyorrrk......", ".....krrrrwyyorrrrk.....",
        ".....krrrrrworrrrrk.....", "......kkrrrworrrkk......", "........krrrrrrk........", ".........kkrrkk........."
    )
    private val PHOENIX_B = listOf(
        "........................", ".k.......kkkkkk.......k.", "kck.....kwwwwwwk.....kck", "kcck.....kwyyok.....kcbk",
        "kcack....kwyyok....kcabk", "kcaack....kwok....kcaabk", "kcaaack..kcwock..kcaaabk", "kcaaaackkcaaaackkcaaaabk",
        "kcaaaaakcaaaaaackaaaaabk", "kcaaaaakcwkaakwbkaaaaabk", ".kcaaaakcwkaakwbkaaaabk.", "..kcaaakcaawwaabkaaabk..",
        "..kcaaakcawyywabkaaabk..", "...kcbbbkcawoabkbbbbk...", "....kkkkckcwobkbkkkk....", "........kkkkkkkk........",
        "......krrrrrrrrrrk......", "......krrwwwwwwrrk......", "......krrrwyyorrrk......", ".....krrrrwyyorrrrk.....",
        ".....krrrrrworrrrrk.....", "......kkrrrworrrkk......", "........krrrrrrk........", ".........kkrrkk........."
    )
    private val LEECH_A = listOf(
        "........................", "........kkkkkkkk........", ".....kkkcccccccckkk.....", "....kcccakkkkkkaccck....",
        "...kcaakkkkkkkkkkaack...", "..kccakwkkwkkwkkwkacck..", ".kccckkwkkwkkwkkwkkccck.", ".kcaakkkkkkkkkkkkkkaabk.",
        ".kcaakkkkkkkkkkkkkkaabk.", "..kcaakkwkkkkkkwkkaabk..", "...kcaakwkkkkkkwkaabk...", "....kcbbakkkkkkabbbk....",
        ".....kkkkkkkkkkkkkk.....", "....kcccccccccccccck....", ".....kcaaaaaaaaaabk.....", "......kcaakkkkaabk......",
        ".......kkkaaaakkk.......", ".......kaabbbbaak.......", ".......kabbbbbbbk.......", ".......kabbbbbbbk.......",
        "........kkcccckk........", "........kcaaaack........", ".........kcbbbk.........", "..........kkkk.........."
    )
    private val LEECH_B = listOf(
        "........................", "........................", "........kkkkkkkk........", ".....kkkcccccccckkk.....",
        "....kcccakkkkkkaccck....", "...kcaakkkkkkkkkkaack...", "..kccakwkkwkkwkkwkacck..", ".kccckkwkkwkkwkkwkkccck.",
        ".kcaakkkkkkkkkkkkkkaabk.", ".kcaakkkkkkkkkkkkkkaabk.", "..kcaakkwkkkkkkwkkaabk..", "...kcaakwkkkkkkwkaabk...",
        "....kcbbakkkkkkabbbk....", ".....kkkkkkkkkkkkkk.....", "....kcccccccccccccck....", ".....kcaaaaaaaaaabk.....",
        ".......kkkaaaakkk.......", ".......kaabbbbaak.......", ".......kabbbbbbbk.......", ".......kabbbbbbbk.......",
        "........kkcccckk........", "........kcaaaack........", ".........kcbbbk.........", "..........kkkk.........."
    )
    private val BOMBER_A = listOf(
        "..........kwwk..........", ".........kwyywk.........", ".........krrrrk.........", "........kwrrrrwk........",
        ".......kwoooooowk.......", "........kkkkkkkk........", "......kkcccccccckk......", ".....kccaaaaaaaacck.....",
        "....kcaaaaaaaaaaaack....", "...kcaaaaaaaaaaaaaack...", "..kcaakkkkaaaakkkkaack..", ".kcaakwwwwkaakwwwwkaack.",
        ".kcaakwwkkkaakkkwgkaabk.", ".kcaakwgkkkaakkkggkaabk.", ".kcaaakkkkaaaakkkkaaabk.", ".kcaaaaaaaaaaaaaaaaaabk.",
        "..kcaaaaaaaaaaaaaaaabk..", "...kcaakkkkkkkkkkaabk...", "....kcaaaaaaaaaaaabk....", "....kkkkkaaaaaakkkkk....",
        "...kaaaaakbbbbkaaaaak...", "...kabbbbkkkkkkabbbbk...", "...kabbbbk....kabbbbk...", "....kkkkk......kkkkk...."
    )
    private val BOMBER_B = listOf(
        "........................", "..........kwwk..........", ".........kwyywk.........", ".........krrrrk.........",
        "........kwrrrrwk........", ".......kwoooooowk.......", "........kkkkkkkk........", "......kkcccccccckk......",
        ".....kccaaaaaaaacck.....", "....kcaaaaaaaaaaaack....", "...kcaaaaaaaaaaaaaack...", "..kcaakkkkaaaakkkkaack..",
        ".kcaakwwwwkaakwwwwkaack.", ".kcaakwwkkkaakkkwgkaabk.", ".kcaakwgkkkaakkkggkaabk.", ".kcaaakkkkaaaakkkkaaabk.",
        "..kcaaaaaaaaaaaaaaaabk..", "...kcaakkkkkkkkkkaabk...", "....kcaaaaaaaaaaaabk....", "....kkkkkaaaaaakkkkk....",
        "...kaaaaakbbbbkaaaaak...", "...kabbbbkkkkkkabbbbk...", "...kabbbbk....kabbbbk...", "....kkkkk......kkkkk...."
    )
    private val RUSTBACK_A = listOf(
        "...k................k...", "..kgk..............kgk..", "..kggk............kgdk..", "..kgdgk..........kgddk..",
        "..kgddk..........kgddk..", "...kgdgkkkkkkkkkkgddk...", "...kgkkkggggggggkkkdk...", "...kkgggddddddddgggkk...",
        "..kggwwwwddddddwwwwggk..", ".kgddwdddddddddwdddddgk.", ".kgdddddddddddddddddddk.", "kgdddrrddddddddddrrdddgk",
        "kgdddrrddooooooddrrddddk", "kgdddddddooooooddddddddk", ".kgddddddoooooodddddddk.", ".kgdddddddddddddddddddk.",
        "..kkkkkkddddddddkkkkkk..", "..kccccckddddddkccccck..", "..kcaaabkddddddkcaaabk..", "..kcaaabkkkkkkkkcaaabk..",
        "..kkkkkkk......kkkkkkk..", "..kaaaaaak....kaaaaaak..", "..kabbbbbk....kabbbbbk..", "...kkkkkk......kkkkkk..."
    )
    private val RUSTBACK_B = listOf(
        "........................", "...k................k...", "..kgk..............kgk..", "..kggk............kgdk..",
        "..kgdgk..........kgddk..", "..kgddk..........kgddk..", "...kgdgkkkkkkkkkkgddk...", "...kgkkkggggggggkkkdk...",
        "...kkgggddddddddgggkk...", "..kggwwwwddddddwwwwggk..", ".kgddwdddddddddwdddddgk.", ".kgdddddddddddddddddddk.",
        "kgdddrrddddddddddrrdddgk", "kgdddrrddooooooddrrddddk", "kgdddddddooooooddddddddk", ".kgddddddoooooodddddddk.",
        "..kkkkkkddddddddkkkkkk..", "..kccccckddddddkccccck..", "..kcaaabkddddddkcaaabk..", "..kcaaabkkkkkkkkcaaabk..",
        "..kkkkkkk......kkkkkkk..", "..kaaaaaak....kaaaaaak..", "..kabbbbbk....kabbbbbk..", "...kkkkkk......kkkkkk..."
    )
    private val OBSIDIAN_A = listOf(
        "......kkkkkkkkkkkk......", ".....kggggggggggggk.....", ".....kgdddddddddddk.....", ".....kgdddddddddddk.....",
        ".....kgdrrrddrrrddk.....", ".....kgdrrrddrrrddk.....", ".....kgdddddddddddk.....", "...k.kgdddddddddddk.k...",
        "..kgkkkkkkkkkkkkkkkkgk..", ".kgdgkggggggggggggkgdgk.", "kgdddkgdkkkkkkkkddkdddgk", "kgdddkgkaaaaaaaakdkddddk",
        "kgdddkgkabyyyybbkdkddddk", ".kkkkkgkabyyyybbkdkkkkk.", "kggggkgkabbbbbbbkdkggggk", "kgdddkgkabbbbbbbkdkgdddk",
        "kgdddkgdkkkkkkkkddkgdddk", "kgdddkgdddddddddddkgdddk", "kgdddkkkkkddddkkkkkgdddk", ".kkkkkggggkkkkggggkkkkk.",
        ".....kgdddk..kgdddk.....", ".....kgdddk..kgdddk.....", ".....kgdddk..kgdddk.....", "......kkkk....kkkk......"
    )
    private val OBSIDIAN_B = listOf(
        "........................", "......kkkkkkkkkkkk......", ".....kggggggggggggk.....", ".....kgdddddddddddk.....",
        ".....kgdddddddddddk.....", ".....kgdrrrddrrrddk.....", ".....kgdrrrddrrrddk.....", ".....kgdddddddddddk.....",
        "...k.kgdddddddddddk.k...", "..kgkkkkkkkkkkkkkkkkgk..", ".kgdgkggggggggggggkgdgk.", "kgdddkgdkkkkkkkkddkdddgk",
        "kgdddkgkaaaaaaaakdkddddk", "kgdddkgkabyyyybbkdkddddk", ".kkkkkgkabyyyybbkdkkkkk.", "kggggkgkabbbbbbbkdkggggk",
        "kgdddkgdkkkkkkkkddkgdddk", "kgdddkgdddddddddddkgdddk", "kgdddkkkkkddddkkkkkgdddk", ".kkkkkggggkkkkggggkkkkk.",
        ".....kgdddk..kgdddk.....", ".....kgdddk..kgdddk.....", ".....kgdddk..kgdddk.....", "......kkkk....kkkk......"
    )
    private val SHARDLORD_A = listOf(
        "..k.....k......k.....k..", ".kwk...kwk....kwk...kwk.", ".kwwk..kwwk..kwak..kwak.", ".kwak..kkkkkkkkkk..kwak.",
        ".kwcwkkkwwwwwwwwkkkwcak.", ".kwcakwwckkkkkkcwwkwcak.", ".kwckwckkcccccckkcwkcak.", ".kwkwckccaaaaaacckcwkak.",
        ".kkwckcwwkaaaakwwckcwkk.", "..kwkcawgkaaaakggackak..", "..kwkcaaaaaaaaaaaabkak..", ".kkwkcaaaaaaaaaaaabkakk.",
        "kwkkckcaaaaaaaaaabkckkwk", "kwwwkkkcbaaaaaabbkkkwwak", "kwccwwkkkkkkkkkkkkwwccak", "kwcccakaaaaaaaaaakwcccak",
        "kwccakabbbbbbbbbbbkwccak", "kwccakkabbbbbbbbbkkwccak", "kwccakkabbbbbbbbbkkwccak", ".kwcakkabbbbbbbbbkkwcak.",
        ".kwak..kabbbbbbbk..kwak.", "..kwk..kabbbbbbbk..kwk..", "...k....kkkkkkkk....k...", "........................"
    )
    private val SHARDLORD_B = listOf(
        "........................", "..k.....k......k.....k..", ".kwk...kwk....kwk...kwk.", ".kwwk..kwwk..kwak..kwak.",
        ".kwak..kkkkkkkkkk..kwak.", ".kwcwkkkwwwwwwwwkkkwcak.", ".kwcakwwckkkkkkcwwkwcak.", ".kwckwckkcccccckkcwkcak.",
        ".kwkwckccaaaaaacckcwkak.", ".kkwckcwwkaaaakwwckcwkk.", "..kwkcawgkaaaakggackak..", "..kwkcaaaaaaaaaaaabkak..",
        ".kkwkcaaaaaaaaaaaabkakk.", "kwkkckcaaaaaaaaaabkckkwk", "kwwwkkkcbaaaaaabbkkkwwak", "kwccwwkkkkkkkkkkkkwwccak",
        "kwccakabbbbbbbbbbbkwccak", "kwccakkabbbbbbbbbkkwccak", "kwccakkabbbbbbbbbkkwccak", ".kwcakkabbbbbbbbbkkwcak.",
        ".kwak..kabbbbbbbk..kwak.", "..kwk..kabbbbbbbk..kwk..", "...k....kkkkkkkk....k...", "........................"
    )
    private val ROC_A = listOf(
        ".k.........kkkkkk.........k.", "kck.......kwwwwwwk.......kck", "kcckk......kwyyok......kkcbk", "kcacck.....kwyyok.....kccabk",
        "kcaaack.....kwok.....kcaaabk", "kcaaaackk.kkcwockk.kkcaaaabk", "kcaaaaacckccaaaacckccaaaaabk", "kcaaaaaaakcwkaakwbkaaaaaaabk",
        "kcaaaaaakcawkaakwackaaaaaabk", ".kcaaaaakcaaaaaaaabkaaaaabk.", ".kcaaaaakcaaawwaaabkaaaaabk.", "..kcaaaaakcawyywabkaaaaabk..",
        "..kcaaaaakcbwyyobbkaaaaabk..", "...kcbbbbkkkkkkkkkkbbbbbk...", "....kkkkkwwwwwwwwwwkkkkk....", ".........kwccccccak.........",
        "........k.kwccccak.k........", ".......kyk.kwccak.kyk.......", ".......kyk.kyyyyk.kyk.......", "........kykkyyyykkyk........",
        "........kyk.kkkk.kyk........", ".......kyk........kyk.......", ".......kyk........kyk.......", "......kyk..........kyk......"
    )
    private val ROC_B = listOf(
        "............................", ".k.........kkkkkk.........k.", "kck.......kwwwwwwk.......kck", "kcckk......kwyyok......kkcbk",
        "kcacck.....kwyyok.....kccabk", "kcaaack.....kwok.....kcaaabk", "kcaaaackk.kkcwockk.kkcaaaabk", "kcaaaaacckccaaaacckccaaaaabk",
        "kcaaaaaaakcwkaakwbkaaaaaaabk", "kcaaaaaakcawkaakwackaaaaaabk", ".kcaaaaakcaaaaaaaabkaaaaabk.", ".kcaaaaakcaaawwaaabkaaaaabk.",
        "..kcaaaaakcawyywabkaaaaabk..", "..kcaaaaakcbwyyobbkaaaaabk..", "...kcbbbbkkkkkkkkkkbbbbbk...", "....kkkkkwwwwwwwwwwkkkkk....",
        "........k.kwccccak.k........", ".......kyk.kwccak.kyk.......", ".......kyk.kyyyyk.kyk.......", "........kykkyyyykkyk........",
        "........kyk.kkkk.kyk........", ".......kyk........kyk.......", ".......kyk........kyk.......", "......kyk..........kyk......"
    )
    private val SOVEREIGN_A = listOf(
        ".kyk...kykkkkkkyk...kyk.", "..kyk.kkwywwwwywkk.kyk..", "...kykwwyyyyyyyywwkyk...", "....kyyyykkkkkkyyyyk....",
        "...kwyykkggggggkkyywk...", "..kwykkggddddddggkkywk..", ".kwykggddddddddddggkywk.", ".kwykgdddddddddddddkyok.",
        ".kwkgddwwddddddwwddgkok.", ".kwkgddwwddddddwwdddkok.", ".kwkgdddddddddddddddkok.", "..kwkgddddkkkkdddddkok..",
        "...kkgddddkkkkdddddkk...", "....kkkgdddddddddkkk....", "..kkkkkkkkkkkkkkkkkkkk..", ".kccckgkkkkkkkkkkgkccck.",
        "kcaaackaaaaaaaaaakcaaack", "kcaaabkabbbbbbbbbkcaaabk", "kcaaabkabbbbbbbbbkcaaabk", "kkcbbkkabbbbbbbbbkkcbbkk",
        "kgkkkddkkkkkkkkkkddkkkdk", ".kkkkkkkkkkkkkkkkkkkkkk.", ".....kkkkk....kkkkk.....", "......kkk......kkk......"
    )
    private val SOVEREIGN_B = listOf(
        "........................", ".kyk...kykkkkkkyk...kyk.", "..kyk.kkwywwwwywkk.kyk..", "...kykwwyyyyyyyywwkyk...",
        "....kyyyykkkkkkyyyyk....", "...kwyykkggggggkkyywk...", "..kwykkggddddddggkkywk..", ".kwykggddddddddddggkywk.",
        ".kwykgdddddddddddddkyok.", ".kwkgddwwddddddwwddgkok.", ".kwkgddwwddddddwwdddkok.", ".kwkgdddddddddddddddkok.",
        "..kwkgddddkkkkdddddkok..", "...kkgddddkkkkdddddkk...", "....kkkgdddddddddkkk....", "..kkkkkkkkkkkkkkkkkkkk..",
        "kcaaackaaaaaaaaaakcaaack", "kcaaabkabbbbbbbbbkcaaabk", "kcaaabkabbbbbbbbbkcaaabk", "kkcbbkkabbbbbbbbbkkcbbkk",
        "kgkkkddkkkkkkkkkkddkkkdk", ".kkkkkkkkkkkkkkkkkkkkkk.", ".....kkkkk....kkkkk.....", "......kkk......kkk......"
    )

    private fun frames(shape: Int): List<List<String>> = when (shape) {
        0 -> listOf(SLIME_A, SLIME_B)
        1 -> listOf(BUG_A, BUG_B)
        2 -> listOf(GOLEM)
        3 -> listOf(BAT_A, BAT_B)
        4 -> listOf(BERSERKER_A, BERSERKER_B, BERSERKER_C, BERSERKER_D)
        5 -> listOf(ORB)
        7 -> listOf(MEDIC_A, MEDIC_B)
        8 -> listOf(WARDED_A, WARDED_B)
        9 -> listOf(HEXER_A, HEXER_B, HEXER_C, HEXER_D)
        10 -> listOf(DRAKE_A, DRAKE_B)
        11 -> listOf(STORM_A, STORM_B)
        12 -> listOf(WISP_A, WISP_B, WISP_C, WISP_D)
        13 -> listOf(POD_A, POD_B)
        14 -> listOf(JUGGERNAUT_A, JUGGERNAUT_B)
        15 -> listOf(CRUSHER_A, CRUSHER_B)
        16 -> listOf(SLIME_KING_A, SLIME_KING_B)
        17 -> listOf(MAGMA_TITAN_A, MAGMA_TITAN_B)
        18 -> listOf(FROST_LORD_A, FROST_LORD_B)
        19 -> listOf(EMBER_QUEEN_A, EMBER_QUEEN_B)
        20 -> listOf(THE_DEPTH_A, THE_DEPTH_B)
        21 -> listOf(ASHEN_COLOSSUS_A, ASHEN_COLOSSUS_B, ASHEN_COLOSSUS_C, ASHEN_COLOSSUS_D)
        22 -> listOf(VOIDBORN_A, VOIDBORN_B)
        23 -> listOf(SCUTTLER_A, SCUTTLER_B)
        24 -> listOf(PLATED_BEETLE_A, PLATED_BEETLE_B)
        25 -> listOf(SWARMLING_A, SWARMLING_B)
        26 -> listOf(SHADE_A, SHADE_B)
        27 -> listOf(PHANTOM_A, PHANTOM_B)
        28 -> listOf(BLINKER_A, BLINKER_B)
        29 -> listOf(WARCALLER_A, WARCALLER_B)
        30 -> listOf(AEGIS_A, AEGIS_B)
        31 -> listOf(JAMMER_A, JAMMER_B)
        32 -> listOf(PURIFIER_A, PURIFIER_B)
        33 -> listOf(PHOENIX_A, PHOENIX_B)
        34 -> listOf(LEECH_A, LEECH_B)
        35 -> listOf(BOMBER_A, BOMBER_B)
        36 -> listOf(RUSTBACK_A, RUSTBACK_B)
        37 -> listOf(OBSIDIAN_A, OBSIDIAN_B)
        38 -> listOf(SHARDLORD_A, SHARDLORD_B)
        39 -> listOf(ROC_A, ROC_B)
        40 -> listOf(SOVEREIGN_A, SOVEREIGN_B)
        else -> listOf(BOSS)
    }

    /** True when the shape has more than one frame (drives the walk/flap cycle). */
    fun animated(shape: Int): Boolean = frames(shape).size > 1

    /** Number of animation frames for a shape (2 for most, 4 for the reworked Berserker, Wisp, Hexer and Ashen Colossus). */
    fun frameCount(shape: Int): Int = frames(shape).size

    private val eCache = HashMap<Int, Bitmap>()

    fun enemy(type: Int, frame: Int): Bitmap {
        val d = ENEMIES[type]
        val fr = frames(d.shape)
        val f = frame % fr.size
        return eCache.getOrPut(type * 8 + f) { Pix.make(fr[f], Pix.palette(d.color), d.scale, if (fr[f].size >= 18) 2 else 1) }
    }

    // ---------------------------------------------------------------- towers
    // Every tower has 4 frames on a 16x16 grid (12x12 art + 2 cells of padding so muzzle flashes fit):
    //   0 idle, 1 idle flicker, 2 attack (flash / recoil kick), 3 attack follow-through (settle).
    // GameView picks the frame from Tower.atk (attack timer) so every shot plays out.
    const val TOWER_FRAMES = 4

    private val TFR: List<List<List<String>>> = listOf(
        // 0 Archer
        listOf(
            listOf("................................", "................................", "................................", "................................", ".............k.......k..........", "............kck.....kok.........", "...........kcack....kwok........", "...........kcaack...kwkok.......", "..........kcaaaack..kwkkok......", ".........kcaaaaabk..kwk.kok.....", "........kcaaaaaaack.kwk.kok.....", "........kcaaaaaaaackkwk.kok.k...", ".......kcbbbbbbbbbbckwkkkokkwk..", "........kkkkkkkkkyyyyyyyyyyywyk.", "........kcaayyyyaabkkwkkkokkwk..", "........kcaayyyyaabkkwk.kok.k...", "........kcaaaaaaaabkkwk.kok.....", "........kcaaaaaaaabkkwk.kok.....", "........kckkkkkkkkbkkwkkok......", "........kkooooooookkkwkok.......", "........kkooooooookkkwok........", "........kkooooooookkkokk........", ".......kwkkkkkkkkkkwwkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", ".............k.......k..........", "............kck.....kok.........", "...........kcack....kwok........", "...........kcaack...kwkok.......", "..........kcaaaack..kwkkok......", ".........kcaaaaabk..kwk.kok.....", "........kcaaaaaaack.kwk.kok.....", "........kcaaaaaaaackkwk.kok.k...", ".......kcbbbbbbbbbbckwkkkokkwk..", "........kkkkkkkkkyyyyyyyyyyywyk.", "........kcaayyyyaabkkwkkkokkwk..", "........kcaayyyyaabkkwk.kok.k...", "........kcaaaaaaaabkkwk.kok.....", "........kcaaaaaaaabkkwk.kok.....", "........kckkkkkkkkbkkwkkok......", "........kkooooooookkkwkok.......", "........kkooooooookkkwok........", ".......kkkooooooookkkokwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", ".............k.......k..........", "............kck.....kok.........", "...........kcack....kwok........", "...........kcaack...kwkok.......", "..........kcaaaack..kwkkok......", ".........kcaaaaabk..kwk.kok.....", "........kcaaaaaaack.kwk.kok..y..", "........kcaaaaaaaackkwk.kokyky.y", ".......kcbbbbbbbbbbckwkkkokkywy.", "........kkkkkkkkkyyyyyyyyyyywwwy", "........kcaayyyyaabkkwkkkokkywy.", "........kcaayyyyaabkkwk.kokyky.y", "........kcaaaaaaaabkkwk.kok..y..", "........kcaaaaaaaabkkwk.kok.....", "........kckkkkkkkkbkkwkkok......", "........kkooooooookkkwkok.......", "........kkooooooookkkwok........", "........kkooooooookkkokk........", ".......kwkkkkkkkkkkwwkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "...........k.......k............", "..........kck.....kok...........", ".........kcack....kwok..........", ".........kcaack...kwkok.........", "........kcaaaack..kwkkok........", ".......kcaaaaabk..kwk.kok.......", "......kcaaaaaaack.kwk.kok.......", "......kcaaaaaaaackkwk.kok.k.....", ".....kcbbbbbbbbbbckwkkkokkwk.w..", "......kkkkkkkkkyyyyyyyyyyywywww.", "......kcaayyyyaabkkwkkkokkwk.w..", "......kcaayyyyaabkkwk.kok.k.....", "......kcaaaaaaaabkkwk.kok.......", "......kcaaaaaaaabkkwk.kok.......", "......kckkkkkkkkbkkwkkok........", "......kkooooooookkkwkok.........", "......kkooooooookkkwok..........", "......kkooooooookkkokkkk........", ".......kkkkkkkkkkwwkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 1 Cannon
        listOf(
            listOf("................................", "................................", "................................", "................................", ".........................k......", "......................kkkwk.....", ".....................kwwwgwk....", ".....................kkwggdk....", "...................kkgkwgggwk...", "..................kggddkwgggwk..", ".........kkkkk...kgdddddkwggdk..", "........kccccck.kgdddddddkwggwk.", ".......kcaaaaackgddddddddkwgdk..", "......kcaaaaaaackdddddddddkwk...", "......kcaaaaaaabkdddddddkk.k....", "......kcaaaaaaabkddddddk........", "......kkcaaaaabkkkkkkkk.........", ".....kookcbbbbkoooooook.........", ".....kookkkkkkkooyyoook.........", ".....kokgddyddgkoyyoook.........", ".....kokgdyyyddkooooook.........", ".....kokgddydddkooooookk........", "......kkkgddddkkkkkkkkwwk.......", "......kkkkgddkkkkkkkkkkkkk......", ".....kwwwwkkkwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", ".........................k......", "......................kkkwk.....", ".....................kwwwgwk....", ".....................kkwggdk....", "...................kkgkwgggwk...", "..................kggddkwgggwk..", ".........kkkkk...kgdddddkwggdk..", "........kccccck.kgdddddddkwggwk.", ".......kcaaaaackgddddddddkwgdk..", "......kcaaaaaaackdddddddddkwk...", "......kcaaaaaaabkdddddddkk.k....", "......kcaaaaaaabkddddddk........", "......kkcaaaaabkkkkkkkk.........", ".....kookcbbbbkoooooook.........", ".....kookkkkkkkooyyoook.........", ".....kokgddyddgkoyyoook.........", ".....kokgdyyyddkooooookk........", ".....kokgddydddkooooookwk.......", "......kkkgddddkkkkkkkkkkkk......", ".....kwwwkgddkwwwwwwwgggggk.....", ".....kwggdkkkggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", ".........................k.y....", "......................kkkyky.y..", ".....................kwwwgywy...", ".....................kkwyywwwyy.", "...................kkgkwggywy...", "..................kggddkwygywy..", ".........kkkkk...kgdddddkwgydk..", "........kccccck.kgdddddddkwggwk.", ".......kcaaaaackgddddddddkwgdk..", "......kcaaaaaaackdddddddddkwk...", "......kcaaaaaaabkdddddddkk.k....", "......kcaaaaaaabkddddddk........", "......kkcaaaaabkkkkkkkk.........", ".....kookcbbbbkoooooook.........", ".....kookkkkkkkooyyoook.........", ".....kokgddyddgkoyyoook.........", ".....kokgdyyyddkooooook.........", ".....kokgddydddkooooookk........", "......kkkgddddkkkkkkkkwwk.......", "......kkkkgddkkkkkkkkkkkkk......", ".....kwwwwkkkwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", ".......................k........", "....................kkkwk.......", "...................kwwwgwk.w....", "...................kkwggdkwww...", ".................kkgkwgggwkw....", "................kggddkwgggwk....", ".......kkkkk...kgdddddkwggdk....", "......kccccck.kgdddddddkwggwk...", ".....kcaaaaackgddddddddkwgdk....", "....kcaaaaaaackdddddddddkwk.....", "....kcaaaaaaabkdddddddkk.k......", "....kcaaaaaaabkddddddk..........", "....kkcaaaaabkkkkkkkk...........", "...kookcbbbbkoooooook...........", "...kookkkkkkkooyyoook...........", "...kokgddyddgkoyyoook...........", "...kokgdyyyddkooooook...........", "...kokgddydddkooooookkkk........", "....kkkgddddkkkkkkkkwwwwk.......", "......kkgddkkkkkkkkkkkkkkk......", ".....kwwkkkwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 2 Frost
        listOf(
            listOf("................................", "................k...............", "...............kck..............", "..............kcack.............", ".....k.......kcakack............", "....kwk.....kcakwkack...........", "...kwwwk....kckwwwkbk...........", "....kwk....kcakwcakack..........", ".....k....kcakwcccwkack.........", ".........kcaakwcccakaack........", ".......kkcaakwcccccwkaack.......", "......kckkcaakwcccakaabkck......", ".....kcackkcakwcccakabkcack.....", ".....kcabk.kcakwcakabkkcaack....", "....kcaaack.kckwcakbkkcaaaack...", ".....kcaabk.kcakwkabk.kcaabk....", "......kcbk...kcakabk..kcabk.....", "......kcbk..kckcabkk...kcbk.....", ".......kckkkkcakckbkkk.kck......", "........kkaaacbbkbbaaak.k.......", ".........kabbbbbbbbbbbk.........", "........kkabbbbbbbbbbbkk........", ".......kwwkkkkkkkkkkkkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................k...............", "...............kck..............", "..............kcack.............", ".....k.......kcakack............", "....kwk.....kcakwkack...........", "...kwwwk....kckwwwkbk...........", "....kwk....kcakwcakack..........", ".....k....kcakwcccwkack.........", ".........kcaakwcccakaack........", ".......kkcaakwcccccwkaack.......", "......kckkcaakwcccakaabkck......", ".....kcackkcakwcccakabkcack.....", ".....kcabk.kcakwcakabkkcaack....", "....kcaaack.kckwcakbkkcaaaack...", ".....kcaabk.kcakwkabk.kcaabk....", "......kcbk...kcakabk..kcabk.....", "......kcbk..kckcabkk...kcbk.....", ".......kckkkkcakckbkkk.kck......", "........kkaaacbbkbbaaak.k.......", "........kkabbbbbbbbbbbkk........", ".......kwkabbbbbbbbbbbkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("...............y................", ".............y.yky..............", "..............ywyk..............", "............yywwwyy.............", ".....k.......kywyack............", "....kwk.....kyaywyack...........", "...kwwwk....kckywwkbk...........", "....kwk....kcakwcakack..........", ".....k....kcakwcccwkack.........", ".........kcaakwcccakaack........", ".......kkcaakwcccccwkaack.......", "......kckkcaakwcccakaabkck......", ".....kcackkcakwcccakabkcack.....", ".....kcabk.kcakwcakabkkcaack....", "....kcaaack.kckwcakbkkcaaaack...", ".....kcaabk.kcakwkabk.kcaabk....", "......kcbk...kcakabk..kcabk.....", "......kcbk..kckcabkk...kcbk.....", ".......kckkkkcakckbkkk.kck......", "........kkaaacbbkbbaaak.k.......", ".........kabbbbbbbbbbbk.........", "........kkabbbbbbbbbbbkk........", ".......kwwkkkkkkkkkkkkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "...............wk...............", "..............wwwk..............", "..............kwack.............", ".....k.......kcakack............", "....kwk.....kcakwkack...........", "...kwwwk....kckwwwkbk...........", "....kwk....kcakwcakack..........", ".....k....kcakwcccwkack.........", ".........kcaakwcccakaack........", ".......kkcaakwcccccwkaack.......", "......kckkcaakwcccakaabkck......", ".....kcackkcakwcccakabkcack.....", ".....kcabk.kcakwcakabkkcaack....", "....kcaaack.kckwcakbkkcaaaack...", ".....kcaabk.kcakwkabk.kcaabk....", "......kcbk...kcakabk..kcabk.....", "......kcbk..kckcabkk...kcbk.....", ".......kckkkkcakckbkkk.kck......", "........kkaaacbbkbbaaak.k.......", "........kkabbbbbbbbbbbkk........", ".......kwkabbbbbbbbbbbkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 3 Sniper
        listOf(
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "..........kkkkk.................", ".........kaaaaak................", "........kabbbbbakk..............", ".......kabbbbbbbakk.............", ".......kkabbbbbbkbk.............", ".......kckabbbbkabk......kkk....", "......kkcakkkkkaabkkkkkkkwwwk...", ".....kdkcaaaaaaaakggggggkwgdk...", "....kdkkcaawwwwaakgdddddkwgdrk..", "....kdkkcaawyyoaakgdddddkwgdrk..", "....kdkkcaawoooaakgdddddkwgdrk..", "....kdkkcaaaaaaaakgdddddkwgdk...", ".....kdkkkkkkkkkkkkkkkkkkwddk...", "......kkaaaaaaaaaak......kkk....", ".......kabbbbbbbbbk.............", ".......kabbbbbbbbbkkkkkk........", ".......kkkkkkkkkkkwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "................................", "..........kkkkk.................", ".........kaaaaak................", "........kabbbbbakk..............", ".......kabbbbbbbakk.............", ".......kkabbbbbbkbk.............", ".......kckabbbbkabk......kkk....", "......kkcakkkkkaabkkkkkkkwwwk...", ".....kdkcaaaaaaaakggggggkwgdk...", "....kdkkcaawwwwaakgdddddkwgdrk..", "....kdkkcaawyyoaakgdddddkwgdrk..", "....kdkkcaawoooaakgdddddkwgdrk..", "....kdkkcaaaaaaaakgdddddkwgdk...", ".....kdkkkkkkkkkkkkkkkkkkwddk...", "......kkaaaaaaaaaak......kkk....", ".......kabbbbbbbbbkkkkkk........", ".......kabbbbbbbbbkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "..........kkkkk.................", ".........kaaaaak................", "........kabbbbbakk..............", ".......kabbbbbbbakk.............", ".......kkabbbbbbkbk.............", ".......kckabbbbkabk......kkk....", "......kkcakkkkkaabkkkkkkkwwwk...", ".....kdkcaaaaaaaakggggggkwgdk...", "....kdkkcaawwwwaakgdddddkwgdry..", "....kdkkcaawyyoaakgdddddkwgyry.y", "....kdkkcaawoooaakgdddddkwgdywy.", "....kdkkcaaaaaaaakgdddddkwyywwwy", ".....kdkkkkkkkkkkkkkkkkkkwddywy.", "......kkaaaaaaaaaak......kky.y.y", ".......kabbbbbbbbbk..........y..", ".......kabbbbbbbbbkkkkkk........", ".......kkkkkkkkkkkwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "........kkkkk...................", ".......kaaaaak..................", "......kabbbbbakk................", ".....kabbbbbbbakk...............", ".....kkabbbbbbkbk...............", ".....kckabbbbkabk......kkk......", "....kkcakkkkkaabkkkkkkkwwwk.....", "...kdkcaaaaaaaakggggggkwgdk.....", "..kdkkcaawwwwaakgdddddkwgdrk....", "..kdkkcaawyyoaakgdddddkwgdrk....", "..kdkkcaawoooaakgdddddkwgdrk.w..", "..kdkkcaaaaaaaakgdddddkwgdk.www.", "...kdkkkkkkkkkkkkkkkkkkwddk..w..", "....kkaaaaaaaaaak......kkk......", ".....kabbbbbbbbbk...............", ".....kabbbbbbbbbkkkkkkkk........", "......kkkkkkkkkkwwwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 4 Tesla
        listOf(
            listOf("...............kyk..............", "..........k....kyk....k.........", ".........kykk..kyk..kkyk........", "..........kyykkwwwkkyyk.........", "..........kykwwcccwwkyk.........", "..........kykwcwcccakyk.........", "...........kwcwwwcccwk..........", "...........kwccwccccak..........", "...........kwcccccccak..........", "............kwcccccak...........", "............kwacccaak...........", "............kkkwaakk............", "...........kgggkkkggk...........", "...........kgdddddddk...........", "...........kkcaaaabkk...........", "..........kggggggggggk..........", "..........kgdddddddddk..........", ".........kkkkcaaaabkkkk.........", "........kaaakcbbbbbkaaak........", "........kabbbkkkkkkbbbbk........", "........kabbbbbbbbbbbbbk........", "........kabbbbbbbbbbbbbk........", ".......kwkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................k...............", "...............kyk..............", "..........k....kyk....k.........", ".........kykk..kyk..kkyk........", "..........kyykkwwwkkyyk.........", "..........kykwwcccwwkyk.........", "..........kykwcwcccakyk.........", "...........kwcwwwcccwk..........", "...........kwccwccccak..........", "...........kwcccccccak..........", "............kwcccccak...........", "............kwacccaak...........", "............kkkwaakk............", "...........kgggkkkggk...........", "...........kgdddddddk...........", "...........kkcaaaabkk...........", "..........kggggggggggk..........", "..........kgdddddddddk..........", ".........kkkkcaaaabkkkk.........", "........kaaakcbbbbbkaaak........", "........kabbbkkkkkkbbbbk........", "........kabbbbbbbbbbbbbk........", ".......kkabbbbbbbbbbbbbkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("...............kyk..............", "..........k....kyk....k.........", ".........kykk..kyy..kkyk........", "..........kyykkywykyyyk.........", "..........kykwwcywywkyk.........", "..........kykwyywwwyyyk.........", "...........kwcwwywycwk..........", "...........kwccycycyak..........", "...........kwccccyccak..........", "............kwcccccak...........", "............kwacccaak...........", "............kkkwaakk............", "...........kgggkkkggk...........", "...........kgdddddddk...........", "...........kkcaaaabkk...........", "..........kggggggggggk..........", "..........kgdddddddddk..........", ".........kkkkcaaaabkkkk.........", "........kaaakcbbbbbkaaak........", "........kabbbkkkkkkbbbbk........", "........kabbbbbbbbbbbbbk........", "........kabbbbbbbbbbbbbk........", ".......kwkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................k...............", "...............kyk..............", "..........k....kyk....k.........", ".........kykk..kyk..kkyk........", "..........kyykkwwwkkyyk.........", "..........kykwwcwwwwkyk.........", "..........kykwcwcwcakyk.........", "...........kwcwwwcccwk..........", "...........kwccwccccak..........", "...........kwcccccccak..........", "............kwcccccak...........", "............kwacccaak...........", "............kkkwaakk............", "...........kgggkkkggk...........", "...........kgdddddddk...........", "...........kkcaaaabkk...........", "..........kggggggggggk..........", "..........kgdddddddddk..........", ".........kkkkcaaaabkkkk.........", "........kaaakcbbbbbkaaak........", "........kabbbkkkkkkbbbbk........", "........kabbbbbbbbbbbbbk........", ".......kkabbbbbbbbbbbbbkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 5 Gatling
        listOf(
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "...........kkkkk................", "..........kwwwwwk...kk..........", ".........kwgggggwk.kwwkkkkkkk...", "........kwggkkkggwkkwdgggggggk..", ".......kwggkgggkggwkwddddddddk..", "......kwggkgdddgkggwkdkkkkkkkk..", "......kwgkgddyddgkgdkdggggggwwk.", "......kwgkgdyyyddkgdkdddddddwwk.", "......kwgkgddydddkgdkdkkkkkkkk..", "......kwggkgddddkggdkdgggggggk..", ".......kwggkgddkggdkwddddddddk..", "........kwggkkkggdkkwdkkkkkkk...", ".........kwgggggdkckkk..........", "..........kwddddkabk............", "..........kkkkkkaabk............", "........kkkcbbbbbbbkkkkk........", ".......kwwwkkkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "................................", "...........kkkkk................", "..........kwwwwwk...kk..........", ".........kwgggggwk.kwwkkkkkkk...", "........kwggkkkggwkkwdgggggggk..", ".......kwggkgggkggwkwddddddddk..", "......kwggkgdddgkggwkdkkkkkkkk..", "......kwgkgddyddgkgdkdggggggwwk.", "......kwgkgdyyyddkgdkdddddddwwk.", "......kwgkgddydddkgdkdkkkkkkkk..", "......kwggkgddddkggdkdgggggggk..", ".......kwggkgddkggdkwddddddddk..", "........kwggkkkggdkkwdkkkkkkk...", ".........kwgggggdkckkk..........", "..........kwddddkabk............", "........kkkkkkkkaabkkkkk........", ".......kwwkcbbbbbbbkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "...........kkkkk................", "..........kwwwwwk...kk..........", ".........kwgggggwk.kwwkkkkkkky..", "........kwggkkkggwkkwdgggggygy.y", ".......kwggkgggkggwkwdddddddywy.", "......kwggkgdddgkggwkdkkkkyywwwy", "......kwgkgddyddgkgdkdggggggywy.", "......kwgkgdyyyddkgdkddddddywyky", "......kwgkgddydddkgdkdkkkkkkky..", "......kwggkgddddkggdkdgggggggk..", ".......kwggkgddkggdkwddddddddk..", "........kwggkkkggdkkwdkkkkkkk...", ".........kwgggggdkckkk..........", "..........kwddddkabk............", "..........kkkkkkaabk............", "........kkkcbbbbbbbkkkkk........", ".......kwwwkkkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", ".........kkkkk..................", "........kwwwwwk...kk............", ".......kwgggggwk.kwwkkkkkkk.....", "......kwggkkkggwkkwdgggggggk....", ".....kwggkgggkggwkwddddddddk.w..", "....kwggkgdddgkggwkdkkkkkkkkwww.", "....kwgkgddyddgkgdkdggggggwwkw..", "....kwgkgdyyyddkgdkdddddddwwk...", "....kwgkgddydddkgdkdkkkkkkkk....", "....kwggkgddddkggdkdgggggggk....", ".....kwggkgddkggdkwddddddddk....", "......kwggkkkggdkkwdkkkkkkk.....", ".......kwgggggdkckkk............", "........kwddddkabk..............", "........kkkkkkaabk..............", "........kcbbbbbbbkkkkkkk........", ".......kwkkkkkkkkwwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 6 Venom
        listOf(
            listOf("................................", "........k.......k.......k.......", ".......kck.kkk.kwk.....kck......", "........kckwwwkwwwkkkkkck.......", ".........kwcccwkwkkwwwkk........", ".........kwcccakkkwcccwk........", ".........kwcccak.kwcccak........", "..........kwaak..kwcccak........", "......kkkkkkkkkkkkkwaakkkk......", ".....kwwwwwwwwwwwwwkkkwwwwk.....", ".....kwaaaaaaaaaaaaaaaaaaak.....", "......kkkkkkkkkkkkkkkkkkkk......", ".......kcaaaaaaaaaaaaaabk.......", ".......kcaaaaaaaaaaaaaabk.......", "........kckkkkkkkkkkkkbk........", "........kkaaaaaaaaaaaakk........", "........kkabbbbbbbbbbbkk........", ".........kkkkkkkkkkkkkk.........", ".........kcbbbbbbbbbbbk.........", "..........kkkkkkkkkkkk..........", "..........kgddk..kgddk..........", "........kkkgddkkkkgddkkk........", ".......kwwwkkkwwwwkkkwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "........k.......k.......k.......", ".......kck.kkk.kwk.....kck......", "........kckwwwkwwwkkkkkck.......", ".........kwcccwkwkkwwwkk........", ".........kwcccakkkwcccwk........", ".........kwcccak.kwcccak........", "..........kwaak..kwcccak........", "......kkkkkkkkkkkkkwaakkkk......", ".....kwwwwwwwwwwwwwkkkwwwwk.....", ".....kwaaaaaaaaaaaaaaaaaaak.....", "......kkkkkkkkkkkkkkkkkkkk......", ".......kcaaaaaaaaaaaaaabk.......", ".......kcaaaaaaaaaaaaaabk.......", "........kckkkkkkkkkkkkbk........", "........kkaaaaaaaaaaaakk........", "........kkabbbbbbbbbbbkk........", ".........kkkkkkkkkkkkkk.........", ".........kcbbbbbbbbbbbk.........", "..........kkkkkkkkkkkk..........", "........kkkgddkkkkgddkkk........", ".......kwwkgddkwwkgddkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf(".................y..............", "........k......yky.y....k.......", ".......kck.kkk.kywy....kck......", "........kckwwwyywwwyykkck.......", ".........kwcccwkywywwwkk........", ".........kwcccaykywyccwk........", ".........kwcccak.ywcccak........", "..........kwaak..kwcccak........", "......kkkkkkkkkkkkkwaakkkk......", ".....kwwwwwwwwwwwwwkkkwwwwk.....", ".....kwaaaaaaaaaaaaaaaaaaak.....", "......kkkkkkkkkkkkkkkkkkkk......", ".......kcaaaaaaaaaaaaaabk.......", ".......kcaaaaaaaaaaaaaabk.......", "........kckkkkkkkkkkkkbk........", "........kkaaaaaaaaaaaakk........", "........kkabbbbbbbbbbbkk........", ".........kkkkkkkkkkkkkk.........", ".........kcbbbbbbbbbbbk.........", "..........kkkkkkkkkkkk..........", "..........kgddk..kgddk..........", "........kkkgddkkkkgddkkk........", ".......kwwwkkkwwwwkkkwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "........k.......kw......k.......", ".......kck.kkk.kwww....kck......", "........kckwwwkwwwkkkkkck.......", ".........kwcccwkwkkwwwkk........", ".........kwcccakkkwcccwk........", ".........kwcccak.kwcccak........", "..........kwaak..kwcccak........", "......kkkkkkkkkkkkkwaakkkk......", ".....kwwwwwwwwwwwwwkkkwwwwk.....", ".....kwaaaaaaaaaaaaaaaaaaak.....", "......kkkkkkkkkkkkkkkkkkkk......", ".......kcaaaaaaaaaaaaaabk.......", ".......kcaaaaaaaaaaaaaabk.......", "........kckkkkkkkkkkkkbk........", "........kkaaaaaaaaaaaakk........", "........kkabbbbbbbbbbbkk........", ".........kkkkkkkkkkkkkk.........", ".........kcbbbbbbbbbbbk.........", "..........kkkkkkkkkkkk..........", "........kkkgddkkkkgddkkk........", ".......kwwkgddkwwkgddkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 7 Flamer
        listOf(
            listOf(".................k..............", "................krk.............", "................krk.............", "............k..krrrk..k.........", "...........krk.krrrk.krk........", "...........krrkkrrrkkrrk........", "..........krrrkwkrkwkrrk........", "..........krrkwywkwokrrk........", "..........krrkwywkwokrrk........", "..........krkwywwwyywkrk........", "........kkkkkkkkkkkkkkkk........", ".......kwwwwwwwwwwwwwwwwk.......", ".......kwdddddddddddddddk.......", "........kkkkkkkkkkkkkkkk........", "........kgddkkkkkkkkdddk........", "........kgdkcccccccckddk........", ".......kgddkcaaaaaabkddgk.......", ".......kgddkcaaaaaabkdddk.......", ".......kgddkcbbbbbbbkdddk.......", ".......kgdddkkkkkkkkddddk.......", "......kgddddddddddddddddgk......", "......kgdddddddddddddddddk......", ".......kkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", ".................k..............", "................krk.............", "................krk.............", "............k..krrrk..k.........", "...........krk.krrrk.krk........", "...........krrkkrrrkkrrk........", "..........krrrkwkrkwkrrk........", "..........krrkwywkwokrrk........", "..........krrkwywkwokrrk........", "..........krkwywwwyywkrk........", "........kkkkkkkkkkkkkkkk........", ".......kwwwwwwwwwwwwwwwwk.......", ".......kwdddddddddddddddk.......", "........kkkkkkkkkkkkkkkk........", "........kgddkkkkkkkkdddk........", "........kgdkcccccccckddk........", ".......kgddkcaaaaaabkddgk.......", ".......kgddkcaaaaaabkdddk.......", ".......kgddkcbbbbbbbkdddk.......", ".......kgdddkkkkkkkkddddk.......", "......kgddddddddddddddddgk......", "......kgdddddddddddddddddk......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................ywy.............", "..............yywwwyy...........", "................ywy.............", "............k..yryry..k.........", "...........krk.kryrk.krk........", "...........krrkkrrrkkrrk........", "..........krrrkwkrkwkrrk........", "..........krrkwywkwokrrk........", "..........krrkwywkwokrrk........", "..........krkwywwwyywkrk........", "........kkkkkkkkkkkkkkkk........", ".......kwwwwwwwwwwwwwwwwk.......", ".......kwdddddddddddddddk.......", "........kkkkkkkkkkkkkkkk........", "........kgddkkkkkkkkdddk........", "........kgdkcccccccckddk........", ".......kgddkcaaaaaabkddgk.......", ".......kgddkcaaaaaabkdddk.......", ".......kgddkcbbbbbbbkdddk.......", ".......kgdddkkkkkkkkddddk.......", "......kgddddddddddddddddgk......", "......kgdddddddddddddddddk......", ".......kkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf(".................w..............", "................www.............", "................kwk.............", "................krk.............", "............k..krrrk..k.........", "...........krk.krrrk.krk........", "...........krrkkrrrkkrrk........", "..........krrrkwkrkwkrrk........", "..........krrkwywkwokrrk........", "..........krrkwywkwokrrk........", "..........krkwywwwyywkrk........", "........kkkkkkkkkkkkkkkk........", ".......kwwwwwwwwwwwwwwwwk.......", ".......kwdddddddddddddddk.......", "........kkkkkkkkkkkkkkkk........", "........kgddkkkkkkkkdddk........", "........kgdkcccccccckddk........", ".......kgddkcaaaaaabkddgk.......", ".......kgddkcaaaaaabkdddk.......", ".......kgddkcbbbbbbbkdddk.......", ".......kgdddkkkkkkkkddddk.......", "......kgddddddddddddddddgk......", "......kgdddddddddddddddddk......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 8 Mortar
        listOf(
            listOf("................................", ".....................k..........", "....................kwk.........", "..................kkwrwk........", ".................kwwggrwk.......", "..................kwgggrwk......", ".................kgkwdggrwk.....", ".................kgdkkwgggwk....", "................kgddddkwgdk.....", "...............kgddddddkwk......", "..............kgddddddddk.......", "..............kgdddddddk........", ".............kgdddddddk.........", "............kkkddddddk..........", "...........kwwwkdddddk..........", "..........kwgggwkdddk...........", "........kkwggdggwkdkkkkk........", ".......kckwgdddgdkkccccck.......", ".......kckwggdggdkaaaaabk.......", ".......kcakwgggdkaaaaaabk.......", ".......kcaakwddkaaaaaaabk.......", ".......kcbbbkkkbbbbbbbbbk.......", ".......kkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", ".....................k..........", "....................kwk.........", "..................kkwrwk........", ".................kwwggrwk.......", "..................kwgggrwk......", ".................kgkwdggrwk.....", ".................kgdkkwgggwk....", "................kgddddkwgdk.....", "...............kgddddddkwk......", "..............kgddddddddk.......", "..............kgdddddddk........", ".............kgdddddddk.........", "............kkkddddddk..........", "...........kwwwkdddddk..........", "..........kwgggwkdddk...........", "........kkwggdggwkdkkkkk........", ".......kckwgdddgdkkccccck.......", ".......kckwggdggdkaaaaabk.......", ".......kcakwgggdkaaaaaabk.......", ".......kcaakwddkaaaaaaabk.......", ".......kcbbbkkkbbbbbbbbbk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf(".....................y..........", "...................y.y.y........", "....................ywy.........", "..................yywwwyy.......", ".................kwwywywk.......", "..................kygygywk......", ".................kgkwyggrwk.....", ".................kgdkkwgggwk....", "................kgddddkwgdk.....", "...............kgddddddkwk......", "..............kgddddddddk.......", "..............kgdddddddk........", ".............kgdddddddk.........", "............kkkddddddk..........", "...........kwwwkdddddk..........", "..........kwgggwkdddk...........", "........kkwggdggwkdkkkkk........", ".......kckwgdddgdkkccccck.......", ".......kckwggdggdkaaaaabk.......", ".......kcakwgggdkaaaaaabk.......", ".......kcaakwddkaaaaaaabk.......", ".......kcbbbkkkbbbbbbbbbk.......", ".......kkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", ".....................w..........", "....................www.........", "..................kkwwwk........", ".................kwwggrwk.......", "..................kwgggrwk......", ".................kgkwdggrwk.....", ".................kgdkkwgggwk....", "................kgddddkwgdk.....", "...............kgddddddkwk......", "..............kgddddddddk.......", "..............kgdddddddk........", ".............kgdddddddk.........", "............kkkddddddk..........", "...........kwwwkdddddk..........", "..........kwgggwkdddk...........", "........kkwggdggwkdkkkkk........", ".......kckwgdddgdkkccccck.......", ".......kckwggdggdkaaaaabk.......", ".......kcakwgggdkaaaaaabk.......", ".......kcaakwddkaaaaaaabk.......", ".......kcbbbkkkbbbbbbbbbk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 9 Laser
        listOf(
            listOf("................................", "................................", "................................", "................................", "................................", ".........kk..kk..kk.............", "........kddkkddkkddk............", "........kddkkddkkddk............", "........kddkkddkkddk............", ".......kccccccccccck............", ".......kcaaaaaaaaabkkkk.........", ".......kcawwwwaaaakrrrrk........", ".......kcawccaaaaakrrrrkkkkkk...", ".......kcawaaaaaaakrrrrwwwwwwk..", ".......kcaaaaaaaaakrrrrwgggggk..", ".......kcaaaaaaaaakrrrrkkkkkk...", ".......kcagggggggakrrrrk........", ".......kcaaaaaaaaabkkkk.........", ".......kcbbbbbbbbbbk............", "........kkkkkkkkkkk.............", "........kgggggggggk.............", "........kgddddddddkkkkkk........", ".......kwkkkkkkkkkwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", ".........kk..kk..kk.............", "........kddkkddkkddk............", "........kddkkddkkddk............", "........kddkkddkkddk............", ".......kccccccccccck............", ".......kcaaaaaaaaabkkkk.........", ".......kcawwwwaaaakrrrrk........", ".......kcawccaaaaakrrrrkkkkkk...", ".......kcawaaaaaaakrrrrwwwwwwk..", ".......kcaaaaaaaaakrrrrwgggggk..", ".......kcaaaaaaaaakrrrrkkkkkk...", ".......kcagggggggakrrrrk........", ".......kcaaaaaaaaabkkkk.........", ".......kcbbbbbbbbbbk............", "........kkkkkkkkkkk.............", "........kgggggggggkkkkkk........", ".......kkgddddddddkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", ".........kk..kk..kk.............", "........kddkkddkkddk............", "........kddkkddkkddk............", "........kddkkddkkddk............", ".......kccccccccccck............", ".......kcaaaaaaaaabkkkk......y..", ".......kcawwwwaaaakrrrrk...y.y.y", ".......kcawccaaaaakrrrrkkkkkywy.", ".......kcawaaaaaaakrrrrwwwyywwwy", ".......kcaaaaaaaaakrrrrwggggywy.", ".......kcaaaaaaaaakrrrrkkkkyky.y", ".......kcagggggggakrrrrk.....y..", ".......kcaaaaaaaaabkkkk.........", ".......kcbbbbbbbbbbk............", "........kkkkkkkkkkk.............", "........kgggggggggk.............", "........kgddddddddkkkkkk........", ".......kwkkkkkkkkkwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", ".......kk..kk..kk...............", "......kddkkddkkddk..............", "......kddkkddkkddk..............", "......kddkkddkkddk..............", ".....kccccccccccck..............", ".....kcaaaaaaaaabkkkk...........", ".....kcawwwwaaaakrrrrk..........", ".....kcawccaaaaakrrrrkkkkkk..w..", ".....kcawaaaaaaakrrrrwwwwwwkwww.", ".....kcaaaaaaaaakrrrrwgggggk.w..", ".....kcaaaaaaaaakrrrrkkkkkk.....", ".....kcagggggggakrrrrk..........", ".....kcaaaaaaaaabkkkk...........", ".....kcbbbbbbbbbbk..............", "......kkkkkkkkkkk...............", "......kgggggggggk...............", "......kgddddddddkkkkkkkk........", ".......kkkkkkkkkwwwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 10 Pulsar
        listOf(
            listOf("...............k................", ".....k........kwk........k......", "....kckk......kwk......kkck.....", ".....kcck.....kwk.....kcck......", "......kkckkkkkkkkkkkkkckk.......", ".......kccccckkkkkccccck........", "......kcaaakkwwwwwkkaaack.......", ".....kcaakkwwckkkcwwkkaack......", ".....kcakwwcckwwwkccwwkabk......", "....kcaakwcckwwwwwkccakaack.....", "...kcaakwcckwwwwwwwkccwkaack....", "..kcaaakwcckwwwwwwgkccakaaack...", "...kcaakwcckwwwwwwgkccakaabk....", "....kcaakwcckwwwwgkccakaabk.....", ".....kcakwacckwggkccaakabk......", ".....kcaakkwackkkcaakkaabk......", "......kcaaakkwaaaakkaaabk.......", ".......kcbbbbkkkkkbbbbbk........", "........kkkkkkkkkkkkkkk.........", ".........kaaaaaaaaaaaak.........", ".........kabbbbbbbbbbbk.........", "........kkabbbbbbbbbbbkk........", ".......kwwkkkkkkkkkkkkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "...............k................", ".....k........kwk........k......", "....kckk......kwk......kkck.....", ".....kcck.....kwk.....kcck......", "......kkckkkkkkkkkkkkkckk.......", ".......kccccckkkkkccccck........", "......kcaaakkwwwwwkkaaack.......", ".....kcaakkwwckkkcwwkkaack......", ".....kcakwwcckwwwkccwwkabk......", "....kcaakwcckwwwwwkccakaack.....", "...kcaakwcckwwwwwwwkccwkaack....", "..kcaaakwcckwwwwwwgkccakaaack...", "...kcaakwcckwwwwwwgkccakaabk....", "....kcaakwcckwwwwgkccakaabk.....", ".....kcakwacckwggkccaakabk......", ".....kcaakkwackkkcaakkaabk......", "......kcaaakkwaaaakkaaabk.......", ".......kcbbbbkkkkkbbbbbk........", "........kkkkkkkkkkkkkkk.........", ".........kaaaaaaaaaaaak.........", "........kkabbbbbbbbbbbkk........", ".......kwkabbbbbbbbbbbkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("...............k................", ".....k........kwk........k......", "....kckk......kyk......kkck.....", ".....kcck....ykyky....kcck......", "......kkckkkkkywykkkkkckk.......", ".......kccccyywwwyycccck........", "......kcaaakkwywywkkaaack.......", ".....kcaakkwwykykywwkkaack......", ".....kcakwwcckwywkccwwkabk......", "....kcaakwcckwwwwwkccakaack.....", "...kcaakwcckwwwwwwwkccwkaack....", "..kcaaakwcckwwwwwwgkccakaaack...", "...kcaakwcckwwwwwwgkccakaabk....", "....kcaakwcckwwwwgkccakaabk.....", ".....kcakwacckwggkccaakabk......", ".....kcaakkwackkkcaakkaabk......", "......kcaaakkwaaaakkaaabk.......", ".......kcbbbbkkkkkbbbbbk........", "........kkkkkkkkkkkkkkk.........", ".........kaaaaaaaaaaaak.........", ".........kabbbbbbbbbbbk.........", "........kkabbbbbbbbbbbkk........", ".......kwwkkkkkkkkkkkkwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "...............k................", ".....k........kwk........k......", "....kckk......kwk......kkck.....", ".....kcck.....kwk.....kcck......", "......kkckkkkkwwwkkkkkckk.......", ".......kccccckkwkkccccck........", "......kcaaakkwwwwwkkaaack.......", ".....kcaakkwwckkkcwwkkaack......", ".....kcakwwcckwwwkccwwkabk......", "....kcaakwcckwwwwwkccakaack.....", "...kcaakwcckwwwwwwwkccwkaack....", "..kcaaakwcckwwwwwwgkccakaaack...", "...kcaakwcckwwwwwwgkccakaabk....", "....kcaakwcckwwwwgkccakaabk.....", ".....kcakwacckwggkccaakabk......", ".....kcaakkwackkkcaakkaabk......", "......kcaaakkwaaaakkaaabk.......", ".......kcbbbbkkkkkbbbbbk........", "........kkkkkkkkkkkkkkk.........", ".........kaaaaaaaaaaaak.........", "........kkabbbbbbbbbbbkk........", ".......kwkabbbbbbbbbbbkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 11 Mint
        listOf(
            listOf("................................", "................................", "............kkkkkkkk............", "...........kggggggggk...........", "...........kgdddddddk...........", "............kkggggkk............", ".............kgdddk.............", "...........kkkgdddkkk...........", "..........krrrrrrrrrrk..........", "..........kkkkkkkkkkkk..........", "..........kwwwwwwwwwwk..........", "..........kwwyyyyyyyok..........", ".........kwwwwyyyyyyywk.........", ".........kwwwgoyyyyyyok.........", ".........kwwwgyoyyyyyok.........", "........kwyywyyyoyyyyywk........", "........kwyyyyyyyoyyyyok........", "......kkkkkkkkkkkkkkkkkkkk......", ".....kooooooooooooooooooook.....", ".....kooooooooooooooooooook.....", ".....kooooooooogggooooooook.....", "......kkkkkkkkgdddgkkkkkkk......", ".......kwwwwwwkgddkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "............kkkkkkkk............", "...........kggggggggk...........", "...........kgdddddddk...........", "............kkggggkk............", ".............kgdddk.............", "...........kkkgdddkkk...........", "..........krrrrrrrrrrk..........", "..........kkkkkkkkkkkk..........", "..........kwwwwwwwwwwk..........", "..........kwwyyyyyyyok..........", ".........kwwwwyyyyyyywk.........", ".........kwwwgoyyyyyyok.........", ".........kwwwgyoyyyyyok.........", "........kwyywyyyoyyyyywk........", "........kwyyyyyyyoyyyyok........", "......kkkkkkkkkkkkkkkkkkkk......", ".....kooooooooooooooooooook.....", ".....kooooooooooooooooooook.....", ".....kooooooooogggooooooook.....", "......kkkkkkkkgdddgkkkkkkk......", "......kkkkkkkkkgddkkkkkkkk......", ".....kwwwwwwwwwkkkwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "............kkkkkkkk............", "...........kggggggggk...........", "...........kgdddddddk...........", "............kkggggkk............", ".............kgdddk.............", "...........kkkgdddkkk...........", "..........krrrrrryrrrk..........", "..........kkkkkykykykk..........", "..........kwwwwwywywwk..........", "..........kwwyyywwwyyk..........", ".........kwwwwyyywyyywk.........", ".........kwwwgoyyyyyyok.........", ".........kwwwgyoyyyyyok.........", "........kwyywyyyoyyyyywk........", "........kwyyyyyyyoyyyyok........", "......kkkkkkkkkkkkkkkkkkkk......", ".....kooooooooooooooooooook.....", ".....kooooooooooooooooooook.....", ".....kooooooooogggooooooook.....", "......kkkkkkkkgdddgkkkkkkk......", ".......kwwwwwwkgddkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "............kkkkkkkk............", "...........kggggggggk...........", "...........kgdddddddk...........", "............kkggggkk............", ".............kgdddk.............", "...........kkkgdddkkk...........", "..........krrrrrrrrrrk..........", "..........kkkkkkkwkkkk..........", "..........kwwwwwwwwwwk..........", "..........kwwyyyywyyok..........", ".........kwwwwyyyyyyywk.........", ".........kwwwgoyyyyyyok.........", ".........kwwwgyoyyyyyok.........", "........kwyywyyyoyyyyywk........", "........kwyyyyyyyoyyyyok........", "......kkkkkkkkkkkkkkkkkkkk......", ".....kooooooooooooooooooook.....", ".....kooooooooooooooooooook.....", ".....kooooooooogggooooooook.....", "......kkkkkkkkgdddgkkkkkkk......", "......kkkkkkkkkgddkkkkkkkk......", ".....kwwwwwwwwwkkkwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 12 Railgun
        listOf(
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "....kkkkkkkkkkkkkkkkkkkkkkk.....", "...kgkkkgggggggggggggggggggk....", "...kkwwwkddddddddddddddddddk....", "...kwgggwkkkkkkkkkkkkkkkkkkkkkk.", "..kwgggggwkcccccccccccckwwwwwwwk", "..kwgggggdkaccaaaccaaaakwwwwwwgk", "..kwgggggdkbccbbbccbbbbkwggggggk", "...kwgggdkkkkkkkkkkkkkkkkkkkkkk.", "...kkwddkddddddddddddddddddk....", "...kgkkkdddddddddddddddddddk....", "....kkkkkkkkkkkkkkkkkkkkkkk.....", "..........kcaaaaaabk............", "........kkkcbbbbbbbkkkkk........", ".......kwwwkkkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "....kkkkkkkkkkkkkkkkkkkkkkk.....", "...kgkkkgggggggggggggggggggk....", "...kkwwwkddddddddddddddddddk....", "...kwgggwkkkkkkkkkkkkkkkkkkkkkk.", "..kwgggggwkcccccccccccckwwwwwwwk", "..kwgggggdkaccaaaccaaaakwwwwwwgk", "..kwgggggdkbccbbbccbbbbkwggggggk", "...kwgggdkkkkkkkkkkkkkkkkkkkkkk.", "...kkwddkddddddddddddddddddk....", "...kgkkkdddddddddddddddddddk....", "....kkkkkkkkkkkkkkkkkkkkkkk.....", "........kkkcaaaaaabkkkkk........", ".......kwwkcbbbbbbbkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "....kkkkkkkkkkkkkkkkkkkkkkk.....", "...kgkkkgggggggggggggggggggk...y", "...kkwwwkddddddddddddddddddk.y.y", "...kwgggwkkkkkkkkkkkkkkkkkkkkkyw", "..kwgggggwkcccccccccccckwwwwyyww", "..kwgggggdkaccaaaccaaaakwwwwwwyw", "..kwgggggdkbccbbbccbbbbkwggggygy", "...kwgggdkkkkkkkkkkkkkkkkkkkkkky", "...kkwddkddddddddddddddddddk....", "...kgkkkdddddddddddddddddddk....", "....kkkkkkkkkkkkkkkkkkkkkkk.....", "..........kcaaaaaabk............", "........kkkcbbbbbbbkkkkk........", ".......kwwwkkkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "................................", "..kkkkkkkkkkkkkkkkkkkkkkk.......", ".kgkkkgggggggggggggggggggk......", ".kkwwwkddddddddddddddddddk......", ".kwgggwkkkkkkkkkkkkkkkkkkkkkk..w", "kwgggggwkcccccccccccckwwwwwwwkww", "kwgggggdkaccaaaccaaaakwwwwwwgk.w", "kwgggggdkbccbbbccbbbbkwggggggk..", ".kwgggdkkkkkkkkkkkkkkkkkkkkkk...", ".kkwddkddddddddddddddddddk......", ".kgkkkdddddddddddddddddddk......", "..kkkkkkkkkkkkkkkkkkkkkkk.......", "........kcaaaaaabk..............", "........kcbbbbbbbkkkkkkk........", ".......kwkkkkkkkkwwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 13 Glue
        listOf(
            listOf("................................", "................k...............", "...............kwk..............", "..............kwwwk.............", ".............kwwwgk.............", ".............kwwwwwk............", "............kwwwwwgk............", "...........kwggggggwk...........", "...........kkkkkkkkkk...........", "...........kwwwwwwwgk...........", ".........kkkwwwwwwwgkkk.........", "........kcckwgggggggkcck........", "........kcaakkkkkkkkaabk........", "........kcawwakwwwkaaabk........", "........kcawakwwwwwkaabk........", "......k.kcawakwwwwgkaabk..k.....", ".....kwkkcawakwwwwgkaabk.kwk....", ".....kwkkcawaakwggkaaabk.kwk....", ".....kwwkkkkkkkkkkkkkkkkkwak....", "....kwcaaaaaaaaaaaaaaaaaawcwk...", "....kwccwbbbbbbbbbbbbbbbwccak...", "....kwaaabbbbbbbbbbbbbbbwaaak...", ".....kkkkkkkkkkkkkkkkkkkkkkk....", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................k...............", "...............kwk..............", "..............kwwwk.............", ".............kwwwgk.............", ".............kwwwwwk............", "............kwwwwwgk............", "...........kwggggggwk...........", "...........kkkkkkkkkk...........", "...........kwwwwwwwgk...........", ".........kkkwwwwwwwgkkk.........", "........kcckwgggggggkcck........", "........kcaakkkkkkkkaabk........", "........kcawwakwwwkaaabk........", "........kcawakwwwwwkaabk........", "......k.kcawakwwwwgkaabk..k.....", ".....kwkkcawakwwwwgkaabk.kwk....", ".....kwkkcawaakwggkaaabk.kwk....", ".....kwwkkkkkkkkkkkkkkkkkwak....", "....kwcaaaaaaaaaaaaaaaaaawcwk...", "....kwccwbbbbbbbbbbbbbbbwccak...", "....kwaaabbbbbbbbbbbbbbbwaaak...", ".....kkkkkkkkkkkkkkkkkkkkkkk....", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf(".................y..............", "...............yky.y............", "...............kywy.............", "..............yywwwyy...........", ".............kwwywy.............", ".............kwywywy............", "............kwwwwygk............", "...........kwggggggwk...........", "...........kkkkkkkkkk...........", "...........kwwwwwwwgk...........", ".........kkkwwwwwwwgkkk.........", "........kcckwgggggggkcck........", "........kcaakkkkkkkkaabk........", "........kcawwakwwwkaaabk........", "........kcawakwwwwwkaabk........", "......k.kcawakwwwwgkaabk..k.....", ".....kwkkcawakwwwwgkaabk.kwk....", ".....kwkkcawaakwggkaaabk.kwk....", ".....kwwkkkkkkkkkkkkkkkkkwak....", "....kwcaaaaaaaaaaaaaaaaaawcwk...", "....kwccwbbbbbbbbbbbbbbbwccak...", "....kwaaabbbbbbbbbbbbbbbwaaak...", ".....kkkkkkkkkkkkkkkkkkkkkkk....", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................kw..............", "...............kwww.............", "..............kwwwk.............", ".............kwwwgk.............", ".............kwwwwwk............", "............kwwwwwgk............", "...........kwggggggwk...........", "...........kkkkkkkkkk...........", "...........kwwwwwwwgk...........", ".........kkkwwwwwwwgkkk.........", "........kcckwgggggggkcck........", "........kcaakkkkkkkkaabk........", "........kcawwakwwwkaaabk........", "........kcawakwwwwwkaabk........", "......k.kcawakwwwwgkaabk..k.....", ".....kwkkcawakwwwwgkaabk.kwk....", ".....kwkkcawaakwggkaaabk.kwk....", ".....kwwkkkkkkkkkkkkkkkkkwak....", "....kwcaaaaaaaaaaaaaaaaaawcwk...", "....kwccwbbbbbbbbbbbbbbbwccak...", "....kwaaabbbbbbbbbbbbbbbwaaak...", ".....kkkkkkkkkkkkkkkkkkkkkkk....", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 14 Flak
        listOf(
            listOf("................................", "................................", "....................k......k....", "...................krk...kkrk...", ".................kkrrk.kkrrrk...", "................krrrrkkrrrrrk...", "...............kgkkrrrgkkrrrk...", "..............kgdgkkkrdgkkkrk...", ".............kgdddggkgddggkk....", "............kgdddddkgdddddgk....", "............kgddddkgddddddk.....", "...........kgddddkgddddddk......", "..........kgdddddkgdddddk.......", "......kkkkgdddddkgdddddkk.......", ".....kcckgdddddkgdddddkcck......", ".....kcaakkkkkkkkkkkkkaabk......", ".....kcayyaaaaaaaaaaayyabk......", ".....kcayyaaaaaaaaaaayyabk......", ".....kkkkkkkkkkkkkkkkkkkkk......", ".....kaaaaaaaaaaaaaaaaaaak......", ".....kabbbbbbbbbbbbbbbbbbk......", ".....kabbbbbbbbbbbbbbbbbbk......", "......kkkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "....................k......k....", "...................krk...kkrk...", ".................kkrrk.kkrrrk...", "................krrrrkkrrrrrk...", "...............kgkkrrrgkkrrrk...", "..............kgdgkkkrdgkkkrk...", ".............kgdddggkgddggkk....", "............kgdddddkgdddddgk....", "............kgddddkgddddddk.....", "...........kgddddkgddddddk......", "..........kgdddddkgdddddk.......", "......kkkkgdddddkgdddddkk.......", ".....kcckgdddddkgdddddkcck......", ".....kcaakkkkkkkkkkkkkaabk......", ".....kcayyaaaaaaaaaaayyabk......", ".....kcayyaaaaaaaaaaayyabk......", ".....kkkkkkkkkkkkkkkkkkkkk......", ".....kaaaaaaaaaaaaaaaaaaak......", ".....kabbbbbbbbbbbbbbbbbbk......", ".....kabbbbbbbbbbbbbbbbbbk......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf(".......................y........", ".....................y.y.y......", "....................k.ywy..k....", "...................kyywwwyyrk...", ".................kkrrkywyrrrk...", "................krrrrykyryrrk...", "...............kgkkrrrgykrrrk...", "..............kgdgkkkrdgkkkrk...", ".............kgdddggkgddggkk....", "............kgdddddkgdddddgk....", "............kgddddkgddddddk.....", "...........kgddddkgddddddk......", "..........kgdddddkgdddddk.......", "......kkkkgdddddkgdddddkk.......", ".....kcckgdddddkgdddddkcck......", ".....kcaakkkkkkkkkkkkkaabk......", ".....kcayyaaaaaaaaaaayyabk......", ".....kcayyaaaaaaaaaaayyabk......", ".....kkkkkkkkkkkkkkkkkkkkk......", ".....kaaaaaaaaaaaaaaaaaaak......", ".....kabbbbbbbbbbbbbbbbbbk......", ".....kabbbbbbbbbbbbbbbbbbk......", "......kkkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "..................k....w.k......", ".................krk..wwwrk.....", "...............kkrrk.kkwrrk.....", "..............krrrrkkrrrrrk.....", ".............kgkkrrrgkkrrrk.....", "............kgdgkkkrdgkkkrk.....", "...........kgdddggkgddggkk......", "..........kgdddddkgdddddgk......", "..........kgddddkgddddddk.......", ".........kgddddkgddddddk........", "........kgdddddkgdddddk.........", "....kkkkgdddddkgdddddkk.........", "...kcckgdddddkgdddddkcck........", "...kcaakkkkkkkkkkkkkaabk........", "...kcayyaaaaaaaaaaayyabk........", "...kcayyaaaaaaaaaaayyabk........", "...kkkkkkkkkkkkkkkkkkkkk........", "...kaaaaaaaaaaaaaaaaaaak........", "...kabbbbbbbbbbbbbbbbbbk........", "...kabbbbbbbbbbbbbbbbbbk........", "....kkkkkkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 15 Sentry
        listOf(
            listOf("................................", "................................", "................................", "................................", "...........kkkkk................", ".........kkccccckk..............", "........kccaaaaacck.............", ".......kcaaaaaaaaack......kkk...", "......kcacaaaakkkaackkkkkkwwwk..", "......kccccaakkkkkabkgggggwgdk..", ".....kcaacaakkrrrkkackddddwgdk..", ".....kcaaaakkrrwrrkkbkddddwgdk..", ".....kcaaaakkrrrrrkkbkddddwgdk..", ".....kcaaaakkrrrrrkkbkkkkkwddk..", ".....kcaaaaakkrrrkkabk....kkk...", "......kcaaaaakkkkkabk...........", "......kcaaaaaakkkaabk...........", ".......kcaaaaaaaaabk............", "........kcbaaaaabbk.............", ".........kkcbbbbkkk.............", "........kggkkkkkgggk............", "........kgdddddddddkkkkk........", ".......kwkkkkkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "................................", "...........kkkkk................", ".........kkccccckk..............", "........kccaaaaacck.............", ".......kcaaaaaaaaack......kkk...", "......kcacaaaakkkaackkkkkkwwwk..", "......kccccaakkkkkabkgggggwgdk..", ".....kcaacaakkrrrkkackddddwgdk..", ".....kcaaaakkrrwrrkkbkddddwgdk..", ".....kcaaaakkrrrrrkkbkddddwgdk..", ".....kcaaaakkrrrrrkkbkkkkkwddk..", ".....kcaaaaakkrrrkkabk....kkk...", "......kcaaaaakkkkkabk...........", "......kcaaaaaakkkaabk...........", ".......kcaaaaaaaaabk............", "........kcbaaaaabbk.............", ".........kkcbbbbkkk.............", "........kggkkkkkgggkkkkk........", ".......kkgdddddddddkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", "...........kkkkk................", ".........kkccccckk..............", "........kccaaaaacck.............", ".......kcaaaaaaaaack......kkk...", "......kcacaaaakkkaackkkkkkwwwy..", "......kccccaakkkkkabkgggggwydy.y", ".....kcaacaakkrrrkkackddddwgywy.", ".....kcaaaakkrrwrrkkbkddddyywwwy", ".....kcaaaakkrrrrrkkbkddddwgywy.", ".....kcaaaakkrrrrrkkbkkkkkwydy.y", ".....kcaaaaakkrrrkkabk....kkky..", "......kcaaaaakkkkkabk...........", "......kcaaaaaakkkaabk...........", ".......kcaaaaaaaaabk............", "........kcbaaaaabbk.............", ".........kkcbbbbkkk.............", "........kggkkkkkgggk............", "........kgdddddddddkkkkk........", ".......kwkkkkkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", "................................", ".........kkkkk..................", ".......kkccccckk................", "......kccaaaaacck...............", ".....kcaaaaaaaaack......kkk.....", "....kcacaaaakkkaackkkkkkwwwk....", "....kccccaakkkkkabkgggggwgdk....", "...kcaacaakkrrrkkackddddwgdk.w..", "...kcaaaakkrrwrrkkbkddddwgdkwww.", "...kcaaaakkrrrrrkkbkddddwgdk.w..", "...kcaaaakkrrrrrkkbkkkkkwddk....", "...kcaaaaakkrrrkkabk....kkk.....", "....kcaaaaakkkkkabk.............", "....kcaaaaaakkkaabk.............", ".....kcaaaaaaaaabk..............", "......kcbaaaaabbk...............", ".......kkcbbbbkkk...............", "......kggkkkkkgggk..............", "......kgdddddddddkkkkkkk........", ".......kkkkkkkkkkwwwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 16 Beacon
        listOf(
            listOf("................................", "..............kkkkk.............", ".............kwwwwwk............", "............kwkkkyywk...........", "...........kwkwwwkyywk..........", "..........kwkwwwwwkyywk.........", "......kkk.kwkwwwwgkyyok.kkk.....", ".....kyyykkwkwwwwgkyyokkyyyk....", "......kkk.kwykwggkyyyok.kkk.....", "..........kwyykkkyyyyok.........", "...........kwyoooooyok..........", "..........kkkwyyyyyokk..........", ".........kgggkwooookggk.........", ".........kgdddkkkkkdddk.........", "..........kkkkkkkkkkkk..........", "..........kcaaaaaaaabk..........", ".........kcaaawwwwaaack.........", ".........kcaaawccaaaabk.........", "........kcaaaawaaaaaaack........", ".......kcaaaaaaaaaaaaaack.......", ".......kcaaaaaaaaaaaaaabk.......", "......kcbbbbbbbbbbbbbbbbck......", ".......kkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "..............kkkkk.............", ".............kwwwwwk............", "............kwkkkyywk...........", "...........kwkwwwkyywk..........", "..........kwkwwwwwkyywk.........", "......kkk.kwkwwwwgkyyok.kkk.....", ".....kyyykkwkwwwwgkyyokkyyyk....", "......kkk.kwykwggkyyyok.kkk.....", "..........kwyykkkyyyyok.........", "...........kwyoooooyok..........", "..........kkkwyyyyyokk..........", ".........kgggkwooookggk.........", ".........kgdddkkkkkdddk.........", "..........kkkkkkkkkkkk..........", "..........kcaaaaaaaabk..........", ".........kcaaawwwwaaack.........", ".........kcaaawccaaaabk.........", "........kcaaaawaaaaaaack........", ".......kcaaaaaaaaaaaaaack.......", ".......kcaaaaaaaaaaaaaabk.......", "......kcbbbbbbbbbbbbbbbbck......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................ywy.............", "..............yywwwyy...........", ".............kwwywyk............", "............kwkykyyyk...........", "...........kwkwwwyyywk..........", "..........kwkwwwwwkyywk.........", "......kkk.kwkwwwwgkyyok.kkk.....", ".....kyyykkwkwwwwgkyyokkyyyk....", "......kkk.kwykwggkyyyok.kkk.....", "..........kwyykkkyyyyok.........", "...........kwyoooooyok..........", "..........kkkwyyyyyokk..........", ".........kgggkwooookggk.........", ".........kgdddkkkkkdddk.........", "..........kkkkkkkkkkkk..........", "..........kcaaaaaaaabk..........", ".........kcaaawwwwaaack.........", ".........kcaaawccaaaabk.........", "........kcaaaawaaaaaaack........", ".......kcaaaaaaaaaaaaaack.......", ".......kcaaaaaaaaaaaaaabk.......", "......kcbbbbbbbbbbbbbbbbck......", ".......kkkkkkkkkkkkkkkkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf(".................w..............", "................www.............", "..............kkkwk.............", ".............kwwwwwk............", "............kwkkkyywk...........", "...........kwkwwwkyywk..........", "..........kwkwwwwwkyywk.........", "......kkk.kwkwwwwgkyyok.kkk.....", ".....kyyykkwkwwwwgkyyokkyyyk....", "......kkk.kwykwggkyyyok.kkk.....", "..........kwyykkkyyyyok.........", "...........kwyoooooyok..........", "..........kkkwyyyyyokk..........", ".........kgggkwooookggk.........", ".........kgdddkkkkkdddk.........", "..........kkkkkkkkkkkk..........", "..........kcaaaaaaaabk..........", ".........kcaaawwwwaaack.........", ".........kcaaawccaaaabk.........", "........kcaaaawaaaaaaack........", ".......kcaaaaaaaaaaaaaack.......", ".......kcaaaaaaaaaaaaaabk.......", "......kcbbbbbbbbbbbbbbbbck......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 17 Hex Totem
        listOf(
            listOf("..........k..........k..........", ".........kck........kck.........", ".........kck........kck.........", ".........kcck......kcbk.........", "........kcabk......kcack........", "........kcabkkkkkkkkcabk........", "........kcakkccccccckkbk........", "........kckccakkkkkacckk........", ".......kckcaakkkkkkkaackk.......", ".......kkcaakkkrrrkkkaack.......", ".......kcaakkkrrrrrkkkaack......", ".......kcakkkrrwwrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcaakkkrrrrrkkkaabk......", "........kcaakkkrrrkkkaabk.......", ".........kcaakkkkkkkaabk........", "..........kcbakkkkkabbk.........", "...........kkcbbbbbbkk..........", ".........kkkkkkkkkkkkkk.........", "........kggggggggggggggk........", "........kgdddddddddddddk........", ".......kwkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "..........k..........k..........", ".........kck........kck.........", ".........kck........kck.........", ".........kcck......kcbk.........", "........kcabk......kcack........", "........kcabkkkkkkkkcabk........", "........kcakkccccccckkbk........", "........kckccakkkkkacckk........", ".......kckcaakkkkkkkaackk.......", ".......kkcaakkkrrrkkkaack.......", ".......kcaakkkrrrrrkkkaack......", ".......kcakkkrrwwrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcaakkkrrrrrkkkaabk......", "........kcaakkkrrrkkkaabk.......", ".........kcaakkkkkkkaabk........", "..........kcbakkkkkabbk.........", "...........kkcbbbbbbkk..........", ".........kkkkkkkkkkkkkk.........", "........kggggggggggggggk........", ".......kkgdddddddddddddkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("..........k..........k..........", ".........kck........kck.........", ".........kck.....y..kck.........", ".........kcck..y.y.ycbk.........", "........kcabk...ywykcack........", "........kcabkkyywwwyyabk........", "........kcakkcccywyckkbk........", "........kckccakykykycckk........", ".......kckcaakkkkykkaackk.......", ".......kkcaakkkrrrkkkaack.......", ".......kcaakkkrrrrrkkkaack......", ".......kcakkkrrwwrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcaakkkrrrrrkkkaabk......", "........kcaakkkrrrkkkaabk.......", ".........kcaakkkkkkkaabk........", "..........kcbakkkkkabbk.........", "...........kkcbbbbbbkk..........", ".........kkkkkkkkkkkkkk.........", "........kggggggggggggggk........", "........kgdddddddddddddk........", ".......kwkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "..........k..........k..........", ".........kck........kck.........", ".........kck........kck.........", ".........kcck....w.kcbk.........", "........kcabk...wwwkcack........", "........kcabkkkkkwkkcabk........", "........kcakkccccccckkbk........", "........kckccakkkkkacckk........", ".......kckcaakkkkkkkaackk.......", ".......kkcaakkkrrrkkkaack.......", ".......kcaakkkrrrrrkkkaack......", ".......kcakkkrrwwrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcakkkrrrrrrrkkkabk......", ".......kcaakkkrrrrrkkkaabk......", "........kcaakkkrrrkkkaabk.......", ".........kcaakkkkkkkaabk........", "..........kcbakkkkkabbk.........", "...........kkcbbbbbbkk..........", ".........kkkkkkkkkkkkkk.........", "........kggggggggggggggk........", ".......kkgdddddddddddddkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 18 Gravity Well
        listOf(
            listOf("................................", "................................", ".............kkkkkkk............", "..........kkkccccccckkk.........", ".........kccckkkkkkkccck........", ".......kkcakkwwwwwwwkkackk......", "......kccakwwckkkkkcwwkacck.....", ".....kcaakwckkkkkkkkkcwkaack....", ".....kcakwckkkkkkkkkkkcwkabk....", "....kcakwckkkkkccckkkkkcwkack...", "....kcakwkkkkccawwcckkkkakabk...", "....kyykwkkkkcaawwabkkkkakyyk...", "....kcakwkkkkcbaaabbkkkkakabk...", "....kcakwckkkkkcbbkkkkkcakabk...", ".....kcakwckkkkkkkkkkkcakabk....", ".....kcaakwckkkkkkkkkcakaabk....", "......kcbakwackkkkkcaakabbk.....", ".......kkcakkwaaaaaakkabkk......", ".........kcbbkkkkkkkbbbk........", "..........kkkcbbbbbbkkk.........", "............kkkkkkkk............", "........kkkkkabbbbbkkkkk........", ".......kwwwwwkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", ".............kkkkkkk............", "..........kkkccccccckkk.........", ".........kccckkkkkkkccck........", ".......kkcakkwwwwwwwkkackk......", "......kccakwwckkkkkcwwkacck.....", ".....kcaakwckkkkkkkkkcwkaack....", ".....kcakwckkkkkkkkkkkcwkabk....", "....kcakwckkkkkccckkkkkcwkack...", "....kcakwkkkkccawwcckkkkakabk...", "....kyykwkkkkcaawwabkkkkakyyk...", "....kcakwkkkkcbaaabbkkkkakabk...", "....kcakwckkkkkcbbkkkkkcakabk...", ".....kcakwckkkkkkkkkkkcakabk....", ".....kcaakwckkkkkkkkkcakaabk....", "......kcbakwackkkkkcaakabbk.....", ".......kkcakkwaaaaaakkabkk......", ".........kcbbkkkkkkkbbbk........", "..........kkkcbbbbbbkkk.........", "........kkkkkkkkkkkkkkkk........", ".......kwwwwkabbbbbkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", ".............kkkkkkk............", "..........kkkccccccckkk.........", ".........kccckkkkykkccck........", ".......kkcakkwwywywykkackk......", "......kccakwwckkywycwwkacck.....", ".....kcaakwckkyywwwyycwkaack....", ".....kcakwckkkkkywykkkcwkabk....", "....kcakwckkkkkycykykkkcwkack...", "....kcakwkkkkccawycckkkkakabk...", "....kyykwkkkkcaawwabkkkkakyyk...", "....kcakwkkkkcbaaabbkkkkakabk...", "....kcakwckkkkkcbbkkkkkcakabk...", ".....kcakwckkkkkkkkkkkcakabk....", ".....kcaakwckkkkkkkkkcakaabk....", "......kcbakwackkkkkcaakabbk.....", ".......kkcakkwaaaaaakkabkk......", ".........kcbbkkkkkkkbbbk........", "..........kkkcbbbbbbkkk.........", "............kkkkkkkk............", "........kkkkkabbbbbkkkkk........", ".......kwwwwwkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "................................", "................................", ".............kkkkkkk............", "..........kkkccccccckkk.........", ".........kccckkkkkkkccck........", ".......kkcakkwwwwwwwkkackk......", "......kccakwwckkwwwcwwkacck.....", ".....kcaakwckkkkkwkkkcwkaack....", ".....kcakwckkkkkkkkkkkcwkabk....", "....kcakwckkkkkccckkkkkcwkack...", "....kcakwkkkkccawwcckkkkakabk...", "....kyykwkkkkcaawwabkkkkakyyk...", "....kcakwkkkkcbaaabbkkkkakabk...", "....kcakwckkkkkcbbkkkkkcakabk...", ".....kcakwckkkkkkkkkkkcakabk....", ".....kcaakwckkkkkkkkkcakaabk....", "......kcbakwackkkkkcaakabbk.....", ".......kkcakkwaaaaaakkabkk......", ".........kcbbkkkkkkkbbbk........", "..........kkkcbbbbbbkkk.........", "........kkkkkkkkkkkkkkkk........", ".......kwwwwkabbbbbkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 19 Shredder
        listOf(
            listOf("..............kkkkk.............", ".............kkkkkkk............", "...........kkwwwwwwwkk..........", ".........kkwwgkkkkkgwwkk........", "........kwwgkkccccckkgwwk.......", ".......kwggkccaaaaacckggwk......", "......kwggkcaaaakaaaackggwk.....", "....kkkwgkcaaaakkkaaaackgdkkk...", "...kwkwgkcaaaakkkkkaaaackgwkwk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaaakkkkkaaaabkgdkgk..", "....kkkwgkcaaaakkkaaaabkgdkkk...", "......kwggkcaaaakaaaabkggdk.....", ".......kwggkcbaaaaabbkggdk......", "........kwdgkkcbbbbkkgddk.......", ".........kkwdgkkkkkgddkk........", "...........kkwddddddkk..........", "............kkkkkkkk............", "............kabbbbbk............", "........kkkkkabbbbbkkkkk........", ".......kwwwwwkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "..............kkkkk.............", ".............kkkkkkk............", "...........kkwwwwwwwkk..........", ".........kkwwgkkkkkgwwkk........", "........kwwgkkccccckkgwwk.......", ".......kwggkccaaaaacckggwk......", "......kwggkcaaaakaaaackggwk.....", "....kkkwgkcaaaakkkaaaackgdkkk...", "...kwkwgkcaaaakkkkkaaaackgwkwk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaaakkkkkaaaabkgdkgk..", "....kkkwgkcaaaakkkaaaabkgdkkk...", "......kwggkcaaaakaaaabkggdk.....", ".......kwggkcbaaaaabbkggdk......", "........kwdgkkcbbbbkkgddk.......", ".........kkwdgkkkkkgddkk........", "...........kkwddddddkk..........", "............kkkkkkkk............", "........kkkkkabbbbbkkkkk........", ".......kwwwwkabbbbbkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("..............kkkkk.............", ".............kkkkkkk............", "...........kkwwwwwwwkk..........", ".........kkwwgkkkkkgwwkk........", "........kwwgkkcccyckkgwwk.......", ".......kwggkccayayayckggwk......", "......kwggkcaaaaywyaackggwk.....", "....kkkwgkcaaayywwwyyackgdkkk...", "...kwkwgkcaaaakkywyaaaackgwkwk..", "...kwkwgkcaaakkyyykyaaabkgdkgk..", "...kwkwgkcaaakkkyykkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaaakkkkkaaaabkgdkgk..", "....kkkwgkcaaaakkkaaaabkgdkkk...", "......kwggkcaaaakaaaabkggdk.....", ".......kwggkcbaaaaabbkggdk......", "........kwdgkkcbbbbkkgddk.......", ".........kkwdgkkkkkgddkk........", "...........kkwddddddkk..........", "............kkkkkkkk............", "............kabbbbbk............", "........kkkkkabbbbbkkkkk........", ".......kwwwwwkkkkkkwwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "..............kkkkk.............", ".............kkkkkkk............", "...........kkwwwwwwwkk..........", ".........kkwwgkkkkkgwwkk........", "........kwwgkkccccckkgwwk.......", ".......kwggkccaaawacckggwk......", "......kwggkcaaaawwwaackggwk.....", "....kkkwgkcaaaakkwaaaackgdkkk...", "...kwkwgkcaaaakkkkkaaaackgwkwk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaakkkykkkaaabkgdkgk..", "...kwkwgkcaaaakkkkkaaaabkgdkgk..", "....kkkwgkcaaaakkkaaaabkgdkkk...", "......kwggkcaaaakaaaabkggdk.....", ".......kwggkcbaaaaabbkggdk......", "........kwdgkkcbbbbkkgddk.......", ".........kkwdgkkkkkgddkk........", "...........kkwddddddkk..........", "............kkkkkkkk............", "........kkkkkabbbbbkkkkk........", ".......kwwwwkabbbbbkwwwwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 20 Reaper
        listOf(
            listOf("........................kkk.....", ".......................kwwwk....", ".............kkkkk....kwwccwk...", "............kccccck..kwwwwccwk..", "...........kcaaaaack.kwcwcccak..", "..........kcaaaaaaackkwcccccak..", ".........kcaakkkkkaackkwcccak...", "........kcaakkkkkkkaackkwaak....", "........kcakkkkkkkkkabkkkkk.....", "........kckkkrkkkrkkkbkkook.....", "........kckkkrkkkrkkkbkkook.....", "........kckkkkkkkkkkkbkkook.....", ".........kckkkkkkkkkbk.kook.....", ".........kkckkkkkkkbkk.kook.....", ".........kckckkkkkbkbk.kook.....", ".........kcwwwwwwwwwbk.kook.....", ".........kcaakkkkkaabk.kook.....", "........kcaaaaaaaaaaackkook.....", "........kkkkkkkkkkkkkkkkook.....", "........kaaaaaaaaaaaaakkook.....", ".......kkabbbbbbbbbbbbkkook.....", ".......kkabbbbbbbbbbbbkkook.....", ".......kkkkkkkkkkkkkkkkwkk......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "........................kkk.....", ".......................kwwwk....", ".............kkkkk....kwwccwk...", "............kccccck..kwwwwccwk..", "...........kcaaaaack.kwcwcccak..", "..........kcaaaaaaackkwcccccak..", ".........kcaakkkkkaackkwcccak...", "........kcaakkkkkkkaackkwaak....", "........kcakkkkkkkkkabkkkkk.....", "........kckkkrkkkrkkkbkkook.....", "........kckkkrkkkrkkkbkkook.....", "........kckkkkkkkkkkkbkkook.....", ".........kckkkkkkkkkbk.kook.....", ".........kkckkkkkkkbkk.kook.....", ".........kckckkkkkbkbk.kook.....", ".........kcwwwwwwwwwbk.kook.....", ".........kcaakkkkkaabk.kook.....", "........kcaaaaaaaaaaackkook.....", "........kkkkkkkkkkkkkkkkook.....", "........kaaaaaaaaaaaaakkook.....", ".......kkabbbbbbbbbbbbkkook.....", ".......kkabbbbbbbbbbbbkkook.....", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("........................kkky....", ".......................kwywy.y..", ".............kkkkk....kwwcywy...", "............kccccck..kwwyywwwyy.", "...........kcaaaaack.kwcwcywyk..", "..........kcaaaaaaackkwccycyay..", ".........kcaakkkkkaackkwcccyk...", "........kcaakkkkkkkaackkwaak....", "........kcakkkkkkkkkabkkkkk.....", "........kckkkrkkkrkkkbkkook.....", "........kckkkrkkkrkkkbkkook.....", "........kckkkkkkkkkkkbkkook.....", ".........kckkkkkkkkkbk.kook.....", ".........kkckkkkkkkbkk.kook.....", ".........kckckkkkkbkbk.kook.....", ".........kcwwwwwwwwwbk.kook.....", ".........kcaakkkkkaabk.kook.....", "........kcaaaaaaaaaaackkook.....", "........kkkkkkkkkkkkkkkkook.....", "........kaaaaaaaaaaaaakkook.....", ".......kkabbbbbbbbbbbbkkook.....", ".......kkabbbbbbbbbbbbkkook.....", ".......kkkkkkkkkkkkkkkkwkk......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("......................kkk.......", ".....................kwwwk......", "...........kkkkk....kwwccwkw....", "..........kccccck..kwwwwccwww...", ".........kcaaaaack.kwcwcccaw....", "........kcaaaaaaackkwcccccak....", ".......kcaakkkkkaackkwcccak.....", "......kcaakkkkkkkaackkwaak......", "......kcakkkkkkkkkabkkkkk.......", "......kckkkrkkkrkkkbkkook.......", "......kckkkrkkkrkkkbkkook.......", "......kckkkkkkkkkkkbkkook.......", ".......kckkkkkkkkkbk.kook.......", ".......kkckkkkkkkbkk.kook.......", ".......kckckkkkkbkbk.kook.......", ".......kcwwwwwwwwwbk.kook.......", ".......kcaakkkkkaabk.kook.......", "......kcaaaaaaaaaaackkook.......", "......kkkkkkkkkkkkkkkkook.......", "......kaaaaaaaaaaaaakkook.......", ".....kkabbbbbbbbbbbbkkook.......", ".....kkabbbbbbbbbbbbkkook.......", "......kkkkkkkkkkkkkkkwkkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        ),
        // 21 Chronolith
        listOf(
            listOf("..............kkkk..............", ".............kwwwwk.............", ".............kwyyok.............", ".........kkkkkwoookkkkk.........", "........kckkkkkkkkkkkkck........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddddddddkk........", "........kckkkkkkkkkkkkbk........", "........kcakwccccccakabk........", ".....kk.kcaakwccccakaabk.kk.....", "....kcckkcaakwccccakaabkkcck....", "....kcckkcaaakwccakaaabkkcck....", "....kcckkcaaaakkkkaaaabkkcck....", "....kcckkcaaaakwwkaaaabkkcck....", ".....kk.kcaaakwyywkaaabk.kk.....", "........kcaakwyyyywkaabk........", "........kcaakwyyyyokaabk........", "........kckkkkkkkkkkkkbk........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddddddddkk........", "........kakkkkkkkkkkkkbk........", "........kabbbbbbbbbbbbbk........", ".......kwkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "..............kkkk..............", ".............kwwwwk.............", ".............kwyyok.............", ".........kkkkkwoookkkkk.........", "........kckkkkkkkkkkkkck........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddddddddkk........", "........kckkkkkkkkkkkkbk........", "........kcakwccccccakabk........", ".....kk.kcaakwccccakaabk.kk.....", "....kcckkcaakwccccakaabkkcck....", "....kcckkcaaakwccakaaabkkcck....", "....kcckkcaaaakkkkaaaabkkcck....", "....kcckkcaaaakwwkaaaabkkcck....", ".....kk.kcaaakwyywkaaabk.kk.....", "........kcaakwyyyywkaabk........", "........kcaakwyyyyokaabk........", "........kckkkkkkkkkkkkbk........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddddddddkk........", "........kakkkkkkkkkkkkbk........", ".......kkabbbbbbbbbbbbbkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("..............kkkk..............", ".............kwwwwk.............", ".............kwyyok.............", ".........kkkkkwoookkkkk.........", "........kckkkkkkkykkkkck........", "........kkwwwwwywywywwkk........", "........kkwdddddywydddkk........", "........kckkkkyywwwyykbk........", "........kcakwcccywyakabk........", ".....kk.kcaakwcycyayaabk.kk.....", "....kcckkcaakwcccyakaabkkcck....", "....kcckkcaaakwccakaaabkkcck....", "....kcckkcaaaakkkkaaaabkkcck....", "....kcckkcaaaakwwkaaaabkkcck....", ".....kk.kcaaakwyywkaaabk.kk.....", "........kcaakwyyyywkaabk........", "........kcaakwyyyyokaabk........", "........kckkkkkkkkkkkkbk........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddddddddkk........", "........kakkkkkkkkkkkkbk........", "........kabbbbbbbbbbbbbk........", ".......kwkkkkkkkkkkkkkkwk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................"),
            listOf("................................", "..............kkkk..............", ".............kwwwwk.............", ".............kwyyok.............", ".........kkkkkwoookkkkk.........", "........kckkkkkkkkkkkkck........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddwwwdddkk........", "........kckkkkkkkwkkkkbk........", "........kcakwccccccakabk........", ".....kk.kcaakwccccakaabk.kk.....", "....kcckkcaakwccccakaabkkcck....", "....kcckkcaaakwccakaaabkkcck....", "....kcckkcaaaakkkkaaaabkkcck....", "....kcckkcaaaakwwkaaaabkkcck....", ".....kk.kcaaakwyywkaaabk.kk.....", "........kcaakwyyyywkaabk........", "........kcaakwyyyyokaabk........", "........kckkkkkkkkkkkkbk........", "........kkwwwwwwwwwwwwkk........", "........kkwdddddddddddkk........", "........kakkkkkkkkkkkkbk........", ".......kkabbbbbbbbbbbbbkk.......", "......kkkkkkkkkkkkkkkkkkkk......", ".....kwwwwwwwwwwwwwwwgggggk.....", ".....kwggddggggddgggggddddk.....", ".....kwddddddddddddddgddddk.....", "......kkkkkkkkkkkkkkkkkkkk......", "................................", "................................", "................................", "................................")
        )
    )

    /** Muzzle position per tower, in sprite pixels from the sprite centre (facing right). */
    private val MUZZLE: Array<FloatArray> = arrayOf(
        floatArrayOf(32.5f, -7.5f),
        floatArrayOf(27.5f, -22.5f),
        floatArrayOf(-2.5f, -32.5f),
        floatArrayOf(32.5f, 2.5f),
        floatArrayOf(2.5f, -27.5f),
        floatArrayOf(32.5f, -12.5f),
        floatArrayOf(2.5f, -32.5f),
        floatArrayOf(2.5f, -37.5f),
        floatArrayOf(12.5f, -32.5f),
        floatArrayOf(32.5f, -7.5f),
        floatArrayOf(-2.5f, -27.5f),
        floatArrayOf(2.5f, -12.5f),
        floatArrayOf(37.5f, -7.5f),
        floatArrayOf(2.5f, -32.5f),
        floatArrayOf(17.5f, -32.5f),
        floatArrayOf(32.5f, -12.5f),
        floatArrayOf(2.5f, -37.5f),
        floatArrayOf(2.5f, -27.5f),
        floatArrayOf(2.5f, -22.5f),
        floatArrayOf(2.5f, -22.5f),
        floatArrayOf(27.5f, -32.5f),
        floatArrayOf(2.5f, -22.5f)
    )

    private val tCache = HashMap<Int, Bitmap>()

    fun tower(id: Int, frame: Int = 0): Bitmap = tCache.getOrPut(id * TOWER_FRAMES + frame) {
        Pix.make(TFR[id][frame], Pix.palette(TOWERS[id].color), 5, 2)
    }

    /** x/y offset (px, facing right, relative to the tower centre as drawn) of the muzzle for flash effects. */
    fun muzzleX(id: Int): Float = MUZZLE[id][0]
    fun muzzleY(id: Int): Float = MUZZLE[id][1]
    // ---------------------------------------------------------------- icons
    val heart: Bitmap by lazy {
        Pix.make(
            listOf(".kkkkk....kkkkk.", "krrrrrk..krrrrrk", "krwwwrrkkrrrrrrk", "krwwrrrrrrrrrrrk", "krwrrrrrrrrrrrrk", "krrrrrrrrrrrrrrk", "krrrrrrrrrrrrrrk", ".krrrrrrrrrrrrk.", "..krrrrrrrrrrk..", "...krrrrrrrrk...", "....krrrrrrk....", ".....krrrrk.....", "......krrk......", ".......kk......."),
            Pix.palette(col(0xFFE0453A)), 3, 2
        )
    }

    val coin: Bitmap by lazy {
        Pix.make(
            listOf(".....kkkkkk.....", "...kkyyyyyykk...", "..kyyyyyyyyyyk..", ".kyywwwwwwwwyyk.", ".kywyyyyyyyywyk.", "kyywyyyooyyywyyk", "kyywyyooooyywyyk", "kyywyyooooyywyyk", "kyywyyooooyywyyk", "kyywyyooooyywyyk", "kyywyyyooyyywyyk", ".kyyoyyyyyyoyyk.", ".kyyyooooooyyyk.", "..kyyyyyyyyyyk..", "...kkyyyyyykk...", ".....kkkkkk....."),
            Pix.palette(col(0xFFFFD84A)), 3, 2
        )
    }

    // ---------------------------------------------------------------- projectile sprites
    // Sprite-based shots (palette-tinted like everything else): fused mortar shell, toxic and glue globs.
    const val PROJ_MORTAR = 0
    const val PROJ_POISON = 1
    const val PROJ_GLUE = 2

    private val SHELL_FRAMES = listOf(
            listOf("..........k.........", ".........kwk........", "........kwywk.......", "........krrrk.......", ".......kwrrrwk......", "......kwooooowk.....", ".......kkookkk......", "........kkkkk.......", "......kkgggggkk.....", ".....kggdddddggk....", "....kgggdddddddgk...", "...kgdggddddddddgk..", "...kgdggdddddddddk..", "..kgdddddddddddddgk.", "..kgkkkkkkkkkkkkkdk.", "..kkrrrrrrrrrrrrrkk.", "..kkrrrrrrrrrrrrrkk.", "..kkrrrrrrrrrrrrrkk.", "...kkkkkkkkkkkkkkk..", "...kgddddddddddddk..", "....kgddddddddddk...", ".....kgddddddddk....", "......kkgddddkk.....", "........kkkkk......."),
            listOf("............k.......", "...........kwk......", "......k...kwok......", ".....kwkkkwyok......", "......kwwrrrywk.....", "......kwyrrryok.....", ".......kwoooook.....", "........kkkkkk......", "......kkgggggkk.....", ".....kggdddddggk....", "....kgggdddddddgk...", "...kgdggddddddddgk..", "...kgdggdddddddddk..", "..kgdddddddddddddgk.", "..kgkkkkkkkkkkkkkdk.", "..kkrrrrrrrrrrrrrkk.", "..kkrrrrrrrrrrrrrkk.", "..kkrrrrrrrrrrrrrkk.", "...kkkkkkkkkkkkkkk..", "...kgddddddddddddk..", "....kgddddddddddk...", ".....kgddddddddk....", "......kkgddddkk.....", "........kkkkk.......")
        )

    private val GLOB_FRAMES = listOf(
            listOf("....................", ".......kkkkkkk......", ".....kkccccccckk....", "....kcwwwaaaaacck...", "...kcwwwcwaaaaaack..", "..kcaawaaaaaaaaaack.", ".kcaaaaaaaaaaaaaaack", ".kcaaaaaaaaaaaaaaabk", ".kcaaaaaaaaaaaaaaabk", "..kcaaaaaaaaaaaaabk.", "...kcaaaaaaaaaaabk..", "....kcbaaaaaaabbk...", ".....kkcbbbbbbkk....", ".......kkkkkkk......"),
            listOf("..........k.........", ".........kck........", "........kcack.......", ".......kcaaack......", "......kcaaaaack.....", "......kkkaaaabk.....", ".....kwwwkaaaack....", "....kwwwcwkaaaack...", "...kkwcccakaaaaack..", "..kckwcccakaaaaaack.", "...kckwaakaaaaaabk..", "...kcakkkaaaaaaabk..", "....kcaaaaaaaaabk...", "....kcaaaaaaaaabk...", ".....kcbbbbbbbbk....", "......kkkkkkkkk....."),
            listOf("....................", ".......kkkkkkk......", "....kkkccccccckkk...", "...kcwwwaaaaaaccck..", "..kcwwwcwaaaaaaaack.", ".kcaawaaaaaaaaaaaack", ".kcaaaaaaaaaaaaaaabk", ".kcaaaaaaaaaaaaaaabk", "..kcaaaaaaaaaaaaabk.", "...kcbbaaaaaaabbbk..", "....kkkcbbbbbbkkk...", ".......kkkkkkk......")
        )

    private val pCache = HashMap<Int, Bitmap>()

    /** kind = PROJ_*; frame cycles (fuse flicker for the shell, wobble for the globs). */
    fun proj(kind: Int, frame: Int): Bitmap {
        val n = if (kind == PROJ_MORTAR) SHELL_FRAMES.size else GLOB_FRAMES.size
        val f = ((frame % n) + n) % n
        return pCache.getOrPut(kind * 8 + f) {
            when (kind) {
                PROJ_MORTAR -> Pix.make(SHELL_FRAMES[f], Pix.palette(col(0xFF3A3A4A)), 2, 2)
                PROJ_POISON -> Pix.make(GLOB_FRAMES[f], Pix.palette(col(0xFF7CD13C)), 2, 2)
                else -> Pix.make(GLOB_FRAMES[f], Pix.palette(col(0xFFF080C0)), 2, 2)
            }
        }
    }
}
