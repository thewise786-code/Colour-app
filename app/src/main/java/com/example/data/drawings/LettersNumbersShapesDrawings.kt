package com.example.data.drawings

import com.example.data.model.ArtworkCategory
import com.example.data.model.ColoringPage
import com.example.data.model.DetailMark
import com.example.data.model.RegionGeometry
import com.example.data.model.VectorRegion

object LettersNumbersShapesDrawings {

    val pages: List<ColoringPage> = listOf(
        letterA(),
        letterB(),
        letterC(),
        number1(),
        number2(),
        number3(),
        happyStar(),
        bigHeart()
    )

    private fun letterA() = ColoringPage(
        id = "letter_a",
        title = "Letter A",
        category = ArtworkCategory.LETTERS,
        regions = listOf(
            VectorRegion("left_leg", RegionGeometry.Poly(listOf(42f to 16f, 54f to 16f, 31f to 84f, 16f to 84f)), 1),
            VectorRegion("right_leg", RegionGeometry.Poly(listOf(46f to 16f, 58f to 16f, 84f to 84f, 69f to 84f)), 2),
            VectorRegion("crossbar", RegionGeometry.RoundedBox(28f, 52f, 72f, 64f, 5f), 3),
            VectorRegion("star_top", RegionGeometry.Poly(RegionMath.regularPolygon(80f, 22f, 9f, 5)), 4),
            VectorRegion("dot_l", RegionGeometry.Oval(18f, 24f, 6f, 6f), 5)
        ),
        details = listOf(
            DetailMark.Dot(45f, 36f, 2.2f),
            DetailMark.Dot(55f, 36f, 2.2f),
            DetailMark.ArcSmile(50f, 41f, 4.5f, 2.8f, 10f, 160f)
        )
    )

    private fun letterB() = ColoringPage(
        id = "letter_b",
        title = "Letter B",
        category = ArtworkCategory.LETTERS,
        regions = listOf(
            VectorRegion("top_bump", RegionGeometry.Oval(56f, 34f, 22f, 18f), 1),
            VectorRegion("bot_bump", RegionGeometry.Oval(59f, 66f, 25f, 20f), 2),
            VectorRegion("stem", RegionGeometry.RoundedBox(22f, 16f, 42f, 86f, 7f), 3),
            VectorRegion("top_hole", RegionGeometry.Oval(55f, 34f, 8.5f, 7.5f), 4),
            VectorRegion("bot_hole", RegionGeometry.Oval(57f, 66f, 10f, 8.5f), 5)
        ),
        details = listOf(
            DetailMark.Dot(32f, 46f, 2.1f),
            DetailMark.Dot(32f, 55f, 2.1f)
        )
    )

    private fun letterC() = ColoringPage(
        id = "letter_c",
        title = "Letter C",
        category = ArtworkCategory.LETTERS,
        regions = listOf(
            VectorRegion("outer_top", RegionGeometry.Poly(
                RegionMath.arcPoints(54f, 50f, 34f, 34f, 180f, 315f, 14) +
                    RegionMath.arcPoints(54f, 50f, 17f, 17f, 315f, 180f, 10)
            ), 1),
            VectorRegion("outer_bot", RegionGeometry.Poly(
                RegionMath.arcPoints(54f, 50f, 34f, 34f, 45f, 180f, 14) +
                    RegionMath.arcPoints(54f, 50f, 17f, 17f, 180f, 45f, 10)
            ), 2),
            VectorRegion("dot_mid", RegionGeometry.Oval(62f, 50f, 8f, 8f), 3),
            VectorRegion("dot_top", RegionGeometry.Oval(80f, 26f, 6f, 6f), 4),
            VectorRegion("dot_bot", RegionGeometry.Oval(80f, 74f, 6f, 6f), 5)
        ),
        details = listOf(
            DetailMark.Dot(59f, 49f, 1.6f),
            DetailMark.Dot(65f, 49f, 1.6f),
            DetailMark.ArcSmile(62f, 52f, 3f, 1.8f, 10f, 160f)
        )
    )

    private fun number1() = ColoringPage(
        id = "number_1",
        title = "Number 1",
        category = ArtworkCategory.NUMBERS,
        regions = listOf(
            VectorRegion("flag", RegionGeometry.Poly(listOf(28f to 30f, 46f to 16f, 54f to 30f, 36f to 41f)), 1),
            VectorRegion("pillar", RegionGeometry.RoundedBox(42f, 16f, 58f, 74f, 6f), 2),
            VectorRegion("base", RegionGeometry.RoundedBox(26f, 70f, 74f, 86f, 7f), 3),
            VectorRegion("star1", RegionGeometry.Poly(RegionMath.regularPolygon(76f, 32f, 11f, 5)), 4)
        ),
        details = listOf(
            DetailMark.Dot(47f, 46f, 2.0f),
            DetailMark.Dot(53f, 46f, 2.0f),
            DetailMark.ArcSmile(50f, 50f, 3.5f, 2.2f, 10f, 160f)
        )
    )

    private fun number2() = ColoringPage(
        id = "number_2",
        title = "Number 2",
        category = ArtworkCategory.NUMBERS,
        regions = listOf(
            VectorRegion("arch", RegionGeometry.Poly(
                RegionMath.arcPoints(49f, 35f, 24f, 20f, 180f, 365f, 16) +
                    RegionMath.arcPoints(49f, 35f, 11f, 9f, 365f, 180f, 12)
            ), 1),
            VectorRegion("slide", RegionGeometry.Poly(listOf(60f to 36f, 73f to 36f, 42f to 74f, 26f to 74f)), 2),
            VectorRegion("base", RegionGeometry.RoundedBox(25f, 70f, 76f, 86f, 7f), 3),
            VectorRegion("balloon1", RegionGeometry.Oval(19f, 50f, 7f, 8.5f), 4),
            VectorRegion("balloon2", RegionGeometry.Oval(82f, 55f, 7f, 8.5f), 5)
        ),
        details = listOf(
            DetailMark.Line(19f, 58.5f, 19f, 70f, 1.8f),
            DetailMark.Line(82f, 63.5f, 82f, 74f, 1.8f)
        )
    )

    private fun number3() = ColoringPage(
        id = "number_3",
        title = "Number 3",
        category = ArtworkCategory.NUMBERS,
        regions = listOf(
            VectorRegion("top_arc", RegionGeometry.Poly(
                RegionMath.arcPoints(48f, 33f, 24f, 19f, 200f, 440f, 16) +
                    RegionMath.arcPoints(48f, 33f, 10f, 8f, 440f, 200f, 12)
            ), 1),
            VectorRegion("bot_arc", RegionGeometry.Poly(
                RegionMath.arcPoints(48f, 66f, 25f, 20f, -80f, 160f, 16) +
                    RegionMath.arcPoints(48f, 66f, 10f, 8f, 160f, -80f, 12)
            ), 2),
            VectorRegion("dot1", RegionGeometry.Oval(18f, 24f, 6f, 6f), 3),
            VectorRegion("dot2", RegionGeometry.Oval(18f, 50f, 6f, 6f), 4),
            VectorRegion("dot3", RegionGeometry.Oval(18f, 76f, 6f, 6f), 5)
        ),
        details = listOf(
            DetailMark.Dot(48f, 50f, 2.2f),
            DetailMark.Dot(54f, 50f, 2.2f)
        )
    )

    private fun happyStar() = ColoringPage(
        id = "happy_star",
        title = "Happy Star",
        category = ArtworkCategory.SHAPES,
        regions = listOf(
            VectorRegion("pt_top", RegionGeometry.Poly(listOf(50f to 10f, 38f to 38f, 62f to 38f)), 1),
            VectorRegion("pt_right", RegionGeometry.Poly(listOf(90f to 40f, 62f to 38f, 64f to 58f)), 2),
            VectorRegion("pt_br", RegionGeometry.Poly(listOf(75f to 86f, 64f to 58f, 50f to 68f)), 3),
            VectorRegion("pt_bl", RegionGeometry.Poly(listOf(25f to 86f, 36f to 58f, 50f to 68f)), 4),
            VectorRegion("pt_left", RegionGeometry.Poly(listOf(10f to 40f, 38f to 38f, 36f to 58f)), 5),
            VectorRegion("center", RegionGeometry.Poly(listOf(38f to 38f, 62f to 38f, 64f to 58f, 50f to 68f, 36f to 58f)), 6)
        ),
        details = listOf(
            DetailMark.Dot(44f, 49f, 2.5f),
            DetailMark.Dot(56f, 49f, 2.5f),
            DetailMark.ArcSmile(50f, 54f, 6f, 3.6f, 10f, 160f)
        )
    )

    private fun bigHeart() = ColoringPage(
        id = "big_heart",
        title = "Big Heart",
        category = ArtworkCategory.SHAPES,
        regions = listOf(
            VectorRegion("top_l", RegionGeometry.Poly(
                listOf(50f to 50f, 50f to 30f) + RegionMath.arcPoints(32f, 36f, 18f, 18f, 330f, 180f, 14) + listOf(18f to 50f)
            ), 1),
            VectorRegion("top_r", RegionGeometry.Poly(
                listOf(50f to 50f, 82f to 50f) + RegionMath.arcPoints(68f, 36f, 18f, 18f, 0f, 210f, 14) + listOf(50f to 30f)
            ), 2),
            VectorRegion("bot_l", RegionGeometry.Poly(listOf(18f to 50f, 50f to 50f, 50f to 88f, 30f to 68f)), 3),
            VectorRegion("bot_r", RegionGeometry.Poly(listOf(50f to 50f, 82f to 50f, 70f to 68f, 50f to 88f)), 4),
            VectorRegion("mini_center", RegionGeometry.Oval(50f, 50f, 12f, 12f), 5)
        ),
        details = listOf(
            DetailMark.Dot(46f, 48f, 2.2f),
            DetailMark.Dot(54f, 48f, 2.2f),
            DetailMark.ArcSmile(50f, 52f, 4.5f, 2.8f, 10f, 160f)
        )
    )
}
