package com.latest.junshin

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint

/** Turns text-based pixel art into crisp scaled bitmaps. '.' (or any unmapped char) is transparent. */
object Pix {
    fun make(rows: List<String>, pal: Map<Char, Int>, scale: Int): Bitmap {
        val h = rows.size
        val w = rows.maxOf { it.length }
        val bmp = Bitmap.createBitmap(w * scale, h * scale, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint()
        for (y in 0 until h) {
            val row = rows[y]
            for (x in row.indices) {
                val colr = pal[row[x]] ?: continue
                p.color = colr
                c.drawRect(
                    (x * scale).toFloat(), (y * scale).toFloat(),
                    ((x + 1) * scale).toFloat(), ((y + 1) * scale).toFloat(), p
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
        "............", "............", "............", "....kkkk....",
        "...kaaaak...", "..kacaaaak..", "..kaaaaaak..", ".kawkaawkak.",
        ".kaakaakaak.", ".kaaaaaaaak.", ".kbbbbbbbbk.", "..kkkkkkkk.."
    )
    private val SLIME_B = listOf(
        "............", "............", "............", "............",
        "....kkkk....", "..kkaaaakk..", ".kacaaaaaak.", ".kawkaawkak.",
        "kaaakaakaaak", "kaaaaaaaaaak", "kbbbbbbbbbbk", ".kkkkkkkkkk."
    )
    private val BUG_A = listOf(
        "............", "............", "...k....k...", "....k..k....",
        "...kkkkkk...", "..kaaaaaak..", ".kaacaaaaak.", "kkawkaawkakk",
        ".kaaaaaaaak.", "..kbbbbbbk..", ".k.k....k.k.", "k..k....k..k"
    )
    private val BUG_B = listOf(
        "............", "............", "...k....k...", "....k..k....",
        "...kkkkkk...", "..kaaaaaak..", ".kaacaaaaak.", "kkawkaawkakk",
        ".kaaaaaaaak.", "..kbbbbbbk..", "..k.k..k.k..", ".k..k..k..k."
    )
    private val GOLEM = listOf(
        "............", "...kkkkkk...", "..kaaaaaak..", "..kayaayak..",
        "..kaaaaaak..", ".kkkbbbbkkk.", "kaakaaaakaak", "kaakaccakaak",
        "kaakaaaakaak", ".kk.kbbk.kk.", "...kkkkkk...", "...kk..kk..."
    )
    private val BAT_A = listOf(
        "............", "k..........k", "kk...kk...kk", "kak.kaak.kak",
        "kaakaaaakaak", ".kaaawaawaa.", "..kkaaaakk..", "....kaak....",
        ".....kk....."
    )
    private val BAT_B = listOf(
        "............", "............", ".....kk.....", "....kaak....",
        "kk.kaaaak.kk", "kakkawaakkak", "kaaakaaakaak", ".kaakkkkaak.",
        "..kk....kk.."
    )
    private val BERSERKER_A = listOf(
        "............", "..y..yy..y..", "..kkkkkkkk..", ".kaaaaaaaak.",
        ".kaaaaaaaak.", ".kakkaakkak.", ".kayyaayyak.", "..kaaaaaak..",
        "..kwkwkwkk..", "..kkkkkkkk..", "............", "............"
    )
    private val BERSERKER_B = listOf(
        "...y.yy.y...", "..yryyyyry..", "..kkkkkkkk..", ".kaaaaaaaak.",
        ".kaaaaaaaak.", ".kakkaakkak.", ".kayyaayyak.", "..kaaaaaak..",
        "..kwkwkwkk..", "..kkkkkkkk..", "..kwkwkwkk..", "...kkkkkk..."
    )
    private val BERSERKER_C = listOf(
        "..y.yyyy.y..", ".yryyyyyyry.", "..kkkkkkkk..", ".kaaaaaaaak.",
        ".kaaaaaaaak.", ".kakkaakkak.", ".kawwaawwak.", "..kwkwkwkk..",
        "..kkkkkkkk..", "..kkkkkkkk..", "..kwkwkwkk..", "...kkkkkk..."
    )
    private val BERSERKER_D = listOf(
        "....yy.y....", "...yryyyry..", "..kkkkkkkk..", ".kaaaaaaaak.",
        ".kaaaaaaaak.", ".kakkaakkak.", ".kayyaayyak.", "..kaaaaaak..",
        "..kwkwkwkk..", "..kkkkkkkk..", "..kwkwkwkk..", "...kkkkkk..."
    )
    private val ORB = listOf(
        "............", "....kkkk....", "..kkaaaakk..", ".kaacccaaak.",
        ".kaccwwcaak.", "kaacwwwwcaak", "kaaccwwccaak", "kaaaccccaaak",
        ".kaaaaaaaak.", "..kkbbbbkk..", "....kkkk....", "............"
    )
    private val BOSS = listOf(
        "k..........k", "kk........kk", "kak.kkkk.kak", ".kaakaakaak.",
        ".kaaaaaaaak.", ".karraarrak.", ".kaaaaaaaak.", ".kawkwkwkak.",
        "..kwkwkwkk..", "..kaaaaaak..", "...kkkkkk...", "............"
    )

    // ---- reworked silhouettes (see AUDIT.md): one body per role
    private val MEDIC_A = listOf(
        "...kkkkkk...", "..kaaaaaak..", ".kacaaaaaak.", ".kawkaakwak.",
        "..kaaaaaak..", ".kkkkkkkkkk.", ".kwwwrrwwwk.", ".kwwwrrwwwk.",
        ".kwrrrrrrwk.", ".kwrrrrrrwk.", ".kwwwrrwwwk.", "..kkkkkkkk.."
    )
    private val MEDIC_B = listOf(
        "............", "...kkkkkk...", "..kaaaaaak..", ".kacaaaaaak.",
        ".kawkaakwak.", "..kaaaaaak..", ".kkkkkkkkkk.", ".kwwwrrwwwk.",
        ".kwrrrrrrwk.", ".kwrrrrrrwk.", ".kwwwrrwwwk.", "..kkkkkkkk.."
    )
    private val WARDED_A = listOf(
        ".kkkkkkkkkk.", "kgyggggggygk", "kgaaaaaaaagk", "kgacaaaaaagk",
        "kgaawwwwaagk", "kgawwkkwwagk", "kgaawwwwaagk", ".kgaaaaaagk.",
        ".kgabbbbagk.", "..kgabbagk..", "...kgaagk...", "....kkkk...."
    )
    private val WARDED_B = listOf(
        "............", ".kkkkkkkkkk.", "kgyggggggygk", "kgaaaaaaaagk",
        "kgacaaaaaagk", "kgaaaaaaaagk", "kgaakkkkaagk", ".kgaaaaaagk.",
        ".kgabbbbagk.", "..kgabbagk..", "...kgaagk...", "....kkkk...."
    )
    private val HEXER_A = listOf(
        "...kkkk.......", "..kaaaak....c.", ".kaaaaaak..cwc", ".kakkkkak...c.",
        ".kakrkrkak..o.", ".kaakkkaak..o.", "kaaaaaaaaak.o.", "kabaaaaabako..",
        "kabbaaabbaao..", "kabbbbbbbako..", "kabkbkbkbak...", ".kkkkkkkkk...."
    )
    private val HEXER_B = listOf(
        "...kkkk.......", "..kaaaak...y..", ".kaaaaaak....y", ".kakkkkak...yw",
        ".kakrkrkak...y", ".kaakkkaak...o", "kaaaaaaaaak.o.", "kabaaaaabak.o.",
        "kabbaaabbaako.", ".abbbbbbbako..", "kakbkbkbkak...", ".kkkkkkkkk...."
    )
    private val HEXER_C = listOf(
        "...kkkk...y.yy", "..kaaaak...ywy", ".kaaaaaak...y.", ".kakkkkak..co.",
        ".kakrkrkak..o.", ".kaakkkaak..o.", "kaaaaaaaaak.o.", "kabaaaaabako..",
        "kabbaaabbaao..", "kabbbbbbbako..", "kabkbkbkbak...", ".kkkkkkkkk...."
    )
    private val HEXER_D = listOf(
        "...kkkk.......", "..kaaaak......", ".kaaaaaak..c.y", ".kakkkkak.cwc.",
        ".kakrkrkak.c..", ".kaakkkaak.o..", "kaaaaaaaaako..", "kabaaaaabako..",
        "kabbaaabbaao..", "kabbbbbbbako..", "kakbkbkbkak...", ".kkkkkkkkk...."
    )
    private val DRAKE_A = listOf(
        "k....k..k....k", "kk..kkaakk..kk", "kak.kaaaak.kak", "kaakayaayakaak",
        "kaaakaaaakaaak", ".kaakkaaakkak.", "..kk.kbbbk.kk.", "......kbbk....",
        ".....kbbk.....", "....kbbk......", "...kkrrkk....."
    )
    private val DRAKE_B = listOf(
        ".....k..k.....", "....kkaakk....", "...kaaaaaak...", "kk.kayaayak.kk",
        "kakkaaaaaakkak", "kaakkaaaakkaak", ".kaakkbbkkaak.", "..kaakbbkaak..",
        "...kkkbbkkk...", "......kbbk....", ".....kkrrkk..."
    )
    private val STORM_A = listOf(
        "....kkkk....", "..kkccccckk.", ".kcccccccck.", "kccaaccaacck",
        "kcaywaaywack", "kbaaaaaaaabk", ".kbbbbbbbbk.", "..kkkyykkk..",
        ".....yy.....", "....yy......", ".....yyy...."
    )
    private val STORM_B = listOf(
        "..kk..kkk...", "..kkccccckk.", ".kcccccccck.", "kccaaccaacck",
        "kcaywaaywack", "kbaaaaaaaabk", ".kbbbbbbbbk.", "..kkkyykkk..",
        "......yy....", ".....yy.....", "....yyy....."
    )
    private val WISP_A = listOf(
        ".......k....", "......kck...", ".....kcack..", "...kcaaack..",
        "..kcaaaaack.", ".kcawkaawck.", ".kcaaaaaaack", ".kcaabbbaack",
        "..kcaaaaack.", "..kkcaaackk.", ".kcaackk....", "kcck........"
    )
    private val WISP_B = listOf(
        "......k.....", ".....kck....", "....kcack...", "...kcaaack..",
        "..kcaaaaack.", ".kcawkaawck.", ".kcaaaaaaack", ".kcaabbbaack",
        "..kcaaaaack.", "...kcaaack..", "....kcack...", ".....kck...."
    )
    private val WISP_C = listOf(
        "....k.......", "...kck......", "..kcack.y...", "...kcaaack..",
        "..kcaaaaack.", ".kcawkaawck.", ".kcaaaaaaack", ".kcaabbbaack",
        "..kcaaaaack.", "..kkcaaackk.", "....kkcaack.", ".........kck"
    )
    private val WISP_D = listOf(
        "............", "......k.....", ".....kck....", "...kcaaack..",
        "..kcaaaaack.", ".kckkkkkkck.", ".kcaaaaaaack", ".kcaabbbaack",
        "..kcaaaaack.", "...kcaaack..", "....kcack...", ".....kck...."
    )
    private val POD_A = listOf(
        "....kkkk....", "..kkcccckk..", ".kccakkacck.", ".kcaakkaack.",
        "kcaakkkkaack", "kcaakrrkaack", "kaaabkkbaaak", "kabbbkkbbbak",
        "kabbbkkbbbak", ".kbbbkkbbbk.", "..kkkkkkkk..", "............"
    )
    private val POD_B = listOf(
        "............", "....kkkk....", "..kkcccckk..", ".kccakkacck.",
        ".kcaakkaack.", "kcaakkkkaack", "kcaakrrkaack", "kaaabkkbaaak",
        "kabbbkkbbbak", "kabbbkkbbbak", ".kbbbkkbbbk.", "..kkkkkkkk.."
    )
    private val JUGGERNAUT_A = listOf(
        "k....kk....k", "kk.kkaakk.kk", "kgkkaaaakkgk", "kggkayyakggk",
        "kgggkaaakggk", "kgdkkbbkkdgk", "kddkaccabkdk", ".kkkaaaakkk.",
        "...kaaaak...", "..kkbkkbkk..", "..kbbk.kbbk.", "..kkkk.kkkk."
    )
    private val JUGGERNAUT_B = listOf(
        "............", "k....kk....k", "kk.kkaakk.kk", "kgkkaaaakkgk",
        "kggkayyakggk", "kgggkaaakggk", "kgdkkbbkkdgk", "kddkaccabkdk",
        ".kkkaaaakkk.", "...kaaaak...", "..kkbkkbkk..", "..kbbk.kbbk."
    )
    private val CRUSHER_A = listOf(
        "............", "...kkkkkk...", "..kaaaaaak..", "..kayaayak..",
        ".kkaaaaaakk.", ".kwkkkkkkwk.", ".kwakwwkawk.", "kkaakkkkaakk",
        "kbbkaaaakbbk", "kbbbkaakbbbk", "kbbbkkkkbbbk", ".kkk....kkk."
    )
    private val CRUSHER_B = listOf(
        "...kkkkkk...", "..kaaaaaak..", "..kayaayak..", ".kkaaaaaakk.",
        ".kwkkkkkkwk.", ".kwakkkkawk.", "kkaakkkkaakk", "kbbkaaaakbbk",
        "kbbbkaakbbbk", "kbbbkkkkbbbk", ".kkk....kkk.", "............"
    )

    // ---- one body per boss
    private val SLIME_KING_A = listOf(
        "..y.y..y.y..", "..kyyyyyyk..", "..kaaaaaak..", ".kaacaaaaak.",
        ".kawkaawkak.", "kaaakaakaaak", "kaaaaaaaaaak", "kaakwwwwkaak",
        "kaaakkkkaaak", "kabaaaaaabak", "kbbbbbbbbbbk", ".kkkkkkkkkk."
    )
    private val SLIME_KING_B = listOf(
        "............", "..y.y..y.y..", "..kyyyyyyk..", "..kaaaaaak..",
        ".kaacaaaaak.", ".kawkaawkak.", "kaaakaakaaak", "kaaaaaaaaaak",
        "kaakwwwwkaak", "kaaakkkkaaak", "kbbbbbbbbbbk", ".kkkkkkkkkk."
    )
    private val MAGMA_TITAN_A = listOf(
        "kk........kk", "kdk.kkkk.kdk", ".kdkddddkdk.", ".kdyakkaydk.",
        ".kdaaaaaadk.", "kdddkkkkdddk", "kddkarrakddk", "kdkaarraakdk",
        ".kdkarrakdk.", ".kddkkkkddk.", ".kddk..kddk.", ".kkkk..kkkk."
    )
    private val MAGMA_TITAN_B = listOf(
        "kk........kk", "kdk.kkkk.kdk", ".kdkddddkdk.", ".kdrakkardk.",
        ".kdaaaaaadk.", "kdddkkkkdddk", "kddkayyakddk", "kdkaayyaakdk",
        ".kdkayyakdk.", ".kddkkkkddk.", ".kddk..kddk.", ".kkkk..kkkk."
    )
    private val FROST_LORD_A = listOf(
        "k..k.kk.k..k", "kckkcccckkck", ".kccwwwwcck.", ".kcwkaakwck.",
        ".kcaaaaaack.", "kccawwwwacck", "kcaawwwwaack", ".kcawwwwack.",
        ".kcwccccwck.", "..kkcccckk..", "....cccc....", "............"
    )
    private val FROST_LORD_B = listOf(
        "k..k.kk.k..k", "kwkkwwwwkkwk", ".kccwwwwcck.", ".kcwkaakwck.",
        ".kcaaaaaack.", "kccawwwwacck", "kcaawwwwaack", ".kcawwwwack.",
        ".kcwccccwck.", "..kk.cc.kk..", "...c.cc.c...", "............"
    )
    private val EMBER_QUEEN_A = listOf(
        "..r..yy..r..", ".ryyyrryyyr.", ".kyyyyyyyyk.", ".kaaaaaaaak.",
        ".kawkaakwak.", "..kaaaaaak..", "kbbbbbbbbbbk", "kbbrbbbbrbbk",
        "kbbbrbbrbbbk", ".kbbbbbbbbk.", "..kbbbbbbk..", "...kkkkkk..."
    )
    private val EMBER_QUEEN_B = listOf(
        "..y..rr..y..", ".yrrryyrrry.", ".kyyyyyyyyk.", ".kaaaaaaaak.",
        ".kawkaakwak.", "..kaaaaaak..", "kbbbbbbbbbbk", "kbbybbbbybbk",
        "kbbbybbybbbk", ".kbbbbbbbbk.", "..kbbbbbbk..", "...kkkkkk..."
    )
    private val THE_DEPTH_A = listOf(
        "....kkkk....", "..kkaaaakk..", ".kaaaccaaak.", "kaakwwwwkaak",
        "kaakwyywkaak", "kaakwkkwkaak", "kaaakwwkaaak", ".kbbbkkbbbk.",
        "kbk.kbbk.kbk", "kbk.kbbk.kbk", ".k..k..k..k.", "............"
    )
    private val THE_DEPTH_B = listOf(
        "....kkkk....", "..kkaaaakk..", ".kaaaccaaak.", "kaakwwwwkaak",
        "kaakwwywkaak", "kaakwwkwkaak", "kaaakwwkaaak", ".kbbbkkbbbk.",
        "kbk.kbbk.kbk", ".kbk.kk.kbk.", "..k.k..k.k..", "............"
    )
    private val ASHEN_COLOSSUS_A = listOf(
        "..k.kkkk.k..", "...kaaaak...", "k.kaaaaaak.k", "k.karaarak.k",
        "kkkkaaaakkkk", "kaakabbakaak", "kaakarrakaak", "kaakabbakaak",
        "kbbkaaaakbbk", "kbbbkkkkbbbk", ".kkk....kkk.", "............"
    )
    private val ASHEN_COLOSSUS_B = listOf(
        "kbk.kkkk.kbk", "kbbkaaaakbbk", "kbbkaaaakbbk", "kakkaraakkak",
        "kakkaaaakkak", ".kkkabbakkk.", "..kkarrakk..", "..kaabbaak..",
        "..kaaaaaak..", ".kbbkkkkbbk.", ".kkk....kkk.", "............"
    )
    private val ASHEN_COLOSSUS_C = listOf(
        "............", "..k.kkkk.k..", "...kaaaak...", "k.kaaaaaak.k",
        "k.kayaayak.k", "kkkkaaaakkkk", "kaakabbakaak", "kaakawwakaak",
        "kbbkabbakbbk", "kbbbkkkkbbbk", "kbbbk..kbbbk", "o.kkk..kkk.o"
    )
    private val ASHEN_COLOSSUS_D = listOf(
        "..k.kkkk.k..", "...kaaaak...", "k.kaaaaaak.k", "kykayaayakyk",
        "kkkkaaaakkkk", "kaakabbakaak", "kaakayyakaak", "kaakabbakaak",
        ".kbkaaaakbk.", "kbbbkkkkbbbk", ".kkk....kkk.", "............"
    )
    private val VOIDBORN_A = listOf(
        "...kkkkkk...", "..kaaaaaak..", ".kaaccccaak.", ".kawwkkwwak.",
        "kaaakwwkaaak", "cabaaaaaabac", "kbbbaaaabbbk", ".kbbbbbbbbk.",
        "..kkbbbbkk..", "...kcccck...", ".....cc.....", "............"
    )
    private val VOIDBORN_B = listOf(
        "...kkkkkk...", "..kaaaaaak..", ".kaaccccaak.", ".kawwkkwwak.",
        "kaaakkkkaaak", "kabaaaaaabak", "cbbbaaaabbbc", ".kbbbbbbbbk.",
        "..kkbbbbkk..", "...kcckk....", "......cc....", "............"
    )

    // ---- bug family: spider, armoured beetle, winged gnat
    private val SCUTTLER_A = listOf(
        "............", "..kk....kk..", "..kakkkkak..", "kk.kaaaak.kk",
        ".kkawkkwakk.", "k.kaaaaaak.k", "..kbbbbbbk..", ".k.kkkkkk.k.",
        "k.k......k.k", "k..k....k..k", "............", "............"
    )
    private val SCUTTLER_B = listOf(
        "............", "..kk....kk..", "..kakkkkak..", ".kk.kaak.kk.",
        "k.kawkkwak.k", ".kkaaaaaakk.", "..kbbbbbbk..", "k.k.kkkk.k.k",
        ".k.k....k.k.", "..k.k..k.k..", "............", "............"
    )
    private val PLATED_BEETLE_A = listOf(
        "...k....k...", "...kk..kk...", "..kkaaaakk..", ".kaaakddaaak",
        "kaccakddacca", "kaccakddacca", "kaaaakddaaak", "kabbakddabbk",
        "kbbbbkddbbbk", ".kbbbkddbbk.", "kk.kkkkkk.kk", "k..........k"
    )
    private val PLATED_BEETLE_B = listOf(
        "..k......k..", "...k....k...", "..kkaaaakk..", ".kaaakddaaak",
        "kaccakddacca", "kaccakddacca", "kaaaakddaaak", "kabbakddabbk",
        "kbbbbkddbbbk", ".kbbbkddbbk.", ".kk.kkkk.kk.", "k..k....k..k"
    )
    private val SWARMLING_A = listOf(
        "............", "............", ".ww......ww.", "wwwk.kk.kwww",
        ".wwkkaakkww.", "..kawkkwak..", "..kaaaaaak..", "...kbbbbk...",
        "....kkkk....", "............", "............", "............"
    )
    private val SWARMLING_B = listOf(
        "............", "............", "............", "..k.kkkk.k..",
        "wwkkaaaakkww", "wwwkawkwakww", ".wwkaaaakww.", "...kbbbbk...",
        "....kkkk....", "............", "............", "............"
    )


    // ---- worlds 8-10 enemies (shapes 26-40)
    private val SHADE_A = listOf(
        "....kkkk....", "...kaaaak...", "..kaaaaaak..", "..kakkkkak..",
        "..kakwkwkak.", "..kakkkkak..", ".kaaaaaaaak.", ".kabaaaabak.",
        ".kabbaabbak.", ".kbbbbbbbbk.", ".kbk.kk.kbk.", "..k..kk..k.."
    )
    private val SHADE_B = listOf(
        "....kkkk....", "...kaaaak...", "..kaaaaaak..", "..kakkkkak..",
        "..kakwkwkak.", "..kakkkkak..", ".kaaaaaaaak.", ".kabaaaabak.",
        ".kabbaabbak.", ".kbbbbbbbbk.", "..k.kkk.kk..", ".k...k..k..."
    )
    private val PHANTOM_A = listOf(
        "...kkkkkk...", "..kaaaaaak..", ".kacaaaaaak.", ".kawkaawkak.",
        ".kaakaakaak.", ".kaaaaaaaak.", "kaaaakkaaaak", "kaakaaaakaak",
        ".kaaaaaaaak.", ".kaaaaaaaak.", ".kakaakaakak", "..k.kk.kk.k."
    )
    private val PHANTOM_B = listOf(
        "...kkkkkk...", "..kaaaaaak..", ".kacaaaaaak.", ".kawkaawkak.",
        ".kaakaakaak.", ".kaaaaaaaak.", ".kaaakkaaak.", "kaakaaaakaak",
        "kaaaaaaaaaak", ".kaaaaaaaak.", "kaakaakaak..", "..k.kk.kk.k."
    )
    private val BLINKER_A = listOf(
        "............", "......kk....", ".....kaak...", "....kacaak..",
        "...kawkwak..", "...kaaaaak..", "....kaaak...", "...kkbbbkk..",
        "..k.kbbbk.k.", "....kk.kk...", "...k....k...", "............"
    )
    private val BLINKER_B = listOf(
        "............", "....c.kk....", "...c.kaak...", "..c.kacaak..",
        "...kawkwak..", "...kaaaaak..", "....kaaak...", "...kkbbbkk..",
        "....kbbbk...", "...kkk.kk...", "..k......k..", "............"
    )
    private val WARCALLER_A = listOf(
        "..........rr", ".kk...kkkkrr", "kaak.kaaaakr", "kaak.kawwak.",
        ".kkkkkaaaak.", "..kaaakaakk.", ".kaaaaaaaak.", "kaaaaaaaaaak",
        "kaakaaaakaak", ".kk.kbbk.kk.", "...kbbbbk...", "...kk..kk..."
    )
    private val WARCALLER_B = listOf(
        ".........rr.", "kk...kkkkrrr", "kaak.kaaaakr", "kaak.kawwak.",
        ".kkkkkaaaak.", "..kaaakaakk.", ".kaaaaaaaak.", "kaaaaaaaaaak",
        "kaakaaaakaak", ".kk.kbbk.kk.", "...kbbbbk...", "..kk....kk.."
    )
    private val AEGIS_A = listOf(
        "....kkkk....", "...kcaaack..", "...kakkkak..", "...kaywyak..",
        "....kaaak...", "kkkkkaaakkkk", "kggggkkkgggk", "kgwggkaakggk",
        "kggggkaakggk", "kggggkbbkggk", "kkkkk.kk.kkk", "...kk..kk..."
    )
    private val AEGIS_B = listOf(
        "....kkkk....", "...kcaaack..", "...kakkkak..", "...kaywyak..",
        "....kaaak...", "kkkkkaaakkkk", "kggggkkkgggk", "kggwgkaakggk",
        "kggggkaakggk", "kggggkbbkggk", "kkkkk.kk.kkk", "..kk....kk.."
    )
    private val JAMMER_A = listOf(
        "....y..y....", ".....kk.....", ".....kk.....", "..kkkkkkkk..",
        ".kaaaaaaaak.", "kaakkaakkaak", "kaakwakwaak.", "kaaaaaaaaaak",
        ".kbbbbbbbbk.", "..kdkkkkdk..", ".k.k....k.k.", "k..........k"
    )
    private val JAMMER_B = listOf(
        ".y........y.", "..y..kk..y..", ".....kk.....", "..kkkkkkkk..",
        ".kaaaaaaaak.", "kaakkaakkaak", "kaakwakwaak.", "kaaaaaaaaaak",
        ".kbbbbbbbbk.", "..kdkkkkdk..", "..k.k..k.k..", ".k........k."
    )
    private val PURIFIER_A = listOf(
        "...yyyyyy...", "..y......y..", "...kkkkkk...", "..kaaaaaak..",
        "..kakwwkak..", "..kaaaaaak..", ".kkkkaakkkk.", "kaaaakkaaaak",
        "kwwaakkaawwk", ".kaaabbaaak.", ".kbbbbbbbbk.", "..kkkkkkkk.."
    )
    private val PURIFIER_B = listOf(
        "...yyyyyy...", "..y..yy..y..", "...kkkkkk...", "..kaaaaaak..",
        "..kakwwkak..", "..kaaaaaak..", ".kkkkaakkkk.", "kaaaakkaaaak",
        "kwwaakkaawwk", ".kaaabbaaak.", ".kbbbbbbbbk.", "..kkkkkkkk.."
    )
    private val PHOENIX_A = listOf(
        "k....yy....k", "kk..kyyk..kk", "kak.kaak.kak", "kaakkaakkaak",
        ".kaaakwaaak.", "..kaaaaaak..", "...kaaaak...", "....kbbk....",
        "...kyrrky...", "...yrryry...", "....yryy....", ".....yy....."
    )
    private val PHOENIX_B = listOf(
        "............", ".....yy.....", "....kyyk....", "kk..kaak..kk",
        "kakkkaaakkak", ".kaaakwaaak.", "..kaaaaaak..", "...kkbbkk...",
        "...kyrrky...", "....yryry...", "...yrryy....", "....yy.y...."
    )
    private val LEECH_A = listOf(
        "...kkkkkk...", "..kwkwkwkk..", ".kkaaaaaakk.", ".kaaakkaaak.",
        ".kaakkkkaak.", "..kaaaaaak..", "..kabbbbak..", "...kaaaak...",
        "...kabbak...", "....kaak....", "....kbbk....", ".....kk....."
    )
    private val LEECH_B = listOf(
        "...kkkkkk...", "..kkwkwkwk..", ".kkaaaaaakk.", ".kaakkkkaak.",
        ".kaaakkaaak.", "..kaaaaaak..", "..kbbbbbak..", "...kaaaak...",
        "...kbaabk...", "...kaaak....", "....kbbk....", "....kk......"
    )
    private val BOMBER_A = listOf(
        "......yy....", ".....yrry...", "......ok....", "....kkkk....",
        "..kkaaaakk..", ".kaaaaaaaak.", ".kawwaawwak.", ".kawkaawkak.",
        ".kaaaaaaaak.", "..kbbbbbbk..", "..kk.kk.kk..", ".kk..kk..kk."
    )
    private val BOMBER_B = listOf(
        "....y.yy....", ".....yyy....", "......ok....", "....kkkk....",
        "..kkaaaakk..", ".kaaaaaaaak.", ".kawwaawwak.", ".kawkaawkak.",
        ".kaaaaaaaak.", "..kbbbbbbk..", "..kk.kk.kk..", ".k..kk.kk..k"
    )
    private val RUSTBACK_A = listOf(
        "............", "...k....k...", "..kdk..kdk..", ".kddkkkkddk.",
        "kddggddggddk", "kdgbddddbgdk", "kddddooddddk", "kdoddddddodk",
        "kkddddddddkk", ".kaakkkkaak.", ".kaak..kaak.", "..kk....kk.."
    )
    private val RUSTBACK_B = listOf(
        "............", "....k..k....", "...kdk.kdk..", ".kddkkkkddk.",
        "kddggddggddk", "kdgbddddbgdk", "kddooddddddk", "kddddddddodk",
        "kkddddddddkk", ".kaakkkkaak.", "..kaak.kaak.", "...kk..kk..."
    )
    private val OBSIDIAN_A = listOf(
        "...kkkkkk...", "..kddddddk..", "..kdkrrkdk..", "..kddddddk..",
        "kkkkddddkkkk", "kddkdbbdkddk", "kdbkdbbdkbdk", "kddkddddkddk",
        "kkkkddddkkkk", "...kddddk...", "...kdkkdk...", "..kkk..kkk.."
    )
    private val OBSIDIAN_B = listOf(
        "...kkkkkk...", "..kddddddk..", "..kdkyykdk..", "..kddddddk..",
        "kkkkddddkkkk", "kddkdbbdkddk", "kdbkdbbdkbdk", "kddkddddkddk",
        "kkkkddddkkkk", "...kddddk...", "...kdkkdk...", ".kkk....kkk."
    )
    private val SHARDLORD_A = listOf(
        "..k..kk..k..", ".kck.kck.kck", ".kcckkcckcck", ".kcaaaaaack.",
        ".kcwkaakwck.", ".kcaaaaaack.", "kkcaabbaackk", "kcaabbbbaack",
        "kcaabbbbaack", "kcckbbbbkcck", "kck.kbbk.kck", "kk..kkkk..kk"
    )
    private val SHARDLORD_B = listOf(
        ".k..kk..k...", "kck.kck.kck.", ".kcckkcckcck", ".kcaaaaaack.",
        ".kcykaakyck.", ".kcaaaaaack.", "kkcaabbaackk", "kcaabbbbaack",
        "kcaabbbbaack", "kcckbbbbkcck", "kck.kbbk.kck", "kk..kkkk.kk."
    )
    private val ROC_A = listOf(
        "kk....yy....kk", "kak..kyyk..kak", "kaak.kaak.kaak", "kaaakkaakkaaak",
        ".kaaakwwkaaak.", "..kaaakkaaak..", "...kaaaaaak...", "....kaaaak....",
        "....kcaack....", ".....kyyk.....", "....y.yy.y....", "......y......."
    )
    private val ROC_B = listOf(
        "..............", "......yy......", ".....kyyk.....", "kk...kaak...kk",
        "kaakkkaakkkaak", ".kaaakwwkaaak.", "..kaaakkaaak..", "...kkaaaakk...",
        "....kcaack....", ".....kyyk.....", "....y.yyy.....", "......y......."
    )
    private val SOVEREIGN_A = listOf(
        "..y.yyyy.y..", ".y.yyyyyy.y.", "..ykkkkkky..", ".ykddddddky.",
        ".ykdwddwdky.", ".ykddkkddky.", "..ykddddky..", ".kkkddddkkk.",
        "kaakkddkkaak", "kaaabbbbaaak", ".kaabbbbaak.", "..kkk..kkk.."
    )
    private val SOVEREIGN_B = listOf(
        ".y.y.yy.y.y.", "..y.yyyy.y..", "..ykkkkkky..", ".ykddddddky.",
        ".ykdyddydky.", ".ykddkkddky.", "..ykddddky..", ".kkkddddkkk.",
        "kaakkddkkaak", "kaaabbbbaaak", ".kaabbbbaak.", "..kkk..kkk.."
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
        return eCache.getOrPut(type * 8 + f) { Pix.make(fr[f], Pix.palette(d.color), d.scale) }
    }

    // ---------------------------------------------------------------- towers
    // Every tower has 4 frames on a 16x16 grid (12x12 art + 2 cells of padding so muzzle flashes fit):
    //   0 idle, 1 idle flicker, 2 attack (flash / recoil kick), 3 attack follow-through (settle).
    // GameView picks the frame from Tower.atk (attack timer) so every shot plays out.
    const val TOWER_FRAMES = 4

    private val TFR: List<List<List<String>>> = listOf(
        // 0 Archer
        listOf(
            listOf("................", "................", "......kk....o...", ".....kaak..ow...", "....kaaaak.ow...", "....kayyak.ow...", "....kaaaakywwy..", "....kbbbbkkow...", "....kbaabk.ow...", "....kbbbbk..o...", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kk....o...", ".....kaak..ow...", "....kaaaak.ow...", "....kayyak.ow...", "....kaaaakywww..", "....kbbbbkkow...", "....kbaabk.ow...", "....kbbbbk..o...", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kk........", ".....kaak..o....", "....kaaaak.o...w", "....kayyak.o..y.", "....kaaaakywwyyy", "....kbbbbkko..y.", "....kbaabk.o...w", "....kbbbbk......", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kk........", ".....kaak...o...", "....kaaaak..o...", "....kayyak..o...", "....kaaaakywwyw.", "....kbbbbkk.o...", "....kbaabk..o...", "....kbbbbk......", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 1 Cannon
        listOf(
            listOf("................", "................", "................", "..........kkk...", "........kkgddk..", "......kkgdddkk..", "....kkgddddkk...", "...kaaddddkk....", "...kaaaaaaak....", "...kooyooyok....", "...kkkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "..........kkk...", "........kkgddg..", "......kkgdddkk..", "....kkgddddkk...", "...kaaddddkk....", "...kaaaaaaak....", "...kooyooyok....", "...kkkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", ".............d..", ".............yyd", ".............wwy", ".........kkk..yr", ".......kkgddk.r.", "....kkkgdddkk...", "...kagddddkk....", "...kaddddkkk....", "...kooyooyok....", "...kkkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "..............dd", "..............yd", ".........kkk.yr.", ".......kkgddk...", ".....kkgdddkk...", "....kgddddkk....", "...kaddddkk.....", "...kaaaaaaak....", "...kooyooyok....", "...kkkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 2 Frost
        listOf(
            listOf("................", "................", ".......kk.......", "......kcck......", ".....kcawcak....", "....kcaawwcak...", ".....kcawcak....", "......kcack.....", ".......kak......", "......kbbbk.....", "......kkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".......kk.......", "......kcck......", ".....kcawwak....", "....kcaawwcak...", ".....kwawcak....", "......kcack.....", ".......kak......", "......kbbbk.....", "......kkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf(".......cc.......", "......cwwc......", "....w..ww..w....", ".....wkcckw.....", "....ckwwwwwc....", "....kcwwwwwak...", ".....kwwwwwk....", "......kcack.....", ".......kak......", "......kbbbk.....", "......kkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", ".......ww.......", ".....c.kk.c.....", "....w.kcck.w....", ".....kccwcck....", "....kcccwwcak...", ".....kccwcck....", "......kcack.....", ".......kak......", "......kbbbk.....", "......kkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 3 Sniper
        listOf(
            listOf("................", "................", "................", "................", "......kkkk......", ".....kaaaak.....", ".....kayyak.kc..", "....kbbbbkkkkk..", "....kbaabddddg..", "....kbbbbkkkkk..", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "......kkkk......", ".....kaaaak.....", ".....kayyak.kw..", "....kbbbbkkkkk..", "....kbaabddddg..", "....kbbbbkkkkk..", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "......kkkk......", "....kaaaak...w..", "....kayyak.kcrw.", "....bbbbkkkkyyyy", "....baabddddgwww", "....bbbbkkkkyyyy", ".....kkkk....rw.", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "......kkkk......", "....kaaaak......", "....kayyak.kc...", "....bbbbkkkkk...", "....baabddddgyyw", "....bbbbkkkkk...", ".....kkkk.......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 4 Tesla
        listOf(
            listOf("................", "................", ".......y.y......", "......kyyyk.....", "......kcack.....", ".....kkcack.....", "......kaaak.....", ".....kkbabkk....", "....kcaaaaack...", "....kbbbbbbbk...", ".....kkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".........w......", "......kywyk.....", "......kcack.....", ".....kkcack.....", "......kaaak.....", ".....kkbabkk....", "....kcaaaaack...", "....kbbbbbbbk...", ".....kkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "....y.y...y.y...", ".....y.y.y.y....", "....ywkwwwkwy...", "...yw.kwack.wy..", "...w.kkwack..w..", "......kwaak.....", ".....kkbabkk....", "....kcaaaaack...", "....kbbbbbbbk...", ".....kkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......yywyy.....", ".....ykwywky....", "....y.kcack.y...", ".....kkcack.....", "......kaaak.....", ".....kkbabkk....", "....kcaaaaack...", "....kbbbbbbbk...", ".....kkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 5 Gatling
        listOf(
            listOf("................", "................", "......kkkk......", ".....kggggk.....", "....kgwggwkkkk..", "....kgggggdddy..", "....kgwggwkkkk..", "....kgggggdddy..", ".....kaaaak.....", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", ".....kggggk.....", "....kgwggwkkkk..", "....kgggggdddy..", "....kgwggwkkkk..", "....kgggggdddy..", ".....kaaaak.....", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", ".....kggggk.....", "....kwwgwwkkkkyw", "....kdggdgdddwyy", "....kwwgwwkkkky.", "....kgggggdddy..", ".....kaaaak.....", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", ".....kggggk.....", "....kgwggwkkkk..", "....kgggggdddy..", "....kgwggwkkkky.", "....kgggggdddwyy", ".....kaaaak...yw", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 6 Venom
        listOf(
            listOf("................", "................", "......c..c......", ".....c..c..c....", "....kkkkkkkk....", "...kaaaaaaaak...", "...kacaaaacak...", "....kaaaaaak....", "....kkbbbbkk....", ".....kddddk.....", ".....k.kk.k.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".......c........", ".....c..c.cc....", "....kkkkkkkk....", "...kaaaaaaaak...", "...kacaaaacak...", "....kaaaaaak....", "....kkbbbbkk....", ".....kddddk.....", ".....k.kk.k.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("......wwww......", "......cccc......", ".....c.cc.c.....", ".......cc.......", "....kkkkkkkk....", "...kaccccccak...", "...kacaaaacak...", "....kaaaaaak....", "....kkbbbbkk....", ".....kddddk.....", ".....k.kk.k.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("........w.......", ".......c..c.....", "......cccc......", ".....c..c.cc....", "....kkkkkkkk....", "...kaaaaaaaak...", "...kacaaaacak...", "....kaaaaaak....", "....kkbbbbkk....", ".....kddddk.....", ".....k.kk.k.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 7 Flamer
        listOf(
            listOf("................", "................", "........r.......", ".......ryr......", "......ryyyr.....", "......kyyyk.....", ".....kkdddkk....", ".....kdaaadk....", ".....kdaaadk....", "....kkdbbbdkk...", "....kkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".......r........", ".......ryr......", "......ryyyr.....", "......kyyyk.....", ".....kkdddkk....", ".....kdaaadk....", ".....kdaaadk....", "....kkdbbbdkk...", "....kkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("......rywyr.....", "......rywyr.....", ".....rrywyrr....", ".....rryyyrr....", "....r.ryyyr.r...", "......kyyyk.....", ".....kkdddkk....", ".....kdaaadk....", ".....kdaaadk....", "....kkdbbbdkk...", "....kkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "......rrrrr....."),
            listOf(".......rrr......", ".......yry......", "......yryry.....", ".......yry......", "......rryrr.....", "......kyyyk.....", ".....kkdddkk....", ".....kdaaadk....", ".....kdaaadk....", "....kkdbbbdkk...", "....kkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "........r.......")
        ),
        // 8 Mortar
        listOf(
            listOf("................", "................", ".........rr.....", "........kddk....", ".......kdkkdk...", ".......kdddk....", "......kdddk.....", ".....kdddk......", "....kaaaaakk....", "...kaaoaaaaak...", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".........ry.....", "........kddk....", ".......kdkkdk...", ".......kdddk....", "......kdddk.....", ".....kdddk......", "....kaaaaakk....", "...kaaoaaaaak...", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("........ryyyr...", "......d.yywyyd..", ".......r.ywyr...", "................", "........kddk....", ".......kdkkdk...", ".......kdddk....", "......kdddk.....", "....kkdddkkk....", "...kaaoaaaaak...", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "........drrrd..."),
            listOf("........g.g.g...", ".........dyd....", ".........rd.....", "........kddk....", ".......kdkkdk...", ".......kdddk....", "......kdddk.....", ".....kdddk......", "....kaaaaakk....", "...kaaoaaaaak...", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", ".........d.d....")
        ),
        // 9 Laser
        listOf(
            listOf("................", "................", "................", "................", "....kgkgkgkk....", "....kaaaaakkkk..", "....kacaaarwwr..", "....kaaaaakkkk..", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "....kgkgkgkk....", "....kaaaaakkkk..", "....kacaaarwyr..", "....kaaaaakkkk..", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "....kgkgkgkk..y.", "....kaaaaakyyywy", "....kawaaarwwwww", "....kaaaaakyyywy", ".....kbbbbk...y.", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "....kgkgkgkk....", "....kaaaaakkkkr.", "....kacaaaryywy.", "....kaaaaakkkkr.", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 10 Pulsar
        listOf(
            listOf("................", "................", "......kkkk......", "....kkcccckk....", "...kcaawwaack...", "...kcawwwwack...", "...kcaawwaack...", "....kkcccckk....", "......kaak......", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", "....kkcccckk....", "...kcaaccaack...", "...kcawwwwack...", "...kcaaccaack...", "....kkcccckk....", "......kaak......", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "....c..ww..c....", "......kwwk......", "...ckkwwwwkkc...", "..ckwwwwwwwwkc..", "..wwwwwwwwwwww..", "..wkwwwwwwwwkw..", "....kkwwwwkk....", "...c..kcck..c...", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kcck......", "....kkcccckk....", "...ccccwwcccc...", "..ckccwwwwcckc..", "...kcccwwccck...", "....kkcccckk....", "......kaak......", ".....kabbak.....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 11 Mint
        listOf(
            listOf("................", "................", "......kkkk......", ".......kk.......", ".....kkrrkk.....", "....kyyyyyyk....", "...kyycoyyyyk...", "...kyyyoyyyyk...", "...kyyyyoyyyk...", "....kyyyyyyk....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", ".......kk.......", ".....kkrrkk.....", "....kyyyyyyk....", "...kyywoyyyyk...", "...kyyywyyyyk...", "...kyyyyoyyyk...", "....kyyyyyyk....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", ".......kk.......", ".....kkrrkk.....", "....kyyyyyyk....", "...kyywoyyyyk...", "...kyyywyyyyk...", "...kyyyyoyyyk...", "....kyyyyyyk....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", ".......kk.......", ".....kkrrkk.....", "....kyyyyyyk....", "...kyywoyyyyk...", "...kyyywyyyyk...", "...kyyyyoyyyk...", "....kyyyyyyk....", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 12 Railgun
        listOf(
            listOf("................", "................", "................", "................", "...kkkkkkkkkkk..", "..kdcdddcdddcd..", "..kaaaaaawwwwy..", "..kdcdddcdddcd..", "...kkkkkkkkkkk..", "......kbbk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "...kkkkkkkkkkk..", "..kdwdddwdddwd..", "..kaaaaaawwwwy..", "..kdcdddcdddcd..", "...kkkkkkkkkkk..", "......kbbk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "..kkkkkkkkkkk.yy", ".kcccccccccccccc", ".kaaaaaawwwwywww", ".kdcdddcdddcdccc", "..kkkkkkkkkkk.yy", "......kbbk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "................", "...kkkkkkkkkkk..", "..kdcdddcdddcdy.", "..kaaaaaawwwwwcc", "..kdcdddcdddcdy.", "...kkkkkkkkkkk..", "......kbbk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 13 Glue
        listOf(
            listOf("................", "................", "......kkkk......", "......kwwk......", ".....kkwwkk.....", "....kaaaaaak....", "....kacaaaak....", "....kaawwaak....", "....kaawwaak....", "....kbbbbbbk....", "...c.kkkkkk.c...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "......kkkk......", "......kwwk......", ".....kkwwkk.....", "....kaaaaaak....", "....kacaaaak....", "....kaawwaak....", "....kaawwaak....", "....kbbbbbbk....", "...c.kkkkkkcc...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf(".......cc.......", "......cwwc......", "......wwww......", "......kwwk......", ".....kkwwkk.....", ".....kaaaak.....", ".....kcaaak.....", ".....kawwak.....", ".....kawwak.....", "....kbbbbbbk....", "...c.kwkkwk.c...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf(".......c........", ".......cc.......", "......kwwk......", "......kwwk......", ".....kkwwkk.....", "....kaaaaaak....", "....kacaaaak....", "....kaawwaak....", "....kaawwaak....", "....kbbbbbbk....", "...c.kkkkkk.c...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 14 Flak
        listOf(
            listOf("................", "................", "..........y.y...", ".........kdkdk..", "........kdkdk...", ".......kdkdk....", "....kkkkkkkk....", "...kaaaaaaaak...", "...kayaaaayak...", "...kbbbbbbbbk...", "....kkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "..........w.w...", ".........kdkdk..", "........kdkdk...", ".......kdkdk....", "....kkkkkkkk....", "...kaaaaaaaak...", "...kayaaaayak...", "...kbbbbbbbbk...", "....kkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf(".........dwyyd..", "........dyywyy..", "..........yyrr..", ".........y.y....", "........kdkdk...", ".......kdkdk....", "....kkkdkdkk....", "...kaaaaaaaak...", "...kayaaaayak...", "...kbbbbbbbbk...", "....kkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("..........g.g...", ".........d.yd...", ".........y.y....", "........kdkdk...", ".......kdkdk....", "......kdkdk.....", "....kkkkkkkk....", "...kaaaaaaaak...", "...kayaaaayak...", "...kbbbbbbbbk...", "....kkkkkkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 15 Sentry
        listOf(
            listOf("................", "................", "................", "......kkkk......", ".....kccccak....", "....kcwcaaakdk..", "....kaaraaakkk..", "....kaaaaaakk...", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "......kkkk......", ".....kccccak....", "....kcwcaaakdk..", "....kaaraaakkk..", "....kaaaaaakk...", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "......kkkk......", ".....kccccak.yyr", "....kcwcaakdwwwy", "....kawrwakkkwy.", "....kaaaaakk....", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "................", "......kkkk......", ".....kccccak....", "....kcwcaakdkyyw", "....kaayaakkk...", "....kaaaaakk....", ".....kbbbbk.....", "......kddk......", ".....kkkkkk.....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 16 Beacon
        listOf(
            listOf("................", "................", ".......kk.......", "......kyyk......", ".....kywwyk.....", "......kyyk......", "......kkkk......", ".....kaaaak.....", ".....kaccak.....", "....kaaaaaak....", "...kbbbbbbbbk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".......kk.......", ".....kywwyk.....", ".....kwwwwk.....", ".....kywwyk.....", "......kkkk......", ".....kaaaak.....", ".....kaccak.....", "....kaaaaaak....", "...kbbbbbbbbk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "....y..kk..y....", "...y..kyyk..y...", "..yy.kwwwwk.yy..", "..y..kwwwwk..y..", "...y..kyyk..y...", "......kkkk......", ".....kaaaak.....", ".....kaccak.....", "....kaaaaaak....", "...kbbbbbbbbk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".....y.kk.y.....", "....y.kyyk.y....", ".....kywwyk.....", "......kyyk......", "......kkkk......", ".....kaaaak.....", ".....kaccak.....", "....kaaaaaak....", "...kbbbbbbbbk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 17 Hex Totem
        listOf(
            listOf("................", ".....k....k.....", ".....kk..kk.....", ".....kkkkkk.....", "....kaaaaaak....", "....kakrrkak....", "....kaarraak....", ".....kaaaak.....", "......kbbk......", "......kbbk......", "....kkkbbkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", ".....k....k.....", ".....kk..kk.....", ".....kkkkkk.....", "....kaaaaaak....", "....kakyykak....", "....kaayyaak....", ".....kaaaak.....", "......kbbk......", "......kbbk......", "....kkkbbkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", ".....k....k.....", ".....kk..kk.....", ".....kkkkkk.....", "..c.kaaaaaak.c..", "...ckakwwkakc...", "..c.kaawwaak.c..", ".....kaaaak.....", "......kbbk......", "......kbbk......", "....kkkbbkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", ".....k....k.....", ".....kk..kk.....", ".....kkkkkk.....", "....kaaaaaak....", "....kakwwkak....", "....kaawwaak....", ".....kaaaak.....", "......kbbk......", "......kbbk......", "....kkkbbkkk....", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 18 Gravity Well
        listOf(
            listOf("................", "................", "....kkkkkkkk....", "...kcccaaccck...", "..kcaakkkkaack..", "..kcakkddkkack..", "..kcakkddkkack..", "..kcaakkkkaack..", "...kcccaaccck...", "....kkkkkkkk....", "......kbbk......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "....kkkkkkkk....", "...kcccaaccck...", "..kcaakkkkaack..", "..kcakkdwkkack..", "..kcakkwdkkack..", "..kcaakkkkaack..", "...kcccaaccck...", "....kkkkkkkk....", "......kbbk......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", "....kkkkkkkk....", ".w.kcccaaccck.w.", "..kcaakkkkaack..", ".wckakkddkkackw.", ".wckakkddkkackw.", "..kcaakkkkaack..", ".w.kcccaaccck.w.", "....kkkkkkkk....", "......kbbk......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "................", ".w..kkkkkkkk..w.", "...kcccaaccck...", "w.kcaakkkkaack.w", "..kcakkddkkack..", "..kcakkddkkack..", "w.kcaakkkkaack.w", "...kcccaaccck...", ".w..kkkkkkkk..w.", "......kbbk......", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 19 Shredder
        listOf(
            listOf("................", "......kggk......", "....kkgwwgkk....", "...gkaaaaaakg...", "...gwaakkaawg...", "...gwaakkaawg...", "...gkaaaaaakg...", "....kkgwwgkk....", "......kggk......", "......kbbk......", "................", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "....g..kk..g....", "...kgkaaaakgk...", "...kgaaaaaagk...", "...kaaakkaaak...", "...kaaakkaaak...", "...kgaaaaaagk...", "...kgkaaaakgk...", "....g..kk..g....", "......kbbk......", "................", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "......kggk......", "....kkgwwgkk....", "...gkaaaaaakg...", ".y.gwaakkaawg.y.", ".y.gwaakkaawg.y.", "...gkaaaaaakg...", "....kkgwwgkk....", "......kggk......", "......kbbk......", "................", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "....g..kk..g....", "...kgkaaaakgk...", ".y.kgaaaaaagk.y.", "...kaaakkaaak...", "...kaaakkaaak...", ".y.kgaaaaaagk.y.", "...kgkaaaakgk...", "....g..kk..g....", "......kbbk......", "................", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 20 Reaper
        listOf(
            listOf("................", "...........ggg..", "......kkkk.gwwg.", ".....kaaaak.og..", ".....kakrak.o...", ".....kaaaak.o...", "....kkaaaakko...", "....kaaaaaako...", "....kabbbbako...", "....kbbbbbbko...", "...kkkkkkkkko...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "...........ggg..", "......kkkk.gwwg.", ".....kaaaak.og..", ".....kakyak.o...", ".....kaaaak.o...", "....kkaaaakko...", "....kaaaaaako...", "....kabbbbako...", "....kbbbbbbko...", "...kkkkkkkkko...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("..........rrrr..", "...........wwr..", "......kkkk.wwww.", "..r..kaaaak.og.r", ".r...kawwak.o.r.", ".....kaaaak.o...", "....kkaaaakko...", "....kaaaaaako...", "....kabbbbako...", "....kbbbbbbko...", "...kkkkkkkkko...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "..........r.g.r.", ".....r.kkkk.gwg.", ".....kaaaak.og..", ".....kawwak.o...", ".....kaaaak.o...", "....kkaaaakko...", "....kaaaaaako...", "....kabbbbako...", "....kbbbbbbko...", "...kkkkkkkkko...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
        ),
        // 21 Chronolith
        listOf(
            listOf("................", "....kkkkkkkk....", "....kaaaaaak....", "....kayyyyak....", "....kaakkaak....", "....kaakkaak....", "....kayyyyak....", "....kaaaaaak....", "....kabbbbak....", "....kbbbbbbk....", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", "....kkkkkkkk....", "....kaaaaaak....", "....kawwwwak....", "....kaakkaak....", "....kaakwaak....", "....kayyyyak....", "....kaaaaaak....", "....kabbbbak....", "....kbbbbbbk....", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("..c.kkkkkkkk.c..", "..c.kaaaaaak.c..", "..cckayyyyakcc..", "..c.kaakkaak.c..", "..c.kaakkaak.c..", "..cckayyyyakcc..", "..c.kaaaaaak.c..", "....kabbbbak....", "....kbbbbbbk....", "...kkkkkkkkkk...", "................", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................"),
            listOf("................", ".c..kkkkkkkk..c.", "....kaaaaaak....", "....kawwwwak....", "....kaakkaak....", "....kaakkaak....", "....kayyyyak....", "....kaaaaaak....", "....kabbbbak....", "....kbbbbbbk....", "...kkkkkkkkkk...", "...kggggggggk...", "..kggggggggddk..", "...kkkkkkkkkk...", "................", "................")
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
        Pix.make(TFR[id][frame], Pix.palette(TOWERS[id].color), 5)
    }

    /** x/y offset (px, facing right, relative to the tower centre as drawn) of the muzzle for flash effects. */
    fun muzzleX(id: Int): Float = MUZZLE[id][0]
    fun muzzleY(id: Int): Float = MUZZLE[id][1]
    // ---------------------------------------------------------------- icons
    val heart: Bitmap by lazy {
        Pix.make(
            listOf(".kk..kk.", "krwrkrrk", "krrrrrrk", "krrrrrrk", ".krrrrk.", "..krrk..", "...kk..."),
            Pix.palette(col(0xFFE0453A)), 3
        )
    }

    val coin: Bitmap by lazy {
        Pix.make(
            listOf("..kkkk..", ".kyyyyk.", "kyywyyyk", "kyyoyyyk", "kyyoyyyk", "kyyyyyyk", ".kyyyyk.", "..kkkk.."),
            Pix.palette(col(0xFFFFD84A)), 3
        )
    }

    // ---------------------------------------------------------------- projectile sprites
    // Sprite-based shots (palette-tinted like everything else): fused mortar shell, toxic and glue globs.
    const val PROJ_MORTAR = 0
    const val PROJ_POISON = 1
    const val PROJ_GLUE = 2

    private val SHELL_FRAMES = listOf(
            listOf("....yy....", "...yrry...", "....ok....", "...kkkk...", "..kddddk..", ".kgdddddk.", ".kgdddddk.", ".krrrrrrk.", ".krrrrrrk.", ".kddddddk.", "..kdddbk..", "...kkkk..."),
            listOf("...y.y....", "...yyry...", "....ok....", "...kkkk...", "..kddddk..", ".kgdddddk.", ".kgdddddk.", ".krrrrrrk.", ".krrrrrrk.", ".kddddddk.", "..kdddbk..", "...kkkk...")
        )

    private val GLOB_FRAMES = listOf(
            listOf("...kkkk...", "..kaaaak..", ".kcwaaaak.", ".kcaaaaak.", ".kaaaaabk.", "..kabbbk..", "...kkkk..."),
            listOf("....kk....", "...kaak...", "..kcaaak..", ".kcwaaaak.", ".kaaaaabk.", "..kabbbk..", "...kbbk...", "....kk...."),
            listOf("..kkkkkk..", "kkaaaaaakk", "kcwaaaaabk", "kaaaaaabbk", ".kabbbbbk.", "..kkkkkk..")
        )

    private val pCache = HashMap<Int, Bitmap>()

    /** kind = PROJ_*; frame cycles (fuse flicker for the shell, wobble for the globs). */
    fun proj(kind: Int, frame: Int): Bitmap {
        val n = if (kind == PROJ_MORTAR) SHELL_FRAMES.size else GLOB_FRAMES.size
        val f = ((frame % n) + n) % n
        return pCache.getOrPut(kind * 8 + f) {
            when (kind) {
                PROJ_MORTAR -> Pix.make(SHELL_FRAMES[f], Pix.palette(col(0xFF3A3A4A)), 2)
                PROJ_POISON -> Pix.make(GLOB_FRAMES[f], Pix.palette(col(0xFF7CD13C)), 2)
                else -> Pix.make(GLOB_FRAMES[f], Pix.palette(col(0xFFF080C0)), 2)
            }
        }
    }
}
