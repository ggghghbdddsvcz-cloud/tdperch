package com.latest.junshin

import android.graphics.Bitmap
import android.graphics.Color

/** Pixel art for the story characters: Mira the lantern spirit and the hooded Warden. */
object NpcSprites {
    private fun c(v: Long) = Color.argb((v shr 24).toInt() and 255, (v shr 16).toInt() and 255, (v shr 8).toInt() and 255, v.toInt() and 255)

    private val WARDEN_PAL = mapOf(
        'k' to c(0xFF15131F), 'p' to c(0xFF5B3AA8), 'q' to c(0xFF3A2470), 'm' to c(0xFF8A64D8),
        'y' to c(0xFFFFD84A), 'o' to c(0xFFC99A1E), 'f' to c(0xFFE8B888), 's' to c(0xFFC08A60),
        't' to c(0xFF6CFFDC), 'd' to c(0xFF55596E), 'w' to c(0xFFF4F4F4)
    )

    private val MIRA_A = listOf(
        "........................", "..........kkkk..........", ".........k....k.........", "........kkkkkkkk........",
        "........yyyyyyyy........", "........kooooook........", ".......kwaaaaaakk.......", "......kwwaaccaaaak......",
        "kcck.kawaccccccaaak.kcck", "kcccckaaccccccccaakcccck", "kccccckcccccccccckccccc.", ".kccccckkwcccckwkccccc..",
        "..kcccckkkcccckkkcccc...", "....kacckkcccckkccak....", "....kbacckcccckccabk....", "....kbaccckkkkcccabk....",
        "....kkbaccccccccabkk....", ".....kbbaccccccabbk.....", "......kbbaaccaabbk......", ".......kkbbbbbbkk.......",
        "........kkcacakk........", "..........caca..........", "...........cac..........", "...........ca..........."
    )
    private val MIRA_B = listOf(
        "........................", "..........kkkk..........", ".........k....k.........", "........kkkkkkkk........",
        "........yyyyyyyy........", "kcck....kooooook....kcck", "kcccck.kwaaaaaakk.kcccck", "kccccckwwaaccaaaakccccc.",
        ".kccccckaccccccakccccc..", "..kcccckcccccccckcccc...", "....kaaccccccccccaak....", "....kaackwcccckwcaak....",
        "....kacckkcccckkccak....", "....kacckkcccckkccak....", "....kbacckcccckccabk....", "....kbaccckkkkcccabk....",
        "....kkbaccccccccabkk....", ".....kbbaccccccabbk.....", "......kbbaaccaabbk......", ".......kkbbbbbbkk.......",
        "........kkcacakk........", "...........caca.........", "............cac.........", ".............ca........."
    )
    private val WARDEN_A = listOf(
        "................................", "................................", "................................", "..........kkkkkkkkkkkk..........",
        "........kkmmmmmmmmmmmmkk........", ".......kmppppppppppppppmk.......", "......kmppppppppppppppppmk......", "......kmpkkkkkkkkkkkkkkpmk......",
        "......kppkffffffffffffkppk......", "......kppkffttffffttffkppk......", "......kppkffffffffffffkppk......", "......kppkfffffkkfffffkppk......",
        "......kpppksssssssssskpppk......", ".....kmpyyyyyyyyyyyyyyyypmk.....", "...kkmmppppppppppppppppppmmkk...", "..kmpppppppppppyypppppppppppmk..",
        "..kmppppppppyyyyyyyyppppppppmk..", "..kmpppppppppppyypppppppppppmk..", "..kmyyyyyyyyyyyooyyyyyyyyyyymk..", ".kmppppppppppppppppppppppppppmk.",
        ".kmppppppppppppppppppppppppppmk.", ".kmppppppppppqqqqqqppppppppppmk.", ".kmppppppppppqqqqqqppppppppppmk.", "kmppppppppppppqqqqppppppppppppmk",
        "kmppppppppppppqqqqppppppppppppmk", "kmppppppppppppqqqqppppppppppppmk", "kyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyk", "kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk",
        "........kddddk....kddddk........", "........kkkkkk....kkkkkk........", "................................", "................................"
    )
    private val WARDEN_B = listOf(
        "................................", "................................", "................................", "..........kkkkkkkkkkkk..........",
        "........kkmmmmmmmmmmmmkk........", ".......kmppppppppppppppmk.......", "......kmppppppppppppppppmk......", "......kmpkkkkkkkkkkkkkkpmk......",
        "......kppkffffffffffffkppk......", "......kppkffkkffffkkffkppk......", "......kppkffffffffffffkppk......", "......kppkfffffkkfffffkppk......",
        "......kpppksssssssssskpppk......", ".....kmpyyyyyyyyyyyyyyyypmk.....", "...kkmmppppppppppppppppppmmkk...", "..kmpppppppppppyypppppppppppmk..",
        "..kmppppppppyyyyyyyyppppppppmk..", "..kmpppppppppppyypppppppppppmk..", "..kmyyyyyyyyyyyooyyyyyyyyyyymk..", ".kmppppppppppppppppppppppppppmk.",
        ".kmppppppppppppppppppppppppppmk.", ".kmppppppppppqqqqqqppppppppppmk.", ".kmppppppppppqqqqqqppppppppppmk.", "kmppppppppppppqqqqppppppppppppmk",
        "kmppppppppppppqqqqppppppppppppmk", "kmppppppppppppqqqqppppppppppppmk", "kyyyyyyyyyyyyyyyyyyyyyyyyyyyyyyk", "kkkkkkkkkkkkkkkkkkkkkkkkkkkkkkkk",
        "........kddddk....kddddk........", "........kkkkkk....kkkkkk........", "................................", "................................"
    )

    private val cache = HashMap<Int, Bitmap>()

    /** 24x24 lantern spirit, 48 units wide on screen. Frame 0/1 flaps the wings and sways the tail. */
    fun mira(frame: Int): Bitmap = cache.getOrPut(frame and 1) {
        Pix.make(if ((frame and 1) == 0) MIRA_A else MIRA_B, Pix.palette(c(0xFF6CFFDC)), 4, 2)
    }

    /** 32x32 hooded Warden, 48 units on screen. Frame 1 is a blink. */
    fun warden(frame: Int): Bitmap = cache.getOrPut(10 + (frame and 1)) {
        Pix.make(if ((frame and 1) == 0) WARDEN_A else WARDEN_B, WARDEN_PAL, 3, 2)
    }
}
