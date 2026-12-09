package com.latest.junshin

import android.graphics.Bitmap
import android.graphics.Color

/** Pixel art for the two commanders, their guns and the mage's magic balls. */
object CmdSprites {
    private fun c(v: Long) = Color.argb((v shr 24).toInt() and 255, (v shr 16).toInt() and 255, (v shr 8).toInt() and 255, v.toInt() and 255)

    private val PAL = mapOf(
        'k' to c(0xFF15131F), 'w' to c(0xFFF4F4F4), 'a' to c(0xFF4C8A3A), 'c' to c(0xFF8AD060),
        'f' to c(0xFFE8B888), 'u' to c(0xFF2A5A8A), 't' to c(0xFF6CFFDC), 'd' to c(0xFF55596E),
        'g' to c(0xFF9AA0B5), 'o' to c(0xFF8B5A2B), 'y' to c(0xFFFFD84A), 'r' to c(0xFFE0453A),
        'p' to c(0xFF7A44C8), 'q' to c(0xFF4A2A88), 'e' to c(0xFF2F5E26), 's' to c(0xFFC08A60),
        'n' to c(0xFF1C3C60), 'm' to c(0xFFA070E0)
    )

    private val SOLDIER_A = listOf(
        "................................", "................................", "..........kkkkkkkkkkkk..........", "........kkccaaaaaaaacckk........",
        ".......kccaaaaaaaaaaaacck.......", "......kcaaaaaaayyaaaaaaack......", "......kaaaaaaayyyyaaaaaaak......", ".....kaaaaaaaaaaaaaaaaaaaak.....",
        ".....keeeeeeeeeeeeeeeeeeeek.....", "....kkkkkkkkkkkkkkkkkkkkkkkk....", "......kffffffffffffffffffk......", "......kfffwkffffffffkwfffk......",
        "......kfffkkffffffffkkfffk......", "......ksffffffffffffffffsk......", ".......ksffffkkkkkkffffsk.......", "........kssffffffffffssk........",
        ".........kkkkkkkkkkkkkk.........", "......kkkuuuuuukkuuuuuukkk......", "....kkuuknuuuuttttuuuunkuukk....", "...kuuuuknuuuttttttuuunkuuuuk...",
        "...kuuukknuuuuttttuuuunkkuuuk...", "...kfffkknuuuuuuuuuuuunkkfffk...", "...kffk.kooooooyyooooook.kffk...", "....kk..kddddddddddddddk..kk....",
        "........kddddkkkkkkddddk........", "........kddddk....kddddk........", "........kddddk....kddddk........", "........kddddk....kddddk........",
        ".......koooook....koooook.......", "......kooooook....kooooook......", "......kooooook....kooooook......", "......kkkkkkkk....kkkkkkkk......"
    )
    private val SOLDIER_B = listOf(
        "................................", "................................", "..........kkkkkkkkkkkk..........", "........kkccaaaaaaaacckk........",
        ".......kccaaaaaaaaaaaacck.......", "......kcaaaaaaayyaaaaaaack......", "......kaaaaaaayyyyaaaaaaak......", ".....kaaaaaaaaaaaaaaaaaaaak.....",
        ".....keeeeeeeeeeeeeeeeeeeek.....", "....kkkkkkkkkkkkkkkkkkkkkkkk....", "......kffffffffffffffffffk......", "......kfffwkffffffffkwfffk......",
        "......kfffkkffffffffkkfffk......", "......ksffffffffffffffffsk......", ".......ksffffkkkkkkffffsk.......", "........kssffffffffffssk........",
        ".........kkkkkkkkkkkkkk.........", "......kkkuuuuuukkuuuuuukkk......", "....kkuuknuuuuttttuuuunkuukk....", "...kuuuuknuuuttttttuuunkuuuuk...",
        "...kuuukknuuuuttttuuuunkkuuuk...", "...kfffkknuuuuuuuuuuuunkkfffk...", "...kffk.kooooooyyooooook.kffk...", "....kk..kddddddddddddddk..kk....",
        "........kddddkkk..kddddk........", "........kddddk....kddddk........", "........kddddk....kddddk........", "........kddddk....koooook.......",
        ".......koooook....kooooook......", "......kooooook....kooooook......", "......kooooook....kkkkkkkk......", "......kkkkkkkk.................."
    )

    private val MAGE_A = listOf(
        "...............kk...............", "..............kppk..............", ".............kmppmk.............", "............kmppppmk............",
        "............kmppppmk............", "...........kmppppppmk...........", "..........kmpppyypppmk..........", "..........kmppyyyyppmk..........",
        ".........kmppppyyppppmk.........", ".........kqqqqqqqqqqqqk.........", "....kkkkkkyyyyyyyyyyyykkkkkk....", "...kmppppppppppppppppppppppmk...",
        "....kkkkkkkkkkkkkkkkkkkkkkkk....", "........kfffwkffffkwfffk........", "........kfffkkffffkkfffk........", "........kwwffffffffffwwk........",
        "........kwwwwwffffwwwwwk........", ".......kwwwwwwwwwwwwwwwwk.......", ".....kkgwwwwwwwwwwwwwwwwgkk.....", "....kmppgwwwwwwwwwwwwwwgppmk....",
        "...kmpppqgwwwwwwwwwwwwgqpppmk...", "..kmppkqpqgwwwwwwwwwwgqpqkppmk..", "..kpffkqppqgwwwggwwwgqppqkffpk..", "..kkffkqpppqgwgyygwgqpppqkffkk..",
        "...kkkqpppppqgqyyqgqpppppqkkk...", ".....kqpppppppqyyqpppppppqk.....", ".....kpppppppppyypppppppppk.....", "....kmppppppppqyyqppppppppmk....",
        "....kpppppppppqyyqpppppppppk....", "...kmpppppppppqyyqpppppppppmk...", "...kyyyyyyyyyyyyyyyyyyyyyyyyk...", "...kkkkkkkkkkkkkkkkkkkkkkkkkk..."
    )
    private val MAGE_B = listOf(
        "...............kk...............", "..............kppk..............", ".............kmppmk.............", "............kmppppmk............",
        "............kmppppmk............", "...........kmppppppmk...........", "..........kmpppyypppmk..........", "..........kmppyyyyppmk..........",
        ".........kmppppyyppppmk.........", ".........kqqqqqqqqqqqqk.........", "....kkkkkkyyyyyyyyyyyykkkkkk....", "...kmppppppppppppppppppppppmk...",
        "....kkkkkkkkkkkkkkkkkkkkkkkk....", "........kfffwkffffkwfffk........", "........kfffkkffffkkfffk........", "........kwwffffffffffwwk........",
        "........kwwwwwffffwwwwwk........", ".......kwwwwwwwwwwwwwwwwk.......", ".....kkgwwwwwwwwwwwwwwwwgkk.....", "....kmppgwwwwwwwwwwwwwwgppmk....",
        "...kmpppqgwwwwwwwwwwwwgqpppmk...", "..kmppkqpqgwwwwwwwwwwgqpqkppmk..", "..kpffkqppqgwwwggwwwgqppqkffpk..", "..kkffkqpppqgwgyygwgqpppqkffkk..",
        "...kkkqpppppqgqyyqpppppppqk.....", ".....kqpppppppqyypppppppppk.....", ".....kpppppppppyyqppppppppmk....", "....kmppppppppqyyqpppppppppk....",
        "....kpppppppppqyyqpppppppppmk...", "...kmpppppppppqyyyyyyyyyyyyyk...", "...kyyyyyyyyyyyykkkkkkkkkkkkk...", "...kkkkkkkkkkkkk................"
    )

    private val ASSASSIN_A = listOf(
        "................................", "................................", "...........kkkkkkkkkk...........", ".........kkmqqqqqqqqmkk.........",
        "........kmqqqqqqqqqqqqmk........", ".......kmqqqqqqqqqqqqqqmk.......", "......kmqqqqkkkkkkkkqqqqmk......", "......kqqqkkddddddddkkqqqk......",
        ".....kmqqkddddddddddddkqqmk.....", ".....kqqkffffffssffffffkqqk.....", ".....kqqkfkkkkffffkkkkfkqqk.....", ".....kqqkfwrrffffffrrwfkqqk.....",
        ".....kqqkkddddddddddddkkqqk.....", "......kqqkddddddddddddkqqk......", "......kqqkkddddddddddkkqqk......", ".......kkrrkkkkkkkkkkrrkk.......",
        ".....kkrrrrrrrrrrrrrrrrrrkk.....", "....kqqkrrrrrrrrrrrrrrrrkqqk....", "...kmqqkuunnnnrrrrnnnnuukqqmk...", "...kqqkkouunnnnuunnnnuuokkqqk...",
        "...kqqk.kuouunnnnnnuuouk.kqqk...", "...kdddkkuuouuuuuuuuouukkdddk...", "...kffk.kuuuouuuuuuouuuk.kffk...", "...kffk.kooooooggooooook.kffk...",
        "....kk..kqqqqqqqqqqqqqqk..kk....", "........kqqqqkkkkkkqqqqk........", "........kqqqqk....kqqqqk........", "........kqqqqk....kqqqqk........",
        ".......kddddqk....kqddddk.......", ".......kdddddk....kdddddk.......", "......kddddddk....kddddddk......", "......kkkkkkkk....kkkkkkkk......"
    )
    private val ASSASSIN_B = listOf(
        "................................", "................................", "...........kkkkkkkkkk...........", ".........kkmqqqqqqqqmkk.........",
        "........kmqqqqqqqqqqqqmk........", ".......kmqqqqqqqqqqqqqqmk.......", "......kmqqqqkkkkkkkkqqqqmk......", "......kqqqkkddddddddkkqqqk......",
        ".....kmqqkddddddddddddkqqmk.....", ".....kqqkffffffssffffffkqqk.....", ".....kqqkfkkkkffffkkkkfkqqk.....", ".....kqqkfwrrffffffrrwfkqqk.....",
        ".....kqqkkddddddddddddkkqqk.....", "......kqqkddddddddddddkqqk......", "......kqqkkddddddddddkkqqk......", ".......kkrrkkkkkkkkkkrrkk.......",
        ".....kkrrrrrrrrrrrrrrrrrrkk.....", "....kqqkrrrrrrrrrrrrrrrrkqqk....", "...kmqqkuunnnnrrrrnnnnuukqqmk...", "...kqqkkouunnnnuunnnnuuokkqqk...",
        "...kqqk.kuouunnnnnnuuouk.kqqk...", "...kdddkkuuouuuuuuuuouukkdddk...", "...kffk.kuuuouuuuuuouuuk.kffk...", "...kffk.kooooooggooooook.kffk...",
        "....kk..kqqqqqqqkkkqqqqk........", "........kqqqqkkk..kqqqqk........", "........kqqqqk....kqqqqk........", "........kqqqqk....kqddddk.......",
        ".......kddddqk....kdddddk.......", ".......kdddddk....kddddddk......", "......kddddddk....kkkkkkkk......", "......kkkkkkkk.................."
    )
    private val BLADE = listOf(".......kkkkkkkkkk...", "..kkkkkykwwwwwwwwk..", ".koooooykwwwwwwwwwk.", ".koooooykwwwwwwwwgwk", "..kkkkkykwgggggggkk.", ".......kkkkkkkkkk...")

    private val GUN_ROWS = listOf(
        listOf(".kkkkkkkkkkkk.", "kggggggggggggk", "kgddddddddddgk", "kgddddddddddgk", ".kkoookkkkkkk.", "..koook.......", "..koook.......", "...kkk........"),
        listOf(".kkkkkkkkkkkkkkkk.", "kggggggggggggggggk", "kgddddddddddddddgk", "kgddddddddddddddgk", ".kkkkoookkgggkkkk.", "....koookkgddk....", "....koookkgddk....", ".....kkk..kkk....."),
        listOf(".kkkkkkkkkkkkkkkkkkkk.", "kooooookgggggggggggggk", "kooooookgddddddddddddk", "kooooooowwwwwwwwwwkkk.", "kooooooowdddddddddk...", ".kkkkkkkkkkkkkkkkk...."),
        listOf(".....kkkkkkkkkkkkkkkkkkkk.", ".kkkkggggcccgggggggggggrrk", "kwwwkgdddcabdddddddddddrrk", "kwgdkgdddcabdddddddddddrrk", "kwgdkgdddcabdddddddddddrrk", "kwddkgdddcabdddddddddddrrk", ".kkkkgdddcbbdddddddddddrrk", ".....kkoookkkkkkkkkkkkkkk.", "......koook...............", ".......kkk................"),
        listOf(".kkkkkkkkkkkkkkkkk......", "kooookggggggggggggkkkkk.", "kooookgdddddddddddgggggk", "kooookgdddddddddddkkkkk.", "koooookkkkgggkkkkk......", "koooook..kgddk..........", ".kkkkk...kgddk..........", "..........kkk..........."),
        listOf(".kkkkkkkkkkkkkkkkkkkkkk.", "kgggggggkwwwwwwwwwwwwwwk", "kgddddddkwdddddddddddddk", "kgdwwwdddkkkkkkkkkkkkkk.", "kgdwyoddkwwwwwwwwwwwwwwk", "kgdwooddkwdddddddddddddk", "kgdddddddkkkkkkkkkkkkkk.", "kgdddddddwwwwwwwwwwwwwwk", ".kkoookkkkkkkkkkkkkkkkk.", "...kkk..................")
    )
    private val BALL = listOf("..........", "....kkk...", "...kccck..", "..kwwaack.", ".kccccaack", ".kcacaaabk", ".kcaaaaabk", "..kcaaabk.", "...kcbbk..", "....kkk...")

    private val cache = HashMap<Int, Bitmap>()

    private fun get(key: Int, f: () -> Bitmap) = cache.getOrPut(key) { f() }

    fun soldier(frame: Int): Bitmap = get(frame) { Pix.make(if (frame == 0) SOLDIER_A else SOLDIER_B, PAL, 3, 2) }
    fun mage(frame: Int): Bitmap = get(10 + frame) { Pix.make(if (frame == 0) MAGE_A else MAGE_B, PAL, 3, 2) }
    fun assassin(frame: Int): Bitmap = get(50 + frame) { Pix.make(if (frame == 0) ASSASSIN_A else ASSASSIN_B, PAL, 3, 2) }
    fun blade(): Bitmap = get(60) { Pix.make(BLADE, PAL, 3, 2) }
    fun gun(i: Int): Bitmap = get(20 + i) { Pix.make(GUN_ROWS[i.coerceIn(0, GUN_ROWS.size - 1)], PAL, 3, 2) }
    fun ball(elem: Int): Bitmap = get(40 + elem) { Pix.make(BALL, Pix.palette(ELEM_COLORS[elem % 3]), 4, 2) }
}
